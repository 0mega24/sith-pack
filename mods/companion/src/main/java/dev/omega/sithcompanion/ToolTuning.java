package dev.omega.sithcompanion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import dev.omega.sithcompanion.curio.CurioItem;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

/** A tool gets faster one material of the pack at a time, and each level is a point for a perk. Crouch and right-click a smithing table. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class ToolTuning {
    static final String TAG = "SithTool";
    public static final int UPGRADE = -1, RESET = -2;
    private static final UUID REACH = UUID.fromString("5b0f6c1e-6f0e-4b53-9a53-0a4a5c1f7d01"), HEAVY = UUID.fromString("5b0f6c1e-6f0e-4b53-9a53-0a4a5c1f7d02");
    private static final List<BlockState> SAMPLES = List.of(Blocks.STONE.defaultBlockState(), Blocks.DIRT.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), Blocks.HAY_BLOCK.defaultBlockState());

    public enum Perk {
        FOOTING(1, 2, Items.FEATHER), REACH(3, 1, Items.SPYGLASS), LASTING(3, 1, Items.NETHERITE_SCRAP), VERSATILE(1, 2, Items.CRAFTING_TABLE),
        SILK(1, 2, Items.GRASS_BLOCK), SMELT(1, 3, Items.BLAZE_POWDER), STUDY(2, 1, Items.EXPERIENCE_BOTTLE), HEAVY(3, 1, Items.ANVIL);

        /** The highest rank, and the points for each rank. */
        public final int ranks, cost;
        public final Item icon;

        Perk(int ranks, int cost, Item icon) {
            this.ranks = ranks;
            this.cost = cost;
            this.icon = icon;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component title() {
            return Component.translatable("sithcompanion.tool.perk." + id());
        }

        public Component about() {
            return Component.translatable("sithcompanion.tool.perk." + id() + ".about");
        }
    }

    // ---- what a tool has

    private static CompoundTag data(ItemStack s) {
        return s.hasTag() && s.getTag().contains(TAG, 10) ? s.getTag().getCompound(TAG) : null;
    }

    public static int level(ItemStack s) {
        CompoundTag t = data(s);
        return t == null ? 0 : t.getInt("Level");
    }

    public static int rank(ItemStack s, Perk p) {
        CompoundTag t = data(s);
        return t == null ? 0 : Math.min(p.ranks, t.getInt(p.id()));
    }

    /** Points that are not spent. */
    public static int points(ItemStack s) {
        int left = level(s);
        for (Perk p : Perk.values()) left -= rank(s, p) * p.cost;
        return left;
    }

    public static float speed(ItemStack s) {
        return (float) Math.pow(Config.TOOL_TIER_SPEED.get(), level(s));
    }

    public static Item next(ItemStack s) {
        return s.getItem() instanceof CurioItem ? CurioItem.next(s) : GunTuning.material(Config.GUN_TIERS.get(), level(s));
    }

    public static boolean isTool(ItemStack s) {
        if (s.isEmpty() || s.getMaxStackSize() > 1) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        if (Config.TOOLS_NOT.get().contains(id.toString())) return false;
        return Config.TOOLS_ALSO.get().contains(id.toString()) || s.canPerformAction(ToolActions.PICKAXE_DIG) || s.canPerformAction(ToolActions.AXE_DIG)
            || s.canPerformAction(ToolActions.SHOVEL_DIG) || s.canPerformAction(ToolActions.HOE_DIG);
    }

    // ---- the screen asks, the server does it

    private record Do(BlockPos table, int what) {}

    static void register(SimpleChannel net) {
        net.registerMessage(6, Do.class, (m, b) -> b.writeBlockPos(m.table).writeVarInt(m.what), b -> new Do(b.readBlockPos(), b.readVarInt()), (m, c) -> Force.on(c, () -> change(c.get().getSender(), m.table, m.what)));
    }

    /** what: UPGRADE, RESET, or the number of a perk */
    public static void ask(BlockPos table, int what) {
        HighFive.NET.sendToServer(new Do(table, what));
    }

    public static boolean change(ServerPlayer p, BlockPos table, int what) {
        ItemStack s = p == null ? ItemStack.EMPTY : p.getMainHandItem();
        if (!isTool(s) && !(s.getItem() instanceof CurioItem) || !p.canReach(table, 3) || !p.level().getBlockState(table).is(Blocks.SMITHING_TABLE)) return false;
        if (s.getItem() instanceof CurioItem && what != UPGRADE) return false;
        if (what == UPGRADE) {
            Item need = next(s);
            if (need == Items.AIR || !p.getAbilities().instabuild && p.getInventory().clearOrCountMatchingItems(i -> i.is(need), 1, new SimpleContainer(0)) < 1) return false;
            if (s.getItem() instanceof CurioItem) CurioItem.raise(s);
            else s.getOrCreateTagElement(TAG).putInt("Level", level(s) + 1);
            p.level().playSound(null, table, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 1);
        } else if (what == RESET) {
            CompoundTag t = data(s);
            if (t == null) return false;
            for (Perk k : Perk.values()) t.remove(k.id());
        } else {
            Perk k = what >= 0 && what < Perk.values().length ? Perk.values()[what] : null;
            if (k == null || rank(s, k) >= k.ranks || points(s) < k.cost) return false;
            s.getOrCreateTagElement(TAG).putInt(k.id(), rank(s, k) + 1);
        }
        p.inventoryMenu.broadcastChanges();
        return true;
    }

    @SubscribeEvent
    public static void open(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getEntity().isShiftKeyDown() || !e.getLevel().getBlockState(e.getPos()).is(Blocks.SMITHING_TABLE) || !isTool(e.getItemStack()) && !(e.getItemStack().getItem() instanceof CurioItem)) return;
        if (e.getLevel().isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> dev.omega.sithcompanion.client.ToolScreen.open(e.getPos()));
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }

    // ---- what levels and perks do

    /** Runs on both sides. It uses only what both know, or blocks would come back. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void speed(PlayerEvent.BreakSpeed e) {
        Player p = e.getEntity();
        ItemStack s = p.getMainHandItem();
        if (data(s) == null) return;
        float v = e.getNewSpeed();
        if (rank(s, Perk.VERSATILE) > 0 && s.getDestroySpeed(e.getState()) <= 1) {
            float best = 1;
            for (BlockState b : SAMPLES) best = Math.max(best, s.getDestroySpeed(b));
            int eff = EnchantmentHelper.getBlockEfficiency(p);
            if (best > 1) v *= best + (eff > 0 ? eff * eff + 1 : 0);
        }
        if (rank(s, Perk.FOOTING) > 0) {
            if (p.isEyeInFluid(FluidTags.WATER) && !EnchantmentHelper.hasAquaAffinity(p)) v *= 5;
            if (!p.onGround()) v *= 5;
        }
        e.setNewSpeed(v * speed(s));
    }

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent e) {
        if (e.getSlotType() != EquipmentSlot.MAINHAND || data(e.getItemStack()) == null) return;
        int reach = rank(e.getItemStack(), Perk.REACH), heavy = rank(e.getItemStack(), Perk.HEAVY);
        if (reach > 0) e.addModifier(ForgeMod.BLOCK_REACH.get(), new AttributeModifier(REACH, "Tuned tool", reach, AttributeModifier.Operation.ADDITION));
        if (heavy > 0) e.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(HEAVY, "Tuned tool", heavy * 3, AttributeModifier.Operation.ADDITION));
    }

    /** How much of the wear is left: half, a quarter, nothing. */
    public static int wear(ItemStack s, int amount, RandomSource r) {
        int rank = amount > 0 ? rank(s, Perk.LASTING) : 0;
        if (rank == 0) return amount;
        int left = 0;
        if (rank < 3) for (int i = 0; i < amount; i++) if (r.nextInt(rank * 2) == 0) left++;
        return left;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void experience(BlockEvent.BreakEvent e) {
        ItemStack s = e.getPlayer().getMainHandItem();
        if (e.getExpToDrop() <= 0 || data(s) == null) return;
        if (whole(s, e.getPlayer())) e.setExpToDrop(0); // or the same ore gives experience again and again
        else e.setExpToDrop(e.getExpToDrop() * (2 + rank(s, Perk.STUDY)) / 2);
    }

    private static boolean whole(ItemStack s, Entity by) {
        return by != null && by.isShiftKeyDown() && rank(s, Perk.SILK) > 0;
    }

    /** The drops of the two perks that change them. */
    public static final class Drops extends LootModifier {
        static final Codec<Drops> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, Drops::new));

        Drops(LootItemCondition[] when) {
            super(when);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext c) {
            BlockState b = c.getParamOrNull(LootContextParams.BLOCK_STATE);
            loot = tuned(loot, c, b);
            if (b != null && c.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player p) dev.omega.sithcompanion.curio.Tech.condense(p, loot);
            return loot;
        }

        private static ObjectArrayList<ItemStack> tuned(ObjectArrayList<ItemStack> loot, LootContext c, BlockState b) {
            ItemStack s = b == null ? null : c.getParamOrNull(LootContextParams.TOOL);
            if (s == null || data(s) == null) return loot;
            Entity by = c.getParamOrNull(LootContextParams.THIS_ENTITY);
            if (whole(s, by)) {
                if (s.getEnchantmentLevel(Enchantments.SILK_TOUCH) > 0) return loot;
                ItemStack silk = s.copy();
                silk.removeTagKey(TAG); // so this does not run again for it
                silk.enchant(Enchantments.SILK_TOUCH, 1);
                return new ObjectArrayList<>(b.getDrops(new LootParams.Builder(c.getLevel()).withParameter(LootContextParams.ORIGIN, c.getParam(LootContextParams.ORIGIN)).withParameter(LootContextParams.TOOL, silk)
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, by).withOptionalParameter(LootContextParams.BLOCK_ENTITY, c.getParamOrNull(LootContextParams.BLOCK_ENTITY))));
            }
            if (rank(s, Perk.SMELT) > 0 && (by == null || !by.isShiftKeyDown())) loot.replaceAll(i -> smelt(i, c.getLevel()));
            return loot;
        }

        @Override
        public Codec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }

    private static final Map<Item, ItemStack> SMELTED = new HashMap<>();
    private static RecipeManager smeltedFrom;

    /** Logs stay logs. */
    private static ItemStack smelt(ItemStack s, Level l) {
        if (s.hasTag() || s.is(ItemTags.LOGS)) return s;
        if (smeltedFrom != l.getRecipeManager()) {
            SMELTED.clear();
            smeltedFrom = l.getRecipeManager();
        }
        ItemStack to = SMELTED.computeIfAbsent(s.getItem(), i -> {
            var in = new SimpleContainer(new ItemStack(i));
            return smeltedFrom.getRecipeFor(RecipeType.SMELTING, in, l).map(r -> r.assemble(in, l.registryAccess())).orElse(ItemStack.EMPTY);
        });
        return to.isEmpty() ? s : to.copyWithCount(to.getCount() * s.getCount());
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (level(s) == 0) return;
        e.getToolTip().add(Component.translatable("sithcompanion.tool.level", level(s), String.format("%.1f", speed(s))).withStyle(ChatFormatting.GOLD));
        for (Perk p : Perk.values()) {
            int r = rank(s, p);
            if (r > 0) e.getToolTip().add(Component.literal(" ").append(p.title()).append(p.ranks > 1 ? " " + "I".repeat(r) : "").withStyle(ChatFormatting.AQUA));
        }
        if (points(s) > 0) e.getToolTip().add(Component.translatable("sithcompanion.tool.points", points(s)).withStyle(ChatFormatting.GREEN));
    }

    private ToolTuning() {}
}

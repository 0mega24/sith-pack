package dev.omega.sithcompanion.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.gregtechceu.gtceu.api.GTValues;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.logging.LogUtils;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.shadowsoffire.apotheosis.adventure.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.adventure.socket.SocketHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;

/**
 * Small marks on items, a badge on tooltips, sparkles on ripe crops and a low fire overlay. Each has its switch in sithcompanion-client.toml.
 * One rule for the marks: top left says what it is, top right how good (tier, longer, better), bottom right how much (count, level),
 * bottom left what fits in. The rarity is behind the item.
 */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class Looks {
    private static final String[] MEKANISM = {"basic", "advanced", "elite", "ultimate", "absolute", "supreme", "cosmic", "infinite"};
    private static final int[] MEKANISM_COLORS = {0x5FD38D, 0xFF6B6B, 0x6BB5FF, 0xC77DFF, 0xFFB347, 0xFF5E5E, 0x8AF5FF, 0xFFFFFF};
    private static final String[] ESSENCE = {"inferium", "prudentium", "tertium", "imperium", "supremium", "insanium"};
    private static final int[] ESSENCE_COLORS = {0xB8D42A, 0x3FC46B, 0xF29A35, 0x35B6F2, 0xF24343, 0xB45CFF};
    private static final Pattern CELL = Pattern.compile("(?:^|_)(\\d+[kmg])(?:_|$)");
    private static final int DARK = 0xFF15121A;

    private record Text(FormattedCharSequence line, int color) {
        Text(String s, int color) {
            this(Component.literal(s).getVisualOrderText(), 0xFF000000 | color);
        }
    }

    private static final Text NO_TIER = new Text(FormattedCharSequence.EMPTY, 0), PLUS = new Text("+", 0xFFFFFF), BETTER = new Text("\u25B2", 0x55FF55);
    private static final Map<Item, Text> TIERS = new HashMap<>();

    /** White, solid in the middle, gone at the edge. */
    private static final ResourceLocation GLOW = Companion.id("textures/gui/rarity.png");

    /** What is drawn on one stack. rarity: 0 for none. sockets: the color of each gem, 0 for an empty one. */
    private record Marks(TextureAtlasSprite effect, Text level, ItemStack longer, boolean more, int rarity, int[] sockets, ItemStack inside, boolean better) {}

    private record Key(Item item, CompoundTag tag) {}

    /** By content, because EMI makes a new stack for each frame. One second, because better depends on what the player wears. */
    private static final Cache<Key, Marks> MARKS = CacheBuilder.newBuilder().maximumSize(2000).expireAfterWrite(1, TimeUnit.SECONDS).build();
    /** The stack of the slot that is being drawn. Only there is an item one to put on. */
    private static ItemStack slot = ItemStack.EMPTY;

    private Looks() {}

    /** A connected model (LDLib) forgets the layer that its file asks for. */
    @Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Glass {
        private Glass() {}

        @SubscribeEvent
        public static void layer(FMLClientSetupEvent e) {
            e.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(ForgeRegistries.BLOCKS.getValue(Companion.id("crownglass")), RenderType.translucent()));
            // McJtyLib has a setting for each color of its screens but never applies them: it forgot to register the listener.
            if (ModList.get().isLoaded("mcjtylib")) e.enqueueWork(() -> {
                try {
                    Class.forName("mcjty.lib.base.StyleConfig").getMethod("updateColors").invoke(null);
                } catch (ReflectiveOperationException x) {
                    LogUtils.getLogger().warn("The screens of McJtyLib keep their own colors", x);
                }
            });
        }
    }

    // ---- what a stack is

    /** Null for most stacks: the tags that matter are asked by name first, a backpack is never read. */
    private static Marks marks(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        boolean known = tag != null && (tag.contains("Potion") || tag.contains("CustomPotionEffects") || tag.contains("brewKey") || tag.contains("affix_data")
            || tag.contains("entity") && tag.contains("type") || stack.is(Items.SPAWNER));
        if (!known && !stack.isDamageableItem()) return null;
        Marks m = MARKS.getIfPresent(new Key(stack.getItem(), tag));
        if (m == null) MARKS.put(new Key(stack.getItem(), tag == null ? null : tag.copy()), m = read(stack));
        return m;
    }

    private static Marks read(ItemStack stack) {
        List<MobEffectInstance> effects = stack.hasTag() ? PotionUtils.getMobEffects(stack) : List.of();
        if (effects.isEmpty() && ModList.get().isLoaded("botania")) effects = Brews.effects(stack);
        MobEffectInstance first = effects.isEmpty() ? null : effects.get(0);
        var rarity = AffixHelper.getRarity(stack);
        var gems = SocketHelper.getGems(stack);
        int[] sockets = new int[Math.min(SocketHelper.getSockets(stack), 5)];
        for (int i = 0; i < sockets.length; i++) if (i < gems.size() && gems.get(i).isValid()) sockets[i] = 0xFF000000 | gems.get(i).rarity().get().getColor().getValue();
        return new Marks(first == null ? null : Minecraft.getInstance().getMobEffectTextures().get(first.getEffect()),
            first == null || first.getAmplifier() < 1 ? null : new Text(Books.roman(first.getAmplifier() + 1), 0xFFFFFF),
            first != null && String.valueOf(ForgeRegistries.POTIONS.getKey(PotionUtils.getPotion(stack))).contains(":long_") ? new ItemStack(Items.CLOCK) : ItemStack.EMPTY, effects.size() > 1,
            rarity.isBound() ? 0xFFFFFF & rarity.get().getColor().getValue() : 0, sockets, inside(stack), better(stack));
    }

    /** Botania keeps its effects in a brew. */
    private static final class Brews {
        static List<MobEffectInstance> effects(ItemStack stack) {
            return stack.getItem() instanceof vazkii.botania.api.brew.BrewItem b && b.getBrew(stack) != null ? b.getBrew(stack).getPotionEffects(stack) : List.of();
        }
    }

    /** The egg of the mob in a spawner, the comb of the bee in a cage. */
    private static ItemStack inside(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return ItemStack.EMPTY;
        if (stack.is(Items.SPAWNER)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getCompound("BlockEntityTag").getCompound("SpawnData").getCompound("entity").getString("id"));
            Item egg = id == null || !ForgeRegistries.ENTITY_TYPES.containsKey(id) ? null : ForgeSpawnEggItem.fromEntityType(ForgeRegistries.ENTITY_TYPES.getValue(id));
            return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
        }
        if (!tag.contains("entity") || !tag.contains("type") || !ForgeRegistries.ITEMS.getKey(stack.getItem()).getNamespace().equals("productivebees")) return ItemStack.EMPTY;
        ItemStack comb = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("productivebees", "configurable_honeycomb")));
        if (!comb.isEmpty()) comb.getOrCreateTagElement("EntityTag").putString("type", tag.getString("type"));
        return comb;
    }

    /**
     * Armor against what is worn, a sword or an axe against the same kind in the hand. Affixes and enchantments cannot be compared by a number: an item that
     * has fewer enchantment levels, or no higher rarity than one with affixes, gets no arrow.
     */
    private static boolean better(ItemStack stack) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;
        EquipmentSlot at = LivingEntity.getEquipmentSlotForItem(stack);
        ItemStack mine = player.getItemBySlot(at.isArmor() ? at : EquipmentSlot.MAINHAND);
        boolean same = at.isArmor() ? stack.getItem() instanceof ArmorItem && (mine.isEmpty() || mine.getItem() instanceof ArmorItem)
            : stack.getItem() instanceof SwordItem && mine.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem && mine.getItem() instanceof AxeItem;
        if (!same || rank(mine) >= 0 && rank(stack) <= rank(mine) || enchantments(stack) < enchantments(mine)) return false;
        return score(stack, at) > score(mine, at) + .01;
    }

    private static int rank(ItemStack stack) {
        var r = AffixHelper.getRarity(stack);
        return r.isBound() ? r.get().ordinal() : -1;
    }

    private static int enchantments(ItemStack stack) {
        return EnchantmentHelper.getEnchantments(stack).values().stream().mapToInt(i -> i).sum();
    }

    private static double score(ItemStack stack, EquipmentSlot at) {
        double damage = 0, speed = 4, armor = 0;
        for (Map.Entry<Attribute, AttributeModifier> m : stack.getAttributeModifiers(at).entries()) {
            if (m.getValue().getOperation() != AttributeModifier.Operation.ADDITION) continue;
            double v = m.getValue().getAmount();
            if (m.getKey() == Attributes.ATTACK_DAMAGE) damage += v;
            else if (m.getKey() == Attributes.ATTACK_SPEED) speed += v;
            else if (m.getKey() == Attributes.ARMOR || m.getKey() == Attributes.ARMOR_TOUGHNESS) armor += v;
        }
        return at.isArmor() ? armor : damage * speed;
    }

    private static Text tier(ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        String mod = id.getNamespace(), name = id.getPath();
        String volts = stack.getTags().map(t -> t.location()).filter(t -> t.getNamespace().equals("gtceu") && t.getPath().startsWith("circuits/")).map(t -> t.getPath().substring(9)).findFirst()
            .orElse(mod.equals("gtceu") && name.contains("_") ? name.substring(0, name.indexOf('_')) : "");
        for (int i = 0; i < GTValues.VN.length; i++) if (GTValues.VN[i].equalsIgnoreCase(volts)) return new Text(GTValues.VN[i], GTValues.VC[i] & 0xFFFFFF);
        if (mod.startsWith("mek")) for (int i = 0; i < MEKANISM.length; i++) if (name.startsWith(MEKANISM[i] + "_")) return new Text(Books.roman(i + 1), MEKANISM_COLORS[i]);
        if (mod.startsWith("mystical")) for (int i = 0; i < ESSENCE.length; i++) if (name.startsWith(ESSENCE[i] + "_")) return new Text(Books.roman(i + 1), ESSENCE_COLORS[i]);
        Matcher cell = CELL.matcher(name);
        return (mod.contains("ae2") || mod.equals("megacells")) && cell.find() ? new Text(cell.group(1), 0xB9D9FF) : NO_TIER;
    }

    // ---- drawing

    /** The letters of a whole EMI list are drawn at once: 90 single ones took 4 ms of each frame. */
    private static final MultiBufferSource.BufferSource LIST = MultiBufferSource.immediate(new BufferBuilder(4096));
    private static boolean list;
    /** The buffer that gets a flat item of the EMI list right now. Other threads fill other buffers. */
    public static volatile BufferBuilder flat;

    public static void list(boolean start) {
        list = start;
        if (!start) LIST.endBatch();
    }

    public static void behind(GuiGraphics g, ItemStack stack, int x, int y) {
        slot = stack;
        Marks m = Config.GEAR_MARKS.get() ? marks(stack) : null;
        if (m == null || m.rarity == 0) return;
        RenderSystem.enableBlend();
        g.setColor((m.rarity >> 16 & 255) / 255F, (m.rarity >> 8 & 255) / 255F, (m.rarity & 255) / 255F, 1);
        g.blit(GLOW, x, y, 16, 16, 0, 0, 64, 64, 64, 64);
        g.setColor(1, 1, 1, 1);
    }

    public static void onTop(GuiGraphics g, Font font, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        Text tier = Config.TIER_MARKS.get() ? TIERS.computeIfAbsent(stack.getItem(), i -> tier(stack)) : NO_TIER;
        Marks m = marks(stack);
        boolean potion = m != null && m.effect != null && Config.POTION_MARKS.get(), gear = m != null && m.sockets.length > 0 && Config.GEAR_MARKS.get();
        boolean better = m != null && m.better && stack == slot && Config.BETTER_ARROW.get();
        if (potion) {
            RenderSystem.enableBlend();
            g.blit(x - 1, y - 1, 170, 9, 9, m.effect);
            if (!m.longer.isEmpty()) small(g, m.longer, x + 9, y - 1, 8);
        }
        if (m != null && !m.inside.isEmpty() && Config.CONTENT_MARKS.get()) small(g, m.inside, x - 1, y - 1, 9);
        if (gear) g.drawManaged(() -> sockets(g, m.sockets, x, y));
        MultiBufferSource to = list ? LIST : g.bufferSource();
        if (tier != NO_TIER) write(g, font, tier, x + 16, y, true, to);
        if (better) write(g, font, BETTER, x + 16, y, true, to);
        if (potion) {
            boolean stacks = stack.getItem() instanceof ArrowItem; // the count is bottom right
            if (m.level != null) write(g, font, m.level, stacks ? x : x + 16, y + 16 - 8 * dot(), !stacks, to);
            if (m.more && m.longer.isEmpty()) write(g, font, PLUS, x + 16, y, true, to);
        }
        if (!list && (potion || better || tier != NO_TIER)) g.flush();
    }

    private static void sockets(GuiGraphics g, int[] gems, int x, int y) {
        float d = dot();
        g.pose().pushPose();
        g.pose().translate(x, y + 16, 180);
        g.pose().scale(d, d, 1);
        for (int i = 0; i < gems.length; i++) {
            int top = -6 - i * 6;
            boolean full = gems[i] != 0;
            g.fill(0, top, 6, top + 6, DARK);
            g.fill(1, top + 1, 5, top + 5, full ? gems[i] : 0xFFB8B8C4);
            g.fill(full ? 1 : 2, top + (full ? 1 : 2), full ? 3 : 4, top + (full ? 3 : 4), full ? 0xA0FFFFFF : 0xFF3A3A44);
        }
        g.pose().popPose();
    }

    /** Half a pixel of an item, on whole pixels of the screen. */
    private static float dot() {
        double gui = Minecraft.getInstance().getWindow().getGuiScale();
        return (float) (Math.max(1, Math.floor(gui / 2)) / gui);
    }

    private static void write(GuiGraphics g, Font font, Text t, float x, float y, boolean right, MultiBufferSource to) {
        float d = dot();
        g.pose().pushPose();
        g.pose().translate(x, y, 190);
        g.pose().scale(d, d, 1);
        int left = right ? -font.width(t.line) : 1;
        Matrix4f at = g.pose().last().pose();
        // Not drawInBatch8xOutline: that one changes the layer for each text, so nothing could be batched.
        for (int i = 0; i < 9; i++) if (i != 4) font.drawInBatch(t.line, left + i % 3 - 1, i / 3 - 1, DARK, false, at, to, Font.DisplayMode.NORMAL, 0, 0xF000F0);
        font.drawInBatch(t.line, left, 0, t.color, false, at, to, Font.DisplayMode.NORMAL, 0, 0xF000F0);
        g.pose().popPose();
    }

    private static void small(GuiGraphics g, ItemStack stack, float x, float y, float size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 100);
        g.pose().scale(size / 16, size / 16, size / 16);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
    }

    // ---- tooltips

    private record Badge(int color, ItemStack item, Component name) {
        static Badge of(String mod, int color, String item) {
            return new Badge(color, new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(item))), Component.literal(ModList.get().getModContainerById(mod).map(m -> m.getModInfo().getDisplayName()).orElse(mod)));
        }
    }

    private static final Map<String, Badge> BADGES = new HashMap<>();

    private static Badge badge(ItemStack stack) {
        if (stack.isEmpty() || !Config.MOD_BADGE.get()) return null;
        String mod = stack.getItem().getCreatorModId(stack);
        return mod == null ? null : BADGES.computeIfAbsent(mod, m -> switch (m) {
            case "botania" -> Badge.of(m, 0x57C24A, "botania:lexicon");
            case "gtceu" -> Badge.of(m, 0x9FB4C8, "gtceu:terminal");
            case "ae2" -> Badge.of(m, 0x9B7BE0, "ae2:fluix_crystal");
            case "mekanism" -> Badge.of(m, 0x3FD0A8, "mekanism:configurator");
            case "bloodmagic" -> Badge.of(m, 0xD02030, "bloodmagic:weakbloodorb");
            case "ars_nouveau" -> Badge.of(m, 0xB070F0, "ars_nouveau:source_gem");
            case "mysticalagriculture" -> Badge.of(m, 0x7FE0E8, "mysticalagriculture:prosperity_shard");
            case "draconicevolution" -> Badge.of(m, 0x8A4FE0, "draconicevolution:draconium_core");
            case "powah" -> Badge.of(m, 0xE8A030, "powah:capacitor_basic");
            case "apotheosis" -> Badge.of(m, 0xC060F0, "apotheosis:gem_dust");
            case "quark" -> Badge.of(m, 0xC89B5A, "minecraft:crafting_table");
            default -> null;
        });
    }

    /** The badge says the mod already. */
    @SubscribeEvent
    static void lines(RenderTooltipEvent.GatherComponents e) {
        Badge b = badge(e.getItemStack());
        var all = e.getTooltipElements();
        if (b != null && all.size() > 1) all.subList(1, all.size()).removeIf(l -> l.left().map(x -> x.getString().equals(b.name.getString())).orElse(false)); // the first is the item name
    }

    @SubscribeEvent
    static void tooltip(RenderTooltipEvent.Color e) {
        Badge b = badge(e.getItemStack());
        Marks m = Config.GEAR_MARKS.get() ? marks(e.getItemStack()) : null;
        boolean rare = m != null && m.rarity != 0;
        if (b == null && !rare) return;
        int c = rare ? m.rarity : b.color;
        e.setBorderStart(0xFF000000 | c);
        e.setBorderEnd(0xFF000000 | c >> 1 & 0x7F7F7F);
        if (rare) e.setBackgroundEnd(0xF0000000 | c >> 2 & 0x3F3F3F);
        if (b == null) return;
        int high = e.getComponents().size() == 1 ? -2 : 0;
        for (ClientTooltipComponent t : e.getComponents()) high += t.getHeight();
        int left = e.getX() - 2, right = left + e.getFont().width(b.name) + 16, top = e.getY() + high + 3;
        if (top + 13 > e.getGraphics().guiHeight()) top = e.getY() - 16; // no room below
        GuiGraphics g = e.getGraphics();
        g.pose().pushPose();
        g.pose().translate(0, 0, 419);
        g.fill(left, top, right, top + 13, 0xFF000000 | c >> 1 & 0x7F7F7F);
        g.fill(left + 1, top + 1, right - 1, top + 12, 0xFF000000 | c >> 2 & 0x3F3F3F);
        g.drawString(e.getFont(), b.name, left + 13, top + 3, 0xFFFFFF);
        small(g, b.item, left + 1, top + 1, 11);
        g.pose().popPose();
        g.flush();
    }

    // ---- in the world

    @SubscribeEvent
    static void fire(RenderBlockScreenEffectEvent e) {
        if (e.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE && Config.LOW_FIRE.get()) e.getPoseStack().translate(0, -.14, 0);
    }

    /** Looks at 60 blocks around the player in each tick, so a field costs the same as one plant. */
    @SubscribeEvent
    static void sparkle(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.isPaused() || !Config.CROP_SPARKLES.get()) return;
        RandomSource r = mc.level.random;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 60; i++) {
            p.setWithOffset(mc.player.blockPosition(), r.nextInt(17) - 8, r.nextInt(5) - 2, r.nextInt(17) - 8);
            if (ripe(mc.level.getBlockState(p)))
                mc.level.addParticle(ParticleTypes.WAX_OFF, p.getX() + .2 + r.nextFloat() * .6, p.getY() + .5 + r.nextFloat() * .6, p.getZ() + .2 + r.nextFloat() * .6, 0, .6, 0);
        }
    }

    /** Crops, wart and berries of all mods: a plant that has an age, at its last one. A stem stays when it is done. */
    public static boolean ripe(BlockState s) {
        if (!(s.getBlock() instanceof BushBlock || s.getBlock() instanceof CocoaBlock) || s.getBlock() instanceof StemBlock) return false;
        for (Property<?> q : s.getProperties()) if (q instanceof IntegerProperty age && q.getName().equals("age")) return age.getPossibleValues().stream().allMatch(v -> v <= s.getValue(age));
        return false;
    }
}

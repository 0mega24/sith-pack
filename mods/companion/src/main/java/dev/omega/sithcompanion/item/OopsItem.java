package dev.omega.sithcompanion.item;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.block.FountainBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

/** Takes back the last block you broke or placed. Five times, then it needs a night of sleep. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public class OopsItem extends Item {
    private static final int USES = 6; // the last point of durability stays, so it never breaks

    /**
     * What to put back, and what the player owes for it. The world pays nothing twice: an undo of a broken
     * block takes its drops and its experience, an undo of a placed block returns that one item.
     */
    private record Step(ResourceKey<Level> dim, BlockPos pos, BlockState now, BlockState back, boolean placed, List<ItemStack> owe, int xp, ItemStack refund, long at) {}

    private static final Map<Player, Step> LAST = new WeakHashMap<>();

    public OopsItem() {
        super(new Properties().durability(USES));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broke(BlockEvent.BreakEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level) || e.isCanceled()) return;
        BlockState s = e.getState();
        // the other half of a door or bed would be missing, and the contents of a chest are gone
        if (s.hasBlockEntity() || twoBlocks(s)) {
            LAST.remove(p);
            return;
        }
        boolean free = p.isCreative() || !s.canHarvestBlock(level, e.getPos(), p);
        // a guess, for mods that hand out the drops in their own way; dropped() knows better
        List<ItemStack> owe = free ? List.of() : Block.getDrops(s, level, e.getPos(), null, p, p.getMainHandItem());
        LAST.put(p, new Step(level.dimension(), e.getPos().immutable(), s.getFluidState().createLegacyBlock(), s, false, owe, p.isCreative() ? 0 : e.getExpToDrop(), ItemStack.EMPTY, level.getGameTime()));
    }

    /** What a block really drops. Loot is random, so a second roll can say something else. */
    public static void dropped(Entity by, ServerLevel level, BlockPos pos, List<ItemStack> drops) {
        if (!(by instanceof ServerPlayer p)) return;
        Step s = LAST.get(p);
        if (s == null || s.placed || s.at != level.getGameTime() || s.dim != level.dimension() || !s.pos.equals(pos)) return;
        LAST.put(p, new Step(s.dim, s.pos, s.now, s.back, false, drops.stream().map(ItemStack::copy).toList(), s.xp, s.refund, s.at));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level) || e.isCanceled()) return;
        BlockState s = e.getPlacedBlock();
        ItemStack used = ItemStack.EMPTY;
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack held = p.getItemInHand(h);
            if (used.isEmpty() && held.getItem() instanceof BlockItem b && b.getBlock() == s.getBlock()) used = held.copyWithCount(1);
        }
        if (e instanceof BlockEvent.EntityMultiPlaceEvent || s.hasBlockEntity() || twoBlocks(s) || used.isEmpty() || !e.getBlockSnapshot().getReplacedBlock().canBeReplaced()) {
            LAST.remove(p);
            return;
        }
        LAST.put(p, new Step(level.dimension(), e.getPos().immutable(), s, e.getBlockSnapshot().getReplacedBlock(), true, List.of(), 0,
            p.isCreative() ? ItemStack.EMPTY : used, level.getGameTime()));
    }

    private static boolean twoBlocks(BlockState s) {
        return s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || s.hasProperty(BlockStateProperties.BED_PART) || s.getBlock() instanceof DoublePlantBlock;
    }

    /** The placed block is still whole: no slice eaten, no layer added. Numbers that neighbours set do not count. */
    private static boolean untouched(BlockState was, BlockState now) {
        return now.getBlock() == was.getBlock() && was.getProperties().stream().allMatch(x -> !(x instanceof IntegerProperty)
            || x == BlockStateProperties.POWER || x == BlockStateProperties.DISTANCE || now.getValue(x).equals(was.getValue(x)));
    }

    /** Undoes the last step. Returns the key of the message. */
    public static String undo(ServerPlayer p) {
        Step s = LAST.get(p);
        ServerLevel level = p.serverLevel();
        if (s == null || s.dim != level.dimension() || level.getGameTime() - s.at > Config.OOPS_SECONDS.get() * 20) return "nothing";
        BlockState now = level.getBlockState(s.pos);
        if (s.placed ? !untouched(s.now, now) : !now.canBeReplaced()) return "changed";
        if (!s.back.canSurvive(level, s.pos)) return "changed";
        if (!pay(p, s)) return "drops";
        LAST.remove(p);
        level.setBlockAndUpdate(s.pos, s.back);
        if (!s.refund.isEmpty()) ItemHandlerHelper.giveItemToPlayer(p, s.refund.copy());
        level.playSound(null, s.pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 1, 0.7F);
        return "done";
    }

    /** Takes the drops back, from the pockets and from the ground. Takes nothing when some are missing. */
    private static boolean pay(ServerPlayer p, Step s) {
        if (FountainBlock.points(p) < s.xp) return false;
        List<ItemStack> from = new ArrayList<>();
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) from.add(inv.getItem(i));
        List<ItemEntity> ground = p.level().getEntitiesOfClass(ItemEntity.class, new AABB(s.pos).inflate(4));
        ground.forEach(g -> from.add(g.getItem()));
        for (boolean take : new boolean[] {false, true}) {
            int[] left = from.stream().mapToInt(ItemStack::getCount).toArray();
            for (ItemStack o : s.owe) {
                int need = o.getCount();
                for (int i = 0; i < left.length && need > 0; i++) {
                    if (!ItemStack.isSameItemSameTags(from.get(i), o)) continue;
                    int n = Math.min(need, left[i]);
                    left[i] -= n;
                    need -= n;
                }
                if (need > 0) return false;
            }
            if (take) for (int i = 0; i < left.length; i++) from.get(i).setCount(left[i]);
        }
        ground.forEach(g -> {
            if (g.getItem().isEmpty()) g.discard();
            else g.setItem(g.getItem().copy());
        });
        inv.setChanged();
        if (s.xp > 0) p.giveExperiencePoints(-s.xp);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player by, InteractionHand hand) {
        ItemStack stack = by.getItemInHand(hand);
        if (by instanceof ServerPlayer p) {
            String said = stack.getDamageValue() >= USES - 1 && !p.isCreative() ? "tired" : undo(p);
            if (said.equals("done") && !p.isCreative()) stack.setDamageValue(stack.getDamageValue() + 1);
            p.displayClientMessage(Component.translatable("sithcompanion.oops." + said), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @SubscribeEvent
    public static void slept(PlayerWakeUpEvent e) {
        if (e.getEntity().level().isClientSide || e.wakeImmediately() || e.updateLevel()) return; // got up before the morning
        Inventory inv = e.getEntity().getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(Companion.OOPS.get())) inv.getItem(i).setDamageValue(0);
    }
}

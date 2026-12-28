package dev.omega.sithcompanion.machine;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.client.MachineShow;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** One controller for all big machines. The shape never changes: the weakest of the tier blocks decides the tier, and the frame shows it. */
public class BigMachine extends WorkableElectricMultiblockMachine implements IMachineLife, IInteractedMachine {
    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(BigMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    /** The order of the casings in the block state of a hatch. */
    private static final List<String> IDS = List.of("storm", "horizon", "core", "wringer", "tree", "crown", "maw", "lotus", "spire", "conf");

    public final Design design;
    @Persisted
    @DescSynced
    private int look;
    private long measured = -1;
    /** Parts of the weakest tier in the machine: what the next tier costs. */
    private int weakest;
    /** Every complete machine, and the places its moving parts fill. */
    private static final Map<BigMachine, LongSet> FIELDS = new WeakHashMap<>();

    public BigMachine(IMachineBlockEntity holder, String id) {
        super(holder);
        design = Design.of(id);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** 1 is the weakest tier. A coil can be swapped in a complete machine, so the server looks again before each recipe. */
    public int grade() {
        if (getLevel() instanceof ServerLevel level && isFormed() && measured != level.getGameTime()) {
            measured = level.getGameTime();
            int now = measure(level);
            if (now != look) {
                look = now;
                dress(level, now);
            }
        }
        return Math.max(1, look);
    }

    private int measure(ServerLevel level) {
        Block[] parts = design.parts();
        int low = parts.length;
        weakest = 0;
        for (BlockPos p : places("part")) {
            if (!level.isLoaded(p)) continue;
            Block b = level.getBlockState(p).getBlock();
            for (int i = 0; i < low; i++) {
                if (parts[i] != b) continue;
                if (i + 1 < low) weakest = 0;
                low = i + 1;
                weakest++;
            }
        }
        return low;
    }

    /** How many parts to replace for the next tier. Asks for grade() first. */
    public int weakest() {
        return weakest;
    }

    /** With better tier blocks in the hand: a click swaps them in, as many as the inventory has. Everything else opens the screen as always. */
    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int to = List.of(design.parts()).indexOf(Block.byItem(player.getItemInHand(hand).getItem()));
        if (to < 1 || isFormed() && to < look || player.isShiftKeyDown() || !MachineOwner.canOpenOwnerMachine(player, this)) return InteractionResult.PASS;
        if (!(world instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        int[] n = swap(level, places("part"), design.parts(), to, player);
        if (n[0] + n[1] == 0) return InteractionResult.PASS;
        measured = -1;
        grade();
        level.playSound(null, pos, design.parts()[to].defaultBlockState().getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1, .8F);
        player.displayClientMessage(Component.translatable(n[1] == 0 ? "sithcompanion.swap.all" : "sithcompanion.swap.some", n[0], n[0] + n[1], n[1]), true);
        return InteractionResult.CONSUME;
    }

    /** One new block out of the inventory, one old block into it. Never a downgrade, never a gap. Gives: how many it swapped, how many are left. */
    public static int[] swap(ServerLevel level, List<BlockPos> places, Block[] parts, int to, Player player) {
        List<Block> lower = List.of(parts).subList(0, to);
        int done = 0, left = 0;
        for (BlockPos p : places) {
            if (!level.isLoaded(p)) continue;
            Block old = level.getBlockState(p).getBlock();
            if (!lower.contains(old)) continue;
            if (!level.mayInteract(player, p) || !player.isCreative() && !take(player.getInventory(), parts[to])) {
                left++;
                continue;
            }
            quietly(level, p, parts[to].defaultBlockState());
            if (!player.isCreative()) ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(old));
            done++;
        }
        return new int[] {done, left};
    }

    /** Past Level.setBlock: there GregTech would break up the machine and lose what it works on. */
    private static void quietly(ServerLevel level, BlockPos p, BlockState now) {
        BlockState was = level.getBlockState(p);
        level.getChunkAt(p).setBlockState(p, now, false);
        level.sendBlockUpdated(p, was, now, Block.UPDATE_CLIENTS);
    }

    /** Hatches for mana and source take the casing of the machine, as those of GregTech do. */
    private void clothe(ServerLevel level, boolean on) {
        int casing = on ? IDS.indexOf(design.id) + 1 : 0;
        for (BlockPos p : places("hatch")) {
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(Tank.CASING) && s.getValue(Tank.CASING) != casing) quietly(level, p, s.setValue(Tank.CASING, casing));
        }
    }

    private static boolean take(Inventory from, Block what) {
        for (int i = 0; i < from.getContainerSize(); i++) {
            ItemStack s = from.getItem(i);
            if (!s.is(what.asItem()) || s.hasTag()) continue;
            s.shrink(1);
            return true;
        }
        return false;
    }

    private void dress(ServerLevel level, int look) {
        for (Design.Role r : design.roles) {
            if (!"frame".equals(r.k())) continue;
            int want = look == 0 ? 0 : r.l()[look - 1];
            for (int i = 0; i < r.p().length; i += 3) {
                BlockPos p = place(r.p()[i], r.p()[i + 1], r.p()[i + 2]);
                if (!level.isLoaded(p)) continue;
                BlockState s = level.getBlockState(p);
                if (s.getBlock() instanceof FrameBlock && s.getValue(FrameBlock.LOOK) != want)
                    level.setBlock(p, s.setValue(FrameBlock.LOOK, want), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** Fills the space of the moving parts, or empties it again. */
    private void field(ServerLevel level, boolean on) {
        LongSet was = on ? null : FIELDS.remove(this);
        LongSet all = was != null ? was : new LongOpenHashSet();
        if (was == null) for (int i = 0; i < design.field.length; i += 3) all.add(place(design.field[i], design.field[i + 1], design.field[i + 2]).asLong());
        if (on) FIELDS.put(this, all);
        BlockState to = on ? Companion.FIELD.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
        for (long l : all) {
            BlockPos p = BlockPos.of(l);
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (on ? s.canBeReplaced() && !s.is(to.getBlock()) : s.is(Companion.FIELD.get()) && !holds(level, p)) level.setBlock(p, to, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    static boolean holds(ServerLevel level, BlockPos p) {
        for (Map.Entry<BigMachine, LongSet> e : FIELDS.entrySet())
            if (e.getKey().getLevel() == level && !e.getKey().isInValid() && e.getValue().contains(p.asLong())) return true;
        return false;
    }

    @Override
    public void onMachineRemoved() {
        if (!(getLevel() instanceof ServerLevel level)) return;
        field(level, false);
        clothe(level, false);
    }

    /** Where hatches for mana and source stand: any place of the plain casing. Looked up when the machine is complete. */
    private List<BlockPos> tanks = List.of();

    private List<Tank> tanks(String kind, boolean output) {
        List<Tank> out = new ArrayList<>();
        for (BlockPos p : tanks) if (getLevel().isLoaded(p) && getLevel().getBlockEntity(p) instanceof Tank t && t.kind().equals(kind) && t.output() == output) out.add(t);
        return out;
    }

    /** How much of it stands in the input hatches. */
    public long stock(String kind) {
        return tanks(kind, false).stream().mapToLong(Tank::held).sum();
    }

    /** How much the output hatches can still take. */
    public long room(String kind) {
        return tanks(kind, true).stream().mapToLong(t -> t.most() - t.held()).sum();
    }

    public void drain(String kind, long n) {
        for (Tank t : tanks(kind, false)) {
            int k = (int) Math.min(n, t.held());
            t.change(-k);
            n -= k;
        }
    }

    public void fill(String kind, long n) {
        for (Tank t : tanks(kind, true)) {
            int k = (int) Math.min(n, t.most() - t.held());
            t.change(k);
            n -= k;
        }
    }

    /** From the plan to the world, also for a machine on its side or upside down. */
    public BlockPos place(int x, int y, int z) {
        return RelativeDirection.offsetPos(getPos(), getFrontFacing(), getUpwardsFacing(), false, y, -x, -z);
    }

    public List<BlockPos> places(String kind) {
        List<BlockPos> out = new ArrayList<>();
        for (Design.Role r : design.roles)
            if (kind.equals(r.k()) || kind.equals(r.b()[0]))
                for (int i = 0; i < r.p().length; i += 3) out.add(place(r.p()[i], r.p()[i + 1], r.p()[i + 2]));
        return out;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!(getLevel() instanceof ServerLevel level)) return;
        // GregTech would switch each frame block with every recipe, and a lit coil loses the color of its metal. The light shows the work
        activeBlocks = LongSets.EMPTY_SET;
        look = measure(level);
        dress(level, look);
        field(level, true);
        clothe(level, true);
        tanks = places("hatch").stream().filter(p -> level.getBlockEntity(p) instanceof Tank).toList();
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        look = 0;
        // GregTech still watches the blocks now. One tick later it does not, and a change starts no new check.
        if (getLevel() instanceof ServerLevel level) level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> {
            if (isFormed()) return;
            field(level, false);
            if (level.isLoaded(getPos())) dress(level, 0);
            clothe(level, false);
        }));
    }

    /** After a power cut GregTech stops a big machine until somebody starts it by hand. These start again when the power is back. */
    @Override
    public void notifyStatusChanged(RecipeLogic.Status before, RecipeLogic.Status now) {
        super.notifyStatusChanged(before, now);
        if (before == RecipeLogic.Status.WAITING && now == RecipeLogic.Status.SUSPEND && !recipeLogic.isSuspendAfterFinish() && getLevel() instanceof ServerLevel level)
            level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> recipeLogic.setWorkingEnabled(true)));
    }

    /** GregTech sleeps until an item changes. Mana and source are no items: look again four times a second. */
    @Override
    public boolean keepSubscribing() {
        return true;
    }

    @Override
    public void clientTick() {
        super.clientTick();
        if (isFormed()) MachineShow.see(this);
    }

    /** What the client shows: 0 when there is nothing to show. */
    public int look() {
        return isFormed() ? look : 0;
    }
}

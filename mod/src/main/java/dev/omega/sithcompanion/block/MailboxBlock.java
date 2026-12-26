package dev.omega.sithcompanion.block;

import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.omega.sithcompanion.Companion;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** Hands items to open quests and pays out the item rewards of the player who placed it. */
public class MailboxBlock extends BaseEntityBlock {
    public static final BooleanProperty FLAG = BlockStateProperties.POWERED;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public MailboxBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(FLAG, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(HorizontalDirectionalBlock.FACING, FLAG);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return RenderShape.MODEL;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (by instanceof Player p && level.getBlockEntity(pos) instanceof Tile t) t.setOwner(p.getUUID());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof Tile t)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty()) {
            ItemStack left = t.hand(held.copy(), false);
            boolean took = left.getCount() < held.getCount();
            if (took) player.setItemInHand(hand, left);
            level.playSound(null, pos, took ? SoundEvents.ITEM_FRAME_ADD_ITEM : SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 1, 1);
            player.displayClientMessage(Component.translatable(took ? "sithcompanion.mailbox.sent" : "sithcompanion.mailbox.unwanted"), true);
            return InteractionResult.CONSUME;
        }
        t.collect();
        int n = 0;
        for (int i = 0; i < t.out.getSlots(); i++) {
            ItemStack s = t.out.extractItem(i, 64, false);
            n += s.getCount();
            if (!s.isEmpty()) ItemHandlerHelper.giveItemToPlayer(player, s);
        }
        player.displayClientMessage(Component.translatable(n > 0 ? "sithcompanion.mailbox.collected" : "sithcompanion.mailbox.empty", n), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState s) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Tile t ? ItemHandlerHelper.calcRedstoneFromInventory(t.out) : 0;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        if (!state.is(now.getBlock()) && level.getBlockEntity(pos) instanceof Tile t) {
            for (int i = 0; i < t.out.getSlots(); i++) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), t.out.getStackInSlot(i));
        }
        super.onRemove(state, level, pos, now, moved);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return new Tile(p, s);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Companion.MAILBOX_TILE.get(), (l, p, s, t) -> {
            if (l.getGameTime() % 40 == 0) t.collect();
        });
    }

    public static class Tile extends BlockEntity {
        final ItemStackHandler out = new ItemStackHandler(27) {
            @Override
            protected void onContentsChanged(int slot) {
                changed();
            }
        };
        /** Slot 0 takes items for quests, the rest is the output. */
        private final LazyOptional<IItemHandler> items = LazyOptional.of(() -> new IItemHandler() {
            @Override
            public int getSlots() {
                return out.getSlots() + 1;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return slot == 0 ? ItemStack.EMPTY : out.getStackInSlot(slot - 1);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return slot == 0 ? hand(stack, simulate) : stack;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return slot == 0 ? ItemStack.EMPTY : out.extractItem(slot - 1, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 64;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == 0;
            }
        });
        @Nullable
        private UUID owner;

        public Tile(BlockPos p, BlockState s) {
            super(Companion.MAILBOX_TILE.get(), p, s);
        }

        public void setOwner(UUID id) {
            owner = id;
            setChanged();
        }

        @Nullable
        private TeamData team() {
            ServerQuestFile file = ServerQuestFile.INSTANCE;
            if (owner == null || file == null || level == null || level.isClientSide || !FTBTeamsAPI.api().isManagerLoaded()) return null;
            return FTBTeamsAPI.api().getManager().getTeamForPlayerID(owner).map(file::getOrCreateTeamData).orElse(null);
        }

        /** Gives the items to every open quest that wants them. Returns what is left. */
        public ItemStack hand(ItemStack stack, boolean simulate) {
            TeamData team = team();
            if (team == null || team.isLocked() || stack.isEmpty()) return stack;
            for (Task t : ServerQuestFile.INSTANCE.getAllTasks()) {
                if (t instanceof ItemTask i && i.test(stack) && team.canStartTasks(t.getQuest()) && inOrder(team, t)) {
                    stack = take(team, i, stack, simulate);
                    if (stack.isEmpty()) return ItemStack.EMPTY;
                }
            }
            return stack;
        }

        /** Like ItemTask.insert, which refuses every quest that only looks into the pockets of the player. */
        private static ItemStack take(TeamData team, ItemTask t, ItemStack stack, boolean simulate) {
            int n = (int) Math.min(stack.getCount(), t.getMaxProgress() - team.getProgress(t));
            if (n <= 0) return stack;
            if (!simulate) team.addProgress(t, n);
            return stack.copyWithCount(stack.getCount() - n);
        }

        /** Some quests take their tasks only one after the other. */
        private static boolean inOrder(TeamData team, Task t) {
            Quest q = t.getQuest();
            return !q.getRequireSequentialTasks() || q.getTasksAsList().stream().takeWhile(x -> x != t).allMatch(team::isCompleted);
        }

        /** Moves item rewards of finished quests in here. A reward that is not plain items stays in the book. */
        public void collect() {
            TeamData team = team();
            if (team == null) return;
            ServerQuestFile.INSTANCE.forAllQuests(q -> collect(team, q));
        }

        private void collect(TeamData team, Quest quest) {
            if (quest.getRewards().isEmpty() || !team.isCompleted(quest)) return;
            for (Reward r : List.copyOf(quest.getRewards())) {
                if (r.getExcludeFromClaimAll() || team.isRewardClaimed(owner, r)) continue;
                List<ItemStack> pay = new ArrayList<>();
                if (!r.automatedClaimPre(this, pay, level.random, owner, null) || pay.isEmpty() || !fits(pay)) continue;
                // the claim comes first: two mailboxes of one player can not both get it
                if (!team.markRewardAsClaimed(owner, r, System.currentTimeMillis())) continue;
                for (ItemStack s : pay) ItemHandlerHelper.insertItemStacked(out, s, false);
                r.automatedClaimPost(this, owner, null);
            }
        }

        private boolean fits(List<ItemStack> pay) {
            ItemStackHandler copy = new ItemStackHandler(out.getSlots());
            for (int i = 0; i < out.getSlots(); i++) copy.setStackInSlot(i, out.getStackInSlot(i).copy());
            for (ItemStack s : pay) if (!ItemHandlerHelper.insertItemStacked(copy, s.copy(), false).isEmpty()) return false;
            return true;
        }

        private void changed() {
            setChanged();
            if (level == null || level.isClientSide) return;
            boolean full = false;
            for (int i = 0; i < out.getSlots(); i++) full |= !out.getStackInSlot(i).isEmpty();
            BlockState s = getBlockState();
            if (s.getValue(FLAG) != full) level.setBlockAndUpdate(worldPosition, s.setValue(FLAG, full));
            level.updateNeighbourForOutputSignal(worldPosition, s.getBlock());
        }

        @Override
        protected void saveAdditional(CompoundTag t) {
            super.saveAdditional(t);
            t.put("Out", out.serializeNBT());
            if (owner != null) t.putUUID("Owner", owner);
        }

        @Override
        public void load(CompoundTag t) {
            super.load(t);
            out.deserializeNBT(t.getCompound("Out"));
            owner = t.hasUUID("Owner") ? t.getUUID("Owner") : null;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
            return cap == ForgeCapabilities.ITEM_HANDLER ? items.cast() : super.getCapability(cap, side);
        }

        @Override
        public void invalidateCaps() {
            super.invalidateCaps();
            items.invalidate();
        }
    }
}

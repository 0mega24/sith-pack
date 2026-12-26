package dev.omega.sithcompanion.block;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.PressRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** Counts items until there are enough for the next tier. With a redstone signal it takes tiers apart. */
public class PressBlock extends BaseEntityBlock {
    public PressBlock(Properties p) {
        super(p);
    }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof Tile t)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            for (int i = 0; i < 9; i++) {
                ItemStack s = t.take(0, 64, false);
                if (s.isEmpty()) break;
                ItemHandlerHelper.giveItemToPlayer(player, s);
            }
        } else {
            ItemStack left = t.insert(held.copy(), false);
            if (left.getCount() == held.getCount()) {
                player.displayClientMessage(Component.translatable("sithcompanion.press.no"), true);
                return InteractionResult.CONSUME;
            }
            player.setItemInHand(hand, left);
            level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.5F, 0.7F);
        }
        player.displayClientMessage(t.status(), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        if (!state.is(now.getBlock()) && level.getBlockEntity(pos) instanceof Tile t) {
            t.out.addAll(t.in);
            t.in.clear();
            for (ItemStack s = t.take(0, 64, false); !s.isEmpty(); s = t.take(0, 64, false)) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
        }
        super.onRemove(state, level, pos, now, moved);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return new Tile(p, s);
    }

    public static class Tile extends BlockEntity {
        private static final int KINDS = 9;
        /** It takes no more items while this many wait to be picked up. */
        private static final int FULL = 27 * 64;
        /** One entry for each kind of item; the counts go past the size of a stack. */
        private final List<ItemStack> in = new ArrayList<>();
        private final List<ItemStack> out = new ArrayList<>();
        /** Slot 0 takes items, the rest is the output. */
        private final LazyOptional<IItemHandler> items = LazyOptional.of(() -> new IItemHandler() {
            @Override
            public int getSlots() {
                return KINDS + 1;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return slot == 0 ? ItemStack.EMPTY : take(slot - 1, 64, true);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return slot == 0 ? insert(stack, simulate) : stack;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return slot == 0 ? ItemStack.EMPTY : take(slot - 1, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 64;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == 0 && recipe(stack) != null;
            }
        });

        public Tile(BlockPos p, BlockState s) {
            super(Companion.PRESS_TILE.get(), p, s);
        }

        private boolean opens() {
            return level.hasNeighborSignal(worldPosition);
        }

        @Nullable
        private PressRecipe recipe(ItemStack s) {
            return level == null ? null : opens() ? PressRecipe.unpack(level, s) : PressRecipe.pack(level, s);
        }

        /** All or nothing. Returns what is left. */
        public ItemStack insert(ItemStack s, boolean simulate) {
            PressRecipe r = recipe(s);
            if (r == null || out.size() >= KINDS || out.stream().mapToInt(ItemStack::getCount).sum() >= FULL) return s;
            // two metals with one tag count together
            ItemStack has = opens() ? null : in.stream().filter(r.item()::test).findFirst().orElse(null);
            if (!opens() && has == null && in.size() >= KINDS) return s;
            if (simulate) return ItemStack.EMPTY;
            if (opens()) {
                put(r.back(), r.back().getCount() * s.getCount());
            } else {
                int n = s.getCount() + (has == null ? 0 : has.getCount());
                in.remove(has);
                if (n % r.count() > 0) in.add(s.copyWithCount(n % r.count()));
                if (n >= r.count()) put(r.result(), n / r.count());
            }
            setChanged();
            return ItemStack.EMPTY;
        }

        private void put(ItemStack kind, int n) {
            for (ItemStack s : out) {
                if (!ItemHandlerHelper.canItemStacksStack(s, kind)) continue;
                s.grow(n);
                return;
            }
            out.add(kind.copyWithCount(n));
        }

        public ItemStack take(int i, int amount, boolean simulate) {
            if (i >= out.size() || amount <= 0) return ItemStack.EMPTY;
            ItemStack s = out.get(i);
            ItemStack got = s.copyWithCount(Math.min(amount, Math.min(s.getCount(), s.getMaxStackSize())));
            if (!simulate) {
                s.shrink(got.getCount());
                if (s.isEmpty()) out.remove(i);
                setChanged();
            }
            return got;
        }

        Component status() {
            if (in.isEmpty()) return Component.translatable("sithcompanion.press.empty");
            ItemStack last = in.get(in.size() - 1);
            PressRecipe r = PressRecipe.pack(level, last);
            return Component.translatable("sithcompanion.press.count", last.getHoverName(), last.getCount(), r == null ? "?" : r.count());
        }

        private static ListTag save(List<ItemStack> l) {
            ListTag t = new ListTag();
            for (ItemStack s : l) {
                CompoundTag c = s.copyWithCount(1).save(new CompoundTag());
                c.putInt("N", s.getCount()); // the count of a saved stack is one byte
                t.add(c);
            }
            return t;
        }

        private static void load(List<ItemStack> l, ListTag t) {
            l.clear();
            for (Tag x : t) {
                ItemStack s = ItemStack.of((CompoundTag) x);
                if (!s.isEmpty()) l.add(s.copyWithCount(((CompoundTag) x).getInt("N")));
            }
        }

        @Override
        protected void saveAdditional(CompoundTag t) {
            super.saveAdditional(t);
            t.put("In", save(in));
            t.put("Out", save(out));
        }

        @Override
        public void load(CompoundTag t) {
            super.load(t);
            load(in, t.getList("In", Tag.TAG_COMPOUND));
            load(out, t.getList("Out", Tag.TAG_COMPOUND));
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

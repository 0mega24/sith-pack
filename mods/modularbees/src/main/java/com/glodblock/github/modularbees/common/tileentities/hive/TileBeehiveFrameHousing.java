package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.caps.ItemHandlerHost;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.common.inventory.SlotListener;
import com.glodblock.github.modularbees.common.items.ItemFrame;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TileBeehiveFrameHousing extends TileBeehivePart implements ItemHandlerHost, SlotListener {

    private final MBItemInventory frames = new MBItemInventory(this, 3, s -> s.getItem() instanceof ItemFrame).setSlotLimit(1).inputOnly();

    public TileBeehiveFrameHousing(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileBeehiveFrameHousing.class, TileBeehiveFrameHousing::new, MBSingletons.MODULAR_FRAME_HOUSING), pos, state);
    }

    /** Adds the number of installed frames of each kind to {@code counts}, indexed by {@link ItemFrame.Kind#ordinal()}. */
    public void countFrames(int[] counts) {
        for (int i = 0; i < this.frames.getSlots(); i++) {
            if (this.frames.getStackInSlot(i).getItem() instanceof ItemFrame frame) {
                counts[frame.getKind().ordinal()]++;
            }
        }
    }

    /** One work cycle: every frame loses 1 durability and breaks at 0. */
    public void wearFrames() {
        boolean changed = false;
        for (int i = 0; i < this.frames.getSlots(); i++) {
            var stack = this.frames.getStackInSlot(i);
            if (stack.getItem() instanceof ItemFrame) {
                stack.setDamageValue(stack.getDamageValue() + 1);
                if (stack.getDamageValue() >= stack.getMaxDamage()) {
                    this.frames.setStackInSlot(i, ItemStack.EMPTY);
                }
                changed = true;
            }
        }
        if (changed) {
            this.markDirty();
        }
    }

    @Override
    public void onChange(IItemHandler inv, int slot) {
        if (this.core instanceof TileModularBeehive hive) {
            hive.updateCostFrames();
        }
    }

    @Override
    public MBItemInventory getHandlerByName(String name) {
        return this.frames;
    }

    @Override
    public IItemHandler getItemInventory() {
        return this.frames;
    }

    @Override
    public void saveTag(CompoundTag data) {
        super.saveTag(data);
        data.put("frames", this.frames.serializeNBT());
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        this.frames.deserializeNBT(data.getCompound("frames"));
    }

    @Override
    public void addInventoryDrops(Level level, @NotNull BlockPos pos, List<ItemStack> drops) {
        drops.addAll(this.frames.toList());
    }

}

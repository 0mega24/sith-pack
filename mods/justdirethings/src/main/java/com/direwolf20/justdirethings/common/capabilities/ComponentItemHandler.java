package com.direwolf20.justdirethings.common.capabilities;

import com.direwolf20.justdirethings.common.items.datacomponents.NBTComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;

/**
 * Port of NeoForge's ComponentItemHandler: an item handler whose contents live in one NBT entry of the
 * parent stack. Each call reads the entry and each change writes it back, so the handler never goes stale.
 */
public class ComponentItemHandler implements IItemHandlerModifiable {
    protected final ItemStack parent;
    protected final NBTComponent<CompoundTag> component;
    protected final int size;

    public ComponentItemHandler(ItemStack parent, NBTComponent<CompoundTag> component, int size) {
        this.parent = parent;
        this.component = component;
        this.size = size;
    }

    @Override
    public int getSlots() {
        return size;
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        validateSlotIndex(slot);
        return getContents().get(slot);
    }

    @Override
    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        validateSlotIndex(slot);
        if (!isItemValid(slot, stack))
            throw new RuntimeException("Invalid stack " + stack + " for slot " + slot + ")");
        NonNullList<ItemStack> contents = getContents();
        if (!ItemStack.matches(stack, contents.get(slot)))
            updateContents(contents, stack, slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack toInsert, boolean simulate) {
        validateSlotIndex(slot);
        if (toInsert.isEmpty())
            return ItemStack.EMPTY;
        if (!isItemValid(slot, toInsert))
            return toInsert;
        NonNullList<ItemStack> contents = getContents();
        ItemStack existing = contents.get(slot);
        int insertLimit = Math.min(getSlotLimit(slot), toInsert.getMaxStackSize());
        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameTags(toInsert, existing))
                return toInsert;
            insertLimit -= existing.getCount();
        }
        if (insertLimit <= 0)
            return toInsert;
        int inserted = Math.min(insertLimit, toInsert.getCount());
        if (!simulate)
            updateContents(contents, toInsert.copyWithCount(existing.getCount() + inserted), slot);
        return toInsert.copyWithCount(toInsert.getCount() - inserted);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        validateSlotIndex(slot);
        if (amount == 0)
            return ItemStack.EMPTY;
        NonNullList<ItemStack> contents = getContents();
        ItemStack existing = contents.get(slot);
        if (existing.isEmpty())
            return ItemStack.EMPTY;
        int toExtract = Math.min(amount, existing.getMaxStackSize());
        toExtract = Math.min(toExtract, existing.getCount());
        if (!simulate)
            updateContents(contents, existing.copyWithCount(existing.getCount() - toExtract), slot);
        return existing.copyWithCount(toExtract);
    }

    @Override
    public int getSlotLimit(int slot) {
        return Item.MAX_STACK_SIZE;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems();
    }

    /** Called after a change was written to the parent stack. */
    protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
    }

    protected NonNullList<ItemStack> getContents() {
        NonNullList<ItemStack> contents = NonNullList.withSize(size, ItemStack.EMPTY);
        CompoundTag tag = component.get(parent);
        if (tag != null)
            ContainerHelper.loadAllItems(tag, contents);
        return contents;
    }

    protected void updateContents(NonNullList<ItemStack> contents, ItemStack stack, int slot) {
        ItemStack oldStack = contents.get(slot);
        contents.set(slot, stack);
        component.set(parent, ContainerHelper.saveAllItems(new CompoundTag(), contents));
        onContentsChanged(slot, oldStack, stack);
    }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= getSlots())
            throw new RuntimeException("Slot " + slot + " not in valid range - [0," + getSlots() + ")");
    }
}

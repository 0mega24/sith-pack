package com.direwolf20.justdirethings.common.containers.slots;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nonnull;

/**
 * Does the work of NeoForge's ItemHandlerCopySlot: the item handler returns copies, so the slot keeps the copy
 * that the menu changes and writes it back on setChanged.
 */
public class FuelSlot extends SlotItemHandler {
    private ItemStack cachedStack = ItemStack.EMPTY;

    public FuelSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
    }

    @Override
    @Nonnull
    public ItemStack getItem() {
        cachedStack = super.getItem().copy();
        return cachedStack;
    }

    @Override
    public void set(@Nonnull ItemStack stack) {
        //Not super.set: it calls setChanged, which calls this method
        ((IItemHandlerModifiable) getItemHandler()).setStackInSlot(getSlotIndex(), stack);
        cachedStack = stack;
    }

    @Override
    public void setChanged() {
        set(cachedStack);
    }
}

package com.glodblock.github.modularbees.common.caps;

import net.minecraft.core.Direction;
import net.minecraftforge.items.IItemHandler;

public interface ItemHandlerHost {

    default IItemHandler getItemInventory(Direction side) {
        return this.getItemInventory();
    }

    IItemHandler getItemInventory();

}

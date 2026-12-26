package com.direwolf20.justdirethings.common.items.resources;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;

public class Coal_T1 extends Item {
    public Coal_T1() {
        super(new Properties());
    }

    public int getBurnSpeedMultiplier() {
        return 2;
    }

    //1.20.1 has no furnace fuel data map; the value matches JustDireDataMaps
    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return 4800;
    }
}

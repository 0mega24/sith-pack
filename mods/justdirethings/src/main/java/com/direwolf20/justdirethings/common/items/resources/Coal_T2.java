package com.direwolf20.justdirethings.common.items.resources;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;

public class Coal_T2 extends Coal_T1 {
    public Coal_T2() {
        super();
    }

    @Override
    public int getBurnSpeedMultiplier() {
        return 4;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return 14400;
    }
}

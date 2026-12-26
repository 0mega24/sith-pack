package com.glodblock.github.modularbees.jei;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public abstract class MBRecipeCategory<R extends Recipe<Container>> implements IRecipeCategory<R> {

    protected IDrawable background;
    private final RecipeType<R> recipeType;
    private final Component title;
    private final IDrawable icon;
    private final int width;
    private final int height;

    public MBRecipeCategory(IGuiHelper helpers, RecipeType<R> recipeType, ItemLike icon, int width, int height) {
        this(helpers, recipeType, new ItemStack(icon), width, height);
    }

    public MBRecipeCategory(IGuiHelper helpers, RecipeType<R> recipeType, ItemStack icon, int width, int height) {
        this.recipeType = recipeType;
        this.title = icon.getHoverName();
        this.icon = helpers.createDrawableItemStack(icon);
        this.width = width;
        this.height = height;
    }

    @Override
    public @NotNull RecipeType<R> getRecipeType() {
        return this.recipeType;
    }

    @Override
    public @NotNull Component getTitle() {
        return this.title;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

}

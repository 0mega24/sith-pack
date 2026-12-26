package com.direwolf20.justdirethings.datagen.recipes;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Items;

public class FluidDropRecipe implements CraftingRecipe {
    private final ResourceLocation id;
    protected final BlockState input;
    protected final BlockState output;
    protected final Item catalyst;

    public FluidDropRecipe(ResourceLocation id, BlockState input, BlockState output, Item catalyst) {
        this.id = id;
        this.input = input;
        this.output = output;
        this.catalyst = catalyst;
    }

    @Override
    public RecipeType<?> getType() {
        return Registration.FLUID_DROP_RECIPE_TYPE.get();
    }

    public boolean matches(BlockState blockState, ItemStack catalystStack) {
        if (!catalystStack.is(catalyst)) return false;
        return /*blockState.getBlock() instanceof LiquidBlock liquidBlock &&*/ blockState.getFluidState().is(input.getFluidState().getType()) && blockState.getFluidState().isSource();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    public BlockState getOutput() {
        return output;
    }

    public BlockState getInput() {
        return input;
    }

    public Item getCatalyst() {
        return catalyst;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean matches(CraftingContainer pContainer, Level pLevel) {
        return false;
    }

    @Override
    public ItemStack assemble(CraftingContainer pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    /**
     * Used to determine if this recipe can fit in a grid of the given width/height
     */
    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Registration.FLUID_DROP_RECIPE_SERIALIZER.get();
    }


    public static class Serializer implements RecipeSerializer<FluidDropRecipe> {
        private static final ResourceLocation NAME = new ResourceLocation(JustDireThings.MODID, "fluiddrop");

        @Override
        public FluidDropRecipe fromJson(ResourceLocation pRecipeId, JsonObject json) {
            BlockState inputState = GooSpreadRecipe.blockStateFromJson(json, "input");
            BlockState outputState = GooSpreadRecipe.blockStateFromJson(json, "output");
            Item catalyst = GsonHelper.getAsItem(json, "catalyst");
            if (catalyst == Items.AIR) throw new JsonSyntaxException("Catalyst must not be air");

            return new FluidDropRecipe(pRecipeId, inputState, outputState, catalyst);
        }

        @Override
        public FluidDropRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            BlockState inputState = Block.stateById(pBuffer.readInt());
            BlockState outputState = Block.stateById(pBuffer.readInt());
            Item catalyst = pBuffer.readById(BuiltInRegistries.ITEM);

            return new FluidDropRecipe(pRecipeId, inputState, outputState, catalyst);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, FluidDropRecipe pRecipe) {
            pBuffer.writeInt(Block.getId(pRecipe.input));
            pBuffer.writeInt(Block.getId(pRecipe.output));
            pBuffer.writeId(BuiltInRegistries.ITEM, pRecipe.catalyst);
        }
    }
}

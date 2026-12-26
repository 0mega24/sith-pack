package com.direwolf20.justdirethings.datagen.recipes;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.blockentities.basebe.GooBlockBE_Base;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import net.minecraft.Util;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;

public class GooSpreadRecipe implements CraftingRecipe {
    private final ResourceLocation id;
    protected final BlockState input;
    protected final BlockState output;
    protected int tierRequirement;
    protected int craftingDuration;

    public GooSpreadRecipe(ResourceLocation id, BlockState input, BlockState output, int tierRequirement, int craftingDuration) {
        this.id = id;
        this.input = input;
        this.output = output;
        this.tierRequirement = tierRequirement;
        this.craftingDuration = craftingDuration;
    }

    @Override
    public RecipeType<?> getType() {
        return Registration.GOO_SPREAD_RECIPE_TYPE.get();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    public boolean matches(GooBlockBE_Base gooBlockBE_base, BlockState sourceState) {
        return sourceState.equals(input) && gooBlockBE_base.getTier() >= tierRequirement;
    }

    public BlockState getOutput() {
        return output;
    }

    public BlockState getInput() {
        return input;
    }

    public int getTierRequirement() {
        return tierRequirement;
    }

    public int getCraftingDuration() {
        return craftingDuration;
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

    // BlockState JSON of the recipe files: {"Name": ..., "Properties": ...}
    static BlockState blockStateFromJson(JsonObject json, String key) {
        return Util.getOrThrow(BlockState.CODEC.parse(JsonOps.INSTANCE, GsonHelper.getNonNull(json, key)), JsonSyntaxException::new);
    }

    static JsonElement blockStateToJson(BlockState state) {
        return Util.getOrThrow(BlockState.CODEC.encodeStart(JsonOps.INSTANCE, state), IllegalStateException::new);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Registration.GOO_SPREAD_RECIPE_SERIALIZER.get();
    }


    public static class Serializer implements RecipeSerializer<GooSpreadRecipe> {
        private static final net.minecraft.resources.ResourceLocation NAME = new ResourceLocation(JustDireThings.MODID, "goospread");

        @Override
        public GooSpreadRecipe fromJson(ResourceLocation pRecipeId, JsonObject json) {
            BlockState inputState = blockStateFromJson(json, "input");
            BlockState outputState = blockStateFromJson(json, "output");
            int tierRequirement = GsonHelper.getAsInt(json, "tierRequirement");
            int craftingDuration = GsonHelper.getAsInt(json, "craftingDuration");

            return new GooSpreadRecipe(pRecipeId, inputState, outputState, tierRequirement, craftingDuration);
        }

        @Override
        public GooSpreadRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            BlockState inputState = Block.stateById(pBuffer.readInt());
            BlockState outputState = Block.stateById(pBuffer.readInt());
            int tierRequirement = pBuffer.readInt();
            int craftingDuration = pBuffer.readInt();

            return new GooSpreadRecipe(pRecipeId, inputState, outputState, tierRequirement, craftingDuration);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, GooSpreadRecipe pRecipe) {
            pBuffer.writeInt(Block.getId(pRecipe.input));
            pBuffer.writeInt(Block.getId(pRecipe.output));
            pBuffer.writeInt(pRecipe.tierRequirement);
            pBuffer.writeInt(pRecipe.craftingDuration);
        }
    }
}

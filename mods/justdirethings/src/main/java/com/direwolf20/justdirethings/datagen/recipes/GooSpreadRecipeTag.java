package com.direwolf20.justdirethings.datagen.recipes;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.blockentities.basebe.GooBlockBE_Base;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;

public class GooSpreadRecipeTag implements CraftingRecipe {
    private final ResourceLocation id;
    protected final TagKey<Block> input;
    protected final BlockState output;
    protected int tierRequirement;
    protected int craftingDuration;

    public GooSpreadRecipeTag(ResourceLocation id, TagKey<Block> input, BlockState output, int tierRequirement, int craftingDuration) {
        this.id = id;
        this.input = input;
        this.output = output;
        this.tierRequirement = tierRequirement;
        this.craftingDuration = craftingDuration;
    }

    @Override
    public RecipeType<?> getType() {
        return Registration.GOO_SPREAD_RECIPE_TYPE_TAG.get();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    public boolean matches(GooBlockBE_Base gooBlockBE_base, BlockState sourceState) {
        return sourceState.is(input) && gooBlockBE_base.getTier() >= tierRequirement;
    }

    public BlockState getOutput() {
        return output;
    }

    public TagKey<Block> getInput() {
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

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Registration.GOO_SPREAD_RECIPE_SERIALIZER_TAG.get();
    }


    public static class Serializer implements RecipeSerializer<GooSpreadRecipeTag> {
        private static final ResourceLocation NAME = new ResourceLocation(JustDireThings.MODID, "goospread_tag");

        @Override
        public GooSpreadRecipeTag fromJson(ResourceLocation pRecipeId, JsonObject json) {
            ResourceLocation tagLocation = new ResourceLocation(GsonHelper.getAsString(GsonHelper.getAsJsonObject(json, "input"), "tag"));
            TagKey<Block> inputTag = TagKey.create(Registries.BLOCK, tagLocation);
            BlockState outputState = GooSpreadRecipe.blockStateFromJson(json, "output");
            int tierRequirement = GsonHelper.getAsInt(json, "tierRequirement");
            int craftingDuration = GsonHelper.getAsInt(json, "craftingDuration");

            return new GooSpreadRecipeTag(pRecipeId, inputTag, outputState, tierRequirement, craftingDuration);
        }

        @Override
        public GooSpreadRecipeTag fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            ResourceLocation tagLocation = pBuffer.readResourceLocation(); // Read the tag's ResourceLocation
            TagKey<Block> inputTag = TagKey.create(Registries.BLOCK, tagLocation);
            BlockState outputState = Block.stateById(pBuffer.readInt());
            int tierRequirement = pBuffer.readInt();
            int craftingDuration = pBuffer.readInt();

            return new GooSpreadRecipeTag(pRecipeId, inputTag, outputState, tierRequirement, craftingDuration);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, GooSpreadRecipeTag pRecipe) {
            pBuffer.writeResourceLocation(pRecipe.input.location()); // Write the tag's ResourceLocation
            pBuffer.writeInt(Block.getId(pRecipe.output));
            pBuffer.writeInt(pRecipe.tierRequirement);
            pBuffer.writeInt(pRecipe.craftingDuration);
        }
    }
}

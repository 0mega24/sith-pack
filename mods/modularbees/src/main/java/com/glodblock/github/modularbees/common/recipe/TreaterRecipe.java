package com.glodblock.github.modularbees.common.recipe;

import com.glodblock.github.modularbees.ModularBees;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public record TreaterRecipe(ResourceLocation id, Ingredient input, ItemStack output, float boost) implements Recipe<Container> {

    public static final ResourceLocation ID = ModularBees.id("treater_food");
    public static final RecipeType<TreaterRecipe> TYPE = RecipeType.simple(ID);
    public static final RecipeSerializer<TreaterRecipe> SERIALIZER = new Serializer();

    @Override
    public boolean matches(@NotNull Container input, @NotNull Level world) {
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container input, @NotNull RegistryAccess provider) {
        return this.getResultItem(provider).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess provider) {
        return this.output.copy();
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull String getGroup() {
        return "treater";
    }

    public boolean isValidInput(ItemStack stack) {
        return this.input.test(stack);
    }

    public static Builder builder() {
        return new Builder();
    }

    private static class Serializer implements RecipeSerializer<TreaterRecipe> {

        @Override
        public @NotNull TreaterRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json) {
            return new TreaterRecipe(
                    id,
                    Ingredient.fromJson(json.get("food")),
                    RecipeJson.readStack(GsonHelper.getAsJsonObject(json, "output")),
                    GsonHelper.getAsFloat(json, "boost")
            );
        }

        @Override
        public @Nullable TreaterRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buf) {
            return new TreaterRecipe(id, Ingredient.fromNetwork(buf), buf.readItem(), buf.readFloat());
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull TreaterRecipe recipe) {
            recipe.input.toNetwork(buf);
            buf.writeItem(recipe.output);
            buf.writeFloat(recipe.boost);
        }

    }

    public final static class Builder {

        Ingredient input;
        ItemStack output = ItemStack.EMPTY;
        float boost = 1;

        private Builder() {
            // NO-OP
        }

        public Builder input(ItemLike item) {
            this.input = Ingredient.of(item);
            return this;
        }

        public Builder input(TagKey<Item> tag) {
            this.input = Ingredient.of(tag);
            return this;
        }

        public Builder input(Ingredient input) {
            this.input = input;
            return this;
        }

        public Builder output(ItemLike item) {
            this.output = new ItemStack(item);
            return this;
        }

        public Builder output(ItemStack output) {
            this.output = output;
            return this;
        }

        public Builder boost(float boost) {
            this.boost = boost;
            return this;
        }

        public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
            if (this.input == null || this.output == null) {
                throw new NullPointerException("Input and output cannot be null! %s".formatted(id));
            }
            if (this.boost < 1) {
                throw new IllegalArgumentException("Boost must be greater than one! %s".formatted(id));
            }
            var recipe = new TreaterRecipe(id, this.input, this.output, this.boost);
            consumer.accept(new FinishedRecipe() {

                @Override
                public void serializeRecipeData(@NotNull JsonObject json) {
                    json.addProperty("boost", recipe.boost);
                    json.add("food", recipe.input.toJson());
                    json.add("output", RecipeJson.writeStack(recipe.output));
                }

                @Override
                public @NotNull ResourceLocation getId() {
                    return id;
                }

                @Override
                public @NotNull RecipeSerializer<?> getType() {
                    return SERIALIZER;
                }

                @Nullable
                @Override
                public JsonObject serializeAdvancement() {
                    return null;
                }

                @Nullable
                @Override
                public ResourceLocation getAdvancementId() {
                    return null;
                }

            });
        }

    }

}

package com.glodblock.github.modularbees.common.recipe;

import com.glodblock.github.modularbees.ModularBees;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

public record ElectrodeRecipe(ResourceLocation id, ItemStack electrode, float power) implements Recipe<Container> {

    public static final ResourceLocation ID = ModularBees.id("overclocker_electrode");
    public static final RecipeType<ElectrodeRecipe> TYPE = RecipeType.simple(ID);
    public static final RecipeSerializer<ElectrodeRecipe> SERIALIZER = new Serializer();
    private static IdentityHashMap<Item, ElectrodeRecipe> CACHE = null;

    @Override
    public boolean matches(@NotNull Container input, @NotNull Level level) {
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container input, @NotNull RegistryAccess provider) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess provider) {
        return ItemStack.EMPTY;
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
        return "electrode";
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Map<Item, ElectrodeRecipe> getCache(@NotNull Level world) {
        if (CACHE == null) {
            CACHE = new IdentityHashMap<>();
            var recipes = world.getRecipeManager().getAllRecipesFor(ElectrodeRecipe.TYPE);
            for (var recipe : recipes) {
                CACHE.put(recipe.electrode().getItem(), recipe);
            }
        }
        return CACHE;
    }

    @SubscribeEvent
    public static void onReload(OnDatapackSyncEvent event) {
        CACHE = null;
    }

    private static class Serializer implements RecipeSerializer<ElectrodeRecipe> {

        @Override
        public @NotNull ElectrodeRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json) {
            return new ElectrodeRecipe(
                    id,
                    RecipeJson.readStack(GsonHelper.getAsJsonObject(json, "electrode")),
                    GsonHelper.getAsFloat(json, "power")
            );
        }

        @Override
        public @Nullable ElectrodeRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buf) {
            return new ElectrodeRecipe(id, buf.readItem(), buf.readFloat());
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull ElectrodeRecipe recipe) {
            buf.writeItem(recipe.electrode);
            buf.writeFloat(recipe.power);
        }

    }

    public final static class Builder {

        ItemStack electrode;
        float power = 1;

        private Builder() {
            // NO-OP
        }

        public Builder input(ItemLike item) {
            this.electrode = new ItemStack(item);
            return this;
        }

        public Builder power(float power) {
            this.power = power;
            return this;
        }

        public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
            if (this.electrode == null) {
                throw new NullPointerException("Input cannot be null! ID: %s".formatted(id));
            }
            if (this.power < 1) {
                throw new IllegalArgumentException("Power must be greater than one! ID: %s".formatted(id));
            }
            var recipe = new ElectrodeRecipe(id, this.electrode, this.power);
            consumer.accept(new FinishedRecipe() {

                @Override
                public void serializeRecipeData(@NotNull JsonObject json) {
                    json.add("electrode", RecipeJson.writeStack(recipe.electrode));
                    json.addProperty("power", recipe.power);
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

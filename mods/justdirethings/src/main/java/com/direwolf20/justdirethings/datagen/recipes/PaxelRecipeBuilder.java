package com.direwolf20.justdirethings.datagen.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import com.direwolf20.justdirethings.setup.Registration;
import com.google.gson.JsonObject;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;


public class PaxelRecipeBuilder implements RecipeBuilder {
    @Nullable
    private String group;

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final Item result;
    private final NonNullList<Ingredient> ingredients = NonNullList.create();
    private final Map<String, CriterionTriggerInstance> criteria = new LinkedHashMap<>();

    public PaxelRecipeBuilder(Ingredient template, Ingredient base, Ingredient addition, Item result) {
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    public static PaxelRecipeBuilder shapeless(Ingredient template, Ingredient base, Ingredient addition, Item result) {
        return new PaxelRecipeBuilder(template, base, addition, result);
    }

    public PaxelRecipeBuilder requires(TagKey<Item> pTag) {
        return this.requires(Ingredient.of(pTag));
    }

    public PaxelRecipeBuilder requires(ItemLike pItem) {
        return this.requires(pItem, 1);
    }

    public PaxelRecipeBuilder requires(ItemLike pItem, int pQuantity) {
        for (int i = 0; i < pQuantity; ++i) {
            this.requires(Ingredient.of(pItem));
        }

        return this;
    }

    public PaxelRecipeBuilder requires(Ingredient pIngredient) {
        return this.requires(pIngredient, 1);
    }

    public PaxelRecipeBuilder requires(Ingredient pIngredient, int pQuantity) {
        for (int i = 0; i < pQuantity; ++i) {
            this.ingredients.add(pIngredient);
        }

        return this;
    }

    public PaxelRecipeBuilder unlockedBy(String pName, CriterionTriggerInstance pCriterion) {
        this.criteria.put(pName, pCriterion);
        return this;
    }

    public PaxelRecipeBuilder group(@Nullable String pGroupName) {
        this.group = pGroupName;
        return this;
    }

    @Override
    public Item getResult() {
        return ItemStack.EMPTY.getItem();
    }

    @Override
    public void save(Consumer<FinishedRecipe> pRecipeOutput, ResourceLocation pId) {
        this.ensureValid(pId);
        Advancement.Builder advancement$builder = Advancement.Builder.recipeAdvancement()
                .parent(ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(pId))
                .rewards(AdvancementRewards.Builder.recipe(pId))
                .requirements(RequirementsStrategy.OR);
        this.criteria.forEach(advancement$builder::addCriterion);
        pRecipeOutput.accept(new Result(pId, this.template, this.base, this.addition, this.result, advancement$builder,
                pId.withPrefix("recipes/" + RecipeCategory.MISC.getFolderName() + "/")));
    }

    public record Result(ResourceLocation id, Ingredient template, Ingredient base, Ingredient addition, Item result,
                         Advancement.Builder advancement, ResourceLocation advancementId) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.add("template", template.toJson());
            json.add("base", base.toJson());
            json.add("addition", addition.toJson());
            JsonObject resultJson = new JsonObject();
            resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result).toString());
            json.add("result", resultJson);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return Registration.PAXEL_RECIPE_SERIALIZER.get();
        }

        @Override
        public JsonObject serializeAdvancement() {
            return advancement.serializeToJson();
        }

        @Override
        public ResourceLocation getAdvancementId() {
            return advancementId;
        }
    }

    private void ensureValid(ResourceLocation pId) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + pId);
        }
    }
}

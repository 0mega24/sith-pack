package com.direwolf20.justdirethings.datagen.recipes;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.common.items.tools.basetools.BaseAxe;
import com.direwolf20.justdirethings.common.items.tools.basetools.BasePickaxe;
import com.direwolf20.justdirethings.common.items.tools.basetools.BaseShovel;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraftforge.common.ForgeHooks;

import java.util.function.BiConsumer;
import java.util.stream.Stream;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class PaxelRecipe implements SmithingRecipe {
    private final ResourceLocation id;
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final ItemStack result;

    public PaxelRecipe(ResourceLocation id, Ingredient template, Ingredient base, Ingredient addition, ItemStack result) {
        this.id = id;
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.SMITHING;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return this.template.test(container.getItem(0)) && this.base.test(container.getItem(1)) && this.addition.test(container.getItem(2));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack pickaxe = container.getItem(0);
        ItemStack axe = container.getItem(1);
        ItemStack shovel = container.getItem(2);
        ItemStack result = getResultItem(registryAccess);

        if (isTemplateIngredient(pickaxe) && pickaxe.getItem() instanceof ToggleableTool pickaxetoggleableTool) {
            for (Ability ability : pickaxetoggleableTool.getAbilities()) {
                if (ToggleableTool.hasUpgrade(pickaxe, ability))
                    JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(ability).set(result, true);
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (isBaseIngredient(axe) && axe.getItem() instanceof ToggleableTool axetoggleableTool) {
            for (Ability ability : axetoggleableTool.getAbilities()) {
                if (ToggleableTool.hasUpgrade(axe, ability))
                    JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(ability).set(result, true);
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (isAdditionIngredient(shovel) && shovel.getItem() instanceof ToggleableTool shoveltoggleableTool) {
            for (Ability ability : shoveltoggleableTool.getAbilities()) {
                if (ToggleableTool.hasUpgrade(shovel, ability))
                    JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(ability).set(result, true);
            }
        } else {
            return ItemStack.EMPTY;
        }

        // Transfer and combine enchantments from pickaxe, axe, and shovel
        Map<Enchantment, Integer> pickaxeEnchantments = EnchantmentHelper.getEnchantments(pickaxe);
        Map<Enchantment, Integer> axeEnchantments = EnchantmentHelper.getEnchantments(axe);
        Map<Enchantment, Integer> shovelEnchantments = EnchantmentHelper.getEnchantments(shovel);

        // Apply combined enchantments to the result
        Map<Enchantment, Integer> enchantments = new LinkedHashMap<>(EnchantmentHelper.getEnchantments(result));
        // A set to store the already applied enchantments for compatibility checks
        Set<Enchantment> appliedEnchantments = new HashSet<>();

        // Helper function to check and add enchantments while ensuring compatibility
        BiConsumer<Map<Enchantment, Integer>, String> addEnchantments = (itemEnchantments, toolName) -> {
            itemEnchantments.forEach((enchantment, level) -> {
                // Ensure the enchantment is compatible with already applied enchantments
                if (appliedEnchantments.stream().allMatch(existing -> existing.isCompatibleWith(enchantment))) {
                    enchantments.put(enchantment, level); // Add the enchantment to the result
                    appliedEnchantments.add(enchantment); // Track the added enchantment
                } else {
                    System.out.println("Skipping incompatible enchantment from " + toolName + ": " + enchantment);
                }
            });
        };

        // Add enchantments from each tool with compatibility checks
        addEnchantments.accept(pickaxeEnchantments, "pickaxe");
        addEnchantments.accept(axeEnchantments, "axe");
        addEnchantments.accept(shovelEnchantments, "shovel");
        EnchantmentHelper.setEnchantments(enchantments, result);

        return result;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.getItem() instanceof BasePickaxe;
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return stack.getItem() instanceof BaseAxe;
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return stack.getItem() instanceof BaseShovel;
    }

    public Ingredient getTemplate() {
        return template;
    }

    public Ingredient getBase() {
        return base;
    }

    public Ingredient getAddition() {
        return addition;
    }

    public ItemStack getResult() {
        return result.copy();
    }

    @Override
    public boolean isIncomplete() {
        return Stream.of(this.template, this.base, this.addition).anyMatch(ForgeHooks::hasNoElements);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Registration.PAXEL_RECIPE_SERIALIZER.get();
    }


    public static class Serializer implements RecipeSerializer<PaxelRecipe> {
        private static final ResourceLocation NAME = new ResourceLocation(JustDireThings.MODID, "paxel");

        @Override
        public PaxelRecipe fromJson(ResourceLocation pRecipeId, JsonObject json) {
            Ingredient template = Ingredient.fromJson(GsonHelper.getNonNull(json, "template"));
            Ingredient base = Ingredient.fromJson(GsonHelper.getNonNull(json, "base"));
            Ingredient addition = Ingredient.fromJson(GsonHelper.getNonNull(json, "addition"));
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            return new PaxelRecipe(pRecipeId, template, base, addition, result);
        }

        @Override
        public PaxelRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient template = Ingredient.fromNetwork(pBuffer);
            Ingredient base = Ingredient.fromNetwork(pBuffer);
            Ingredient addition = Ingredient.fromNetwork(pBuffer);
            ItemStack result = pBuffer.readItem();
            return new PaxelRecipe(pRecipeId, template, base, addition, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, PaxelRecipe pRecipe) {
            pRecipe.template.toNetwork(pBuffer);
            pRecipe.base.toNetwork(pBuffer);
            pRecipe.addition.toNetwork(pBuffer);
            pBuffer.writeItem(pRecipe.result);
        }
    }
}

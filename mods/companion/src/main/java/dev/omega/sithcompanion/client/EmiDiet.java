package dev.omega.sithcompanion.client;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;
import dev.emi.emi.runtime.EmiTagKey;
import dev.omega.sithcompanion.mixin.TagEmiIngredientAccessor;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * EMI keeps every recipe of the pack in memory, and made a new stack for each item of each tag in each recipe: 800,000 of them, and
 * 300,000 copies of tags like {Damage:0}. Equal ones are shared here. EMI forgets all when recipes are loaded again, and so does this.
 */
public final class EmiDiet {
    public static final Map<EmiTagKey<?>, List<EmiStack>> TAGS = new ConcurrentHashMap<>();
    public static final Map<CompoundTag, CompoundTag> NBT = new ConcurrentHashMap<>();

    private EmiDiet() {}

    public static CompoundTag share(CompoundTag tag) {
        CompoundTag known = NBT.get(tag);
        if (known != null) return known;
        CompoundTag own = tag.copy();
        known = NBT.putIfAbsent(own, own);
        return known != null ? known : own;
    }

    /** Does this recipe use up all its items? EMI asks the recipe once for each item of each slot. A plain recipe only gives back what the item itself leaves, like a bucket. */
    public static boolean nothingLeft(List<EmiIngredient> input, CraftingRecipe recipe) {
        boolean plain = recipe.getClass() == ShapedRecipe.class || recipe.getClass() == ShapelessRecipe.class;
        if (plain && input.stream().noneMatch(i -> i.getEmiStacks().stream().anyMatch(EmiDiet::leaves))) return true;
        // What is left is written into the stacks, so this recipe needs its own.
        for (EmiIngredient i : input)
            if (i instanceof TagEmiIngredient) ((TagEmiIngredientAccessor) i).sithcompanion$stacks(i.getEmiStacks().stream().map(EmiStack::copy).toList());
        return false;
    }

    private static boolean leaves(EmiStack s) {
        ItemStack stack = s.getItemStack();
        return stack.hasCraftingRemainingItem();
    }
}

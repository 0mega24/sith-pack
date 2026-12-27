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

    /**
     * What does each item of this recipe leave in the grid? EMI asks the recipe, with all its slots filled, once for each item of each slot.
     * A plain recipe only gives back what the item itself leaves, like a bucket, so the item is asked here. Returns false for other recipes.
     */
    public static boolean remainders(List<EmiIngredient> input, CraftingRecipe recipe) {
        boolean plain = recipe.getClass() == ShapedRecipe.class || recipe.getClass() == ShapelessRecipe.class;
        for (EmiIngredient i : input) {
            if (plain && i.getEmiStacks().stream().noneMatch(EmiDiet::leaves)) continue;
            // What is left is written into the stacks, so this recipe needs its own.
            if (i instanceof TagEmiIngredient) ((TagEmiIngredientAccessor) i).sithcompanion$stacks(i.getEmiStacks().stream().map(EmiStack::copy).toList());
            if (!plain) continue;
            for (EmiStack s : i.getEmiStacks()) {
                ItemStack left = leaves(s) ? s.getItemStack().getCraftingRemainingItem() : ItemStack.EMPTY;
                if (!left.isEmpty()) s.setRemainder(EmiStack.of(left));
            }
        }
        return plain;
    }

    private static boolean leaves(EmiStack s) {
        return s.getItemStack().hasCraftingRemainingItem();
    }
}

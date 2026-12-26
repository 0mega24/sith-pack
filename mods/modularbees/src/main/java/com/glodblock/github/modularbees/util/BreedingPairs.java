package com.glodblock.github.modularbees.util;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiPredicate;

public final class BreedingPairs {

    private BreedingPairs() {
    }

    /**
     * First pair of indexes i &lt; j (list order) whose bee types have a breeding recipe, or null.
     * The same species twice is a valid pair when a recipe needs it.
     */
    @Nullable
    public static int[] firstPair(List<String> types, BiPredicate<String, String> hasRecipe) {
        for (int i = 0; i < types.size(); i++) {
            for (int j = i + 1; j < types.size(); j++) {
                if (hasRecipe.test(types.get(i), types.get(j))) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

}

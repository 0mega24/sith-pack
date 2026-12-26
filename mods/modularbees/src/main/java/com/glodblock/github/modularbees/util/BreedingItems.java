package com.glodblock.github.modularbees.util;

import java.util.Set;
import java.util.function.Predicate;

public final class BreedingItems {

    private BreedingItems() {
    }

    /**
     * @param entries  raw ProductiveBees breedingItem values: "#tag" or an item id
     * @param inTag    tests the item against a tag id (without the "#")
     */
    public static boolean accepts(String id, boolean flower, Set<String> entries, Predicate<String> inTag) {
        if (flower || entries.contains(id)) {
            return true;
        }
        for (var entry : entries) {
            if (entry.startsWith("#") && inTag.test(entry.substring(1))) {
                return true;
            }
        }
        return false;
    }

}

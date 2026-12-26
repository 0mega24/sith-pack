package com.glodblock.github.modularbees.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BreedingPairsTest {

    private static final Set<String> RECIPES = Set.of("a|b", "c|c", "a|d");

    private static int[] find(String... bees) {
        return BreedingPairs.firstPair(List.of(bees), (x, y) -> RECIPES.contains(x + "|" + y) || RECIPES.contains(y + "|" + x));
    }

    @Test
    void firstMatchInListOrder() {
        // (0,2) "a|d" comes before (1,2) "b|d" never matches; (0,1) "a|b" is first
        assertArrayEquals(new int[]{0, 1}, find("a", "b", "d"));
        assertArrayEquals(new int[]{0, 2}, find("a", "x", "d"));
    }

    @Test
    void noMatch() {
        assertNull(find("a", "x", "y"));
        assertNull(find("a"));
    }

    @Test
    void sameSpeciesTwice() {
        assertArrayEquals(new int[]{1, 3}, find("a", "c", "x", "c"));
        assertNull(find("a", "c"));
    }

}

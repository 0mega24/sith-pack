package com.glodblock.github.modularbees.util;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BreedingItemsTest {

    // "#..." is a tag, anything else an item id: the ProductiveBees breedingItem format
    private static final Set<String> ENTRIES = Set.of("minecraft:diamond", "#forge:gems/emerald");

    private static boolean accepts(String id, boolean flower, String... tagMembers) {
        var tags = Set.of(tagMembers);
        return BreedingItems.accepts(id, flower, ENTRIES, tags::contains);
    }

    @Test
    void flowersAlwaysPass() {
        assertTrue(accepts("minecraft:poppy", true));
    }

    @Test
    void listedItemIdPasses() {
        assertTrue(accepts("minecraft:diamond", false));
    }

    @Test
    void listedTagPassesByMembership() {
        assertTrue(accepts("minecraft:emerald", false, "forge:gems/emerald"));
        assertFalse(accepts("minecraft:emerald", false));
    }

    @Test
    void otherItemsFail() {
        assertFalse(accepts("minecraft:stick", false, "minecraft:logs"));
    }

}

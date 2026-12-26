package com.glodblock.github.modularbees.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinkMathTest {

    private static final String OVERWORLD = "minecraft:overworld";

    @Test
    void sameDimensionAtRangeIsIn() {
        assertTrue(LinkMath.inRange(OVERWORLD, 0, 0, 0, OVERWORLD, 32, 0, 0, 32));
    }

    @Test
    void sameDimensionPastRangeIsOut() {
        assertFalse(LinkMath.inRange(OVERWORLD, 0, 0, 0, OVERWORLD, 33, 0, 0, 32));
    }

    @Test
    void distanceIsEuclidean() {
        assertFalse(LinkMath.inRange(OVERWORLD, 0, 0, 0, OVERWORLD, 20, 20, 20, 32));
        assertTrue(LinkMath.inRange(OVERWORLD, 0, 0, 0, OVERWORLD, 18, 18, 18, 32));
    }

    @Test
    void otherDimensionIsOut() {
        assertFalse(LinkMath.inRange(OVERWORLD, 0, 0, 0, "minecraft:the_nether", 0, 0, 0, 32));
    }

}

package com.glodblock.github.modularbees.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpgradeMathTest {

    private static final double EPS = 1e-9;

    @Test
    void discountScalesWithUpgrades() {
        assertEquals(0.4, UpgradeMath.timeDiscount(0.2, 2), EPS);
        assertEquals(0, UpgradeMath.timeDiscount(0.2, 0), EPS);
    }

    @Test
    void rawDiscountIsNotClamped() {
        assertEquals(2.0, UpgradeMath.rawDiscount(0.2, 10), EPS);
    }

    @Test
    void discountIsClamped() {
        assertEquals(0.9, UpgradeMath.timeDiscount(0.2, 10), EPS);
    }

    @Test
    void tickSpeedIsFiniteAndPositive() {
        assertEquals(1 / 0.6, UpgradeMath.tickSpeed(0.2, 2), EPS);
        assertEquals(10, UpgradeMath.tickSpeed(0.2, 10), EPS);
    }

    @Test
    void weightedCountAddsRacksByStrength() {
        assertEquals(10.25, UpgradeMath.weightedCount(4, new int[] {5, 5, 5}, new double[] {0.6, 0.4, 0.25}), EPS);
    }

    @Test
    void weightedCountWithoutRacksIsCore() {
        assertEquals(4, UpgradeMath.weightedCount(4, new int[0], new double[] {0.6}), EPS);
    }

    @Test
    void weightedCountIgnoresRacksWithoutStrength() {
        assertEquals(7, UpgradeMath.weightedCount(4, new int[] {5, 5}, new double[] {0.6}), EPS);
    }

}

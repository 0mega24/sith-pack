package com.glodblock.github.modularbees.util;

public final class UpgradeMath {

    public static final double MAX_TIME_DISCOUNT = 0.9;

    private UpgradeMath() {
    }

    public static double rawDiscount(double timeBonus, double timeUpgrades) {
        return timeBonus * timeUpgrades;
    }

    public static double timeDiscount(double timeBonus, double timeUpgrades) {
        return Math.max(0, Math.min(MAX_TIME_DISCOUNT, rawDiscount(timeBonus, timeUpgrades)));
    }

    public static double tickSpeed(double timeBonus, double timeUpgrades) {
        return 1 / (1 - timeDiscount(timeBonus, timeUpgrades));
    }

    // Racks without a strength entry count 0: the structure check caps racks, this is only a guard.
    public static double weightedCount(int core, int[] rackCounts, double[] strength) {
        double sum = core;
        for (int i = 0; i < rackCounts.length && i < strength.length; i++) {
            sum += rackCounts[i] * strength[i];
        }
        return sum;
    }

}

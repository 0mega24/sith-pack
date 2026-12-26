package com.glodblock.github.modularbees.util;

/**
 * Hive multipliers from the sum of all installed frames.
 *
 * @param combs    comb output multiplier
 * @param honey    honey output multiplier
 * @param unbound  fraction of normal comb output made by bees with no bound flower
 * @param mutation chance per working bee and cycle to make an offspring comb
 */
public record FrameEffects(double combs, double honey, double unbound, double mutation) {

    public static final FrameEffects NONE = new FrameEffects(1, 1, 0, 0);

    public static FrameEffects of(int honeyFrames, int resilientFrames, int mutationFrames,
                                  double combPerHoney, double honeyPerHoney, double unboundPerResilient, double mutationPerFrame) {
        return new FrameEffects(
                Math.pow(combPerHoney, honeyFrames),
                1 + (honeyPerHoney - 1) * honeyFrames,
                Math.min(1, unboundPerResilient * resilientFrames),
                Math.min(1, mutationPerFrame * mutationFrames));
    }

    /** Cost factor of {@code n} frames: factor^n, never below {@code floor} so a cost cannot reach zero. */
    public static double costMultiplier(int n, double factor, double floor) {
        return Math.max(floor, Math.pow(factor, n));
    }

    /** Electrode damage after frames: rounded, at least 1 so an electrode always wears. */
    public static int wearDamage(int damage, double multiplier) {
        return Math.max(1, (int) Math.round(damage * multiplier));
    }

    /** {@code base * multiplier} rounded up; the epsilon stops float noise (7.000000000000001) from adding 1. */
    public static int scaledCeil(int base, double multiplier) {
        return (int) Math.ceil(base * multiplier - 1e-9);
    }

}

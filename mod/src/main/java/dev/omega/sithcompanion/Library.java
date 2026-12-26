package dev.omega.sithcompanion;

/** What a level costs in an enchantment library. */
public final class Library {
    public static final int TOP = 64;
    private static final int BEND = 16;

    /** Doubles up to level 16 like the original, then grows by the same amount for each level. */
    public static int points(int level) {
        if (level <= 0) return 0;
        return level <= BEND ? 1 << level - 1 : (1 << BEND - 1) * (1 + level - BEND);
    }

    /** The highest level that so many points buy. */
    public static int level(double points) {
        int l = 0;
        while (l < TOP && points(l + 1) <= points) l++;
        return l;
    }

    private Library() {}
}

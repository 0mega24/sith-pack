package com.glodblock.github.modularbees.util;

public final class LinkMath {

    private LinkMath() {
        // NO-OP
    }

    public static boolean inRange(String dimA, int ax, int ay, int az, String dimB, int bx, int by, int bz, int range) {
        if (!dimA.equals(dimB)) {
            return false;
        }
        // long: squared int deltas can overflow
        long dx = (long) ax - bx;
        long dy = (long) ay - by;
        long dz = (long) az - bz;
        return dx * dx + dy * dy + dz * dz <= (long) range * range;
    }

}

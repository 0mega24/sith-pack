package dev.omega.sithcompanion.client;

import com.hollingsworth.arsnouveau.client.ClientInfo;

/** When was a sky block of Ars Nouveau last drawn? */
public final class SkySeen {
    private static long last = System.nanoTime();

    private SkySeen() {}

    public static void now() {
        last = System.nanoTime();
    }

    /** Also true once at the start: a sky block cannot be drawn before the picture for it is made. */
    public static boolean lately() {
        return ClientInfo.skyRenderTarget == null || System.nanoTime() - last < 1_000_000_000L;
    }
}

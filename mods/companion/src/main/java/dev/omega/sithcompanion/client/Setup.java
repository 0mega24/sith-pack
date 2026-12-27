package dev.omega.sithcompanion.client;

import java.util.concurrent.CompletableFuture;

public final class Setup {
    /** Done when all mods have set themselves up. */
    public static final CompletableFuture<Void> DONE = new CompletableFuture<>();

    private Setup() {}
}

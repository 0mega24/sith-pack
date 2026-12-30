package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Writes pictures of the map to disk while the game goes on. JourneyMap did it between two frames, and each took up to 140 ms. */
public final class MapSaver {
    private static final Logger LOG = LoggerFactory.getLogger("Sith Companion");
    private static final Map<Path, CompletableFuture<Void>> WRITING = new ConcurrentHashMap<>();
    /** Is JourneyMap forgetting old parts of the map between two frames right now? Only for the render thread. */
    public static boolean forgetting;

    private MapSaver() {}

    /** Takes a copy, so the caller may throw the picture away. */
    public static void save(Path file, NativeImage picture) {
        NativeImage copy = new NativeImage(picture.format(), picture.getWidth(), picture.getHeight(), false);
        copy.copyFrom(picture);
        WRITING.compute(file, (f, before) -> {
            var now = (before == null ? CompletableFuture.<Void>completedFuture(null) : before).thenRunAsync(() -> write(f, copy), Util.ioPool());
            now.whenComplete((x, e) -> WRITING.remove(f, now));
            return now;
        });
    }

    /** Before a picture is read: the newest one may still be on its way. */
    public static void await(Path file) {
        var writing = WRITING.isEmpty() ? null : WRITING.get(file);
        if (writing != null) writing.join();
    }

    private static void write(Path file, NativeImage picture) {
        try (picture) {
            Files.createDirectories(file.getParent());
            Path part = file.resolveSibling(file.getFileName() + ".new"); // JourneyMap looks for this name after a crash
            picture.writeToFile(part);
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException e) {
            LOG.error("Cannot save the map picture {}", file, e);
        }
    }
}

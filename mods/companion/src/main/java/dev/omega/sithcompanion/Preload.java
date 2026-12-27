package dev.omega.sithcompanion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPInputStream;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The game loads 50,000 classes at the start, and most of them on one thread while the others wait. Free cores load them ahead of it here,
 * in the order of a recorded start (tools/classes.py). A class is only loaded, never initialized, so nothing of a mod runs early.
 *
 * The list leaves out classes that load while Mixin holds its lock, and their children. A thread that holds such a class and waits for the
 * lock would stop the game.
 */
final class Preload {
    private static final Logger LOG = LogManager.getLogger("Sith Companion");
    private static final int STEP = 8;

    /** Nobody else needs this class, so it is safe to wait with it until Mixin has prepared everything and gives the lock free. */
    private static final class Gate {}

    private Preload() {}

    static void start() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("sithcompanion-classes.txt.gz");
        int threads = Math.min(6, Runtime.getRuntime().availableProcessors() / 2);
        if (!FMLEnvironment.dist.isClient() || threads < 2 || !Files.exists(file)) return;
        List<String> names;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(file))))) {
            names = r.lines().toList();
        } catch (IOException e) {
            LOG.warn("Classes are not loaded ahead", e);
            return;
        }
        ClassLoader game = Preload.class.getClassLoader();
        AtomicInteger next = new AtomicInteger();
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                Gate.class.getName();
                for (int at; (at = next.getAndAdd(STEP)) < names.size();)
                    for (String name : names.subList(at, Math.min(at + STEP, names.size()))) {
                        try {
                            Class.forName(name, false, game);
                        } catch (ClassNotFoundException | LinkageError | RuntimeException e) {
                            // The list is from another version of a mod. The game loads what it needs itself.
                        }
                    }
            }, "Sith Companion classes " + i);
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            t.start();
        }
    }
}

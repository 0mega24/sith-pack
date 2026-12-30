package dev.omega.sithcompanion;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge opens each jar in mods/ to look for plugins of the launcher, opens it again to load the mod, and never closes the first one.
 * An open jar keeps its table of files in memory: 90 MB for this pack, on clients and servers.
 * A jar inside a jar is worse: it is unpacked into memory whole, once to look at it, twice to load it, and also if another one is used instead.
 */
final class JarDiet {
    private static final Logger LOG = LoggerFactory.getLogger("Sith Companion");

    private JarDiet() {}

    /** Closes the first one of each mod that was opened twice. After the last mod has loaded. */
    static void close() {
        try {
            FileSystemProvider union = FileSystemProvider.installedProviders().stream().filter(p -> p.getScheme().equals("union")).findFirst().orElseThrow();
            Map<String, FileSystem> open = Peek.get(union, "fileSystems");

            // The path of a jar -> the one its mod reads from
            Map<String, FileSystem> used = new HashMap<>();
            for (var info : ModList.get().getModFiles()) {
                Path root = info.getFile().getSecureJar().getRootPath();
                // A jar that is also a plugin of the launcher may still be read through the first one.
                if (root.getFileSystem().provider() == union && !Files.exists(info.getFile().findResource("META-INF/services/cpw.mods.modlauncher.api.ITransformationService")))
                    used.put(info.getFile().getFilePath().toAbsolutePath().normalize().toUri().getPath(), root.getFileSystem());
            }
            // The jars that classes come from: the game's own list of modules, with those below it
            Set<FileSystem> loaded = new HashSet<>();
            for (var layers = new ArrayDeque<>(List.of(FMLLoader.getGameLayer())); !layers.isEmpty(); ) {
                ModuleLayer layer = layers.pop();
                layers.addAll(layer.parents());
                for (var module : layer.configuration().modules()) module.reference().location().filter(l -> l.getScheme().equals("union")).ifPresent(l -> loaded.add(Path.of(l).getFileSystem()));
            }
            List<FileSystem> spare = new ArrayList<>();
            synchronized (open) {
                open.forEach((key, fs) -> {
                    FileSystem mine = used.get(key.substring(0, key.lastIndexOf('#')));
                    boolean inside = key.contains("_/"); // of a jar in a jar
                    if (inside ? !loaded.contains(fs) : mine != null && mine != fs) spare.add(fs);
                });
            }
            for (FileSystem fs : spare) fs.close(); // the provider forgets it, then nobody knows it
            LOG.info("Closed {} mod files that were open twice", spare.size());

            // The mod reads a jar in a jar through its own copy. This one is unpacked again if anybody asks for it.
            for (FileSystemProvider p : FileSystemProvider.installedProviders()) {
                if (!p.getClass().getName().startsWith("net.minecraftforge.jarjar.")) continue;
                for (FileSystem fs : Peek.<Map<String, FileSystem>>get(p, "fileSystems").values()) {
                    for (String lazy : List.of("innerFSTarget", "innerSystem")) {
                        Object l = Peek.get(fs, lazy);
                        synchronized (Peek.get(l, "lock")) {
                            Peek.set(l, "initialized", false);
                            Peek.set(l, "value", null);
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | IOException | RuntimeException e) {
            LOG.warn("Mod files stay open twice", e);
        }
    }
}

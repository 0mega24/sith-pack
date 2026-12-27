package dev.omega.sithcompanion;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sun.misc.Unsafe;

/**
 * Forge opens each jar in mods/ to look for plugins of the launcher, opens it again to load the mod, and never closes the first one.
 * An open jar keeps its table of files in memory: 90 MB for this pack, on clients and servers.
 */
final class JarDiet {
    private static final Logger LOG = LoggerFactory.getLogger("Sith Companion");

    private JarDiet() {}

    /** Closes the first one of each mod that was opened twice. After the last mod has loaded. */
    static void close() {
        try {
            FileSystemProvider union = FileSystemProvider.installedProviders().stream().filter(p -> p.getScheme().equals("union")).findFirst().orElseThrow();
            var theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Unsafe unsafe = (Unsafe) theUnsafe.get(null);
            @SuppressWarnings("unchecked")
            Map<String, FileSystem> open = (Map<String, FileSystem>) unsafe.getObject(union, unsafe.objectFieldOffset(union.getClass().getDeclaredField("fileSystems")));

            // The path of a jar -> the one its mod reads from
            Map<String, FileSystem> used = new HashMap<>();
            for (var info : ModList.get().getModFiles()) {
                Path root = info.getFile().getSecureJar().getRootPath();
                // A jar that is also a plugin of the launcher may still be read through the first one.
                if (root.getFileSystem().provider() == union && !Files.exists(info.getFile().findResource("META-INF/services/cpw.mods.modlauncher.api.ITransformationService")))
                    used.put(info.getFile().getFilePath().toAbsolutePath().normalize().toUri().getPath(), root.getFileSystem());
            }
            List<FileSystem> spare = new ArrayList<>();
            synchronized (open) {
                open.forEach((key, fs) -> {
                    FileSystem mine = used.get(key.substring(0, key.lastIndexOf('#')));
                    if (mine != null && mine != fs) spare.add(fs);
                });
            }
            for (FileSystem fs : spare) fs.close(); // the provider forgets it, then nobody knows it
            LOG.info("Closed {} mod files that were open twice", spare.size());
        } catch (ReflectiveOperationException | IOException | RuntimeException e) {
            LOG.warn("Mod files stay open twice", e);
        }
    }
}

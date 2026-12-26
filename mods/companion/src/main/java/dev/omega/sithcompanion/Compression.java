package dev.omega.sithcompanion;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dev.omega.sithcompanion.item.CompressedItem;
import java.io.IOException;
import java.io.Reader;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The chains of compressed items. They come from config/sithcompanion/compression.json, or from the same file in this
 * jar. Items must exist before any recipe script runs, so the file names only the items; the steps are press recipes.
 */
public final class Compression {
    /** {@code xp}: what one item of the first tier is worth in an Experience Fountain. */
    public record Chain(String id, String base, int xp, int[] ratios) {}

    public static final List<RegistryObject<Item>> ITEMS = new ArrayList<>();

    static void register(DeferredRegister<Item> to) {
        for (Chain c : read()) {
            long total = 1;
            for (int i = 0; i < c.ratios.length; i++) {
                total = Math.multiplyExact(total, c.ratios[i]);
                int tier = i + 1;
                long items = total;
                ITEMS.add(to.register(c.id + "_" + tier, () -> new CompressedItem(c, tier, items)));
            }
        }
    }

    private static List<Chain> read() {
        Path own = FMLPaths.CONFIGDIR.get().resolve("sithcompanion/compression.json");
        try (Reader r = Files.exists(own) ? Files.newBufferedReader(own)
                : new InputStreamReader(Objects.requireNonNull(Compression.class.getResourceAsStream("/compression.json")), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(r, new TypeToken<List<Chain>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Compression() {}
}

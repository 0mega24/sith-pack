package dev.omega.sithcompanion.client;

import com.google.common.cache.Cache;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * EMI looks at everything once when it loads the recipes, and other mods keep what they made for it: the items of each ingredient,
 * the plans of all big machines. That was 280 MB nobody looks at again. All of it is made anew when it is asked for.
 */
public final class AfterEmi {
    private static final Logger LOG = LoggerFactory.getLogger("Sith Companion");
    /** What to run to forget one ingredient's items, from the end of the last world until EMI has loaded this one. */
    public static volatile Queue<Runnable> made = new ConcurrentLinkedQueue<>();

    private AfterEmi() {}

    public static void start() {
        if (made == null) made = new ConcurrentLinkedQueue<>();
    }

    public static void done() {
        Queue<Runnable> all = made;
        if (all == null || Minecraft.getInstance().level == null) return; // EMI also runs at the end of a world, to forget its own
        made = null;
        all.forEach(Runnable::run);
        LOG.info("Forgot the items of {} ingredients", all.size());
        Minecraft.getInstance().execute(() -> {
            try {
                ((Cache<?, ?>) field("mezz.jei.common.ingredients.itemStacks.TypedItemStack", "CACHE")).invalidateAll();
                ((Map<?, ?>) field("com.gregtechceu.gtceu.api.gui.widget.PatternPreviewWidget", "CACHE")).clear();
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOG.warn("Pictures of the recipes stay in memory", e);
            }
        });
    }

    private static Object field(String type, String name) throws ReflectiveOperationException {
        var f = Class.forName(type).getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }
}

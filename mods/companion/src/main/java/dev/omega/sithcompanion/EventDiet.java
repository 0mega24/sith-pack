package dev.omega.sithcompanion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventListenerHelper;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventListener;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLModContainer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge has a list of listeners for each kind of event on each bus of a mod or a channel: 540 kinds times 500 buses, and nearly all are empty. That is 83 MB, on
 * clients and servers. When all mods have loaded, the empty ones become one shared empty list.
 */
final class EventDiet {
    private static final Logger LOG = LoggerFactory.getLogger("Sith Companion");

    private EventDiet() {}

    static void share() {
        try {
            // Only the buses that mods load with, and those of their network channels. The game's own bus gets new listeners all the time.
            Set<Integer> buses = new HashSet<>();
            ModList.get().forEachModContainer((id, mod) -> {
                try {
                    if (mod instanceof FMLModContainer java) buses.add(Peek.number(java.getEventBus(), "busID"));
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            });

            for (Object channel : Peek.<Map<?, ?>>get(NetworkRegistry.class, "instances").values()) buses.add(Peek.number(Peek.get(channel, "networkEventBus"), "busID"));
            // What a channel is for: these it may listen to at any time.
            Set<ListenerList> messages = new HashSet<>(Set.of(EventListenerHelper.getListenerList(NetworkEvent.class)));
            for (Class<?> c : NetworkEvent.class.getDeclaredClasses()) if (Event.class.isAssignableFrom(c)) messages.add(EventListenerHelper.getListenerList(c));

            int shared = 0;
            synchronized (ListenerList.class) {
                Object empty = null;
                List<ListenerList> kinds = Peek.get(ListenerList.class, "allLists");
                List<Object> kept = new ArrayList<>();
                for (ListenerList kind : kinds) {
                    Object[] lists = Peek.get(kind, "lists");
                    for (int bus : buses) {
                        if (bus >= lists.length) continue;
                        if (messages.contains(kind) || used(lists[bus])) {
                            kept.add(lists[bus]);
                            continue;
                        }
                        if (empty == null) empty = empty(lists[bus].getClass());
                        lists[bus] = empty;
                        shared++;
                    }
                }
                // A list knows the one of the kind above it, and that one knows all below it.
                for (Object list : kept) {
                    Object above = Peek.get(list, "parent");
                    if (above != null && !used(above)) Peek.set(list, "parent", null);
                }
            }
            LOG.info("Shared {} empty lists of listeners", shared);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("Empty lists of listeners stay in memory", e);
        }
    }

    /** Has it, or one above it, a listener? */
    private static boolean used(Object list) throws ReflectiveOperationException {
        for (Object l = list; l != null; l = Peek.get(l, "parent"))
            for (List<?> p : Peek.<List<List<?>>>get(l, "priorities")) if (!p.isEmpty()) return true;
        return false;
    }

    private static Object empty(Class<?> type) throws ReflectiveOperationException {
        ArrayList<ArrayList<IEventListener>> none = new ArrayList<>();
        for (EventPriority ignored : EventPriority.values()) none.add(new Late());
        Object e = Peek.blank(type);
        Peek.set(e, "listeners", new AtomicReference<>(new IEventListener[0]));
        Peek.set(e, "priorities", none);
        Peek.set(e, "writeLock", new Semaphore(1, true));
        return e; // "rebuild" is false: the list of listeners above is right
    }

    /** All mods have it, so nobody may add to it. A mod has nothing to wait for on this bus after the start. */
    private static final class Late extends ArrayList<IEventListener> {
        @Override
        public boolean add(IEventListener l) {
            LOG.error("A mod listens to its own bus after all mods have loaded, and hears nothing", new IllegalStateException(l.toString()));
            return false;
        }
    }
}

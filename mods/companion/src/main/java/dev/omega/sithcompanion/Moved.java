package dev.omega.sithcompanion;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;

import java.util.List;
import java.util.Map;

/** What an old world holds that the pack no longer has. It becomes its successor, or air. It never stops a world or a server from loading. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Moved {
    /** Add a line here when a block or an item leaves the pack or gets a new name. Lines stay forever: an old world may skip many versions. */
    static final Map<String, String> TO = Map.of(
        "gtceu:sith_drill", "gtceu:sith_wringer",
        "sithcompanion:drill_motor_1", "sithcompanion:umbral_lens_1",
        "sithcompanion:drill_motor_2", "sithcompanion:umbral_lens_2",
        "sithcompanion:drill_motor_3", "sithcompanion:umbral_lens_3",
        "sithcompanion:drill_motor_4", "sithcompanion:umbral_lens_4",
        "sithcompanion:dline", "sithcompanion:umbral_edge",
        "sithcompanion:dlamp", "sithcompanion:umbral_trim",
        "sithcompanion:bloodcrystal", "sithcompanion:hide");

    @SubscribeEvent
    public static void missing(MissingMappingsEvent e) {
        for (IForgeRegistry<?> r : List.of(ForgeRegistries.BLOCKS, ForgeRegistries.ITEMS, ForgeRegistries.BLOCK_ENTITY_TYPES, ForgeRegistries.SOUND_EVENTS)) move(e, r);
    }

    private static <T> void move(MissingMappingsEvent e, IForgeRegistry<T> r) {
        for (String mod : List.of(Companion.ID, "gtceu", "kubejs"))
            for (MissingMappingsEvent.Mapping<T> m : e.getMappings(r.getRegistryKey(), mod)) {
                String to = TO.get(m.getKey().toString());
                T now = to == null ? null : r.getValue(new ResourceLocation(to));
                if (now != null && r.containsKey(new ResourceLocation(to))) m.remap(now);
                else m.ignore();
                LogUtils.getLogger().info("{} left the pack, this world gets {}", m.getKey(), now == null ? "nothing" : to);
            }
    }

    private Moved() {}
}

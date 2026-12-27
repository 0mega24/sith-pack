package dev.omega.sithcompanion.client;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.Season;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.ChestType;

/** The paper around a chest today. The pictures come from art/chests.py. */
public final class DressedChest {
    /** null on an ordinary day */
    public static Material paper(ChestType type) {
        String look = Config.CLIENT.isLoaded() && Config.SEASONS.get() ? Season.today() : null;
        if (look == null) return null;
        String path = "entity/chest/" + look + (type == ChestType.SINGLE ? "" : "_" + type.getSerializedName());
        return new Material(Sheets.CHEST_SHEET, look.equals("christmas") ? new ResourceLocation(path) : Companion.id(path));
    }

    private DressedChest() {}
}

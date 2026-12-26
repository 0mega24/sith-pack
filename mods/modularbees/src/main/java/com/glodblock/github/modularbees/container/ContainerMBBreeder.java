package com.glodblock.github.modularbees.container;

import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveBreeder;
import com.glodblock.github.modularbees.container.base.ContainerMBBase;
import com.glodblock.github.modularbees.container.base.MBGuiHandler;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class ContainerMBBreeder extends ContainerMBBase<TileBeehiveBreeder> {

    public final static MBGuiHandler.MenuHandler TYPE = MBGuiHandler.builder(TileBeehiveBreeder.class)
            .factory(ContainerMBBreeder::new)
            .build("modular_beehive_breeder");

    protected ContainerMBBreeder(@Nullable MenuType<?> type, int id, Inventory inv, TileBeehiveBreeder host) {
        super(type, id, inv, host);
        this.addItemHandlerSlot(host.getHandlerByName("foods"), 62, 27, 3);
        this.addItemHandlerSlot(host.getHandlerByName("cage"), 26, 36, 1);
        this.bindPlayerInventorySlots(inv);
    }

    @Override
    protected int getHeight() {
        return 166;
    }

    @Override
    protected int getWidth() {
        return 176;
    }

}

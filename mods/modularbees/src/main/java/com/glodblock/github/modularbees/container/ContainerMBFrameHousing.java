package com.glodblock.github.modularbees.container;

import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveFrameHousing;
import com.glodblock.github.modularbees.container.base.ContainerMBBase;
import com.glodblock.github.modularbees.container.base.MBGuiHandler;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class ContainerMBFrameHousing extends ContainerMBBase<TileBeehiveFrameHousing> {

    public final static MBGuiHandler.MenuHandler TYPE = MBGuiHandler.builder(TileBeehiveFrameHousing.class)
            .factory(ContainerMBFrameHousing::new)
            .build("modular_beehive_frame_housing");

    protected ContainerMBFrameHousing(@Nullable MenuType<?> type, int id, Inventory inv, TileBeehiveFrameHousing host) {
        super(type, id, inv, host);
        this.addItemHandlerSlot(host.getHandlerByName("frames"), 62, 27, 3);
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

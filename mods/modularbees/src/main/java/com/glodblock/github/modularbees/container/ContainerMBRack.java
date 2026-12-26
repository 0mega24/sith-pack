package com.glodblock.github.modularbees.container;

import com.glodblock.github.modularbees.common.tileentities.base.TileMBBase;
import com.glodblock.github.modularbees.common.tileentities.base.UpgradeRack;
import com.glodblock.github.modularbees.container.base.ContainerMBBase;
import com.glodblock.github.modularbees.container.base.MBGuiHandler;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

// One menu for both racks: only the rack blocks open it, so the host is always an UpgradeRack.
public class ContainerMBRack extends ContainerMBBase<TileMBBase> {

    public final static MBGuiHandler.MenuHandler TYPE = MBGuiHandler.builder(TileMBBase.class)
            .factory(ContainerMBRack::new)
            .build("upgrade_rack");

    protected ContainerMBRack(@Nullable MenuType<?> type, int id, Inventory inv, TileMBBase host) {
        super(type, id, inv, host);
        this.addItemHandlerSlot(((UpgradeRack) host).getUpgrades(), 44, 20, UpgradeRack.SLOTS);
        this.bindPlayerInventorySlots(inv);
    }

    @Override
    protected int getHeight() {
        return 133;
    }

    @Override
    protected int getWidth() {
        return 176;
    }

}

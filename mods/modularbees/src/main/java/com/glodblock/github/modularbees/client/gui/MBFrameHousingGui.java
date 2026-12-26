package com.glodblock.github.modularbees.client.gui;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.client.util.PicData;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.container.ContainerMBFrameHousing;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MBFrameHousingGui extends MBBaseGui<ContainerMBFrameHousing> {

    private static final PicData BG = PicData.of(ModularBees.id("textures/gui/frame_housing.png")).select(0, 0, 176, 166);

    public MBFrameHousingGui(ContainerMBFrameHousing container, Inventory inv, Component component) {
        super(container, inv, component);
    }

    @Override
    protected PicData getBackground() {
        return BG;
    }

    @Override
    protected Component getGuiName() {
        return MBSingletons.MODULAR_FRAME_HOUSING.getName();
    }

}

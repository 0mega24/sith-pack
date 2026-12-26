package com.glodblock.github.modularbees.client.gui;

import com.glodblock.github.modularbees.client.util.PicData;
import com.glodblock.github.modularbees.container.ContainerMBRack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class MBRackGui extends MBBaseGui<ContainerMBRack> {

    // Placeholder: the vanilla hopper GUI has the same five-slot row.
    private static final PicData BG = PicData.of(new ResourceLocation("textures/gui/container/hopper.png")).select(0, 0, 176, 133);

    public MBRackGui(ContainerMBRack container, Inventory inv, Component component) {
        super(container, inv, component);
    }

    @Override
    protected PicData getBackground() {
        return BG;
    }

    @Override
    protected Component getGuiName() {
        return this.getMenu().getHost().getBlockState().getBlock().getName();
    }

}

package com.direwolf20.justdirethings.common.network.handler;

import com.direwolf20.justdirethings.common.blockentities.EnergyTransmitterBE;
import com.direwolf20.justdirethings.common.containers.basecontainers.BaseMachineContainer;
import com.direwolf20.justdirethings.common.network.data.EnergyTransmitterSettingPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class EnergyTransmitterPacket {
    public static final EnergyTransmitterPacket INSTANCE = new EnergyTransmitterPacket();

    public static EnergyTransmitterPacket get() {
        return INSTANCE;
    }

    public void handle(final EnergyTransmitterSettingPayload payload, final Supplier<NetworkEvent.Context> context) {
        Player sender = context.get().getSender();
        AbstractContainerMenu container = sender.containerMenu;

        if (container instanceof BaseMachineContainer baseMachineContainer && baseMachineContainer.baseMachineBE instanceof EnergyTransmitterBE energyTransmitterBE) {
            energyTransmitterBE.setEnergyTransmitterSettings(payload.showParticles());
        }
    }
}

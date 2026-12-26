package com.direwolf20.justdirethings.common.network.handler;

import com.direwolf20.justdirethings.common.blockentities.ParadoxMachineBE;
import com.direwolf20.justdirethings.common.containers.basecontainers.BaseMachineContainer;
import com.direwolf20.justdirethings.common.network.data.ParadoxMachineSnapshotPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ParadoxSnapshotPacket {
    public static final ParadoxSnapshotPacket INSTANCE = new ParadoxSnapshotPacket();

    public static ParadoxSnapshotPacket get() {
        return INSTANCE;
    }

    public void handle(final ParadoxMachineSnapshotPayload payload, final Supplier<NetworkEvent.Context> context) {
        Player sender = context.get().getSender();
        AbstractContainerMenu container = sender.containerMenu;

        if (container instanceof BaseMachineContainer baseMachineContainer && baseMachineContainer.baseMachineBE instanceof ParadoxMachineBE paradoxMachineBE) {
            paradoxMachineBE.snapshotArea();
        }
    }
}

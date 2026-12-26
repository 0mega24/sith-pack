package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ParadoxMachineSnapshotPayload(

) {
    public static final ParadoxMachineSnapshotPayload INSTANCE = new ParadoxMachineSnapshotPayload();

    public ParadoxMachineSnapshotPayload(FriendlyByteBuf buf) {
        this();
    }

    public void encode(FriendlyByteBuf buf) {
    }
}

package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record DropperSettingPayload(
        int dropCount,
        int pickupDelay
) {
    public DropperSettingPayload(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(dropCount);
        buf.writeInt(pickupDelay);
    }
}

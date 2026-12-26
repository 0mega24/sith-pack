package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record TickSpeedPayload(
        int tickSpeed
) {
    public TickSpeedPayload(FriendlyByteBuf buf) {
        this(buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(tickSpeed);
    }
}

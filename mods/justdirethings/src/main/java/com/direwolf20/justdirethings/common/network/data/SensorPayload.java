package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record SensorPayload(
        int senseTarget,
        boolean strongSignal,
        int senseCount,
        int equality
) {
    public SensorPayload(FriendlyByteBuf buf) {
        this(
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(senseTarget);
        buf.writeBoolean(strongSignal);
        buf.writeVarInt(senseCount);
        buf.writeVarInt(equality);
    }
}

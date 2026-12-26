package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record PlayerAccessorPayload(
        int direction,
        int accessType
) {
    public PlayerAccessorPayload(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(direction);
        buf.writeInt(accessType);
    }
}

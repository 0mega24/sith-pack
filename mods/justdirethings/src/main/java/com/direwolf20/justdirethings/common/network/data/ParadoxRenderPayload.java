package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ParadoxRenderPayload(
        boolean renderParadox,
        int targetType
) {
    public ParadoxRenderPayload(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(renderParadox);
        buf.writeInt(targetType);
    }
}

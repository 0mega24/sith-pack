package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record RedstoneSettingPayload(
        int redstoneMode
) {
    public RedstoneSettingPayload(FriendlyByteBuf buf) {
        this(buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(redstoneMode);
    }
}

package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record PortalGunFavoritePayload(
        int favorite,
        boolean staysOpen
) {
    public PortalGunFavoritePayload(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(favorite);
        buf.writeBoolean(staysOpen);
    }
}

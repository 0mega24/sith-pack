package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record PortalGunLeftClickPayload(

) {
    public static final PortalGunLeftClickPayload INSTANCE = new PortalGunLeftClickPayload();

    public PortalGunLeftClickPayload(FriendlyByteBuf buf) {
        this();
    }

    public void encode(FriendlyByteBuf buf) {
    }
}

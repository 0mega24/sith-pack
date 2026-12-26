package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ItemCollectorSettingsPayload(
        boolean respectPickupDelay,
        boolean showParticles
) {
    public ItemCollectorSettingsPayload(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(respectPickupDelay);
        buf.writeBoolean(showParticles);
    }
}

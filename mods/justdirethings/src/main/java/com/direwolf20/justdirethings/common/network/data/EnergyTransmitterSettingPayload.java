package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record EnergyTransmitterSettingPayload(
        boolean showParticles
) {
    public EnergyTransmitterSettingPayload(FriendlyByteBuf buf) {
        this(buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(showParticles);
    }
}

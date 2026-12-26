package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ExperienceHolderSettingsPayload(
        int targetExp,
        boolean ownerOnly,
        boolean collectExp,
        boolean showParticles
) {
    public ExperienceHolderSettingsPayload(FriendlyByteBuf buf) {
        this(
                buf.readInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(targetExp);
        buf.writeBoolean(ownerOnly);
        buf.writeBoolean(collectExp);
        buf.writeBoolean(showParticles);
    }
}

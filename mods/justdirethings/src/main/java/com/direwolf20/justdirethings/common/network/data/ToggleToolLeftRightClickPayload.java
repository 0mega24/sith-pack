package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ToggleToolLeftRightClickPayload(
        int slot,
        String abilityName,
        int button,
        int keyCode,
        boolean isMouse,
        boolean requireEquipped
) {
    public ToggleToolLeftRightClickPayload(FriendlyByteBuf buf) {
        this(
                buf.readInt(),
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(slot);
        buf.writeUtf(abilityName);
        buf.writeInt(button);
        buf.writeInt(keyCode);
        buf.writeBoolean(isMouse);
        buf.writeBoolean(requireEquipped);
    }
}

package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ToggleToolSlotPayload(
        String settingName,
        int slot,
        int typeTool,
        int value
) {
    public ToggleToolSlotPayload(FriendlyByteBuf buf) {
        this(
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(settingName);
        buf.writeInt(slot);
        buf.writeInt(typeTool);
        buf.writeInt(value);
    }
}

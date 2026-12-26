package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record CopyMachineSettingsPayload(
        boolean area, boolean offset,
        boolean filter, boolean redstone
) {
    public CopyMachineSettingsPayload(FriendlyByteBuf buf) {
        this(
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(area);
        buf.writeBoolean(offset);
        buf.writeBoolean(filter);
        buf.writeBoolean(redstone);
    }
}

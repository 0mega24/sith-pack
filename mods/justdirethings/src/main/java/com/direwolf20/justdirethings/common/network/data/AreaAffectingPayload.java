package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record AreaAffectingPayload(
        double xRadius, double yRadius, double zRadius,
        int xOffset, int yOffset, int zOffset,
        boolean renderArea
) {
    public AreaAffectingPayload(FriendlyByteBuf buf) {
        this(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeDouble(xRadius);
        buf.writeDouble(yRadius);
        buf.writeDouble(zRadius);
        buf.writeInt(xOffset);
        buf.writeInt(yOffset);
        buf.writeInt(zOffset);
        buf.writeBoolean(renderArea);
    }
}

package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record LeftClickPayload(
        int clickType, //0 for empty, 1 for block
        boolean mainHand,
        BlockPos blockPos,
        int direction,
        int inventorySlot,
        int keyCode, //-1 for left click
        boolean isMouse
) {
    public LeftClickPayload(FriendlyByteBuf buf) {
        this(
                buf.readInt(),
                buf.readBoolean(),
                buf.readBlockPos(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(clickType);
        buf.writeBoolean(mainHand);
        buf.writeBlockPos(blockPos);
        buf.writeInt(direction);
        buf.writeInt(inventorySlot);
        buf.writeInt(keyCode);
        buf.writeBoolean(isMouse);
    }
}

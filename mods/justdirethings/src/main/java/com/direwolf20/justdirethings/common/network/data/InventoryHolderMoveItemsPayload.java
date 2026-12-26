package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record InventoryHolderMoveItemsPayload(
        int moveType
) {
    public InventoryHolderMoveItemsPayload(FriendlyByteBuf buf) {
        this(buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(moveType);
    }
}

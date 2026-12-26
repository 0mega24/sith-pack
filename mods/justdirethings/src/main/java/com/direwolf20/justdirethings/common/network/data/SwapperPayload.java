package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record SwapperPayload(
        boolean swapBlocks,
        int swap_entity_type
) {
    public SwapperPayload(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(swapBlocks);
        buf.writeInt(swap_entity_type);
    }
}

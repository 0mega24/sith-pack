package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record InventoryHolderSaveSlotPayload(
        int slot
) {
    public InventoryHolderSaveSlotPayload(FriendlyByteBuf buf) {
        this(buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(slot);
    }
}

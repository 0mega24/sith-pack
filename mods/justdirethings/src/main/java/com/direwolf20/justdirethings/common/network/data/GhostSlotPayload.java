package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public record GhostSlotPayload(
        int slotNumber,
        ItemStack stack,
        int count,
        int mbAmt
) {
    public GhostSlotPayload(FriendlyByteBuf buf) {
        this(
                buf.readInt(),
                buf.readItem(),
                buf.readInt(),
                buf.readInt()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(slotNumber);
        buf.writeItem(stack);
        buf.writeInt(count);
        buf.writeInt(mbAmt);
    }
}

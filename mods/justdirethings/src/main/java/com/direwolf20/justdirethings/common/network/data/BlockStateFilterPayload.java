package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record BlockStateFilterPayload(
        int slot,
        CompoundTag compoundTag
) {
    public BlockStateFilterPayload(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readNbt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(slot);
        buf.writeNbt(compoundTag);
    }
}

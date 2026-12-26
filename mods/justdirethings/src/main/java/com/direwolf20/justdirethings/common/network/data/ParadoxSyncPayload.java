package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record ParadoxSyncPayload(
        BlockPos blockPos,
        int runtime
) {
    public ParadoxSyncPayload(FriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(blockPos);
        buf.writeInt(runtime);
    }
}

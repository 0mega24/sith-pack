package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ExperienceHolderPayload(
        boolean add,
        int levels
) {
    public ExperienceHolderPayload(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(add);
        buf.writeInt(levels);
    }
}

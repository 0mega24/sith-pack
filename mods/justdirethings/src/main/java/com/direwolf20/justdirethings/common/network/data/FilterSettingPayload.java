package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record FilterSettingPayload(
        boolean allowList,
        boolean compareNBT,
        int blockItemFilter
) {
    public FilterSettingPayload(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readBoolean(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(allowList);
        buf.writeBoolean(compareNBT);
        buf.writeInt(blockItemFilter);
    }
}

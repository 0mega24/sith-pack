package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ClickerPayload(
        int clickType,
        int clickTarget,
        boolean sneaking,
        boolean showFakePlayer,
        int maxHoldTicks
) {
    public ClickerPayload(FriendlyByteBuf buf) {
        this(
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(clickType);
        buf.writeInt(clickTarget);
        buf.writeBoolean(sneaking);
        buf.writeBoolean(showFakePlayer);
        buf.writeInt(maxHoldTicks);
    }
}

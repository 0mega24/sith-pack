package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record InventoryHolderSettingsPayload(
        boolean compareNBT,
        boolean filtersOnly,
        boolean compareCounts,
        boolean automatedFiltersOnly,
        boolean automatedCompareCounts,
        boolean renderPlayer,
        int renderedSlot
) {
    public InventoryHolderSettingsPayload(FriendlyByteBuf buf) {
        this(
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(compareNBT);
        buf.writeBoolean(filtersOnly);
        buf.writeBoolean(compareCounts);
        buf.writeBoolean(automatedFiltersOnly);
        buf.writeBoolean(automatedCompareCounts);
        buf.writeBoolean(renderPlayer);
        buf.writeInt(renderedSlot);
    }
}

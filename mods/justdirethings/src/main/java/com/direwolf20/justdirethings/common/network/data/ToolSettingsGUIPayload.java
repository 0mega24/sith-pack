package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;

public record ToolSettingsGUIPayload(

) {
    public static final ToolSettingsGUIPayload INSTANCE = new ToolSettingsGUIPayload();

    public ToolSettingsGUIPayload(FriendlyByteBuf buf) {
        this();
    }

    public void encode(FriendlyByteBuf buf) {
    }
}

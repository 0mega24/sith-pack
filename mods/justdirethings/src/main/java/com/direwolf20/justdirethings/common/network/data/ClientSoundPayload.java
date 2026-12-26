package com.direwolf20.justdirethings.common.network.data;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ClientSoundPayload(
        ResourceLocation soundEvent,
        float pitch,
        float volume
) {
    public ClientSoundPayload(FriendlyByteBuf buf) {
        this(buf.readResourceLocation(), buf.readFloat(), buf.readFloat());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(soundEvent);
        buf.writeFloat(pitch);
        buf.writeFloat(volume);
    }
}

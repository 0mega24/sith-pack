package com.direwolf20.justdirethings.common.network.data;

import com.direwolf20.justdirethings.util.NBTHelpers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

public record PortalGunFavoriteChangePayload(
        int favorite,
        boolean add,
        String name,
        boolean editing,
        Vec3 coordinates
) {
    public PortalGunFavoriteChangePayload(FriendlyByteBuf buf) {
        this(
                buf.readInt(),
                buf.readBoolean(),
                buf.readUtf(),
                buf.readBoolean(),
                NBTHelpers.readVec3(buf)
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(favorite);
        buf.writeBoolean(add);
        buf.writeUtf(name);
        buf.writeBoolean(editing);
        NBTHelpers.writeVec3(buf, coordinates);
    }
}

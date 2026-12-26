package com.direwolf20.justdirethings.common.network.handler;

import com.direwolf20.justdirethings.common.items.PortalGun;
import com.direwolf20.justdirethings.common.network.data.PortalGunLeftClickPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PortalGunLeftClickPacket {
    public static final PortalGunLeftClickPacket INSTANCE = new PortalGunLeftClickPacket();

    public static PortalGunLeftClickPacket get() {
        return INSTANCE;
    }

    public void handle(final PortalGunLeftClickPayload payload, final Supplier<NetworkEvent.Context> context) {
        Player sender = context.get().getSender();
        ItemStack itemStack = sender.getMainHandItem();
        if (!(itemStack.getItem() instanceof PortalGun portalGun))
            itemStack = sender.getOffhandItem();
        if (!(itemStack.getItem() instanceof PortalGun portalGun))
            return;

        portalGun.spawnProjectile(sender.level(), sender, itemStack, true);
    }
}

package com.direwolf20.justdirethings.common.network.handler;

import com.direwolf20.justdirethings.common.containers.ToolSettingContainer;
import com.direwolf20.justdirethings.common.network.data.ToolSettingsGUIPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Supplier;

public class ToolSettingsGUIPacket {
    public static final ToolSettingsGUIPacket INSTANCE = new ToolSettingsGUIPacket();

    public static ToolSettingsGUIPacket get() {
        return INSTANCE;
    }

    public void handle(final ToolSettingsGUIPayload payload, final Supplier<NetworkEvent.Context> context) {
        Player sender = context.get().getSender();
        NetworkHooks.openScreen((ServerPlayer) sender, new SimpleMenuProvider(
                (windowId, playerInventory, playerEntity) -> new ToolSettingContainer(windowId, playerInventory, sender), Component.translatable("")));
    }
}

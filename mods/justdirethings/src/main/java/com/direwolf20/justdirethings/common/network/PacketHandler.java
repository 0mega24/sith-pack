package com.direwolf20.justdirethings.common.network;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.network.data.*;
import com.direwolf20.justdirethings.common.network.handler.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(JustDireThings.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static int id = 0;

    public static void registerNetworking() {
        //Going to Server
        toServer(AreaAffectingPayload.class, AreaAffectingPayload::encode, AreaAffectingPayload::new, AreaAffectingPacket.get()::handle);
        toServer(BlockStateFilterPayload.class, BlockStateFilterPayload::encode, BlockStateFilterPayload::new, BlockStateFilterPacket.get()::handle);
        toServer(BreakerPayload.class, BreakerPayload::encode, BreakerPayload::new, BreakerPacket.get()::handle);
        toServer(ClickerPayload.class, ClickerPayload::encode, ClickerPayload::new, ClickerPacket.get()::handle);
        toServer(CopyMachineSettingsPayload.class, CopyMachineSettingsPayload::encode, CopyMachineSettingsPayload::new, CopyMachineSettingsPacket.get()::handle);
        toServer(DirectionSettingPayload.class, DirectionSettingPayload::encode, DirectionSettingPayload::new, DirectionSettingPacket.get()::handle);
        toServer(DropperSettingPayload.class, DropperSettingPayload::encode, DropperSettingPayload::new, DropperSettingPacket.get()::handle);
        toServer(EnergyTransmitterSettingPayload.class, EnergyTransmitterSettingPayload::encode, EnergyTransmitterSettingPayload::new, EnergyTransmitterPacket.get()::handle);
        toServer(FilterSettingPayload.class, FilterSettingPayload::encode, FilterSettingPayload::new, FilterSettingPacket.get()::handle);
        toServer(GhostSlotPayload.class, GhostSlotPayload::encode, GhostSlotPayload::new, GhostSlotPacket.get()::handle);
        toServer(LeftClickPayload.class, LeftClickPayload::encode, LeftClickPayload::new, LeftClickPacket.get()::handle);
        toServer(PlayerAccessorPayload.class, PlayerAccessorPayload::encode, PlayerAccessorPayload::new, PlayerAccessorPacket.get()::handle);
        toServer(PortalGunFavoritePayload.class, PortalGunFavoritePayload::encode, PortalGunFavoritePayload::new, PortalGunFavoritePacket.get()::handle);
        toServer(PortalGunFavoriteChangePayload.class, PortalGunFavoriteChangePayload::encode, PortalGunFavoriteChangePayload::new, PortalGunFavoriteChangePacket.get()::handle);
        toServer(PortalGunLeftClickPayload.class, PortalGunLeftClickPayload::encode, PortalGunLeftClickPayload::new, PortalGunLeftClickPacket.get()::handle);
        toServer(RedstoneSettingPayload.class, RedstoneSettingPayload::encode, RedstoneSettingPayload::new, RedstoneSettingPacket.get()::handle);
        toServer(SensorPayload.class, SensorPayload::encode, SensorPayload::new, SensorPacket.get()::handle);
        toServer(SwapperPayload.class, SwapperPayload::encode, SwapperPayload::new, SwapperPacket.get()::handle);
        toServer(TickSpeedPayload.class, TickSpeedPayload::encode, TickSpeedPayload::new, TickSpeedPacket.get()::handle);
        toServer(ToggleToolLeftRightClickPayload.class, ToggleToolLeftRightClickPayload::encode, ToggleToolLeftRightClickPayload::new, ToggleToolLeftRightClickPacket.get()::handle);
        toServer(ToggleToolPayload.class, ToggleToolPayload::encode, ToggleToolPayload::new, ToggleToolPacket.get()::handle);
        toServer(ToggleToolSlotPayload.class, ToggleToolSlotPayload::encode, ToggleToolSlotPayload::new, ToggleToolSlotPacket.get()::handle);
        toServer(ToggleToolRefreshSlots.class, ToggleToolRefreshSlots::encode, ToggleToolRefreshSlots::new, ToggleToolRefreshSlotsPacket.get()::handle);
        toServer(ParadoxMachineSnapshotPayload.class, ParadoxMachineSnapshotPayload::encode, ParadoxMachineSnapshotPayload::new, ParadoxSnapshotPacket.get()::handle);
        toServer(ParadoxRenderPayload.class, ParadoxRenderPayload::encode, ParadoxRenderPayload::new, ParadoxRenderPacket.get()::handle);
        toServer(InventoryHolderSaveSlotPayload.class, InventoryHolderSaveSlotPayload::encode, InventoryHolderSaveSlotPayload::new, InventoryHolderSaveSlotPacket.get()::handle);
        toServer(InventoryHolderSettingsPayload.class, InventoryHolderSettingsPayload::encode, InventoryHolderSettingsPayload::new, InventoryHolderSettingsPacket.get()::handle);
        toServer(InventoryHolderMoveItemsPayload.class, InventoryHolderMoveItemsPayload::encode, InventoryHolderMoveItemsPayload::new, InventoryHolderMoveItemsPacket.get()::handle);
        toServer(ExperienceHolderPayload.class, ExperienceHolderPayload::encode, ExperienceHolderPayload::new, ExperienceHolderPacket.get()::handle);
        toServer(ExperienceHolderSettingsPayload.class, ExperienceHolderSettingsPayload::encode, ExperienceHolderSettingsPayload::new, ExperienceHolderSettingsPacket.get()::handle);
        toServer(ToolSettingsGUIPayload.class, ToolSettingsGUIPayload::encode, ToolSettingsGUIPayload::new, ToolSettingsGUIPacket.get()::handle);
        toServer(ItemCollectorSettingsPayload.class, ItemCollectorSettingsPayload::encode, ItemCollectorSettingsPayload::new, ItemCollectorSettingsPacket.get()::handle);

        //Going to Client
        toClient(ClientSoundPayload.class, ClientSoundPayload::encode, ClientSoundPayload::new, ClientSoundPacket.get()::handle);
        toClient(ParadoxSyncPayload.class, ParadoxSyncPayload::encode, ParadoxSyncPayload::new, ParadoxSyncPacket.get()::handle);
    }

    /** The handler runs on the main thread; Forge marks the packet as handled. */
    private static <M> void toServer(Class<M> type, BiConsumer<M, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, M> decoder, BiConsumer<M, Supplier<NetworkEvent.Context>> handler) {
        CHANNEL.messageBuilder(type, id++, NetworkDirection.PLAY_TO_SERVER).encoder(encoder).decoder(decoder).consumerMainThread(handler).add();
    }

    private static <M> void toClient(Class<M> type, BiConsumer<M, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, M> decoder, BiConsumer<M, Supplier<NetworkEvent.Context>> handler) {
        CHANNEL.messageBuilder(type, id++, NetworkDirection.PLAY_TO_CLIENT).encoder(encoder).decoder(decoder).consumerMainThread(handler).add();
    }

    public static <M> void sendToServer(M msg) {
        CHANNEL.sendToServer(msg);
    }

    public static <M> void sendToPlayer(M msg, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static <M> void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunkPos, M msg) {
        CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunk(chunkPos.x, chunkPos.z)), msg);
    }
}

package dev.omega.sithcompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Tells everybody near that a player holds up a hand, or claps it. */
public record HighFive(int player, boolean clap) {
    /** How long a raised hand waits, in ticks. */
    public static final int WAIT = 100;
    static final SimpleChannel NET = NetworkRegistry.newSimpleChannel(Companion.id("main"), () -> "1", "1"::equals, "1"::equals);

    public static SimpleChannel net() {
        return NET;
    }

    static void register() {
        NET.registerMessage(0, HighFive.class, HighFive::write, b -> new HighFive(b.readVarInt(), b.readBoolean()), (m, c) -> {
            c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> dev.omega.sithcompanion.client.Hands.show(m)));
            c.get().setPacketHandled(true);
        });
        Force.register(NET);
        Blades.register(NET);
        ToolTuning.register(NET);
        dev.omega.sithcompanion.curio.Abilities.register(NET);
    }

    private void write(FriendlyByteBuf b) {
        b.writeVarInt(player);
        b.writeBoolean(clap);
    }

    static void send(ServerPlayer p, boolean clap) {
        NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new HighFive(p.getId(), clap));
    }
}

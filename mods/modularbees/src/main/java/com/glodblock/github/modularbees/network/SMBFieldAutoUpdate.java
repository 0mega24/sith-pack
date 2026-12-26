package com.glodblock.github.modularbees.network;

import com.glodblock.github.glodium.network.packet.IMessage;
import com.glodblock.github.modularbees.container.base.ContainerMBBase;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

public class SMBFieldAutoUpdate implements IMessage<SMBFieldAutoUpdate> {

    Consumer<FriendlyByteBuf> writer;
    byte[] raw;
    int id;

    public SMBFieldAutoUpdate() {
        // NO-OP
    }

    public SMBFieldAutoUpdate(Consumer<FriendlyByteBuf> writer, int id) {
        this.writer = writer;
        this.id = id;
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.id);
        this.writer.accept(buf);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        this.id = buf.readInt();
        this.raw = new byte[buf.readableBytes()];
        buf.readBytes(this.raw);
    }

    @Override
    public void onMessage(Player player) {
        var container = player.containerMenu;
        if (container.containerId == this.id && container instanceof ContainerMBBase<?> receiver) {
            receiver.receiveUpdate(new FriendlyByteBuf(Unpooled.wrappedBuffer(this.raw)));
        }
    }

    @Override
    public boolean isClient() {
        return true;
    }

    @Override
    public Class<SMBFieldAutoUpdate> getPacketClass() {
        return SMBFieldAutoUpdate.class;
    }

}

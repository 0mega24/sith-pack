package dev.omega.sithcompanion.mixin;

import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * FTB Quests sends the whole book in one message when a player joins, and ours is larger than the 1 MiB that Minecraft
 * allows for a message of a mod: nobody could join. The connection itself takes 8 MiB. quests/build.py stops before that.
 */
@Mixin(ClientboundCustomPayloadPacket.class)
public class PayloadMixin {
    @ModifyConstant(method = "<init>*", constant = @Constant(intValue = 1048576), require = 2)
    private int sithcompanion$limit(int limit) {
        return 8000000;
    }
}

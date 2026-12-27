package dev.omega.sithcompanion.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraftforge.client.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge runs client commands from the chat box only. A clicked link with "/helper" must run too. */
@Mixin(ClientPacketListener.class)
public class ClickCommandMixin {
    @Inject(method = "sendUnsignedCommand", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$clientFirst(String command, CallbackInfoReturnable<Boolean> cir) {
        if (ClientCommandHandler.runCommand(command)) cir.setReturnValue(true);
    }
}

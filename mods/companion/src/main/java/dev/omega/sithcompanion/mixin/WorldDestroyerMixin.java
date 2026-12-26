package dev.omega.sithcompanion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Apothic Infinite can overwrite level.dat when a player dies. Whatever its config says, it does not do that here. */
@Pseudo
@Mixin(targets = "com.maxwell.apothic_infnite.events.WorldDestroyer", remap = false)
public class WorldDestroyerMixin {
    @Inject(method = {"onPlayerDeath", "onWorldLoad"}, at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$never(CallbackInfo ci) {
        ci.cancel();
    }
}

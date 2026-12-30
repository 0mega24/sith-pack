package dev.omega.sithcompanion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** TaCZ stops the game until all its own gun models are read, and keeps them. It can load each when it is first seen, as it does for gun packs. */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.resource.ClientIndexManager", remap = false)
public class GunModelsMixin {
    @Inject(method = "preloadExternalModels", at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$later(CallbackInfo c) {
        c.cancel();
    }
}

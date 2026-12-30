package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.SkySeen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link SkyMixin}. */
@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.renderer.tile.SkyBlockRenderer", remap = false)
public class SkyBlockMixin {
    @Inject(method = "renderCube", at = @At("HEAD"))
    private void sithcompanion$see(CallbackInfo c) {
        SkySeen.now();
    }
}

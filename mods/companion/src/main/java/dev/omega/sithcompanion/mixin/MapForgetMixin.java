package dev.omega.sithcompanion.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.omega.sithcompanion.client.MapSaver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link MapSaver}. */
@Pseudo
@Mixin(targets = "journeymap.client.model.RegionImageCache$2", remap = false)
public class MapForgetMixin {
    @Inject(method = "onRemoval", at = @At("HEAD"))
    private void sithcompanion$start(CallbackInfo c) {
        if (RenderSystem.isOnRenderThread()) MapSaver.forgetting = true;
    }

    @Inject(method = "onRemoval", at = @At("RETURN"))
    private void sithcompanion$end(CallbackInfo c) {
        if (RenderSystem.isOnRenderThread()) MapSaver.forgetting = false;
    }
}

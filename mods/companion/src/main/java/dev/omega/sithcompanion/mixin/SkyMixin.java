package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.SkySeen;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ars Nouveau draws the sky, the clouds and the rain a second time in each frame, for its sky blocks. Now only while one is in view. */
@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.SkyTextureHandler", remap = false)
public class SkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$seen(RenderLevelStageEvent e, CallbackInfo c) {
        if (!SkySeen.lately()) c.cancel();
    }
}

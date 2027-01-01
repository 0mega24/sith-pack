package dev.omega.sithcompanion.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.omega.sithcompanion.client.Looks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link FlatNormalMixin}. */
@Mixin(targets = "dev.emi.emi.screen.StackBatcher$UnlitFacade$Consumer")
public class EmiFlatMixin {
    @Shadow(remap = false) @Final private VertexConsumer delegate;

    @Inject(method = "endVertex", at = @At("HEAD"))
    private void sithcompanion$flat(CallbackInfo c) {
        if (delegate instanceof BufferBuilder b) Looks.flat = b;
    }

    @Inject(method = "endVertex", at = @At("RETURN"))
    private void sithcompanion$done(CallbackInfo c) {
        Looks.flat = null;
    }
}

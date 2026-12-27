package dev.omega.sithcompanion.mixin;

import dev.emi.emi.screen.StackBatcher;
import dev.omega.sithcompanion.client.Looks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StackBatcher.class, remap = false)
public class EmiBatchMixin {
    @Inject(method = "begin", at = @At("HEAD"))
    private void sithcompanion$start(CallbackInfo c) {
        Looks.list(true);
    }

    @Inject(method = "draw", at = @At("RETURN"))
    private void sithcompanion$end(CallbackInfo c) {
        Looks.list(false);
    }
}

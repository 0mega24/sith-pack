package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.AfterEmi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link AfterEmi}. */
@Pseudo
@Mixin(targets = "dev.emi.emi.runtime.EmiReloadManager$ReloadWorker", remap = false)
public class EmiDoneMixin {
    @Inject(method = "run", at = @At("HEAD"))
    private void sithcompanion$start(CallbackInfo c) {
        AfterEmi.start();
    }

    @Inject(method = "run", at = @At("RETURN"))
    private void sithcompanion$done(CallbackInfo c) {
        AfterEmi.done();
    }
}

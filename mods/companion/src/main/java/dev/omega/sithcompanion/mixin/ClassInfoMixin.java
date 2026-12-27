package dev.omega.sithcompanion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ModernFix frees memory by loading everything that mods change. On a server that reaches client screens and fails with an error at each start. */
@Pseudo
@Mixin(targets = "org.embeddedt.modernfix.util.ClassInfoManager", remap = false)
public class ClassInfoMixin {
    @Inject(method = "clear", at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$notHere(CallbackInfo c) {
        c.cancel();
    }
}

package dev.omega.sithcompanion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The files behind {@link GunModelsMixin}: TaCZ reads those of its own guns at the start, those of gun packs when they are needed. */
@Pseudo
@Mixin(targets = "com.tacz.guns.resource.manager.LazyJsonDataManager", remap = false)
public class GunFilesMixin {
    @Inject(method = "shouldEagerLoad", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$later(CallbackInfoReturnable<Boolean> c) {
        c.setReturnValue(false);
    }
}

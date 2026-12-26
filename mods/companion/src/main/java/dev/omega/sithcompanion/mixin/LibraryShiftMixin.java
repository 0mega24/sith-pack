package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Library;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Shift-click works out the best level as 1 + log(points) / log(2). This gives it the log that leads to the right one. */
@Mixin(value = EnchLibraryContainer.class, remap = false)
public class LibraryShiftMixin {
    @Redirect(method = "onButtonClick", at = @At(value = "INVOKE", target = "Ljava/lang/Math;log(D)D", ordinal = 0))
    private double sithcompanion$log(double points) {
        return (Library.level(points) - 1 + 1e-6) * Math.log(2);
    }
}

package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Library;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The same for the tooltip on the screen. */
@Mixin(value = EnchLibraryScreen.class, remap = false)
public class LibraryScreenMixin {
    @Redirect(method = {"renderTooltip", "m_280072_"}, at = @At(value = "INVOKE", target = "Ljava/lang/Math;log(D)D", ordinal = 0))
    private double sithcompanion$log(double points) {
        return (Library.level(points) - 1 + 1e-6) * Math.log(2);
    }
}

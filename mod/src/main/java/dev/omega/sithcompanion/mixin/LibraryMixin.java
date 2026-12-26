package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Library;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryTile;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EnchLibraryTile.class, remap = false)
public class LibraryMixin {
    @Shadow @Final @Mutable
    protected int maxLevel;
    @Shadow @Final @Mutable
    protected int maxPoints;

    /** The Ender Library holds up to level 64. Its room for points stays the old one, 2^30. */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void sithcompanion$deeper(CallbackInfo ci) {
        if (maxLevel != 31) return;
        maxLevel = Library.TOP;
        maxPoints = 1 << 30;
    }

    /**
     * @author omega24
     * @reason the original doubles for each level and overflows an int after 31
     */
    @Overwrite
    public static int levelToPoints(int level) {
        return Library.points(level);
    }
}

package dev.omega.sithcompanion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Mindful Darkness fills this list from the loading threads while the game walks through it. Now and then that stopped the game at the start. */
@Pseudo
@Mixin(targets = "fuzs.mindfuldarkness.client.handler.ColorChangedAssetsManager", remap = false)
abstract class DarkListMixin {
    @Redirect(method = {"add", "reset"}, at = @At(value = "FIELD", target = "Lfuzs/mindfuldarkness/client/handler/ColorChangedAssetsManager;colorChangingTextures:Ljava/util/Set;"), remap = false)
    private Set<?> sith$shared(@org.spongepowered.asm.mixin.injection.Coerce Object self) {
        return SHARED;
    }

    private static final Set<Object> SHARED = ConcurrentHashMap.newKeySet();
}

package dev.omega.sithcompanion.mixin;

import java.util.concurrent.CompletableFuture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** TaCZ stops the game until all gun models are read, at the start and again in each world. It can draw without them, so they are read behind it. */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.resource.ClientIndexManager", remap = false)
public class GunModelsMixin {
    @Redirect(method = "preloadExternalModels", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;join()Ljava/lang/Object;"))
    private static Object sithcompanion$behind(CompletableFuture<?> all) {
        return null;
    }
}

package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.Setup;
import net.minecraftforge.client.loading.ClientModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells ModelManagerMixin that all mods are set up. A mod that fails is caught before this. */
@Mixin(value = ClientModLoader.class, remap = false)
public class ClientModLoaderMixin {
    @Inject(method = "startModLoading", at = @At("RETURN"))
    private static void sithcompanion$done(CallbackInfo c) {
        Setup.DONE.complete(null);
    }
}

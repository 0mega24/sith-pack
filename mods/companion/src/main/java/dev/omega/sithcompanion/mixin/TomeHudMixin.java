package dev.omega.sithcompanion.mixin;

import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A tome in the hand was copied, with all its books, and drawn again after each of the 40 parts of the screen, in each frame. Once is enough. */
@Pseudo
@Mixin(targets = "vazkii.akashictome.client.HUDHandler", remap = false)
public class TomeHudMixin {
    @Inject(method = "onDrawScreen", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$once(RenderGuiOverlayEvent.Post e, CallbackInfo c) {
        if (e.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) c.cancel();
    }
}

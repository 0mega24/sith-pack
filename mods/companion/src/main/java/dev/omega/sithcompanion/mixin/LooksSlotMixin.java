package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.Looks;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The color behind an item. */
@Mixin(AbstractContainerScreen.class)
public class LooksSlotMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void sithcompanion$behind(GuiGraphics g, Slot slot, CallbackInfo c) {
        Looks.behind(g, slot.getItem(), slot.x, slot.y);
    }
}

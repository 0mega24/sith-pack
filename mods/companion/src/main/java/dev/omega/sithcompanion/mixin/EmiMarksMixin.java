package dev.omega.sithcompanion.mixin;

import dev.emi.emi.api.stack.ItemEmiStack;
import dev.omega.sithcompanion.client.Looks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Without the icon flag, the icon is in the batch of the list and its decorations are missing. */
@Mixin(ItemEmiStack.class)
public class EmiMarksMixin {
    @Inject(method = "render", at = @At("TAIL"), remap = false)
    private void sithcompanion$marks(GuiGraphics g, int x, int y, float delta, int flags, CallbackInfo c) {
        if ((flags & 1) == 0) Looks.onTop(g, Minecraft.getInstance().font, ((ItemEmiStack) (Object) this).getItemStack(), x, y);
    }
}

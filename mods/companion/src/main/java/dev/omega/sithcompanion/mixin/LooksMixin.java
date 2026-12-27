package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.Looks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every slot of every screen and the hotbar draw the count here. */
@Mixin(GuiGraphics.class)
public class LooksMixin {
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void sithcompanion$marks(Font font, ItemStack stack, int x, int y, String count, CallbackInfo c) {
        Looks.onTop((GuiGraphics) (Object) this, font, stack, x, y);
    }
}

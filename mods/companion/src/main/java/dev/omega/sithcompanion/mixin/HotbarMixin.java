package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.Looks;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The color behind an item in the hotbar. */
@Mixin(Gui.class)
public class HotbarMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void sithcompanion$behind(GuiGraphics g, int x, int y, float part, Player player, ItemStack stack, int seed, CallbackInfo c) {
        Looks.behind(g, stack, x, y);
    }
}

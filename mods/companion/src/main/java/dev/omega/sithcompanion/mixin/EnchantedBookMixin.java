package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Config;
import net.minecraft.world.item.EnchantedBookItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The purple shimmer would paint over the cover colors of client/Books. */
@Mixin(EnchantedBookItem.class)
public class EnchantedBookMixin {
    @Inject(method = "isFoil", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$plain(CallbackInfoReturnable<Boolean> c) {
        if (Config.ENCHANTED_BOOKS.get()) c.setReturnValue(false);
    }
}

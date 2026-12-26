package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Config;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * This method is only reached for an enchantment with a single level; the others override it. Apothic Infinite
 * (priority 1000) makes that 64 too, so this answers first.
 */
@Mixin(value = Enchantment.class, priority = 2000)
public class CapsMixin {
    @Inject(method = "getMaxLevel", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$cap(CallbackInfoReturnable<Integer> ci) {
        ci.setReturnValue(Math.max(1, Config.listed((Enchantment) (Object) this)));
    }
}

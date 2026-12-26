package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Config;
import dev.shadowsoffire.apotheosis.ench.asm.EnchHooks;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EnchHooks.class, priority = 2000, remap = false)
public class EnchHooksMixin {
    @Inject(method = {"getMaxLevel", "getMaxLootLevel"}, at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$cap(Enchantment e, CallbackInfoReturnable<Integer> ci) {
        int cap = Config.cap(e);
        if (cap > 0) ci.setReturnValue(cap);
    }
}

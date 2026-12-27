package dev.omega.sithcompanion.mixin;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiTags;
import dev.emi.emi.runtime.EmiTagKey;
import dev.omega.sithcompanion.client.EmiDiet;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** All recipes with the same tag use one list of items. See EmiDiet. */
@Mixin(value = EmiTags.class, remap = false)
public class EmiTagsMixin {
    @Inject(method = "getValues", at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$known(EmiTagKey<?> key, CallbackInfoReturnable<List<EmiStack>> c) {
        List<EmiStack> known = EmiDiet.TAGS.get(key);
        if (known != null) c.setReturnValue(known);
    }

    @Inject(method = "getValues", at = @At("RETURN"))
    private static void sithcompanion$learn(EmiTagKey<?> key, CallbackInfoReturnable<List<EmiStack>> c) {
        if (!c.getReturnValue().isEmpty()) EmiDiet.TAGS.putIfAbsent(key, c.getReturnValue());
    }

    @Inject(method = "reload", at = @At("HEAD"))
    private static void sithcompanion$forget(CallbackInfo c) {
        EmiDiet.TAGS.clear();
        EmiDiet.NBT.clear();
    }
}

package dev.omega.sithcompanion.mixin;

import dev.emi.emi.api.stack.ItemEmiStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** EMI draws its list in one batch, without decorations. Enchanted books need theirs. */
@Mixin(value = ItemEmiStack.class, remap = false)
public class EmiBookMixin {
    @Inject(method = "isUnbatchable", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$books(CallbackInfoReturnable<Boolean> c) {
        if (((ItemEmiStack) (Object) this).getItemStack().is(Items.ENCHANTED_BOOK)) c.setReturnValue(true);
    }
}

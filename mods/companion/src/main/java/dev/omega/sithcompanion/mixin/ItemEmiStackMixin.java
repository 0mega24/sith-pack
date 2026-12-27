package dev.omega.sithcompanion.mixin;

import dev.emi.emi.api.stack.ItemEmiStack;
import dev.omega.sithcompanion.client.EmiDiet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Stacks with equal tags share one tag, and give away copies of it. */
@Mixin(ItemEmiStack.class)
public class ItemEmiStackMixin {
    @Redirect(method = "<init>(Lnet/minecraft/world/item/Item;Lnet/minecraft/nbt/CompoundTag;J)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;copy()Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag sithcompanion$share(CompoundTag tag) {
        return EmiDiet.share(tag);
    }

    @Redirect(method = "getItemStack", remap = false, at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/world/item/ItemStack;setTag(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void sithcompanion$own(ItemStack stack, CompoundTag tag) {
        stack.setTag(tag.copy());
    }
}

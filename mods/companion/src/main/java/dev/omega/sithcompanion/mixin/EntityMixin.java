package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.WorldCrafting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "onBelowWorld", at = @At("HEAD"))
    private void sithcompanion$void(CallbackInfo ci) {
        if ((Object) this instanceof ItemEntity item && item.isAlive()) WorldCrafting.fellOut(item);
    }
}

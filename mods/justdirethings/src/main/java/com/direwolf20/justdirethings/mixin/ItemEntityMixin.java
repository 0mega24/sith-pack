package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.common.events.EntityEvents;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge 1.20.1 has no entity tick event: this replaces EntityTickEvent.Post for item entities (fluid drop recipes).
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void afterTick(CallbackInfo ci) {
        EntityEvents.itemEntityTick((ItemEntity) (Object) this);
    }
}

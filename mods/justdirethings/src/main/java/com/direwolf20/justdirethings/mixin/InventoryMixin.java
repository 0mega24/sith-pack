package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.common.events.LivingEntityEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

/**
 * Forge 1.20.1 has no ArmorHurtEvent: this changes the durability damage of each hurt armor piece.
 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {

    @Redirect(
            method = "hurtArmor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V")
    )
    private <T extends LivingEntity> void onHurtArmor(ItemStack armorItemStack, int damage, T entity, Consumer<T> onBroken) {
        int newDamage = LivingEntityEvents.onArmorDamage((Player) entity, armorItemStack, damage);
        armorItemStack.hurtAndBreak(newDamage, entity, onBroken);
    }
}

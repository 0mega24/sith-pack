package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Config;
import dev.shadowsoffire.apotheosis.ench.table.RealEnchantmentHelper;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Apothic Infinite adds what the table picked to the level that an item has. This runs before it (lower priority)
 * and leaves only the room up to the cap. It changes the list in place: a new return value would skip the other mixin.
 */
@Mixin(value = RealEnchantmentHelper.class, priority = 500, remap = false)
public class EnchantTableMixin {
    @Inject(method = "selectEnchantment", at = @At("RETURN"))
    private static void sithcompanion$cap(RandomSource rand, ItemStack stack, int level, float quanta, float arcana, float rect, boolean treasure,
        Set<Enchantment> blacklist, CallbackInfoReturnable<List<EnchantmentInstance>> ci) {
        List<EnchantmentInstance> l = ci.getReturnValue();
        if (l == null || l.isEmpty()) return;
        Map<Enchantment, Integer> has = EnchantmentHelper.getEnchantments(stack);
        l.replaceAll(i -> {
            int cap = Config.cap(i.enchantment);
            return cap == 0 ? i : new EnchantmentInstance(i.enchantment, Math.min(i.level, cap - has.getOrDefault(i.enchantment, 0)));
        });
        l.removeIf(i -> i.level <= 0);
    }
}

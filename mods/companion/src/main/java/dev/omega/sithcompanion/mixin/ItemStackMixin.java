package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.ToolTuning;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private int sithcompanion$wear(int amount, int same, RandomSource random, ServerPlayer player) {
        return ToolTuning.wear((ItemStack) (Object) this, amount, random);
    }
}

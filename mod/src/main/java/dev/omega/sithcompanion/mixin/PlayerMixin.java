package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.Config;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getXpNeededForNextLevel", at = @At("RETURN"), cancellable = true)
    private void sithcompanion$flat(CallbackInfoReturnable<Integer> ci) {
        int from = Config.SPEC.isLoaded() ? Config.FLAT_XP_FROM.get() : -1;
        if (from >= 0 && ((Player) (Object) this).experienceLevel > from) ci.setReturnValue(Config.levelCost(from));
    }
}

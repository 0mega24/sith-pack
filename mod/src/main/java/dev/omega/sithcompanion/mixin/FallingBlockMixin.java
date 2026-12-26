package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.WorldCrafting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Not in AnvilBlock: Apotheosis replaces that class and its landing. */
@Mixin(FallingBlockEntity.class)
public class FallingBlockMixin {
    @Shadow
    private BlockState blockState;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Fallable;onLand(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/item/FallingBlockEntity;)V"))
    private void sithcompanion$press(CallbackInfo ci) {
        FallingBlockEntity me = (FallingBlockEntity) (Object) this;
        if (me.level() instanceof ServerLevel s && blockState.is(BlockTags.ANVIL)) WorldCrafting.anvil(s, me.blockPosition());
    }
}

package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.WorldCrafting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxBlockEntity.class)
public class JukeboxMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void sithcompanion$dance(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (level instanceof ServerLevel s && ((JukeboxBlockEntity) (Object) this).isRecordPlaying()) WorldCrafting.jukebox(s, pos);
    }
}

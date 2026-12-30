package dev.omega.sithcompanion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Precision Mining names its file after the server address. Windows does not allow the colon before a port. */
@Pseudo
@Mixin(targets = "portb.precisionminingrewrite.BehaviourUtil", remap = false)
public class PrecisionMixin {
    @ModifyArg(method = "getToolModeFile", at = @At(value = "INVOKE", target = "Ljava/nio/file/Path;resolve(Ljava/lang/String;)Ljava/nio/file/Path;"))
    private static String sithcompanion$name(String name) {
        return name.replace(':', '_');
    }
}

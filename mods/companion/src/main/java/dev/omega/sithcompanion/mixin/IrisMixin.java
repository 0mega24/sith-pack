package dev.omega.sithcompanion.mixin;

import io.github.douira.glsl_transformer.ast.transform.ASTParser;
import net.irisshaders.iris.Iris;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** When the shaders of a dimension are ready, nobody needs the parsed source again. It is 150 MB. */
@Mixin(value = Iris.class, remap = false)
public class IrisMixin {
    private static final int SIZE = 400;

    @Inject(method = "createPipeline", at = @At("RETURN"))
    private static void sithcompanion$forget(CallbackInfoReturnable<?> c) {
        for (ASTParser p : new ASTParser[] {TransformPatcherAccessor.sithcompanion$transformer(), ASTParser._getInternalInstance()}) {
            p.setParseCacheSizeAndClear(SIZE);
            p.setBuildCacheSizeAndClear(SIZE);
        }
    }
}

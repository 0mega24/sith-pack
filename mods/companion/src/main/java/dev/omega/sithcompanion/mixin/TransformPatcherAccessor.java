package dev.omega.sithcompanion.mixin;

import io.github.douira.glsl_transformer.ast.transform.EnumASTTransformer;
import net.irisshaders.iris.pipeline.transform.TransformPatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TransformPatcher.class, remap = false)
public interface TransformPatcherAccessor {
    @Accessor("transformer")
    static EnumASTTransformer<?, ?> sithcompanion$transformer() {
        throw new AssertionError();
    }
}

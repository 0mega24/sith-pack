package dev.omega.sithcompanion.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.omega.sithcompanion.client.Looks;
import net.irisshaders.iris.vertices.NormalHelper;
import net.irisshaders.iris.vertices.views.QuadView;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * EMI turns the flat items of its list up to the light. With a shader pack, Oculus turns each face back to where it really looks, and they were half as
 * bright. The method is Oculus's own, so this comes after its mixin (1000).
 */
@Mixin(value = BufferBuilder.class, priority = 1100)
public class FlatNormalMixin {
    @Redirect(method = "fillExtendedData", remap = false, at = @At(value = "INVOKE", target = "Lnet/irisshaders/iris/vertices/NormalHelper;computeFaceNormal(Lorg/joml/Vector3f;Lnet/irisshaders/iris/vertices/views/QuadView;)V"))
    private void sithcompanion$up(Vector3f normal, QuadView face) {
        if (Looks.flat == (Object) this) normal.set(0, 1, 0);
        else NormalHelper.computeFaceNormal(normal, face);
    }
}

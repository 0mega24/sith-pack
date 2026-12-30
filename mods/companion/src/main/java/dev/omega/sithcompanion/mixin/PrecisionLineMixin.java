package dev.omega.sithcompanion.mixin;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Precision Mining writes on every tool that it is off. Only on is news. */
@Pseudo
@Mixin(targets = "portb.precisionminingrewrite.PrecisionMining", remap = false)
public class PrecisionLineMixin {
    @Redirect(method = "onRenderTooltip", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean sithcompanion$line(List<Object> lines, Object line) {
        return !(line instanceof Component c && c.getContents() instanceof TranslatableContents t && t.getKey().equals("prsm.tt.false")) && lines.add(line);
    }
}

package dev.omega.sithcompanion.mixin;

import com.gregtechceu.gtceu.api.gui.widget.PatternPreviewWidget;
import com.gregtechceu.gtceu.api.pattern.util.PatternMatchContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashMap;

/** A click on a preview that does not fit its own plan has no list to look in, and GregTech crashes. An empty list shows nothing instead. */
@Mixin(value = PatternPreviewWidget.class, remap = false)
public class PreviewMixin {
    @Redirect(method = "initializePattern", at = @At(value = "INVOKE", target = "Lcom/gregtechceu/gtceu/api/pattern/util/PatternMatchContext;get(Ljava/lang/String;)Ljava/lang/Object;"))
    private Object sithcompanion$never(PatternMatchContext all, String key) {
        Object found = all.get(key);
        return found == null ? new HashMap<>() : found;
    }

}

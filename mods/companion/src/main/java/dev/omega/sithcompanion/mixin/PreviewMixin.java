package dev.omega.sithcompanion.mixin;

import com.gregtechceu.gtceu.api.gui.widget.PatternPreviewWidget;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.util.PatternMatchContext;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.SceneWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import dev.omega.sithcompanion.machine.Design;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

@Mixin(value = PatternPreviewWidget.class, remap = false)
public class PreviewMixin {
    @Shadow @Final public MultiblockMachineDefinition controllerDefinition;
    @Shadow @Final private SceneWidget sceneWidget;
    @Shadow private int index;

    @Unique
    private Design sithcompanion$design() {
        String id = controllerDefinition.getId().getPath();
        return id.startsWith("sith_") ? Design.of(id.substring(5)) : null;
    }

    /** GregTech numbers the pages from 0. Ours are the tiers, so they say which one and with what block. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void sithcompanion$tier(CallbackInfo c) {
        Design d = sithcompanion$design();
        if (d == null) return;
        Block[] parts = d.parts();
        int need = d.role("part").p().length / 3;
        TextTexture text = new TextTexture("").setSupplier(() -> Component.translatable("sithcompanion.machine.page", index + 1, parts.length, need, parts[index].getName()).getString());
        ((WidgetGroup) (Object) this).addWidget(new ImageWidget(3, 13, 134, 28, text.setWidth(134).setDropShadow(true)));
    }

    /** GregTech measures its distance for small machines: the camera would stand inside ours. */
    @Inject(method = "setupScene", at = @At("TAIL"))
    private void sithcompanion$far(CallbackInfo c) {
        Design d = sithcompanion$design();
        if (d != null) sceneWidget.setZoom(d.reach * 1.8F);
    }

    /** A click on a preview that does not fit its own plan has no list to look in, and GregTech crashes. An empty list shows nothing instead. */
    @Redirect(method = "initializePattern", at = @At(value = "INVOKE", target = "Lcom/gregtechceu/gtceu/api/pattern/util/PatternMatchContext;get(Ljava/lang/String;)Ljava/lang/Object;"))
    private Object sithcompanion$never(PatternMatchContext all, String key) {
        Object found = all.get(key);
        return found == null ? new HashMap<>() : found;
    }
}

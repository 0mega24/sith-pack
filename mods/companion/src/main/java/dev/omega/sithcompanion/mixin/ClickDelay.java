package dev.omega.sithcompanion.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The pause between two uses of a held right mouse button. */
@Mixin(Minecraft.class)
public interface ClickDelay {
    @Accessor("rightClickDelay")
    int sithcompanion$delay();

    @Accessor("rightClickDelay")
    void sithcompanion$delay(int ticks);
}

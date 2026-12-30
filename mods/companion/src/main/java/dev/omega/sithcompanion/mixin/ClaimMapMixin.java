package dev.omega.sithcompanion.mixin;

import dev.ftb.mods.ftbchunks.FTBChunks;
import dev.ftb.mods.ftbchunks.client.FTBChunksClient;
import dev.ftb.mods.ftbchunks.client.map.MapRegionData;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FTB Chunks saves each part of its map as five pictures. It wrote the file behind the game, but made the pictures in the game's own tick:
 * 70 ms and 200 MB of garbage. Now both happen on its map thread, where the map is also drawn.
 */
@Mixin(value = MapRegionData.class, remap = false)
public abstract class ClaimMapMixin {
    @Shadow public abstract void write() throws IOException;

    @Inject(method = "write", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$behind(CallbackInfo c) {
        var mc = Minecraft.getInstance();
        if (!mc.isSameThread() || mc.level == null) return; // at the end of a world it is saved at once
        FTBChunksClient.MAP_EXECUTOR.execute(() -> {
            try {
                write();
            } catch (IOException | RuntimeException e) {
                FTBChunks.LOGGER.error("Failed to write a map region", e);
            }
        });
        c.cancel();
    }

    /** The map thread writes the file at once. Later, it could read the old one before that. */
    @Redirect(method = "write", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/ExecutorService;execute(Ljava/lang/Runnable;)V"))
    private void sithcompanion$now(ExecutorService mapThread, Runnable file) {
        if (Minecraft.getInstance().isSameThread()) mapThread.execute(file);
        else file.run();
    }
}

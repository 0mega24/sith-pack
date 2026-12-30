package dev.omega.sithcompanion.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.omega.sithcompanion.client.MapSaver;
import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantLock;
import journeymap.client.model.ImageHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** See {@link MapSaver}. */
@Mixin(value = ImageHolder.class, remap = false)
public abstract class MapPictureMixin {
    @Shadow @Final Path imagePath;
    @Shadow boolean blank;
    @Shadow boolean dirty;
    @Shadow private volatile ReentrantLock writeLock;

    @Shadow public abstract boolean hasTexture();

    @Shadow abstract NativeImage getImage();

    @Inject(method = "writeToDisk", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$behind(boolean async, CallbackInfoReturnable<Boolean> c) {
        if (async || !RenderSystem.isOnRenderThread() || !MapSaver.forgetting || blank || !hasTexture() || getImage() == null) return;
        writeLock.lock();
        try {
            MapSaver.save(imagePath, getImage());
            dirty = false;
        } finally {
            writeLock.unlock();
        }
        c.setReturnValue(true);
    }

    @Inject(method = "getTexture", at = @At("HEAD"))
    private void sithcompanion$newest(CallbackInfoReturnable<?> c) {
        MapSaver.await(imagePath);
    }
}

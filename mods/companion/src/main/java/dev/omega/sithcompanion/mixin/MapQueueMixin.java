package dev.omega.sithcompanion.mixin;

import java.util.concurrent.ConcurrentLinkedQueue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** JourneyMap froze the game on some portals: the game waited for a map tile, and the tile waited for this lock. The queue is safe without it. */
@Mixin(targets = "journeymap.client.task.main.MainTaskController", remap = false)
public class MapQueueMixin {
    @Shadow @Final private ConcurrentLinkedQueue<Object> currentQueue;

    @Inject(method = "addTask", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$add(@Coerce Object task, CallbackInfo c) {
        currentQueue.add(task);
        c.cancel();
    }
}

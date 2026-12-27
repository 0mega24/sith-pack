package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.Setup;
import java.util.concurrent.CompletionStage;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * At the start, models load while the mods still set themselves up. Models are slow, so mods count on being done first. Loaded on demand
 * they are ready at once, and what a mod adds in its setup is missed: 46 Draconic Evolution items were invisible. So models wait.
 */
@Mixin(ModelManager.class)
public class ModelManagerMixin {
    @ModifyArg(method = "reload", at = @At(value = "INVOKE", remap = false, target = "Ljava/util/concurrent/CompletableFuture;thenCombineAsync(Ljava/util/concurrent/CompletionStage;Ljava/util/function/BiFunction;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;", ordinal = 0), index = 0)
    private CompletionStage<?> sithcompanion$afterSetup(CompletionStage<?> states) {
        return states.thenCombine(Setup.DONE, (s, done) -> s);
    }
}

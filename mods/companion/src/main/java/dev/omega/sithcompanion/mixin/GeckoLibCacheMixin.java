package dev.omega.sithcompanion.mixin;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.cache.GeckoLibCache;

/** GeckoLib reads the animations of all mods. The guns have their own player, and theirs are 29 of 31 MB: 160 MB of memory for nothing. */
@Mixin(value = GeckoLibCache.class, remap = false)
public class GeckoLibCacheMixin {
    @Shadow @Final private static Set<String> EXCLUDED_NAMESPACES;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void sithcompanion$guns(CallbackInfo c) {
        EXCLUDED_NAMESPACES.addAll(List.of("tacz", "daffas_arsenal", "lrtactical"));
    }

    /** The list alone only drops them after they are read. */
    @ModifyVariable(method = "loadResources", at = @At("HEAD"), argsOnly = true)
    private static <T> Function<ResourceLocation, T> sithcompanion$skip(Function<ResourceLocation, T> load) {
        return id -> EXCLUDED_NAMESPACES.contains(id.getNamespace()) ? null : load.apply(id);
    }
}

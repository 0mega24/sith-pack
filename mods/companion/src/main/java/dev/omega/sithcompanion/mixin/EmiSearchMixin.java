package dev.omega.sithcompanion.mixin;

import dev.emi.emi.search.EmiSearch;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.searchtree.SuffixArray;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The search tables for names, tooltips, mods and aliases do not need each other, so they are sorted at the same time. */
@Mixin(value = EmiSearch.class, remap = false)
public class EmiSearchMixin {
    @Unique private static final List<CompletableFuture<Void>> sithcompanion$tables = new ArrayList<>();

    @Redirect(method = "bake", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/searchtree/SuffixArray;generate()V", remap = true))
    private static void sithcompanion$sort(SuffixArray<?> table) {
        sithcompanion$tables.add(CompletableFuture.runAsync(table::generate));
    }

    @Inject(method = "bake", at = @At(value = "FIELD", opcode = Opcodes.PUTSTATIC, target = "Ldev/emi/emi/search/EmiSearch;names:Lnet/minecraft/client/searchtree/SuffixArray;"))
    private static void sithcompanion$sorted(CallbackInfo c) {
        sithcompanion$tables.forEach(CompletableFuture::join);
        sithcompanion$tables.clear();
    }
}

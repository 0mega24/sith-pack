package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.AfterEmi;
import java.lang.ref.Reference;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link AfterEmi}. ModernFix keeps the items of an ingredient until memory is full, and the game is slow long before that. */
@Pseudo
@Mixin(targets = "org.embeddedt.modernfix.forge.recipe.IngredientItemStacksSoftReference", remap = false)
public class IngredientStacksMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void sithcompanion$made(Ingredient of, ItemStack[] items, CallbackInfo c) {
        var made = AfterEmi.made;
        if (made != null) made.add(((Reference<?>) (Object) this)::clear);
    }
}

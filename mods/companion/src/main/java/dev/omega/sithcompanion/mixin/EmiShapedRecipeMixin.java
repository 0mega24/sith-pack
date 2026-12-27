package dev.omega.sithcompanion.mixin;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.recipe.EmiShapedRecipe;
import dev.omega.sithcompanion.client.EmiDiet;
import java.util.List;
import net.minecraft.world.item.crafting.CraftingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EmiShapedRecipe.class, remap = false)
public class EmiShapedRecipeMixin {
    @Inject(method = "setRemainders", at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$left(List<EmiIngredient> input, CraftingRecipe recipe, CallbackInfo c) {
        if (EmiDiet.nothingLeft(input, recipe)) c.cancel();
    }
}

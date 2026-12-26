package dev.omega.sithcompanion.mixin;

import dev.omega.sithcompanion.client.DressedChest;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The chests of Sophisticated Storage. The metal corners of a tier stay on top of the paper. */
@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.client.StorageTextureManager", remap = false)
public class StorageTextureMixin {
    @Inject(method = "getWoodChestMaterials", at = @At("RETURN"), cancellable = true)
    private void sithcompanion$dress(ChestType type, WoodType wood, CallbackInfoReturnable<Map<Object, Material>> cir) {
        Material paper = DressedChest.paper(type);
        if (paper == null || cir.getReturnValue() == null) return;
        Map<Object, Material> dressed = new HashMap<>(cir.getReturnValue());
        dressed.replaceAll((part, was) -> part.toString().equals("BASE") ? paper : was);
        cir.setReturnValue(dressed);
    }
}

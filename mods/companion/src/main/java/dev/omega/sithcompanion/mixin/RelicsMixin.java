package dev.omega.sithcompanion.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

/** More Relics asked for the list of all worn things twice for each slot, several times a frame. One list has all the slots. */
@Pseudo
@Mixin(targets = "com.blorb.morerelics.MoreRelicsUtil", remap = false)
public class RelicsMixin {
    @Unique
    private static Class<?> sithcompanion$relic;

    @Inject(method = "actuallyGetEquippedRelics", at = @At("HEAD"), cancellable = true)
    private static void sithcompanion$oneList(LivingEntity entity, CallbackInfoReturnable<List<ItemStack>> c) throws ClassNotFoundException {
        if (sithcompanion$relic == null) sithcompanion$relic = Class.forName("it.hurts.sskirillss.relics.items.relics.base.IRelicItem");
        List<ItemStack> found = new ArrayList<>();
        if (entity instanceof Player p) CuriosApi.getCuriosInventory(p).ifPresent(worn -> {
            var all = worn.getEquippedCurios();
            for (int i = 0; i < all.getSlots(); i++) {
                ItemStack s = all.getStackInSlot(i);
                if (sithcompanion$relic.isInstance(s.getItem())) found.add(s);
            }
        });
        c.setReturnValue(found);
    }
}

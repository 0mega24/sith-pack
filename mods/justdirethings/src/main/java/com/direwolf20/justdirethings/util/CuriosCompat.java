package com.direwolf20.justdirethings.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.function.Consumer;

/**
 * Curios classes load only through this class. Call it only when ModList says "curios" is loaded.
 */
public final class CuriosCompat {
    public static final String MODID = "curios";

    private CuriosCompat() {
    }

    public static void forEachCurio(Player player, Consumer<ItemStack> action) {
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            IItemHandlerModifiable curios = inventory.getEquippedCurios();
            for (int i = 0; i < curios.getSlots(); i++) {
                action.accept(curios.getStackInSlot(i));
            }
        });
    }
}

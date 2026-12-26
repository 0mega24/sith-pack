package com.direwolf20.justdirethings.datagen;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/**
 * Forge 1.20.1 has no data maps: the furnace fuel values are set when the game asks for a burn time.
 * Only ForgeHooks.getBurnTime fires the event.
 */
@Mod.EventBusSubscriber(modid = JustDireThings.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class JustDireDataMaps {
    private static final Map<ResourceLocation, Integer> FURNACE_FUELS = Map.of(
            Registration.Coal_T1.getId(), 4800,
            Registration.CoalBlock_T1.getId(), 48000,
            Registration.Coal_T2.getId(), 14400,
            Registration.CoalBlock_T2.getId(), 144000,
            Registration.Coal_T3.getId(), 43200,
            Registration.CoalBlock_T3.getId(), 432000,
            Registration.Coal_T4.getId(), 129600,
            Registration.CoalBlock_T4.getId(), 1296000,
            Registration.CharcoalBlock.getId(), 16000);

    @SubscribeEvent
    public static void furnaceFuels(FurnaceFuelBurnTimeEvent event) {
        Integer burnTime = FURNACE_FUELS.get(ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem()));
        if (burnTime != null) event.setBurnTime(burnTime);
    }
}

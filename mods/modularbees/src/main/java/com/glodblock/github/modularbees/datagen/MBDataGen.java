package com.glodblock.github.modularbees.datagen;

import com.glodblock.github.modularbees.ModularBees;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModularBees.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class MBDataGen {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent dataEvent) {
        var gen = dataEvent.getGenerator();
        var out = gen.getPackOutput();
        var file = dataEvent.getExistingFileHelper();
        var lookup = dataEvent.getLookupProvider();
        var run = dataEvent.includeServer();
        var block = new MBBlockTagProvider(out, lookup, file);
        gen.addProvider(run, block);
        gen.addProvider(run, new MBFluidTagProvider(out, lookup, file));
        gen.addProvider(run, new MBRecipeProvider(out));
        gen.addProvider(run, new MBItemTagProvider(out, lookup, block.contentsGetter(), file));
    }

}

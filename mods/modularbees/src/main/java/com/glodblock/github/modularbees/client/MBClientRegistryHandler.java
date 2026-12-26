package com.glodblock.github.modularbees.client;

import net.minecraftforge.fml.ModList;
import com.glodblock.github.modularbees.client.gui.MBAlvearyGui;
import com.glodblock.github.modularbees.client.gui.MBBeeExtractorGui;
import com.glodblock.github.modularbees.client.gui.MBDragonGui;
import com.glodblock.github.modularbees.client.gui.MBFeederGui;
import com.glodblock.github.modularbees.client.gui.MBGearboxGui;
import com.glodblock.github.modularbees.client.gui.MBHeaterGui;
import com.glodblock.github.modularbees.client.gui.MBImportGui;
import com.glodblock.github.modularbees.client.gui.MBModularBeehiveGui;
import com.glodblock.github.modularbees.client.gui.MBModularCentrifugeGui;
import com.glodblock.github.modularbees.client.gui.MBOverclockerGui;
import com.glodblock.github.modularbees.client.gui.MBRackGui;
import com.glodblock.github.modularbees.client.gui.MBFrameHousingGui;
import com.glodblock.github.modularbees.client.gui.MBBreederGui;
import com.glodblock.github.modularbees.client.gui.MBTreaterGui;
import com.glodblock.github.modularbees.client.model.ModularConnectModelLoader;
import com.glodblock.github.modularbees.container.ContainerMBAlveary;
import com.glodblock.github.modularbees.container.ContainerMBBeeExtractor;
import com.glodblock.github.modularbees.container.ContainerMBDragon;
import com.glodblock.github.modularbees.container.ContainerMBFeeder;
import com.glodblock.github.modularbees.container.ContainerMBGearbox;
import com.glodblock.github.modularbees.container.ContainerMBHeater;
import com.glodblock.github.modularbees.container.ContainerMBImport;
import com.glodblock.github.modularbees.container.ContainerMBModularBeehive;
import com.glodblock.github.modularbees.container.ContainerMBModularCentrifuge;
import com.glodblock.github.modularbees.container.ContainerMBOverclocker;
import com.glodblock.github.modularbees.container.ContainerMBRack;
import com.glodblock.github.modularbees.container.ContainerMBFrameHousing;
import com.glodblock.github.modularbees.container.ContainerMBBreeder;
import com.glodblock.github.modularbees.container.ContainerMBTreater;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEXClientLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.ModelEvent;

public class MBClientRegistryHandler {

    public static final MBClientRegistryHandler INSTANCE = new MBClientRegistryHandler();

    @SubscribeEvent
    public void registerModels(ModelEvent.RegisterGeometryLoaders event) {
        event.register("connect_model", ModularConnectModelLoader.LOADER);
    }

    @SubscribeEvent
    public void registerGui(FMLClientSetupEvent event) {
        event.enqueueWork(MBClientRegistryHandler::registerScreens);
    }

    private static void registerScreens() {
        MenuScreens.register(ContainerMBModularBeehive.TYPE.castType(), MBModularBeehiveGui::new);
        MenuScreens.register(ContainerMBAlveary.TYPE.castType(), MBAlvearyGui::new);
        MenuScreens.register(ContainerMBFeeder.TYPE.castType(), MBFeederGui::new);
        MenuScreens.register(ContainerMBOverclocker.TYPE.castType(), MBOverclockerGui::new);
        MenuScreens.register(ContainerMBTreater.TYPE.castType(), MBTreaterGui::new);
        MenuScreens.register(ContainerMBFrameHousing.TYPE.castType(), MBFrameHousingGui::new);
        MenuScreens.register(ContainerMBBreeder.TYPE.castType(), MBBreederGui::new);
        MenuScreens.register(ContainerMBDragon.TYPE.castType(), MBDragonGui::new);
        MenuScreens.register(ContainerMBModularCentrifuge.TYPE.castType(), MBModularCentrifugeGui::new);
        MenuScreens.register(ContainerMBImport.TYPE.castType(), MBImportGui::new);
        MenuScreens.register(ContainerMBHeater.TYPE.castType(), MBHeaterGui::new);
        MenuScreens.register(ContainerMBGearbox.TYPE.castType(), MBGearboxGui::new);
        MenuScreens.register(ContainerMBBeeExtractor.TYPE.castType(), MBBeeExtractorGui::new);
        MenuScreens.register(ContainerMBRack.TYPE.castType(), MBRackGui::new);
        if (ModList.get().isLoaded(ModIDs.AE2)) {
            AEXClientLoader.initGui();
        }
    }

}

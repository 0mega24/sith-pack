package com.glodblock.github.modularbees;

import net.minecraftforge.fml.ModList;
import com.glodblock.github.modularbees.client.MBClientRegistryHandler;
import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.MBRegistryHandler;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.fluids.FluidDragonBreath;
import com.glodblock.github.modularbees.common.demo.DemoCommand;
import com.glodblock.github.modularbees.common.hooks.TooltipHook;
import com.glodblock.github.modularbees.common.recipe.ElectrodeRecipe;
import com.glodblock.github.modularbees.dynamic.DyDataPack;
import com.glodblock.github.modularbees.dynamic.DyResourcePack;
import com.glodblock.github.modularbees.dynamic.MBPackSource;
import com.glodblock.github.modularbees.network.MBNetworkHandler;
import com.glodblock.github.modularbees.util.CombCentrifugeLookup;
import com.glodblock.github.modularbees.util.DataProvider;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEXSingletons;
import com.glodblock.github.modularbees.xmod.cc.PeripheralInit;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(ModularBees.MODID)
public class ModularBees {

    public static final String MODID = "modularbees";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static ModularBees INSTANCE;
    public static final DyDataPack DATA_PACK = new DyDataPack();
    public static final DyResourcePack RESOURCE_PACK = new DyResourcePack();

    public ModularBees() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        assert INSTANCE == null;
        INSTANCE = this;
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MBConfig.SPEC);
        bus.addListener((RegisterEvent e) -> {
            MBRegistryHandler.INSTANCE.registerFluid(e);
            if (e.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
                e.register(Registries.CREATIVE_MODE_TAB, MBRegistryHandler.INSTANCE::registerTab);
                return;
            }
            if (e.getRegistryKey().equals(Registries.BLOCK)) {
                MBSingletons.init(MBRegistryHandler.INSTANCE);
                if (ModList.get().isLoaded(ModIDs.AE2)) {
                    AEXSingletons.init(MBRegistryHandler.INSTANCE);
                }
                MBRegistryHandler.INSTANCE.runRegister();
            }
        });
        if (FMLEnvironment.dist.isClient()) {
            bus.register(MBClientRegistryHandler.INSTANCE);
        }
        bus.addListener(this::commonSetup);
        bus.addListener(this::clientSetup);
        bus.addListener(this::addPackFinders);
        // Glodium 1.20 registers the channel when the handler is constructed, so touch it here.
        MBNetworkHandler.INSTANCE.getClass();
        bus.register(MBRegistryHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(TooltipHook.INSTANCE);
        MinecraftForge.EVENT_BUS.register(ElectrodeRecipe.class);
        MinecraftForge.EVENT_BUS.register(CombCentrifugeLookup.class);
        MinecraftForge.EVENT_BUS.register(DemoCommand.class);
        InterModComms.sendTo("invtweaks", "blacklist-screen", () -> "com.glodblock.github.modularbees.client.gui.*");
    }

    public void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            RESOURCE_PACK.clear(event.getPackType());
            event.addRepositorySource(new MBPackSource("modularbees:dynamic_assets", event.getPackType(), RESOURCE_PACK::build));
        } else if (event.getPackType() == PackType.SERVER_DATA) {
            DATA_PACK.clear(event.getPackType());
            this.collectData();
            event.addRepositorySource(new MBPackSource("modularbees:dynamic_data", event.getPackType(), DATA_PACK::build));
        }
    }

    public void commonSetup(FMLCommonSetupEvent event) {
        MBRegistryHandler.INSTANCE.init();
        if (ModList.get().isLoaded(ModIDs.CC)) {
            PeripheralInit.init();
        }
    }

    public void clientSetup(FMLClientSetupEvent event) {
        ItemBlockRenderTypes.setRenderLayer(FluidDragonBreath.getFluid(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(FluidDragonBreath.getFlowFluid(), RenderType.translucent());
    }

    public static ResourceLocation id(String id) {
        return new ResourceLocation(MODID, id);
    }

    private void collectData() {
        for (var item : MBRegistryHandler.INSTANCE.getItems()) {
            if (item instanceof DataProvider provider) {
                provider.load(DATA_PACK);
            }
        }
    }

}

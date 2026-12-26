package com.glodblock.github.modularbees.common;

import com.glodblock.github.glodium.registry.RegistryHandler;
import com.glodblock.github.glodium.util.GlodUtil;
import net.minecraftforge.fml.ModList;
import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.blocks.base.BlockMBTileBase;
import com.glodblock.github.modularbees.common.fluids.FluidDragonBreath;
import com.glodblock.github.modularbees.common.recipe.ElectrodeRecipe;
import com.glodblock.github.modularbees.common.recipe.TreaterRecipe;
import com.glodblock.github.modularbees.common.tileentities.base.TileMBBase;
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
import com.glodblock.github.modularbees.container.base.MBGuiHandler;
import com.glodblock.github.modularbees.util.RegisterTask;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEXCommonLoader;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MBRegistryHandler extends RegistryHandler {

    public static final MBRegistryHandler INSTANCE = new MBRegistryHandler();

    public MBRegistryHandler() {
        super(ModularBees.MODID);
    }

    public <T extends TileMBBase> void block(String name, BlockMBTileBase<T> block, Class<T> clazz, BlockEntityType.BlockEntitySupplier<? extends T> supplier) {
        block.bindTileEntity(clazz, GlodUtil.getTileType(clazz, supplier, block));
        block(name, block, b -> block.createItem());
        tile(name, block.getBlockEntityType());
    }

    public void init() {

    }

    @Override
    protected void onRegisterBlocks() {
        super.onRegisterBlocks();
        // Special handler for fluid block
        ForgeRegistries.BLOCKS.register(ModularBees.id("dragon_breath"), MBSingletons.DRAGON_BREATH);
        this.blocks.forEach(e -> {
            if (e.getRight() instanceof RegisterTask task) {
                task.onRegister(ModularBees.id(e.getLeft()));
            }
        });
    }

    @Override
    protected void onRegisterItems() {
        super.onRegisterItems();
        this.items.forEach(e -> {
            if (e.getRight() instanceof RegisterTask task) {
                task.onRegister(ModularBees.id(e.getLeft()));
            }
        });
    }

    private void registerContainer() {
        MBGuiHandler.registerResolver(MBGuiHandler.TileResolver::new);
        ContainerMBModularBeehive.TYPE.register();
        ContainerMBAlveary.TYPE.register();
        ContainerMBFeeder.TYPE.register();
        ContainerMBOverclocker.TYPE.register();
        ContainerMBTreater.TYPE.register();
        ContainerMBFrameHousing.TYPE.register();
        ContainerMBBreeder.TYPE.register();
        ContainerMBDragon.TYPE.register();
        ContainerMBModularCentrifuge.TYPE.register();
        ContainerMBImport.TYPE.register();
        ContainerMBHeater.TYPE.register();
        ContainerMBGearbox.TYPE.register();
        ContainerMBBeeExtractor.TYPE.register();
        ContainerMBRack.TYPE.register();
        if (ModList.get().isLoaded(ModIDs.AE2)) {
            AEXCommonLoader.init();
        }
    }

    private void registerRecipe() {
        ForgeRegistries.RECIPE_TYPES.register(TreaterRecipe.ID, TreaterRecipe.TYPE);
        ForgeRegistries.RECIPE_SERIALIZERS.register(TreaterRecipe.ID, TreaterRecipe.SERIALIZER);
        ForgeRegistries.RECIPE_TYPES.register(ElectrodeRecipe.ID, ElectrodeRecipe.TYPE);
        ForgeRegistries.RECIPE_SERIALIZERS.register(ElectrodeRecipe.ID, ElectrodeRecipe.SERIALIZER);
    }

    // Fluid events fire before the block event on 1.20.1, so fluids register in their own events.
    public void registerFluid(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.FLUID_TYPES, ModularBees.id("dragon_breath"), () -> FluidDragonBreath.TYPE);
        event.register(ForgeRegistries.Keys.FLUIDS, ModularBees.id("dragon_breath"), FluidDragonBreath::getFluid);
        event.register(ForgeRegistries.Keys.FLUIDS, ModularBees.id("dragon_breath_flow"), FluidDragonBreath::getFlowFluid);
    }

    // Glodium 1.20 only has runRegister(RegisterEvent); this no-arg version registers the extras.
    public void runRegister() {
        this.registerContainer();
        this.registerRecipe();
    }

    public Collection<ItemLike> getItems() {
        return Stream.concat(this.items.stream(), this.blocks.stream()).map(Pair::getRight).collect(Collectors.toList());
    }

    public Collection<Block> getBlocks() {
        return this.blocks.stream().map(Pair::getRight).collect(Collectors.toList());
    }

    public void registerTab(RegisterEvent.RegisterHelper<CreativeModeTab> helper) {
        var tab = CreativeModeTab.builder()
                .icon(() -> new ItemStack(MBSingletons.MODULAR_BEEHIVE_CORE))
                .title(Component.translatable("itemGroup.mb"))
                .displayItems((p, o) -> {
                    for (Pair<String, Item> entry : this.items) {
                        o.accept(entry.getRight());
                    }
                    for (Pair<String, Block> entry : this.blocks) {
                        o.accept(entry.getRight());
                    }
                })
                .build();
        helper.register(ModularBees.id("tab_main"), tab);
    }

}

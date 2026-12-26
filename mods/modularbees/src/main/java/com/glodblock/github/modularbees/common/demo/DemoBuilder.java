package com.glodblock.github.modularbees.common.demo;

import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.blocks.base.BlockMBBase;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.common.tileentities.base.TileMBOverclocker;
import com.glodblock.github.modularbees.common.tileentities.base.UpgradeRack;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeGearbox;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeHeater;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeImport;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeLink;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileModularCentrifuge;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveAlveary;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveBreeder;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveFeeder;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveFrameHousing;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveLink;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveOverclocker;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveTreater;
import com.glodblock.github.modularbees.common.tileentities.hive.TileModularBeehive;
import com.glodblock.github.modularbees.util.GameConstants;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEDemo;
import cy.jdkdigital.productivebees.common.item.BeeCage;
import cy.jdkdigital.productivebees.init.ModEntities;
import cy.jdkdigital.productivebees.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Builds a working hive and a centrifuge for the demo command and the GameTest. Positions are (depth, lateral, height)
 * from the origin: depth runs along {@code dir} (away from the player), lateral to the right of it, height up.
 * Only the ProductiveBees bees that are not solitary can live in an alveary, so the breeding pair is lumber + rancher.
 */
public final class DemoBuilder {

    // The two cores are 5 blocks apart sideways, with a gap of two blocks between the cubes.
    private static final int CENTRIFUGE_LATERAL = 5;
    private static final int POWER = 2 * GameConstants.M;

    /** {@code meChest} is null when AE2 is not loaded. */
    public record Result(BlockPos hive, BlockPos centrifuge, BlockPos meChest) {
    }

    private final ServerLevel level;
    private final BlockPos origin;
    private final Direction dir;

    private DemoBuilder(ServerLevel level, BlockPos origin, Direction dir) {
        this.level = level;
        this.origin = origin;
        this.dir = dir;
    }

    /** Origin is the ground block in front of the core's column; the structures grow away from {@code dir}. */
    public static Result build(ServerLevel level, BlockPos origin, Direction dir) {
        return new DemoBuilder(level, origin, dir).run();
    }

    public static BlockPos pos(BlockPos origin, Direction dir, int depth, int lateral, int height) {
        return origin.relative(dir, depth).relative(dir.getClockWise(), lateral).above(height);
    }

    private BlockPos at(int depth, int lateral, int height) {
        return pos(this.origin, this.dir, depth, lateral, height);
    }

    private void put(int depth, int lateral, int height, Block block) {
        this.put(depth, lateral, height, block, this.dir.getOpposite());
    }

    private void put(int depth, int lateral, int height, Block block, Direction facing) {
        BlockState state = block.defaultBlockState();
        if (block instanceof BlockMBBase base && !base.getRotorStrategy().isNone()) {
            state = state.setValue(base.getRotorStrategy().property(), facing);
        }
        this.level.setBlock(this.at(depth, lateral, height), state, 3);
    }

    @SuppressWarnings("unchecked")
    private <T> T tile(int depth, int lateral, int height) {
        return (T) this.level.getBlockEntity(this.at(depth, lateral, height));
    }

    private Result run() {
        for (int d = 0; d <= 3; d++) {
            for (int l = -1; l <= CENTRIFUGE_LATERAL + 1; l++) {
                for (int h = 0; h <= 3; h++) {
                    this.level.setBlock(this.at(d, l, h), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        this.buildHive();
        this.buildCentrifuge();
        boolean ae = ModList.get().isLoaded(ModIDs.AE2);
        if (ae) {
            AEDemo.placeHatches(this.level, this.origin, this.dir, CENTRIFUGE_LATERAL);
        }
        this.fillHive();
        this.fillCentrifuge();
        TileModularBeehive hive = this.tile(0, 0, 1);
        TileModularCentrifuge centrifuge = this.tile(0, CENTRIFUGE_LATERAL, 1);
        // Same call the core makes when a player opens the GUI.
        hive.formStructure();
        centrifuge.formStructure();
        TileBeehiveLink hiveLink = this.tile(1, 1, 1);
        TileCentrifugeLink centrifugeLink = this.tile(1, CENTRIFUGE_LATERAL - 1, 1);
        // Same pairing as the Link Wand.
        hiveLink.setPartner(GlobalPos.of(this.level.dimension(), centrifugeLink.getBlockPos()));
        centrifugeLink.setPartner(GlobalPos.of(this.level.dimension(), hiveLink.getBlockPos()));
        BlockPos meChest = ae ? AEDemo.buildNetwork(this.level, this.origin, this.dir, CENTRIFUGE_LATERAL) : null;
        return new Result(hive.getBlockPos(), centrifuge.getBlockPos(), meChest);
    }

    private void buildHive() {
        for (int d = 0; d < 3; d++) {
            for (int l = -1; l <= 1; l++) {
                for (int h = 0; h < 3; h++) {
                    this.put(d, l, h, MBSingletons.MODULAR_BEEHIVE_PART);
                }
            }
        }
        this.put(0, 0, 1, MBSingletons.MODULAR_BEEHIVE_CORE);
        this.put(0, -1, 2, MBSingletons.MODULAR_ALVEARY);
        this.put(0, 0, 2, MBSingletons.MODULAR_FEEDER);
        this.put(0, 1, 2, MBSingletons.MODULAR_ALVEARY);
        this.put(0, -1, 1, MBSingletons.MODULAR_TREATER);
        this.put(0, 1, 1, MBSingletons.MODULAR_FRAME_HOUSING);
        this.put(0, -1, 0, MBSingletons.MODULAR_BEEHIVE_OVERCLOCKER);
        this.put(0, 0, 0, MBSingletons.MODULAR_BREEDER);
        this.put(0, 1, 0, MBSingletons.MODULAR_BEEHIVE_RACK);
        this.put(1, -1, 1, MBSingletons.MODULAR_DRAGON_HIVE);
        this.put(1, 1, 1, MBSingletons.MODULAR_BEEHIVE_LINK);
        this.put(1, 0, 2, MBSingletons.MODULAR_BEEHIVE_STACKER);
        this.put(2, 0, 0, MBSingletons.MODULAR_BEEHIVE_EXPORT, this.dir);
        this.put(3, 0, 0, Blocks.CHEST);
    }

    private void buildCentrifuge() {
        int c = CENTRIFUGE_LATERAL;
        for (int d = 0; d < 3; d++) {
            for (int l = c - 1; l <= c + 1; l++) {
                for (int h = 0; h < 3; h++) {
                    // The bottom layer is only the four corners.
                    if (h > 0 || (d != 1 && l != c)) {
                        this.put(d, l, h, MBSingletons.MODULAR_CENTRIFUGE_PART);
                    }
                }
            }
        }
        this.put(0, c, 1, MBSingletons.MODULAR_CENTRIFUGE_CORE);
        this.put(0, c - 1, 2, MBSingletons.MODULAR_CENTRIFUGE_GEARBOX);
        this.put(0, c, 2, MBSingletons.MODULAR_CENTRIFUGE_OVERCLOCKER);
        this.put(0, c + 1, 2, MBSingletons.MODULAR_CENTRIFUGE_HEATER);
        this.put(0, c - 1, 1, MBSingletons.MODULAR_CENTRIFUGE_IMPORT);
        this.put(0, c + 1, 1, MBSingletons.MODULAR_CENTRIFUGE_RACK);
        this.put(1, c - 1, 1, MBSingletons.MODULAR_CENTRIFUGE_LINK);
        this.put(2, c, 1, MBSingletons.MODULAR_CENTRIFUGE_EXPORT, this.dir);
        this.put(3, c, 1, Blocks.CHEST);
    }

    private void fillHive() {
        // An alveary takes one bee from its cage slot, so the pair needs one alveary each.
        TileBeehiveAlveary left = this.tile(0, -1, 2);
        TileBeehiveAlveary right = this.tile(0, 1, 2);
        this.fill(left.getHandlerByName("in"), this.cage("productivebees:lumber_bee"));
        this.fill(right.getHandlerByName("in"), this.cage("productivebees:rancher_bee"));
        this.fill(this.<TileBeehiveFeeder>tile(0, 0, 2).getHandlerByName(""),
                new ItemStack(Items.POPPY, 16), new ItemStack(Items.DANDELION, 16), new ItemStack(Items.OAK_LOG, 16), new ItemStack(Items.COAL_BLOCK, 16));
        this.fill(this.<TileBeehiveTreater>tile(0, -1, 1).getHandlerByName(""),
                new ItemStack(ModItems.HONEY_TREAT.get(), 32), new ItemStack(MBSingletons.HONEY_JELLY, 32));
        this.fill(this.<TileBeehiveFrameHousing>tile(0, 1, 1).getHandlerByName(""),
                new ItemStack(MBSingletons.HONEY_FRAME), new ItemStack(MBSingletons.RESILIENT_FRAME), new ItemStack(MBSingletons.MUTATION_FRAME));
        TileBeehiveOverclocker overclocker = this.tile(0, -1, 0);
        this.fill(overclocker.getHandlerByName(""), new ItemStack(MBSingletons.ELECTRODE_IRON));
        overclocker.getEnergyStorage().forceInsertEnergy(POWER, false);
        TileBeehiveBreeder breeder = this.tile(0, 0, 0);
        this.fill(breeder.getHandlerByName("cage"), new ItemStack(ModItems.BEE_CAGE.get(), 16));
        this.fill(breeder.getHandlerByName("foods"), new ItemStack(Items.POPPY, 16), new ItemStack(Items.DANDELION, 16), new ItemStack(Items.OXEYE_DAISY, 16));
        this.fill(this.<UpgradeRack>tile(0, 1, 0).getUpgrades(),
                new ItemStack(ModItems.UPGRADE_TIME.get()), new ItemStack(ModItems.UPGRADE_PRODUCTIVITY.get()), new ItemStack(ModItems.UPGRADE_PRODUCTIVITY_2.get()));
        this.fill(this.<TileModularBeehive>tile(0, 0, 1).getHandlerByName("upgrade"),
                new ItemStack(ModItems.UPGRADE_TIME.get()), new ItemStack(ModItems.UPGRADE_TIME.get()), new ItemStack(ModItems.UPGRADE_PRODUCTIVITY.get()));
    }

    private void fillCentrifuge() {
        int c = CENTRIFUGE_LATERAL;
        this.fill(this.<TileCentrifugeGearbox>tile(0, c - 1, 2).getHandlerByName(""), new ItemStack(ModItems.WAX.get(), 32));
        TileMBOverclocker overclocker = this.tile(0, c, 2);
        this.fill(overclocker.getHandlerByName(""), new ItemStack(MBSingletons.ELECTRODE_IRON));
        overclocker.getEnergyStorage().forceInsertEnergy(POWER, false);
        this.<TileCentrifugeHeater>tile(0, c + 1, 2).getEnergyStorage().forceInsertEnergy(POWER, false);
        this.fill(this.<TileCentrifugeImport>tile(0, c - 1, 1).getHandlerByName(""), new ItemStack(ModItems.SUGARBAG_HONEYCOMB.get(), 16));
        this.fill(this.<UpgradeRack>tile(0, c + 1, 1).getUpgrades(),
                new ItemStack(MBSingletons.UPGRADE_TIME_2), new ItemStack(MBSingletons.UPGRADE_STABILITY));
        this.fill(this.<TileModularCentrifuge>tile(0, c, 1).getHandlerByName("upgrade"),
                new ItemStack(ModItems.UPGRADE_TIME.get()), new ItemStack(MBSingletons.UPGRADE_TIME_2),
                new ItemStack(ModItems.UPGRADE_PRODUCTIVITY.get()), new ItemStack(MBSingletons.UPGRADE_STABILITY));
    }

    private void fill(MBItemInventory inv, ItemStack... stacks) {
        for (int i = 0; i < stacks.length && i < inv.getSlots(); i++) {
            inv.setStackInSlot(i, stacks[i]);
        }
    }

    private ItemStack cage(String type) {
        var stack = new ItemStack(ModItems.STURDY_BEE_CAGE.get());
        BeeCage.captureEntity(bee(this.level, type), stack);
        return stack;
    }

    // ProductiveBees' own types are entities; data bees use the configurable entity.
    static Bee bee(ServerLevel level, String type) {
        var id = new ResourceLocation(type);
        Bee bee = null;
        if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
            bee = EntityType.BEE.equals(ForgeRegistries.ENTITY_TYPES.getValue(id)) ? null
                    : ForgeRegistries.ENTITY_TYPES.getValue(id).create(level) instanceof Bee b ? b : null;
        }
        if (bee == null) {
            var configurable = ModEntities.CONFIGURABLE_BEE.get().create(level);
            configurable.setBeeType(type);
            configurable.setDefaultAttributes();
            bee = configurable;
        }
        return bee;
    }

}

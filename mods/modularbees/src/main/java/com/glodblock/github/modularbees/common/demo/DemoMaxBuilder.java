package com.glodblock.github.modularbees.common.demo;

import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.blocks.base.BlockMBBase;
import com.glodblock.github.modularbees.common.tileentities.base.UpgradeRack;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveAlveary;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveFeeder;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveOverclocker;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveTreater;
import com.glodblock.github.modularbees.common.tileentities.hive.TileModularBeehive;
import com.glodblock.github.modularbees.util.GameConstants;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEDemo;
import com.glodblock.github.modularbees.xmod.mek.MekDemo;
import cy.jdkdigital.productivebees.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;

import java.util.ArrayDeque;

/**
 * The "lazy max" hive: a full 3x3x3 hive that one ME Beehive Import keeps running. Positions are (depth, lateral,
 * height) as in {@link DemoBuilder}. The left face (lateral -1) holds the 7 Overclockers, facing outward to the cable
 * plate of {@link MekDemo}; the back face has the ME hatches; everything else is a queue of the other parts.
 */
public final class DemoMaxBuilder {

    private static final String BEE = "productivebees:lumber_bee";
    private static final int POWER = 2 * GameConstants.M;
    private static final int OVERCLOCKERS = 7;

    /** {@code meChest} is null when AE2 is not loaded. */
    public record Result(BlockPos hive, BlockPos meChest, boolean ae, boolean mek) {
    }

    private DemoMaxBuilder() {
    }

    public static Result build(ServerLevel level, BlockPos origin, Direction dir) {
        for (int d = -1; d <= 3; d++) {
            for (int l = -3; l <= 4; l++) {
                for (int h = 0; h <= 3; h++) {
                    level.setBlock(DemoBuilder.pos(origin, dir, d, l, h), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        boolean ae = ModList.get().isLoaded(ModIDs.AE2);
        boolean mek = ModList.get().isLoaded(ModIDs.MEKANISM);
        // The ME hatches take the place of two parts, so the parts loop skips them.
        BlockPos meChest = ae ? AEDemo.buildMaxNetwork(level, origin, dir) : null;
        var rest = new ArrayDeque<Block>();
        // Without the ME hatches their two spots hold two more Treaters instead.
        queue(rest, 7, MBSingletons.MODULAR_ALVEARY);
        queue(rest, 1, MBSingletons.MODULAR_FEEDER);
        queue(rest, 3, MBSingletons.MODULAR_BEEHIVE_RACK);
        queue(rest, ae ? 6 : 8, MBSingletons.MODULAR_TREATER);
        int overclockers = 0;
        for (int d = 0; d < 3; d++) {
            for (int l = -1; l <= 1; l++) {
                for (int h = 0; h < 3; h++) {
                    boolean core = d == 0 && l == 0 && h == 1;
                    boolean hatch = ae && d == 2 && h == 1 && l >= 0;
                    if (hatch) {
                        continue;
                    }
                    Block block = core ? MBSingletons.MODULAR_BEEHIVE_CORE
                            : l == -1 && overclockers < OVERCLOCKERS ? MBSingletons.MODULAR_BEEHIVE_OVERCLOCKER : rest.poll();
                    if (block == MBSingletons.MODULAR_BEEHIVE_OVERCLOCKER) {
                        overclockers++;
                    }
                    put(level, DemoBuilder.pos(origin, dir, d, l, h), block, l == -1 ? dir.getCounterClockWise() : dir.getOpposite());
                }
            }
        }
        if (mek) {
            MekDemo.build(level, origin, dir);
        }
        TileModularBeehive hive = (TileModularBeehive) level.getBlockEntity(DemoBuilder.pos(origin, dir, 0, 0, 1));
        fill(level, origin, dir, hive);
        hive.formStructure();
        return new Result(hive.getBlockPos(), meChest, ae, mek);
    }

    private static void queue(ArrayDeque<Block> rest, int count, Block block) {
        for (int i = 0; i < count; i++) {
            rest.add(block);
        }
    }

    private static void put(ServerLevel level, BlockPos pos, Block block, Direction facing) {
        var state = block.defaultBlockState();
        if (block instanceof BlockMBBase base && !base.getRotorStrategy().isNone()) {
            state = state.setValue(base.getRotorStrategy().property(), facing);
        }
        level.setBlock(pos, state, 3);
    }

    // Every part gets a starting stock, so the hive also runs when the ME import or the cables are missing.
    private static void fill(ServerLevel level, BlockPos origin, Direction dir, TileModularBeehive hive) {
        int rack = 0;
        for (int d = 0; d < 3; d++) {
            for (int l = -1; l <= 1; l++) {
                for (int h = 0; h < 3; h++) {
                    var te = level.getBlockEntity(DemoBuilder.pos(origin, dir, d, l, h));
                    if (te instanceof TileBeehiveAlveary alveary) {
                        for (int i = 0; i < TileBeehiveAlveary.MAX_BEES; i++) {
                            alveary.addBee(level, DemoBuilder.bee(level, BEE));
                        }
                    } else if (te instanceof TileBeehiveFeeder feeder) {
                        feeder.getHandlerByName("").setStackInSlot(0, new ItemStack(Items.OAK_LOG, 64));
                    } else if (te instanceof TileBeehiveTreater treater) {
                        treater.getHandlerByName("").setStackInSlot(0, new ItemStack(MBSingletons.SOUL_TREAT, 64));
                    } else if (te instanceof TileBeehiveOverclocker overclocker) {
                        overclocker.getHandlerByName("").setStackInSlot(0, new ItemStack(MBSingletons.ELECTRODE_NETHERITE));
                        overclocker.getEnergyStorage().forceInsertEnergy(POWER, false);
                    } else if (te instanceof UpgradeRack upgradeRack) {
                        var inv = upgradeRack.getUpgrades();
                        // The first rack trades one Productivity IV for a Time upgrade.
                        int start = 0;
                        if (rack++ == 0) {
                            inv.setStackInSlot(0, new ItemStack(ModItems.UPGRADE_TIME.get()));
                            start = 1;
                        }
                        for (int i = start; i < inv.getSlots(); i++) {
                            inv.setStackInSlot(i, new ItemStack(ModItems.UPGRADE_PRODUCTIVITY_4.get()));
                        }
                    }
                }
            }
        }
        var core = hive.getHandlerByName("upgrade");
        core.setStackInSlot(0, new ItemStack(MBSingletons.UPGRADE_TIME_2));
        core.setStackInSlot(1, new ItemStack(MBSingletons.UPGRADE_TIME_2));
        core.setStackInSlot(2, new ItemStack(ModItems.UPGRADE_PRODUCTIVITY_4.get()));
        core.setStackInSlot(3, new ItemStack(ModItems.UPGRADE_PRODUCTIVITY_4.get()));
    }

}

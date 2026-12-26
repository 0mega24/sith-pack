package com.glodblock.github.modularbees.xmod.mek;

import com.glodblock.github.modularbees.common.demo.DemoBuilder;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tile.TileEntityEnergyCube;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/**
 * Power for the max demo: a plate of Ultimate Universal Cables one block outside the hive's left face (lateral -2),
 * with a full Creative Energy Cube behind it. The Overclockers on that face look outward, so each touches a cable.
 * Positions are (depth, lateral, height) as in {@link DemoBuilder}.
 */
public final class MekDemo {

    private MekDemo() {
    }

    public static void build(ServerLevel level, BlockPos origin, Direction dir) {
        var cable = MekanismBlocks.ULTIMATE_UNIVERSAL_CABLE.getBlock().defaultBlockState();
        for (int d = 0; d < 3; d++) {
            for (int h = 0; h < 3; h++) {
                level.setBlock(DemoBuilder.pos(origin, dir, d, -2, h), cable, 3);
            }
        }
        var cubePos = DemoBuilder.pos(origin, dir, 1, -3, 1);
        level.setBlock(cubePos, MekanismBlocks.CREATIVE_ENERGY_CUBE.getBlock().defaultBlockState(), 3);
        var cube = (TileEntityEnergyCube) level.getBlockEntity(cubePos);
        cube.getEnergyContainer().setEnergy(cube.getTier().getMaxEnergy());
    }

}

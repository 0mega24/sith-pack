package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.caps.FluidHandlerHost;
import com.glodblock.github.modularbees.common.caps.ItemHandlerHost;
import com.glodblock.github.modularbees.common.inventory.ProxyFluidInventory;
import com.glodblock.github.modularbees.common.inventory.ProxyItemInventory;
import com.glodblock.github.modularbees.util.ServerTickTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.EmptyFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.EmptyHandler;

public class TileBeehiveExport extends TileBeehivePart implements ServerTickTile, ItemHandlerHost, FluidHandlerHost {

    private static final int AUTO_EXPORT_INTERVAL = MBConfig.AUTO_EXPORT_INTERVAL.get();
    private final IItemHandler item;
    private final IFluidHandler fluid;
    private long tick = 0;

    public TileBeehiveExport(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileBeehiveExport.class, TileBeehiveExport::new, MBSingletons.MODULAR_BEEHIVE_EXPORT), pos, state);
        this.item = new ProxyItemInventory(this::getHostItemInventory);
        this.fluid = new ProxyFluidInventory(this::getHostFluidInventory);
    }

    private IItemHandler getHostItemInventory() {
        if (this.isActive() && this.core instanceof TileModularBeehive beehive) {
            return beehive.getItemInventory();
        } else {
            return EmptyHandler.INSTANCE;
        }
    }

    private IFluidHandler getHostFluidInventory() {
        if (this.isActive() && this.core instanceof TileModularBeehive beehive) {
            return beehive.getFluidInventory();
        } else {
            return EmptyFluidHandler.INSTANCE;
        }
    }

    public void onFacingChange() {
        this.invalidateCapabilities();
    }

    @Override
    public IItemHandler getItemInventory() {
        return this.item;
    }

    @Override
    public IFluidHandler getFluidInventory() {
        return this.fluid;
    }

    @Override
    public void tickServer(Level world, BlockState state) {
        if (this.isActive()) {
            this.tick++;
            if (this.tick % AUTO_EXPORT_INTERVAL == 0) {
                var facing = this.getFacing();
                var itemTarget = this.getNeighborCap(ForgeCapabilities.ITEM_HANDLER, facing);
                if (itemTarget != null) {
                    for (int x = 0; x < this.item.getSlots(); x ++) {
                        var stack = this.item.extractItem(x, Integer.MAX_VALUE, true);
                        if (stack.isEmpty()) {
                            continue;
                        }
                        var stored = stack.copy();
                        for (int y = 0; y < itemTarget.getSlots(); y ++) {
                            if (stack.isEmpty()) {
                                break;
                            }
                            stack = itemTarget.insertItem(y, stack.copy(), false);
                        }
                        this.item.extractItem(x, stored.getCount() - stack.getCount(), false);
                    }
                }
                var fluidTarget = this.getNeighborCap(ForgeCapabilities.FLUID_HANDLER, facing);
                if (fluidTarget != null) {
                    var stack = this.fluid.getFluidInTank(0);
                    var filled = fluidTarget.fill(stack.copy(), IFluidHandler.FluidAction.EXECUTE);
                    this.fluid.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
    }

    public Direction getFacing() {
        return MBSingletons.MODULAR_BEEHIVE_EXPORT.getFacing(this.getBlockState());
    }

}

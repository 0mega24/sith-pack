package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.common.inventory.SlotListener;
import com.glodblock.github.modularbees.common.tileentities.base.UpgradeRack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TileBeehiveRack extends TileBeehivePart implements UpgradeRack, SlotListener {

    private final MBItemInventory upgrade = new MBItemInventory(this, SLOTS, s -> TileModularBeehive.ACCEPT_UPGRADES.contains(s.getItem())).setSlotLimit(1);

    public TileBeehiveRack(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileBeehiveRack.class, TileBeehiveRack::new, MBSingletons.MODULAR_BEEHIVE_RACK), pos, state);
    }

    @Override
    public MBItemInventory getUpgrades() {
        return this.upgrade;
    }

    @Override
    public void onChange(IItemHandler inv, int slot) {
        if (this.isActive() && this.core instanceof TileModularBeehive hive) {
            hive.updateUpgrade();
        }
    }

    @Override
    public void saveTag(CompoundTag data) {
        super.saveTag(data);
        data.put("upgrade", this.upgrade.serializeNBT());
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        this.upgrade.deserializeNBT(data.getCompound("upgrade"));
    }

    @Override
    public void addInventoryDrops(Level level, @NotNull BlockPos pos, List<ItemStack> drops) {
        drops.addAll(this.upgrade.toList());
    }

}

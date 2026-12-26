package com.glodblock.github.modularbees.common.tileentities.centrifuge;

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

public class TileCentrifugeRack extends TileCentrifugePart implements UpgradeRack, SlotListener {

    private final MBItemInventory upgrade = new MBItemInventory(this, SLOTS, s -> TileModularCentrifuge.ACCEPT_UPGRADES.contains(s.getItem())).setSlotLimit(1);

    public TileCentrifugeRack(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileCentrifugeRack.class, TileCentrifugeRack::new, MBSingletons.MODULAR_CENTRIFUGE_RACK), pos, state);
    }

    @Override
    public MBItemInventory getUpgrades() {
        return this.upgrade;
    }

    @Override
    public void onChange(IItemHandler inv, int slot) {
        if (this.isActive() && this.core instanceof TileModularCentrifuge centrifuge) {
            centrifuge.updateUpgrade();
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

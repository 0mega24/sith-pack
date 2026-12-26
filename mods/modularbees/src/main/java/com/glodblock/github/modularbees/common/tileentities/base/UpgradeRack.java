package com.glodblock.github.modularbees.common.tileentities.base;

import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.util.GameUtil;
import com.glodblock.github.modularbees.util.UpgradeMath;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** A structure part that holds extra upgrades for its core, at a lower strength than the core slots. */
public interface UpgradeRack {

    int SLOTS = 5;

    BlockPos getBlockPos();

    MBItemInventory getUpgrades();

    // Sorted by position so the strength of a rack does not change between loads.
    static List<UpgradeRack> sorted(List<UpgradeRack> racks) {
        return racks.stream().sorted(Comparator.comparingLong(r -> r.getBlockPos().asLong())).toList();
    }

    static double weighted(MBItemInventory core, List<UpgradeRack> sortedRacks, Item item) {
        var rackCounts = new int[sortedRacks.size()];
        for (int i = 0; i < rackCounts.length; i++) {
            rackCounts[i] = sortedRacks.get(i).getUpgrades().countStack(item);
        }
        var strength = MBConfig.RACK_STRENGTH.get().stream().mapToDouble(Double::doubleValue).toArray();
        return UpgradeMath.weightedCount(core.countStack(item), rackCounts, strength);
    }

    static boolean contains(MBItemInventory core, List<UpgradeRack> racks, Predicate<ItemStack> filter) {
        return core.contains(filter) || racks.stream().anyMatch(r -> r.getUpgrades().contains(filter));
    }

    /** Insert the held upgrade, or take the last one out on shift + empty hand. Null: open the GUI. */
    default InteractionResult interact(Level level, Player p, InteractionHand hand) {
        var inv = this.getUpgrades();
        var held = p.getItemInHand(hand);
        if (held.isEmpty()) {
            if (!p.isShiftKeyDown()) {
                return null;
            }
            for (int i = inv.getSlots() - 1; i >= 0; i--) {
                if (!inv.getStackInSlot(i).isEmpty()) {
                    if (!level.isClientSide()) {
                        var out = inv.extractItem(i, 1, false);
                        if (!p.addItem(out)) {
                            GameUtil.spawnDrops(level, p.getOnPos(), List.of(out));
                        }
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide());
                }
            }
            return null;
        }
        for (int i = 0; i < inv.getSlots(); i++) {
            if (inv.insertItem(i, held.copyWithCount(1), true).isEmpty()) {
                if (!level.isClientSide()) {
                    inv.insertItem(i, held.copyWithCount(1), false);
                    held.shrink(1);
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        return null;
    }

}

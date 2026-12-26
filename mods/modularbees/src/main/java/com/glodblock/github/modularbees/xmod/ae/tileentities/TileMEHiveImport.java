package com.glodblock.github.modularbees.xmod.ae.tileentities;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.common.recipe.ElectrodeRecipe;
import com.glodblock.github.modularbees.common.recipe.TreaterRecipe;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveBreeder;
import com.glodblock.github.modularbees.common.tileentities.hive.TileModularBeehive;
import com.glodblock.github.modularbees.xmod.ae.AEXSingletons;
import cy.jdkdigital.productivebees.common.item.BeeCage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;

public class TileMEHiveImport extends TileMEImport {

    public TileMEHiveImport(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileMEHiveImport.class, TileMEHiveImport::new, AEXSingletons.ME_BEEHIVE_IMPORT), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return AEXSingletons.ME_BEEHIVE_IMPORT.getName();
    }

    /**
     * Pulls each configured item straight into the hive's input parts; the buffer slots stay unused.
     */
    @Override
    protected void updateStorage() {
        var storage = this.getMEStorage();
        if (storage == null || !(this.core instanceof TileModularBeehive hive)) {
            return;
        }
        for (int slot = 0; slot < this.config.getSlots(); slot++) {
            var wanted = this.config.getStackInSlot(slot);
            if (wanted.isEmpty()) {
                continue;
            }
            // Same order as the brief: breeders, then treaters, then overclockers
            var targets = new ArrayList<MBItemInventory>();
            for (var breeder : hive.getBreeders()) {
                targets.add(breeder.getHandlerByName(wanted.getItem() instanceof BeeCage ? "cage" : "foods"));
            }
            if (this.isTreaterFood(wanted)) {
                hive.getTreaters().forEach(t -> targets.add(t.getHandlerByName("foods")));
            }
            hive.getOverclockers().forEach(o -> targets.add(o.getHandlerByName("electrode")));
            for (var inv : targets) {
                this.fill(storage, inv, wanted);
            }
        }
    }

    // Simulate the insert first and take from ME only what fits
    private void fill(MEStorage storage, MBItemInventory inv, ItemStack wanted) {
        var key = AEItemKey.of(wanted);
        var fit = wanted.getMaxStackSize() - insert(inv, wanted.copyWithCount(wanted.getMaxStackSize()), true).getCount();
        if (fit <= 0) {
            return;
        }
        var got = (int) storage.extract(key, fit, Actionable.MODULATE, this.getSource());
        if (got <= 0) {
            return;
        }
        var rest = insert(inv, wanted.copyWithCount(got), false);
        if (!rest.isEmpty()) {
            storage.insert(key, rest.getCount(), Actionable.MODULATE, this.getSource());
        }
    }

    // insertItem applies the part's own filter and slot limit
    private static ItemStack insert(MBItemInventory inv, ItemStack stack, boolean simulate) {
        for (int i = 0; i < inv.getSlots() && !stack.isEmpty(); i++) {
            stack = inv.insertItem(i, stack, simulate);
        }
        return stack;
    }

    private boolean isTreaterFood(ItemStack stack) {
        return this.level != null && this.level.getRecipeManager().byType(TreaterRecipe.TYPE).values().stream().anyMatch(r -> r.isValidInput(stack));
    }

    @Override
    protected boolean isValid(ItemStack stack) {
        return stack.getItem() instanceof BeeCage && !BeeCage.isFilled(stack)
                || TileBeehiveBreeder.isBreedingItem(stack)
                || this.isTreaterFood(stack)
                || this.level != null && ElectrodeRecipe.getCache(this.level).containsKey(stack.getItem());
    }

    @Override
    protected Direction getFacing() {
        return AEXSingletons.ME_BEEHIVE_IMPORT.getFacing(this.getBlockState());
    }

    @Override
    protected ItemLike getRepresentativeItem() {
        return AEXSingletons.ME_BEEHIVE_IMPORT;
    }

}

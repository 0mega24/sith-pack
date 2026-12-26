package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.tileentities.base.LinkTile;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeLink;
import com.glodblock.github.modularbees.util.ServerTickTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

public class TileBeehiveLink extends TileBeehivePart implements ServerTickTile, LinkTile {

    private static final int INTERVAL = 20;
    @Nullable
    private GlobalPos partner;

    public TileBeehiveLink(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileBeehiveLink.class, TileBeehiveLink::new, MBSingletons.MODULAR_BEEHIVE_LINK), pos, state);
    }

    @Nullable
    @Override
    public GlobalPos getPartner() {
        return this.partner;
    }

    @Override
    public void setPartner(@Nullable GlobalPos partner) {
        this.partner = partner;
        this.setChanged();
    }

    @Override
    public void saveTag(CompoundTag data) {
        super.saveTag(data);
        LinkTile.save(this.partner, data);
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        this.partner = LinkTile.load(data);
    }

    @Override
    public void tickServer(Level world, BlockState state) {
        if (world.getGameTime() % INTERVAL != 0 || this.partner == null || !this.isActive() || !(this.core instanceof TileModularBeehive hive)) {
            return;
        }
        // Both ends must name each other, so a stale pointer after a re-pair does nothing.
        if (!(LinkTile.resolve(world, this.partner) instanceof TileCentrifugeLink link)
                || !GlobalPos.of(world.dimension(), this.worldPosition).equals(link.getPartner())) {
            return;
        }
        var centrifuge = link.getCentrifuge();
        if (centrifuge == null) {
            return;
        }
        var from = hive.getItemInventory();
        var to = centrifuge.getCombinedInputs();
        for (int i = 0; i < from.getSlots(); i++) {
            var stack = from.extractItem(i, Integer.MAX_VALUE, true);
            if (stack.isEmpty() || !centrifuge.validInput(stack)) {
                continue;
            }
            // Insert first, then extract only what fit: an item is never deleted.
            var left = ItemHandlerHelper.insertItem(to, stack.copy(), false);
            from.extractItem(i, stack.getCount() - left.getCount(), false);
        }
    }

}

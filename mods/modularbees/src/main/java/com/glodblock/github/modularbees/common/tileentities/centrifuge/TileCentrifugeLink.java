package com.glodblock.github.modularbees.common.tileentities.centrifuge;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.tileentities.base.LinkTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TileCentrifugeLink extends TileCentrifugePart implements LinkTile {

    @Nullable
    private GlobalPos partner;

    public TileCentrifugeLink(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileCentrifugeLink.class, TileCentrifugeLink::new, MBSingletons.MODULAR_CENTRIFUGE_LINK), pos, state);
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

    @Nullable
    public TileModularCentrifuge getCentrifuge() {
        return this.isActive() && this.core instanceof TileModularCentrifuge centrifuge ? centrifuge : null;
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

}

package com.glodblock.github.modularbees.common.tileentities.base;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.caps.EnergyHandlerHost;
import com.glodblock.github.modularbees.common.caps.FluidHandlerHost;
import com.glodblock.github.modularbees.common.caps.ItemHandlerHost;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TileMBBase extends BlockEntity {

    // 3 handler kinds x (6 sides + null side)
    private final LazyOptional<?>[] capCache = new LazyOptional<?>[21];

    public TileMBBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void addInventoryDrops(Level level, @NotNull BlockPos pos, List<ItemStack> drops) {

    }

    @SuppressWarnings("deprecation")
    public boolean isLoaded() {
        if (this.level == null) {
            return false;
        }
        return this.level.hasChunkAt(this.worldPosition);
    }

    public boolean isClient() {
        if (this.level == null) {
            return false;
        }
        return this.level.isClientSide;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public final void load(@NotNull CompoundTag tag) {
        if (tag.contains("#upd", 7) && tag.size() == 1) {
            byte[] updateData = tag.getByteArray("#upd");
            if (this.readUpdateData(new FriendlyByteBuf(Unpooled.wrappedBuffer(updateData))) && this.level != null) {
                this.requestModelDataUpdate();
                this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 0);
            }
        } else {
            super.load(tag);
            this.loadTag(tag);
        }
    }

    @Override
    public final void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        this.saveTag(tag);
    }

    public void saveTag(CompoundTag data) {

    }

    public void loadTag(CompoundTag data) {

    }

    protected boolean readFromStream(FriendlyByteBuf data) {
        return false;
    }

    protected void writeToStream(FriendlyByteBuf data) {
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag data = new CompoundTag();
        FriendlyByteBuf stream = new FriendlyByteBuf(Unpooled.buffer());
        this.writeToStream(stream);
        stream.capacity(stream.readableBytes());
        data.putByteArray("#upd", stream.array());
        return data;
    }

    private boolean readUpdateData(FriendlyByteBuf stream) {
        boolean output = false;
        try {
            output = this.readFromStream(stream);
        } catch (Throwable err) {
            ModularBees.LOGGER.warn("Fail to read client update data.", err);
        }
        return output;
    }

    @Nullable
    public MBItemInventory getHandlerByName(String name) {
        return null;
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        int kind;
        if (cap == ForgeCapabilities.ITEM_HANDLER && this instanceof ItemHandlerHost) {
            kind = 0;
        } else if (cap == ForgeCapabilities.FLUID_HANDLER && this instanceof FluidHandlerHost) {
            kind = 1;
        } else if (cap == ForgeCapabilities.ENERGY && this instanceof EnergyHandlerHost) {
            kind = 2;
        } else {
            return super.getCapability(cap, side);
        }
        int i = kind * 7 + (side == null ? 6 : side.ordinal());
        var cached = this.capCache[i];
        if (cached == null) {
            cached = switch (kind) {
                case 0 -> LazyOptional.of(() -> ((ItemHandlerHost) this).getItemInventory(side));
                case 1 -> LazyOptional.of(() -> ((FluidHandlerHost) this).getFluidInventory(side));
                default -> LazyOptional.of(() -> ((EnergyHandlerHost) this).getEnergyStorage(side));
            };
            this.capCache[i] = cached;
        }
        return cached.cast();
    }

    @Nullable
    protected <T> T getNeighborCap(Capability<T> cap, Direction facing) {
        if (this.level == null) {
            return null;
        }
        var be = this.level.getBlockEntity(this.worldPosition.relative(facing));
        return be == null ? null : be.getCapability(cap, facing.getOpposite()).orElse(null);
    }

    // Forge has no invalidateCapabilities(): drop the cached handlers so the next lookup rebuilds them.
    public void invalidateCapabilities() {
        for (int i = 0; i < this.capCache.length; i++) {
            if (this.capCache[i] != null) {
                this.capCache[i].invalidate();
                this.capCache[i] = null;
            }
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.invalidateCapabilities();
    }

    public final void markDirty() {
        if (this.level != null) {
            this.level.blockEntityChanged(this.worldPosition);
        }
    }

}

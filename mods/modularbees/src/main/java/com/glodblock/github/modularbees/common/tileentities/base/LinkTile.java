package com.glodblock.github.modularbees.common.tileentities.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A hive or centrifuge link part. The partner is stored in the same NBT keys on the tiles and on the wand.
 */
public interface LinkTile {

    String DIM_KEY = "link_dim";
    String POS_KEY = "link_pos";

    @Nullable
    GlobalPos getPartner();

    void setPartner(@Nullable GlobalPos partner);

    static void save(@Nullable GlobalPos pos, CompoundTag tag) {
        if (pos == null) {
            tag.remove(DIM_KEY);
            tag.remove(POS_KEY);
        } else {
            tag.putString(DIM_KEY, pos.dimension().location().toString());
            tag.putLong(POS_KEY, pos.pos().asLong());
        }
    }

    @Nullable
    static GlobalPos load(@Nullable CompoundTag tag) {
        if (tag == null || !tag.contains(DIM_KEY) || !tag.contains(POS_KEY)) {
            return null;
        }
        var id = ResourceLocation.tryParse(tag.getString(DIM_KEY));
        return id == null ? null : GlobalPos.of(ResourceKey.create(Registries.DIMENSION, id), BlockPos.of(tag.getLong(POS_KEY)));
    }

    // Null when the dimension or the chunk is not loaded: a link never loads chunks.
    @Nullable
    @SuppressWarnings("deprecation")
    static BlockEntity resolve(Level from, @Nullable GlobalPos pos) {
        if (pos == null || from.getServer() == null) {
            return null;
        }
        var level = from.getServer().getLevel(pos.dimension());
        return level == null || !level.hasChunkAt(pos.pos()) ? null : level.getBlockEntity(pos.pos());
    }

    static InteractionResult describe(@Nullable LinkTile tile, Level level, Player player) {
        if (tile == null || level.isClientSide) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        var partner = tile.getPartner();
        if (partner == null) {
            player.sendSystemMessage(Component.translatable("modularbees.link.unpaired"));
        } else {
            var p = partner.pos();
            player.sendSystemMessage(Component.translatable("modularbees.link.paired",
                    p.getX(), p.getY(), p.getZ(), partner.dimension().location().toString()));
        }
        return InteractionResult.SUCCESS;
    }

}

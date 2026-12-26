package com.direwolf20.justdirethings.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class NBTHelpers {
    public static void writeVec3(FriendlyByteBuf buf, Vec3 vec3) {
        buf.writeDouble(vec3.x);
        buf.writeDouble(vec3.y);
        buf.writeDouble(vec3.z);
    }

    public static Vec3 readVec3(FriendlyByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public record GlobalVec3(ResourceKey<Level> dimension, Vec3 position) {
        public String toVec3ShortString() {
            return String.format("%.2f, %.2f, %.2f", position.x(), position.y(), position.z());
        }
    }

    public record BoundInventory(GlobalPos globalPos, Direction direction) {
        public static BoundInventory fromNBT(CompoundTag tag) {
            BoundInventory boundInventory = null;
            if (tag.contains("boundinventory") && tag.contains("boundinventory_side")) {
                GlobalPos globalPos = NBTHelpers.nbtToGlobalPos(tag.getCompound("boundinventory"));
                if (globalPos == null) return null;
                boundInventory = new BoundInventory(globalPos, Direction.values()[tag.getInt("boundinventory_side")]);
            }
            return boundInventory;
        }

        public static CompoundTag toNBT(BoundInventory boundInventory) {
            CompoundTag tag = new CompoundTag();
            tag.put("boundinventory", NBTHelpers.globalPosToNBT(boundInventory.globalPos));
            tag.putInt("boundinventory_side", boundInventory.direction.ordinal());
            return tag;
        }
    }

    public record PortalDestination(GlobalVec3 globalVec3, Direction direction, String name) {
        public static final PortalDestination EMPTY = new PortalDestination(new GlobalVec3(Level.OVERWORLD, Vec3.ZERO), Direction.DOWN, "EMPTY");

        public static PortalDestination fromNBT(CompoundTag tag) {
            PortalDestination portalDestination = null;
            if (tag.contains("globalVec3") && tag.contains("direction") && tag.contains("name")) {
                GlobalVec3 globalVec = NBTHelpers.nbtToGlobalVec3(tag.getCompound("globalVec3"));
                if (globalVec == null) return null;
                portalDestination = new PortalDestination(globalVec, Direction.values()[tag.getInt("direction")], tag.getString("name"));
            }
            return portalDestination;
        }

        public static CompoundTag toNBT(PortalDestination portalDestination) {
            CompoundTag tag = new CompoundTag();
            tag.put("globalVec3", NBTHelpers.globalVec3ToNBT(portalDestination.globalVec3));
            tag.putInt("direction", portalDestination.direction.ordinal());
            tag.putString("name", portalDestination.name);
            return tag;
        }
    }

    public static CompoundTag globalPosToNBT(GlobalPos globalPos) {
        CompoundTag tag = new CompoundTag();
        tag.putString("dimension", globalPos.dimension().location().toString());
        tag.put("blockpos", NbtUtils.writeBlockPos(globalPos.pos()));
        return tag;
    }

    public static GlobalPos nbtToGlobalPos(CompoundTag tag) {
        ResourceKey<Level> levelKey;
        if (tag.contains("dimension"))
            levelKey = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("dimension")));
        else
            return null;
        BlockPos blockPos = tag.contains("blockpos") ? NbtUtils.readBlockPos(tag.getCompound("blockpos")) : BlockPos.ZERO;
        return blockPos.equals(BlockPos.ZERO) ? null : GlobalPos.of(levelKey, blockPos);
    }


    public static CompoundTag globalVec3ToNBT(ResourceKey<Level> level, Vec3 position) {
        CompoundTag tag = new CompoundTag();
        tag.putString("dimension", level.location().toString());
        tag.putDouble("vec3x", position.x);
        tag.putDouble("vec3y", position.y);
        tag.putDouble("vec3z", position.z);
        return tag;
    }

    public static CompoundTag globalVec3ToNBT(GlobalVec3 globalVec3) {
        CompoundTag tag = new CompoundTag();
        tag.putString("dimension", globalVec3.dimension.location().toString());
        tag.putDouble("vec3x", globalVec3.position.x);
        tag.putDouble("vec3y", globalVec3.position.y);
        tag.putDouble("vec3z", globalVec3.position.z);
        return tag;
    }

    public static GlobalVec3 nbtToGlobalVec3(CompoundTag tag) {
        if (!tag.contains("dimension")) return null;
        ResourceKey<Level> levelKey = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("dimension")));
        double x = tag.getDouble("vec3x");
        double y = tag.getDouble("vec3y");
        double z = tag.getDouble("vec3z");
        return new GlobalVec3(levelKey, new Vec3(x, y, z));
    }

    public static CompoundTag vec3ToNBT(Vec3 vec3) {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("vec3x", vec3.x);
        tag.putDouble("vec3y", vec3.y);
        tag.putDouble("vec3z", vec3.z);
        return tag;
    }

    public static Vec3 nbtToVec3(CompoundTag tag) {
        double x = tag.getDouble("vec3x");
        double y = tag.getDouble("vec3y");
        double z = tag.getDouble("vec3z");
        return new Vec3(x, y, z);
    }
}

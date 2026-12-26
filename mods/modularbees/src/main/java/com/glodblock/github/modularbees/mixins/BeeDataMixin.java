package com.glodblock.github.modularbees.mixins;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BeehiveBlockEntity.BeeData.class)
public abstract class BeeDataMixin {

    @Shadow
    @Final
    private CompoundTag entityData;

    @Override
    public int hashCode() {
        return this.entityData.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof BeehiveBlockEntity.BeeData other) {
            return other.entityData.equals(this.entityData);
        }
        return false;
    }

}

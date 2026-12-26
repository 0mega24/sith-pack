package com.direwolf20.justdirethings.common.items.interfaces;

import net.minecraft.nbt.CompoundTag;

public class ToolRecords {
    public record AbilityCooldown(String abilityName, int cooldownTicks, boolean isactive) {
        //Same keys as the cooldown NBT of ref-1.20.4
        public static AbilityCooldown fromNBT(CompoundTag tag) {
            return new AbilityCooldown(tag.getString("ability"), tag.getInt("cooldown"), tag.getBoolean("active"));
        }

        public static CompoundTag toNBT(AbilityCooldown abilityCooldown) {
            CompoundTag tag = new CompoundTag();
            tag.putString("ability", abilityCooldown.abilityName);
            tag.putInt("cooldown", abilityCooldown.cooldownTicks);
            tag.putBoolean("active", abilityCooldown.isactive);
            return tag;
        }
    }

    public record AbilityBinding(String abilityName, int key, boolean isMouse, boolean requireEquipped) {
        public static AbilityBinding fromNBT(CompoundTag tag) {
            return new AbilityBinding(tag.getString("ability_name"), tag.getInt("key"), tag.getBoolean("is_mouse"), tag.getBoolean("require_equipped"));
        }

        public static CompoundTag toNBT(AbilityBinding abilityBinding) {
            CompoundTag tag = new CompoundTag();
            tag.putString("ability_name", abilityBinding.abilityName);
            tag.putInt("key", abilityBinding.key);
            tag.putBoolean("is_mouse", abilityBinding.isMouse);
            tag.putBoolean("require_equipped", abilityBinding.requireEquipped);
            return tag;
        }
    }
}

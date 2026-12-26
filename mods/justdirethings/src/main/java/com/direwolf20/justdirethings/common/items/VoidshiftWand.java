package com.direwolf20.justdirethings.common.items;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import com.direwolf20.justdirethings.common.capabilities.ItemCapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import com.direwolf20.justdirethings.common.items.interfaces.*;

public class VoidshiftWand extends BaseToggleableTool implements PoweredItem, LeftClickableTool {
    public VoidshiftWand() {
        super(new Properties()
                .durability(200)
                .fireResistant());
        registerAbility(Ability.AIRBURST, new AbilityParams(1, 4, 1, 4));
        registerAbility(Ability.VOIDSHIFT, new AbilityParams(1, 15, 1, 15));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ItemCapabilityProvider(null, ItemCapabilityProvider.energy(stack), null);
    }
}

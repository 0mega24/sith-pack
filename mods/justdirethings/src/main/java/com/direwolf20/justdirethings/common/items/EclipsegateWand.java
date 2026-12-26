package com.direwolf20.justdirethings.common.items;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import com.direwolf20.justdirethings.common.capabilities.ItemCapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import com.direwolf20.justdirethings.common.items.interfaces.*;

public class EclipsegateWand extends BaseToggleableTool implements PoweredItem, LeftClickableTool {
    public EclipsegateWand() {
        super(new Properties()
                .durability(200)
                .fireResistant());
        registerAbility(Ability.AIRBURST, new AbilityParams(1, 8, 1, 8));
        registerAbility(Ability.VOIDSHIFT, new AbilityParams(1, 30, 1, 30));
        registerAbility(Ability.ECLIPSEGATE, new AbilityParams(1, 20, 1, 20));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ItemCapabilityProvider(null, ItemCapabilityProvider.energy(stack), null);
    }

    @Override
    public int getMaxEnergy() {
        return 100000;
    }
}

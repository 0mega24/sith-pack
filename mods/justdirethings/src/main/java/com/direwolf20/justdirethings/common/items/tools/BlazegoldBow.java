package com.direwolf20.justdirethings.common.items.tools;

import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.capabilities.ComponentItemHandler;
import org.jetbrains.annotations.Nullable;
import com.direwolf20.justdirethings.common.capabilities.ItemCapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.Helpers;
import com.direwolf20.justdirethings.common.items.tools.basetools.BaseBow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class BlazegoldBow extends BaseBow {
    public BlazegoldBow() {
        super(new Properties().durability(450).fireResistant());
        registerAbility(Ability.POTIONARROW);
        registerAbility(Ability.SPLASH);
        registerAbility(Ability.LAVAREPAIR);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ItemCapabilityProvider(() -> new ComponentItemHandler(stack, JustDireDataComponents.TOOL_CONTENTS, 2), null, null);
    }

    public float getMaxDraw() {
        return 17;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (canUseAbility(stack, Ability.LAVAREPAIR))
            return Helpers.doLavaRepair(stack, entity);
        return false;
    }
}

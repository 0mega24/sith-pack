package com.direwolf20.justdirethings.common.items.tools;

import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.capabilities.ComponentItemHandler;
import org.jetbrains.annotations.Nullable;
import com.direwolf20.justdirethings.common.capabilities.ItemCapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.PoweredTool;
import com.direwolf20.justdirethings.common.items.tools.basetools.BaseBow;
import net.minecraft.world.item.ItemStack;

public class CelestigemBow extends BaseBow implements PoweredTool {
    public CelestigemBow() {
        super(new Properties().durability(450).fireResistant());
        registerAbility(Ability.POTIONARROW);
        registerAbility(Ability.SPLASH);
        registerAbility(Ability.LINGERING);
        registerAbility(Ability.HOMING);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ItemCapabilityProvider(() -> new ComponentItemHandler(stack, JustDireDataComponents.TOOL_CONTENTS, 3), ItemCapabilityProvider.energy(stack), null);
    }

    public float getMaxDraw() {
        return 14;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return isPowerBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return getPowerBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int color = getPowerBarColor(stack);
        if (color == -1)
            return super.getBarColor(stack);
        return color;
    }
}

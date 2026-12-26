package com.direwolf20.justdirethings.common.items.tools;

import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.capabilities.ComponentItemHandler;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import com.direwolf20.justdirethings.common.capabilities.ItemCapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.tools.basetools.BaseBow;

public class FerricoreBow extends BaseBow {
    public FerricoreBow() {
        super(new Properties().durability(250));
        registerAbility(Ability.POTIONARROW);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ItemCapabilityProvider(() -> new ComponentItemHandler(stack, JustDireDataComponents.TOOL_CONTENTS, 1), null, null);
    }
}

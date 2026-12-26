package dev.omega.sithcompanion.compat;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.api.IRuneColorProvider;
import org.violetmoon.quark.content.tools.base.RuneColor;

/** Quark draws the glint of an item in the colour that this names. Without Quark it is purple. */
public final class Glint {
    private static final RuneColor[] COLORS = {RuneColor.LIGHT_BLUE, RuneColor.ORANGE, RuneColor.RAINBOW};
    private static final Capability<IRuneColorProvider> COLOR = CapabilityManager.get(new CapabilityToken<>() {});

    public static ICapabilityProvider of(int tier) {
        LazyOptional<IRuneColorProvider> color = LazyOptional.of(() -> s -> COLORS[Math.min(tier, COLORS.length) - 1]);
        return new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                return COLOR.orEmpty(cap, color);
            }
        };
    }

    private Glint() {}
}

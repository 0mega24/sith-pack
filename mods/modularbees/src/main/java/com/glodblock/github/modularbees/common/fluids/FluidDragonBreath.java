package com.glodblock.github.modularbees.common.fluids;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.MBSingletons;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public abstract class FluidDragonBreath extends ForgeFlowingFluid {

    public static final FluidType TYPE = new FluidType(FluidType.Properties.create()
            .canExtinguish(true)
            .supportsBoating(true)
            .fallDistanceModifier(0)
            .temperature(1000)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BOTTLE_FILL_DRAGONBREATH)
            .lightLevel(8)) {
        @Override
        public void initializeClient(@NotNull Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public @NotNull ResourceLocation getStillTexture() {
                    return ModularBees.id("block/dragon_breath_still");
                }

                @Override
                public @NotNull ResourceLocation getFlowingTexture() {
                    return ModularBees.id("block/dragon_breath_flow");
                }

                @Override
                public @NotNull ResourceLocation getOverlayTexture() {
                    return ModularBees.id("block/dragon_breath_flow");
                }

                @Override
                public @NotNull ResourceLocation getRenderOverlayTexture(@NotNull Minecraft mc) {
                    return ModularBees.id("textures/block/dragon_breath_under.png");
                }
            });
        }
    };

    protected FluidDragonBreath() {
        super(new Properties(() -> TYPE, FluidDragonBreath::getFluid, FluidDragonBreath::getFlowFluid)
                .slopeFindDistance(8)
                .explosionResistance(100)
                .bucket(() -> MBSingletons.DRAGON_BREATH_BUCKET)
                .block(() -> MBSingletons.DRAGON_BREATH)
        );
    }

    public static ForgeFlowingFluid getFluid() {
        return Still.INSTANCE;
    }

    public static ForgeFlowingFluid getFlowFluid() {
        return Flow.INSTANCE;
    }

    @Override
    public @NotNull Fluid getFlowing() {
        return Flow.INSTANCE;
    }

    @Override
    public @NotNull Fluid getSource() {
        return Still.INSTANCE;
    }

    private static class Still extends FluidDragonBreath {

        static FluidDragonBreath INSTANCE = new Still();

        @Override
        public boolean isSource(@NotNull FluidState state) {
            return true;
        }

        @Override
        public int getAmount(@NotNull FluidState state) {
            return 8;
        }

    }

    private static class Flow extends FluidDragonBreath {

        static FluidDragonBreath INSTANCE = new Flow();

        @Override
        protected void createFluidStateDefinition(StateDefinition.@NotNull Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(@NotNull FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(@NotNull FluidState state) {
            return false;
        }

    }

}

package com.direwolf20.justdirethings.common.capabilities;

import com.direwolf20.justdirethings.common.items.FluidCanister;
import com.direwolf20.justdirethings.common.items.PolymorphicWand;
import com.direwolf20.justdirethings.common.items.PolymorphicWandV2;
import com.direwolf20.justdirethings.common.items.PortalGunV2;
import com.direwolf20.justdirethings.common.items.TimeWand;
import com.direwolf20.justdirethings.common.items.interfaces.PoweredItem;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The item capabilities of 1.21 RegisterCapabilitiesEvent.registerItem. Return one from the item's
 * initCapabilities. A null supplier means the item has no such capability. Each lookup builds a new
 * handler, and the handlers keep their state in the stack NBT, so a handler never goes stale.
 */
public class ItemCapabilityProvider implements ICapabilityProvider {
    @Nullable
    private final NonNullSupplier<IItemHandler> items;
    @Nullable
    private final NonNullSupplier<IEnergyStorage> energy;
    @Nullable
    private final NonNullSupplier<IFluidHandlerItem> fluid;

    public ItemCapabilityProvider(@Nullable NonNullSupplier<IItemHandler> items, @Nullable NonNullSupplier<IEnergyStorage> energy, @Nullable NonNullSupplier<IFluidHandlerItem> fluid) {
        this.items = items;
        this.energy = energy;
        this.fluid = fluid;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && items != null)
            return LazyOptional.of(items).cast();
        if (cap == ForgeCapabilities.ENERGY && energy != null)
            return LazyOptional.of(energy).cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER_ITEM && fluid != null)
            return LazyOptional.of(fluid).cast();
        return LazyOptional.empty();
    }

    private static int capacity(ItemStack itemStack) {
        int capacity = 1000000; //Default
        if (itemStack.getItem() instanceof PoweredItem poweredItem) {
            capacity = poweredItem.getMaxEnergy();
        }
        return capacity;
    }

    /** Energy of the powered tools, armor, wands and bows. */
    public static NonNullSupplier<IEnergyStorage> energy(ItemStack itemStack) {
        return () -> new EnergyStorageItemstack(capacity(itemStack), itemStack);
    }

    /** Energy of the Pocket Generator: it does not receive energy from outside. */
    public static NonNullSupplier<IEnergyStorage> energyNoReceive(ItemStack itemStack) {
        return () -> new EnergyStorageItemStackNoReceive(capacity(itemStack), itemStack);
    }

    /** The fluid tank of PortalGunV2, TimeWand, PolymorphicWand, PolymorphicWandV2 and FluidCanister. */
    public static NonNullSupplier<IFluidHandlerItem> fluid(ItemStack itemStack) {
        return () -> {
            if (itemStack.getItem() instanceof PortalGunV2)
                return new FluidHandlerOfType(itemStack, PortalGunV2.maxMB, Registration.PORTAL_FLUID_TYPE.get());
            if (itemStack.getItem() instanceof TimeWand timeWand)
                return new FluidHandlerOfType(itemStack, timeWand.getMaxMB(), Registration.TIME_FLUID_TYPE.get());
            if (itemStack.getItem() instanceof PolymorphicWand polymorphicWand)
                return new FluidHandlerOfType(itemStack, polymorphicWand.getMaxMB(), Registration.POLYMORPHIC_FLUID_TYPE.get());
            if (itemStack.getItem() instanceof PolymorphicWandV2 polymorphicWandv2)
                return new FluidHandlerOfType(itemStack, polymorphicWandv2.getMaxMB(), Registration.POLYMORPHIC_FLUID_TYPE.get());
            if (itemStack.getItem() instanceof FluidCanister fluidCanister)
                return new FluidHandlerItemStack(itemStack, fluidCanister.getMaxMB());
            throw new IllegalStateException("No fluid handler for " + itemStack.getItem());
        };
    }

    /** A fluid tank that accepts only one fluid type. */
    private static class FluidHandlerOfType extends FluidHandlerItemStack {
        private final FluidType fluidType;

        FluidHandlerOfType(ItemStack container, int capacity, FluidType fluidType) {
            super(container, capacity);
            this.fluidType = fluidType;
        }

        private boolean isType(FluidStack stack) {
            return stack.getFluid().getFluidType() == fluidType;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return isType(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return isType(fluid);
        }
    }
}

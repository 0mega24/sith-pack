package com.glodblock.github.modularbees.util;

import net.minecraft.nbt.IntArrayTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public interface ChanceStack {

    ChanceStack IMPOSSIBLE = (adder, random) -> {};

    void get(Consumer<ItemStack> adder, RandomSource random);

    // ItemStack.copyWithCount is 1.20.2+
    static ItemStack withCount(ItemStack stack, int count) {
        var copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    static ChanceStack of(ItemStack stack, IntArrayTag tag) {
        // PB 1.20.1 layout: [min, max, chance in percent]
        int min = tag.get(0).getAsInt();
        int max = tag.get(1).getAsInt();
        float chance = tag.get(2).getAsInt() / 100F;
        if (Mth.equal(chance, 1)) {
            if (max == min) {
                return new CommonStack(withCount(stack, max));
            } else {
                return new MutableAmountStack(stack, max, min);
            }
        } else {
            if (max == min) {
                return new ChanceStackImpl(withCount(stack, max), chance);
            } else {
                return new MutableAmountChanceStack(stack, max, min, chance);
            }
        }
    }

    record ChanceStackImpl(ItemStack output, float chance) implements ChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, RandomSource random) {
            if (random.nextFloat() <= this.chance) {
                adder.accept(this.output.copy());
            }
        }

    }

    record MutableAmountChanceStack(ItemStack output, int max, int min, float chance) implements ChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, RandomSource random) {
            if (random.nextFloat() <= this.chance) {
                int amt = Mth.nextInt(random, this.min, this.max);
                adder.accept(withCount(this.output, amt));
            }
        }

    }

    record MutableAmountStack(ItemStack output, int max, int min) implements ChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, RandomSource random) {
            int amt = Mth.nextInt(random, this.min, this.max);
            adder.accept(withCount(this.output, amt));
        }

    }

    record CommonStack(ItemStack output) implements ChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, RandomSource random) {
            adder.accept(this.output.copy());
        }

    }
    
}

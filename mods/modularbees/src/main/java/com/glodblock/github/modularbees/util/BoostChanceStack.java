package com.glodblock.github.modularbees.util;

import net.minecraft.nbt.IntArrayTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public interface BoostChanceStack {

    void get(Consumer<ItemStack> adder, float boost, RandomSource random);

    ItemStack getBaseStack();

    float getChance();

    float getAverageAmount();

    static BoostChanceStack of(ItemStack stack, IntArrayTag tag) {
        // PB 1.20.1 layout: [min, max, chance in percent]
        int min = tag.get(0).getAsInt();
        int max = tag.get(1).getAsInt();
        float chance = tag.get(2).getAsInt() / 100F;
        if (Mth.equal(chance, 1)) {
            if (max == min) {
                return new CommonStack(ChanceStack.withCount(stack, max));
            } else {
                return new MutableAmountStack(stack, max, min);
            }
        } else {
            if (max == min) {
                return new BoostChanceStackImpl(ChanceStack.withCount(stack, max), chance);
            } else {
                return new MutableAmountBoostChanceStack(stack, max, min, chance);
            }
        }
    }

    record BoostChanceStackImpl(ItemStack output, float chance) implements BoostChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, float boost, RandomSource random) {
            if (random.nextFloat() <= this.chance + boost) {
                adder.accept(this.output.copy());
            }
        }

        @Override
        public ItemStack getBaseStack() {
            return this.output;
        }

        @Override
        public float getChance() {
            return this.chance;
        }

        @Override
        public float getAverageAmount() {
            return this.output.getCount();
        }

    }

    record MutableAmountBoostChanceStack(ItemStack output, int max, int min, float chance) implements BoostChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, float boost, RandomSource random) {
            if (random.nextFloat() <= this.chance + boost) {
                int amt = Mth.nextInt(random, this.min, this.max);
                adder.accept(ChanceStack.withCount(this.output, amt));
            }
        }

        @Override
        public ItemStack getBaseStack() {
            return this.output;
        }

        @Override
        public float getChance() {
            return this.chance;
        }

        @Override
        public float getAverageAmount() {
            return (this.max + this.min) / 2.0F;
        }

    }

    record MutableAmountStack(ItemStack output, int max, int min) implements BoostChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, float boost, RandomSource random) {
            int amt = Mth.nextInt(random, this.min, this.max);
            adder.accept(ChanceStack.withCount(this.output, amt));
        }

        @Override
        public ItemStack getBaseStack() {
            return this.output;
        }

        @Override
        public float getChance() {
            return 1;
        }

        @Override
        public float getAverageAmount() {
            return (this.max + this.min) / 2.0F;
        }

    }

    record CommonStack(ItemStack output) implements BoostChanceStack {

        @Override
        public void get(Consumer<ItemStack> adder, float boost, RandomSource random) {
            adder.accept(this.output.copy());
        }

        @Override
        public ItemStack getBaseStack() {
            return this.output;
        }

        @Override
        public float getChance() {
            return 1;
        }

        @Override
        public float getAverageAmount() {
            return this.output.getCount();
        }

    }
    
}

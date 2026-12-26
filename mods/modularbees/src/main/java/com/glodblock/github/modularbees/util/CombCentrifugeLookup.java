package com.glodblock.github.modularbees.util;

import cy.jdkdigital.productivebees.common.item.CombBlockItem;
import cy.jdkdigital.productivebees.common.recipe.CentrifugeRecipe;
import cy.jdkdigital.productivebees.common.item.Honeycomb;
import cy.jdkdigital.productivebees.init.ModBlocks;
import cy.jdkdigital.productivebees.init.ModItems;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import cy.jdkdigital.productivebees.util.BeeHelper;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public final class CombCentrifugeLookup {

    private static final Object2ReferenceMap<RK, Output> RL_MAP = new Object2ReferenceOpenHashMap<>();
    private static final IdentityHashMap<Item, Output> ITEM_MAP = new IdentityHashMap<>();
    private static final Object2ReferenceMap<ItemStack, Output> NBT_MAP = new Object2ReferenceOpenCustomHashMap<>(GameUtil.ITEM_HASH);
    private static final Set<ItemStack> VALID_INPUT = new ObjectOpenCustomHashSet<>(GameUtil.ITEM_HASH);
    private static final TagKey<Item> HONEYCOMB_BLOCKS = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/honeycombs"));
    private static final TagKey<Item> WAXES = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "wax"));
    private static boolean needInit = true;
    private static final Consumer<ItemStack> PREPROCESS = CombCentrifugeLookup::filterWax;

    private CombCentrifugeLookup() {
        // NO-OP
    }

    public static boolean validInput(ItemStack stack, Level world) {
        if (stack.isEmpty() || world == null) {
            return false;
        }
        var singleComb = ItemStack.EMPTY;
        if (stack.is(HONEYCOMB_BLOCKS)) {
            singleComb = getSingleComb(stack);
        }
        if (needInit) {
            needInit = false;
            for (var recipe : world.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CENTRIFUGE_TYPE.get())) {
                var input = recipe.ingredient;
                for (var item : input.getItems()) {
                    VALID_INPUT.add(item.copy());
                }
            }
        }
        return VALID_INPUT.contains(stack) || VALID_INPUT.contains(singleComb);
    }

    public static boolean query(Consumer<ItemStack> itemAcceptor, Consumer<FluidStack> fluidAcceptor, ItemStack comb, @NotNull Level world, int para, float chanceBoost, boolean heated) {
        if (comb.isEmpty() || para <= 0) {
            return false;
        }
        var item = comb.getItem();
        if (comb.is(HONEYCOMB_BLOCKS) && !heated) {
            return false;
        }
        Output cache;
        if (item instanceof Honeycomb || item instanceof CombBlockItem) {
            var type = beeType(comb);
            if (type != null) {
                cache = RL_MAP.get(new RK(type, comb.is(HONEYCOMB_BLOCKS)));
            } else {
                cache = NBT_MAP.get(comb);
            }
        } else if (!comb.hasTag()) {
            cache = ITEM_MAP.get(item);
        } else {
            cache = NBT_MAP.get(comb);
        }
        if (cache == null) {
            cache = lookupRecipe(comb, world);
            if (item instanceof Honeycomb || item instanceof CombBlockItem) {
                var type = beeType(comb);
                if (type != null) {
                    RL_MAP.put(new RK(type, comb.is(HONEYCOMB_BLOCKS)), cache);
                } else {
                    NBT_MAP.put(comb, cache);
                }
            } else if (!comb.hasTag()) {
                ITEM_MAP.put(item, cache);
            } else {
                NBT_MAP.put(comb, cache);
            }
        }
        if (cache != Output.EMPTY) {
            cache.output(fluidAcceptor, para);
            if (heated) {
                cache.output(PREPROCESS.andThen(itemAcceptor), para, chanceBoost, world.getRandom());
            } else {
                cache.output(itemAcceptor, para, chanceBoost, world.getRandom());
            }
            return true;
        }
        return false;
    }

    private static void filterWax(ItemStack stack) {
        if (stack.is(WAXES)) {
            stack.setCount(0);
        }
    }

    @NotNull
    private static Output lookupRecipe(@NotNull ItemStack comb, @NotNull Level world) {
        ItemStack key = comb.copy();
        ItemStack altKey = ItemStack.EMPTY;
        boolean isBlock = false;
        if (comb.is(HONEYCOMB_BLOCKS)) {
            altKey = getSingleComb(comb);
        }
        if (key.isEmpty() && altKey.isEmpty()) {
            return Output.EMPTY;
        }
        // Lookup direct recipe first
        var inv = new ItemStackHandler(2);
        inv.setStackInSlot(1, key);
        var recipe = BeeHelper.getCentrifugeRecipe(world, inv);
        if (recipe == null) {
            // Lookup possible comb recipe
            if (!altKey.isEmpty()) {
                inv.setStackInSlot(1, altKey);
                recipe = BeeHelper.getCentrifugeRecipe(world, inv);
                isBlock = true;
            }
            if (recipe == null) {
                return Output.EMPTY;
            }
        }
        final boolean fBlock = isBlock;
        return new Output(
                recipe
                        .getRecipeOutputs()
                        .entrySet()
                        .stream()
                        .map(e -> BoostChanceStack.of(e.getKey(), mul4(e.getValue(), fBlock)))
                        .toList(),
                mul4(fluidOf(recipe), fBlock)
        );
    }

    private static IntArrayTag mul4(IntArrayTag origin, boolean enable) {
        if (!enable) {
            return origin;
        }
        return new IntArrayTag(new int[]{origin.get(0).getAsInt() * 4, origin.get(1).getAsInt() * 4, origin.get(2).getAsInt()});
    }

    private static FluidStack fluidOf(CentrifugeRecipe recipe) {
        var pair = recipe.getFluidOutputs();
        return pair == null || pair.getFirst() == null ? FluidStack.EMPTY : new FluidStack(pair.getFirst(), pair.getSecond());
    }

    // 1.20.1 combs keep the bee type in the EntityTag.type NBT string
    private static ResourceLocation beeType(ItemStack stack) {
        var tag = stack.getTagElement("EntityTag");
        return tag == null ? null : ResourceLocation.tryParse(tag.getString("type"));
    }

    // Inverse of BeeHelper.getCombBlockFromHoneyComb
    private static ItemStack getSingleComb(ItemStack block) {
        var item = block.getItem();
        if (item == ModItems.CONFIGURABLE_COMB_BLOCK.get()) {
            var comb = new ItemStack(ModItems.CONFIGURABLE_HONEYCOMB.get());
            comb.setTag(block.getTag());
            return comb;
        } else if (item == ModBlocks.COMB_GHOSTLY.get().asItem()) {
            return new ItemStack(ModItems.HONEYCOMB_GHOSTLY.get());
        } else if (item == ModBlocks.COMB_MILKY.get().asItem()) {
            return new ItemStack(ModItems.HONEYCOMB_MILKY.get());
        } else if (item == ModBlocks.COMB_POWDERY.get().asItem()) {
            return new ItemStack(ModItems.HONEYCOMB_POWDERY.get());
        } else if (item == Items.HONEYCOMB_BLOCK) {
            return new ItemStack(Items.HONEYCOMB);
        }
        return ItemStack.EMPTY;
    }

    private static FluidStack mul4(FluidStack origin, boolean enable) {
        if (!enable || origin.isEmpty()) {
            return origin;
        }
        return new FluidStack(origin, origin.getAmount() * 4);
    }

    private static void clear() {
        RL_MAP.clear();
        NBT_MAP.clear();
        ITEM_MAP.clear();
        VALID_INPUT.clear();
        needInit = true;
    }

    private record Output(List<BoostChanceStack> outputs, FluidStack fluid) {

        static final Output EMPTY = new Output(List.of(), FluidStack.EMPTY);

        @Override
        public @NotNull String toString() {
            var sb = new StringBuilder();
            for (var stack : this.outputs) {
                sb.append("Type: ").append(stack.getClass().getSimpleName()).append(" ");
                sb.append("Stack: %s, Avg: %s, P: %s".formatted(stack.getBaseStack().getItem(), stack.getAverageAmount(), stack.getChance()));
            }
            return sb.toString();
        }

        void output(Consumer<ItemStack> collector, int multiplier, float boost, RandomSource random) {
            // If N is small, use brute simulation
            if (multiplier <= 8) {
                this.outputs.forEach(c -> {
                    for (int i = 0; i < multiplier; i ++) {
                        c.get(collector, boost, random);
                    }
                });
            } else {
                // If N is large, use normal distribution simulation
                this.outputs.forEach(c -> this.roll(collector, c, multiplier, boost, random));
            }
        }

        void output(Consumer<FluidStack> collector, int multiplier) {
            if (!this.fluid.isEmpty()) {
                collector.accept(new FluidStack(this.fluid, this.fluid.getAmount() * multiplier));
            }
        }

        void roll(Consumer<ItemStack> collector, BoostChanceStack chance, int n, float boost, RandomSource random) {
            var stack = chance.getBaseStack();
            float w = chance.getAverageAmount();
            float p = Math.min(chance.getChance() + boost, 1);
            double u = w * n * p;
            double o = Math.sqrt(w * w * n * p * (1 - p));
            int x = (int) Math.round(u + o * random.nextGaussian());
            if (x > 0) {
                collector.accept(ChanceStack.withCount(stack, x));
            }
        }

    }

    @SubscribeEvent
    public static void onReload(OnDatapackSyncEvent event) {
        clear();
    }

    record RK(ResourceLocation rl, boolean block) {

    }

}

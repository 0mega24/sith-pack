package com.glodblock.github.modularbees.util;

import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveAlveary;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveFeeder;
import com.mojang.authlib.GameProfile;
import cy.jdkdigital.productivebees.ProductiveBees;
import cy.jdkdigital.productivebees.common.block.Amber;
import cy.jdkdigital.productivebees.common.block.entity.AmberBlockEntity;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import cy.jdkdigital.productivebees.common.item.Gene;
import cy.jdkdigital.productivebees.common.recipe.AdvancedBeehiveRecipe;
import cy.jdkdigital.productivebees.init.ModEntities;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import cy.jdkdigital.productivebees.init.ModTags;
import cy.jdkdigital.productivebees.util.BeeHelper;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import it.unimi.dsi.fastutil.ints.Int2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class BeeTable {

    private final IdentityHashMap<IItemHandler, Int2ReferenceMap<List<BeeCache>>> index = new IdentityHashMap<>();
    private final List<BeeCache> data = new ArrayList<>();
    private final Function<TileBeehiveAlveary.AlvearyBee, TileBeehiveFeeder.FeedSlot> linker;
    private final BlockEntity host;
    private int dragonCount = 0;

    public BeeTable(BlockEntity host, Function<TileBeehiveAlveary.AlvearyBee, TileBeehiveFeeder.FeedSlot> linker) {
        this.host = host;
        this.linker = linker;
    }

    public void loadBee(TileBeehiveAlveary.AlvearyBee beeData) {
        var tag = beeData.getBeeData().entityData;
        if (tag.getString("type").equals("productivebees:draconic")) {
            this.dragonCount ++;
        }
        var cache = new BeeCache(beeData, this.host);
        this.data.add(cache);
        this.add(null, -1, cache);
    }

    public List<BeeCache> getData() {
        return this.data;
    }

    public void link(BeeCache cache) {
        var result = this.linker.apply(cache.key);
        if (result.isSuccess()) {
            this.remove(cache);
            this.add(result.inv(), result.slot(), cache);
            cache.setIndex(result.inv(), result.slot());
        } else {
            this.remove(cache);
            this.add(null, -1, cache);
            cache.setIndex(null, -1);
        }
    }

    public void collectOutput(Level world, Consumer<ItemStack> collector, FrameEffects fx) {
        var random = world.getRandom();
        for (var cache : this.data) {
            if (cache.needLookup()) {
                this.link(cache);
            }
            Output output;
            if (cache.isBind()) {
                output = cache.getOutput();
                if (fx.mutation() > 0 && random.nextDouble() < fx.mutation()) {
                    var mutant = cache.mutantOutput(world);
                    if (mutant != null) {
                        output = mutant;
                    }
                }
            } else if (fx.unbound() > 0 && random.nextDouble() < fx.unbound()) {
                output = cache.baseOutput();
            } else {
                continue;
            }
            output.output(collector, random);
        }
    }

    public void collectGene(Level world, float dropChance, Consumer<ItemStack> collector) {
        for (var cache : this.data) {
            if (cache.needLookup()) {
                this.link(cache);
            }
            if (cache.isBind()) {
                if (world.random.nextFloat() <= dropChance) {
                    cache.beeGene.get(collector, world.getRandom());
                }
            }
        }
    }

    public void feederUpdate(IItemHandler inv, int slot) {
        if (inv != null && slot != -1) {
            this.feederUpdate(null, -1);
        }
        var map = this.index.get(inv);
        if (map != null) {
            var list = map.get(slot);
            if (list != null) {
                list.forEach(BeeCache::unbind);
            }
        }
    }

    public int getBeeCount() {
        return this.data.size();
    }

    public int getWorkingBee() {
        var idle = this.index.get(null);
        if (idle == null) {
            return this.data.size();
        }
        return this.data.size() - idle.getOrDefault(-1, List.of()).size();
    }

    public int getDragonBee() {
        return this.dragonCount;
    }

    private void add(IItemHandler handler, int slot, BeeCache cache) {
        var map = this.index.computeIfAbsent(handler, k -> new Int2ReferenceOpenHashMap<>());
        var list = map.computeIfAbsent(slot, k -> new ArrayList<>());
        list.add(cache);
    }

    private void remove(BeeCache cache) {
        this.remove(cache.inv, cache.slot, cache);
    }

    private void remove(IItemHandler handler, int slot, BeeCache cache) {
        var map = this.index.computeIfAbsent(handler, k -> new Int2ReferenceOpenHashMap<>());
        var list = map.computeIfAbsent(slot, k -> new ArrayList<>());
        list.remove(cache);
    }

    public void clear() {
        this.data.clear();
        this.index.clear();
        this.dragonCount = 0;
    }

    private record Output(List<ChanceStack> outputs, int geneBoost) {

        static Output EMPTY = new Output(List.of(), 0);

        void output(Consumer<ItemStack> collector, RandomSource random) {
            final Consumer<ItemStack> booster = this::applyBoost;
            this.outputs.forEach(c -> c.get(booster.andThen(collector), random));
        }

        void applyBoost(ItemStack stack) {
            if (this.geneBoost > 0 && !stack.isEmpty()) {
                if (stack.getCount() == 1) {
                    stack.grow(this.geneBoost);
                } else {
                    var multi = (1.0F / (this.geneBoost + 2.0F) + (this.geneBoost + 1.0F) / 2.0F) * stack.getCount();
                    stack.grow(Math.round(multi));
                }
            }
        }

    }

    public static class BeeCache {

        private static final Set<String> SPECIAL_BEES = Set.of("productivebees:lumber_bee", "productivebees:quarry_bee", "productivebees:dye_bee", "productivebees:wanna");
        private static final Object2ReferenceMap<String, Entity> ENTITY_CACHE = new Object2ReferenceOpenHashMap<>();
        private final TileBeehiveAlveary.AlvearyBee key;
        private final String beeId;
        private final ChanceStack beeGene;
        private Output output = null;
        private Supplier<Output> special = () -> Output.EMPTY;
        IItemHandler inv = null;
        int slot = -1;
        boolean needLookup = true;
        int geneBoost = 0;

        BeeCache(TileBeehiveAlveary.AlvearyBee key, BlockEntity host) {
            this.key = key;
            var world = host.getLevel();
            if (world != null) {
                var entity = key.createEntity(world, host.getBlockPos());
                if (entity instanceof Bee bee) {
                    this.geneBoost = bee instanceof ProductiveBee pBee ? pBee.getAttributeValue(BeeAttributes.PRODUCTIVITY) : 0;
                    this.beeId = (bee instanceof ProductiveBee cBee) ? Objects.requireNonNull(cBee.getBeeType()) : bee.getEncodeId();
                    var hiveRecipe = this.lookupRecipe(world);
                    if (hiveRecipe != null) {
                        var main = hiveRecipe
                                .getRecipeOutputs()
                                .entrySet()
                                .stream()
                                .map(e -> ChanceStack.of(e.getKey(), e.getValue()));
                        this.output = new Output(main.toList(), this.geneBoost);
                    } else if (bee instanceof ProductiveBee) {
                        if (SPECIAL_BEES.contains(this.beeId)) {
                            this.special = () -> this.lookupSpecialOutput(world, host.getBlockPos());
                        }
                    }
                    this.beeGene = this.geneDrop(bee instanceof ProductiveBee pBee ? pBee : null);
                } else {
                    this.beeId = "";
                    this.beeGene = ChanceStack.IMPOSSIBLE;
                }
            } else {
                this.beeId = "";
                this.beeGene = ChanceStack.IMPOSSIBLE;
            }
        }

        AdvancedBeehiveRecipe lookupRecipe(Level world) {
            return lookupRecipe(world, this.beeId);
        }

        private static AdvancedBeehiveRecipe lookupRecipe(Level world, String beeId) {
            List<AdvancedBeehiveRecipe> allRecipes = world.getRecipeManager().getAllRecipesFor(ModRecipeTypes.ADVANCED_BEEHIVE_TYPE.get());
            var beeInv = new BeeHelper.IdentifierInventory(beeId);
            for (AdvancedBeehiveRecipe recipe : allRecipes) {
                if (recipe.matches(beeInv, world)) {
                    return recipe;
                }
            }
            return null;
        }

        public String getID() {
            return this.beeId;
        }

        @NotNull
        Output lookupSpecialOutput(Level world, BlockPos pos) {
            if (!this.isBind()) {
                return Output.EMPTY;
            }
            var input = this.inv.getStackInSlot(this.slot);
            if (input.isEmpty()) {
                return Output.EMPTY;
            }
            final var inputBlock = GameUtil.getBlockFromItem(input);
            switch (this.beeId) {
                case "productivebees:lumber_bee" -> {
                    if (inputBlock.is(ModTags.LUMBER) && !inputBlock.is(ModTags.DUPE_BLACKLIST)) {
                        return new Output(List.of(new ChanceStack.CommonStack(input.copyWithCount(1))), this.geneBoost);
                    }
                }
                case "productivebees:quarry_bee" -> {
                    if (inputBlock.is(ModTags.QUARRY) && !inputBlock.is(ModTags.DUPE_BLACKLIST)) {
                        return new Output(List.of(new ChanceStack.CommonStack(input.copyWithCount(1))), this.geneBoost);
                    }
                }
                case "productivebees:dye_bee" -> {
                    if (inputBlock.is(BlockTags.FLOWERS)) {
                        var dye = BeeHelper.getRecipeOutputFromInput(world, input.getItem());
                        if (!dye.isEmpty()) {
                            return new Output(List.of(new ChanceStack.CommonStack(dye.copy())), this.geneBoost);
                        }
                    }
                }
                case "productivebees:wanna" -> {
                    if (inputBlock.getBlock() instanceof Amber) {
                        var tag = input.getTagElement("EntityTag");
                        if (tag != null) {
                            var entity = makeEntity(tag.copy(), world);
                            if (entity instanceof Mob mob && world instanceof ServerLevel serverWorld) {
                                var loot = serverWorld.getServer().getLootData().getLootTable(mob.getLootTable());
                                return new Output(List.of(new MobOutput(mob, loot, serverWorld, pos, 1)), this.geneBoost);
                            }
                        }
                    }
                }
            }
            return Output.EMPTY;
        }

        private static Entity makeEntity(CompoundTag tag, Level world) {
            if (tag.contains("id")) {
                return ENTITY_CACHE.computeIfAbsent(tag.getString("id"), key -> AmberBlockEntity.createEntity(world, tag));
            } else {
                return null;
            }
        }

        // PB 1.20.1 has no "type" gene, only the 5 numeric attributes.
        ChanceStack geneDrop(final ProductiveBee bee) {
            if (bee != null) {
                final var attrs = BeeAttributes.map.values().toArray(new BeeAttribute[0]);
                return (adder, random) -> {
                    @SuppressWarnings("unchecked")
                    var attr = (BeeAttribute<Integer>) attrs[random.nextInt(attrs.length)];
                    adder.accept(Gene.getStack(attr, bee.getAttributeValue(attr), 1, random.nextInt(4) + 1));
                };
            }
            return ChanceStack.IMPOSSIBLE;
        }

        void setIndex(IItemHandler inv, int slot) {
            this.inv = inv;
            this.slot = slot;
            this.needLookup = false;
        }

        void unbind() {
            this.inv = null;
            this.slot = -1;
            this.needLookup = true;
        }

        public boolean needLookup() {
            return this.needLookup;
        }

        Output getOutput() {
            return this.isBind() ? this.baseOutput() : Output.EMPTY;
        }

        Output baseOutput() {
            return this.output != null ? this.output : this.special.get();
        }

        /** Output of a random offspring of this bee from a breeding recipe, or null if there is none. */
        Output mutantOutput(Level world) {
            var offspring = new ArrayList<AdvancedBeehiveRecipe>();
            for (var breed : world.getRecipeManager().getAllRecipesFor(ModRecipeTypes.BEE_BREEDING_TYPE.get())) {
                if (breed.ingredients.stream().anyMatch(i -> this.beeId.equals(i.get().getBeeType().toString()))) {
                    var hive = lookupRecipe(world, breed.offspring.get().getBeeType().toString());
                    if (hive != null) {
                        offspring.add(hive);
                    }
                }
            }
            if (offspring.isEmpty()) {
                return null;
            }
            var pick = offspring.get(world.getRandom().nextInt(offspring.size()));
            return new Output(pick.getRecipeOutputs().entrySet().stream().map(e -> ChanceStack.of(e.getKey(), e.getValue())).toList(), this.geneBoost);
        }

        public boolean isBind() {
            return this.inv != null && this.slot >= 0;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (obj.getClass() == BeeCache.class) {
                return ((BeeCache) obj).key.equals(this.key);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return this.key.hashCode();
        }

        record MobOutput(Mob mob, LootTable loot, ServerLevel world, BlockPos pos, int multiplier) implements ChanceStack {

            @Override
            public void get(Consumer<ItemStack> adder, RandomSource random) {
                if (this.loot != LootTable.EMPTY) {
                    var fakePlayer = FakePlayerFactory.get(this.world, new GameProfile(ModEntities.WANNA_BEE_UUID, "wanna_bee"));
                    var lootContextBuilder = new LootParams.Builder(this.world);
                    lootContextBuilder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, fakePlayer);
                    lootContextBuilder.withParameter(LootContextParams.ORIGIN, this.pos.getCenter());
                    lootContextBuilder.withParameter(LootContextParams.DAMAGE_SOURCE, this.world.damageSources().generic());
                    lootContextBuilder.withParameter(LootContextParams.TOOL, new ItemStack(Items.DIAMOND_AXE));
                    lootContextBuilder.withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, fakePlayer);
                    lootContextBuilder.withOptionalParameter(LootContextParams.KILLER_ENTITY, fakePlayer);
                    lootContextBuilder.withParameter(LootContextParams.THIS_ENTITY, this.mob);
                    var items = this.loot.getRandomItems(lootContextBuilder.create(LootContextParamSets.ENTITY));
                    var size = items.size();
                    if (size > 0) {
                        items.stream()
                                .skip(random.nextInt(size))
                                .filter(stack -> !stack.is(ModTags.WANNABEE_LOOT_BLACKLIST))
                                .map(stack -> stack.copyWithCount(stack.getCount() * this.multiplier))
                                .findAny()
                                .ifPresent(adder);
                    }
                }
            }

        }

    }

}

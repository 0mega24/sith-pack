package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.caps.ItemHandlerHost;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.util.BreedingItems;
import com.glodblock.github.modularbees.util.BreedingPairs;
import com.glodblock.github.modularbees.util.ServerTickTile;
import cy.jdkdigital.productivebees.common.entity.bee.ConfigurableBee;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import cy.jdkdigital.productivebees.common.item.BeeCage;
import cy.jdkdigital.productivebees.init.ModTags;
import cy.jdkdigital.productivebees.setup.BeeReloadListener;
import cy.jdkdigital.productivebees.util.BeeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TileBeehiveBreeder extends TileBeehivePart implements ItemHandlerHost, ServerTickTile {

    private static final int FOOD_SLOTS = 3;
    // Same baby age as the ProductiveBees breeding chamber
    private static final int BABY_AGE = -24000;

    private final MBItemInventory cage = new MBItemInventory(this, 1, s -> s.getItem() instanceof BeeCage && !BeeCage.isFilled(s)).inputOnly();
    private final MBItemInventory foods = new MBItemInventory(this, FOOD_SLOTS, TileBeehiveBreeder::isBreedingItem).inputOnly();
    private final IItemHandler exposed = new CombinedInvWrapper(this.cage, this.foods);
    private int timer = 0;
    // Rebuilt when ProductiveBees replaces its data map (data reload)
    private static Map<String, CompoundTag> cachedSource = null;
    private static Set<String> cachedEntries = Set.of();

    private static synchronized Set<String> breedingEntries() {
        var source = BeeReloadListener.INSTANCE.getData();
        if (source != cachedSource) {
            var entries = new HashSet<String>();
            for (var data : source.values()) {
                if (data.contains("breedingItem") && !data.getString("breedingItem").isEmpty()) {
                    entries.add(data.getString("breedingItem"));
                }
            }
            cachedEntries = entries;
            cachedSource = source;
        }
        return cachedEntries;
    }

    public static boolean isBreedingItem(ItemStack stack) {
        var item = stack.getItem();
        return BreedingItems.accepts(String.valueOf(ForgeRegistries.ITEMS.getKey(item)), stack.is(ItemTags.FLOWERS), breedingEntries(),
                tag -> stack.is(ModTags.getItemTag(new ResourceLocation(tag))));
    }

    public TileBeehiveBreeder(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileBeehiveBreeder.class, TileBeehiveBreeder::new, MBSingletons.MODULAR_BREEDER), pos, state);
    }

    @Override
    public void tickServer(Level world, BlockState state) {
        if (++this.timer < MBConfig.BREEDING_INTERVAL.get()) {
            return;
        }
        this.timer = 0;
        if (world instanceof ServerLevel level && this.isActive() && this.core instanceof TileModularBeehive hive) {
            this.breed(level, hive);
        }
    }

    private void breed(ServerLevel level, TileModularBeehive hive) {
        var cageStack = this.cage.getStackInSlot(0);
        if (cageStack.isEmpty()) {
            return;
        }
        var bees = new ArrayList<Bee>();
        for (var alveary : hive.getAlvearies()) {
            for (var data : alveary.getBees()) {
                if (data.createEntity(level, this.getBlockPos()) instanceof Bee bee) {
                    bees.add(bee);
                }
            }
        }
        var types = bees.stream().map(TileBeehiveBreeder::typeOf).toList();
        var pair = BreedingPairs.firstPair(types, (a, b) -> !recipes(level, a, b).isEmpty() && this.pay(a, b, false));
        if (pair == null) {
            return;
        }
        var parent1 = bees.get(pair[0]);
        var parent2 = bees.get(pair[1]);
        // First recipe, to keep the result predictable
        var offspring = recipes(level, types.get(pair[0]), types.get(pair[1])).get(0).offspring.get();
        if (!(offspring.getBeeEntity().create(level) instanceof Bee child)) {
            return;
        }
        if (child instanceof ConfigurableBee configurable) {
            configurable.setBeeType(offspring.getBeeType().toString());
            configurable.setDefaultAttributes();
        }
        if (child instanceof ProductiveBee pChild && parent1 instanceof ProductiveBee p1 && parent2 instanceof ProductiveBee p2) {
            BeeHelper.setOffspringAttributes(pChild, p1, p2);
        }
        child.setAge(BABY_AGE);
        var filled = new ItemStack(cageStack.getItem());
        BeeCage.captureEntity(child, filled);
        // No room in the hive output: wait, do not breed
        if (!hive.insertOutput(filled.copy(), true).isEmpty()) {
            return;
        }
        this.pay(types.get(pair[0]), types.get(pair[1]), true);
        this.cage.forceExtractItem(0, 1, false);
        hive.insertOutput(filled, false);
        this.markDirty();
    }

    private static List<cy.jdkdigital.productivebees.common.recipe.BeeBreedingRecipe> recipes(ServerLevel level, String a, String b) {
        return BeeHelper.getBreedingRecipes(new BeeHelper.IdentifierInventory(a, b), level);
    }

    // Same id the ProductiveBees recipes and bee data use
    private static String typeOf(Bee bee) {
        if (bee instanceof ConfigurableBee configurable) {
            return configurable.getBeeType();
        }
        return String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(bee.getType()));
    }

    /**
     * Takes the breeding items of both parents from the food slots (flowers, 1 each, if the bee has no data),
     * as the ProductiveBees breeding chamber does. With commit false it only checks.
     */
    private boolean pay(String a, String b, boolean commit) {
        var left = new int[FOOD_SLOTS];
        for (int i = 0; i < FOOD_SLOTS; i++) {
            left[i] = this.foods.getStackInSlot(i).getCount();
        }
        for (var type : List.of(a, b)) {
            var data = BeeReloadListener.INSTANCE.getData(type);
            var ingredient = Ingredient.of(ItemTags.FLOWERS);
            int want = 1;
            if (data != null && data.contains("breedingItem")) {
                ingredient = ConfigurableBee.getBreedingIngredientFromString(data.getString("breedingItem"));
                want = data.getInt("breedingItemCount");
            }
            for (int i = 0; i < FOOD_SLOTS && want > 0; i++) {
                if (ingredient.test(this.foods.getStackInSlot(i))) {
                    int take = Math.min(want, left[i]);
                    left[i] -= take;
                    want -= take;
                }
            }
            if (want > 0) {
                return false;
            }
        }
        if (commit) {
            for (int i = 0; i < FOOD_SLOTS; i++) {
                this.foods.forceExtractItem(i, this.foods.getStackInSlot(i).getCount() - left[i], false);
            }
        }
        return true;
    }

    @Override
    public MBItemInventory getHandlerByName(String name) {
        return switch (name) {
            case "cage" -> this.cage;
            case "foods" -> this.foods;
            default -> null;
        };
    }

    @Override
    public IItemHandler getItemInventory() {
        return this.exposed;
    }

    @Override
    public void saveTag(CompoundTag data) {
        super.saveTag(data);
        data.put("cage", this.cage.serializeNBT());
        data.put("foods", this.foods.serializeNBT());
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        this.cage.deserializeNBT(data.getCompound("cage"));
        this.foods.deserializeNBT(data.getCompound("foods"));
    }

    @Override
    public void addInventoryDrops(Level level, @NotNull BlockPos pos, List<ItemStack> drops) {
        drops.addAll(this.cage.toList());
        drops.addAll(this.foods.toList());
    }

}

package com.glodblock.github.modularbees.datagen;

import appeng.datagen.providers.tags.ConventionTags;
import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.recipe.ElectrodeRecipe;
import com.glodblock.github.modularbees.common.recipe.TreaterRecipe;
import com.glodblock.github.modularbees.util.GameConstants;
import com.glodblock.github.modularbees.util.MBTags;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEXSingletons;
import com.google.gson.JsonObject;
import cy.jdkdigital.productivebees.datagen.recipe.builder.AbstractRecipeBuilder;
import cy.jdkdigital.productivebees.datagen.recipe.builder.CentrifugeRecipeBuilder;
import cy.jdkdigital.productivebees.init.ModBlocks;
import cy.jdkdigital.productivebees.init.ModItems;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import cy.jdkdigital.productivebees.init.ModTags;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class MBRecipeProvider extends RecipeProvider {

    static String C = "has_item";

    public MBRecipeProvider(PackOutput pack) {
        super(pack);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> c) {
        TreaterRecipe.builder()
                .input(ModItems.HONEY_TREAT.get())
                .boost(1.06f)
                .save(c, ModularBees.id("treater/honey_treat"));
        TreaterRecipe.builder()
                .input(ModItems.HONEY_BUCKET.get())
                .output(Items.BUCKET)
                .boost(1.15f)
                .save(c, ModularBees.id("treater/honey_bucket"));
        TreaterRecipe.builder()
                .input(Items.HONEY_BOTTLE)
                .output(Items.GLASS_BOTTLE)
                .boost(1.03f)
                .save(c, ModularBees.id("treater/honey_bottle"));
        TreaterRecipe.builder()
                .input(Blocks.HONEY_BLOCK)
                .boost(1.15f)
                .save(c, ModularBees.id("treater/honey_block"));
        TreaterRecipe.builder()
                .input(MBSingletons.HONEY_JELLY)
                .boost(1.4f)
                .save(c, ModularBees.id("treater/honey_jelly"));
        TreaterRecipe.builder()
                .input(MBSingletons.LOYAL_TREAT)
                .boost(2f)
                .save(c, ModularBees.id("treater/loyal_treat"));
        TreaterRecipe.builder()
                .input(MBSingletons.ENDER_TREAT)
                .boost(3f)
                .save(c, ModularBees.id("treater/ender_treat"));
        TreaterRecipe.builder()
                .input(MBSingletons.SOUL_TREAT)
                .boost(4.5f)
                .save(c, ModularBees.id("treater/soul_treat"));
        ElectrodeRecipe.builder()
                .input(MBSingletons.ELECTRODE_COPPER)
                .power(1.2f)
                .save(c, ModularBees.id("electrode/electrode_copper"));
        ElectrodeRecipe.builder()
                .input(MBSingletons.ELECTRODE_IRON)
                .power(1.5f)
                .save(c, ModularBees.id("electrode/electrode_iron"));
        ElectrodeRecipe.builder()
                .input(MBSingletons.ELECTRODE_GOLD)
                .power(2.8f)
                .save(c, ModularBees.id("electrode/electrode_gold"));
        ElectrodeRecipe.builder()
                .input(MBSingletons.ELECTRODE_NETHERITE)
                .power(5f)
                .save(c, ModularBees.id("electrode/electrode_netherite"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MBSingletons.UPGRADE_TIME_2)
                .pattern("CTC")
                .pattern("HBH")
                .pattern("CTC")
                .define('B', ModItems.UPGRADE_BASE.get())
                .define('T', ModItems.UPGRADE_TIME.get())
                .define('H', Items.CLOCK)
                .define('C', ItemTags.create(new ResourceLocation("forge", "storage_blocks/honeycombs")))
                .unlockedBy(C, has(ModItems.UPGRADE_TIME.get()))
                .save(c, ModularBees.id("upgrade_time_2"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MBSingletons.UPGRADE_STABILITY)
                .pattern("HNH")
                .pattern("OBO")
                .pattern("HNH")
                .define('B', ModItems.UPGRADE_BASE.get())
                .define('H', Items.HONEY_BLOCK)
                .define('N', Tags.Items.NETHER_STARS)
                .define('O', Items.OBSIDIAN)
                .unlockedBy(C, has(ModItems.UPGRADE_BASE.get()))
                .save(c, ModularBees.id("upgrade_stability"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_RACK)
                .pattern("BUB")
                .pattern("UPU")
                .pattern("BUB")
                .define('B', Blocks.IRON_BARS)
                .define('U', ModItems.UPGRADE_BASE.get())
                .define('P', MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_beehive_rack"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_RACK)
                .pattern("BUB")
                .pattern("UPU")
                .pattern("BUB")
                .define('B', Blocks.IRON_BARS)
                .define('U', ModItems.UPGRADE_BASE.get())
                .define('P', MBSingletons.MODULAR_CENTRIFUGE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_PART))
                .save(c, ModularBees.id("modular_centrifuge_rack"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, MBSingletons.SCENTED_PLANK, 3)
                .pattern("WHW")
                .pattern("PPP")
                .pattern("WHW")
                .define('W', ModItems.WAX.get())
                .define('H', MBSingletons.HONEY_JELLY)
                .define('P', ItemTags.PLANKS)
                .unlockedBy(C, has(ModItems.WAX.get()))
                .save(c, ModularBees.id("scented_plank"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_CORE)
                .pattern("P1P")
                .pattern("BHB")
                .pattern("P2P")
                .define('P', MBSingletons.SCENTED_PLANK)
                .define('H', ModTags.HIVES)
                .define('B', Blocks.IRON_BARS)
                .define('1', ModItems.UPGRADE_SIMULATOR.get())
                .define('2', ModItems.UPGRADE_NOT_BABEE.get())
                .unlockedBy(C, has(ModTags.HIVES))
                .save(c, ModularBees.id("modular_beehive_core"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_PART)
                .pattern("PPP")
                .pattern("PBP")
                .pattern("PPP")
                .define('P', MBSingletons.SCENTED_PLANK)
                .define('B', Blocks.IRON_BARS)
                .unlockedBy(C, has(MBSingletons.SCENTED_PLANK))
                .save(c, ModularBees.id("modular_beehive_part"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_ALVEARY)
                .requires(ModTags.BOXES)
                .requires(MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_alveary"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_FEEDER)
                .requires(ModBlocks.FEEDER.get())
                .requires(MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_feeder"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_OVERCLOCKER)
                .pattern("BCB")
                .pattern("RPR")
                .pattern("BXB")
                .define('C', Items.CLOCK)
                .define('B', Blocks.IRON_BARS)
                .define('R', Items.REPEATER)
                .define('P', MBSingletons.MODULAR_BEEHIVE_PART)
                .define('X', Items.COMPARATOR)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_overclocker"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_TREATER)
                .pattern("BBB")
                .pattern("GPG")
                .pattern("BCB")
                .define('C', Tags.Items.CHESTS)
                .define('B', Blocks.IRON_BARS)
                .define('G', Items.GLASS_BOTTLE)
                .define('P', MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_treater"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_FRAME_HOUSING)
                .pattern("PFP")
                .pattern(" B ")
                .define('P', MBSingletons.SCENTED_PLANK)
                .define('F', Items.ITEM_FRAME)
                .define('B', MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_frame_housing"));
        frameRecipe(c, MBSingletons.HONEY_FRAME, Items.HONEY_BOTTLE, "honey_frame");
        frameRecipe(c, MBSingletons.RESILIENT_FRAME, Items.IRON_INGOT, "resilient_frame");
        frameRecipe(c, MBSingletons.MUTATION_FRAME, Items.ENDER_PEARL, "mutation_frame");
        frameRecipe(c, MBSingletons.INSULATED_FRAME, Items.WHITE_WOOL, "insulated_frame");
        frameRecipe(c, MBSingletons.EFFICIENT_FRAME, Items.REDSTONE, "efficient_frame");
        frameRecipe(c, MBSingletons.THRIFTY_FRAME, Items.HONEYCOMB, "thrifty_frame");
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BREEDER)
                .pattern("H")
                .pattern("P")
                .pattern("B")
                .define('H', Items.HONEY_BLOCK)
                .define('P', MBSingletons.MODULAR_BEEHIVE_PART)
                .define('B', ItemTags.BEDS)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_breeder"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_EXPORT)
                .pattern("IPI")
                .pattern(" H ")
                .define('I', Ingredient.of(Blocks.PISTON, Blocks.STICKY_PISTON))
                .define('H', Blocks.HOPPER)
                .define('P', MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_export"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_DRAGON_HIVE)
                .requires(ModBlocks.DRAGON_EGG_HIVE.get())
                .requires(MBSingletons.MODULAR_BEEHIVE_PART)
                .unlockedBy(C, has(ModBlocks.DRAGON_EGG_HIVE.get()))
                .save(c, ModularBees.id("modular_dragon_hive"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_STACKER)
                .pattern("CPC")
                .pattern("LAL")
                .define('C', Tags.Items.CHESTS)
                .define('A', ModItems.UPGRADE_COMB_BLOCK.get())
                .define('P', MBSingletons.MODULAR_BEEHIVE_PART)
                .define('L', Tags.Items.LEATHER)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("modular_beehive_stacker"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MBSingletons.LOYAL_TREAT)
                .requires(ModItems.HONEY_TREAT.get())
                .requires(MBSingletons.HONEY_JELLY)
                .requires(MBSingletons.HONEY_JELLY)
                .requires(MBSingletons.HONEY_JELLY)
                .requires(potion(Potions.HEALING))
                .unlockedBy(C, has(MBSingletons.HONEY_JELLY))
                .save(c, ModularBees.id("royal_treat"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MBSingletons.ENDER_TREAT)
                .requires(MBSingletons.LOYAL_TREAT)
                .requires(MBSingletons.LOYAL_TREAT)
                .requires(MBSingletons.HONEY_JELLY)
                .requires(Items.DRAGON_BREATH)
                .requires(ModItems.DRACONIC_CHUNK.get())
                .requires(ModItems.DRACONIC_CHUNK.get())
                .requires(potion(Potions.SWIFTNESS))
                .unlockedBy(C, has(MBSingletons.LOYAL_TREAT))
                .save(c, ModularBees.id("ender_treat"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MBSingletons.SOUL_TREAT)
                .requires(MBSingletons.ENDER_TREAT)
                .requires(MBSingletons.ENDER_TREAT)
                .requires(MBSingletons.LOYAL_TREAT)
                .requires(Blocks.SCULK)
                .requires(Blocks.SCULK)
                .requires(Blocks.SCULK_CATALYST)
                .requires(potion(Potions.REGENERATION))
                .unlockedBy(C, has(MBSingletons.ENDER_TREAT))
                .save(c, ModularBees.id("soul_treat"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_CORE)
                .pattern("N1N")
                .pattern("WCW")
                .pattern("N2N")
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('1', ModItems.UPGRADE_FILTER.get())
                .define('2', ModBlocks.INACTIVE_DRAGON_EGG.get())
                .define('C', ModBlocks.CENTRIFUGE.get())
                .define('W', MBTags.WAX_BLOCK)
                .unlockedBy(C, has(ModBlocks.CENTRIFUGE.get()))
                .save(c, ModularBees.id("modular_centrifuge_core"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_PART)
                .pattern("BSB")
                .pattern("WCW")
                .pattern("BSB")
                // OBSIDIAN_SHARD is not in ProductiveBees 1.20.1; vanilla obsidian is a stand-in. Open item.
                .define('S', Items.OBSIDIAN)
                .define('W', ModItems.WITHER_SKULL_CHIP.get())
                .define('C', Blocks.CAULDRON)
                .define('B', Blocks.IRON_BARS)
                .unlockedBy(C, has(Blocks.CAULDRON))
                .save(c, ModularBees.id("modular_centrifuge_part"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_OVERCLOCKER)
                .pattern("BCB")
                .pattern("RPR")
                .pattern("BXB")
                .define('C', Items.CLOCK)
                .define('B', Blocks.IRON_BARS)
                .define('R', Items.REPEATER)
                .define('P', MBSingletons.MODULAR_CENTRIFUGE_PART)
                .define('X', Items.COMPARATOR)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_PART))
                .save(c, ModularBees.id("modular_centrifuge_overclocker"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_EXPORT)
                .pattern("IPI")
                .pattern(" H ")
                .define('I', Ingredient.of(Blocks.PISTON, Blocks.STICKY_PISTON))
                .define('H', Blocks.HOPPER)
                .define('P', MBSingletons.MODULAR_CENTRIFUGE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_PART))
                .save(c, ModularBees.id("modular_centrifuge_export"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_IMPORT)
                .pattern("IPI")
                .pattern(" C ")
                .define('I', Ingredient.of(Blocks.PISTON, Blocks.STICKY_PISTON))
                .define('C', Tags.Items.CHESTS)
                .define('P', MBSingletons.MODULAR_CENTRIFUGE_PART)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_PART))
                .save(c, ModularBees.id("modular_centrifuge_import"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_HEATER)
                .pattern("N1N")
                .pattern("NPN")
                .pattern("N2N")
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('1', ModBlocks.HEATED_CENTRIFUGE.get())
                .define('2', ModItems.UPGRADE_COMB_BLOCK.get())
                .define('P', MBSingletons.MODULAR_CENTRIFUGE_PART)
                .unlockedBy(C, has(ModBlocks.HEATED_CENTRIFUGE.get()))
                .save(c, ModularBees.id("modular_centrifuge_heater"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_GEARBOX)
                .pattern("GRG")
                .pattern("XPX")
                .pattern("GCG")
                .define('G', Blocks.GRINDSTONE)
                .define('R', Items.COMPARATOR)
                .define('X', ItemTags.create(new ResourceLocation("forge", "chains")))
                .define('P', MBSingletons.MODULAR_CENTRIFUGE_PART)
                .define('C', Tags.Items.CHESTS)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_PART))
                .save(c, ModularBees.id("modular_centrifuge_gearbox"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, MBSingletons.BEE_EXTRACTOR)
                .pattern("RPR")
                .pattern("S S")
                .pattern(" B ")
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('P', Ingredient.of(Blocks.PISTON, Blocks.STICKY_PISTON))
                .define('S', Tags.Items.STONE)
                .define('B', ModBlocks.BOTTLER.get())
                .unlockedBy(C, has(ModBlocks.BOTTLER.get()))
                .save(c, ModularBees.id("bee_extractor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_BEEHIVE_LINK)
                .requires(MBSingletons.MODULAR_BEEHIVE_PART)
                .requires(Items.ENDER_PEARL)
                .requires(Items.COMPARATOR)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_PART))
                .save(c, ModularBees.id("beehive_link"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MBSingletons.MODULAR_CENTRIFUGE_LINK)
                .requires(MBSingletons.MODULAR_CENTRIFUGE_PART)
                .requires(Items.ENDER_PEARL)
                .requires(Items.COMPARATOR)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_PART))
                .save(c, ModularBees.id("centrifuge_link"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MBSingletons.LINK_WAND)
                .requires(Items.STICK)
                .requires(Items.ENDER_PEARL)
                .requires(Items.HONEYCOMB)
                .unlockedBy(C, has(Items.ENDER_PEARL))
                .save(c, ModularBees.id("link_wand"));
        this.electrode(MBSingletons.ELECTRODE_COPPER, Tags.Items.INGOTS_COPPER, Tags.Items.STORAGE_BLOCKS_COPPER, "copper", c);
        this.electrode(MBSingletons.ELECTRODE_IRON, Tags.Items.INGOTS_IRON, Tags.Items.STORAGE_BLOCKS_IRON, "iron", c);
        this.electrode(MBSingletons.ELECTRODE_GOLD, Tags.Items.INGOTS_GOLD, Tags.Items.STORAGE_BLOCKS_GOLD, "gold", c);
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                Ingredient.of(MBSingletons.ELECTRODE_GOLD),
                Ingredient.of(Blocks.NETHERITE_BLOCK),
                RecipeCategory.MISC,
                MBSingletons.ELECTRODE_NETHERITE)
                .unlocks(C, has(MBSingletons.ELECTRODE_GOLD))
                .save(c, ModularBees.id("electrode_netherite"));
        this.bottle(c, ModularBees.id("bottle/dragon_breath"), MBTags.DRAGON_BREATH, GameConstants.BOTTLE, Ingredient.of(Items.GLASS_BOTTLE), Items.DRAGON_BREATH);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.DRAGON_BREATH, 4)
                .requires(MBSingletons.DRAGON_BREATH_BUCKET)
                .requires(Items.GLASS_BOTTLE, 4)
                .unlockedBy(C, has(MBSingletons.DRAGON_BREATH_BUCKET))
                .save(c, ModularBees.id("fill_dragon_breath"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MBSingletons.DRAGON_BREATH_BUCKET)
                .requires(Items.BUCKET)
                .requires(Items.DRAGON_BREATH, 4)
                .unlockedBy(C, has(Items.DRAGON_BREATH))
                .save(c, ModularBees.id("fill_dragon_breath_bucket"));
        CentrifugeRecipeBuilder.item(Blocks.HONEY_BLOCK.asItem())
                .setFluidOutput(new AbstractRecipeBuilder.FluidOutput("minecraft:water", 20))
                .addOutput(new AbstractRecipeBuilder.IngredientOutput(Ingredient.of(MBSingletons.HONEY_JELLY), 10, 1, 1))
                .save(c, ModularBees.id("centrifuge/honey_jelly"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEXSingletons.ME_BEEHIVE_EXPORT)
                .pattern("FIF")
                .pattern("PSP")
                .define('F', ConventionTags.FLUIX_CRYSTAL)
                .define('I', ConventionTags.INTERFACE)
                .define('P', Items.IRON_BARS)
                .define('S', MBSingletons.MODULAR_BEEHIVE_EXPORT)
                .unlockedBy(C, has(MBSingletons.MODULAR_BEEHIVE_EXPORT))
                .save(ifMod(c, ModIDs.AE2), ModularBees.id("me_beehive_export"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEXSingletons.ME_CENTRIFUGE_EXPORT)
                .pattern("FIF")
                .pattern("PSP")
                .define('F', ConventionTags.FLUIX_CRYSTAL)
                .define('I', ConventionTags.INTERFACE)
                .define('P', Items.IRON_BARS)
                .define('S', MBSingletons.MODULAR_CENTRIFUGE_EXPORT)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_EXPORT))
                .save(ifMod(c, ModIDs.AE2), ModularBees.id("me_centrifuge_export"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEXSingletons.ME_CENTRIFUGE_IMPORT)
                .pattern("FIF")
                .pattern("PSP")
                .define('F', ConventionTags.FLUIX_CRYSTAL)
                .define('I', ConventionTags.INTERFACE)
                .define('P', Items.IRON_BARS)
                .define('S', MBSingletons.MODULAR_CENTRIFUGE_IMPORT)
                .unlockedBy(C, has(MBSingletons.MODULAR_CENTRIFUGE_IMPORT))
                .save(ifMod(c, ModIDs.AE2), ModularBees.id("me_centrifuge_import"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEXSingletons.ME_BEEHIVE_IMPORT)
                .pattern("FIF")
                .pattern("PSP")
                .define('F', ConventionTags.FLUIX_CRYSTAL)
                .define('I', ConventionTags.INTERFACE)
                .define('P', Items.IRON_BARS)
                .define('S', MBSingletons.MODULAR_TREATER)
                .unlockedBy(C, has(MBSingletons.MODULAR_TREATER))
                .save(ifMod(c, ModIDs.AE2), ModularBees.id("me_beehive_import"));
    }

    private void electrode(Item electrode, TagKey<Item> material, TagKey<Item> material2, String name, @NotNull Consumer<FinishedRecipe> c) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, electrode)
                .pattern(" BG")
                .pattern(" ZB")
                .pattern("M  ")
                .define('B', Tags.Items.DYES_BLACK)
                .define('G', Tags.Items.NUGGETS_GOLD)
                .define('M', material)
                .define('Z', material2)
                .unlockedBy(C, has(material))
                .save(c, ModularBees.id("electrode_" + name));
    }

    // Writes the JSON that ProductiveBees' BottlerRecipe.Serializer reads (it has no toJson).
    private void bottle(Consumer<FinishedRecipe> c, ResourceLocation id, TagKey<Fluid> fluid, int amount, Ingredient input, Item output) {
        c.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(@NotNull JsonObject json) {
                var fluidJson = new JsonObject();
                fluidJson.addProperty("tag", fluid.location().toString());
                json.add("fluid", fluidJson);
                json.addProperty("amount", amount);
                json.add("input", input.toJson());
                var outputJson = new JsonObject();
                outputJson.addProperty("item", ForgeRegistries.ITEMS.getKey(output).toString());
                json.add("output", outputJson);
            }

            @Override
            public @NotNull ResourceLocation getId() {
                return id;
            }

            @Override
            public @NotNull net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
                return ModRecipeTypes.BOTTLER.get();
            }

            @Override
            public JsonObject serializeAdvancement() {
                return null;
            }

            @Override
            public ResourceLocation getAdvancementId() {
                return null;
            }
        });
    }

    private static void frameRecipe(Consumer<FinishedRecipe> c, Item frame, Item theme, String name) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, frame)
                .pattern("PSP")
                .pattern("STS")
                .pattern("PSP")
                .define('P', MBSingletons.SCENTED_PLANK)
                .define('S', Items.STRING)
                .define('T', theme)
                .unlockedBy(C, has(MBSingletons.SCENTED_PLANK))
                .save(c, ModularBees.id(name));
    }

    // Keeps the recipe only when the mod is loaded, like the old withConditions(...).
    private static Consumer<FinishedRecipe> ifMod(Consumer<FinishedRecipe> c, String modid) {
        return f -> ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition(modid))
                .addRecipe(f)
                .generateAdvancement()
                .build(c, f.getId());
    }

    // Partial NBT match on the potion, like the old DataComponentIngredient (strict = false).
    private static Ingredient potion(Potion potion) {
        CompoundTag tag = PotionUtils.setPotion(new ItemStack(Items.POTION), potion).getOrCreateTag();
        return PartialNBTIngredient.of(Items.POTION, tag);
    }

}

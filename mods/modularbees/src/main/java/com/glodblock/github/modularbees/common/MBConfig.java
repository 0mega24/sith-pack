package com.glodblock.github.modularbees.common;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class MBConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue OVERCLOCKER_POWER_USAGE = BUILDER
            .comment("Overclocker energy usage. (FE/t)")
            .defineInRange("general.overclocker_energy_usage", 100, 0, 20000);
    public static final ForgeConfigSpec.IntValue STACKER_MULTIPLIER = BUILDER
            .comment("Stacker slot size multiplier.")
            .defineInRange("general.stacker_multiplier", 3, 2, 10);
    public static final ForgeConfigSpec.IntValue AUTO_EXPORT_INTERVAL = BUILDER
            .comment("Tick interval for export hatch auto output.")
            .defineInRange("hive.auto_output_interval", 8, 1, 1000);
    public static final ForgeConfigSpec.IntValue AUTO_IMPORT_INTERVAL = BUILDER
            .comment("Tick interval for import hatch auto input.")
            .defineInRange("hive.auto_input_interval", 8, 1, 1000);
    public static final ForgeConfigSpec.IntValue HONEY_PRODUCE_BASE = BUILDER
            .comment("The base honey output amount for every bee.")
            .defineInRange("hive.honey_base", 300, 0, 1000);
    public static final ForgeConfigSpec.IntValue DRAGON_BREATH_PRODUCE_BASE = BUILDER
            .comment("The base dragon breath output amount for draconic bee.")
            .defineInRange("hive.dragon_breath_base", 400, 0, 1000);
    public static final ForgeConfigSpec.IntValue GEARBOX_WAX = BUILDER
            .comment("The wax amount centrifuge gearbox needs to run.")
            .defineInRange("centrifuge.gearbox_wax", 40, 0, 200);
    public static final ForgeConfigSpec.DoubleValue GEARBOX_BOOST = BUILDER
            .comment("The boost centrifuge gearbox gives.")
            .defineInRange("centrifuge.gearbox_boost", 1.5, 1, 2);
    public static final ForgeConfigSpec.DoubleValue STABILITY_CHANCE_INCREASE = BUILDER
            .comment("Extra chance boost for each stability upgrade in the centrifuge.")
            .defineInRange("centrifuge.stability_chance_increase", 0.1, 0, 1);
    public static final ForgeConfigSpec.IntValue BEE_EXTRACTOR_TIME = BUILDER
            .comment("Bee extractor process time. (ticks)")
            .defineInRange("machine.bee_extractor_time", 100, 1, 1000);
    public static final ForgeConfigSpec.IntValue BEE_EXTRACTOR_POWER_USAGE = BUILDER
            .comment("Bee extractor energy usage. (FE/t)")
            .defineInRange("machine.bee_extractor_energy_usage", 500, 1, 10000);
    public static final ForgeConfigSpec.IntValue ME_EXPORT_INTERVAL = BUILDER
            .comment("Tick interval for ME export hatch check network status")
            .defineInRange("ae2.me_output_interval", 20, 1, 1000);
    public static final ForgeConfigSpec.IntValue ME_IMPORT_INTERVAL = BUILDER
            .comment("Tick interval for ME import hatch pull from network")
            .defineInRange("ae2.me_input_interval", 3, 1, 1000);
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> RACK_STRENGTH = BUILDER
            .comment("Strength of upgrades in upgrade racks, one entry for each rack. The list size is the maximum rack count.")
            .defineList("upgrades.rack_strength", List.of(0.6, 0.4, 0.25), o -> o instanceof Double d && d >= 0 && d <= 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_HONEY_COMB_MULTIPLIER = BUILDER
            .comment("Comb output multiplier for each Honey Frame.")
            .defineInRange("frames.honey_comb_multiplier", 0.5, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_HONEY_MULTIPLIER = BUILDER
            .comment("Honey output multiplier for each Honey Frame (extra frames add up).")
            .defineInRange("frames.honey_multiplier", 3.0, 1, 100);
    public static final ForgeConfigSpec.DoubleValue FRAME_RESILIENT_UNBOUND = BUILDER
            .comment("Share of normal comb output that bees without a bound flower make, for each Resilient Frame (max 1).")
            .defineInRange("frames.resilient_unbound", 0.3, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_MUTATION_CHANCE = BUILDER
            .comment("Chance per working bee and cycle that a Mutation Frame swaps its combs for an offspring's combs.")
            .defineInRange("frames.mutation_chance", 0.02, 0, 1);
    public static final ForgeConfigSpec.IntValue LINK_RANGE = BUILDER
            .comment("Max distance between a paired hive link and centrifuge link. (blocks)")
            .defineInRange("link.range", 32, 1, 1024);
    public static final ForgeConfigSpec.IntValue BREEDING_INTERVAL = BUILDER
            .comment("Ticks between two breeding attempts of a beehive breeding chamber.")
            .defineInRange("hive.breeding_interval", 1200, 20, 72000);
    public static final ForgeConfigSpec.DoubleValue FRAME_INSULATED_WEAR = BUILDER
            .comment("Overclocker electrode wear multiplier for each Insulated Frame.")
            .defineInRange("frames.insulated_wear", 0.5, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_INSULATED_FLOOR = BUILDER
            .comment("Lowest total electrode wear multiplier that Insulated Frames can reach.")
            .defineInRange("frames.insulated_floor", 0.25, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_EFFICIENT_POWER = BUILDER
            .comment("Overclocker power use multiplier for each Efficient Frame.")
            .defineInRange("frames.efficient_power", 0.7, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_EFFICIENT_FLOOR = BUILDER
            .comment("Lowest total overclocker power use multiplier that Efficient Frames can reach.")
            .defineInRange("frames.efficient_floor", 0.25, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_THRIFTY_FOOD = BUILDER
            .comment("Treater food use multiplier for each Thrifty Frame.")
            .defineInRange("frames.thrifty_food", 0.5, 0, 1);
    public static final ForgeConfigSpec.DoubleValue FRAME_THRIFTY_FLOOR = BUILDER
            .comment("Lowest total treater food use multiplier that Thrifty Frames can reach.")
            .defineInRange("frames.thrifty_floor", 0.25, 0, 1);
    public static final ForgeConfigSpec SPEC = BUILDER.build();

}

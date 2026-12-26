package dev.omega.sithcompanion;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

/** config/sithcompanion-common.toml for the world, config/sithcompanion-client.toml for the screen */
public final class Config {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue FLAT_XP_FROM = B
        .comment("From this level on, every level costs the same. Vanilla makes level 300 cost 11 times level 100. -1: vanilla")
        .defineInRange("flatExperienceFrom", 30, -1, 10000);
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> CAPS = B
        .comment("Highest level of an enchantment, where its effect stops growing: \"id=level\".", "One that has a single level in its own mod keeps that, unless it is listed here.")
        .defineList("enchantmentCaps", List.of(
            "minecraft:depth_strider=3",
            "minecraft:quick_charge=5", "minecraft:swift_sneak=5", "minecraft:lure=10",
            "minecraft:protection=9", "minecraft:fire_protection=10", "minecraft:blast_protection=10",
            "minecraft:projectile_protection=10", "minecraft:feather_falling=7", "minecraft:frost_walker=14"), o -> o instanceof String s && s.matches("[^=]+=\\s*\\d{1,4}\\s*"));
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> GUN_TIERS = B
        .comment("Items that tune a gun in an anvil, in order. Each one multiplies its damage by gunTierPower")
        .defineList("gunTiers", List.of(
            "mekanism:alloy_infused", "botania:manasteel_block", "bloodmagic:infusedslate", "mekanism:alloy_atomic",
            "botania:terrasteel_block", "gtceu:nano_processor_mainframe", "draconicevolution:wyvern_core", "gtceu:neutronium_ingot",
            "draconicevolution:awakened_core", "avaritia:infinity_ingot"), o -> o instanceof String);
    public static final ForgeConfigSpec.DoubleValue GUN_TIER_POWER = B.defineInRange("gunTierPower", 1.7, 1, 10);
    public static final ForgeConfigSpec.IntValue FOUNTAIN_RATE = B
        .comment("Experience points a second from an Experience Fountain")
        .defineInRange("fountainPointsPerSecond", 2000, 1, 1000000);
    public static final ForgeConfigSpec.BooleanValue HIGH_FIVES = B.comment("Crouch at a friend with an empty hand for a high five").define("highFives", true);
    public static final ForgeConfigSpec.BooleanValue PETS_GO_HOME = B
        .comment("A pet that somebody patted goes to the bed of its owner when it would die").define("petsGoHome", true);
    public static final ForgeConfigSpec.BooleanValue PARTIES = B
        .comment("Animals dance and crops grow faster near a jukebox that plays").define("jukeboxParties", true);
    public static final ForgeConfigSpec.IntValue OOPS_SECONDS = B
        .comment("How long the Oops Button can take back a block, in seconds").defineInRange("oopsButtonSeconds", 30, 1, 3600);
    public static final ForgeConfigSpec.IntValue DANCE_CROUCHES = B
        .comment("Crouches in four seconds that make a dance recipe work").defineInRange("danceCrouches", 5, 1, 20);
    public static final ForgeConfigSpec SPEC = B.build();

    private static final ForgeConfigSpec.Builder C = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.BooleanValue FLOATING_ITEMS = C.comment("The souvenirs of this pack turn and float in the quest book").define("floatingItems", true);
    public static final ForgeConfigSpec.BooleanValue QUEST_NAMES = C.comment("The name of a quest stands under its icon").define("questNames", true);
    public static final ForgeConfigSpec.BooleanValue FIT_PAGE = C.comment("A page of the quest book opens in the middle, as large as it fits").define("fitQuestPages", true);
    public static final ForgeConfigSpec.BooleanValue SEASONS = C.comment("Chests know what day it is").define("seasons", true);
    public static final ForgeConfigSpec.BooleanValue QUEST_KEY_GIVEN = C
        .comment("The quest book got its first key, L. From then on the key is yours to change or to clear").define("questKeyGiven", false);
    public static final ForgeConfigSpec CLIENT = C.build();

    private static List<? extends String> parsed;
    private static Map<Enchantment, Integer> caps = Map.of();

    /** The highest level of an enchantment, or 0 for no cap. One that never had a second level does not get one. */
    public static int cap(Enchantment ench) {
        int listed = listed(ench);
        return listed == 0 && ench.getMaxLevel() == 1 ? 1 : listed;
    }

    /** What the table says, or 0. */
    public static int listed(Enchantment ench) {
        if (!SPEC.isLoaded()) return 0;
        List<? extends String> now = CAPS.get();
        if (now != parsed) {
            Map<Enchantment, Integer> m = new HashMap<>();
            for (String s : now) {
                String[] p = s.split("=", 2);
                Enchantment e = ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.tryParse(p[0].trim()));
                if (e != null) m.put(e, Integer.parseInt(p[1].trim()));
            }
            caps = m;
            parsed = now;
        }
        return caps.getOrDefault(ench, 0);
    }

    /** Vanilla points from a level to the next one. */
    public static int levelCost(int level) {
        return level >= 30 ? 112 + (level - 30) * 9 : level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
    }

    private Config() {}
}

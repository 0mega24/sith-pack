package dev.omega.sithcompanion;

import java.util.EnumMap;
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
        .comment("Items that tune a gun at a smithing table, in order. Each one multiplies its damage by gunTierPower")
        .defineList("gunTiers", List.of(
            "mekanism:alloy_infused", "botania:manasteel_block", "bloodmagic:infusedslate", "mekanism:alloy_atomic",
            "botania:terrasteel_block", "gtceu:nano_processor_mainframe", "draconicevolution:wyvern_core", "gtceu:neutronium_ingot",
            "draconicevolution:awakened_core", "avaritia:infinity_ingot"), o -> o instanceof String);
    public static final ForgeConfigSpec.DoubleValue GUN_TIER_POWER = B.defineInRange("gunTierPower", 1.7, 1, 10);
    public static final ForgeConfigSpec.IntValue CURIO_LIMIT = B.comment("How many tech and magic curios of this pack work at the same time").defineInRange("curioLimit", 6, 1, 38);
    public static final ForgeConfigSpec.DoubleValue TOOL_TIER_SPEED = B
        .comment("Tools use the same items as guns. Each one multiplies the mining speed by this and gives a point for a perk").defineInRange("toolTierSpeed", 1.35, 1, 10);
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TOOLS_ALSO = B
        .comment("Tools that hide it from the game when they have no energy").defineList("tunedToo", List.of("mekanism:meka_tool", "mekanism:atomic_disassembler"), o -> o instanceof String);
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TOOLS_NOT = B
        .comment("Tools that nobody can tune").defineList("neverTuned", List.of("avaritia:infinity_pickaxe", "avaritia:infinity_axe", "avaritia:infinity_shovel", "avaritia:infinity_hoe"), o -> o instanceof String);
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

    public static final ForgeConfigSpec.DoubleValue BLADE_DAMAGE = B
        .comment("Damage of a kyber weapon. A diamond sword does 7, a netherite sword 8. The greatsword does a bit more, a dagger less").defineInRange("kyberDamage", 8.0, 1, 1000);
    public static final ForgeConfigSpec.DoubleValue BLADE_SECOND = B
        .comment("Part of its damage that a second dagger in the off hand adds").defineInRange("kyberOffHandShare", 0.35, 0, 1);
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLADE_TIERS = B
        .comment("Items that focus the blade at a smithing table, in order. Each one adds kyberTierDamage")
        .defineList("kyberTiers", List.of(
            "minecraft:netherite_ingot", "mekanism:alloy_atomic", "botania:terrasteel_ingot", "gtceu:nano_processor_mainframe",
            "draconicevolution:wyvern_core", "gtceu:neutronium_ingot"), o -> o instanceof String);
    public static final ForgeConfigSpec.DoubleValue BLADE_STEP = B.defineInRange("kyberTierDamage", 0.75, 0, 1000);

    public static final ForgeConfigSpec.IntValue JUMP = B.comment("How many blocks the Aspect of the End jumps").defineInRange("aspectOfTheEndBlocks", 8, 2, 64);
    public static final ForgeConfigSpec.IntValue JUMP_STRONG = B.defineInRange("aspectOfTheVoidBlocks", 12, 2, 64);
    public static final ForgeConfigSpec.IntValue JUMP_FAR = B.comment("How far a crouching owner of the Aspect of the Void can pick a block").defineInRange("aspectOfTheVoidFarBlocks", 60, 2, 160);
    public static final ForgeConfigSpec.IntValue JUMP_COST = B.comment("Energy for a jump. The far one costs four times as much").defineInRange("aspectEnergy", 1000, 0, 1000000);

    public static final ForgeConfigSpec.IntValue FORCE_XP;
    public static final ForgeConfigSpec.IntValue FORCE_MAX_LEVEL;
    public static final ForgeConfigSpec.IntValue FORCE_METER;
    public static final ForgeConfigSpec.IntValue FORCE_METER_STEP;
    public static final ForgeConfigSpec.DoubleValue FORCE_REGEN;
    public static final ForgeConfigSpec.DoubleValue FORCE_GROWTH;
    public static final Map<Force.Power, Numbers> POWERS = new EnumMap<>(Force.Power.class);

    /** cooldown is in seconds */
    public record Numbers(ForgeConfigSpec.IntValue cost, ForgeConfigSpec.DoubleValue cooldown, ForgeConfigSpec.DoubleValue strength, ForgeConfigSpec.DoubleValue range) {}

    static {
        B.push("force");
        FORCE_XP = B.comment("Force that a player has to spend for level 1. Level n needs n x n times as much").defineInRange("spentForLevelOne", 60, 1, 1000000);
        FORCE_MAX_LEVEL = B.defineInRange("maxLevel", 20, 1, 100);
        FORCE_METER = B.comment("Size of the meter at level 0, and what each level adds").defineInRange("meter", 100, 1, 100000);
        FORCE_METER_STEP = B.defineInRange("meterPerLevel", 5, 0, 1000);
        FORCE_REGEN = B.comment("How much comes back each second").defineInRange("regenPerSecond", 5.0, 0, 1000);
        FORCE_GROWTH = B.comment("Each level makes every power stronger by this part").defineInRange("strengthPerLevel", 0.05, 0, 10);
        for (Force.Power p : Force.Power.values()) {
            B.comment(p.about).push(p.id());
            POWERS.put(p, new Numbers(B.defineInRange("cost", p.cost, 0, 100000), B.defineInRange("cooldownSeconds", p.cooldown, 0, 3600), B.defineInRange("strength", p.strength, 0, 1000),
                B.defineInRange("range", p.range, 0, 48)));
            B.pop();
        }
        B.pop();
    }

    public static final ForgeConfigSpec SPEC = B.build();

    private static final ForgeConfigSpec.Builder C = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.BooleanValue FLOATING_ITEMS = C.comment("The souvenirs of this pack turn and float in the quest book").define("floatingItems", true);
    public static final ForgeConfigSpec.BooleanValue QUEST_NAMES = C.comment("The name of a quest stands under its icon").define("questNames", true);
    public static final ForgeConfigSpec.BooleanValue FIT_PAGE = C.comment("A page of the quest book opens in the middle, as large as it fits").define("fitQuestPages", true);
    public static final ForgeConfigSpec.BooleanValue SEASONS = C.comment("Chests know what day it is").define("seasons", true);
    public static final ForgeConfigSpec.BooleanValue MACHINE_SOUNDS = C.comment("The big machines hum while they wait and while they work. The Blocks slider sets how loud").define("machineSounds", true);
    public static final ForgeConfigSpec.DoubleValue MACHINE_LIGHT = C.comment("How bright the light around the big machines is. 0 turns it off").defineInRange("machineLight", 1.0, 0, 1);
    public static final ForgeConfigSpec.BooleanValue BLADE_HUM = C.comment("A lit kyber weapon in your hand hums").define("kyberHum", true);
    public static final ForgeConfigSpec.BooleanValue POTION_MARKS = C.comment("Potions, brews and tipped arrows show effect icon, level, a clock if long, a plus if more").define("potionMarks", true);
    public static final ForgeConfigSpec.BooleanValue TIER_MARKS = C.comment("Small colored tier text top right, such as LV, IV, VI or 64k, also in the EMI item list").define("tierMarks", true);
    public static final ForgeConfigSpec.BooleanValue GEAR_MARKS = C.comment("Apotheosis gear shows its rarity color behind the item and gem sockets as small squares").define("gearMarks", true);
    public static final ForgeConfigSpec.BooleanValue BETTER_ARROW = C.comment("A green arrow on gear that is better than what you wear or hold of the same kind").define("betterArrow", true);
    public static final ForgeConfigSpec.BooleanValue CONTENT_MARKS = C.comment("Spawners show the egg of their mob, filled bee cages show the comb of their bee").define("contentMarks", true);
    public static final ForgeConfigSpec.BooleanValue MOD_BADGE = C.comment("Tooltips of 11 mods show a badge with the mod item and name in its color").define("modBadge", true);
    public static final ForgeConfigSpec.BooleanValue CROP_SPARKLES = C.comment("White sparkles over ripe crops within 8 blocks").define("cropSparkles", true);
    public static final ForgeConfigSpec.BooleanValue LOW_FIRE = C.comment("Fire on the screen stays lower while you burn").define("lowFire", true);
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

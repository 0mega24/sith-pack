package dev.omega.sithcompanion.curio;

import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

/** All worn curios of the pack: 19 run on energy, 19 on spell mana. Each has one stat and one ability with a number for each grade. */
public enum Kind {
    GYRO(Parts.MEKANISM, "belt", "minecraft:generic.knockback_resistance", Operation.ADDITION, .1, 5, 0, 40, 55, 70, 85, 100),
    SORTER(Parts.MEKANISM, "hands", "forge:block_reach", Operation.ADDITION, .25, 100, 40, 4, 6, 8, 10, 12),
    BADGE(Parts.MEKANISM, "charm", "minecraft:generic.armor_toughness", Operation.ADDITION, .5, 0, 0, 20, 35, 50, 65, 80),
    RESTOCK(Parts.AE2, "bracelet", "attributeslib:experience_gained", Operation.MULTIPLY_BASE, .05, 500, 20, 8, 6, 4, 2, 1),
    LENS(Parts.AE2, "head", "forge:block_reach", Operation.ADDITION, .5, 500, 0, 3, 4, 5, 6, 7),
    CONDENSER(Parts.AE2, "charm", "attributeslib:mining_speed", Operation.MULTIPLY_BASE, .04, 0, 0, 100, 200, 400, 700, 1000),
    PENDANT(Parts.AE2, "necklace", "attributeslib:crit_damage", Operation.ADDITION, .06, 1000, 0, 8, 7, 6, 5, 4),
    OVERCLOCK(Parts.GREGTECH, "bracelet", "minecraft:generic.attack_speed", Operation.MULTIPLY_BASE, .03, 50, 0, 1.5F, 2, 2.5F, 3, 4),
    MAINT(Parts.GREGTECH, "hands", "minecraft:generic.armor", Operation.ADDITION, 1, 10000, 20, 1, 2, 3, 4, 6),
    PIEZO(Parts.GREGTECH, "feet", "minecraft:generic.armor", Operation.ADDITION, 1, 0, 0, 20, 40, 60, 80, 100),
    DYNAMO(Parts.POWAH, "charm", "minecraft:generic.max_health", Operation.ADDITION, 1, 0, 0, 200, 400, 800, 1600, 3200),
    BALANCER(Parts.POWAH, "body", "minecraft:generic.armor", Operation.ADDITION, 1.5, 2000, 0, 50, 45, 40, 35, 30),
    RANGE(Parts.GADGETS, "head", "attributeslib:arrow_damage", Operation.MULTIPLY_BASE, .04, 200, 0, 10, 20, 30, 40, 50),
    HERDER(Parts.GADGETS, "hands", "attributeslib:experience_gained", Operation.MULTIPLY_BASE, .05, 500, 20, 3, 5, 7, 9, 12),
    HEADSET(Parts.GADGETS, "head", "attributeslib:experience_gained", Operation.MULTIPLY_BASE, .08, 2000, 0, 2, 3, 4, 5, 6),
    HANDLER(Parts.GADGETS, "charm", "minecraft:generic.armor_toughness", Operation.ADDITION, 1, 5000, 20, 6, 10, 14, 18, 24),
    HOURGLASS(Parts.GADGETS, "belt", "attributeslib:draw_speed", Operation.MULTIPLY_BASE, .04, 5, 0, 10, 15, 20, 25, 30),
    COIL(Parts.AE2, "back", "attributeslib:cold_damage", Operation.ADDITION, .5, 300, 0, 15, 25, 35, 45, 60),
    ARC(Parts.DRACONIC, "ring", "attributeslib:armor_pierce", Operation.ADDITION, 1, 2000, 0, 1, 2, 3, 4, 5),

    ECHO(Parts.ARS, "ring", "ars_nouveau:ars_nouveau.perk.spell_damage", Operation.ADDITION, .5, 0, 0, 8, 7, 6, 5, 4),
    ASCEND(Parts.ARS, "feet", "ars_nouveau:ars_nouveau.perk.max_mana", Operation.ADDITION, 10, 40, 60, 4, 8, 12, 20, 32),
    MOON(Parts.ARS, "head", "ars_nouveau:ars_nouveau.perk.mana_regen", Operation.ADDITION, .5, 2, 0, 10, 15, 20, 30, 40),
    MARTYR(Parts.BLOOD, "necklace", "minecraft:generic.max_health", Operation.ADDITION, 1, 1, 0, 50, 100, 200, 400, 800),
    TRANSFUSION(Parts.BLOOD, "bracelet", "ars_nouveau:ars_nouveau.perk.max_mana", Operation.ADDITION, 15, 0, 0, 2, 4, 7, 11, 16),
    WILL(Parts.BLOOD, "belt", "minecraft:generic.attack_damage", Operation.MULTIPLY_BASE, .04, 5, 0, .25F, .5F, 1, 1.5F, 2.5F),
    TITHE(Parts.EVIL, "charm", "attributeslib:experience_gained", Operation.MULTIPLY_BASE, .05, 15, 0, 5, 10, 15, 20, 25),
    AMBUSH(Parts.EVIL, "bracelet", "attributeslib:crit_chance", Operation.ADDITION, .02, 5, 0, 20, 30, 40, 50, 60),
    STILLNESS(Parts.EVIL, "belt", "attributeslib:crit_damage", Operation.ADDITION, .05, 3, 0, 6, 8, 10, 12, 15),
    PACK(Parts.TWILIGHT, "necklace", "minecraft:generic.armor", Operation.ADDITION, 1, 2, 0, 20, 35, 50, 75, 100),
    QUIVER(Parts.TWILIGHT, "back", "attributeslib:draw_speed", Operation.MULTIPLY_BASE, .04, 2, 0, 20, 40, 60, 80, 100),
    VEIL(Parts.TWILIGHT, "head", "attributeslib:dodge_chance", Operation.ADDITION, .01, 3, 0, 15, 30, 45, 60, 75),
    HARVEST(Parts.MYSTICAL, "hands", "minecraft:generic.luck", Operation.ADDITION, .2, 1, 10, 1, 2, 3, 4, 5),
    TABLES(Parts.APOTHEOSIS, "hands", "attributeslib:mining_speed", Operation.MULTIPLY_BASE, .04, 20, 0, 10, 20, 30, 40, 50),
    LOUPE(Parts.APOTHEOSIS, "head", "minecraft:generic.luck", Operation.ADDITION, .2, 5, 0, 1, 2, 3, 4, 6),
    CROWD(Parts.BOTANIA, "body", "minecraft:generic.armor", Operation.ADDITION, 1.5, 2, 0, 2, 3, 4, 5, 6),
    FAERIE(Parts.BOTANIA, "feet", "minecraft:generic.armor_toughness", Operation.ADDITION, .5, 10, 0, 5, 10, 15, 20, 25),
    BOND(Parts.BOTANIA, "ring", "minecraft:generic.max_health", Operation.ADDITION, 1, 5, 0, 10, 20, 30, 40, 50),
    FEAST(Parts.BOTANIA, "charm", "attributeslib:healing_received", Operation.ADDITION, .04, 10, 0, 20, 40, 60, 80, 100);

    /** What takes a curio from grade 1 to 5, in order. */
    public enum Parts {
        MEKANISM("mekanism:advanced_control_circuit", "mekanism:elite_control_circuit", "mekanism:ultimate_control_circuit", "mekanism_extras:absolute_control_circuit"),
        AE2("ae2:cell_component_4k", "ae2:cell_component_16k", "ae2:cell_component_64k", "ae2:cell_component_256k"),
        GREGTECH("gtceu:mv_sensor", "gtceu:hv_sensor", "gtceu:ev_sensor", "gtceu:iv_sensor"),
        POWAH("powah:crystal_blazing", "powah:crystal_niotic", "powah:crystal_spirited", "powah:crystal_nitro"),
        GADGETS("justdirethings:ferricore_ingot", "justdirethings:blazegold_ingot", "justdirethings:celestigem", "justdirethings:eclipsealloy_ingot"),
        DRACONIC("draconicevolution:draconium_core", "draconicevolution:wyvern_core", "draconicevolution:awakened_core", "draconicevolution:chaotic_core"),
        ARS("ars_nouveau:magebloom_fiber", "ars_nouveau:wilden_tribute", "ars_elemental:anima_essence", "ars_elemental:mark_of_mastery"),
        BLOOD("bloodmagic:reinforcedslate", "bloodmagic:infusedslate", "bloodmagic:demonslate", "bloodmagic:etherealslate"),
        EVIL("evilcraft:dark_power_gem", "evilcraft:vengeance_essence", "evilcraft:garmonbozia", "evilcraft:environmental_accumulation_core"),
        TWILIGHT("twilightforest:ironwood_ingot", "twilightforest:steeleaf_ingot", "twilightforest:knightmetal_ingot", "twilightforest:fiery_ingot"),
        MYSTICAL("mysticalagriculture:tertium_essence", "mysticalagriculture:imperium_essence", "mysticalagriculture:supremium_essence", "mysticalagriculture:awakened_supremium_essence"),
        APOTHEOSIS("apotheosis:uncommon_material", "apotheosis:rare_material", "apotheosis:epic_material", "apotheosis:mythic_material"),
        BOTANIA("botania:elementium_ingot", "botania:terrasteel_ingot", "botania:gaia_ingot", "mythicbotany:alfsteel_ingot");

        public final List<String> items;

        Parts(String... items) {
            this.items = List.of(items);
        }
    }

    public static final int GRADES = 5;
    public final Parts parts;
    public final String slot, stat;
    final Operation how;
    final double step;
    /** Energy (times the grade) or mana for one use, and the ticks until the next one. */
    final int cost, rest;
    private final float[] values;

    Kind(Parts parts, String slot, String stat, Operation how, double step, int cost, int rest, float... values) {
        this.parts = parts;
        this.slot = slot;
        this.stat = stat;
        this.how = how;
        this.step = step;
        this.cost = cost;
        this.rest = rest;
        this.values = values;
    }

    public boolean tech() {
        return ordinal() <= ARC.ordinal();
    }

    /** A smaller number is the better one. */
    boolean less() {
        return this == RESTOCK || this == PENDANT || this == ECHO || this == BALANCER;
    }

    /** Players near can have a part of it, with the right affix. */
    boolean shared() {
        return cost == 0 || this == RANGE || this == MOON || this == CROWD || this == VEIL;
    }

    public float value(int grade) {
        return values[Math.max(1, Math.min(GRADES, grade)) - 1];
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}

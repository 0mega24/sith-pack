"""Recipes that follow a rule instead of a line in recipes.txt: one rule, every material that has the parts.

Item ids and tags come from the running game (recipes/data/items.json, out/recipe_dump.json), so a rule never names
an item that is not there. Each entry: way, inputs [(item or #tag or [items], count)], output (item, count), animal, why.
"""
import json
import re
from collections import Counter, defaultdict

COLORS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()
# families that no dye and no machine can recolor today
RECOLOR = ("botanypots", "botanypotstiers", "waystones", "quark", "elevatorid", "sleeping_bags", "cookingforblockheads", "miniutilities", "productivebees")
RECOLOR_GT = ("lamp", "borderless_lamp", "metal_sheet", "large_metal_sheet", "studs")

ALLOYS_BY_HAND = [  # lightning, one line for each stage of the game
    ("minecraft:iron_ingot*4 minecraft:gold_ingot*4", "powah:steel_energized*8", "A storm does the work of the first Energizing Orb"),
    ("ae2:certus_quartz_crystal*1", "ae2:charged_certus_quartz_crystal*1", "A lightning rod is a free Charger"),
    ("minecraft:diamond*1 powah:dielectric_paste*1", "powah:crystal_niotic*1", "Niotic crystals before a big power plant"),
    ("minecraft:emerald*1 powah:dielectric_paste*2", "powah:crystal_spirited*1", "The next Powah crystal, same rod"),
    ("minecraft:nether_star*1 minecraft:redstone_block*2 powah:blazing_crystal_block*1", "powah:crystal_nitro*16", "One star, sixteen Nitro crystals"),
    ("minecraft:creeper_head*1 minecraft:gunpowder*16", "minecraft:tnt*16", "A charged creeper in item form"),
    ("minecraft:sand*8", "minecraft:glass*10", "Lightning makes glass, as in real life"),
    ("minecraft:copper_block*1 minecraft:amethyst_shard*4", "minecraft:lightning_rod*8", "The rod that pays for itself"),
    ("mekanism:alloy_infused*4 minecraft:diamond*1", "mekanism:alloy_reinforced*4", "Mekanism alloys without the infuser"),
    ("mekanism:alloy_reinforced*4 mekanism:ingot_refined_obsidian*1", "mekanism:alloy_atomic*4", "The top alloy from one refined ingot"),
    ("minecraft:rotten_flesh*8 minecraft:redstone*4", "minecraft:leather*8", "It is alive! No, it is leather"),
    ("minecraft:carved_pumpkin*1 minecraft:iron_block*2", "minecraft:iron_golem_spawn_egg*1", "The only honest way to make a golem"),
    ("botania:manasteel_ingot*4 minecraft:ender_pearl*2", "botania:elementium_ingot*4", "Elementium before the elven portal"),
    ("minecraft:netherite_scrap*4 minecraft:gold_ingot*2", "minecraft:netherite_ingot*2", "Half the gold and scrap of the crafting table"),
    ("draconicevolution:draconium_block*4 minecraft:dragon_breath*16", "draconicevolution:awakened_draconium_ingot*9", "A sip of awakened metal before the first ritual"),
    ("gtceu:battery_alloy_ingot*4 gtceu:sodium_dust*2", "gtceu:lv_sodium_battery*2", "Batteries that come out of the storm full of ideas"),
    ("minecraft:quartz*8 gtceu:silicon_dust*2", "gtceu:silicon_wafer*4", "Wafers from sand and sky"),
    ("minecraft:beacon*1 avaritia:diamond_lattice*4", "avaritia:crystal_matrix_ingot*1", "Late game, still the same rod"),
]
VOID = [
    ("minecraft:end_stone*8", "minecraft:chorus_flower*1", "Flowers for the first chorus farm"),
    ("minecraft:glass_bottle*8 minecraft:chorus_fruit*8", "minecraft:dragon_breath*8", "Breath without the dragon"),
    ("minecraft:obsidian*8", "minecraft:crying_obsidian*8", "It has seen things"),
    ("minecraft:cobbled_deepslate*16", "minecraft:sculk*8", "The deep dark looks back"),
    ("minecraft:amethyst_block*4 minecraft:sculk*8", "minecraft:echo_shard*2", "Echo shards without the Ancient City"),
    ("minecraft:bone_block*4 minecraft:soul_sand*8", "minecraft:wither_skeleton_skull*1", "Three trips over the edge, one Wither"),
    ("minecraft:phantom_membrane*2 minecraft:chest*1", "minecraft:shulker_box*1", "A chest that saw the End"),
    ("minecraft:leather*8 minecraft:end_rod*2", "minecraft:phantom_membrane*8", "Sleep well, keep the elytra"),
    ("minecraft:elytra*1 minecraft:diamond_block*1", "minecraft:elytra*2", "Wings for a friend"),
    ("minecraft:glowstone_dust*8 minecraft:ender_pearl*1", "minecraft:end_rod*8", "Light that comes from below"),
    ("minecraft:apple*8 minecraft:popped_chorus_fruit*1", "minecraft:chorus_fruit*8", "Fruit for the bored farmer"),
    ("ae2:sky_dust*8 minecraft:ender_pearl*4", "ae2:singularity*1", "A small one"),
    ("ae2:fluix_crystal*8 minecraft:ender_pearl*1", "ae2:ender_dust*16", "Fluix scares pearls into dust"),
    ("minecraft:cobblestone*32", "ae2:sky_stone_block*16", "Sky stone falls down, so fall up"),
    ("botania:mana_pearl*1 minecraft:end_stone*4", "botania:ender_air_bottle*4", "End air, bottled by gravity"),
    ("botania:livingrock*8 minecraft:popped_chorus_fruit*4", "botania:shimmerrock*8", "Rock with an opinion"),
    ("bloodmagic:reinforcedslate*4 minecraft:ender_pearl*1", "bloodmagic:infusedslate*2", "The void is a kind of altar"),
    ("minecraft:gold_block*1 minecraft:apple*8", "minecraft:golden_apple*2", "Apples that fell far from the tree"),
    ("minecraft:nether_star*1 minecraft:end_stone*16", "draconicevolution:draconium_dust*16", "Draconium for a base without an End ship"),
    ("draconicevolution:draconium_ingot*8 minecraft:dragon_egg*1", "draconicevolution:dragon_heart*2", "Costs an egg, saves a dragon"),
    ("gtceu:tungsten_carbide_ingot*2 minecraft:ender_eye*4", "gtceu:quantum_eye*4", "Eyes that have seen the bottom"),
    ("minecraft:nether_star*2 gtceu:radon_bucket*1", "gtceu:quantum_star*2", "Two for the price of one"),
    ("avaritia:neutron_pile*16", "avaritia:neutron_nugget*3", "What is left when nothing is left"),
    ("mekanism:ingot_refined_glowstone*4 minecraft:ender_pearl*4", "mekanism:teleportation_core*1", "It already went somewhere"),
]
FEED = [  # animal, what it eats, what it gives, why
    ("cow", "minecraft:glow_berries*1 minecraft:glass_bottle*1", "minecraft:honey_bottle*1", "Sweet milk, sort of"),
    ("cow", "minecraft:wheat*16", "minecraft:leather*4", "Leather without the axe"),
    ("cow", "minecraft:hay_block*4", "minecraft:beef*8", "Do not ask"),
    ("cow", "botania:mana_pearl*1 minecraft:bucket*1", "industrialforegoing:pink_slime_bucket*1", "Mana goes in, slime comes out"),
    ("mooshroom", "minecraft:bowl*8", "minecraft:mushroom_stew*8", "Self-service"),
    ("mooshroom", "minecraft:mycelium*2", "minecraft:red_mushroom*8", "Mushrooms for the fungus farm"),
    ("sheep", "minecraft:grass*8", "minecraft:white_wool*8", "A sheep that shears itself"),
    ("pig", "minecraft:potato*8", "minecraft:porkchop*6", "Potatoes find a purpose"),
    ("pig", "minecraft:dirt*16", "minecraft:brown_mushroom*4", "Pigs find truffles, near enough"),
    ("pig", "minecraft:gravel*8", "minecraft:flint*8", "Rooting for flint"),
    ("pig", "minecraft:rooted_dirt*4", "minecraft:clay_ball*16", "Clay from the garden"),
    ("pig", "minecraft:golden_carrot*1 minecraft:netherrack*8", "minecraft:crimson_nylium*2", "It remembers its Nether cousins"),
    ("chicken", "minecraft:wheat_seeds*8", "minecraft:egg*4", "The first farm that needs no door"),
    ("chicken", "minecraft:string*4", "minecraft:feather*8", "Feathers for arrows, chicken included"),
    ("chicken", "minecraft:gold_nugget*9 minecraft:egg*1", "minecraft:golden_carrot*2", "The goose was busy"),
    ("chicken", "minecraft:lapis_lazuli*4 minecraft:egg*4", "minecraft:turtle_egg*1", "A blue egg, somehow"),
    ("chicken", "mysticalagriculture:inferium_essence*8", "mysticalagriculture:prudentium_essence*3", "Well-fed hens make better essence"),
    ("rabbit", "minecraft:carrot*8", "minecraft:rabbit_hide*8", "Hides for tiny backpacks"),
    ("rabbit", "minecraft:golden_carrot*4", "minecraft:rabbit_foot*2", "Luck, donated"),
    ("goat", "minecraft:paper*8", "minecraft:goat_horn*1", "Feed the bureaucracy, get an instrument"),
    ("goat", "minecraft:iron_nugget*32", "gtceu:steel_nugget*24", "Goats digest anything"),
    ("goat", "minecraft:cactus*8", "minecraft:lime_dye*16", "Prickly lunch"),
    ("goat", "gtceu:rubber_log*4", "gtceu:sticky_resin*12", "It licks the tree for you"),
    ("bee", "minecraft:dandelion*4", "minecraft:honeycomb*4", "Comb without a hive"),
    ("bee", "minecraft:sugar*8 minecraft:glass_bottle*4", "minecraft:honey_bottle*4", "Express honey"),
    ("bee", "minecraft:honeycomb*8", "minecraft:beehive*1", "The bee brings its own house"),
    ("bee", "minecraft:wither_rose*1", "productivebees:wither_skull_chip*8", "It is a very tough bee"),
    ("fox", "minecraft:sweet_berries*16", "minecraft:chest*1", "Nobody knows where the fox gets them"),
    ("fox", "minecraft:chicken*8", "minecraft:emerald*1", "Stolen, probably"),
    ("wolf", "minecraft:rotten_flesh*8", "minecraft:bone*6", "Good dog, strange breath"),
    ("wolf", "minecraft:bone*16", "minecraft:bone_block*7", "It buried them neatly"),
    ("cat", "minecraft:cod*4", "minecraft:string*12", "The cat undid the curtains"),
    ("cat", "minecraft:salmon*4", "minecraft:phantom_membrane*2", "It keeps them off the roof"),
    ("cat", "minecraft:cooked_cod*8", "minecraft:gunpowder*8", "Creepers left in a hurry"),
    ("ocelot", "minecraft:tropical_fish*2", "minecraft:cocoa_beans*16", "Jungle trade"),
    ("horse", "minecraft:golden_apple*2", "minecraft:saddle*1", "A saddle, from the horse's mouth"),
    ("horse", "minecraft:hay_block*8", "minecraft:lead*4", "Leads for the rest of the zoo"),
    ("donkey", "minecraft:carrot*16", "minecraft:chest*4", "It carried them all along"),
    ("llama", "minecraft:hay_block*2", "minecraft:slime_ball*8", "It spits"),
    ("trader_llama", "minecraft:hay_block*4", "minecraft:emerald*2", "Its last owner owes you"),
    ("parrot", "minecraft:pumpkin_seeds*8", "minecraft:experience_bottle*4", "It learned something"),
    ("panda", "minecraft:bamboo*32", "minecraft:slime_ball*16", "Achoo"),
    ("turtle", "minecraft:seagrass*8", "minecraft:scute*1", "Scutes without raising babies"),
    ("axolotl", "minecraft:tropical_fish*4", "minecraft:prismarine_crystals*8", "It hunts guardians in secret"),
    ("axolotl", "minecraft:clay*4", "minecraft:prismarine_shard*8", "Small paws, large monument"),
    ("frog", "minecraft:slime_ball*4 minecraft:glowstone_dust*4", "minecraft:verdant_froglight*2", "Froglight without magma cubes"),
    ("frog", "minecraft:magma_cream*2", "minecraft:ochre_froglight*2", "The normal way, only faster"),
    ("frog", "minecraft:magma_cream*2 minecraft:pink_dye*1", "minecraft:pearlescent_froglight*2", "For a pink bathroom"),
    ("camel", "minecraft:cactus*16", "minecraft:sandstone*32", "Desert digestion"),
    ("camel", "minecraft:hay_block*8 minecraft:gold_ingot*4", "minecraft:suspicious_sand*4", "It remembers old roads"),
    ("sniffer", "minecraft:moss_block*8", "minecraft:torchflower_seeds*2", "Old seeds, found on time"),
    ("sniffer", "minecraft:mud*8", "minecraft:pitcher_pod*2", "The other old seed"),
    ("sniffer", "mysticalagriculture:prosperity_shard*8", "mysticalagriculture:prosperity_seed_base*2", "It knows where the seeds are"),
    ("strider", "minecraft:warped_fungus*8", "minecraft:magma_cream*8", "Warm feet"),
    ("strider", "minecraft:basalt*16", "minecraft:blackstone*16", "It walked on both"),
    ("hoglin", "minecraft:crimson_fungus*8", "minecraft:nether_wart*8", "Wart without a fortress"),
    ("hoglin", "minecraft:gold_block*1", "minecraft:ancient_debris*1", "It dug deep"),
    ("polar_bear", "minecraft:salmon*8", "minecraft:blue_ice*4", "Cold trade"),
    ("naturalist:duck", "minecraft:bread*8", "minecraft:feather*16", "Do not feed the ducks. Do feed the ducks"),
    ("naturalist:deer", "minecraft:apple*8", "naturalist:antler*2", "Antlers without waiting"),
    ("naturalist:bear", "minecraft:honey_bottle*4", "naturalist:fur*8", "A fair price for honey"),
    ("naturalist:elephant", "minecraft:melon*16", "minecraft:bone_meal*64", "The garden will be fine"),
    ("naturalist:giraffe", "minecraft:oak_leaves*32", "minecraft:oak_log*16", "Tall gardener"),
    ("naturalist:lion", "minecraft:beef*16", "minecraft:golden_apple*1", "A royal gift"),
    ("naturalist:rhino", "minecraft:hay_block*4", "minecraft:cobblestone*64", "It walked through a wall"),
    ("naturalist:boar", "minecraft:beetroot*16", "minecraft:iron_nugget*18", "Tusk first"),
    ("naturalist:zebra", "minecraft:wheat*32", "minecraft:black_dye*16", "The white stripes are next"),
    ("naturalist:hippo", "minecraft:melon*8", "minecraft:mud*32", "Mud bath"),
    ("naturalist:tortoise", "minecraft:sea_pickle*8", "minecraft:scute*2", "Slow, but two at a time"),
]
PRESS = [  # anvil
    ("minecraft:snow_block*8", "minecraft:ice*4", "Ice for the fridge"), ("minecraft:ice*9", "minecraft:packed_ice*2", "Harder"), ("minecraft:packed_ice*9", "minecraft:blue_ice*2", "Hardest"),
    ("minecraft:melon*1", "minecraft:melon_seeds*12", "Seeds, fast and messy"), ("minecraft:pumpkin*1", "minecraft:pumpkin_seeds*12", "The same, orange"),
    ("minecraft:stone*1", "minecraft:gravel*1", "A crusher made of an anvil"), ("minecraft:cobblestone*1", "minecraft:sand*1", "The whole way down to sand"), ("minecraft:bone*1", "minecraft:bone_meal*5", "Two more than the table gives"),
    ("minecraft:blaze_rod*1", "minecraft:blaze_powder*4", "Twice the powder"), ("minecraft:sugar_cane*3", "minecraft:paper*4", "Paper mill"), ("minecraft:amethyst_block*1", "minecraft:amethyst_shard*4", "Nothing lost, all four back"),
    ("minecraft:quartz_block*1", "minecraft:quartz*4", "Undo a quartz block"), ("minecraft:glowstone*1", "minecraft:glowstone_dust*4", "Undo a glowstone block"), ("minecraft:honey_block*1", "minecraft:honeycomb*4", "Sticky"),
    ("mekanism:dust_obsidian*4", "mekanism:hdpe_sheet*1", "A sheet from dust and weight"), ("minecraft:coal_block*1", "gtceu:coke_gem*9", "Coke without the oven"), ("gtceu:rubber_log*1", "gtceu:sticky_resin*4", "Squeeze the tree"),
    ("ae2:fluix_block*1", "ae2:fluix_dust*4", "Dust without an Inscriber"), ("ae2:certus_quartz_crystal*1", "ae2:certus_quartz_dust*1", "The first Inscriber job, done by gravity"),
    ("ae2:silicon*1 minecraft:gold_ingot*1 minecraft:redstone*1", "ae2:logic_processor*1", "A processor in one hit. No Inscriber, no presses"),
    ("ae2:silicon*1 minecraft:diamond*1 minecraft:redstone*1", "ae2:engineering_processor*1", "The same with a diamond"), ("ae2:silicon*1 ae2:certus_quartz_crystal*1 minecraft:redstone*1", "ae2:calculation_processor*1", "The same with certus"),
    ("bloodmagic:blankslate*4", "bloodmagic:reinforcedslate*2", "Slate reinforced by impact"),
]
SQUEEZE = [  # piston against obsidian
    ("minecraft:coal_block*4", "minecraft:diamond*1", "Coal under pressure"), ("minecraft:charcoal*32", "minecraft:diamond*1", "Forests under pressure"), ("gtceu:graphite_dust*8", "minecraft:diamond*2", "Better coal, better diamond"),
    ("minecraft:mud*4", "minecraft:clay*4", "Wring it out"), ("minecraft:dirt*4 minecraft:gravel*4", "minecraft:rooted_dirt*8", "Garden in a press"), ("minecraft:rotten_flesh*4", "minecraft:leather*2", "Pressed, not cured"),
    ("minecraft:kelp*9", "minecraft:dried_kelp*9", "No furnace needed"), ("minecraft:wet_sponge*1", "minecraft:sponge*1", "Of course"), ("minecraft:slime_block*1", "minecraft:slime_ball*10", "One more than you put in"),
    ("minecraft:sand*4", "minecraft:sandstone*4", "Four times the sandstone"), ("minecraft:red_sand*4", "minecraft:red_sandstone*4", "In red"), ("minecraft:magma_cream*4", "minecraft:magma_block*4", "Warm floor"),
    ("minecraft:cobblestone*9", "minecraft:deepslate*4", "It thinks it is deep"), ("minecraft:calcite*4", "minecraft:quartz*4", "Hidden all along"),
    ("mysticalagriculture:inferium_essence*4", "mysticalagriculture:prudentium_essence*1", "Essence tiers without wearing out a crystal"), ("mysticalagriculture:prudentium_essence*4", "mysticalagriculture:tertium_essence*1", "Tier three, by piston"),
    ("mysticalagriculture:tertium_essence*4", "mysticalagriculture:imperium_essence*1", "Tier four"), ("mysticalagriculture:imperium_essence*4", "mysticalagriculture:supremium_essence*1", "Tier five"), ("mysticalagriculture:supremium_essence*4", "mysticalagradditions:insanium_essence*1", "Tier six, the same small piston"),
    ("minecraft:amethyst_shard*4", "ars_nouveau:source_gem*4", "Source by force"), ("minecraft:netherite_scrap*8", "minecraft:netherite_ingot*2", "No gold needed"), ("avaritia:neutron_nugget*9", "avaritia:neutron_ingot*1", "Somebody has to push"),
    ("minecraft:nether_star*4", "avaritia:record_fragment*1", "Four stars become one song"), ("draconicevolution:draconium_dust*4", "draconicevolution:draconium_ingot*4", "Dust to ingots, cold"), ("mekanism:dust_refined_obsidian*4", "mekanism:ingot_refined_obsidian*4", "Osmium stays in the chest"),
]


def parse(s):
    out = []
    for x in s.split():
        i, _, n = x.partition("*")
        out.append((i, int(n or 1)))
    return out


class Families:
    def __init__(self, names, dump):
        self.n, self.tags = set(names), dump["tags"]
        self.recipes = dump["recipes"]
        self.out, self.missing, self.seen = [], [], set()

    def add(self, way, ins, out, why, animal="", rule=""):
        ids = [i for x, _ in [*ins, out] for i in ([x] if isinstance(x, str) else x) if not i.startswith("#")]
        lost = [i for i in ids if i not in self.n] + [t for x, _ in ins if isinstance(x, str) and x[0] == "#" for t in [x] if not self.tags.get(t[1:])]
        if lost:
            self.missing.append((rule or way, out[0], lost))
            return
        key = (way, animal, tuple(sorted((str(i), n) for i, n in ins)))
        if key not in self.seen:
            self.seen.add(key)
            self.out.append(dict(way=way, i=ins, o=out, animal=animal, why=why, rule=rule or "by hand"))

    def tag(self, t):
        return list(self.tags.get(t) or [])

    def materials(self, form):
        """Tag folder forge:<form>/x: the material names that have the form."""
        p = f"forge:{form}/"
        return sorted(t[len(p):] for t, v in self.tags.items() if t.startswith(p) and v)

    def make(self):
        for way, rows in (("lightning", ALLOYS_BY_HAND), ("void", VOID), ("anvil", PRESS), ("piston", SQUEEZE)):
            for ins, out, why in rows:
                self.add(way, parse(ins), parse(out)[0], why)
        for animal, ins, out, why in FEED:
            self.add("feed", parse(ins), parse(out)[0], why, animal if ":" in animal else "minecraft:" + animal)
        self.metals()
        self.ores()
        self.alloys()
        self.plants()
        self.colors()
        return self.settle()

    def settle(self):
        """Two recipes of one way that take the same items: the first one, written by hand, wins."""
        full = lambda x: frozenset(x) if isinstance(x, list) else frozenset(self.tag(x[1:])) if x[0] == "#" else frozenset([x])
        kept, by = [], defaultdict(list)
        for r in self.out:
            parts = [full(i) for i, _ in r["i"]]
            mine = by[r["way"], r["animal"], len(parts)]
            if any(all(any(a & b for b in other) for a in parts) and all(any(a & b for a in parts) for b in other) for other in mine) and r["rule"] != "recolor":
                self.missing.append(("clash", r["o"][0], [str(r["i"])]))
                continue
            mine.append(parts)
            kept.append(r)
        return kept

    def metals(self):
        for m in self.materials("ingots"):
            if m.startswith("hot_"):
                continue
            t = f"#forge:ingots/{m}"
            for way, form, n, why in (("anvil", "plate", 1, "A plate for one ingot, before the first Bender"), ("piston", "rod", 2, "Push an ingot through: two rods, no Lathe")):
                self.add(way, [(t, 1)], (f"gtceu:{m}_{form}", n), why, rule=f"ingot to {form}")
            self.add("anvil", [(f"#forge:storage_blocks/{m}", 1)], (f"gtceu:{m}_plate", 9), "Nine plates in one hit", rule="block to plates")
            self.add("piston", [(f"#forge:plates/{m}", 1)], (f"gtceu:{m}_foil", 4), "Foil without a Bender", rule="plate to foil")
            self.add("lightning", [(f"#forge:rods/{m}", 4)], (f"gtceu:magnetic_{m}_rod", 4), "Lightning magnetizes what it hits", rule="magnets")
            self.add("piston", [(f"#forge:rods/{m}", 1)], (f"gtceu:{m}_bolt", 4), "Four bolts from one rod", rule="rod to bolts")
            self.add("anvil", [(f"#forge:plates/{m}", 4), (f"#forge:rods/{m}", 1)], (f"gtceu:{m}_gear", 1), "A gear, stamped", rule="gear")
        for g in self.materials("gems"):
            if g in ("flawed", "chipped", "flawless", "exquisite"):
                continue
            gem = next((i for i in (f"gtceu:{g}_gem", f"minecraft:{g}") if i in self.n), None)
            if not gem:
                continue
            self.add("anvil", [(f"#forge:gems/{g}", 1)], (f"gtceu:{g}_plate", 1), "A gem plate, if you hit it right", rule="gem to plate")
            self.add("piston", [(f"#forge:dusts/{g}", 4)], (gem, 3), "Dust back to gems, without an Implosion Compressor", rule="dust to gem")
            self.add("lightning", [(f"gtceu:flawless_{g}_gem", 2)], (f"gtceu:exquisite_{g}_gem", 1), "Two good ones melt into one perfect one", rule="perfect gems")

    def ores(self):
        for c in sorted(i for i in self.n if re.fullmatch(r"gtceu:crushed_.+_ore", i)):
            m = c[14:-4]
            raw = f"#forge:raw_materials/{m}"
            self.add("anvil", [(raw, 1)], (c, 1), "Crushed ore without power", rule="raw to crushed")
            self.add("void", [(c, 1)], (f"gtceu:purified_{m}_ore", 1), "The void takes the stone and leaves the metal", rule="crushed to purified")
            self.add("void", [(f"#forge:storage_blocks/raw_{m}", 1)], (c, 12), "A whole block of raw ore, thrown away, comes back as more", rule="raw block")
            dust = f"gtceu:{m}_dust"
            self.add("enrich", [(raw, 3)], (dust, 4), "Mekanism learns to read GregTech veins", rule="Mekanism ore doubling")
            self.add("arc", [(raw, 1)], (c, 1), "Cutting fluid finds a third more", rule="Blood Magic ore doubling")
            self.add("crush", [(raw, 1)], (c, 1), "The Crush glyph on GregTech ore", rule="Ars ore doubling")
            self.add("mana", [(c, 1)], (f"gtceu:purified_{m}_ore", 1), "Mana washes as well as water", rule="Botania ore washing")

    def alloys(self):
        """The solid GregTech mixes. A metal that needs the blast furnace comes out as dust, so that step stays."""
        ebf = {t for r in self.recipes if r["type"] == "gtceu:electric_blast_furnace" for t in re.findall(r'"forge:dusts/([^"]+)"', r["json"].split('"outputs"')[0])}
        for r in self.recipes:
            if r["type"] != "gtceu:mixer":
                continue
            j = json.loads(r["json"])
            out = j["outputs"].get("item") or []
            if "fluid" in j["inputs"] or len(out) != 1:
                continue
            o = out[0]["content"]
            m = re.fullmatch(r"gtceu:(.+)_dust", o["ingredient"].get("item", ""))
            ins = [c["content"] for c in j["inputs"]["item"] if c["content"].get("type") == "gtceu:sized"]
            if not m or any("tag" not in c["ingredient"] for c in ins) or o["count"] > 64:
                continue
            metal = m[1] not in ebf and f"gtceu:{m[1]}_ingot" in self.n
            self.add("lightning", [("#" + c["ingredient"]["tag"], c["count"]) for c in ins], (f"gtceu:{m[1]}_{'ingot' if metal else 'dust'}", o["count"]),
                     "A storm mixes and melts it in one flash" if metal else "A Mixer that runs on bad weather", rule="alloys")

    def plants(self):
        plants = {*self.tag("minecraft:saplings"), *self.tag("minecraft:flowers"), *self.tag("forge:mushrooms"), "minecraft:bamboo", "minecraft:cactus", "minecraft:sugar_cane", "minecraft:kelp", "minecraft:vine",
                  "minecraft:lily_pad", "minecraft:moss_block", "minecraft:glow_berries", "minecraft:sweet_berries", "minecraft:nether_wart", "minecraft:crimson_fungus", "minecraft:warped_fungus", "minecraft:wheat_seeds",
                  "minecraft:beetroot_seeds", "minecraft:pumpkin_seeds", "minecraft:melon_seeds", "minecraft:cocoa_beans", "minecraft:sea_pickle", "minecraft:seagrass", "minecraft:azalea", "minecraft:flowering_azalea"}
        plants |= {i for i in self.n if re.fullmatch(r"minecraft:(tube|brain|bubble|fire|horn)_coral(_fan|_block)?", i)}
        # flowers with a job (Botania's) and trees that make metal are not weeds
        no = {i for i in plants if re.search(r"wither_rose|sculk|chorus|spore_blossom|torchflower|pitcher|menril|undead", i) or i.startswith("botania:") and not re.search(r"_(flower|mushroom)$|_double_flower$", i) or i.startswith(("mythicbotany", "botanicadds"))}
        for p in sorted(plants - no):
            self.add("dance", [(p, 4)], (p, 8), "Plants grow faster in good company", rule="plants")
        for c in COLORS:
            self.add("dance", [(f"minecraft:{c}_concrete_powder", 8)], (f"minecraft:{c}_concrete", 8), "Stamp it hard. No water needed", rule="dance floor")
            self.add("dance", [(f"minecraft:{c}_terracotta", 8)], (f"minecraft:{c}_glazed_terracotta", 8), "A disco floor, by dancing on it", rule="dance floor")
            self.add("feed", [(f"minecraft:{c}_dye", 1)], (f"minecraft:{c}_wool", 4), f"Dye the sheep from the inside", "minecraft:sheep", "colored sheep")
        for f in sorted(self.tag("minecraft:small_flowers")):
            dye = next((r for r in self.recipes if r["type"].startswith("minecraft:crafting_shape") and f'"{f}"' in r["json"].split('"result"')[0] and "_dye" in r["json"].split('"result"')[-1]), None)
            d = dye and re.search(r'"(minecraft:\w+_dye)"', dye["json"].split('"result"')[-1])
            if d:
                self.add("feed", [(f, 1)], (d[1], 4), "Four dyes from one flower", "minecraft:rabbit", "flowers to dye")

    def colors(self):
        fam = defaultdict(dict)
        for i in self.n:
            ns, p = i.split(":")
            for c in sorted(COLORS, key=len, reverse=True):
                if re.search(rf"(^|_){c}(_|$)", p):
                    fam[ns, re.sub(rf"(^|_){c}(_|$)", r"\1%\2", p, count=1)][c] = i
                    break
        for (ns, p), by in sorted(fam.items()):
            if len(by) != 16 or not (ns in RECOLOR or ns == "gtceu" and p[2:] in RECOLOR_GT):
                continue
            for c in COLORS:
                self.add("dance", [([by[x] for x in COLORS if x != c], 8), (f"minecraft:{c}_dye", 1)], (by[c], 8), "One dye and a dance recolor eight", rule="recolor")


def ing(x):
    return [{"item": i} for i in x] if isinstance(x, list) else {"tag": x[1:]} if x[0] == "#" else {"item": x}


def to_json(r):
    (i, n), o = r["i"][0], {"item": r["o"][0], "count": r["o"][1]}
    if r["way"] == "enrich":
        return {"type": "mekanism:enriching", "input": {"amount": n, "ingredient": ing(i)}, "output": o}
    if r["way"] == "arc":
        return {"type": "bloodmagic:arc", "addedoutput": [{"type": {"item": o["item"]}, "chance": 0.34, "mainchance": 0.0}], "consumeingredient": False, "input": ing(i), "inputsize": 1, "mainoutputchance": 0.0, "output": o, "tool": {"tag": "bloodmagic:arc/cuttingfluid"}}
    if r["way"] == "crush":
        return {"type": "ars_nouveau:crush", "input": ing(i), "output": [{"chance": 1.0, **o}, {"chance": 0.25, "count": 1, "item": o["item"]}]}
    if r["way"] == "mana":
        return {"type": "botania:mana_infusion", "input": ing(i), "mana": 200, "output": o}
    parts = [dict(ingredient=ing(x), count=c) if isinstance(x, list) else {**ing(x), "count": c} for x, c in r["i"]]
    return {"type": "sithcompanion:world", "how": r["way"], "ingredients": parts, "result": o, **({"animal": r["animal"]} if r["animal"] else {})}


def load(root):
    f = Families(json.loads((root / "data/items.json").read_text()), json.loads((root.parent / "out/recipe_dump.json").read_text()))
    return f.make(), f.missing


if __name__ == "__main__":
    from pathlib import Path
    rs, missing = load(Path(__file__).parent)
    print(len(rs), Counter(r["way"] for r in rs))
    for k, v in Counter(r["rule"] for r in rs).most_common():
        print(f"{v:5} {k}")
    for w, o, l in missing:
        if w in ("clash", "lightning", "void", "anvil", "piston", "feed"):
            print(w, o, l)

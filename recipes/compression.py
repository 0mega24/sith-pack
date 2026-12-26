"""Recipes that every compressed item gets by rule. The chains are in the companion mod's compression.json."""
import json
from pathlib import Path

CHAINS = json.loads((Path(__file__).parent.parent / "mods/companion/src/main/resources/compression.json").read_text())
# singularities of Extended Crafting whose name is not the name of the item
SINGULARITY = {"glowstone_dust": "glowstone", "aluminium_ingot": "aluminum", "glass_bottle": "void"}
JOKES = {"cobblestone": 2, "dirt": 2, "rotten_flesh": 1}  # dense items for one of the big singularities
EGGS = dict(rotten_flesh="zombie", bone="skeleton", string="spider", gunpowder="creeper", ender_pearl="enderman", blaze_rod="blaze", slime_ball="slime", leather="cow", feather="chicken")


def item(chain, tier):
    return f"sithcompanion:{chain['id']}_{tier}"


ITEMS = {item(c, t + 1) for c in CHAINS for t in range(len(c["ratios"]))}


def recipes():
    """(rule, id, KubeJS recipe)"""
    for c in CHAINS:
        for t, n in enumerate(c["ratios"], 1):
            src = {"item": item(c, t - 1)} if t > 1 else {"tag": c["tag"]} if "tag" in c else {"item": c["base"]}
            r = {"type": "sithcompanion:press", "ingredient": src, "count": n, "result": {"item": item(c, t)}}
            if t < 3:  # the third step is one way
                r["back"] = {"item": item(c, t - 1) if t > 1 else c["base"]}
            yield "press", f"{c['id']}_{t}", r
        if c["group"] == "ore" or c["id"] in JOKES:
            sid = SINGULARITY.get(c["id"], c["id"].removesuffix("_ingot"))
            yield "singularity", sid, {
                "type": "sithcompanion:world", "how": "void", "ingredients": [{"item": item(c, 2), "count": JOKES.get(c["id"], 1)}, {"item": "ae2:singularity"}],
                "result": {"item": "extendedcrafting:singularity", "count": 1 if c["id"] in JOKES else 2, "nbt": {"Id": f"extendedcrafting:{sid}"}}}
        if len(c["ratios"]) == 3:
            yield "endless", c["id"], {
                "type": "minecraft:crafting_shaped", "pattern": [" M ", "KCK", " M "],
                "key": {"M": {"item": "megacells:cell_component_1m"}, "K": {"item": "kubejs:lord_circuit"}, "C": {"item": item(c, 3)}},
                "result": {"item": "expatternprovider:infinity_cell", "nbt": {"record": {"#c": "ae2:i", "id": c["base"]}}}}
        if c["group"] == "farm":
            yield "fuel", c["id"], {"type": "mekanism:enriching", "input": {"amount": 1, "ingredient": {"item": item(c, 1)}}, "output": {"item": "mekanism:bio_fuel", "count": 64}}
        if c["id"] in EGGS:
            yield "egg", EGGS[c["id"]], {
                "type": "sithcompanion:world", "how": "lightning", "ingredients": [{"item": item(c, 1), "count": 4}, {"item": "minecraft:egg"}],
                "result": {"item": f"minecraft:{EGGS[c['id']]}_spawn_egg"}}
    for g in ("stone", "farm", "mob"):
        nine = [{"item": item(c, 2)} for c in CHAINS if c["group"] == g]
        assert len(nine) == 9, g
        yield "ultimate", g, {"type": "minecraft:crafting_shapeless", "ingredients": nine, "result": {"item": "extendedcrafting:ultimate_singularity"}}

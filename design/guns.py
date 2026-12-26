#!/usr/bin/env python3
"""TACZ guns through other mods. Rules, not a list: every gun smith recipe is rewritten from its original.

`guns.py --dump` saves the original recipes from the research client to data/tacz.json.
"""
import json
import re
import sys
from math import ceil
from pathlib import Path

DATA = Path(__file__).parent.parent / "data/tacz.json"
DUMP = Path(__file__).parent.parent / "out/recipe_dump.json"  # from server_scripts/recipe_dump.js in pack/kubejs
IRON, COPPER, POWDER = "forge:ingots/iron", "forge:ingots/copper", "forge:gunpowder"
STARTER = 30  # iron; a gun at or below this keeps its vanilla recipe
CLASSES = {  # class: (part, mod that makes it, guns). Every gun not named is a rifle
    "pistol": ("botania:manasteel_ingot", "cz75 rhino357 taurus500 taurus943 m9a4 hk_mk23 m1911 deagle deagle_golden b93r glock_17 timeless50 p320"),
    "smg": ("powah:dielectric_paste", "uzi p90 tec_9 ump45 hk_mp5a5 vector45 hk_mp7a1"),
    "shotgun": ("evilcraft:dark_gem", "db_short db_long m870 m1014 m1897 spas_12 aa12"),
    "sniper": ("ae2:charged_certus_quartz_crystal", "ai_awp m95 m107 hm50b mrad m700 kar98 spr15hb svd scar_mk20 mk14 springfield1873"),
    "machine gun": ("bloodmagic:reinforcedslate", "rpk pkm m249 fn_evolys minigun"),
    "launcher": ("ars_nouveau:fire_essence", "rpg7 m320"),
    "rifle": ("mekanism:alloy_infused", ""),
}
TIERS = [  # iron up to, steel for each iron, extra parts
    (60, 1 / 2, []),
    (120, 1 / 3, [("gtceu:aluminium_ingot", 8), ("mekanism:alloy_reinforced", 2)]),
    (10**9, 1 / 5, [("gtceu:titanium_ingot", 12), ("mekanism:alloy_atomic", 2), ("powah:crystal_niotic", 2)]),
]


def key(m):
    return next(iter(m["item"].values()))


def rewrite(rid, r):
    """(what kind of change, new recipe json) or None when the original stays."""
    kind, name = r["result"]["type"], r["result"].get("id", "").split(":")[-1]
    mats = [dict(m) for m in r["materials"]]
    iron = sum(m.get("count", 1) for m in mats if key(m) == IRON)
    rest = [m for m in mats if key(m) != IRON]
    tag = lambda t, n: {"item": {"tag": t}, "count": n}
    item = lambda i, n: {"item": {"item": i}, "count": n}
    if kind == "gun" and iron > STARTER:
        cls = next((c for c, (_, g) in CLASSES.items() if name in g.split()), "rifle")
        tier = next(n for n, t in enumerate(TIERS) if iron <= t[0])
        _, share, extra = TIERS[tier]
        new = [tag("forge:ingots/steel", ceil(iron * share)), item(CLASSES[cls][0], 2 + 2 * tier), *(item(*e) for e in extra), *rest]
        return cls, {**r, "materials": new}
    if kind == "attachment" and iron:
        if re.search("scope|sight", name):
            return "optic", {**r, "materials": [tag(IRON, ceil(iron / 2)), item("ae2:certus_quartz_crystal", 2), *rest]}
        if re.search("mag_[23]$", name):
            return "magazine", {**r, "materials": [tag("forge:ingots/steel", ceil(iron / 3)), item("gtceu:rubber_plate", 2), *rest]}
    return None


def ammo(recipes):
    """Assembler alternates: the same rounds for half the metal, told apart by the circuit number."""
    n = 0
    for rid, r in sorted(recipes.items()):
        if r["result"]["type"] != "ammo":
            continue
        n += 1
        ins = [(m["item"], ceil(m.get("count", 1) / 2)) for m in r["materials"]]
        yield n, r["result"]["id"], r["result"].get("count", 1), ins


def script():
    recipes = json.loads(DATA.read_text())
    js, shown = [], []
    for rid, r in sorted(recipes.items()):
        if new := rewrite(rid, r):
            js.append(f"  event.remove({{ id: '{rid}' }})")
            js.append(f"  event.custom({json.dumps(new[1])}).id('{rid}')")
            shown.append(dict(id=rid, cls=new[0], old=[(key(m), m.get("count", 1)) for m in r["materials"]],
                              new=[(key(m), m.get("count", 1)) for m in new[1]["materials"]]))
    for n, i, count, ins in ammo(recipes):
        stacks = ", ".join(f"'{c}x {'#' + v['tag'] if 'tag' in v else v['item']}'" for v, c in ins)
        js.append(f"  event.recipes.gtceu.assembler('kubejs:cross/ammo_{i.split(':')[1]}').itemInputs({stacks}).circuit({n})"
                  f".itemOutputs(Item.of('tacz:ammo', {count}, {{ AmmoId: '{i}' }})).duration(100).EUt(30)")
        shown.append(dict(id=i, cls="ammo", old=[], new=[(next(iter(v.values())), c) for v, c in ins]))
    return js, shown


if __name__ == "__main__":
    if "--dump" in sys.argv:
        out = {}
        for r in json.loads(DUMP.read_text())["recipes"]:
            if r["type"] == "tacz:gun_smith_table_crafting":
                j = r["json"]
                out[r["id"]] = json.loads(j) if isinstance(j, str) else j
        DATA.write_text(json.dumps(out, indent=0, sort_keys=True))
        print(len(out), "recipes saved")
    else:
        from collections import Counter
        js, shown = script()
        print(Counter(s["cls"] for s in shown))
        for s in shown:
            print(s["cls"], s["id"], s["old"], "->", s["new"])

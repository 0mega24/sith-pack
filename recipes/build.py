#!/usr/bin/env python3
"""Check the design data and write it out: design.json for the page, recipes.js for KubeJS.

Usage: build.py OUT_DIR. Every item id must exist in data/items.json or be one of the new items.
"""
import json
import re
import sys
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import compression
import families
import guns

HERE = Path(__file__).parent
NAMES = json.loads((HERE / "data/items.json").read_text())  # id: name, dumped from the running game
IDS = set(NAMES)
LANG = json.loads((HERE.parent / "mods/companion/src/main/resources/assets/sithcompanion/lang/en_us.json").read_text())
MOD = {":".join(k.split(".")[1:]) for k in LANG if k.startswith(("item.", "block."))}
MIN_QUESTS = 24  # on every page
EUT = dict(lv=30, mv=120, hv=480, ev=1920, iv=7680, luv=30720, uv=491520)
GOAL_DIR = HERE.parent / "pack/kubejs"


def expand(line):
    """One line for each entry of its {a,b,c} lists, all lists in step."""
    lists = [m.split(",") for m in re.findall(r"\{([^}]*)\}", line)]
    if not lists:
        return [line]
    sizes = {len(x) for x in lists}
    if len(sizes) != 1:
        sys.exit(f"lists differ in length {sizes}: {line[:140]}")
    out = []
    for vals in zip(*lists):
        it = iter(vals)
        out.append(re.sub(r"\{[^}]*\}", lambda m: next(it), line))
    return out


def rows(name):
    for line in (HERE / name).read_text().splitlines():
        if line and not line.startswith("#"):
            yield from (x.split("|") for x in expand(line))


def quests(known):
    """Quest pages, one file each, and what is wrong with them."""
    pages, bad = {}, []
    for f in sorted((HERE / "quests").glob("*.txt")):
        qs = [dict(zip("key at after title text task reward".split(), l.split("|"))) for l in f.read_text().splitlines() if l and l[0] != "#"]
        keys = [q["key"] for q in qs]
        if len(qs) < MIN_QUESTS:
            bad.append(f"{f.stem}: {len(qs)} quests")
        for what in ("key", "at", "title"):
            bad += [f"{f.stem}: {what} {v} twice" for v, n in Counter(q[what] for q in qs).items() if n > 1]
        for q in qs:
            bad += [f"{f.stem} {q['key']}: no quest {d}" for d in q["after"].split() if d not in keys]
            bad += [f"{f.stem} {q['key']}: no item {i}" for i in (stack(q["task"])[0], stack(q["reward"])[0]) if i != "check" and i not in known]
        pages[f.stem] = qs
    return pages, bad


def stack(s):
    i, _, n = s.partition("*")
    return i, int(n or 1)


def ing(i):
    return {"item": i}


def flat(ins):
    return [ing(i) for i, n in ins for _ in range(n)]


def res(i, n=1):
    return {"item": i, "count": n} if n > 1 else {"item": i}


def gt(kind, tier, ins, out):
    sized = lambda i, n: {"content": {"type": "gtceu:sized", "count": n, "ingredient": ing(i)}}
    r = {"type": f"gtceu:{kind}", "duration": 200, "category": f"gtceu:{kind}", "tickInputs": {"eu": [{"content": EUT[tier]}]},
         "inputs": {"item": [sized(*s) for s in ins]}, "outputs": {"item": [sized(*out)]}}
    if kind == "circuit_assembler":
        r["inputs"]["fluid"] = [{"content": {"amount": 144, "value": [{"tag": "forge:tin"}]}}]
    return r


def grid(a, ins, out):
    key, pat = {}, ""
    for i, _ in ins:
        if i == "-":
            pat += " "
            continue
        pat += next((k for k, v in key.items() if v["item"] == i), None) or key.setdefault(c := "ABCDEFGHI"[len(key)], ing(i)) and c
    return {"type": "minecraft:crafting_shaped", "pattern": [pat[:3], pat[3:6], pat[6:]], "key": key, "result": res(*out)}


def one(ins):
    assert len(ins) == 1 and ins[0][1] == 1, "takes one input item"
    return ing(ins[0][0])


def world(how, i, o):
    """AE2 changes items on the ground: one item of each entry is used up."""
    where = {"type": "explosion"} if how == "explosion" else {"type": "fluid", "tag": how}
    return {"type": "ae2:transform", "circumstance": where, "ingredients": flat(i), "result": res(*o)}


MACHINES = {
    "grid": ("Crafting table", grid),
    "shapeless": ("Crafting table, any order", lambda a, i, o: {"type": "minecraft:crafting_shapeless", "ingredients": flat(i), "result": res(*o)}),
    "asm": ("GregTech Assembler", lambda a, i, o: gt("assembler", a[0], i, o)),
    "autoclave": ("GregTech Autoclave", lambda a, i, o: gt("autoclave", a[0], i, o)),
    "circ": ("GregTech Circuit Assembler", lambda a, i, o: gt("circuit_assembler", a[0], i, o)),
    "mana": ("Botania Mana Pool", lambda a, i, o: {"type": "botania:mana_infusion", "input": one(i), "mana": int(a[0]), "output": res(*o)}),
    "runic": ("Botania Runic Altar", lambda a, i, o: {"type": "botania:runic_altar", "ingredients": flat(i), "mana": int(a[0]), "output": res(*o)}),
    "elven": ("Botania Elven Trade", lambda a, i, o: {"type": "botania:elven_trade", "ingredients": flat(i), "output": [res(*o)]}),
    "apparatus": ("Ars Enchanting Apparatus", lambda a, i, o: {"type": "ars_nouveau:enchanting_apparatus", "keepNbtOfReagent": False, "output": res(*o), "pedestalItems": flat(i[1:]), "reagent": [ing(i[0][0])], "sourceCost": int(a[0])}),
    "imbue": ("Ars Imbuement Chamber", lambda a, i, o: {"type": "ars_nouveau:imbuement", "count": o[1], "input": one(i), "output": o[0], "pedestalItems": [], "source": int(a[0])}),
    "energize": ("Powah Energizing Orb", lambda a, i, o: {"type": "powah:energizing", "ingredients": flat(i), "energy": int(a[0]), "result": res(*o)}),
    "altar": ("Blood Altar", lambda a, i, o: {"type": "bloodmagic:altar", "altarSyphon": int(a[0]), "consumptionRate": 5, "drainRate": 5, "input": one(i), "output": res(*o), "upgradeLevel": int(a[1])}),
    "alchemy": ("Blood Magic Alchemy Table", lambda a, i, o: {"type": "bloodmagic:alchemytable", "input": flat(i), "output": res(*o), "syphon": int(a[0]), "ticks": 100, "upgradeLevel": 1}),
    "blood": ("EvilCraft Blood Infuser", lambda a, i, o: {"type": "evilcraft:blood_infuser", "item": i[0][0], "fluid": {"fluid": "evilcraft:blood", "amount": int(a[0])}, "result": res(*o), "duration": 200, "xp": 1, "tier": 0}),
    "infuse": ("Mekanism Metallurgic Infuser", lambda a, i, o: {"type": "mekanism:metallurgic_infusing", "chemicalInput": {"amount": int(a[1]), "tag": f"mekanism:{a[0]}"}, "itemInput": {"ingredient": one(i)}, "output": res(*o)}),
    "enrich": ("Mekanism Enrichment Chamber", lambda a, i, o: {"type": "mekanism:enriching", "input": {"amount": i[0][1], "ingredient": ing(i[0][0])}, "output": res(*o)}),
    "combine": ("Mekanism Combiner", lambda a, i, o: {"type": "mekanism:combining", "mainInput": {"ingredient": ing(i[0][0])}, "extraInput": {"ingredient": ing(i[1][0])}, "output": res(*o)}),
    "dissolve": ("Industrial Foregoing Dissolution Chamber", lambda a, i, o: {"type": "industrialforegoing:dissolution_chamber", "input": flat(i), "inputFluid": f'{{Amount:{a[2]},FluidName:"{a[0]}:{a[1]}"}}', "output": {"count": o[1], "item": o[0]}, "processingTime": 200}),
    "infusion": ("Mystical Infusion Altar", lambda a, i, o: {"type": "mysticalagriculture:infusion", "input": ing(i[0][0]), "ingredients": flat(i[1:]), "result": res(*o)}),
    "fusion": ("Draconic Fusion Crafting", lambda a, i, o: {"type": "draconicevolution:fusion_crafting", "catalyst": ing(i[0][0]), "ingredients": flat(i[1:]), "result": res(*o), "tier": a[0], "total_energy": int(a[1])}),
    "blast": ("On the floor, next to exploding TNT", lambda a, i, o: world("explosion", i, o)),
    "soak": ("Thrown in water", lambda a, i, o: world("minecraft:water", i, o)),
    "daisy": ("Next to a Pure Daisy", lambda a, i, o: {"type": "botania:pure_daisy", "input": {"type": "block", "block": i[0][0]}, "output": {"name": o[0]}}),
}
LIMIT = dict(blast=9, soak=9, shapeless=9, asm=9, autoclave=2, circ=6, runic=16, apparatus=9, energize=6, alchemy=6, dissolve=8, infusion=9)
SEPARATE = {"asm", "circ", "autoclave"}  # machines whose slots hold stacks


def main():
    out = Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    keep = [dict(zip("item name goal swaps n cheap saves".split(), r)) for r in rows("keepsakes.txt")]
    recs, bad, made, seen = [], [], Counter(), {}
    lines = list(rows("recipes.txt"))
    new = {stack(r[4])[0] for r in lines if r[4].startswith("kubejs:")}
    known = IDS | new | MOD | compression.ITEMS
    for ch, kind, mach, ins, o, why in lines:
        name, *args = mach.split(":")
        ins, o = [stack(s) for s in ins.split()], stack(o)
        for i, _ in [*ins, o]:
            if i != "-" and i not in known:
                bad.append(f"{o[0]}: no item {i}")
        slots = len(ins) if name in SEPARATE else sum(n for _, n in ins)
        if name == "grid" and slots != 9 or slots > LIMIT.get(name, 99):
            bad.append(f"{o[0]}: {slots} slots in {name}")
        recs.append(dict(ch=int(ch), kind=kind, m=MACHINES[name][0], grid=name == "grid", i=ins, o=o, why=why, arg=args,
                         json=MACHINES[name][1](args, ins, o)))
        made[o[0]] += 1
        same = (name, args[0] if name == "fusion" else "", tuple(ins) if name == "grid" else tuple(sorted(ins)))
        if seen.setdefault(same, o[0]) != o[0]:
            bad.append(f"{o[0]}: same inputs as {seen[same]}")
    # a machine takes the first recipe whose inputs are all there, so no recipe may hide inside another
    loose = [(m, dict(i), o) for (m, _, i), o in seen.items() if m in SEPARATE | {"blast", "soak"}]
    for m, a, oa in loose:
        for n, b, ob in loose:
            if m == n and a is not b and all(b.get(i, 0) >= c for i, c in a.items()):
                bad.append(f"{ob} would make {oa} instead ({m})")
    # AE2 counts a dropped stack as one item, so an amount above one would never match
    bad += [f"{o}: more than one {i} on the floor ({m})" for m, a, o in loose if m in ("blast", "soak") for i, c in a.items() if c > 1]
    for k in keep:
        if "kubejs:" + k["item"] not in made:
            bad.append(f"keepsake {k['item']}: no recipe")
    goals = (GOAL_DIR / "silly_goals.py").read_text()
    for k in keep:
        for i in (k["swaps"], k["cheap"]):
            if i and i not in known:
                bad.append(f"{k['item']}: no item {i}")
        if k["swaps"] and k["swaps"] not in goals and k["swaps"] != "hostilenetworks:data_model":
            bad.append(f"{k['item']}: the goal does not use {k['swaps']}")
    if (HERE / "chapters.txt").exists():
        chapters = []
        for line in (HERE / "chapters.txt").read_text().splitlines():
            if line.startswith("## "):
                letter, title, about, icon = [x.strip() for x in line[3:].split("|")]
                chapters.append(dict(letter=letter, title=title, about=about, icon=icon, pages=[]))
                if icon not in known:
                    bad.append(f"{letter}: no item {icon}")
            elif line.strip() and not line.startswith("#"):
                t, _, d = line.partition(" ~ ")
                chapters[-1]["pages"].append([t, d])
        if len(chapters) != 24:
            bad.append(f"{len(chapters)} chapters")
        bad += [f"{c['letter']}: {len(c['pages'])} pages" for c in chapters if len(c["pages"]) < 5]
    else:
        chapters = []
    pages, wrong = quests(known)
    bad += wrong
    print(len(pages), "pages written,", sum(map(len, pages.values())), "quests")
    mods = Counter(len({i.split(":")[0] for i, _ in [*r["i"], r["o"]] if i != "-"} - {"minecraft"}) for r in recs)
    print(len(recs), "recipes,", len({i.split(":")[0] for r in recs for i, _ in [*r["i"], r["o"]] if i != "-"}), "namespaces; mods per recipe", dict(mods))
    print(len(chapters), "chapters,", sum(len(c["pages"]) for c in chapters), "pages")
    if bad:
        sys.exit("\n".join(bad))
    gunjs, gunlist = guns.script()
    print(len(gunlist), "gun, part and ammunition recipes")
    fam, _ = families.load(HERE)
    print(len(fam), "recipes by rule:", dict(Counter(r["way"] for r in fam)))
    comp = list(compression.recipes())
    print(len(comp), "for compressed items:", dict(Counter(rule for rule, _, _ in comp)))
    (out / "design.json").write_text(json.dumps(dict(families=fam, compression=comp, recipes=[{k: v for k, v in r.items() if k != "json"} for r in recs], keep=keep, chapters=chapters, guns=gunlist, quests=pages)))
    used = Counter()
    js = ["// GENERATED by recipes/build.py", "ServerEvents.recipes(event => {"]
    for r in recs:
        base = re.sub(r"[^a-z0-9_]", "_", r["o"][0].split(":")[1])
        used[base] += 1
        rid = f"kubejs:cross/{base}_{used[base]}"
        if r["json"]["type"].startswith("gtceu:"):  # its KubeJS recipes have no id() after custom()
            kind = r["json"]["type"].split(":")[1]
            stacks = lambda ss: ", ".join(f"'{n}x {i}'" for i, n in ss)
            fluid = ".inputFluids('gtceu:tin 144')" if kind == "circuit_assembler" else ".inputFluids('minecraft:water 250')" if kind == "autoclave" else ""
            js.append(f"  event.recipes.gtceu.{kind}('{rid}').itemInputs({stacks(r['i'])}){fluid}"
                      f".itemOutputs({stacks([r['o']])}).duration(200).EUt({EUT[r['arg'][0]]})")
        else:
            js.append(f"  event.custom({json.dumps(r['json'])}).id('{rid}')")
        if r["kind"] == "swap":
            js.insert(2, f"  event.remove({{ output: '{r['o'][0]}' }})")
    for r in fam:
        base = r["way"] + "/" + r["o"][0].split(":")[1]
        used[base] += 1
        js.append(f"  event.custom({json.dumps(families.to_json(r))}).id('kubejs:cross/{base}_{used[base]}')")
    js += [f"  event.custom({json.dumps(r)}).id('kubejs:compression/{rule}/{name}')" for rule, name, r in comp]
    (out / "recipes.js").write_text("\n".join([*js, *gunjs, "})", ""]))
    names = {**{k["item"]: k["name"] for k in keep}}
    items = [f"  event.create('{i.split(':')[1]}').displayName({json.dumps(names.get(i.split(':')[1], i.split(':')[1].replace('_', ' ').title()))})" for i in sorted(new - IDS)]
    (out / "items.js").write_text("\n".join(["// GENERATED by recipes/build.py", "StartupEvents.registry('item', event => {", *items, "})", ""]))


if __name__ == "__main__":
    main()

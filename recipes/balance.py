#!/usr/bin/env python3
"""Find balance problems: loops with gain, wrong chapters, prices, mods and chapters left out, market trades.

Usage: build.py out, then balance.py [--all]. Reads out/design.json, out/recipe_dump.json and quests/. Prints findings
to judge, it changes nothing. A value is in iron ingots: scarce base items have a fixed one, the rest follows from the
cheapest original recipe. Power and time are not counted, mana, blood and source are.
"""
import json
import math
import re
import sys
from collections import Counter, defaultdict
from pathlib import Path

HERE = Path(__file__).parent
ROOT = HERE.parent
sys.path[:0] = [str(HERE), str(ROOT / "pack/kubejs")]
import build
import recipe_cost as rc

VALUE = dict(iron_ingot=1, copper_ingot=.3, coal=.3, redstone=.3, lapis_lazuli=.4, quartz=.4, glowstone_dust=.4, gold_ingot=2.5, diamond=10, emerald=8, amethyst_shard=1, netherite_scrap=30,
             ancient_debris=30, nether_star=250, ender_pearl=3, blaze_rod=3, ghast_tear=10, wither_skeleton_skull=60, shulker_shell=20, totem_of_undying=60, elytra=300, dragon_breath=5,
             echo_shard=40, heart_of_the_sea=60, nautilus_shell=8, prismarine_shard=1, prismarine_crystals=1, experience_bottle=.5, phantom_membrane=4, slime_ball=.7, leather=1,
             gunpowder=.7, honeycomb=1, golden_apple=20, enchanted_golden_apple=250, dragon_egg=2000, chorus_fruit=.5, sculk=.3, obsidian=.5, end_stone=.1, dirt=.02, cobblestone=.02,
             cobbled_deepslate=.02, sand=.03, gravel=.03, netherrack=.02, wheat=.1, potato=.1, carrot=.1, sugar_cane=.1, cactus=.1, bamboo=.05, kelp=.05, pumpkin=.2, melon_slice=.05, oak_log=.1,
             rotten_flesh=.1, bone=.2, string=.2, feather=.2, egg=.1, magma_cream=1)
VALUE = {"minecraft:" + k: v for k, v in VALUE.items()} | {
    "botania:life_essence": 60, "draconicevolution:chaos_shard": 3000, "draconicevolution:dragon_heart": 2500, "draconicevolution:draconium_dust": 5, "evilcraft:dark_gem": 6,
    "ae2:certus_quartz_crystal": 1, "ae2:sky_stone_block": .5, "naturalist:fur": .5, "naturalist:antler": 1, "mysticalagriculture:inferium_essence": .3, "mysticalagriculture:prosperity_shard": .5}
ORES = dict(diamond=10, emerald=8, gold=2.5, platinum=8, palladium=8, naquadah=10, tungsten=4, tungstate=4, scheelite=4, titanium=3, ilmenite=2, bauxite=1.2, rutile=3, draconium=5, uranium=2, iridium=20, osmium=1, sapphire=3, ruby=3)
FARMS = re.compile(r"botanypots:|productivebees:|hostilenetworks:|mysticalagri|mysticalagradditions:|modularbees:|_recycling|industrialforegoing:laser_drill_(ore|fluid)|cookingforblockheads|bloodmagic:meteor|gtceu:ore_|bedrock")
SAYS = re.compile(r"cheap|instead|skip|half|halve|less|free|spare|double|two|three|four|six|twice|triple|bulk|batch|crate|pays|more|bigger|stretch|no |without|nobody|from one|short", re.I)
LIBRARIES = re.compile(r"^(forge|c|curios|cucumber|patchouli|guideme|placebo|titanium|moonlight|zeta|framework|cyclopscore|mcjtylib|sophisticatedcore|ldlib|ftb\w*|jade|emi|jei|gtceu_\w+)$")
COIN = {f"kubejs:{c}_coin": 9**n for n, c in enumerate("bronze silver gold platinum kyber infinity".split())}
JUNK = .15  # a loop that only makes something below this value (sand, flint, dye) is no problem
HOPS = 4  # length of a way back that counts as a loop
TRADES = 3  # recipes between bought items and a paid job
WORK = 4  # a job may pay this many times its material
CHEAP = 1  # a thing of this value is found, not bought


def full_chance(j):
    """The recipe with every output that comes by chance counted as its average."""
    if isinstance(j, list):
        return [full_chance(x) for x in j]
    if not isinstance(j, dict):
        return j
    j = {k: full_chance(v) for k, v in j.items()}
    share = j.get("chance", 1)
    if isinstance(share, (int, float)) and share and share != 1 and share != 10000:
        share = share / 10000 if share > 1 else share
        x = j["content"] if isinstance(j.get("content"), dict) else j
        x["count"] = x.get("count", 1) * share
    return j


def originals():
    dump = json.loads((ROOT / "out/recipe_dump.json").read_text())
    for r in dump["recipes"]:
        j = r["json"]
        while isinstance(j, str):
            j = json.loads(j)
        if j.get("type") == "botania:gog_alternation":
            j = j["base"]
        if j.get("type", "").startswith("cyclic:"):  # its second output and its fluid have names of their own
            if "bonus" in j:
                j["bonus_result"] = dict(j.pop("bonus"), chance=j.get("percent", 100) / 100)
            if "mix" in j:
                j["mix"]["amount"] = j["mix"].pop("count", 1000)
        r["json"] = full_chance(j)
    gone = set(re.findall(r"id: '([^']+)'", (ROOT / "pack/kubejs/server_scripts/no_loops.js").read_text()))
    dump["recipes"] = [r for r in dump["recipes"] if not r["id"].startswith("kubejs:") and r["id"] not in gone]
    return dump


def values(dump, own):
    """Value of an item by the original recipes, farms left out. What only we make has the price of our recipe."""
    rc.STEP = .2
    for i in build.NAMES:
        if re.search(r":raw_.*_block$", i):
            rc.RAW_COST[i] = 9
        for ore, v in ORES.items():
            if re.search(rf"[:_]{ore}(_|$)", i) and re.search(r"ore|raw", i):
                rc.RAW_COST[i] = v * (9 if i.endswith("_block") else 1)
    rc.RAW_COST.update(VALUE)
    kept = [r for r in dump["recipes"] if not FARMS.match(r["id"]) and not FARMS.match(r["type"])
            and not {i for i, _ in rc.parse(r, dump["tags"])[1]} & VALUE.keys()]
    _, makers, first, *_ = rc.solve(dict(recipes=kept, tags=dump["tags"]), str(ROOT / "pack/config"))
    new = {o: math.inf for r in own for o, _ in r[5] if o not in VALUE and o not in makers}
    value = lambda i: new[i] if i in new else first(i)
    for _ in range(12):
        for r in own:
            for o, n in r[5]:
                if o in new and not r[0].startswith("unpress"):
                    new[o] = min(new[o], sum(k * min(map(value, a)) for a, k in r[4]) / n)
    return value


def ours(tags):
    """Every recipe of this pack as (name, chapter or None, kind, why, inputs, outputs), inputs with their choices."""
    d = json.loads((ROOT / "out/design.json").read_text())
    power = {"Botania Mana Pool": "mana", "Botania Runic Altar": "mana", "Blood Altar": "altarSyphon", "Ars Enchanting Apparatus": "sourceCost", "Ars Imbuement Chamber": "sourceCost"}
    for r in d["recipes"]:
        ins = [([i], n) for i, n in r["i"] if i != "-"]
        if r["m"] in power:
            ins.append((["power:" + power[r["m"]]], int(r["arg"][0])))
        yield f"{r['ch']} {r['m']}: {' '.join(f'{i}*{n}' for i, n in Counter({i: sum(n for j, n in r['i'] if j == i) for i, _ in r['i'] if i != '-'}).items())} -> {r['o'][0]}*{r['o'][1]}", r["ch"], r["kind"], r["why"], ins, [tuple(r["o"])], r
    for r in d["families"]:
        if r["way"] == "dance" and r["rule"] == "plants":
            continue  # a farm: plants grow
        ins = [(i if isinstance(i, list) else tags.get(i[1:], []) if i[0] == "#" else [i], n) for i, n in r["i"]]
        yield f"{r['way']} {r['animal']}: {' '.join(f'{i if isinstance(i, str) else i[0]}*{n}' for i, n in r["i"])} -> {r['o'][0]}*{r['o'][1]}", None, r["rule"], r["why"], ins, [tuple(r["o"])], r
    for rule, name, j in d["compression"]:
        back = j.pop("back", None)
        if rule == "press":
            i = j["ingredient"]
            yield f"press {name}", None, rule, "", [(tags[i["tag"]] if "tag" in i else [i["item"]], j["count"])], [(j["result"]["item"], 1)], None
            if back:
                yield f"unpress {name}", None, rule, "", [([j["result"]["item"]], 1)], [(back["item"], j["count"])], None
            continue
        ins, outs = rc.parse(dict(type=j["type"], json=j), tags)
        yield f"{rule} {name}", None, rule, "", ins, outs, None
    # the big machines. Their file is a script, so their recipes are in no dump
    text = (ROOT / "pack/kubejs/server_scripts/machines.js").read_text()
    stack = lambda t: (lambda n, i: (i, int(n or 1)))(*re.fullmatch(r"(?:(\d+)x )?(\S+)", t).groups())
    for m, name, _, _, _, _, items, fluids, out, _, tanks, _ in json.loads(re.search(r"const WORK = (\[.*?\n\])", text, re.S)[1]):
        blood = sum(int(f.split()[0]) for f in fluids if "life_essence" in f)
        ins = [([i], n) for i, n in map(stack, items)] + [([p], n) for p, n in (("power:altarSyphon", blood), ("power:mana", tanks.get("mana", 0)), ("power:source", tanks.get("source", 0))) if n]
        outs = [stack(o) for o in out]
        if outs and items:
            yield f"machine {m} {name}: {' '.join(f'{i[0]}*{n}' for i, n in ins)} -> {outs[0][0]}*{outs[0][1]}", None, "machine", "", ins, outs, None


def loops(own, orig, value):
    """For each of our recipes: is there a way from its output back to an input that leaves a gain?"""
    into = defaultdict(list)  # item: (made from, amount made for one, other costs for one, name)
    for name, ins, outs in [(r[0], r[4], r[5]) for r in own] + orig:
        cost = [n * min(map(value, alts)) for alts, n in ins]
        total = sum(cost)
        if total == math.inf:
            continue
        for (alts, n), mine in zip(ins, cost):
            if n < 1e-9:
                continue
            for o, m in outs:
                for a in alts if len(alts) < 40 else ():
                    if a != o:
                        into[o].append((a, m / n, (total - mine) / n, name))
    found = []
    ways = {}
    for r in own:
        name, ins, outs = r[0], r[4], r[5]
        if name.startswith(("press ", "unpress ")):
            continue  # the same loop shows at the recipe that has the gain
        for target in {a for alts, _ in ins for a in alts}:
            if target.startswith(("power:", "fluid:")) or value(target) < JUNK:
                continue
            paid = sum(n * (value(target) if target in alts else min(map(value, alts))) for alts, n in ins)
            if target not in ways:
                worth, how, edge = {target: value(target)}, {target: []}, {target}
                for _ in range(HOPS):
                    new = {}
                    for x in edge:
                        for a, m, fee, via in into[x]:
                            v = m * worth[x] - fee
                            if v > max(worth.get(a, 0), new.get(a, (0,))[0]) + 1e-9:
                                new[a] = (v, [via, *how[x]])
                    new.pop(target, None)
                    for a, (v, p) in new.items():
                        worth[a], how[a] = v, p
                    edge = set(new)
                ways[target] = worth, how
            worth, how = ways[target]
            for o, m in outs:
                if o in worth and o != target and m * worth[o] > paid * 1.02 + 1e-6:
                    found.append((m * worth[o] / paid if paid else math.inf, name, target, how[o]))
    best = {}
    for f in sorted(found, key=lambda x: -x[0]):
        best.setdefault(f[1], f)
    return list(best.values())


def quests():
    """(chapter number, key, tasks, rewards) of every quest."""
    for f in sorted((ROOT / "quests").glob("[0-9][0-9]-*.txt")):
        for line in f.read_text().splitlines():
            p = [x.strip() for x in line.split("|")]
            if len(p) >= 5 and not line.startswith(("#", "=", "-", "@")):
                yield int(f.name[:2]), p[0], p[3], p[4], f.stem

def stacks(text):
    for x in text.split(" ; "):
        m = re.fullmatch(r"(?:consume:)?([a-z0-9_]+:[a-z0-9_/]+)(?:\*(\d+))?", x.strip().split("|")[0])
        if m:
            yield m[1], int(m[2] or 1)


def homes(own):
    """The first chapter that asks for an item, and the chapter where most items of a mod are asked for."""
    item, mod = {}, defaultdict(Counter)
    for ch, _, tasks, _, _ in quests():
        for i, _ in stacks(tasks):
            if ch <= 24:
                item.setdefault(i, ch)
                mod[i.split(":")[0]][ch] += 1
    mod = {m: c.most_common(1)[0][0] for m, c in mod.items()} | dict(minecraft=1, kubejs=1, sithcompanion=1)
    for r in own:
        if r[2] in ("new", "keep"):
            item[r[5][0][0]] = min(r[1], item.get(r[5][0][0], 99))
    return lambda i: item.get(i, mod.get(i.split(":")[0], 1))


MACHINE = {"GregTech": 11, "Botania": 13, "Ars": 14, "Powah": 10, "Blood": 15, "EvilCraft": 15, "Mekanism": 12, "Industrial": 20, "Mystical": 16, "Draconic": 22}


def market(own, orig, value):
    """Trades with a gain, and what a surprise box pays back in coins."""
    shop, jobs = [], []
    for ch, key, tasks, rewards, _ in quests():
        if ch != 25:
            continue
        paid = [(i, n) for i, n in stacks(tasks) if i in COIN and "consume:" in tasks]
        got = [(i, n) for i, n in stacks(rewards)]
        if paid and got:
            shop.append((key, paid, got))
        elif "consume:" in tasks and any(i in COIN for i, _ in got):
            jobs.append((key, list(stacks(tasks)), got))
    b = lambda s: sum(COIN[i] * n for i, n in s)
    price = {}
    for key, paid, got in shop:
        if len(got) == 1:
            i, n = got[0]
            price[i] = min(price.get(i, math.inf), b(paid) / n)
    pay = {}
    for key, want, got in jobs:
        i, n = want[0]
        pay[i] = max(pay.get(i, 0), b(got) / n)
    rates = sorted(price[i] / value(i) for i in price if value(i) not in (0, math.inf))
    rate = rates[len(rates) // 2]
    print(f"   one iron of value is about {rate:.2f} bronze in the shop")
    # cost in bronze of somebody without a base: the shop, and cheap things found outside
    cost = defaultdict(lambda: (math.inf, ()), {i: (p, ("buy",)) for i, p in price.items()})
    for i, v in VALUE.items():
        if v <= CHEAP and v * rate < cost[i][0]:
            cost[i] = v * rate, ("find",)
    makes = [(r[0], r[4], r[5]) for r in own if r[1] or r[2] not in ("press",)] + orig
    makes = [r for r in makes if not any(a[0].startswith(("fluid:", "chem:")) for a, _ in r[1])]
    for _ in range(TRADES):
        new = {}
        for name, ins, outs in makes:
            total = sum(n * min(cost[a][0] for a in alts) for alts, n in ins)
            for o, m in outs:
                if total / m < min(cost[o][0], new.get(o, (math.inf,))[0]) - 1e-9:
                    via = [min(alts, key=lambda a: cost[a][0]) for alts, _ in ins]
                    new[o] = total / m, (name, *(x for a in via for x in cost[a][1] if x not in ("buy", "find")))
        cost.update(new)
    trades = [(pay[i] / c, i, c, pay[i], w) for i in pay for c, w in [cost[i]] if pay[i] > c * WORK]
    boxes = []
    tables = dict(x.split(" | ", 1) for x in (ROOT / "quests/tables.txt").read_text().splitlines() if x.startswith("market:"))
    for ch, key, tasks, rewards, _ in quests():
        m = re.fullmatch(r"random:(market:\w+)", rewards)
        if ch == 25 and m:
            rows = re.findall(r"(\S+?)(?:\*(\d+))? @(\d+)", tables[m[1]])
            total = sum(int(w) for _, _, w in rows)
            back = sum((COIN[i] if i in COIN else pay.get(i, 0)) * int(n or 1) * int(w) for i, n, w in rows) / total
            boxes.append((back / b(stacks(tasks)), key))
    return sorted(trades, reverse=True), boxes


def main():
    show = 10**6 if "--all" in sys.argv else 40
    dump = originals()
    own = list(ours(dump["tags"]))
    value = values(dump, own)
    orig = []
    for r in dump["recipes"]:
        ins, outs = rc.parse(r, dump["tags"])
        if ins and outs and not FARMS.match(r["type"]):
            orig.append((r["id"], ins, outs))
    written = [r for r in own if r[1]]
    print(len(orig), "original and", len(own), "own recipes")

    def section(title, rows):
        print(f"\n== {title}: {len(rows)}")
        for x in rows[:show]:
            print("  ", x)

    reasons = [line.split("|")[0] for line in (ROOT / "recipes/loops.txt").read_text().splitlines() if line and line[0] != "#"]
    found = loops(own, orig, value)
    bare = [f for f in found if not any(r in f[1] for r in reasons)]
    section("(a) loops with gain and without a reason in loops.txt", [f"x{g:.2f} {n}\n        back to {t} by {' > '.join(p)}" for g, n, t, p in bare])
    print("   and with a reason:", len(found) - len(bare))
    if old := [r for r in reasons if not any(r in f[1] for f in found)]:
        print("   reasons without a loop:", old)

    home = homes(own)
    late = []
    for name, ch, kind, _, ins, outs, r in written:
        need = max([home(min(a, key=home)) for a, _ in ins if not a[0].startswith("power:")] + [next((c for k, c in MACHINE.items() if r["m"].startswith(k)), 1)])
        if need > ch:
            who = [a[0] for a, _ in ins if home(a[0]) > ch]
            late.append((need - ch, kind, name, need, who))
    late.sort(key=lambda x: (x[1] != "keep", x[1] != "new", -x[0]))
    section("(b) inputs of a later chapter, no other way to make it", [f"{k:5} +{g} needs {n}: {name}   {' '.join(dict.fromkeys(w))}" for g, k, name, n, w in late if k in ("keep", "new", "made")])
    print("   and extra ways that open later than their chapter:", sum(x[1] in ("short", "bulk") for x in late))

    cheap = []
    for name, ch, kind, why, ins, outs, r in own:
        o, n = outs[0]
        was, now = value(o) * n, sum(k * min(map(value, a)) for a, k in ins)
        if ch and was < math.inf and o not in (x for a, _ in ins for x in a) and o in build.NAMES and now * 4 < was - 8 and not SAYS.search(why):
            cheap.append((was / max(now, .01), f"{now:.1f} for {was:.1f}: {name} | {why}"))
    section("(c) less than a quarter of the original, and the line does not say so", [f"x{g:.0f} {t}" for g, t in sorted(cheap, reverse=True)])

    used = Counter(i.split(":")[0] for r in own for i in {*(a for alts, _ in r[4] if len(alts) == 1 for a in alts), *(o for o, _ in r[5])})
    used += Counter(re.findall(r"([a-z0-9_]+):[a-z0-9_/]+", (ROOT / "pack/kubejs/server_scripts/silly_recipes.js").read_text() + json.dumps(json.loads((ROOT / "out/design.json").read_text())["guns"])))
    size = Counter(i.split(":")[0] for i in build.NAMES)
    section("(d) mods with items and in no recipe of ours", [f"{m} ({n} items)" for m, n in size.most_common() if not used[m] and not LIBRARIES.match(m)])

    per = Counter(r[1] for r in written)
    keeps = {r[1]: r[5][0][0] for r in written if r[2] == "keep"}
    goal = defaultdict(int)
    for ch, _, tasks, _, _ in quests():
        goal[ch] += any(i == keeps.get(ch) for i, _ in stacks(tasks))
    print("\n== (e) recipes by chapter:", " ".join(f"{c}:{per[c]}" for c in range(1, 25)))
    for c in range(1, 25):
        if per[c] < 8 or c not in keeps or not goal[c]:
            print(f"   chapter {c}: {per[c]} recipes, keepsake {keeps.get(c)}, asked for in its own chapter: {bool(goal[c])}")

    trades, boxes = market(own, orig, value)
    section("(f) a paid job that costs less when everything is bought", [f"x{g:.1f} {i}: pays {p:.2f} bronze, costs {c:.2f}: {' < '.join(w)}" for g, i, c, p, w in trades])
    section("(f) coins back from a surprise box", [f"{k} {s:.0%}{'  TOO MUCH' if s > .9 else ''}" for s, k in boxes])


def test():
    """A loop of one own and one original recipe is found, a fair pair is not."""
    value = lambda i: dict(a=1, b=4, x=100)[i]
    fair = ("fair", 1, "", "", [(["a"], 4)], [("b", 1)], None)
    gain = ("gain", 1, "", "", [(["a"], 3)], [("b", 1)], None)
    paid = ("paid", 1, "", "", [(["a"], 3), (["x"], 1)], [("b", 1)], None)
    back = [("back", [(["b"], 1)], [("a", 4)])]
    assert [f[1] for f in loops([fair, gain, paid], back, value)] == ["gain"]
    assert full_chance({"chance": 5000, "content": {"count": 2}})["content"]["count"] == 1


if __name__ == "__main__":
    test()
    main()

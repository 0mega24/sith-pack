#!/usr/bin/env python3
"""Rank item cost from kubejs/exported/recipe_dump.json (written by server_scripts/recipe_dump.js).

Cost of an item = cheapest recipe: (sum of input cost * count + STEP) / output count.
Items no recipe makes are raw (cost 1, or RAW_COST). Fluids count per 1000 mB.
Usage: recipe_cost.py <dump.json> [--extra more.json] [--json out.json] [item ...]
  no items: top list per mod. --extra: more recipes in dump format. --json: write the full
  craft plan (steps in order, whole crafts, base materials) of the first item to a file.
"""
import glob
import json
import math
import os
import re
import sys
from collections import defaultdict

STEP = 1.0  # one crafting or machine operation
TOP = int(os.environ.get('TOP', 8))  # items per mod in the ranking

# Raw items that are much harder to get than one block of dirt.
RAW_COST = {
    'minecraft:nether_star': 200, 'minecraft:dragon_egg': 2000, 'minecraft:dragon_breath': 20,
    'minecraft:elytra': 300, 'minecraft:totem_of_undying': 50, 'minecraft:echo_shard': 30,
    'minecraft:heart_of_the_sea': 50, 'minecraft:netherite_upgrade_smithing_template': 40,
    'botania:life_essence': 20,  # Gaia Guardian drop
    # Magic energy per unit; a full Botania mana pool (1M) costs 100.
    'power:mana': 1 / 10000, 'power:altarSyphon': 1 / 1000, 'power:sourceCost': 1 / 1000,
}

# Top-level recipe numbers that are a magic energy cost.
POWER_KEYS = ('mana', 'altarSyphon', 'sourceCost')

# Keys that never hold recipe items.
SKIP_KEYS = {'conditions', 'category', 'group', 'pattern', 'type', 'show_notification',
             'neoforge:conditions', 'forge:conditions', 'tier', 'duration', 'energy', 'EUt',
             'seed', 'soil', 'display'}  # Botany Pots keep the seed and soil
OUT_RE = re.compile(r'(result|output|product|byproduct)', re.I)

# Mekanism chemicals and infusion. Units cancel between maker and user, so any scale works.
CHEM_KEYS = ('gas', 'chemical', 'infuse_type', 'slurry', 'pigment')

# Recipe types whose output is implied by the type, not written in the JSON.
IMPLICIT_OUT = {
    'avaritia:infinity_catalyst': 'avaritia:infinity_catalyst',
}


SING_RE = re.compile(r'Id\W*:\W*"?([a-z0-9_.-]+:[a-z0-9_/.-]+)')


def sing_id(item, nbt):
    """Extended Crafting singularities differ only by NBT Id; give each its own name."""
    if item == 'tacz:modern_kinetic_gun' and nbt is not None:  # gun recipes output the GunId
        m = re.search(r'GunId\W*:\W*"?([a-z0-9_.-]+:[a-z0-9_/.-]+)', nbt if isinstance(nbt, str) else json.dumps(nbt))
        if m:
            return m.group(1)
    if item == 'extendedcrafting:singularity' and nbt is not None:
        m = SING_RE.search(nbt if isinstance(nbt, str) else json.dumps(nbt))
        if m:
            return f'{item}{{{m.group(1).split(":")[1]}}}'
    return item


def singularity_recipes(tags, config_dir):
    """Compressor and Ultimate Singularity recipes are made in code, so build them from config."""
    default = 10000
    toml = os.path.join(config_dir, 'extendedcrafting-common.toml')
    if os.path.exists(toml):
        m = re.search(r'defaultMaterialsRequired\s*=\s*(\d+)', open(toml).read())
        default = int(m.group(1)) if m else default
    out, ultimate = [], []
    for f in sorted(glob.glob(os.path.join(config_dir, 'extendedcrafting', 'singularities', '*.json'))):
        d = json.load(open(f))
        if d.get('enabled') is False:
            continue
        sid = f'extendedcrafting:singularity{{{os.path.basename(f)[:-5]}}}'
        ing = d['ingredient']
        alts = [ing['item']] if 'item' in ing else tags.get(ing.get('tag'), [])
        if not alts:
            continue
        out.append(('ec:' + sid, 'extendedcrafting:compressor', [(alts, d.get('materialCount', default))], [(sid, 1)]))
        if d.get('inUltimateSingularity', True):
            ultimate.append(([sid], 1))
    out.append(('ec:ultimate', 'extendedcrafting:ultimate_singularity', ultimate,
                [('extendedcrafting:ultimate_singularity', 1)]))
    return out


def walk(el, tags, mult, out, side, acc):
    """Collect (item, count) leaves into acc[side]; side flips to 'out' under output keys."""
    if isinstance(el, list):
        for x in el:
            walk(x, tags, mult, out, side, acc)
        return
    if not isinstance(el, dict):
        return
    if side == 'in' and el.get('chance') == 0:  # GT non-consumed input (mold, circuit, lens)
        return
    count = el.get('count', el.get('amount', el.get('Count', 1)))
    if not isinstance(count, (int, float)):
        count = 1
    for ck in CHEM_KEYS:
        if isinstance(el.get(ck), str):
            acc[side].append((['chem:' + el[ck]], mult * count / 1000.0))
            return
    if 'fluid' in el and isinstance(el['fluid'], str):
        acc[side].append((['fluid:' + el['fluid']], mult * count / 1000.0))
        return
    if 'item' in el and isinstance(el['item'], str):
        acc[side].append(([sing_id(el['item'], el.get('nbt'))], mult * count))
        return
    if 'id' in el and isinstance(el['id'], str) and side == 'out':
        acc[side].append(([el['id']], mult * count))
        return
    if 'tag' in el and isinstance(el['tag'], str):
        items = tags.get(el['tag'])
        if items:
            acc[side].append((items, mult * count))
        elif 'amount' in el:  # a fluid or chemical tag; assume it holds the same-named fluid/chemical
            acc[side].append((['fluid:' + el['tag'], 'chem:' + el['tag']], mult * count / 1000.0))
        return
    inner_mult = mult * count if ('count' in el or 'amount' in el) else mult
    for k, v in el.items():
        if k in SKIP_KEYS:
            continue
        walk(v, tags, inner_mult, out, 'out' if OUT_RE.search(k) else side, acc)


def parse(rec, tags):
    j = rec['json']
    if isinstance(j, str):
        j = json.loads(j)
    if str(j.get('category', '')).endswith('_recycling'):  # GT recycling: not a way to make things
        return [], []
    acc = {'in': [], 'out': []}
    if isinstance(j.get('pattern'), list) and isinstance(j.get('key'), dict):
        chars = defaultdict(int)
        for row in j['pattern']:
            for c in row:
                if c != ' ':
                    chars[c] += 1
        for c, n in chars.items():
            if c in j['key']:
                walk(j['key'][c], tags, n, None, 'in', acc)
        rest = {k: v for k, v in j.items() if k not in ('key', 'pattern')}
        walk(rest, tags, 1, None, 'in', acc)
    elif isinstance(j.get('inputCount'), (int, float)):  # compressors: the count is for the input only
        walk(j.get('ingredient'), tags, j['inputCount'], None, 'in', acc)
        walk({k: v for k, v in j.items() if k != 'ingredient'}, tags, 1, None, 'in', acc)
    else:
        walk(j, tags, 1, None, 'in', acc)
    for k in POWER_KEYS:
        if isinstance(j.get(k), (int, float)) and j[k] > 0:
            acc['in'].append((['power:' + k], j[k]))
    outs = [(i[0], n) for i, n in acc['out'] if len(i) == 1 and n > 0]
    if not outs and rec['type'] in IMPLICIT_OUT:
        outs = [(IMPLICIT_OUT[rec['type']], 1)]
    ins = [(i, n) for i, n in acc['in'] if n > 0]
    return ins, outs


def source_loops(stuck, makers, recipes, c):
    """Stuck items in recipe loops that depend on no other stuck item (Tarjan SCC)."""
    edges = {}
    for i in stuck:
        deps = set()
        for idx, _ in makers[i]:
            for alts, _ in recipes[idx][2]:
                if min(c(a) for a in alts) == math.inf:
                    deps.update(a for a in alts if a in stuck)
        edges[i] = deps
    index, low, onstack, stack, comp = {}, {}, set(), [], {}
    counter = [0]

    def visit(v):
        index[v] = low[v] = counter[0]
        counter[0] += 1
        stack.append(v)
        onstack.add(v)
        for w in edges[v]:
            if w not in index:
                visit(w)
                low[v] = min(low[v], low[w])
            elif w in onstack:
                low[v] = min(low[v], index[w])
        if low[v] == index[v]:
            members = []
            while True:
                w = stack.pop()
                onstack.discard(w)
                members.append(w)
                if w == v:
                    break
            for w in members:
                comp[w] = v
    for v in edges:
        if v not in index:
            visit(v)
    leaky = {comp[v] for v in edges if any(comp[w] != comp[v] for w in edges[v])}
    return {v for v in edges if comp[v] not in leaky}


def write_plan(target, path, recipes, best, c, loop_only, makers):
    """Write the craft plan of one item: every step in craft order and the base materials."""
    def pick(alts):
        return min(alts, key=c)

    order, state = [], {}

    def visit(item):  # post-order over chosen recipes; a loop back is treated as a base material
        if state.get(item) or item not in best:
            return
        state[item] = 'open'
        for alts, _ in recipes[best[item]][2]:
            a = pick(alts)
            if state.get(a) != 'open':
                visit(a)
        state[item] = 'done'
        order.append(item)
    visit(target)

    need = defaultdict(float)
    need[target] = 1
    steps, base = [], defaultdict(float)
    crafted = set(order)
    for item in reversed(order):
        rid, rtype, ins, outs = recipes[best[item]]
        per = dict(outs)[item]
        crafts = math.ceil(need[item] / per - 1e-9)
        inputs = []
        for alts, k in ins:
            a = pick(alts)
            total = crafts * k
            inputs.append({'item': a, 'per_craft': round(k, 3), 'total': round(total, 3)})
            if a in crafted:
                need[a] += total
            else:
                base[a] += total
        steps.append({'item': item, 'need': round(need[item], 3), 'crafts': crafts,
                      'makes_per_craft': per, 'cost_each': round(c(item), 1),
                      'recipe': {'id': rid, 'type': rtype}, 'inputs': inputs})

    def kind(i):
        if i.startswith('power:'):
            return 'magic energy'
        if c(i) == math.inf:
            return 'uncraftable' if i in makers else 'no recipe found'
        return 'gathered/farmed/generated' if i in loop_only else 'raw'
    plan = {
        'item': target,
        'total_cost': round(c(target), 1),
        'cost_note': 'raw materials + crafting steps; mana/LP/source counted, energy and time not',
        'steps_in_craft_order': list(reversed(steps)),
        'base_materials': [{'item': i, 'total': round(n, 3), 'kind': kind(i)}
                           for i, n in sorted(base.items(), key=lambda x: -x[1] * min(c(x[0]), 1e12))],
    }
    json.dump(plan, open(path, 'w'), indent=2)
    print(f'{path}: {len(steps)} craft steps, {len(base)} base materials, cost {c(target):,.0f}')


def solve(dump, config_dir):
    """Cheapest recipe of every item: (recipes, makers, cost function, best recipe, gathered items, costs)."""
    tags = dump['tags']
    recipes = []
    makers = defaultdict(list)
    for r in dump['recipes']:
        try:
            ins, outs = parse(r, tags)
        except (AttributeError, TypeError):
            continue
        if not outs or (not ins and r['type'] != 'botanypots:crop'):  # growing costs one step
            continue
        recipes.append((r['id'], r['type'], ins, outs))
    recipes.extend(singularity_recipes(tags, config_dir))
    for idx, (_, _, _, outs) in enumerate(recipes):
        for item, n in outs:
            makers[item].append((idx, n))
    # Fluid/chemical tags are not in the dump: map 'fluid:forge:bronze' to every produced
    # fluid or chemical named '...:bronze', so molten metal is not a free raw material.
    by_path = defaultdict(list)
    for item in makers:
        if item.startswith(('fluid:', 'chem:')):
            by_path[(item.split(':')[0], item.rsplit(':', 1)[1].split('/')[-1])].append(item)
    for rid, rtype, ins, outs in recipes:
        for k, (alts, n) in enumerate(ins):
            if any(a.startswith(('fluid:', 'chem:')) and a not in makers for a in alts):
                made = [a for a in alts if a in makers]
                for a in alts:
                    if a.startswith(('fluid:', 'chem:')) and a not in makers:
                        made += by_path.get((a.split(':')[0], a.rsplit(':', 1)[1].split('/')[-1]), [])
                if made:
                    ins[k] = (made, n)

    cost = {}
    best = {}
    def c(item):
        if item in cost:
            return cost[item]
        return RAW_COST.get(item, 1.0) if item not in makers else math.inf

    loop_only = set()

    def relax():
        for _ in range(60):
            if not relax_once():
                return

    def relax_once():
        changed = False
        for idx, (rid, rtype, ins, outs) in enumerate(recipes):
            total = STEP
            for alts, n in ins:
                total += n * min(c(a) for a in alts)
                if total == math.inf:
                    break
            if total == math.inf:
                continue
            for item, n in outs:
                share = total / n
                if share < c(item) - 1e-9:
                    cost[item] = share
                    best[item] = idx
                    changed = True
        return changed

    # Bellman-Ford style relaxation; recipe loops settle on the cheapest path. Items that are
    # still unreachable only appear in loops (farmed, mob drops, generators): treat them as
    # gathered raw materials, except creative items, which stay uncraftable.
    relax()
    while True:
        stuck = {i for i in makers if c(i) == math.inf and 'creative' not in i}
        sources = source_loops(stuck, makers, recipes, c)
        if not sources:
            break
        for i in sources:
            cost[i] = RAW_COST.get(i, 1.0)
            loop_only.add(i)
        relax()
    return recipes, makers, c, best, loop_only, cost


def main():
    sys.setrecursionlimit(100000)
    args = sys.argv[1:]
    extra, json_out = [], None
    while '--extra' in args:
        i = args.index('--extra')
        extra.append(args[i + 1])
        del args[i:i + 2]
    if '--json' in args:
        i = args.index('--json')
        json_out = args[i + 1]
        del args[i:i + 2]
    dump = json.load(open(args[0]))
    for f in extra:
        more = json.load(open(f))
        dump['recipes'] += more['recipes']
        dump['tags'].update(more.get('tags', {}))
    config_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'config')
    recipes, makers, c, best, loop_only, cost = solve(dump, config_dir)

    def tree(item, depth, seen, lines, n=1.0):
        pad = '  ' * depth
        ci = c(item)
        if item in loop_only and item not in best:
            lines.append(f'{pad}{n:g} x {item}  [loop-only: gathered/farmed/generated]')
            return
        if item not in best:
            tag = ('BLOCKED: an input has no recipe' if item in makers else 'NO RECIPE') \
                if ci == math.inf else 'raw'
            lines.append(f'{pad}{n:g} x {item}  [{tag}]')
            if ci == math.inf and item in makers and depth < 6 and item not in seen:
                idx = makers[item][0][0]  # show why: the inputs of its first recipe that are blocked
                rid, rtype, ins, outs = recipes[idx]
                lines.append(f'{pad}  first recipe: {rtype} ({rid})')
                for alts, k in ins:
                    if min(c(a) for a in alts) == math.inf:
                        tree(alts[0], depth + 1, seen | {item}, lines, k)
            return
        rid, rtype, ins, outs = recipes[best[item]]
        lines.append(f'{pad}{n:g} x {item}  cost {ci:,.0f} each  via {rtype} ({rid})')
        if depth >= 3 or item in seen:
            return
        for alts, k in sorted(ins, key=lambda x: -x[1] * min(c(a) for a in x[0])):
            a = min(alts, key=c)
            tree(a, depth + 1, seen | {item}, lines, k)

    def raw(item, n, seen, totals):
        """Expand the cheapest path down to raw materials; a loop back counts as raw."""
        if item not in best or item in seen:
            totals[item] += n
            return
        rid, rtype, ins, outs = recipes[best[item]]
        out_n = dict(outs)[item]
        for alts, k in ins:
            raw(min(alts, key=c), n * k / out_n, seen | {item}, totals)

    targets = args[1:]
    if targets and json_out:
        write_plan(targets[0], json_out, recipes, best, c, loop_only, makers)
        return
    if targets:
        for t in targets:
            lines = []
            tree(t, 0, set(), lines)
            totals = defaultdict(float)
            raw(t, 1.0, set(), totals)
            lines.append('  base materials:')
            for item, n in sorted(totals.items(), key=lambda x: -x[1] * c(x[0]))[:25]:
                flag = ('  BLOCKED' if item in makers else '  NO RECIPE') if c(item) == math.inf else ''
                lines.append(f'    {n:>14,.1f}  {item}{flag}')
            print('\n'.join(lines) + '\n')
        return
    by_mod = defaultdict(list)
    for item, v in cost.items():
        if v != math.inf and not item.startswith('fluid:'):
            by_mod[item.split(':')[0]].append((v, item))
    print(f'{len(recipes)} recipes parsed, {len(cost)} items costed\n')
    for mod in sorted(by_mod, key=lambda m: -max(by_mod[m])[0]):
        top = sorted(by_mod[mod], reverse=True)[:TOP]
        print(f'## {mod}')
        for v, item in top:
            print(f'  {v:>16,.0f}  {item}')
        print()


if __name__ == '__main__':
    main()

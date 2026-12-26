#!/usr/bin/env python3
"""Which mods the new recipes touch, and which items nothing makes. Usage: audit.py [recipes.txt]"""
import json
import re
import sys
from collections import Counter, defaultdict
from pathlib import Path

import build

HERE = Path(__file__).parent
NAMES = json.loads((HERE.parent / "data/items.json").read_text())
DUMP = Path(__file__).parent.parent / "out/recipe_dump.json"  # from server_scripts/recipe_dump.js in pack/kubejs


def outputs(j):
    """Item ids anywhere under a key that names a result."""
    out, stack = set(), [(j, False)]
    while stack:
        v, on = stack.pop()
        if isinstance(v, dict):
            for k, x in v.items():
                stack.append((x, on or bool(re.search(r"result|output|drops|mainOutput|secondary", k, re.I))))
        elif isinstance(v, list):
            stack += [(x, on) for x in v]
        elif isinstance(v, str) and on and v in NAMES:
            out.add(v)
    return out


def load():
    made = defaultdict(list)
    for r in json.loads(DUMP.read_text())["recipes"]:
        if "cross/" in r["id"]:
            continue
        j = r["json"]
        while isinstance(j, str):
            j = json.loads(j)
        for i in outputs(j):
            made[i].append(r["id"])
    return made


def main():
    made = load()
    mods, none = Counter(), defaultdict(list)
    for i in NAMES:
        ns = i.split(":")[0]
        mods[ns] += 1
        if i not in made:
            none[ns].append(i.split(":")[1])
    txt = "\n".join(l for x in (HERE / "recipes.txt").read_text().splitlines() if not x.startswith("#") for l in build.expand(x))
    used = Counter(re.findall(r"([a-z0-9_]+):[a-z0-9_/]+", txt))
    print("UNTOUCHED", " ".join(f"{m}({n})" for m, n in mods.most_common() if m not in used))
    print("TOUCHED", " ".join(f"{m}({used[m]}/{n})" for m, n in mods.most_common() if m in used))
    for m, n in mods.most_common():
        l = [x for x in none[m] if not re.search(r"spawn_egg|bucket$|_ore$|facade|_head$|flower|sapling|seeds$|essence$", x)]
        if l and m != "minecraft":
            print(f"NORECIPE {m} {len(l)}/{n}:", " ".join(l[:70]))


if __name__ == "__main__":
    main()

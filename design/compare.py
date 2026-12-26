#!/usr/bin/env python3
"""New recipe next to the ones it joins, to judge if it is good. Usage: compare.py [first line of recipes.txt]"""
import json
import re
import sys
from collections import Counter

import audit
import build

raw = {}
for r in json.loads(audit.DUMP.read_text())["recipes"]:
    if "cross/" not in r["id"]:
        j = r["json"]
        while isinstance(j, str):
            j = json.loads(j)
        raw[r["id"]] = j
made = audit.load()


def ins(j):
    """The inputs of any recipe type, as short text."""
    key = {k: v for k, v in j.get("key", {}).items()}
    if key:
        c = Counter("".join(j["pattern"]))
        return " ".join(f"{(find(v) or ['?'])[0]}*{c[k]}" for k, v in key.items())
    skip = {k: v for k, v in j.items() if not re.search("result|output|type|categ", k, re.I)}
    return " ".join(f"{i}*{n}" for i, n in Counter(find(skip)).items())


def find(v):
    if isinstance(v, dict):
        if "count" in v and "ingredient" in v:
            return [f"{x}x{v['count']}" for x in find(v["ingredient"])[:1]]
        return [x for k, y in v.items() for x in find(y)]
    if isinstance(v, list):
        return [x for y in v for x in find(y)]
    return [v.replace("minecraft:", "")] if isinstance(v, str) and ":" in v and "{" not in v else []


for ch, kind, mach, i, o, why in list(build.rows("recipes.txt"))[int((sys.argv[1:] or [0])[0]):]:
    old = made.get(build.stack(o)[0], [])
    flag = "!!MADE-BUT-HAS " if kind == "made" and old else "!!NO-ORIGINAL " if kind == "short" and not old else ""
    print(f"{flag}{o} [{mach}] {i.replace('minecraft:', '')}")
    for r in old[:2]:
        print(f"      was {raw[r].get('type', '').split(':')[-1]}: {ins(raw[r])[:230]}")

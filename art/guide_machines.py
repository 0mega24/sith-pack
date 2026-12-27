#!/usr/bin/env python3
"""The big machines for the in-game helper: plans of Sith Companion in, structures of GuideME out: python3 art/guide_machines.py"""

import json
from pathlib import Path

from guide import OUT, structure

PLANS = Path(__file__).resolve().parent.parent / "mods/companion/src/main/resources/data/sithcompanion/machines"
STEPS = [(1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)]


def machine(plan):
    """The machine with its middle tier. A block that nobody can see stays out: the page opens faster."""
    tier = (plan["tiers"] + 1) // 2
    cells = {(0, 0, 0): f"gtceu:sith_{plan['id']}[facing=north]"}
    for r in plan["roles"]:
        block = r["b"][min(tier, len(r["b"])) - 1] if r["k"] == "part" else r["b"][0]
        if r["k"] == "frame":
            block += f"[look={r['l'][tier - 1]}]"
        for i in range(0, len(r["p"]), 3):
            cells[tuple(r["p"][i : i + 3])] = block
    low = [min(c[i] for c in cells) for i in range(3)]
    seen = {c: b for c, b in cells.items() if any(tuple(map(sum, zip(c, s))) not in cells for s in STEPS)}
    return [(tuple(c[i] - low[i] for i in range(3)), b, "") for c, b in sorted(seen.items())]


if __name__ == "__main__":
    for f in sorted(PLANS.glob("*.json")):
        plan = json.loads(f.read_text())
        if isinstance(plan, dict) and "roles" in plan:
            blocks = machine(plan)
            (OUT / f"machine_{plan['id']}.snbt").write_text(structure(blocks))
            print(plan["id"], len(blocks), "blocks", [max(b[0][i] for b in blocks) + 1 for i in range(3)])

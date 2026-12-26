#!/usr/bin/env python3
"""Write the quest book: quests/*.txt in, FTB Quests files and page art out.

Usage: python3 quests/build.py pack     (needs Pillow)

One file is one chapter, 01-alpha.txt to 24-omega.txt:

    # Alpha | First Steps | kubejs:first_torch | #d9a441      name, title, icon, color
    == First Night | minecraft:white_bed | A house, a bed ...  a page: title, icon, subtitle
    -- The first day                                           a path: each quest needs the one before
    -* Pick your power                                         a choice: all need the first, no lines
    -~ Good to know                                            free: any order
    key | Title | Text | tasks | rewards | options             a quest

A page has no positions: build.py puts each section in a frame and packs the frames. Tasks and rewards are split
with " ; ". A page may end with "side": all its quests are optional.

    tasks     ns:item*N  consume:ns:item*N  check  kill:ns:mob*N  dim:  adv:  structure:  biome:  observe:  xp:N
              stat:ns:stat*N  fluid:ns:fluid*mB. An item may carry {nbt}. "task|ns:item" shows that item as the icon.
    rewards   ns:item*N  xp:N  cmd:/command  choice:TABLE  random:TABLE (tables.txt)
    text      " // " starts a new line
    options   xp=N (levels, and the coins)  shape=gear  size=1.5  icon=ns:item  optional  repeat  one (one need is enough)

Progress hangs on the key: "tree" in alpha is alpha:tree, "start:table" stays start:table on any page. Keep the keys and
the order of tasks and rewards.
"""

import hashlib
import json
import math
import re
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
SHAPES = "circle square diamond rsquare pentagon hexagon octagon heart gear".split()
WIDTH = 21.0  # page width in steps: fits between the pinned chapter list and the edge at 1080p
PITCH_X, PITCH_Y, HEAD, PAD, GAP, BANNER = 1.65, 1.6, 1.15, 0.35, 0.4, 2.4
PX = 56  # art pixels for one step: the size on a 1080p screen at the normal zoom
ICON = 7 / 6  # FTB Quests puts a gap of a sixth between quests, and measures pictures without it


def qid(key):
    h = hashlib.sha1(key.encode()).hexdigest()[:16].upper()
    return "%X" % (int(h[0], 16) & 7) + h[1:]


class Raw(str):
    """Text that goes into the file as it is: item tags and typed numbers."""


def snbt(v, ind=0):
    pad, inner = "\t" * ind, "\t" * (ind + 1)
    if isinstance(v, Raw):
        return str(v)
    if isinstance(v, bool):
        return "true" if v else "false"
    if isinstance(v, float):
        return f"{round(v, 3)}d"
    if isinstance(v, int):
        return str(v)
    if isinstance(v, str):
        return json.dumps(v, ensure_ascii=False)
    if isinstance(v, list):
        return "[\n" + "".join(f"{inner}{snbt(x, ind + 1)}\n" for x in v) + pad + "]" if v else "[ ]"
    return "{\n" + "".join(f"{inner}{k}: {snbt(x, ind + 1)}\n" for k, x in v.items()) + pad + "}"


class Book:
    def __init__(self, known):
        self.known, self.errors, self.tables = known, [], {}

    def item(self, spec):
        iid, brace, tag = spec.partition("{")
        if iid not in self.known:
            self.errors.append(f"no such item: {iid}")
        return {"Count": Raw("1b"), "id": iid} | ({"tag": Raw(brace + tag)} if brace else {})

    def task(self, spec, tid):
        m = re.fullmatch(r"(.*?)(?:\|([a-z0-9_.-]+:.+))?", spec)
        spec, icon = m.groups()
        t = {"id": tid} | self.task_body(spec)
        if not icon and t["type"] == "kill":  # a soul shows the mob
            icon = f'draconicevolution:mob_soul{{EntityName:"{t["entity"]}"}}'
        return t | ({"icon": self.item(icon)} if icon else {})

    def task_body(self, spec):
        if spec == "check":
            return {"type": "checkmark"}
        kind, _, rest = spec.partition(":")
        known = "consume kill observe xp stat fluid dim adv structure biome".split()
        if kind not in known:
            kind, rest = "item", spec
        target, _, n = rest.partition("*") if not rest.endswith("}") else (rest, "", "")
        if kind in ("item", "consume"):
            t = {"type": "item", "item": self.item(target)}
            if n:
                t["count"] = Raw(n + "L")
            return t | ({"consume_items": True} if kind == "consume" else {})
        if kind == "kill":
            return {"type": "kill", "entity": target, "value": Raw(f"{n or 1}L")}
        if kind == "fluid":
            return {"type": "fluid", "fluid": target, "amount": Raw(f"{n or 1000}L")}
        if kind == "stat":
            return {"type": "stat", "stat": target, "value": int(n or 1)}
        if kind == "xp":
            return {"type": "xp", "points": False, "value": Raw(target + "L")}
        if kind == "observe":
            entity = target.startswith("entity:")
            target = target.removeprefix("entity:")
            return {
                "type": "observation",
                "observe_type": (5 if entity else 0) + target.startswith("#"),
                "timer": Raw("0L"),
                "to_observe": target,
            }
        name = {"dim": "dimension", "adv": "advancement"}.get(kind, kind)
        return {"type": name, name: target}

    def reward(self, spec):
        kind, _, rest = spec.partition(":")
        if kind == "xp":
            return {"type": "xp_levels", "xp_levels": int(rest)}
        if kind == "cmd":
            return {"type": "command", "command": rest, "elevate_perms": True}
        if kind in ("choice", "random"):
            if rest not in self.tables:
                self.errors.append(f"no such table: {rest}")
            return {"type": kind, "table_id": Raw(f"{int(qid('table:' + rest), 16)}L")}
        target, _, n = spec.partition("*") if not spec.endswith("}") else (spec, "", "")
        return {"type": "item", "item": self.item(target)} | ({"count": int(n)} if n else {})

    def quest(self, q, side):
        base, o = q["id"], q["opts"]
        xp, repeat = int(o.get("xp", 1)), "repeat" in o
        tasks = [self.task(s, qid(base + (f":task{i + 1}" if i else ":task"))) for i, s in enumerate(q["tasks"])]
        if not tasks:
            self.errors.append(f"{base}: no task")
        rewards = [{"id": qid(base + ":xp")} | self.reward(f"xp:{xp}")] if xp else []
        for i, s in enumerate(q["rewards"]):
            rewards.append({"id": qid(base + (f":item{i + 1}" if i else ":item"))} | self.reward(s))
        if not repeat:
            # the coin rule: bronze = xp, a silver for each 5 and a gold for each 10
            for coin, n in (("bronze", xp), ("silver", xp // 5), ("gold", xp // 10)):
                if n:
                    rewards.append({"id": qid(f"{base}:{coin}")} | self.reward(f"kubejs:{coin}_coin*{n}"))
        out = {"id": qid(base), "title": q["title"], "x": q["x"], "y": q["y"]}
        if q["text"]:
            out["description"] = q["text"].split(" // ")
        if q["deps"]:
            out["dependencies"] = [qid(d) for d in q["deps"]]
        if q["hide"]:
            out["hide_dependency_lines"] = True
        if "one" in o:
            out["dependency_requirement"] = "one_completed"
        shape = o.get("shape") or ("circle" if q["tasks"] == ["check"] else "")
        if shape and shape not in SHAPES:
            self.errors.append(f"{base}: shape {shape}")
        if shape:
            out["shape"] = shape
        if float(o.get("size", 1)) != 1:
            out["size"] = float(o["size"])
        if "icon" in o:
            out["icon"] = self.item(o["icon"])
        if side or "optional" in o:
            out["optional"] = True
        if repeat:
            if not all(t["type"] in ("kill", "xp", "fluid") or t.get("consume_items") for t in tasks):
                self.errors.append(f"{base}: a repeatable quest must take something")
            out["can_repeat"] = True
            for r in rewards:
                r["team_reward"] = True  # one claim for each payment
        return out | {"rewards": rewards, "tasks": tasks}


def read(path):
    chapter, page, section = None, None, None
    for n, line in enumerate(path.read_text().splitlines(), 1):
        part = [p.strip() for p in re.split(r" \|(?= |$)", line)]
        if line.startswith("# "):
            chapter = dict(zip(("name", "title", "icon", "color"), [part[0][2:], *part[1:]])) | {"pages": []}
        elif line.startswith("== "):
            page = {"title": part[0][3:], "icon": part[1], "sub": part[2], "side": part[-1] == "side", "sections": []}
            chapter["pages"].append(page)
        elif line[:3] in ("-- ", "-* ", "-~ "):
            section = {"kind": line[1], "title": line[3:].strip(), "quests": []}
            page["sections"].append(section)
        elif line.strip():
            if len(part) not in (5, 6):
                sys.exit(f"{path.name}:{n}: {len(part)} parts, not 5 or 6: {line[:80]}")
            key, title, text, tasks, rewards, *opts = part
            opts = dict((o.split("=", 1) + [""])[:2] for o in (opts[0].split() if opts else []))
            full = key if ":" in key else f"{chapter['name'].lower()}:{key}"
            split = lambda s: [x.strip() for x in s.split(" ; ") if x.strip()]  # noqa: E731
            section["quests"].append(
                {"id": full, "title": title, "text": text, "tasks": split(tasks), "rewards": split(rewards), "opts": opts}
            )
    return chapter


def need(section, rows):
    cols = math.ceil(len(section["quests"]) / rows)
    return cols, max(cols * PITCH_X + 2 * PAD, len(section["title"]) * 0.31 + 1.2)


def layout(page):
    """Pack the frames into lines of one width, in reading order. Returns the page height."""
    s = page["sections"]
    best = [(0.0, [])] + [(math.inf, [])] * len(s)
    for i in range(len(s)):
        for j in range(i + 1, len(s) + 1):
            for rows in range(1, 6):
                used = sum(need(x, rows)[1] for x in s[i:j]) + GAP * (j - i - 1)
                if used > WIDTH:
                    continue
                # empty space costs, and so does a frame with one lonely column
                holes = sum(need(x, rows)[0] * rows - len(x["quests"]) for x in s[i:j])
                cost = best[i][0] + rows * PITCH_Y + HEAD + 3.0 * (1 - used / WIDTH) + 0.25 * holes
                if cost < best[j][0]:
                    best[j] = (cost, best[i][1] + [(i, j, rows)])
    y = BANNER + GAP
    for i, j, rows in best[-1][1]:
        slack = (WIDTH - GAP * (j - i - 1) - sum(need(x, rows)[1] for x in s[i:j])) / (j - i)
        h, x = rows * PITCH_Y + HEAD + PAD, 0.0
        for sec in s[i:j]:
            cols, w = need(sec, rows)
            w += slack
            sec["box"] = (x, y, w, h)
            step = min((w - 2 * PAD) / cols, 2.6)
            left = x + w / 2 - step * (cols - 1) / 2
            for k, q in enumerate(sec["quests"]):
                row, col = divmod(k, cols)
                if row % 2 and sec["kind"] == "-":
                    col = cols - 1 - col  # a path turns back, so its lines stay short
                q["x"], q["y"] = left + col * step, y + HEAD + PITCH_Y * (row + 0.5)
            x += w + GAP
        y += h + GAP
    return y - GAP


def link(page):
    for sec in page["sections"]:
        for k, q in enumerate(sec["quests"]):
            q["deps"], q["hide"] = [], sec["kind"] == "*"
            if k and sec["kind"] != "~":
                q["deps"] = [sec["quests"][k - 1 if sec["kind"] == "-" else 0]["id"]]


def rgb(color, k=1.0):
    return tuple(min(255, int(int(color[i : i + 2], 16) * k)) for i in (1, 3, 5))


def frame(d, x, y, w, h, fill, edge, cut=8):
    """A box with stepped corners, two steps of `cut` pixels."""
    for inset, color in ((0, edge), (4, fill)):
        a, b, c, e = x + inset, y + inset, x + w - inset - 1, y + h - inset - 1
        d.rectangle((a + cut, b, c - cut, e), color)
        d.rectangle((a, b + cut, c, e - cut), color)


def art(chapter, number, page, height, out):
    im = Image.new("RGBA", (int(WIDTH * PX), int(height * PX)))
    d = ImageDraw.Draw(im)
    d.fontmode = "1"
    font = lambda size: ImageFont.truetype(str(HERE / "font/Monocraft.ttf"), size)  # noqa: E731
    main, dark, pale = rgb(chapter["color"]), rgb(chapter["color"], 0.45), (238, 226, 204)
    b = int(BANNER * PX)
    frame(d, 0, 0, im.width, b, (30, 18, 20, 240), dark, 12)
    frame(d, 16, 16, b - 32, b - 32, dark, main, 12)
    place = INDEX.index(chapter["name"])
    letter = chr(0x391 + place + (place > 16))  # Unicode has a hole after Rho
    d.text((b // 2, b // 2), letter, main, font(72), "mm", stroke_width=3, stroke_fill=(20, 10, 12))
    d.text((b + 8, 18), page["title"], main, font(54))
    d.text((b + 8, 84), page["sub"], pale, font(27))
    d.text((im.width - 26, 20), chapter["name"].upper(), pale, font(27), "ra")
    for i in range(len(chapter["pages"])):  # one bead for each page of the chapter
        x = im.width - 28 - 24 * (len(chapter["pages"]) - i)
        d.rectangle((x + 8, 60, x + 23, 75), main if i + 1 == number else dark)
    for sec in page["sections"]:
        x, y, w, h = (int(v * PX) for v in sec["box"])
        frame(d, x, y, w, h, (26, 17, 20, 205), dark)
        d.rectangle((x + 12, y + 52, x + w - 13, y + 54), dark)
        d.rectangle((x + 16, y + 20, x + 26, y + 36), main)
        d.text((x + 38, y + 14), sec["title"], pale, font(27))
    im.quantize(64).save(out, optimize=True)
    out.with_suffix(".png.mcmeta").write_text('{"texture": {"blur": true}}\n')


INDEX = (
    "Alpha Beta Gamma Delta Epsilon Zeta Eta Theta Iota Kappa Lambda Mu Nu Xi Omicron Pi Rho Sigma Tau Upsilon Phi Chi Psi Omega"
).split()


def known_items():
    own = HERE.parent / "mods/companion/src/main/resources"
    names = json.loads((own / "assets/sithcompanion/lang/en_us.json").read_text())
    items = set(json.loads((HERE.parent / "recipes/data/items.json").read_text()))
    items |= {f"sithcompanion:{k.split('.')[2]}" for k in names if k.startswith(("item.", "block."))}
    for m in json.loads((own / "compression.json").read_text()):
        items |= {f"sithcompanion:{m['id']}_{tier + 1}" for tier in range(len(m["ratios"]))}
    script = (HERE.parent / "pack/kubejs/startup_scripts/cross_items.js").read_text()
    return items | {f"kubejs:{i}" for i in re.findall(r"create\('(\w+)'", script)}


def main(pack):
    book = Book(known_items())
    tables = [line.split(" | ") for line in (HERE / "tables.txt").read_text().splitlines() if " | " in line]
    book.tables = {name: entries.split(" ; ") for name, entries in tables}
    chapters = [read(p) for p in sorted(HERE.glob("[0-9][0-9]-*.txt"))]
    if [c["name"] for c in chapters] != INDEX:
        sys.exit("the chapters are not Alpha to Omega")

    files, pages, seen, short = {}, [], set(), []
    images = pack / "kubejs/assets/kubejs/textures/quests"
    for c in chapters:
        for n, page in enumerate(c["pages"], 1):
            if len(page["sub"]) > 55:
                book.errors.append(f"{page['title']}: the subtitle is longer than the banner")
            link(page)
            height = layout(page)
            name = f"{c['name'].lower()}_{n}"
            quests = [q for sec in page["sections"] for q in sec["quests"]]
            for q in quests:
                if q["id"] in seen:
                    book.errors.append(f"{q['id']} is in the book twice")
                seen.add(q["id"])
            if len(quests) < 24:
                short.append(f"{name} {len(quests)}")
            pages.append((c, n, page, height, images / f"{name}.png"))
            files[f"chapters/{name}.snbt"] = {
                "default_hide_dependency_lines": False,
                "default_quest_shape": "rsquare",
                "filename": name,
                "group": qid("group:" + c["name"]),
                "icon": book.item(page["icon"]),
                "id": qid("chapter:" + name),
                "images": [
                    {
                        "x": WIDTH / 2,
                        "y": height / 2,
                        "width": WIDTH * ICON,
                        "height": height * ICON,
                        "rotation": 0.0,
                        "image": f"kubejs:textures/quests/{name}.png",
                        "order": -1,
                    }
                ],
                "order_index": n - 1,
                "quest_links": [],
                "quests": [book.quest(q, page["side"]) for q in quests],
                "title": page["title"],
            }
    for order, (name, entries) in enumerate(book.tables.items()):
        rewards = []
        for e in entries:
            spec, _, weight = e.partition(" @")
            r = book.reward(spec)
            if r["type"] == "item":
                del r["type"]  # FTB reads an entry without a type as an item
            rewards.append(r | ({"weight": Raw(weight + "f")} if weight else {}))
        title = name.split(":")[1].replace("_", " ").title()
        files[f"reward_tables/{name.replace(':', '_')}.snbt"] = {
            "id": qid("table:" + name), "loot_size": 1, "order_index": order, "rewards": rewards, "title": title,
        }  # fmt: skip
    if book.errors:
        sys.exit("\n".join(sorted(set(book.errors))))
    groups = [{"id": qid("group:" + c["name"]), "title": f"{c['name']}: {c['title']}"} for c in chapters]
    files["chapter_groups.snbt"] = {"chapter_groups": groups}
    files["data.snbt"] = {
        "default_autoclaim_rewards": "disabled",
        "default_consume_items": False,
        "default_quest_shape": "rsquare",
        "default_reward_team": False,
        "disable_gui": False,
        "drop_loot_crates": False,
        "grid_scale": 0.05,
        "icon": book.item("akashictome:tome"),
        "pause_game": False,
        "progression_mode": "flexible",
        "title": "Sithcraft",
        "version": 13,
    }

    # Everything is checked: replace the old book.
    out = pack / "config/ftbquests/quests"
    for old in [*out.rglob("*.snbt"), *images.glob("*.png*")]:
        old.unlink()
    for name, content in files.items():
        (out / name).parent.mkdir(parents=True, exist_ok=True)
        (out / name).write_text(snbt(content) + "\n")
    images.mkdir(parents=True, exist_ok=True)
    for page in pages:
        art(*page)
    print(f"{len(chapters)} chapters, {len(pages)} pages, {len(seen)} quests")
    print(f"{len(short)} pages under 24 quests: {', '.join(short)}")


if __name__ == "__main__":
    main(Path(sys.argv[1]))

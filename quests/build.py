#!/usr/bin/env python3
"""Write the quest book: quests/*.txt in, FTB Quests files and page art out.

Usage: python3 quests/build.py pack     (needs Pillow)

One file is one chapter, 01-alpha.txt to 24-omega.txt, and 25-market.txt with the shop and the bounties:

    # Alpha | First Steps | kubejs:first_torch | #d9a441      name, title, icon, color
    == First Night | minecraft:white_bed | A house, a bed ...  a page: title, icon, subtitle
    -- The first day                                           a path: each quest needs the one before
    -* Pick your power                                         a choice: all need the first, no lines
    -~ Good to know                                            free: any order
    key | Title | Text | tasks | rewards | options             a quest

A page has no positions: build.py puts each section in a frame and packs the frames on eight columns. Tasks and rewards are split
with " ; ". A page may end with "side": all its quests are optional.

    tasks     ns:item*N  consume:ns:item*N  check  kill:ns:mob*N  dim:  adv:  structure:  biome:  observe:  xp:N
              stat:ns:stat*N  fluid:ns:fluid*mB. An item may carry {nbt}. "task|ns:item" shows that item as the icon.
    rewards   ns:item*N  xp:N  cmd:/command  choice:TABLE  random:TABLE (tables.txt)
    text      " // " starts a new line. [[words|key]] alone on a line is a link to that quest
    options   xp=N (levels, and the coins)  shape=gear  size=1.5  icon=ns:item  optional  repeat  one (one need is enough)
              after=key,key (more needs, from any page)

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
COLS, COL, ROW = 8, 2.55, 2.25  # columns on a page; one column and one row in steps, the name below the icon included
EDGE, HEAD, FOOT, BANNER = 0.3, 1.0, 0.75, 2.3  # the border, the title of a frame, the last line, the top of the page
WIDTH = COLS * COL + 2 * EDGE
PX = 56  # art pixels for one step: the size on a 1080p screen at the normal zoom
ICON = 7 / 6  # FTB Quests puts a gap of a sixth between quests, and measures pictures without it


def qid(key):
    h = hashlib.sha1(key.encode()).hexdigest()[:16].upper()
    return "%X" % (int(h[0], 16) & 7) + h[1:]


class Raw(str):
    """Text that goes into the file as it is: item tags and typed numbers."""


def coins(xp):
    """What a quest pays: never more than two kinds of coin."""
    if xp < 10:
        return [("bronze", xp)] * (xp > 0) + [("silver", 1)] * (xp >= 5)
    if xp < 25:
        return [("silver", xp // 4), ("gold", 1 + xp // 12)]
    if xp < 50:
        return [("gold", 3), ("platinum", 1)]
    return [("platinum", 3), ("kyber", 1)] if xp < 100 else [("kyber", 3), ("infinity", 1)]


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
        self.known, self.errors, self.tables, self.links = known, [], {}, []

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

    def line(self, text):
        m = re.fullmatch(r"\[\[(.+)\|(.+)\]\]", text)
        if not m:
            return text
        self.links.append(m[2])
        click = {"action": "change_page", "value": qid(m[2])}
        return json.dumps({"text": m[1], "color": "gold", "underlined": True, "clickEvent": click})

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
            for coin, n in coins(xp):
                rewards.append({"id": qid(f"{base}:{coin}")} | self.reward(f"kubejs:{coin}_coin*{n}"))
        out = {"id": qid(base), "title": q["title"], "x": q["x"], "y": q["y"]}
        if q["text"]:
            out["description"] = [self.line(t) for t in q["text"].split(" // ")]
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
            out["size"] = min(float(o["size"]), 1.35)  # leaves room for the name
        if "icon" in o:
            out["icon"] = self.item(o["icon"])
        if side or "optional" in o:
            out["optional"] = True
        if repeat:
            if not all(t["type"] in ("kill", "xp", "fluid") or t.get("consume_items") for t in tasks):
                self.errors.append(f"{base}: a repeatable quest must take something")
            out["can_repeat"] = True
            if q["deps"]:
                out["progression_mode"] = "linear"  # a locked offer must not take the coins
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
    """The columns a frame takes: its quests, and room for its title."""
    cols = math.ceil(len(section["quests"]) / rows)
    return cols, max(cols, math.ceil((len(section["title"]) * 0.33 + 1.4) / COL * 2) / 2)


def layout(page):
    """Pack the frames into lines of eight columns, in reading order. Returns the page height."""
    s = page["sections"]
    best = [(0.0, [])] + [(math.inf, [])] * len(s)
    for i in range(len(s)):
        for j in range(i + 1, len(s) + 1):
            for rows in range(1, 8):
                sizes = [need(x, rows) for x in s[i:j]]
                used = sum(w for _, w in sizes)
                if used > COLS:
                    continue
                # empty places cost, most of all in a path, whose line then runs askew, and so do frames that must stretch
                holes = sum((c * rows - len(x["quests"])) * (1.2 if x["kind"] == "-" else 0.35) for (c, _), x in zip(sizes, s[i:j]))
                cost = best[i][0] + rows * ROW + HEAD + holes + 0.5 * (COLS - sum(c for c, _ in sizes))
                if cost < best[j][0]:
                    best[j] = (cost, best[i][1] + [(i, j, rows)])
    y = BANNER + EDGE
    for i, j, rows in best[-1][1]:
        widths = [need(x, rows)[1] for x in s[i:j]]
        while sum(widths) < COLS:  # half a column at a time to the frame that has the least air
            air = [w - need(x, rows)[0] for w, x in zip(widths, s[i:j])]
            widths[air.index(min(air))] += 0.5
        h, x = rows * ROW + HEAD, EDGE
        for sec, w in zip(s[i:j], widths):
            sec["box"] = (x, y, w * COL, h)
            quests, cols = sec["quests"], need(sec, rows)[0]
            step = min(w / cols, 1.5) * COL
            for row in range(math.ceil(len(quests) / cols)):
                line = quests[row * cols : (row + 1) * cols]
                left = x + w * COL / 2 - step * (len(line) - 1) / 2  # each line stands in the middle
                if row % 2 and sec["kind"] == "-":
                    line = line[::-1]  # a path turns back, so its lines stay short
                for k, q in enumerate(line):
                    q["x"], q["y"] = left + k * step, y + HEAD + ROW * row + 0.7
            x += w * COL
        y += h
    return y + FOOT


def link(page):
    for sec in page["sections"]:
        for k, q in enumerate(sec["quests"]):
            after = [a for a in q["opts"].get("after", "").split(",") if a]
            q["deps"], q["hide"] = [], sec["kind"] == "*" or bool(after)
            if k and sec["kind"] != "~":
                q["deps"] = [sec["quests"][k - 1 if sec["kind"] == "-" else 0]["id"]]
            q["deps"] += after


def rgb(color, k=1.0):
    return tuple(min(255, int(int(color[i : i + 2], 16) * k)) for i in (1, 3, 5))


def mix(a, b, k):
    return tuple(int(p + (q - p) * k) for p, q in zip(a, b))


def plate(d, x, y, w, h, fill, edge, cut=8, line=4):
    """A box with stepped corners: a dark line, a colored edge with a light top, and the fill."""
    for inset, color in ((0, INK), (line, mix(edge, (255, 255, 255), 0.25)), (line, edge), (2 * line, fill)):
        a, b, c, e = x + inset, y + inset, x + w - inset - 1, y + h - inset - 1
        if color == edge:
            b += line  # the light line stays on top
        d.rectangle((a + cut, b, c - cut, e), color)
        d.rectangle((a, b + cut, c, e - cut), color)


INK = (14, 8, 10)
BOARD, INSET, PALE = (43, 27, 27), (25, 16, 19), (243, 232, 210)


def art(chapter, number, page, height, out, after):
    im = Image.new("RGBA", (int(WIDTH * PX), int(height * PX)))
    d = ImageDraw.Draw(im)
    d.fontmode = "1"
    font = lambda size: ImageFont.truetype(str(HERE / "font/Monocraft.ttf"), size)  # noqa: E731
    main = rgb(chapter["color"])
    dark, deep, mid = mix(main, INK, 0.55), mix(main, INK, 0.78), im.width // 2
    plate(d, 0, 0, im.width, im.height, BOARD, dark, 12)
    for k in range(20, im.height - 20, 12):  # leather: short scratches, the same on every build
        for x in range(20 + k * 37 % 90, im.width - 40, 90):
            d.rectangle((x, k, x + 12 + (x * k) % 20, k + 1), mix(BOARD, INK, 0.16))

    # The top: the letter on the left, the page number on the right, the name between them.
    b, top = int(BANNER * PX) - 24, 24
    plate(d, 20, top, im.width - 40, b, deep, main, 12)
    for x, text, size in ((32, letter(chapter), 72), (im.width - 32 - (b - 24), f"{number}/{len(chapter['pages'])}", 27)):
        plate(d, x, top + 12, b - 24, b - 24, dark, main, 8)
        d.text((x + (b - 24) // 2, top + b // 2), text, PALE, font(size), "mm", stroke_width=3, stroke_fill=INK)
    size = 45 if len(page["title"]) < 30 else 36
    d.text((mid, top + 38), page["title"], main, font(size), "mm", stroke_width=3, stroke_fill=INK)
    d.text((mid, top + b - 25), page["sub"], PALE, font(18), "mm")

    for sec in page["sections"]:
        x, y, w, h = (int(v * PX) for v in sec["box"])
        x, y, w, h = x + 5, y + 5, w - 10, h - 10
        plate(d, x, y, w, h, INSET, dark)
        d.rectangle((x + 8, y + 12, x + w - 9, y + 47), deep)
        d.rectangle((x + 8, y + 48, x + w - 9, y + 51), INK)
        center, half = x + w // 2, int(d.textlength(sec["title"], font(27))) // 2
        d.text((center, y + 29), sec["title"], PALE, font(27), "mm", stroke_width=2, stroke_fill=INK)
        arrows = min(3, (w // 2 - half - 26) // 13) if sec["kind"] == "-" else 1
        for side in (-1, 1):  # what the frame is: arrows for a path, gems for a choice, a dot for any order
            for k in range(arrows):
                mark(d, center + side * (half + 18 + 12 * k), y + 29, sec["kind"], main)
    d.text((mid, im.height - 34), after, mix(PALE, BOARD, 0.35), font(18), "mm")
    im.quantize(64).save(out, optimize=True)
    out.with_suffix(".png.mcmeta").write_text('{"texture": {"blur": true}}\n')


def mark(d, x, y, kind, color):
    if kind == "-":
        d.polygon([(x - 4, y - 8), (x + 4, y), (x - 4, y + 8)], color)
    elif kind == "*":
        d.polygon([(x, y - 9), (x + 9, y), (x, y + 9), (x - 9, y)], color)
    else:
        d.rectangle((x - 4, y - 4, x + 3, y + 3), color)


def letter(chapter):
    place = INDEX.index(chapter["name"])
    return "$" if place == 24 else chr(0x391 + place + (place > 16))  # Unicode has a hole after Rho


INDEX = (
    "Alpha Beta Gamma Delta Epsilon Zeta Eta Theta Iota Kappa Lambda Mu Nu Xi Omicron Pi Rho Sigma Tau Upsilon Phi Chi Psi Omega Market"
).split()


def known_items():
    own = HERE.parent / "mods/companion/src/main/resources"
    names = json.loads((own / "assets/sithcompanion/lang/en_us.json").read_text())
    items = set(json.loads((HERE.parent / "recipes/data/items.json").read_text()))
    items |= {f"sithcompanion:{k.split('.')[2]}" for k in names if k.startswith(("item.", "block."))}
    for m in json.loads((own / "compression.json").read_text()):
        items |= {f"sithcompanion:{m['id']}_{tier + 1}" for tier in range(len(m["ratios"]))}
    scripts = (HERE.parent / "pack/kubejs/startup_scripts").glob("*s.js")
    script = "".join(p.read_text() for p in scripts)
    return items | {f"kubejs:{i}" for i in re.findall(r"create\('(\w+)'", script)}


def worth(specs):
    """Coins in bronze, and everything else by name."""
    value, goods = 0, {}
    for spec in specs:
        m = re.fullmatch(r"(?:consume:)?([a-z0-9_]+:[a-z0-9_/.]+)(?:\*(\d+))?", spec)
        if m:
            coin = re.fullmatch(r"kubejs:(\w+)_coin", m[1])
            if coin:
                value += int(m[2] or 1) * 9 ** COINS.index(coin[1])
            else:
                goods[m[1]] = int(m[2] or 1)
    return value, goods


COINS = "bronze silver gold platinum kyber infinity".split()


def traders(quests):
    """Nobody gets rich by carrying goods from the shop to the bounty board."""
    price, pay = {}, {}
    for q in quests:
        if "repeat" in q["opts"]:
            cost, taken = worth(q["tasks"])
            paid, given = worth(q["rewards"])
            if cost and len(given) == 1:
                price |= {i: cost / n for i, n in given.items()}
            if paid and len(taken) == 1:
                pay |= {i: paid / n for i, n in taken.items()}
    return [f"{i}: the shop sells it for less than a bounty pays" for i in price if pay.get(i, 0) >= price[i]]


def main(pack):
    book = Book(known_items())
    tables = [line.split(" | ") for line in (HERE / "tables.txt").read_text().splitlines() if " | " in line]
    book.tables = {name: entries.split(" ; ") for name, entries in tables}
    chapters = [read(p) for p in sorted(HERE.glob("[0-9][0-9]-*.txt"))]
    if [c["name"] for c in chapters] != INDEX:
        sys.exit("the chapters are not Alpha to Omega and Market")

    files, pages, seen, short, needs, quests_of = {}, [], set(), [], set(), []
    images = pack / "kubejs/assets/kubejs/textures/quests"
    for c in chapters:
        for n, page in enumerate(c["pages"], 1):
            if len(page["sub"]) > 55:
                book.errors.append(f"{page['title']}: the subtitle is longer than the banner")
            link(page)
            needs |= {d for sec in page["sections"] for q in sec["quests"] for d in q["deps"]}
            quests_of += [q for sec in page["sections"] for q in sec["quests"]]
            height = layout(page)
            name = f"{c['name'].lower()}_{n}"
            quests = [q for sec in page["sections"] for q in sec["quests"]]
            for q in quests:
                if q["id"] in seen:
                    book.errors.append(f"{q['id']} is in the book twice")
                seen.add(q["id"])
            if len(quests) < 24 and c["name"] != "Market":
                short.append(f"{name} {len(quests)}")
            pages.append([c, n, page, height, images / f"{name}.png"])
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
    book.errors += [f"no such quest: {k}" for k in {*book.links, *needs} - seen]
    book.errors += traders(quests_of)
    if book.errors:
        sys.exit("\n".join(sorted(set(book.errors))))
    groups = [{"id": qid("group:" + c["name"]), "title": f"{c['name']}: {c['title']}"} for c in chapters]
    for page, then in zip(pages, pages[1:] + [None]):
        other = then and then[0] is not page[0]
        page.append("Nine coins of one kind make one of the next" if page[0]["name"] == "Market" else
                    "The end. Thank you for playing" if then[0]["name"] == "Market" else
                    f"Next: {then[0]['name'] + ', ' if other else ''}{then[2]['title']}")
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

#!/usr/bin/env python3
"""Write the quest book: quests/*.txt in, FTB Quests files and page art out.

Usage: python3 quests/build.py pack     (needs Pillow)

One file is one chapter, 01-alpha.txt to 24-omega.txt, and 25-market.txt with the shop and the bounties:

    # Alpha | First Steps | kubejs:first_torch | #d9a441      name, title, icon, color
    == First Night | minecraft:white_bed | A house, a bed ... | shape=side scene=camp      a page: title, icon, subtitle, look
    -- The first day                                           a path: each quest needs the one before
    -* Pick your power                                         a choice: all need the first, no lines
    -~ Good to know                                            free: any order
    key | Title | Text | tasks | rewards | options             a quest
    @gamma:ctable                                              a quest of another chapter, shown here too

A page has no positions. The first section is its road, and "shape" says how the road meets the build in "scene" (a picture in
art/scenes): stage (below it), side (next to it), ring (around it), grid (one build for each section), comb (cells). The other
sections get frames on eight columns. Tasks and rewards are split with " ; ". "side" on a page: all its quests are optional.

    tasks     ns:item*N  consume:ns:item*N  check  kill:ns:mob*N  dim:  adv:  structure:  biome:  observe:  xp:N
              stat:ns:stat*N  fluid:ns:fluid*mB. An item may carry {nbt}. "task|ns:item" shows that item as the icon.
    rewards   ns:item*N  xp:N  cmd:/command  choice:TABLE  random:TABLE (tables.txt)
    text      " // " starts a new line. [[words|key]] alone on a line is a link to that quest. <key.jump> shows the key
              that the player has set
    options   xp=N (levels, and the coins)  shape=gear  size=1.5  icon=ns:item  optional  repeat  one (one need is enough)
              from=key (it hangs on this quest of the page)  after=key,key (more needs, from any page)

Progress hangs on the key: "tree" in alpha is alpha:tree, "start:table" stays start:table on any page. Keep the keys and
the order of tasks and rewards.
"""

import hashlib
import json
import itertools
import math
import random
import re
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

from PIL import Image, ImageDraw

import look

HERE = Path(__file__).resolve().parent
SHAPES = "circle square diamond rsquare pentagon hexagon octagon heart gear".split()
COLS, COL, ROW = 8, 2.6, 2.2  # columns on a page; one column and one row in steps, the name below the icon included
WIDTH, HEIGHT, SIDE, BANNER, HEAD = 23, 16, 1.1, 3, 0.95  # the page in blocks, the posts, the title board, the title of a frame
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
        self.known, self.errors, self.tables, self.links, self.guide = known, [], {}, [], guide_pages()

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
            if target.endswith("}"):  # without this any potion finishes every potion quest
                t |= {"match_nbt": True, "weak_nbt_match": True}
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
            parts = re.split(r"<((?:\w+\.)*key\.[\w.]+)>", text)  # every second part is the name of a key
            return json.dumps(["", *({"keybind": t, "color": "yellow"} if i % 2 else t for i, t in enumerate(parts) if t)]) if parts[1:] else text
        self.links.append(m[2])
        click = {"action": "change_page", "value": qid(m[2])}
        return json.dumps({"text": m[1], "color": "gold", "underlined": True, "clickEvent": click})

    def helper(self, q):
        """A line that opens the page of the in-game guide about an item of this quest."""
        items = [re.sub(r"\*\d+$|\{.*", "", t.split("|")[-1].removeprefix("consume:")) for t in q["tasks"]]
        page = next((self.guide[i] for i in [*items, q["opts"].get("icon", "")] if i in self.guide), None)
        if not page:
            return []
        click = {"action": "run_command", "value": f"/helper {page[0]}"}
        return ["", json.dumps({"text": f"Helper page: {page[1]}", "color": "aqua", "underlined": True, "clickEvent": click})]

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
            out["description"] = [self.line(t) for t in q["text"].split(" // ")] + self.helper(q)
        if q["deps"]:
            out["dependencies"] = [qid(d) for d in q["deps"]]
        if q["hide"]:
            out["hide_dependency_lines"] = True
        if "one" in o:
            out["dependency_requirement"] = "one_completed"
        kinds = {t["type"] for t in tasks}
        shape = o.get("shape") or ("circle" if q["tasks"] == ["check"] else "pentagon" if kinds == {"kill"} else "diamond" if q["pick"] else "")
        if shape and shape not in SHAPES:
            self.errors.append(f"{base}: shape {shape}")
        if shape:
            out["shape"] = shape
        size = float(o.get("size", 1)) if "size" in o else 1.1 if q["pick"] else 0.85 if "optional" in o and not shape else 1
        if q["goal"]:
            size = max(size, 1.9)
        if size != 1:
            out["size"] = float(size)
        if "icon" in o:
            out["icon"] = self.item(o["icon"])
        if side or "optional" in o:
            out["optional"] = True
        if repeat:
            if not all(t["type"] in ("kill", "xp", "fluid") or t.get("consume_items") for t in tasks):
                self.errors.append(f"{base}: a repeatable quest must take something")
            out["can_repeat"] = True
            for o in (out, *tasks):
                o["disable_toast"] = True  # a pop-up each time is too much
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
            page = {"title": part[0][3:], "icon": part[1], "sub": part[2], "sections": [], "links": []}
            opts = dict((o.split("=", 1) + [""])[:2] for o in (part[3].split() if len(part) > 3 else []))
            page |= {"side": "side" in opts, "shape": opts.get("shape", "stage"), "scenes": [x for x in opts.get("scene", "").split(",") if x]}
            chapter["pages"].append(page)
        elif line[:3] in ("-- ", "-* ", "-~ "):
            section = {"kind": line[1], "title": line[3:].strip(), "quests": []}
            page["sections"].append(section)
        elif line.startswith("@"):
            page["links"].append(line[1:].strip())
        elif line.strip():
            if len(part) not in (5, 6):
                sys.exit(f"{path.name}:{n}: {len(part)} parts, not 5 or 6: {line[:80]}")
            key, title, text, tasks, rewards, *opts = part
            opts = dict((o.split("=", 1) + [""])[:2] for o in (opts[0].split() if opts else []))
            whole = lambda k: k if ":" in k else f"{chapter['name'].lower()}:{k}"  # noqa: E731
            full = whole(key)
            opts |= {o: ",".join(map(whole, opts[o].split(","))) for o in ("from", "after") if opts.get(o)}
            split = lambda s: [x.strip() for x in s.split(" ; ") if x.strip()]  # noqa: E731
            section["quests"].append(
                {"id": full, "title": title, "text": text, "tasks": split(tasks), "rewards": split(rewards), "opts": opts}
            )
    return chapter


def need(section, rows):
    """The columns a frame takes: its quests, and room for its title."""
    cols = math.ceil(len(section["quests"]) / rows)
    return cols, max(cols, math.ceil((len(section["title"]) * 0.33 + 1.4) / COL * 2) / 2)


def pack_frames(s, y):
    """Pack the frames into lines of eight columns, in reading order. Returns where the last one ends."""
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
    for i, j, rows in best[-1][1]:
        widths = [need(x, rows)[1] for x in s[i:j]]
        while sum(widths) < COLS:  # half a column at a time to the frame that has the least air
            air = [w - need(x, rows)[0] for w, x in zip(widths, s[i:j])]
            widths[air.index(min(air))] += 0.5
        h, x = rows * ROW + HEAD, SIDE
        for sec, w in zip(s[i:j], widths):
            sec["box"] = (x, y, x + w * COL, y + h)
            rows_of(sec["quests"], (x, y + HEAD, x + w * COL, y + h), need(sec, rows)[0], sec["kind"] == "-")
            x += w * COL
        y += h
    return y


def rows_of(quests, box, cols, path):
    """Quests in rows, each row in the middle. A path turns back at the end of a row, so its lines stay short."""
    x0, y0, x1, _ = box
    step = min((x1 - x0) / cols, 1.5 * COL)
    for row in range(math.ceil(len(quests) / cols)):
        line = quests[row * cols : (row + 1) * cols]
        left = (x0 + x1) / 2 - step * (len(line) - 1) / 2
        for k, q in enumerate(line[::-1] if row % 2 and path else line):
            q["x"], q["y"] = left + k * step, y0 + ROW * row + 0.75


def laid_out(page, number):
    page["full"] = ""
    page["height"] = layout(page, number)
    return page


def layout(page, number):
    """Give each quest its place. Returns the height of the page.

    The road (the first section) goes around, below or beside the build. The other quests stand further out, each near the
    quest it hangs on. "shelf" is the exception: a page without a build, or a shop, with a frame for each section.
    """
    road, rest = page["sections"][0]["quests"], [q for sec in page["sections"][1:] for q in sec["quests"]]
    page["rooms"], page["cells"] = [], []
    top, cx, n = BANNER, WIDTH / 2, len(road)
    shape = page["shape"] if page["scenes"] else "shelf"
    if shape == "shelf":
        for q in (q for sec in page["sections"] for k, q in enumerate(sec["quests"]) if not k or sec["kind"] == "~"):
            q["hide"] = True  # its line would run through the frames
        y = BANNER + 0.2
        if page["scenes"]:
            page["rooms"].append((page["scenes"], (SIDE, y, WIDTH - SIDE, y + 3.9)))
            y += 4
        return math.ceil(pack_frames(page["sections"], y) - 0.01) + 1
    if shape == "ring":
        height = HEIGHT + (len(rest) > 18)
        cy = (top + height - 1) / 2 + 0.05
        places = around(cx, cy, 6.6, 3.75 + (height - HEIGHT) / 2, n)
        page["rooms"].append((page["scenes"], (cx - 4.6, cy - 2.75, cx + 4.6, cy + 2.95)))
        edge = [(x, top + 1.0) for x in spread(2.5, WIDTH - 2.5, 8)] + [(x, height - 2.0) for x in spread(2.5, WIDTH - 2.5, 8)]
        edge += [(x, y) for x in (2.3, WIDTH - 2.3) for y in spread(top + 1.0, height - 2.0, 5)[1:-1]]
        edge += [(x, y) for x in (4.6, WIDTH - 4.6) for y in (cy - 3.0, cy + 3.0)] if len(rest) > 22 else []
        slots = edge
    elif shape == "stage":
        rows = 1 if n <= 8 else 2
        lines = max(1, math.ceil((len(rest) - 5) / 8.5))
        low = top + (6.1 if rows + lines < 4 else 5.3)
        y = low + 0.85 + 2.15 * rows
        height = max(HEIGHT, math.ceil(y + 2.1 * (lines - 1) + 2.2))
        page["rooms"].append((page["scenes"], (4.4, top + 0.15, WIDTH - 4.4, low - 0.05)))
        places = snake(n, 2.6, WIDTH - 2.6, low + 0.85, rows)
        ys = [y] if lines == 1 else spread(y, height - 2.2, lines)
        slots = [(x, yy) for k, yy in enumerate(ys) for x in spread(2.4 + (k % 2) * 0.9, WIDTH - 2.4 - (k % 2) * 0.9, 9 - k % 2)]
        slots += [(x, yy) for x in (2.4, WIDTH - 2.4) for yy in (top + 1.0, top + 3.0, top + 5.0)[: 3 if low > 9 else 2]]
    elif shape == "side":  # the build on one half; on the other the road goes down and comes back up, its quests beside it
        height = HEIGHT + (len(rest) > 20)
        flip = -1 if number % 2 else 1
        at = lambda x: x if flip == 1 else WIDTH - x  # noqa: E731
        box = sorted((at(1.3), at(10.6)))
        page["rooms"].append((page["scenes"], (box[0], top + 2.1, box[1], height - 3.1)))
        ys = spread(top + 1.0, height - 2.1, 6)
        spots = [[(at(x + (0.3 if r % 2 else -0.3)), y) for r, y in enumerate(ys)] for x in (12.3, 14.5, 16.7, 18.9, 21.1)]
        rows = lambda k: [round(v) for v in spread(0, 5, k)] if k > 1 else [0]  # noqa: E731
        if n <= 6:
            places = [spots[2][r] for r in rows(n)]
        else:
            places = [spots[1][r] for r in rows(n - n // 2)] + [spots[3][r] for r in rows(n // 2)[::-1]]
        slots = [xy for column in spots for xy in column if xy not in places]
        slots += [(at(x), y) for x in (9.9, 7.4, 4.9, 2.4) for y in (ys[0], ys[-1])]
    elif shape == "grid":  # one room for each build; the road goes from room to room
        k = len(page["scenes"])
        w = (WIDTH - 2 * SIDE) / k
        for i, name in enumerate(page["scenes"]):
            x = SIDE + i * w
            page["rooms"].append(([name], (x + 0.12, top + 0.3, x + w - 0.12, top + 5.9), "wall"))
        big = [q for q in road if q["opts"].get("shape") == "gear"][:k]
        small, y = [q for q in road if q not in big], top + 6.9
        for i, q in enumerate(big):
            q["at"] = (SIDE + (i + k - len(big) + 0.76) * w, top + 4.6)
        rows = 1 if len(small) <= 8 else 2
        for q, at in zip(small, snake(len(small), 2.5, WIDTH - 2.5, y, rows)):
            q["at"] = at
        y += 2.15 * (rows - 1)
        places = [q.pop("at") for q in road]
        lines = math.ceil(len(rest) / 8.5)
        height = max(HEIGHT, math.ceil(y + 2.1 * lines + 2.1))
        slots = [(x, y + 2.1 * (r + 1)) for r in range(lines) for x in spread(2.4 + (r % 2) * 0.9, WIDTH - 2.4 - (r % 2) * 0.9, 9 - r % 2)]
    elif shape == "comb":  # each quest has a cell around the bee yard
        height, cy, cells = HEIGHT + 1, top + 6.25, []
        for r in range(-2, 3):
            for c in range(-5, 6):
                x, y = cx + c * 2.36 + (1.18 if r % 2 else 0), cy + r * 2.34
                if 2.1 < x < WIDTH - 2.1 and not (abs(x - cx) < 3.6 and abs(r) < 2):
                    cells.append((x, y))
        turn = lambda a: (math.atan2(a[1] - cy, a[0] - cx) + math.pi) % (2 * math.pi)  # noqa: E731
        cells.sort(key=lambda a: math.hypot((a[0] - cx) / 1.25, a[1] - cy))
        places, slots = sorted(cells[:n], key=turn), cells[n:]
        page["rooms"].append((page["scenes"], (cx - 3.7, cy - 3, cx + 3.7, cy + 3)))
        page["cells"] = cells[: n + len(rest)]
        slots = cells[n : n + len(rest)]
    else:
        sys.exit(f"{page['title']}: no shape {shape}")
    if len(slots) < len(rest):
        page["full"] = f"{page['title']}: {len(rest)} quests beside the road, room for {len(slots)}"
        for q in road + rest:
            q["x"] = q["y"] = 0
        return height
    for q, (x, y) in zip(road, places):
        q["x"], q["y"] = x, y
    hang(road, rest, slots)
    at = {q["id"]: (q["x"], q["y"]) for q in road + rest}
    lines = [(d, q["id"]) for q in road + rest if not q["hide"] for d in q["deps"] if d in at]
    # a line across the page or through another one helps nobody; the quest itself names what it waits for
    gone = {i for d, i in lines if math.dist(at[d], at[i]) > 7.5}
    for pair in crossings([x for x in lines if x[1] not in gone], at):
        if not gone & {x[1] for x in pair}:
            gone.add(max(pair, key=lambda x: (x[1] in {q["id"] for q in rest}, math.dist(at[x[0]], at[x[1]])))[1])
    for q in road + rest:
        q["hide"] |= q["id"] in gone
    return height


def spread(a, b, n):
    return [a + (b - a) * i / (n - 1) for i in range(n)]


def snake(n, x0, x1, y, rows):
    """A road from left to right. In two rows it goes up and down, so that what hangs on the upper row has a way out below."""
    return [(x, y + 2.15 * (k % 2) * (rows - 1)) for k, x in enumerate(spread(x0, x1, max(n, 2))[:n])]


def hang(road, rest, slots):
    """Each quest beside the road takes a free place near the quest it hangs on. Then swaps, as long as they make the lines
    shorter, or free of other lines and other quests. A line that crosses another costs as much as a very long one."""
    spot = {q["id"]: (q["x"], q["y"]) for q in road}
    for q in rest:
        q["on"] = q["opts"].get("from") or next((d for d in q["deps"]), None)
    beside, free = {q["id"]: q["on"] for q in rest}, list(slots)
    path = [(a["id"], b["id"]) for a, b in zip(road, road[1:])]
    for i in sorted(beside, key=lambda i: beside[i] not in spot):
        home = spot.get(beside[i], (WIDTH / 2, HEIGHT / 2))
        spot[i] = min(free, key=lambda s: math.dist(s, home))
        free.remove(spot[i])
    shown = [q for q in road + rest if not q["hide"]]
    lines = {*path} | {(d, q["id"]) for q in shown for d in q["deps"] if d in spot} | {(on, i) for i, on in beside.items() if on in spot}
    ends = {i: [x for x in lines if i in x] for i in spot}

    def cost(line):
        a, b = spot[line[0]], spot[line[1]]
        hits = sum(cross(a, b, spot[c], spot[d]) for c, d in lines if not {c, d} & {*line})
        over = sum(near(p, a, b) < 0.75 for i, p in spot.items() if i not in line)
        return math.dist(a, b) ** 3 / 3 + 60 * hits + 40 * over

    def around_it(*ids):
        return {x for i in ids for x in ends[i]}

    dice, best = random.Random(1), (math.inf, {})
    for go in range(40):  # each try starts from another order, always the same ones
        for _ in range(4):
            moved = False
            for i in beside:
                for j in [*beside, *range(len(free))]:
                    if i == j:
                        continue
                    other = isinstance(j, str)
                    touched = around_it(i, j) if other else around_it(i)
                    before = sum(map(cost, touched))
                    place = spot if other else free
                    spot[i], place[j] = place[j], spot[i]
                    if sum(map(cost, touched)) < before - 1e-6:
                        moved = True
                    else:
                        spot[i], place[j] = place[j], spot[i]
            if not moved:
                break
        best = min(best, (sum(map(cost, lines)), dict(spot)), key=lambda b: b[0])
        if go > 10 and not crossings(lines, best[1]):
            break
        some = dice.sample([*beside], len(beside) // 2)
        for i, where in zip(some, dice.sample([spot[i] for i in some], len(some))):
            spot[i] = where
    spot = best[1]
    for q in rest:
        q["x"], q["y"] = spot[q["id"]]


def crossings(lines, at):
    """Pairs of lines that cross. Lines that start at the same quest do not count."""
    return [(a, b) for a, b in itertools.combinations(sorted(lines), 2) if not {*a} & {*b} and cross(*(at[i] for i in a + b))]


def cross(a, b, c, d):
    side = lambda p, q, r: (q[0] - p[0]) * (r[1] - p[1]) - (q[1] - p[1]) * (r[0] - p[0])  # noqa: E731
    return side(a, b, c) * side(a, b, d) < 0 and side(c, d, a) * side(c, d, b) < 0


def near(p, a, b):
    """The distance of a point from a line between two places."""
    dx, dy = b[0] - a[0], b[1] - a[1]
    t = max(0, min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / (dx * dx + dy * dy or 1)))
    return math.dist(p, (a[0] + t * dx, a[1] + t * dy))


def around(cx, cy, rx, ry, n):
    """n places on an ellipse, clockwise. The road starts at the top left and ends above the start."""
    pts = [(cx + rx * math.cos(t), cy + ry * math.sin(t)) for t in (math.radians(-128) + 2 * math.pi * i / 720 for i in range(721))]
    return along(pts, n)


def along(pts, n, closed=True):
    """n places on a line of points, with the same way between them."""
    way = [0.0]
    for a, b in zip(pts, pts[1:]):
        way.append(way[-1] + math.dist(a, b))
    return [pts[next(i for i, w in enumerate(way) if w >= way[-1] * k / (n if closed else n - 1) - 1e-9)] for k in range(n)]


def link_places(page):
    """The quests of other chapters stand in the title board, on the right."""
    return [(WIDTH - SIDE - 1.2 - 2.4 * k, 1.2) for k in range(len(page["links"]))]


def link(page):
    for sec in page["sections"]:
        for k, q in enumerate(sec["quests"]):
            after = [a for a in q["opts"].get("after", "").split(",") if a]
            q["deps"], q["hide"] = [], sec["kind"] == "*" or bool(after)
            if "from" in q["opts"]:
                q["deps"], q["hide"] = [q["opts"]["from"], *after], False
            q["pick"] = sec["kind"] == "*" and k > 0
            q["goal"] = k > 5 and k == len(sec["quests"]) - 1 and q["opts"].get("shape") == "gear"
            if k and sec["kind"] != "~":
                q["deps"] = [sec["quests"][k - 1 if sec["kind"] == "-" else 0]["id"]]
            q["deps"] += after


def art(chapter, number, page, height, out, after):
    px, main = look.PX, look.color(chapter["color"])
    im = look.wall(chapter["name"], WIDTH, height, BANNER)
    for sec in page["sections"]:
        if "box" in sec:
            look.room(im, main, sec["box"])
    for _, box, *framed in page["rooms"]:
        if framed:
            look.room(im, main, box)
        look.glow(im, box)
    look.shade(im, [(q["x"], q["y"]) for sec in page["sections"] for q in sec["quests"]] + link_places(page))
    im = im.resize((im.width * px // look.TILE, im.height * px // look.TILE), 0)
    for names, (x0, y0, x1, y1), *_ in page["rooms"]:
        w = (x1 - x0) / len(names)
        for k, name in enumerate(names):
            look.place(im, name, (x0 + k * w, y0, x0 + (k + 1) * w, y1), px)
    d = ImageDraw.Draw(im)
    d.fontmode = "1"
    for x, y in page["cells"]:  # wax cells
        ring = [(x * px + 1.33 * px * math.cos(math.radians(60 * i + 30)), (y + 0.2) * px + 1.33 * px * math.sin(math.radians(60 * i + 30))) for i in range(7)]
        d.polygon(ring, (44, 28, 14))
        d.line(ring + ring[1:2], (222, 150, 46), 5, "curve")
        d.line(ring + ring[1:2], (140, 84, 26), 2)
    mid, bright = im.width // 2, mix(main, (255, 255, 255), 0.25)
    look.text(d, (2.1 * px, 1.5 * px), letter(chapter), 81, bright, 3)
    end = min((x for x, _ in link_places(page)), default=WIDTH) * px - 1.3 * px  # the title keeps clear of the quests beside it
    for words, y, size, fill in ((page["title"], 1.15, 45, bright), (page["sub"], 2.15, 18, look.PALE)):
        while (half := d.textlength(words, look.font(size)) / 2) * 2 > end - 3.2 * px:
            size -= 9  # the sizes at which the font stays sharp
        look.text(d, (min(mid, end - half), y * px), words, size, fill, 3)
    for sec in page["sections"]:
        if "box" in sec:
            x0, y0, x1, _ = sec["box"]
            center, y = (x0 + x1) / 2 * px, (y0 + 0.5) * px
            look.text(d, (center, y), sec["title"], 18, look.PALE)
            half = d.textlength(sec["title"], look.font(18)) / 2
            for k in (-1, 1):  # what the frame is: an arrow for a path, a gem for a choice, a dot for any order
                mark(d, center + k * (half + 0.4 * px), y, sec["kind"], main)
    look.text(d, (mid, im.height - px / 2), f"{after}   {number}/{len(chapter['pages'])}", 18, line=3)
    look.few_colors(im, [box for _, box, *_ in page["rooms"]]).save(out, optimize=True)
    out.with_suffix(".png.mcmeta").write_text('{"texture": {"blur": true}}\n')


def mix(a, b, k):
    return tuple(int(p + (q - p) * k) for p, q in zip(a, b))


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


def guide_pages():
    """item -> (page id, title), from the head of each page of the in-game guide."""
    root, out = HERE.parent / "pack/kubejs/assets/sithcraft/guides/sithcraft/guide", {}
    for f in sorted(root.rglob("*.md")):
        head = f.read_text().split("---")[1]
        title = re.search(r"^  title: \"?(.+?)\"?$", head, re.M)
        for item in re.findall(r"^  - (\S+)$", head, re.M):
            out[item] = (str(f.relative_to(root)), title[1])
    return out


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
    with ProcessPoolExecutor() as pool:  # the search for good places takes a second for each page
        laid = pool.map(laid_out, [page for c in chapters for page in c["pages"]], [n for c in chapters for n, _ in enumerate(c["pages"], 1)])
        for c in chapters:
            c["pages"] = [next(laid) for _ in c["pages"]]
    for c in chapters:
        for n, page in enumerate(c["pages"], 1):
            needs |= {d for sec in page["sections"] for q in sec["quests"] for d in q["deps"]} | {*page["links"]}
            quests_of += [q for sec in page["sections"] for q in sec["quests"]]
            height = page["height"]
            if page["full"]:
                book.errors.append(page["full"])
            name = f"{c['name'].lower()}_{n}"
            quests = [q for sec in page["sections"] for q in sec["quests"]]
            for q in quests:
                if q["id"] in seen:
                    book.errors.append(f"{q['id']} is in the book twice")
                seen.add(q["id"])
            if len(quests) < 24 and c["name"] != "Market":
                short.append(f"{name} {len(quests)}")
            pages.append([c, n, page, height, images / f"{name}.png"])
            made = [book.quest(q, page["side"]) for q in quests]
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
                **({"disable_toast": True} if any("can_repeat" in q for q in made) else {}),  # it is done again with every bounty
                "order_index": n - 1,
                "quest_links": [
                    {"id": qid(f"link:{name}:{key}"), "linked_quest": qid(key), "x": x, "y": y, "shape": "octagon"}
                    for key, (x, y) in zip(page["links"], link_places(page))
                ],
                "quests": made,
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
    size = sum(len(snbt(content)) for content in files.values())
    if size > 6_000_000:  # the whole book goes to a player in one message of at most 8 MB, see PayloadMixin in mods/companion
        sys.exit(f"the book has {size} characters: nobody could join")
    for name, content in files.items():
        (out / name).parent.mkdir(parents=True, exist_ok=True)
        (out / name).write_text(snbt(content) + "\n")
    images.mkdir(parents=True, exist_ok=True)
    with ProcessPoolExecutor() as pool:
        list(pool.map(art, *zip(*pages)))
    print(f"{len(chapters)} chapters, {len(pages)} pages, {len(seen)} quests")
    print(f"{len(short)} pages under 24 quests: {', '.join(short)}")


if __name__ == "__main__":
    main(Path(sys.argv[1]))

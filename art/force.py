#!/usr/bin/env python3
"""Kyber crystals and weapons, holocrons, the icons of the Force and all their sounds. Usage: force.py MOD_DIR (needs ffmpeg)

Everything is drawn on the grid of the game: one pixel is 1/16 of a block, five tones to a color."""
import json
import math
import re
import subprocess
import sys
from pathlib import Path

import numpy as np
from PIL import Image

MOD = Path(sys.argv[1])
OUT = MOD / "src/main/resources/assets/sithcompanion"
ITEM, BLOCK = OUT / "models/item", OUT / "models/block"


def rgb(c):
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


# the game tints the weapons with the same tones, so they live in the code of the mod; dark to light
KYBER = {k.lower(): [rgb(c) for c in re.findall("0x(\\w{6})", v)] for k, v in re.findall(r"([A-Z]+)\(((?:0x\w{6},? ?){5})\)", (MOD / "src/main/java/dev/omega/sithcompanion/Kyber.java").read_text())}
HULL = {c: rgb(v) for keys, tones in (
    ("01234", "14151c 262833 3b3e4d 5a5f73 868ca3"),  # tungsten
    ("abcd", "182536 2f4b66 4f7896 8bb9cf"),  # sky steel
    ("opqr", "150e24 281c42 443168 6b4f9a"),  # obsidian
    ("ghij", "7a4a10 c98d24 f7d05a fff3b0"),  # gold
    ("uvw", "2b1a16 4a2c22 6e4632")) for c, v in zip(keys, tones.split())}  # leather
TONE = {c: i for i, c in enumerate("ABCDE")} | dict(x=1, y=2, z=3)  # light, and the crystal that sits in the metal


def save(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text if isinstance(text, str) else json.dumps(text, separators=(",", ":")) + "\n")


def png(path, px):
    path.parent.mkdir(parents=True, exist_ok=True)
    Image.fromarray(np.asarray(px, np.uint8)).save(path, optimize=True)


def sprite(rows, x=0, y=15):
    """{(x, y): letter}, y goes up. x, y: the place of the top left letter."""
    return {(x + i, y - j): c for j, r in enumerate(rows.split()) for i, c in enumerate(r) if c != "."}


def paint(rows, ramp):
    px = np.zeros((16, 16, 4), np.uint8)
    for (x, y), c in sprite(rows).items():
        px[15 - y, x] = (*ramp[TONE[c]], 255)
    return px


def solid(name, cells, depth, low=0, tex=True):
    """Gives a drawing a thickness, like the game does with an item. low: the lowest x and y of the sheet. Light gets the number of its tone as tint."""
    size = 16 if low == 0 else 48
    if tex:
        px = np.zeros((size, size, 4), np.uint8)
        for (x, y), c in cells.items():
            px[size - 1 - y + low, x - low] = (*HULL.get(c, (255, 255, 255)), 255)
        png(OUT / f"textures/item/{name}.png", px)
    kind = {p: (depth(c, *p), TONE.get(c, -1)) for p, c in cells.items()}
    left, elements, k = set(kind), [], 16 / size
    while left:
        x0, y0 = min(left, key=lambda p: (p[1], p[0]))
        me = kind[x0, y0]
        same = lambda x, y: (x, y) in left and kind[x, y] == me
        x1 = x0
        while same(x1, y0):
            x1 += 1
        y1 = y0
        while all(same(x, y1) for x in range(x0, x1)):
            y1 += 1
        left -= {(x, y) for x in range(x0, x1) for y in range(y0, y1)}
        u0, u1, v0, v1 = (x0 - low) * k, (x1 - low) * k, (size - y1 + low) * k, (size - y0 + low) * k
        open_ = lambda side: any(kind.get(p, (0,))[0] < me[0] for p in side)
        f = dict(south=[u0, v0, u1, v1], north=[u1, v0, u0, v1])
        if open_([(x, y1) for x in range(x0, x1)]):
            f["up"] = [u0, v0, u1, v0 + k]
        if open_([(x, y0 - 1) for x in range(x0, x1)]):
            f["down"] = [u0, v1 - k, u1, v1]
        if open_([(x0 - 1, y) for y in range(y0, y1)]):
            f["west"] = [u0, v0, u0 + k, v1]
        if open_([(x1, y) for y in range(y0, y1)]):
            f["east"] = [u1 - k, v0, u1, v1]
        elements.append({"from": [x0, y0, 8 - me[0] / 2], "to": [x1, y1, 8 + me[0] / 2], "faces": {d: {"uv": uv, "texture": "#0"} | ({"tintindex": me[1]} if me[1] >= 0 else {}) for d, uv in f.items()}})
    save(ITEM / f"{name}.json", {"textures": {"0": f"sithcompanion:item/{name if tex else name.rsplit('_', 1)[0]}", "particle": "#0"}, "gui_light": "front", "elements": elements})


GLOW = {"block_light": 15, "sky_light": 15}

# ---- kyber: a sibling of the amethyst cluster
CLUSTER = """
.......D........ ......DED....... .....DEEDC...... .....DEDDCB..... .....DEDDCB..... D....DEDDCB...DD DDC..DEDDCB..DEC DEDC.DDDCCB.DEDC
.DEDCDDDCCBDEDC. .CDEDDDDCCBEDDB. ..CDEDDDCCEDDB.. ..BCDEDCCBDDCB.. C..BCDDCBDDCB..C DC..BCDCBDCB..CB CDC.BCDCBDCB.CCB .BCBABCCBCBABCB."""
CRYSTAL = """
................ ................ ..........AAAA.. ........AADEDA.. .......ADEEDCA.. ......ADEDDCCA.. .....ADEDDDCBA.. ....ADEDDDCBA...
...ADEDDDCBA.... ..ADEDDDCBA..... ..ADDDDCBA...... ..ADDDCBA....... ..ACCCBA........ ..ABBBA......... ...AAA.......... ................"""
TURN = dict(up={}, down={"x": 180}, north={"x": 90}, south={"x": 90, "y": 180}, east={"x": 90, "y": 90}, west={"x": 90, "y": 270})
save(BLOCK / "kyber_cluster.json", {"ambientocclusion": False, "render_type": "minecraft:cutout", "textures": {"particle": "#cross"}, "elements": [
    {"from": a, "to": b, "shade": False, "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True}, "forge_data": GLOW, "faces": {d: {"uv": [0, 0, 16, 16], "texture": "#cross"} for d in sides}}
    for a, b, sides in (([0.8, 0, 8], [15.2, 16, 8], ("north", "south")), ([8, 0, 0.8], [8, 16, 15.2], ("west", "east")))]})
for color, ramp in KYBER.items():
    png(OUT / f"textures/item/kyber_{color}.png", paint(CRYSTAL, ramp))
    png(OUT / f"textures/block/kyber_cluster_{color}.png", paint(CLUSTER, ramp))
    save(ITEM / f"kyber_{color}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"sithcompanion:item/kyber_{color}"}})
    save(ITEM / f"kyber_cluster_{color}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"sithcompanion:block/kyber_cluster_{color}"}})
    save(BLOCK / f"kyber_cluster_{color}.json", {"parent": "sithcompanion:block/kyber_cluster", "textures": {"cross": f"sithcompanion:block/kyber_cluster_{color}"}})
    save(OUT / f"blockstates/kyber_cluster_{color}.json", {"variants": {f"facing={f}": {"model": f"sithcompanion:block/kyber_cluster_{color}"} | r for f, r in TURN.items()}})

# ---- holocrons: a stepped pyramid of light in a metal frame, its point floats
GLYPH = """CCDDDDDDCC CDCCCCCCDC CDDDCCDDDC CCCDCCDCCC CDDCCCCDDC DCCCDDCCCD CDCCCCCCDC CCCDDDDCCC CCEEEECCCC CDCDDCDCCC""".split()


def holocron(name, color, met):
    ramp, sheet = KYBER[color], np.zeros((16, 16, 4), np.uint8)
    sheet[..., 3] = 255
    for y in range(10):
        for x in range(10):
            sheet[y, x, :3] = ramp[TONE[GLYPH[y][x]]]
    for i, c in enumerate(met):  # a column of paint for each metal tone
        sheet[:, 10 + i, :3] = HULL[c]
    sheet[12:, :10, :3] = [HULL[met[1 + (x % 3 == 0)]] for x in range(10)]
    sheet[10:12, :10, :3] = ramp[4]
    png(OUT / f"textures/item/{name}.png", sheet)
    e = []

    def box(a, b, uv, glow=False):
        w, h, d = (q - p for p, q in zip(a, b))
        side = lambda n, m: [uv[0], uv[1], uv[0] + min(n, 16 - uv[0]), uv[1] + min(m, 16 - uv[1])]
        e.append({"from": a, "to": b, "faces": {f: {"uv": side(*n), "texture": "#0"} for f, n in dict(north=(w, h), south=(w, h), west=(d, h), east=(d, h), up=(w, d), down=(w, d)).items()}} | ({"forge_data": GLOW} if glow else {}))

    box([2, 0, 2], [14, 1, 14], (0, 12))
    for i, (h, y) in enumerate(((5, 1), (4, 3), (3, 5), (2, 7))):
        box([8 - h, y, 8 - h], [8 + h, y + 2, 8 + h], (5 - h, 2 * i), True)
        for x in (8 - h - 0.5, 8 + h - 0.5):
            for z in (8 - h - 0.5, 8 + h - 0.5):
                box([x, y, z], [x + 1, y + 2, z + 1], (12, 0))
    box([5.5, 9, 5.5], [10.5, 10, 10.5], (11, 0))
    box([7, 11, 7], [9, 13, 9], (0, 10), True)
    save(ITEM / f"{name}.json", {"parent": "minecraft:block/block", "textures": {"0": f"sithcompanion:item/{name}", "particle": "#0"}, "elements": e, "display": {
        "gui": {"rotation": [25, 45, 0], "translation": [0, 1, 0], "scale": [0.85] * 3}, "thirdperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 3, 1], "scale": [0.4] * 3},
        "firstperson_righthand": {"rotation": [0, 60, 0], "translation": [0, 4, 0], "scale": [0.32] * 3}}})


holocron("holocron_light", "blue", "ghij")
holocron("holocron_dark", "red", "0123")


# ---- weapons, drawn upright. The hand holds them at y = 0; the game moves that to the middle of the block.
def crescent(cx, cy, r, ix, iy, ir, keep=lambda x, y: True):
    """What a circle has and a second one has not, brightest on the outer edge."""
    out = {}
    for x in range(-16, 32):
        for y in range(-16, 32):
            d, i = r - math.hypot(x + 0.5 - cx, y + 0.5 - cy), math.hypot(x + 0.5 - ix, y + 0.5 - iy) - ir
            if d > 0 and i > 0 and keep(x, y):
                out[x, y] = "E" if d < 1.1 else "D" if d < 2.1 else "C" if i > 1 else "B"
    return out


def shaft(low, top, tones, bands={}):
    return {(7 + i, y): bands.get(y, tones)[i] for y in range(low, top) for i in (0, 1)}


def weapon(name, hull, light, depth, icon, dim=False):
    """light: one drawing for each part that moves by itself, in the order in which they come out."""
    solid(f"blade/{name}", hull, depth, -16)
    for i, part in enumerate(light):
        solid(f"blade/{name}_{i}", part, lambda c, x, y: 1 if c in "AB" or name != "faultline" else 2, -16, dim)
    on = sprite(icon)
    off = {p: "ABBCB"[TONE[c]] if c in "ABCDE" else c for p, c in on.items() if c not in ("E" if dim else "ABCDE")}
    solid(f"icon/{name}_on", on, lambda *_: 1)
    solid(f"icon/{name}", off, lambda *_: 1)
    save(ITEM / f"{name}.json", {"parent": "builtin/entity", "gui_light": "front", "textures": {"particle": f"sithcompanion:item/icon/{name}"},
                                 "display": {k: dict(zip(("rotation", "translation", "scale"), v)) for k, v in HELD[name].items()}})


def held(third, first, at):
    return {"thirdperson_righthand": (third, [0, 2, 1], [0.85] * 3), "firstperson_righthand": (first, at, [0.68] * 3), "ground": ([0, 0, 0], [0, 2, 0], [0.5] * 3), "fixed": ([0, 180, 0], [0, 0, 0], [1] * 3)}


HELD = dict(faultline=held([0, -90, -20], [0, -65, 28], [3.5, -1.5, -4]), duskreaper=held([0, -90, -30], [0, -55, 12], [4, -2, -7]), cometlance=held([0, -90, -15], [0, -70, 32], [3.5, -2.5, -4]),
            twinfang=held([0, -90, -15], [0, -65, 25], [2.5, 1.5, -2]), starchain=held([0, -90, 0], [0, -65, 30], [2.5, 2.5, -2]))

# the shards of a blade that broke; the light between them is the last part
BLADE = sprite("""....D... ...DC... ..DDCB.. ..DCCB.. .DCCCBB. .DCCCBB. .DCCBB.. .DCB..B. .D...BBA ..DCCBBA .DCCCBBA .DCCCBA. .DCCB... .DB...A. ....CBBA .DCCCBBA
DCCCCBBA DCCCCBA. .DCCB... .DB..BA. ...CCBBA .DCCCBBA .DCCCBBA ..CCCBA. ...CB...""", 4, 31)
SHARDS, left = [], set(BLADE)
while left:
    todo, part = [min(left, key=lambda p: p[1])], {}
    while todo:
        p = todo.pop()
        if p in left:
            left.remove(p)
            part[p] = BLADE[p]
            todo += [(p[0] + 1, p[1]), (p[0] - 1, p[1]), (p[0], p[1] + 1), (p[0], p[1] - 1)]
    SHARDS.append(part)
seam = {(x, y): "E" for y in range(8, 27) for x in range(6, 10) if (x, y) not in BLADE and (x, y + 1) in BLADE | {(7, 7): 0} | {(x, y - 1): 0 for x, y in BLADE}}
weapon("faultline", sprite("""3..........3 23........32 123......321 .123....321. .0122yz2210. ..01hzyh10.. ...0hiih0... .....21..... .....vw..... .....uv..... .....vw..... .....uv..... .....vw..... .....uv..... ....hiih.... ....0hg0.... .....hg.....""", 2, 11),
       SHARDS + [seam], lambda c, x, y: 4 if y in (5, 6, -3, -4) else 3 if y > 4 else 2, """
............DEC. ..........DEDC.. ........DEDCCB.. .......DEDCCE... .......DDCEEDC.. ....DE.CEEDDCB.. ....DDEEDDCCB... .3..EDDEDCCB....
.23.EDDCEBB..... .123.DCCB....... ..123yB......... ...1zy23........ ...h1z3323...... ..wv..11........ .wv............. hi..............""", True)

moon = crescent(4, 9, 15.2, 3, 4.5, 15.6, lambda x, y: x < 7 and y > 4)
cut = lambda a, b: {p: c for p, c in moon.items() if a <= p[0] < b}
weapon("duskreaper", shaft(-15, 20, "31", {-15: "hg", -8: "ih", -1: "vu", 0: "wv", 1: "vu", 2: "wv", 3: "vu", 10: "ih"}) | sprite("""...33.. ..3221. .32yz21 .21zy21 3221211 .21.10. .h...i.""", 5, 25) ,
       [cut(2, 7), cut(-3, 2), cut(-7, -3), cut(-16, -7)], lambda c, x, y: 4 if y > 19 or c in "ghi" else 2, """
......BCDDEE.... ....CDEEEEDE31.. ...DEEDC..C3y3.. ..DEDB.....1z31. ..EDB......h321. .DEB......i32... .DE......132.... .ED.....132.....
.E.....132...... .E....h32....... .....i32........ ....132......... ...132.......... ..132........... .h32............ .gh.............""")

weapon("cometlance", shaft(-15, 16, "ca", {-15: "ih", -14: "dc", -2: "ih", -1: "qp", 0: "rq", 1: "qp", 2: "rq", 3: "ih", 11: "ih"}) | sprite("""d......d cd....dc .cd..dc. ..bcdb.. ..izyh.. ...ba...""", 4, 19),
       [sprite("""DE....ED DE....ED CDE..EDC .CD..DC. .CD..DC.""", 4, 22), sprite("""..DEED.. ..DEED.. .DE..ED. .DE..ED. DE....ED DE....ED""", 4, 28), sprite("""..EE.. ..EE..""", 5, 30), sprite("""EE DD DD EC DC CB""", 7, 24)],
       lambda c, x, y: 4 if y in (14, 15) else 2, """
..............EE ...........DDEEE .........DDE.DE. ........DE..EDE. .......DE..EE.D. .......D..EE.DD. .......DDEE.DD.. ......dcDC.DD...
.....hzcdDDD.... ....qiyh.dd..... ...qrh.......... ..icb........... .bcb............ bcb............. ib..............  ................""")

fang = crescent(0.5, 8, 11.6, -3.5, 7, 11.4, lambda x, y: y > 4 and x > 3)
weapon("twinfang", sprite("""...oq... ..oyzq.. .orzyrqo .hoqqoih ...rq... ...qp... ...rq... ...qp... ...rq... ..hiih.. ..i..h.. ..hhgg..""", 4, 6),
       [{p: c for p, c in fang.items() if p[1] < 12} , {p: c for p, c in fang.items() if p[1] >= 12}, sprite("""D.... ED... .ED.. .CED. ..CDD""", 0, 8)], lambda c, x, y: 3 if y in (3, 4) else 2, """
............E... ............ED.. ............ED.. ...........EDC.. ..........EDDC.. .........EDDC... .......EEDDC.... ..E..rEDDDC.....
..DE.ozyDC...... ...DEryzq....... ....CDorho...... .....vqr........ ....qr.......... ..hiq........... ..i.h........... ..hhg...........""")

weapon("starchain", sprite("""i......h hi....hg .hq..qg. .1qyzp1. ..1zy1.. ..ihhg.. ...31... ...pq... ...op... ...pq... ...op... ..3221.. ..1331.. ...11...""", 4, 7),
       [sprite(""".DE. D..E D..E D..E .CD.""", 6, 2), sprite("""...E... ...E... ..EDC.. .DEDCB. EDEDCBC E.DDC.B ...C...""", 5, 7)], lambda c, x, y: 4 if c in "qp1" and y in (3, 4) else 2, """
.....DEED....... ....E....DE..... ...D.......D.... ...E..DEED..E... ...D.E....E..D.. ...E.D....D..E.. ....DE...E..D... .....C.DE...E...
.......i...D.... ....h.hzi.E..C.. ....ihzyh.D.CE.. .....hqh..ECDEC. ....pq.i...CEDEB ...qp......C.EC. .32p.........C.. .13.............""")

# the soft light round a blade: brightest in the middle column, round at the ends. Additive, so black is nothing.
s = np.zeros((32, 32, 4), np.uint8)
for y in range(32):
    for x in range(32):
        d = math.hypot(x - 15.5, y - 15.5) / 16
        s[y, x] = (*[int(255 * max(0, 1 - d) ** 1.7)] * 3, 255)
png(OUT / "textures/effect/glow.png", s)
png(OUT / "textures/effect/white.png", np.full((4, 4, 4), 255))

# ---- icons of the Force
ICONS = dict(
    push=["................", "..........#.....", "..........##....", "..........###...", ".####.#...####..", ".#####.#..#####.", "..#####.########", "...####.########", "...####.########", "..#####.########", ".#####.#..#####.", ".####.#...####..", "..........###...", "..........##....", "..........#.....", "................"],
    pull=["................", ".....#..........", "....##..........", "...###..........", "..####...#.####.", ".#####..#.#####.", "########.#####..", "########.####...", "########.####...", "########.#####..", ".#####..#.#####.", "..####...#.####.", "...###..........", "....##..........", ".....#..........", "................"],
    leap=[".......##.......", "......####......", ".....######.....", "....########....", "...###.##.###...", "..###..##..###..", ".......##.......", "......####......", ".....######.....", "....###..###....", "...###....###...", "................", "..#..........#..", "...###....###...", "......####......", "................"],
    sense=["................", "................", ".....######.....", "...##......##...", "..#....##....#..", ".#...######...#.", "#...##....##...#", "#...#..##..#...#", "#...#..##..#...#", "#...##....##...#", ".#...######...#.", "..#....##....#..", "...##......##...", ".....######.....", "................", "................"],
    heal=["................", "................", "..###......###..", ".#####....#####.", ".######..######.", ".######..######.", ".#####....#####.", ".####......####.", "..####....####..", "...####..####...", "....###..###....", ".....######.....", "......####......", ".......##.......", "................", "................"],
    lightning=[".........####...", "........####....", ".......####.....", "......####......", ".....####.......", "....########....", "...########.....", "......####......", ".....####.......", ".....###........", "....###.........", "....##..........", "...##...........", "...#............", "................", "................"])
TINT = dict(push="white", pull="white", leap="green", sense="yellow", heal="blue", lightning="purple")
for name, rows in ICONS.items():
    px, ramp = np.zeros((16, 16, 4), np.uint8), KYBER[TINT[name]]
    for y in range(16):
        for x in range(16):
            if rows[y][x] == "#":
                up = y == 0 or rows[y - 1][x] != "#"
                low = y == 15 or rows[y + 1][x] != "#"
                px[y, x] = (*ramp[4 if up else 2 if low else 3], 255)
    png(OUT / f"textures/gui/force/{name}.png", px)

# ---- sounds, all of them from sines and noise
RATE = 44100
rng = np.random.default_rng(24)


def t(sec):
    return np.arange(int(RATE * sec)) / RATE


def noise(n, lo, hi):
    f = np.fft.rfft(rng.standard_normal(n))
    k = np.fft.rfftfreq(n, 1 / RATE)
    f[(k < lo) | (k > hi)] = 0
    w = np.fft.irfft(f, n)
    return w / np.abs(w).max()


def tone(freq):
    """A sine whose pitch may change over time."""
    return np.sin(2 * np.pi * np.cumsum(freq) / RATE)


def fade(w, a, b):
    n = len(w)
    return w * np.minimum(1, np.minimum(np.arange(n) / max(1, a * RATE), np.arange(n)[::-1] / max(1, b * RATE)))


def sound(name, w, loud=0.8):
    p = OUT / f"sounds/{name}.ogg"
    p.parent.mkdir(parents=True, exist_ok=True)
    pcm = (w / np.abs(w).max() * loud * 32767).astype("<i2").tobytes()
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-c:a", "libvorbis", "-q:a", "4", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", str(p)], input=pcm, check=True)


def glass(x, freq, fall):
    """A struck crystal: a bell whose overtones do not fit together."""
    return sum(a * np.sin(2 * np.pi * freq * k * x) * np.exp(-x * fall * k ** 0.5) for k, a in ((1, 1), (2.32, 0.6), (4.25, 0.35), (6.63, 0.2)))


def chimes(n, notes, gap, fall):
    out = np.zeros(int(RATE * n))
    for i, f in enumerate(notes):
        a = int(RATE * gap * i)
        out[a:] += glass(t(n)[: len(out) - a], f, fall) * (0.6 + 0.4 * i / len(notes))
    return out


sound("blade_on", fade(chimes(0.8, (330, 415, 494, 622, 831), 0.05, 9), 0.002, 0.3) + 0.5 * fade(noise(int(RATE * 0.8), 80, 500), 0.05, 0.7))
sound("blade_off", fade(chimes(0.7, (831, 622, 494, 330), 0.06, 11), 0.002, 0.3))
x = t(2)  # whole turns of every sine in two seconds, so the loop has no seam
sound("blade_hum", (0.7 + 0.3 * np.sin(2 * np.pi * x)) * np.sin(2 * np.pi * 220 * x) + 0.5 * np.sin(2 * np.pi * 330.5 * x) + (0.25 + 0.25 * np.sin(2 * np.pi * 1.5 * x)) * np.sin(2 * np.pi * 659 * x), 0.5)
x = t(0.4)
sound("blade_swing", fade(noise(len(x), 400, 3500) * np.exp(-((x - 0.14) / 0.07) ** 2) + 0.25 * glass(np.maximum(0, x - 0.1), 988, 14) * (x > 0.1), 0.02, 0.15))
x = t(0.5)
sound("blade_clash", fade(noise(len(x), 1500, 9000) * np.exp(-x * 40) + glass(x, 740, 12) + 0.6 * glass(x, 1109, 15), 0.001, 0.15))
x = t(1.0)
sound("blade_move", fade(1.2 * tone(140 * np.exp(-x * 5) + 38) * np.exp(-x * 5) + 0.8 * noise(len(x), 300, 4000) * np.exp(-((x - 0.12) / 0.1) ** 2) + 0.5 * chimes(1.0, (494, 622, 740, 988), 0.07, 8), 0.003, 0.4))
x = t(0.8)
wind = noise(len(x), 60, 900)
sound("force_push", fade(wind * np.exp(-((x - 0.15) / 0.16) ** 2) + 1.2 * tone(110 * np.exp(-x * 4) + 32) * np.exp(-x * 5), 0.01, 0.3))
sound("force_pull", fade(wind * np.exp(-((x - 0.5) / 0.2) ** 2) + 0.8 * tone(40 + 90 * (x / 0.8) ** 2) * (x / 0.8) ** 2, 0.05, 0.08))
x = t(1.1)
hiss = noise(len(x), 1500, 11000)
gate = np.repeat(rng.random(len(x) // 300 + 1) > 0.55, 300)[: len(x)]
sound("force_lightning", fade(hiss * gate * np.exp(-x * 1.6) + 0.6 * np.sign(tone(58 + 0 * x)) * np.exp(-x * 2) * np.repeat(rng.random(len(x) // 900 + 1), 900)[: len(x)], 0.002, 0.4), 0.7)
x = t(1.6)
sound("force_heal", fade(sum(np.sin(2 * np.pi * f * x) * np.clip((x - d) * 12, 0, 1) * np.exp(-np.maximum(0, x - d) * 2.2) for f, d in ((392, 0), (494, 0.12), (587, 0.24), (784, 0.36))), 0.01, 0.4), 0.6)
sound("force_sense", fade(sum(np.sin(2 * np.pi * f * x + 0.8 * np.sin(2 * np.pi * 5 * x)) * np.exp(-x * 2.4) * a for f, a in ((220, 1), (331, 0.6), (662, 0.3))) + 0.15 * noise(len(x), 200, 900) * np.exp(-x * 3), 0.12, 0.5), 0.6)
sound("holocron", fade(sum(np.sin(2 * np.pi * f * x) * np.clip((x - d) * 8, 0, 1) * np.exp(-np.maximum(0, x - d) * 1.8) for f, d in ((147, 0), (294, 0.1), (440, 0.35), (880, 0.6))) + 0.1 * noise(len(x), 2000, 6000) * np.exp(-((x - 0.5) / 0.3) ** 2), 0.05, 0.5), 0.6)
names = sorted(p.stem for p in (OUT / "sounds").glob("*.ogg"))
save(OUT / "sounds.json", {n: {"subtitle": f"subtitles.sithcompanion.{n}", "sounds": [f"sithcompanion:{n}"]} for n in names})
print(len(names), "sounds:", *names)

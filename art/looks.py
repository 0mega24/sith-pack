#!/usr/bin/env python3
"""The resource packs packs/clear and packs/casings: python3 art/looks.py CLIENT_JAR GTCEU_JAR

Every picture is a changed copy of one from the game, from GregTech or from this mod. Needs Pillow.
"""

import io
import json
import shutil
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OWN = ROOT / "mods/companion/src/main/resources/assets/sithcompanion/textures/block/m"
UMBRAL = {"umbral_casing": 4, "umbral_plate": 4, "umbral_trim": 3, "umbral_ribs": 2} | {f"umbral_edge{i}": 3 for i in (1, 2, 3, 4, "_off")} | {f"umbral_lens{i}": 2 for i in (1, 2, 3, 4)}
# How wide the frame of each casing is
FRAME = {n: 2 for n in ("cftrim1", "cftrim2", "cftrim_off", "cfr", "cfg", "cfv", "cfo", "cfwhite", "inlay_off", "void", "gem1", "gem2", "gem3", "gem_off")}
FRAME |= {f"maw{k}{i}": 2 for k in ("fang", "root") for i in range(1, 6)} | {f"hide{i}": 2 for i in range(1, 6)}
FRAME |= {f"storm{i}": 3 for i in range(1, 9)} | {"storm_line_off": 3} | {f"crglass{i}": 1 for i in range(1, 6)} | {"crownglass_off": 1} | UMBRAL
# The line of light around a part: the color of its tier
LIGHT = {"cftrim1": (196, 140, 255), "cftrim2": (255, 170, 80)}
LIGHT |= {f"storm{i}": c for i, c in enumerate([(255, 170, 60), (150, 180, 220), (240, 150, 190), (90, 140, 255), (80, 240, 170), (220, 220, 220), (220, 110, 255), (255, 90, 90)], 1)}


def picture(z, path):
    return Image.open(io.BytesIO(z.read(path))).convert("RGBA")


def put(pack, path, thing):
    file = ROOT / "packs" / pack / "assets" / path
    file.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(thing, Image.Image):
        thing.save(file)
    else:
        file.write_text(json.dumps(thing, indent=2) + "\n")


def start(pack, text):
    shutil.rmtree(ROOT / "packs" / pack, ignore_errors=True)
    (ROOT / "packs" / pack).mkdir()
    (ROOT / "packs" / pack / "pack.mcmeta").write_text(json.dumps({"pack": {"pack_format": 15, "description": text}}, indent=2) + "\n")


def clear(jar):
    """Shield and totem small and low, the pumpkin see-through"""
    start("clear", "Smaller, lower shield and totem; see-through pumpkin")
    blur = picture(jar, "assets/minecraft/textures/misc/pumpkinblur.png")
    blur.putalpha(blur.getchannel("A").point(lambda v: int(v * 0.4)))
    put("clear", "minecraft/textures/misc/pumpkinblur.png", blur)
    hands = ("firstperson_righthand", "firstperson_lefthand")
    for n in ("shield", "shield_blocking"):
        m = json.loads(jar.read(f"assets/minecraft/models/item/{n}.json"))
        for k in hands:
            m["display"][k]["translation"][1] -= 1.2
            m["display"][k]["scale"] = [round(s * 0.7, 3) for s in m["display"][k]["scale"]]
        put("clear", f"minecraft/models/item/{n}.json", m)
    totem = {"parent": "minecraft:item/generated", "textures": {"layer0": "minecraft:item/totem_of_undying"}}
    totem["display"] = {k: {"rotation": [0, -90 if "right" in k else 90, 25], "translation": [1.13, 2.82, 1.13], "scale": [0.333] * 3} for k in hands}
    put("clear", "minecraft/models/item/totem_of_undying.json", totem)


def field(im, w, deep):
    """The middle of the tile, mirrored outwards over its own edge, so that it goes on into the next block."""
    out = im.copy()
    glass = im.getpixel((7, 8))[3] < 200  # no shine in the middle of clear glass
    a, b = (7, 8) if glass else (w + 2, 13 - w) if deep else (w, 15 - w)
    for y in range(16):
        for x in range(16):
            u, v = (min(max(n if a <= n <= b else 2 * (a if n < a else b) - n, a), b) for n in (x, y))
            out.putpixel((x, y), im.getpixel((u, v)))
    return out


def lit(im, w, color):
    """The innermost ring of the frame in the color of the tier"""
    out = im.copy()
    for y in range(16):
        for x in range(16):
            if min(x, y, 15 - x, 15 - y) == w - 1:
                out.putpixel((x, y), (*color, 255))
    return out


def connected(im, edge, w, deep=False, corners=True, inside=None):
    """Four tiles, as LDLib reads them: no edge, left and right, top and bottom, only the inner corners"""
    middle, sheet = inside or field(im, w, deep), Image.new("RGBA", (32, 32))
    for k in range(4):
        t = middle.copy()
        for y in range(16):
            for x in range(16):
                side, end = not w <= x <= 15 - w, not w <= y <= 15 - w
                if k == 1 and side or k == 2 and end or k == 3 and corners and side and end:
                    t.putpixel((x, y), edge.getpixel((x, 8) if k == 1 else (8, y) if k == 2 else (x, y)))
        sheet.paste(t, (k % 2 * 16, k // 2 * 16))
    return sheet


def casings(gregtech):
    """Blocks of one machine part join into one surface. LDLib does it, it comes with GregTech."""
    start("casings", "Machine plates join with tier light; clearer Fusion Core")
    for n, w in FRAME.items():
        im = Image.open(OWN / f"{n}.png").convert("RGBA")
        edge = lit(im, w, LIGHT[n]) if n in LIGHT else im
        plain = OWN / f"{n}_in.png"  # a skin that joins as it is, without its rim
        plain = Image.open(plain).convert("RGBA") if plain.exists() else None
        at = f"sithcompanion/textures/block/m/{n}"
        put("casings", f"{at}_ctm.png", connected(im, edge, w, n.startswith(("cftrim", "umbral_casing", "umbral_plate", "umbral_trim", "umbral_lens", "umbral_edge")), inside=plain))
        put("casings", f"{at}.png.mcmeta", {"ldlib": {"connection": f"sithcompanion:block/m/{n}_ctm"}})
        put("casings", f"{at}.png", edge)
    # The other casings of GregTech connect already. Its glass keeps a bar in every block, and its frame falls apart on steps: one thin line instead.
    glass = "block/casings/transparent/laminated_glass"
    im = picture(gregtech, f"assets/gtceu/textures/{glass}.png").crop((0, 0, 16, 16))
    pane = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for n in range(16):
        for at in ((n, 0), (n, 15), (0, n), (15, n)):
            pane.putpixel(at, im.getpixel(at))
    put("casings", f"gtceu/textures/{glass}_ctm.png", connected(pane, pane, 1, corners=False))
    put("casings", f"gtceu/textures/{glass}.png", pane)
    put("casings", f"gtceu/textures/{glass}.png.mcmeta", {"ldlib": {"connection": f"gtceu:{glass}_ctm"}})


if __name__ == "__main__":
    clear(zipfile.ZipFile(sys.argv[1]))
    casings(zipfile.ZipFile(sys.argv[2]))

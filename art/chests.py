#!/usr/bin/env python3
"""Draw the chests that know what day it is: one texture for a single chest, two for the halves of a double one.

Usage: python3 art/chests.py     writes mods/companion/src/main/resources/assets/sithcompanion/textures/entity/chest

Every color is a ramp of six tones, dark to light, and every surface has a grain of short strokes, as the chests of the game
have. A painter gets a canvas (tone and ramp for each pixel) for the top, the front, the back or a side.
"""
import colorsys
import math
import random
from pathlib import Path

from PIL import Image, ImageOps

OUT = Path(__file__).resolve().parent.parent / "mods/companion/src/main/resources/assets/sithcompanion/textures/entity/chest"
D, LID, BASE = 14, 5, 10  # how deep a chest is, and how high its lid and its base


def ramp(h, cold=0.62, warm=0.12, span=1.0):
    """Six tones of a color. The dark ones lean to blue or violet, the light ones to yellow, so that they do not look grey."""
    r, g, b = (int(h[i : i + 2], 16) / 255 for i in (0, 2, 4))
    hue, sat, val = colorsys.rgb_to_hsv(r, g, b)
    out = []
    for k, v in enumerate((0.38, 0.56, 0.76, 0.92, 1.08, 1.3)):
        v = 1 + (v - 1) * span
        goal = cold if v < 1 else warm
        way = (goal - hue + 0.5) % 1 - 0.5
        t = (hue + way * abs(v - 1) * 0.12) % 1
        out.append(tuple(int(255 * c) for c in colorsys.hsv_to_rgb(t, min(1, sat * (1.12 if v < 1 else 1 - (v - 1) * 0.9)), min(1, val * v))) + (255,))
    return out


class Side:
    """A surface in tones. tone 3 is the color itself."""

    def __init__(self, w, h, colors, seed):
        self.w, self.h, self.dice = w, h, random.Random(seed)
        self.px = {(x, y): [colors, 3] for x in range(w) for y in range(h)}
        self.top = h == D

    def put(self, x, y, colors, tone):
        if (x, y) in self.px:
            self.px[x, y] = [colors, tone]

    def move(self, x, y, by):
        if (x, y) in self.px:
            self.px[x, y][1] += by

    def grain(self, much=0.3, long=(2, 4), across=True):
        """Strokes of a lighter or a darker tone."""
        for _ in range(int(self.w * self.h * much / 3)):
            x, y, by = self.dice.randrange(self.w), self.dice.randrange(self.h), self.dice.choice((-1, -1, 1))
            for k in range(self.dice.randint(*long)):
                self.move(*((x + k, y) if across else (x, y + k)), by)

    def edges(self, lid=1, base=-1):
        """Light along the rims of the lid, a dark gap below it, a dark foot."""
        for (x, y), p in self.px.items():
            rim = x in (0, self.w - 1)
            if self.top:
                p[1] += lid if rim or y in (0, D - 1) else 0
            elif y < LID:
                p[1] += (lid if y == 0 or rim else 0) - (2 if y == LID - 1 else 0)
            else:
                p[1] += base + (1 if rim else 0) - (1 if y == self.h - 1 else 0) + (1 if y == LID else 0)

    def ribbon(self, colors, bow=True):
        m = self.w // 2
        for y in range(self.h):
            self.put(m - 1, y, colors, 4 + (y % 5 == 1) - (y % 7 == 4))
            self.put(m, y, colors, 3 - (y % 5 == 3))
            self.move(m + 1, y, -1)
        if self.top:
            for x in range(self.w):
                self.put(x, D // 2 - 1, colors, 4 + (x % 5 == 1) - (x % 7 == 4))
                self.put(x, D // 2, colors, 2 + (x % 5 == 3))
                self.move(x, D // 2 + 1, -1)
            if bow:
                self.stamp(m - 4, D // 2 - 3, ("5444.4443", "4233.3324", "43..5..23", "4334543332"[:9], ".33.43.32", ".3..32..2"), colors)
        else:
            for x in (m - 1, m):  # it dips into the gap
                self.move(x, LID - 1, -1)
                self.move(x, self.h - 1, -1)

    def stamp(self, x, y, rows, colors):
        for j, row in enumerate(rows):
            for i, c in enumerate(row):
                if c.isdigit():
                    self.put(x + i, y + j, colors, int(c))

    def image(self):
        im = Image.new("RGBA", (self.w, self.h))
        for at, (colors, tone) in self.px.items():
            im.putpixel(at, colors[max(0, min(5, tone))])
        return im


GOLD, SILVER, WHITE, INK = ramp("e3b437"), ramp("b9c2d0"), ramp("e9e2da", span=0.7), ramp("241c22", span=0.8)
IVORY, FLAME = ramp("e6dcb8", span=0.8), ramp("f59a22", warm=0.16)


def new_year(s, front):
    """A night sky, and fireworks in it."""
    s.grain(0.25)
    for y in range(s.h):
        for x in range(s.w):
            s.move(x, y, -1 if y > s.h * 0.55 else 0)
    burst = ("..4..", ".3.3.", "4.5.4", ".3.3.", "..4..")
    small = (".4.", "353", ".3.")
    at = [(1, 1), (9, 8), (16, 2), (24, 8)] if s.top else [(1, 5), (9, 8), (17, 6), (24, 9)]
    for k, (x, y) in enumerate(at):
        s.stamp(x, y, burst, ramp(("ff5f8f", "ffc93f", "4fd0f0", "8fe06a")[k % 4]))
    for x, y, c in ((9, 1, "ffc93f"), (2, 10, "4fd0f0"), (23, 1, "ff5f8f"), (15, 10, "ffc93f")):
        s.stamp(x, y, small, ramp(c))
    for _ in range(s.w // 2):
        s.put(s.dice.randrange(s.w), s.dice.randrange(s.h), WHITE, 4)
    s.edges()
    s.ribbon(SILVER)


def valentine(s, front):
    """Quilted satin, a heart in every other field."""
    for y in range(s.h):
        for x in range(s.w):
            a, b = (x + y) % 8, (x - y) % 8
            s.move(x, y, -1 if 0 in (a, b) else 1 if a == 1 else 0)
    s.grain(0.12, (1, 2))
    red = ramp("c81f3f")
    for x, y in ((1, 1), (9, 1), (1, 9), (9, 9), (17, 1), (25, 1), (17, 9), (25, 9)) if s.top else ((1, 7), (9, 7), (17, 7), (25, 7)):
        s.stamp(x, y, ("54.43", "45433", ".332.", "..2.."), red)
    s.edges()
    s.ribbon(WHITE)


def patrick(s, front):
    """Green cloth with clovers in the same green."""
    s.grain(0.35)
    leaf, light = ("11.11", "11.11", "..1..", "11.11", "11.11"), ("55.54", "54.44", "..3..", "44.43", "43.33")
    for k, (x, y) in enumerate(((1, 1), (9, 1), (1, 9), (9, 9), (17, 1), (25, 1), (17, 9), (25, 9)) if s.top else ((1, 7), (9, 7), (17, 7), (25, 7))):
        s.stamp(x, y, light if k % 3 == 1 else leaf, ramp("6cc644") if k % 3 == 1 else s.px[0, 0][0])
    s.edges()
    s.ribbon(GOLD)


def fools(s, front):
    """It looks like a chest. It is not a chest."""
    s.grain(0.75, (2, 5))
    frame = ramp("4a3a2c", span=0.8)
    for x, y in s.px:
        if x in (0, s.w - 1) or y in (0, s.h - 1) or not s.top and y in (LID - 1, LID):
            s.put(x, y, frame, 1 + ((x * 3 + y * 5) % 7 < 3) + (y == 0))
    if not front:
        return
    m = s.w // 2
    for x, look in ((m - 5, 1), (m + 2, 0)):
        s.stamp(x, 1, ("454", "343"), IVORY)
        s.put(x + look, 1, ramp("d8a020"), 4)
        s.put(x + look, 2, INK, 0)
        for k in range(3):
            s.move(x + k, 3, -1)
    gum = ramp("7a1626")
    for x in range(1, s.w - 1):  # teeth on the lid and on the base, a dark mouth between them
        for y, gap, tone in ((LID - 1, 2, 5), (LID, 0, 3), (LID + 1, 1, 0), (LID + 2, 1, 4)):
            tooth = x % 3 == 0 if y == LID else x % 3 != gap and y != LID + 1
            s.put(x, y, IVORY if tooth else gum, tone - (tooth and x % 3 == 1) if tooth else 0)


def easter(s, front):
    """A painted egg: bands, zigzags and dots."""
    pink, sun, sky, lilac = (ramp(c, span=0.6) for c in ("f2a0c0", "f6dd7c", "93cdea", "bfa3e6"))
    for x, y in s.px:
        k = y % 14 if s.top else y
        wave = abs(x % 4 - 2)
        if k < 3:
            s.put(x, y, pink, 3 + (k == 0))
        elif k < 6:
            s.put(x, y, sun, 3) if k - 3 >= wave - 1 else s.put(x, y, pink, 2)
        elif k < 9:
            s.put(x, y, sky, 3 - (k == 8))
        elif k < 12:
            s.put(x, y, lilac, 3) if k - 9 >= wave - 1 else s.put(x, y, sky, 2)
        else:
            s.put(x, y, lilac, 2)
        if k == 1 and x % 4 == 1 or k == 7 and x % 4 == 3:
            s.put(x, y, WHITE, 5)
    s.grain(0.3, (1, 3))
    s.edges(1, 0)
    s.ribbon(WHITE)


def sith(s, front):
    """A crate from a star destroyer: steel plates, rivets, red light in the seams."""
    s.grain(0.4, (2, 5))
    red = ramp("f0252a", warm=0.02, cold=0.98)
    for x, y in s.px:
        if x % 7 in (0, 6):
            s.move(x, y, 1 if x % 7 == 0 else -1)
        if x % 7 in (1, 5) and (y in (1, s.h - 2) or not s.top and y == LID + 1):
            s.put(x, y, SILVER, 1)
    for x in range(s.w):
        if s.top:
            for y, tone in ((3, 1), (4, 4), (5, 1), (8, 1), (9, 4), (10, 1)):
                if x % 14 not in (0, 13):
                    s.put(x, y, red, tone + (tone == 4 and x % 7 == 3))
        elif x % 7 in (2, 3, 4):
            for y, tone in ((LID + 3, 1), (LID + 4, 4), (LID + 5, 5 if x % 7 == 3 else 4), (LID + 6, 1)):
                s.put(x, y, red, tone)
    if not s.top:
        for x in range(s.w):
            s.put(x, LID - 2, red, 4 - (x % 5 == 2))
            s.move(x, LID - 3, 1)
    s.edges(1, 0)


def july(s, front):
    """The flag, in folds of cloth, with a gold cord."""
    blue, red = ramp("2b4a9b"), ramp("bf2436")
    for x, y in s.px:
        fold = round(math.sin((x * 0.9 + y * 0.35)) * 0.9)
        if s.top or y < LID:
            s.put(x, y, blue, 3 + fold)
        else:
            s.put(x, y, red if x // 2 % 2 == 0 else WHITE, 3 + fold)
    s.grain(0.15, (1, 3), False)
    rows = range(2, D - 2, 3) if s.top else (2,)
    for k, y in enumerate(rows):
        for x in range(2 + k % 2 * 2, s.w - 1, 4):
            s.stamp(x - 1, y - 1, (".4.", "454", ".3.") if s.top and k % 2 == 0 and x % 8 == 2 else ("...", ".5.", "..."), WHITE)
    s.edges(0, 0)
    for x, y in s.px:
        if s.top and (x in (0, s.w - 1) or y in (0, D - 1)) or not s.top and y in (0, LID - 1):
            s.put(x, y, GOLD, (2 if (x + y) % 3 == 0 else 4) - (y == LID - 1 and not s.top))


def halloween(s, front):
    """The skin of a pumpkin, in ribs."""
    for x, y in s.px:
        k = min((x + 1) % 5, 5 - (x + 1) % 5)
        s.move(x, y, (-2, 0, 1)[k] if s.top or y else 1)
    s.grain(0.3, (2, 4), False)
    s.edges(0, 0)
    vine = ramp("4f7d2c")
    if s.top:
        m = s.w // 2
        s.stamp(m - 3, 4, ("..342.", ".34321", "334221", "234211", ".2211.", "..21.."), vine)
        for x, y in ((m + 3, 8), (m + 4, 9), (m + 4, 10), (m + 5, 11), (m - 4, 5), (m - 5, 4), (m - 5, 3)):
            s.put(x, y, vine, 3)
            s.move(x + 1, y + 1, -1)
    if front:
        m = s.w // 2
        cut = ("...4......4...", "..454....454..", ".34543..34543.")
        s.stamp(m - 7, 1, cut, FLAME)
        mouth = ("4............4", "54.4554.4554.5", "35454455445453", ".354.4554.453.", "...3443443....")
        s.stamp(m - 7, LID + 2, tuple(r[:14] for r in mouth), FLAME)
        for (x, y), p in list(s.px.items()):  # the thick rim of the cut, dark above and left
            if p[0] is not FLAME and any(s.px.get(q, (0,))[0] is FLAME for q in ((x, y + 1), (x + 1, y))):
                s.put(x, y, p[0], 0)


def thanksgiving(s, front):
    """A basket under a checked cloth, with the last leaves on it."""
    rust, sand = ramp("b4521e"), ramp("d9b06a")
    for x, y in s.px:
        if s.top or y < LID:
            a, b = x % 6 < 3, y % 6 < 3
            s.put(x, y, rust if a or b else sand, (2 if a and b else 4) if a or b else 3)
            s.move(x, y, -((x + y) % 2) if a != b else 0)
        else:
            up = (x // 3 + (y - LID) // 2) % 2
            s.put(x, y, sand, (4 if up else 2) - (y - LID) % 2 - (x % 3 == 2))
    s.grain(0.12, (1, 2))
    if s.top:
        for k, (x, y) in enumerate(((1, 2), (8, 7), (17, 2), (24, 8))):
            c = ramp(("e39a22", "8f2418", "d9691e", "c8b030")[k])
            s.stamp(x, y, (".4.4.", "35453", ".343.", "..2..", "..1.."), c)
            for i in range(1, 4):
                s.move(x + i + 1, y + 4, -1)
    elif s.w > 0:
        for x in range(s.w):  # the hem of the cloth hangs over
            s.put(x, LID, rust if x % 6 < 3 else sand, 2) if x % 3 else None
    s.edges(1, 0)


# the color of the paper, its painter, the lock
LOOKS = {
    "new_year": ("27306e", new_year, GOLD),
    "valentine": ("ee8fab", valentine, ramp("c81f3f")),
    "patrick": ("2c7a36", patrick, GOLD),
    "fools": ("a8763c", fools, ramp("e0506a")),
    "easter": ("f2a0c0", easter, ramp("f08ab0")),
    "sith": ("4a4c57", sith, SILVER),
    "july": ("2b4a9b", july, GOLD),
    "halloween": ("dc741a", halloween, ramp("5d8433")),
    "thanksgiving": ("d9b06a", thanksgiving, ramp("8a5a2c")),
}


def face(look, w, h, front=False, seed=0):
    """One side of a chest, or its top, the right way up."""
    s = Side(w, h, ramp(look[0]), seed)
    look[1](s, front)
    return s.image()


def inside(look, w, floor):
    s = Side(w, D, ramp(look[0]), 9)
    s.grain(0.4)
    for (x, y), p in s.px.items():
        p[1] -= 1 if x in (1, w - 2) or y in (1, D - 2) else 3
    im = s.image()
    if floor:
        im.paste((0, 0, 0, 255), (2, 2, w - 2, D - 2))
    return im


def sheet(look, half=None):
    """The picture as the game wants it: sides upside down, the inside of the lid left of its top."""
    w = 15 if half else 14
    whole = 30 if half else 14
    top, front = face(look, whole, D, seed=1), face(look, whole, LID + BASE, True, 2)
    back, side = face(look, whole, LID + BASE, seed=3), face(look, D, LID + BASE, seed=4)
    if half:  # on the top and the back the right half comes first
        k = 0 if half == "right" else 15
        top, back = top.crop((k, 0, k + 15, D)), back.crop((k, 0, k + 15, LID + BASE))
        front = front.crop((15 - k, 0, 30 - k, LID + BASE))
    im = Image.new("RGBA", (64, 64))
    im.paste(inside(look, w, False), (D, 0))
    im.paste(top, (D + w, 0))
    im.paste(ramp(look[0])[1], (D, LID + D, D + w, LID + 2 * D))
    im.paste(inside(look, w, True), (D + w, LID + D))
    for one in (side, back, front):  # the lid sinks one pixel into the base, so both draw this row: two pictures of it would flicker
        one.paste(one.crop((0, LID - 1, one.width, LID)), (0, LID))
    for x, one in ((0, side), (D, back), (D + w, side), (2 * D + w, front)):
        im.paste(ImageOps.flip(one.crop((0, 0, one.width, LID))), (x, D))
        im.paste(ImageOps.flip(one.crop((0, LID, one.width, LID + BASE))), (x, LID + 2 * D))
    for y, row in enumerate((".4422.", "143413", "243423", "243423", "354534")):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), look[2][int(c)])
    return im


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name, look in LOOKS.items():
        for half in (None, "left", "right"):
            sheet(look, half).save(OUT / f"{name}{'_' + half if half else ''}.png", optimize=True)
    print(len(LOOKS), "looks in", OUT)

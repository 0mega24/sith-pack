"""How a page looks: a frame of real blocks, dark rooms, and builds photographed in the game.

The block textures come from the game folder (its mods and the 1.20.1 client). They are not in this repo. The builds are
in art/scenes, cut out of screenshots.
"""

import io
import json
import random
import zipfile
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageDraw, ImageEnhance, ImageFilter, ImageFont

HERE = Path(__file__).resolve().parent
SCENES = HERE.parent / "art/scenes"
PX, TILE = 64, 16  # art pixels for one step, and for one block of the first, small picture
INK, PALE = (14, 8, 10), (243, 232, 210)

# side = the posts, wall = behind everything, top = behind the title, room = the back wall of a room. grow = plants on the frame, crown = leaves on the title board
THEMES = {line.split()[0]: dict(p.split("=") for p in line.split()[1:]) for line in (HERE / "themes.txt").read_text().splitlines() if line and line[0] != "#"}


class Textures:
    def __init__(self, game):
        self.zips = {}
        for jar in sorted(Path(game).glob("mods/*.jar")) + sorted(Path(game).glob("client*.jar")):
            z = zipfile.ZipFile(jar)
            for name in z.namelist():
                if name.startswith("assets/") and "/textures/" in name and name.endswith(".png"):
                    self.zips.setdefault(name, z)

    @lru_cache(None)
    def tile(self, name):
        """botania:livingwood_log or, for a deeper path, gtceu:casings/solid/x. "~" at the end turns it by 90 degrees."""
        mod, _, path = name.rstrip("~").partition(":")
        full = f"assets/{mod}/textures/block/{path}.png"
        im = Image.open(io.BytesIO(self.zips[full].read(full))).convert("RGBA")
        im = im.crop((0, 0, im.width, im.width)).resize((TILE, TILE), 0)
        if path in ("vine", "grass_block_top") or path.endswith("oak_leaves"):
            im = Image.composite(Image.blend(im, Image.new("RGBA", im.size, (84, 140, 64, 255)), 0.6), im, im.getchannel("A"))
        return im.rotate(90) if name.endswith("~") else im


@lru_cache(None)
def scene(name):
    return Image.open(SCENES / f"{name}.webp").convert("RGBA")


def dim(im, box, k):
    im.paste(ImageEnhance.Brightness(im.crop(box)).enhance(k), box[:2])


def shade(im, box, n=6, k=0.5):
    """The soft shadow that blocks have next to a wall."""
    x0, y0, x1, y1 = box
    o = Image.new("L", im.size, 0)
    d = ImageDraw.Draw(o)
    for i in range(n):
        d.rectangle((x0 + i, y0 + i, x1 - i - 1, y1 - i - 1), None, int(330 * k * (1 - i / n)))
    im.paste((0, 0, 0), (0, 0), o)


def fill(im, tex, box, names, seed=1):
    r, tiles = random.Random(seed), [tex.tile(n) for n in names.split(",")]
    for y in range(int(box[1]), int(-(-box[3] // 1))):
        for x in range(int(box[0]), int(-(-box[2] // 1))):
            t = tiles[0] if r.random() < 0.8 else r.choice(tiles)
            im.paste(t, (x * TILE, y * TILE), t)


def wall(tex, theme, width, height, banner):
    """The whole page in small pixels: posts, beam, title board and the dark wall."""
    w, h = int(width), int(-(-height // 1))
    im = Image.new("RGB", (w * TILE, h * TILE))
    fill(im, tex, (0, 0, w, h), theme["wall"], 2)
    dim(im, (0, 0, *im.size), 0.36)
    fill(im, tex, (1, 0, w - 1, banner), theme["top"], 1)
    board = (TILE, 0, (w - 1) * TILE, banner * TILE)
    dim(im, board, 0.52)
    shade(im, board)
    for y in range(h):
        for x in (0, w - 1):
            im.paste(tex.tile(theme["side"]), (x * TILE, y * TILE))
    for x in range(1, w - 1):
        im.paste(tex.tile(theme["side"] + "~"), (x * TILE, (h - 1) * TILE))
    for x, y in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        im.paste(tex.tile(theme["corner"]), (x * TILE, y * TILE))
    shade(im, (TILE, banner * TILE, (w - 1) * TILE, (h - 1) * TILE), 8, 0.6)
    if "crown" in theme:
        for x in (1, 2, w - 3, w - 2):
            im.paste(tex.tile(theme["crown"]), (x * TILE, 0), tex.tile(theme["crown"]))
    if "grow" in theme:
        r, plants = random.Random(8), [tex.tile(n) for n in theme["grow"].split(",")]
        for x in range(1, w - 1):
            if r.random() < 0.6:
                im.paste(plants[0], (x * TILE, banner * TILE), plants[0])
        for y in range(1, h - 1):
            for x in (0, w - 1):
                if r.random() < 0.35:
                    im.paste(plants[0], (x * TILE, y * TILE), plants[0])
        for x in range(1, w - 1):
            if len(plants) > 1 and min(x, w - 1 - x) < 5 and r.random() < 0.7:
                p = r.choice(plants[1:])
                im.paste(p, (x * TILE, (h - 2) * TILE), p)
    return im


def room(im, tex, theme, box, light=True):
    """A place for a build: a wall with light on it. Without light it is a calm board for quests."""
    x0, y0, x1, y1 = (round(v * TILE) for v in box)
    w, h = x1 - x0, y1 - y0
    r = Image.new("RGB", (w + TILE, h + TILE))
    fill(r, tex, (0, 0, w / TILE + 1, h / TILE + 1), theme["room"], 3)
    r = r.crop((0, 0, w, h))
    if light:
        m = Image.new("L", (w, h), 20)
        ImageDraw.Draw(m).ellipse((w * 0.1, -h * 0.1, w * 0.9, h * 1.05), fill=130)
        m = m.filter(ImageFilter.GaussianBlur(min(w, h) // 5))
    else:
        m = Image.new("L", (w, h), 34)
    im.paste(Image.composite(r, Image.new("RGB", (w, h), (11, 10, 14)), m), (x0, y0))
    edge = tuple(int(c * 0.55) for c in color(theme["color"]))
    ImageDraw.Draw(im).rectangle((x0, y0, x1 - 1, y1 - 1), None, edge)


def glow(im, box):
    """Light on the wall behind a build."""
    x0, y0, x1, y1 = (round(v * TILE) for v in box)
    m = Image.new("L", im.size, 0)
    ImageDraw.Draw(m).ellipse((x0 - TILE, y0 - TILE // 2, x1 + TILE, y1 + TILE // 2), fill=150)
    im.paste(ImageEnhance.Brightness(im).enhance(2.0), (0, 0), m.filter(ImageFilter.GaussianBlur(TILE * 2)))


def color(text):
    return tuple(int(text[i : i + 2], 16) for i in (1, 3, 5))


def place(im, name, box, px):
    """A build as large as the box lets it be, with a shadow behind it."""
    cut = scene(name)
    x0, y0, x1, y1 = (v * px for v in box)
    k = min((x1 - x0) / cut.width, (y1 - y0) / cut.height)
    cut = cut.resize((int(cut.width * k), int(cut.height * k)), Image.LANCZOS)
    x, y = int((x0 + x1 - cut.width) / 2), int((y0 + y1 - cut.height) / 2)
    shadow = Image.new("L", im.size, 0)
    shadow.paste(cut.getchannel("A").point(lambda v: v * 160 // 255), (x, y + px // 5))
    im.paste((4, 4, 6), (0, 0), shadow.filter(ImageFilter.GaussianBlur(px / 4)))
    im.paste(cut, (x, y), cut)


@lru_cache(None)
def font(size):
    return ImageFont.truetype(str(HERE / "font/Monocraft.ttf"), size)


def text(d, xy, words, size, fill=PALE, line=2, anchor="mm"):
    d.text(xy, words, fill, font(size), anchor, stroke_width=line, stroke_fill=INK)

"""How a page looks: a wall and a build, both made of blocks in the game and photographed with shaders.

art/walls has one wall for each chapter: 23 blocks wide and 22 high, seen from the front. art/scenes has the builds, cut out.
"""

from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageEnhance, ImageFilter, ImageFont, ImageStat

HERE = Path(__file__).resolve().parent
ART = HERE.parent / "art"
PX, TILE = 64, 32  # pixels of a block in the page, and in the photograph of the wall
JOINT = 31.1  # pixels from one joint of the wall to the next: it stands a little behind the frame
INK, PALE = (14, 8, 10), (243, 232, 210)

@lru_cache(None)
def scene(name):
    return Image.open(ART / f"scenes/{name}.webp").convert("RGBA")


def wall(name, width, height, banner):
    """The wall of a chapter for one page. A page that is smaller loses rows and columns from the middle, at the joints."""
    im = Image.open(ART / f"walls/{name}.webp").convert("RGB")
    for size in (int(width), int(-(-height // 1))):  # columns, then rows
        im = im.transpose(Image.Transpose.TRANSPOSE)
        cut = round((im.height / TILE - size) * JOINT)
        h = im.height - cut
        fade = Image.linear_gradient("L").resize((im.width, h // 2))  # both halves lie joint on joint, so one can melt into the other
        mask = Image.new("L", (im.width, h), 255)
        mask.paste(0, (0, 0, im.width, h // 4))
        mask.paste(fade, (0, h // 4))
        out = Image.composite(im.crop((0, cut, *im.size)), im.crop((0, 0, im.width, h)), mask)
        im = out.resize((im.width, size * TILE), Image.LANCZOS)
    # one color all over the wall: a patch of other blocks stays, but quiet. The frame keeps its colors
    m = Image.new("L", im.size, 0)
    ImageDraw.Draw(m).rectangle((TILE * 2, TILE * (banner + 1.5), im.width - TILE * 2, im.height - TILE * 2), 140)
    m = m.filter(ImageFilter.GaussianBlur(TILE))
    mean = Image.new("RGB", im.size, tuple(int(v) for v in ImageStat.Stat(im, m).mean))
    im.paste(ImageChops.subtract(ImageChops.add(im, mean), im.filter(ImageFilter.GaussianBlur(TILE))), (0, 0), m)
    # calm behind the quests and the title, bright at the frame. A bright wall gets darker than a dark one
    calm = min(145, int(145 * 62 / ImageStat.Stat(im.convert("L"), m).mean[0]))
    m = Image.new("L", im.size, 255)
    d = ImageDraw.Draw(m)
    d.rectangle((TILE * 2, TILE * (banner + 1.5), im.width - TILE * 2, im.height - TILE * 2), calm)
    d.rectangle((TILE * 2, TILE * 0.9, im.width - TILE * 2, TILE * (banner - 0.2)), 150)
    m = m.filter(ImageFilter.GaussianBlur(TILE))
    return ImageChops.multiply(im, Image.merge("RGB", (m, m, m)))


def room(im, color, box):
    """A calm board for quests: darker glass on the wall."""
    x0, y0, x1, y1 = (round(v * TILE) for v in box)
    im.paste(ImageEnhance.Brightness(im.crop((x0, y0, x1, y1))).enhance(0.5), (x0, y0))
    ImageDraw.Draw(im).rectangle((x0, y0, x1 - 1, y1 - 1), None, tuple(int(c * 0.55) for c in color))


def shade(im, spots):
    """A lamp or a bright block behind a quest goes dim, so that the name stays readable. A dark wall does not change."""
    m = Image.new("L", im.size, 0)
    for x, y in spots:
        ImageDraw.Draw(m).rectangle([int(v * TILE) for v in (x - 1.1, y - 0.6, x + 1.1, y + 1.2)], 255)
    light = im.convert("L").filter(ImageFilter.GaussianBlur(TILE / 3)).point(lambda v: min(255, 60 * 255 // max(v, 60)))
    im.paste(ImageChops.multiply(im, Image.merge("RGB", (light,) * 3)), (0, 0), m.filter(ImageFilter.GaussianBlur(TILE / 2)))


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


def few_colors(im, boxes):
    """A page with 256 colors. The builds count four times: they are small, and have most of the colors."""
    crops = [im.crop(tuple(int(v * PX) for v in box)) for box in boxes] * 3
    sample = Image.new("RGB", (im.width, im.height + sum(c.height for c in crops)))
    y = 0
    for c in [im, *crops]:
        sample.paste(c, (0, y))
        y += c.height
    return im.quantize(palette=sample.quantize(256, kmeans=1), dither=Image.Dither.NONE)


@lru_cache(None)
def font(size):
    return ImageFont.truetype(str(HERE / "font/Monocraft.ttf"), size)


def text(d, xy, words, size, fill=PALE, line=2, anchor="mm"):
    d.text(xy, words, fill, font(size), anchor, stroke_width=line, stroke_fill=INK)

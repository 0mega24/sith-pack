#!/usr/bin/env python3
"""Draw the three quest coin textures (16x16) and a 16x scaled preview.

Usage: python3 -I kubejs/coins.py kubejs/assets/kubejs/textures/item PREVIEW_PNG
"""
import struct
import sys
import zlib
from pathlib import Path

PALETTES = {
    # outline, shadow, face, light, highlight
    "bronze": ("#3b200c", "#7a4220", "#b06a35", "#d99a5e", "#f5cf9b"),
    "silver": ("#2f333a", "#6f7782", "#a9b2bd", "#d6dde6", "#ffffff"),
    "gold": ("#4d3200", "#a86f0c", "#e3ad26", "#ffd95a", "#fff4b8"),
}
# Emblems engraved in the middle: a pip, a star, a crown.
GLYPHS = {
    "bronze": ["..#..", ".###.", "#####", ".###.", "..#.."],
    "silver": ["...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#."],
    "gold": ["#..#..#", "##.#.##", "#######", "#######", ".#####."],
}


def rgb(h):
    return tuple(int(h[i : i + 2], 16) for i in (1, 3, 5))


def coin(name):
    outline, shadow, face, light, hi = map(rgb, PALETTES[name])
    px = [[None] * 16 for _ in range(16)]
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d > 7.3:
                continue
            if d > 6.4:
                c = outline
            elif d > 5.2:  # rim: lit on the top left, dark on the bottom right
                c = light if (x - cx) + (y - cy) < 0 else shadow
            else:
                c = face
            px[y][x] = c
    glyph = GLYPHS[name]
    ox, oy = (16 - len(glyph[0])) // 2, (16 - len(glyph)) // 2
    for gy, row in enumerate(glyph):
        for gx, ch in enumerate(row):
            if ch == "#":
                x, y = ox + gx, oy + gy
                px[y][x] = shadow  # engraved: dark cut with a lit lower edge
    for gy, row in enumerate(glyph):
        for gx, ch in enumerate(row):
            if ch == "#" and px[oy + gy + 1][ox + gx + 1] == face:
                px[oy + gy + 1][ox + gx + 1] = light
    for x, y in ((4, 3), (3, 4), (5, 3), (3, 5)):  # shine on the rim
        px[y][x] = hi
    return px


def png(path, px, scale=1):
    h, w = len(px) * scale, len(px[0]) * scale
    raw = b""
    for y in range(h):
        raw += b"\0"
        for x in range(w):
            c = px[y // scale][x // scale]
            raw += bytes((*c, 255)) if c else b"\0\0\0\0"

    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))

    ihdr = struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    Path(path).write_bytes(data)


if __name__ == "__main__":
    out, preview = Path(sys.argv[1]), sys.argv[2]
    coins = {n: coin(n) for n in PALETTES}
    for n, px in coins.items():
        png(out / f"{n}_coin.png", px)
    gap = [[None] * 2 for _ in range(16)]
    row = [sum((coins[n][y] + gap[y] for n in PALETTES), []) for y in range(16)]
    png(preview, row, 12)

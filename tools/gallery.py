#!/usr/bin/env python3
"""Turn the pictures of `/devkit book` into docs/quest-book.md: python3 tools/gallery.py GAME     (needs Pillow)

A picture is one page as a player sees it, without the chapter list on the left.
"""

import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "docs/images/pages"
SIZE = (1120, 800)


def pages():
    for f in sorted((ROOT / "quests").glob("[0-9]*.txt")):
        name, number = None, 0
        for line in f.read_text().splitlines():
            part = [p.strip() for p in re.split(r" \|(?= |$)", line)]
            if line.startswith("# "):
                name, title = part[0][2:], part[1]
            elif line.startswith("== "):
                number += 1
                yield name, title, number, part[0][3:], part[2]


def crop(im):
    """The page is the widest block that is not the dim world behind the book."""
    w, h = im.size
    side = round(w * 0.07)
    return im.crop((side, 0, w - side, h))


def main(game):
    shots = {p.stem.split("_", 1)[1]: p for p in (game / "screenshots/devkit/book").glob("*.png")}
    OUT.mkdir(parents=True, exist_ok=True)
    text = ["# The quest book, page by page", "", "Every page of the book, as it looks in the game before the first quest is done.", ""]
    last, row, missing = None, [], []

    def flush():
        if row:
            text.extend(["| | |", "|---|---|"])
            for i in range(0, len(row), 2):
                text.append("| " + " | ".join((row[i : i + 2] + [""])[:2]) + " |")
            text.append("")
            row.clear()

    for name, title, number, page, sub in pages():
        key = f"{name.lower()}_{number}"
        if name != last:
            flush()
            text.extend([f"## {name}: {title}", ""])
            last = name
        if key not in shots:
            missing.append(key)
            continue
        im = crop(Image.open(shots[key]).convert("RGB"))
        im.thumbnail(SIZE, Image.LANCZOS)
        im.save(OUT / f"{key}.webp", quality=72, method=6)
        row.append(f"![{page}: {sub}](images/pages/{key}.webp)<br>**{page}**")
    flush()
    (ROOT / "docs/quest-book.md").write_text("\n".join(text))
    print(f"{len(shots)} pictures", "missing: " + " ".join(missing) if missing else "")


main(Path(sys.argv[1]))

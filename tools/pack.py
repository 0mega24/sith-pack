#!/usr/bin/env python3
"""Write pack/ (a packwiz pack) from a Prism Launcher instance.

Usage: pack.py INSTANCE_MINECRAFT_DIR, then `packwiz refresh` in pack/.

Prism keeps its mod index in packwiz format, so a mod is one small file with a link and a hash.
Edit mods and configs in the instance, run this, look at the diff, push.
"""
import re
import shutil
import sys
import tomllib
from pathlib import Path

HERE = Path(__file__).parent
PACK = HERE.parent / "pack"
# Caches, dumps and the settings each player picks for themselves.
SKIP = shutil.ignore_patterns("cache", "__pycache__", "exported", "*.bak", "*.log", "jei", "spark", "oculus.properties", "embeddium-*", "resourceful-config-web.json", "README.txt")


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    game = Path(sys.argv[1])
    client = {x.split("#")[0].strip() for x in (HERE / "client-only.txt").read_text().splitlines()} - {""}
    mirror = dict(x.split() for x in (HERE / "mirrors.txt").read_text().splitlines() if x and x[0] != "#")
    shutil.rmtree(PACK / "mods", ignore_errors=True)
    (PACK / "mods").mkdir(parents=True)
    known = set()
    for f in sorted((game / "mods/.index").glob("*.pw.toml")):
        text = f.read_text()
        slug = f.name.removesuffix(".pw.toml")
        known.add(tomllib.loads(text)["filename"])
        text = re.sub(r"(?m)^\[\[x-prismlauncher.*?(?=^\[(?!\[x-prism)|\Z)", "", text, flags=re.S)
        text = re.sub(r"(?m)^x-prismlauncher.*\n", "", text)
        # Prism's own side value is wrong for many mods, and packwiz would then leave them out.
        text = re.sub(r"(?m)^side = .*", f"side = '{'client' if slug in client else 'both'}'", text)
        text = re.sub(r"(?m)^url = ''\n", "", text)
        # Prism names the wrong hash kind for a few mods; the length tells which one it is.
        size = {32: "md5", 40: "sha1", 64: "sha256", 128: "sha512"}
        text = re.sub(r"hash = '(\w+)'\nhash-format = '(?!murmur2)\w+'", lambda m: f"hash = '{m[1]}'\nhash-format = '{size[len(m[1])]}'", text)
        if slug in mirror:
            text = text.replace("mode = 'metadata:curseforge'", f"mode = 'url'\nurl = '{mirror[slug]}'").split("[update")[0]
        tomllib.loads(text)
        (PACK / "mods" / f.name).write_text(text.strip() + "\n")
    for d in ("config", "defaultconfigs", "kubejs"):
        shutil.rmtree(PACK / d, ignore_errors=True)
        shutil.copytree(game / d, PACK / d, ignore=SKIP)
    print(f"{len(known)} mods")
    for jar in sorted({p.name for p in (game / "mods").glob("*.jar")} - known):
        print("no download link, add by hand:", jar)


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Our resource packs, written to out/packs: python3 tools/respack.py

Each folder in packs/ is one pack, for the menu of the client. The server pack is all of them together with our own item
textures and names, and the server sends it to everybody who joins. tools/release.py puts them online.
"""

import hashlib
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "out/packs"
OWN = [ROOT / "pack/kubejs/assets", ROOT / "mods/companion/src/main/resources/assets"]
META = {"pack": {"pack_format": 15, "description": "The look of the Sithcraft server"}}


def tree(base):
    return {f"assets/{p.relative_to(base)}": p for p in sorted(base.rglob("*")) if p.is_file()}


def write(name, meta, chosen):
    """The same input gives the same bytes on every computer: no dates and no compression."""
    OUT.mkdir(parents=True, exist_ok=True)
    entries = {"pack.mcmeta": meta, "pack.png": (ROOT / "art/icon.png").read_bytes()} | {n: p.read_bytes() for n, p in chosen.items()}
    with zipfile.ZipFile(OUT / f"{name}.zip", "w", zipfile.ZIP_STORED) as z:
        for n in sorted(entries):
            z.writestr(zipfile.ZipInfo(n), entries[n])
    return OUT / f"{name}.zip"


def build():
    """The packs of the client, and the one of the server"""
    # The guide and the pictures behind the quests are large, and every client has them.
    all_ = {n: p for base in OWN for n, p in tree(base).items() if any(f"/{d}/" in n for d in ("lang", "models", "textures")) and "/guides/" not in n and "/quests/" not in n}
    sets = []
    for folder in sorted((ROOT / "packs").iterdir()):
        files = tree(folder / "assets")
        all_ |= files
        sets.append(write(f"sithcraft-{folder.name}", (folder / "pack.mcmeta").read_bytes(), files))
    return sets, write("sithcraft-server", json.dumps(META).encode(), all_)


def sha1(path):
    return hashlib.sha1(path.read_bytes()).hexdigest()


if __name__ == "__main__":
    sets, server = build()
    for p in (*sets, server):
        print(f"{p.stat().st_size / 1e6:6.2f} MB  {sha1(p)}  {p.stem}")

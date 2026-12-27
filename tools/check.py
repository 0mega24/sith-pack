#!/usr/bin/env python3
"""Is pack/ ready for players? python3 tools/check.py [TAG]

The index must fit the files, and each download of our own must be there with the right hash. With a TAG of an earlier
version it also stops when something is gone that a world or a player's progress still uses.
"""

import hashlib
import re
import subprocess
import sys
import tomllib
import urllib.request
from pathlib import Path

import respack

ROOT = Path(__file__).resolve().parent.parent
PACK = ROOT / "pack"
QUEST = re.compile(r'^\t\t\tid: "([0-9A-F]+)"', re.M)
ITEM = re.compile(r"event\.create\('([a-z0-9_]+)'")


def sha(data):
    return hashlib.sha256(data).hexdigest()


def used(files):
    """What a saved world knows of the pack: quests, items and mods. files: name -> text"""
    out = {"quest": set(), "item": set(), "mod": set()}
    for name, text in files:
        if "/quests/chapters/" in name:
            out["quest"] |= set(QUEST.findall(text.partition("\n\tquests: [")[2]))  # the links before it hold no progress
        elif "/startup_scripts/" in name:
            out["item"] |= set(ITEM.findall(text))
        elif name.startswith("pack/mods/") and "side = 'client'" not in text.replace('"', "'"):  # those add no blocks
            out["mod"].add(Path(name).name.removesuffix(".pw.toml"))
    return out


def git(*args):
    return subprocess.run(["git", "-C", ROOT, *args], check=True, capture_output=True, text=True).stdout


def main(tag=None):
    errors = []
    pack = tomllib.loads((PACK / "pack.toml").read_text())
    index = (PACK / "index.toml").read_bytes()
    if pack["index"]["hash"] != sha(index):
        errors.append("pack.toml does not fit index.toml")
    listed = {f["file"]: f["hash"] for f in tomllib.loads(index.decode())["files"]}
    skip = {"pack.toml", "index.toml", ".packwizignore"}
    there = {p for p in git("ls-files", "-co", "--exclude-standard", "pack").splitlines() if (ROOT / p).exists()}
    there = {p.removeprefix("pack/") for p in there if not p.endswith(".py")} - skip
    stale = {
        "not in the index": there - listed.keys(),
        "in the index, but gone": listed.keys() - there,
        "changed after the last refresh": {f for f in there & listed.keys() if sha((PACK / f).read_bytes()) != listed[f]},
    }
    errors += [f"{len(v)} files {k}: {', '.join(sorted(v)[:5])}" for k, v in stale.items() if v]
    for f in sorted(PACK.glob("*/*.pw.toml")):
        d = tomllib.loads(f.read_text())["download"]
        if "0mega24/sithcraft" in d.get("url", ""):
            try:
                with urllib.request.urlopen(d["url"], timeout=60) as r:
                    if hashlib.new(d["hash-format"], r.read()).hexdigest() != d["hash"]:
                        errors.append(f"{f.name}: the download has another hash")
            except OSError as e:
                errors.append(f"{f.name}: {e}")
    if old := respack.stale():
        errors.append(f"{', '.join(old)}: art, names or packs/ changed, run make packs")
    if tag:
        names = [n for n in git("ls-tree", "-r", "--name-only", tag, "pack").splitlines() if re.search(r"/quests/chapters/|/startup_scripts/|^pack/mods/", n)]
        old = used((n, git("show", f"{tag}:{n}")) for n in names)
        new = used((str(p.relative_to(ROOT)), p.read_text()) for p in PACK.rglob("*") if p.suffix in {".snbt", ".js", ".toml"} and p.is_file())
        for kind in old:
            if gone := sorted(old[kind] - new[kind]):
                errors.append(f"{len(gone)} {kind}s of {tag} are gone: {' '.join(gone[:12])}")
    if "maxThreads = 1\n" not in (PACK / "config/fml.toml").read_text():
        errors.append("fml.toml: maxThreads must stay 1, Mekanism and its addons lock each other up when mods load in parallel")
    print("\n".join(errors) or "ok")
    return bool(errors)


sys.exit(main(*sys.argv[1:]))

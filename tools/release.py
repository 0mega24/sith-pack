#!/usr/bin/env python3
"""One version of the pack with the mods and resource packs we build ourselves.

usage: release.py files [URL]   put it all in out/release. With a URL the links point there, to try it before a release
       release.py publish       put out/release online: the GitHub release for the server, then the branch for the players

pack/ on main has no links to our own files. They are written here, into a commit beside main that has the tag.
A file that is the same as in the last version keeps its old link, so nobody downloads it again.
"""

import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import time
import tomllib
import urllib.request
from pathlib import Path

import respack

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "out/release"
REPO = "https://github.com/0mega24/sithcraft"
MODS = {"companion": ("sithcompanion", "Sith Companion"), "justdirethings": ("just-dire-things", "Just Dire Things"), "modularbees": ("modular-bees", "Modular Bees")}
PLAYERS = "refs/heads/release"  # the branch that the launchers read
BOT = ("-c", "user.name=github-actions[bot]", "-c", "user.email=41898282+github-actions[bot]@users.noreply.github.com")


def git(*args, **more):
    return subprocess.run(["git", *args], cwd=ROOT, check=True, stdout=subprocess.PIPE, text=True, **more).stdout.strip()


def version():
    return tomllib.loads((ROOT / "pack/pack.toml").read_text())["version"]


def notes():
    part = re.search(rf"^## {re.escape(version())}\n(.*?)(?=^## |\Z)", (ROOT / "CHANGELOG.md").read_text(), re.M | re.S)
    return part[1].strip() if part and part[1].strip() else sys.exit(f"CHANGELOG.md says nothing about {version()}")


def before(name):
    """A file as the last version had it, or nothing."""
    tags = git("tag", "-l", "v*", "--sort=-version:refname").split()
    last = next((t for t in tags if t != f"v{version()}"), None)
    done = last and subprocess.run(["git", "show", f"{last}:{name}"], cwd=ROOT, capture_output=True, text=True)
    return done.stdout if done and done.returncode == 0 else ""


def files(base):
    text = notes()
    shutil.rmtree(OUT, ignore_errors=True)
    (OUT / "files").mkdir(parents=True)
    shutil.copytree(ROOT / "pack", OUT / "pack", ignore=shutil.ignore_patterns("*.py", "__pycache__"))
    (OUT / "notes.md").write_text(text + "\n")
    made = []

    def put(name, file, sha, link):
        old = before(name)
        if sha not in old:
            shutil.copy(file, OUT / "files")
        (OUT / name).parent.mkdir(exist_ok=True)
        (OUT / name).write_text(old if sha in old else link)
        made.append(name)
        print(f"{'same' if sha in old else 'new ':4}  {file.name}")

    def toml(file, title, side, kind, sha):
        return f'''filename = "{file.name}"
name = "{title}"
side = "{side}"

[download]
url = "{base}/{file.name}"
hash-format = "{kind}"
hash = "{sha}"
'''

    for folder, (link, title) in MODS.items():
        jars = [j for j in (ROOT / "mods" / folder / "build/libs").glob("*.jar") if not j.stem.endswith(("-sources", "-javadoc"))]
        if folder == "companion":
            jars = [j for j in jars if j.stem.endswith(f"-{version()}")]
        if len(jars) != 1:
            sys.exit(f"mods/{folder}: {len(jars)} jars instead of one, run make jars")
        sha = hashlib.sha256(jars[0].read_bytes()).hexdigest()
        put(f"pack/mods/{link}.pw.toml", jars[0], sha, toml(jars[0], title, "both", "sha256", sha))
    sets, server = respack.build()
    for p in sets:
        put(f"pack/resourcepacks/{p.stem}.pw.toml", p, respack.sha1(p), toml(p, p.stem, "client", "sha1", respack.sha1(p)))
    put("pack/server-pack.properties", server, respack.sha1(server), f"""# These lines go into the server.properties of the server. Written by tools/release.py.
resource-pack={base}/{server.name}
resource-pack-sha1={respack.sha1(server)}
require-resource-pack=true
""")
    subprocess.run(["packwiz", "refresh"], cwd=OUT / "pack", check=True, stdout=subprocess.DEVNULL)
    subprocess.run([sys.executable, ROOT / "tools/prism.py", OUT / "files/Sithcraft.zip"], check=True)
    (OUT / "made.json").write_text(json.dumps([*made, "pack/index.toml", "pack/pack.toml"]))


def is_online(url, kind, want):
    for wait in (0, 5, 10, 20, 40):
        time.sleep(wait)
        try:
            with urllib.request.urlopen(url, timeout=60) as r:
                if hashlib.new(kind, r.read()).hexdigest() == want:
                    return True
        except OSError as e:
            print(f"{url}: {e}")
    return False


def publish():
    tag, head = f"v{version()}", git("rev-parse", "HEAD")
    if git("rev-parse", "origin/main") != head:
        sys.exit("this is not the newest main")
    env = {**os.environ, "GIT_INDEX_FILE": str(OUT / "git-index")}
    git("read-tree", "HEAD", env=env)
    for name in json.loads((OUT / "made.json").read_text()):
        git("update-index", "--add", "--cacheinfo", f"100644,{git('hash-object', '-w', str(OUT / name))},{name}", env=env)
    tree = git("write-tree", env=env)
    if git("tag", "-l", tag):  # an earlier run stopped on its way
        if git("rev-parse", f"{tag}^{{tree}}", f"{tag}^").split() != [tree, head]:
            sys.exit(f"{tag} is released already: raise the version in pack/pack.toml")
    else:
        git("update-ref", f"refs/tags/{tag}", git(*BOT, "commit-tree", tree, "-p", head, "-m", f"chore(release): sithcraft {version()}"))
        git("push", "-q", "origin", f"refs/tags/{tag}")
    if subprocess.run(["gh", "release", "view", tag], cwd=ROOT, stdout=subprocess.DEVNULL).returncode:
        words = ("--verify-tag", "--title", f"Sithcraft {version()}", "--notes-file", OUT / "notes.md", "--latest")
        # gh shows the release only after all files are up, so the server never finds half of it.
        subprocess.run(["gh", "release", "create", tag, *sorted((OUT / "files").iterdir()), *words], cwd=ROOT, check=True)
    links = [tomllib.loads((OUT / n).read_text())["download"] for n in json.loads((OUT / "made.json").read_text()) if n.endswith(".pw.toml")]
    if lost := [d["url"] for d in links if not is_online(d["url"], d["hash-format"], d["hash"])]:
        sys.exit(f"not online, so players keep the version they have: {' '.join(lost)}")
    now = git("ls-remote", "origin", PLAYERS).split("\t")[0]
    git("push", "-q", f"--force-with-lease={PLAYERS}:{now}", "origin", f"{tag}^{{commit}}:{PLAYERS}")
    print(f"players get {version()} at their next start")


if __name__ == "__main__":
    match sys.argv[1:]:
        case ["files", *url]:
            files(url[0].rstrip("/") if url else f"{REPO}/releases/download/v{version()}")
        case ["publish"]:
            publish()
        case _:
            sys.exit(__doc__)

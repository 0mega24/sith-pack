#!/usr/bin/env python3
"""The list of classes that Sith Companion loads ahead at the start (Preload.java).

  classes.py agent              builds out/recorder.jar. Start the game with -javaagent:.../recorder.jar=/path/A.txt
  classes.py list A.txt B.txt   writes the list into the pack: the order of start A (without the list in config/), and what is
                                risky in any of the starts (B, C.. with the list)
"""
import functools, gzip, pathlib, re, subprocess, sys, tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
LIST = ROOT / "pack/config/sithcompanion-classes.txt.gz"
# Made while the game runs, or part of what loads the others. FerriteCore puts the parents of its maps in place itself.
MADE = re.compile(r"\$\$Lambda|/0x|\.0x|\$Proxy|GeneratedConstructor|GeneratedMethod|EventDispatcher|_invoke|LambdaForm|^jdk\.|^sun\.|^Recorder"
                  r"|^org\.openjdk\.nashorn|mixin|\.asm\.|^malte0811\.ferritecore\.fastmap", re.I)


def agent():
    out = ROOT / "out/recorder.jar"
    out.parent.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory() as t:
        subprocess.run(["javac", "--release", "17", "-d", t, ROOT / "tools/classes/Recorder.java"], check=True)
        (pathlib.Path(t) / "manifest").write_text("Premain-Class: Recorder\n")
        subprocess.run(["jar", "cfm", out, f"{t}/manifest", "-C", t, "."], check=True)
    print(out)


def names(records):
    """The classes of the first record in order. A class that loads under Mixin's lock in any record stays out, and so do its children:
    a thread that holds one and waits for the lock can stop the game."""
    rows = [[r for r in (l.split() for l in open(f)) if len(r) == 4] for f in records]
    parents = {name: up.split(",") for part in rows for _, name, _, up in part}
    locked = {name for part in rows for loader, name, lock, _ in part if lock == "L" and loader == "TRANSFORMER"}

    @functools.cache
    def risky(name):
        return name in locked or any(risky(p) for p in parents.get(name, ()))

    return [n for n in dict.fromkeys(r[1] for r in rows[0] if r[0] == "TRANSFORMER") if not MADE.search(n) and not risky(n)]


if sys.argv[1:] == ["agent"]:
    agent()
elif len(sys.argv) > 2 and sys.argv[1] == "list":
    found = names(sys.argv[2:])
    LIST.write_bytes(gzip.compress("\n".join(found).encode(), mtime=0))
    print(f"{len(found)} classes")
else:
    sys.exit(__doc__)

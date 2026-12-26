#!/usr/bin/env python3
"""Upload the built Sith Companion as release mods-N and write its address and hash into the pack: python3 tools/jar.py N"""

import hashlib
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LINK = ROOT / "pack/mods/sithcompanion.pw.toml"
tag = f"mods-{int(sys.argv[1])}"
version = re.search(r"^version = '(.+)'", (ROOT / "mods/companion/build.gradle").read_text(), re.M)[1]
jar = ROOT / f"mods/companion/build/libs/sithcompanion-1.20.1-{version}.jar"
if jar.name in LINK.read_text():
    sys.exit(f"the pack already has {version}: raise the version in mods/companion/build.gradle and build")
subprocess.run(
    ["gh", "release", "create", tag, jar, "--latest=false", "--title", tag, "--notes", f"Sith Companion {version}"], cwd=ROOT, check=True
)
LINK.write_text(f"""filename = '{jar.name}'
name = 'Sith Companion'
side = 'both'

[download]
url = 'https://github.com/0mega24/sithcraft/releases/download/{tag}/{jar.name}'
hash = '{hashlib.sha256(jar.read_bytes()).hexdigest()}'
hash-format = 'sha256'
mode = 'url'
""")

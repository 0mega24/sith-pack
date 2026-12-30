#!/usr/bin/env python3
"""Write the instance that players import into Prism Launcher: python3 tools/prism.py OUT.zip

It holds no mods. The launcher fetches the pack before each start, so one file works for every version of the pack.
"""

import hashlib
import json
import sys
import tomllib
import urllib.request
import zipfile
from pathlib import Path

PACK = "https://raw.githubusercontent.com/0mega24/sithcraft/release/pack/pack.toml"
BOOT = "https://github.com/packwiz/packwiz-installer-bootstrap/releases/download/v0.0.3/packwiz-installer-bootstrap.jar"
BOOT_SHA256 = "a8fbb24dc604278e97f4688e82d3d91a318b98efc08d5dbfcbcbcab6443d116c"
MEMORY = 2048, 6144  # MB, what Java takes at the start and the most it may take
# The second compiler of Java waits for code that is really busy: a quarter less work at the start. Equal texts share memory.
JAVA_ARGS = (
    "-XX:+UseStringDeduplication -XX:Tier4InvocationThreshold=20000 -XX:Tier4MinInvocationThreshold=2400"
    " -XX:Tier4CompileThreshold=60000 -XX:Tier4BackEdgeThreshold=160000"
    # shorter and fewer stops to clean the memory: measured with 3 GB, see README
    " -XX:MaxGCPauseMillis=20 -XX:G1MixedGCCountTarget=16 -XX:-G1UseAdaptiveIHOP"
    " -XX:InitiatingHeapOccupancyPercent=70 -XX:G1HeapWastePercent=12"
)
# The first video settings, for a laptop. Only the import has them, so an update never touches what a player has set.
OPTIONS = """version:3465
renderDistance:8
simulationDistance:6
entityDistanceScaling:0.75
entityShadows:false
biomeBlendRadius:1
renderClouds:"fast"
"""
ROOT = Path(__file__).resolve().parent.parent


def main(out):
    versions = tomllib.loads((ROOT / "pack/pack.toml").read_text())["versions"]
    with urllib.request.urlopen(BOOT, timeout=60) as r:
        boot = r.read()
    if hashlib.sha256(boot).hexdigest() != BOOT_SHA256:
        sys.exit("packwiz-installer-bootstrap.jar has another hash")
    command = f'"$INST_JAVA" -jar packwiz-installer-bootstrap.jar {PACK}'.replace('"', '\\"')
    config = f"""[General]
ConfigVersion=1.2
InstanceType=OneSix
name=Sithcraft
iconKey=sithcraft
OverrideMemory=true
MinMemAlloc={MEMORY[0]}
MaxMemAlloc={MEMORY[1]}
OverrideJavaArgs=true
JvmArgs={JAVA_ARGS}
OverrideCommands=true
PreLaunchCommand="{command}"
"""
    parts = [
        {"uid": "net.minecraft", "version": versions["minecraft"], "important": True},
        {"uid": "net.minecraftforge", "version": versions["forge"]},
    ]
    out.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("instance.cfg", config)
        z.writestr("mmc-pack.json", json.dumps({"components": parts, "formatVersion": 1}, indent=2))
        z.write(ROOT / "art/icon.png", "sithcraft.png")
        z.writestr("minecraft/packwiz-installer-bootstrap.jar", boot)
        z.writestr("minecraft/options.txt", OPTIONS)
    print(out)


main(Path(sys.argv[1]))

#!/usr/bin/env python3
"""Dark blocks for AE2 and its add-ons: python3 tools/ae2dark.py MODS_FOLDER AE2-DARK-MODE.zip (needs Pillow)

Writes packs/ae2-dark. AE2 Dark Mode by Ridanisaurus is made for Minecraft 1.21. Its textures are used where they fit
AE2 for 1.20.1. All others, and the add-ons, are the textures of the mod itself with the metal made dark.
"""

import colorsys
import io
import re
import shutil
import sys
import zipfile
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "packs/ae2-dark/assets"
MODS = "ae2 megacells expatternprovider merequester appflux advanced_ae expandedae ae2omnicells insaneae mae2 extendedae_plus arseng appliedtacz ae_monitornet".split()
# Not metal: crystals, stone, glass, cells, lights and cables keep their colors.
KEEP = re.compile(r"quartz_(?!fixture)|budding|_bud|fluix_block|sky_?(stone|block|chest)|skychest|glass|/cells?/|debug|cell_state|light|noise|paint|mysterious|tnt|cable|translucent|emissive|quartz_link|p2p_tunnel_f|fishbig")
# Their colors belong to the lights and the items of 1.20.1.
OURS = re.compile(r"crafting/\d+k_storage")

CREDIT = """CC BY-NC-SA 4.0, https://creativecommons.org/licenses/by-nc-sa/4.0/

After AE2 Dark Mode by Ridanisaurus, https://modrinth.com/resourcepack/ae2-dark-mode, changed to fit AE2 for Minecraft 1.20.1.
The other textures are recolored from Applied Energistics 2 and its add-ons, each under the license of its mod.
"""


def dark(px):
    r, g, b, a = px
    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    if s > 0.3:  # a light or a colored part
        return px
    if s > 0.09 and v > 0.8:  # a pale panel: show its color
        r, g, b = colorsys.hsv_to_rgb(h, min(1, s * 2.6), v * 0.8)
        return round(r * 255), round(g * 255), round(b * 255), a
    v = v * 0.3 + v**3 * 0.22  # edges stay lighter than the plates between them
    return round(v * 235), round(v * 240), round(v * 275), a


def mask(im):
    """A sparse gray picture on a cable part: the game gives it the color of the cable, so it stays white"""
    solid = [p for p in im.get_flattened_data() if p[3]]
    return len(solid) < im.width * im.height * 0.55 and all(max(p[:3]) - min(p[:3]) < 24 for p in solid)


def fits(new, old):
    """The same size, and no hole where the model of 1.20.1 wants a pixel"""
    holes = sum(o > 0 and n == 0 for n, o in zip(new.getchannel("A").get_flattened_data(), old.getchannel("A").get_flattened_data())) if new.size == old.size else 1e9
    return holes <= new.width * new.height / 16


def main(folder, pack):
    shutil.rmtree(OUT, ignore_errors=True)
    theirs = zipfile.ZipFile(pack)
    n = [0, 0]
    for jar in sorted(Path(folder).glob("*.jar")):
        z = zipfile.ZipFile(jar)
        names = set(z.namelist())
        for name in sorted(names):
            m = re.fullmatch(r"assets/(\w+)/textures/((?:block|part)/.*)\.png", name)
            if not m or m[1] not in MODS or KEEP.search(m[2]):
                continue
            old = Image.open(io.BytesIO(z.read(name))).convert("RGBA")
            new = Image.open(theirs.open(name)).convert("RGBA") if name in theirs.namelist() and not OURS.search(name) else None
            use = new is not None and fits(new, old)
            if not use:
                if m[2].startswith("part/") and mask(old):
                    continue
                new = old.copy()
                new.putdata([dark(p) for p in old.get_flattened_data()])
                if new.tobytes() == old.tobytes():
                    continue
            n[use] += 1
            to = OUT / name.removeprefix("assets/")
            to.parent.mkdir(parents=True, exist_ok=True)
            new.save(to, optimize=True)
            if f"{name}.mcmeta" in names:
                to.with_name(to.name + ".mcmeta").write_bytes(z.read(f"{name}.mcmeta"))
    (OUT / "ae2/dark-license.txt").write_text(CREDIT)
    print(f"{n[1]} from AE2 Dark Mode, {n[0]} recolored")


if __name__ == "__main__":
    main(*sys.argv[1:])

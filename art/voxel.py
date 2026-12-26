"""Box models with painted 16x-density textures: writes Minecraft model JSON + one texture each, and renders a preview.

Front is north. One texel is one model unit. A material is five tones, dark to light, plus a surface.
"""
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image

RAMP = dict(
    gold="5c3a0c a86f16 d99a26 f2c14a ffe58e", iron="4a4d55 7d818b a5a9b2 c9cdd4 eceff2", steel="25282f 3f444e 5a606c 7b8290 a3aab6",
    bronze="4d2712 86481f ad6832 cd8b4e e9b57d", silver="474c57 7f8693 a9b0ba cdd3da f3f6f8", black="0d0d10 17181c 222429 31343b 474b54",
    wood="3b2611 5e3f1f 7d5830 9a7142 b88d58", dark="21160c 35240f 4b3419 634826 7d5e35", dirt="3f2a1a 5f4029 79553a 8f6a4a a78263",
    grass="2e4a1c 44692a 5a8537 74a147 93bd5e", paper="8a7a5a b8a984 d6c9a5 e9dfc2 f7f1dd", white="8f939b b9bdc4 d8dbdf eceef0 ffffff",
    red="3f0a0d 6d1216 9c1d20 c23430 e0604f", crimson="2a0508 4a090e 751016 a31c1f d23a30", purple="1f0f33 3a1d5c 573085 7a4cad a67cd2",
    violet="2b1745 4a2b70 6d469b 9468c2 bd97e2", blue="0f1c3f 1c3468 2d5093 4877ba 7ca9dc", cyan="0b3033 135357 1f7b7c 38a8a2 7fdacb",
    teal="071f22 0d3338 164a4e 236468 3d8788", green="10300f 1f5020 357335 54974b 82bd6b", glass="4d6f86 7fa3b8 a6c6d6 c8e0ea eef8fc",
    orange="5a2206 8f3d0c c25f16 e5862d f8b562", pink="4a1533 7c2a57 ad467c d2709f eda5c3", void="020104 07040d 0f0a1b 1b1430 2d2350",
    potato="5e3c0f 9a6a1c c99431 e6b950 f8dc88", sack="4d3a22 77603c 9a7f55 b89c70 d3ba90", cork="4a2f18 744d29 966a3d b48653 cfa574",
    glow="b8400c e8701c ffa53a ffd36c fff3c4", plum="1b0826 35104a 511b6e 722f95 9b54bf", stone="3a3a3d 565659 717175 8c8c90 a8a8ac",
    leather="2f1a10 4c2b1a 6a3f28 87553a a47153",
)
RAMP = {k: [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in v.split()] for k, v in RAMP.items()}
# letters in decals: material and tone
INK = dict(K=("black", 0), k=("black", 3), W=("white", 4), w=("white", 2), R=("red", 3), r=("red", 1), G=("gold", 3), g=("gold", 1), Y=("glow", 4),
           O=("glow", 2), B=("blue", 3), b=("blue", 1), C=("cyan", 4), c=("cyan", 2), P=("violet", 3), p=("purple", 1), E=("green", 3), e=("green", 1),
           S=("steel", 3), s=("steel", 1), I=("iron", 4), i=("iron", 2), M=("pink", 3), m=("pink", 1), T=("paper", 3), t=("paper", 1), D=("dark", 2),
           L=("glow", 3), V=("void", 0), v=("violet", 4), H=("wood", 3), h=("wood", 1), N=("bronze", 3), n=("bronze", 1), X=("crimson", 3), x=("crimson", 1))
FACES = ("north", "south", "west", "east", "up", "down")
LIGHT = dict(up=1.0, north=0.86, south=0.86, west=0.66, east=0.66, down=0.5)


def frame(f, a, b):
    """Top-left corner of a face as seen from outside, its right and its down direction, its size."""
    (x0, y0, z0), (x1, y1, z1) = a, b
    return {
        "north": ((x1, y1, z0), (-1, 0, 0), (0, -1, 0), x1 - x0, y1 - y0), "south": ((x0, y1, z1), (1, 0, 0), (0, -1, 0), x1 - x0, y1 - y0),
        "west": ((x0, y1, z0), (0, 0, 1), (0, -1, 0), z1 - z0, y1 - y0), "east": ((x1, y1, z1), (0, 0, -1), (0, -1, 0), z1 - z0, y1 - y0),
        "up": ((x0, y1, z0), (1, 0, 0), (0, 0, 1), x1 - x0, z1 - z0), "down": ((x0, y0, z1), (1, 0, 0), (0, 0, -1), x1 - x0, z1 - z0),
    }[f]


def rnd(*v):
    h = 2166136261
    for x in v:
        h = ((h ^ (int(x * 7) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
    return ((h >> 13) ^ h) % 1000 / 1000


class Model:
    def __init__(self, name, view="iso", scale=None):
        self.name, self.view, self.scale, self.boxes = name, view, scale, []

    def box(self, x0, y0, z0, x1, y1, z1, mat, rot=None, alpha=255, look=None, **decal):
        """rot=(axis, angle[, origin]). decal: n/s/w/e/u/d or all = rows of INK letters, centred."""
        name, _, surf = mat.partition(":")
        name, _, tone = name.partition("@")  # gold@-1 is one tone darker
        self.boxes.append(dict(a=(x0, y0, z0), b=(x1, y1, z1), m=name, tone=float(tone or 0), surf=look or surf, rot=rot if rot and rot[1] else None, alpha=alpha, d=decal))
        return self

    def disc(self, cx, cy, r, z0, z1, mat, art=None, axis="z", **kw):
        """A round plate from rows that do not overlap. axis z faces north, axis y lies flat. art: decal over the whole front."""
        rows, n = [], int(math.ceil(r * 2))
        for i in range(n):
            y = -r + i
            half = round(math.sqrt(max(r * r - (y + 0.5) ** 2, 0)) * 2) / 2
            if rows and rows[-1][2] == half:
                rows[-1][1] = y + 1
            elif half:
                rows.append([y, y + 1, half])
        for lo, hi, half in rows:
            if axis == "z":
                d = {}
                if art:
                    aw, ah = len(art[0]), len(art)
                    d["n"] = ["".join(art[j][i] if 0 <= (j := int(ah / 2 - (hi - v - 0.5) // 1 - (0 if ah % 2 == 0 else 0.5))) < ah and 0 <= (i := int(u + aw / 2 - half)) < aw else "."
                                      for u in range(int(half * 2))) for v in range(int(hi - lo))]
                self.box(cx - half, cy + lo, z0, cx + half, cy + hi, z1, mat, **kw, **d)
            else:
                self.box(cx - half, z0, cy + lo, cx + half, z1, cy + hi, mat, **kw)
        return self

    def paint(self, bx, f, w, h):
        px = np.zeros((h, w, 4), np.uint8)
        ramp, s = RAMP[bx["m"]], bx["surf"]
        for v in range(h):
            for u in range(w):
                t = 2.0 + bx["tone"]
                n = rnd(u + bx["a"][0], v + bx["a"][1], FACES.index(f), bx["b"][2])
                if s == "wood":
                    t += (-1 if v % 4 == 3 else 0) + (0.6 if n > 0.8 else -0.6 if n < 0.2 else 0)
                elif s == "metal":
                    t += (1 if (u + v) % 11 in (2, 3) else 0) - (0.6 if v > h * 0.7 else 0)
                elif s == "rough":
                    t += 1.2 if n > 0.82 else -1.2 if n < 0.2 else 0.6 if n > 0.62 else -0.6 if n < 0.38 else 0
                elif s != "flat":
                    t += 0.6 if n > 0.94 else -0.6 if n < 0.06 else 0
                if s != "flat" and w > 2 and h > 1:
                    t += 0.8 if v == 0 else -0.8 if v == h - 1 else 0
                    t += 0.4 if u == 0 else -0.4 if u == w - 1 else 0
                if s == "glass":
                    t += 1.5 if (u - v) in (0, -1) else 0
                px[v, u] = (*ramp[int(min(4, max(0, round(t))))], bx["alpha"])
        art = bx["d"].get(f[0]) or bx["d"].get("all")
        if art:
            if f == "up":  # read from the front
                art = [r[::-1] for r in art[::-1]]
            oy, ox = (h - len(art)) // 2, (w - len(art[0])) // 2
            for v, r in enumerate(art):
                for u, c in enumerate(r):
                    if c in INK and 0 <= v + oy < h and 0 <= u + ox < w:
                        m, t = INK[c]
                        px[v + oy, u + ox] = (*RAMP[m][t], 255)
        return px

    def build(self):
        """Paint every face, pack them in one square texture, return (texture, elements)."""
        tiles, seen = [], {}
        for k, bx in enumerate(self.boxes):
            for f in FACES:
                _, _, _, w, h = frame(f, bx["a"], bx["b"])
                if w <= 0 or h <= 0:
                    continue
                px = self.paint(bx, f, max(1, math.ceil(w)), max(1, math.ceil(h)))
                key = px.tobytes() + bytes(px.shape[:2])
                tiles.append((k, f, seen.setdefault(key, px), key))
        for size in (16, 32, 64, 128):
            pos, x, y, row, ok = {}, 0, 0, 0, True
            for key, px in sorted(seen.items(), key=lambda t: (-t[1].shape[0], -t[1].shape[1])):
                h, w = px.shape[:2]
                if x + w > size:
                    x, y, row = 0, y + row, 0
                if y + h > size or w > size:
                    ok = False
                    break
                pos[key] = (x, y)
                x, row = x + w, max(row, h)
            if ok:
                break
        assert ok, f"{self.name}: texture too large"
        tex = np.zeros((size, size, 4), np.uint8)
        for key, (x, y) in pos.items():
            h, w = seen[key].shape[:2]
            tex[y:y + h, x:x + w] = seen[key]
        els, q = [], 16 / size
        for k, bx in enumerate(self.boxes):
            e = {"from": list(bx["a"]), "to": list(bx["b"]), "faces": {}}
            if bx["rot"]:
                ax, an, *o = bx["rot"]
                assert abs(an) in (22.5, 45), f"{self.name}: angle {an}"
                e["rotation"] = dict(axis=ax, angle=an, origin=list(o[0]) if o else [(a + b) / 2 for a, b in zip(bx["a"], bx["b"])])
            for kk, f, px, key in tiles:
                if kk == k:
                    (x, y), (h, w) = pos[key], px.shape[:2]
                    e["faces"][f] = dict(uv=[x * q, y * q, (x + w) * q, (y + h) * q], texture="#0")
            assert all(-16 <= c <= 32 for c in (*bx["a"], *bx["b"])), f"{self.name}: out of range"
            els.append(e)
        return tex, els

    def fit(self, els):
        """Scale and shift so that the model fills the slot, with half a pixel free on each side."""
        view = turn("x", VIEWS[self.view][0][0]) @ turn("y", VIEWS[self.view][0][1])
        pts = []
        for e in els:
            rr = e.get("rotation")
            m, o = (turn(rr["axis"], rr["angle"]), np.array(rr["origin"])) if rr else (np.eye(3), np.zeros(3))
            for i in range(8):
                p = np.array([(e["from"], e["to"])[i >> k & 1][k] for k in range(3)], float)
                pts.append(view @ (m @ (p - o) + o - 8))
        lo, hi = np.min(pts, 0), np.max(pts, 0)
        sc = min(15 / (hi[0] - lo[0]), 15 / (hi[1] - lo[1]), 1.1)
        return round(sc, 3), [round(float(-(a + b) / 2 * sc), 3) for a, b in zip(lo[:2], hi[:2])]

    def json(self, els):
        rot, _ = VIEWS[self.view]
        sc, mid = self.fit(els)
        hand = [0.32 * sc / 0.8] * 3
        turn = [0, 180, 0] if self.view != "iso" else [0, 45, 0]
        disp = dict(gui=dict(rotation=rot, translation=[*mid, 0], scale=[sc] * 3), ground=dict(translation=[0, 3, 0], scale=[0.4] * 3), fixed=dict(rotation=[0, 0, 0], scale=[0.8] * 3),
                    thirdperson_righthand=dict(rotation=[10, turn[1], 0], translation=[0, 3, 1], scale=[x * 0.8 for x in hand]),
                    firstperson_righthand=dict(rotation=[5, turn[1] + 10, 0], translation=[0, 4.5, 0], scale=hand))
        return dict(credit="art/models.py", render_type="minecraft:translucent" if any(b["alpha"] < 255 for b in self.boxes) else "minecraft:cutout",
                    textures={"0": f"kubejs:item/model/{self.name}", "particle": f"kubejs:item/model/{self.name}"}, gui_light="side" if self.view == "iso" else "front", elements=els, display=disp)

    def render(self, tex, els, size=96):
        """What the inventory slot shows."""
        ss = size * 3
        (rx, ry, rz), sc = VIEWS[self.view]
        sc, mid = self.fit(els)
        sc, shift = sc * ss / 16, np.array([*mid, 0]) * ss / 16
        view = turn("x", rx) @ turn("y", ry) @ turn("z", rz)
        col, dep, layers = np.zeros((ss, ss, 4)), np.full((ss, ss), -1e9), []
        for e in els:
            r = e.get("rotation")
            m, o = (turn(r["axis"], r["angle"]), np.array(r["origin"])) if r else (np.eye(3), np.zeros(3))
            for f, d in e["faces"].items():
                p, u, v, w, h = frame(f, e["from"], e["to"])
                p, u, v = (view @ (m @ (np.array(p) - o) + o - 8)) * sc + shift, view @ m @ np.array(u) * sc, view @ m @ np.array(v) * sc
                nrm = np.cross(u, v)
                if nrm[2] >= 0:  # u right, v down: towards the viewer is negative here
                    continue
                det = u[0] * v[1] - u[1] * v[0]
                if abs(det) < 1e-6:
                    continue
                c = np.array([[p[0] + a * u[0] * w + b * v[0] * h, p[1] + a * u[1] * w + b * v[1] * h] for a in (0, 1) for b in (0, 1)])
                x0, x1 = np.clip([math.floor(c[:, 0].min() + ss / 2), math.ceil(c[:, 0].max() + ss / 2)], 0, ss)
                y0, y1 = np.clip([math.floor(ss / 2 - c[:, 1].max()), math.ceil(ss / 2 - c[:, 1].min())], 0, ss)
                if x1 <= x0 or y1 <= y0:
                    continue
                X, Y = np.meshgrid(np.arange(x0, x1) + 0.5 - ss / 2 - p[0], ss / 2 - np.arange(y0, y1) - 0.5 - p[1])
                a, b = (X * v[1] - Y * v[0]) / det / w, (Y * u[0] - X * u[1]) / det / h
                z = p[2] + a * u[2] * w + b * v[2] * h
                uv = np.array(d["uv"]) * len(tex) / 16
                T = tex[np.clip((uv[1] + b * (uv[3] - uv[1])), uv[1], uv[3] - 0.01).astype(int), np.clip((uv[0] + a * (uv[2] - uv[0])), uv[0], uv[2] - 0.01).astype(int)]
                n = nrm / np.linalg.norm(nrm)
                lit = 0.62 + 0.4 * max(0, -(n @ np.array([-0.35, 0.8, 0.45]) * 1.0)) if True else 1
                layers.append((T[0, 0, 3] < 255, z.mean(), (slice(y0, y1), slice(x0, x1)), (a >= 0) & (a < 1) & (b >= 0) & (b < 1), z, T, lit))
        for glass, _, sl, hit, z, T, lit in sorted(layers, key=lambda t: (t[0], t[1])):
            ok = hit & (z > dep[sl]) & (T[..., 3] > 0)
            al = T[..., 3:][ok] / 255
            old = col[sl][ok]
            new = np.concatenate([T[..., :3][ok] * lit * al + old[:, :3] * (1 - al), np.maximum(old[:, 3:], al * 255)], 1)
            c = col[sl]
            c[ok] = new
            if not glass:
                dd = dep[sl]
                dd[ok] = z[ok]
        return Image.fromarray(np.clip(col, 0, 255).astype(np.uint8)).resize((size, size), Image.BOX)


def turn(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return np.array({"x": [[1, 0, 0], [0, c, -s], [0, s, c]], "y": [[c, 0, s], [0, 1, 0], [-s, 0, c]], "z": [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis])


VIEWS = {"iso": ([30, 225, 0], 0.72), "front": ([14, 206, 0], 0.98), "tilt": ([12, 204, 0], 0.98), "low": ([22, 215, 0], 0.8)}


def write(models, root):
    root = Path(root)
    for d in ("models/item", "textures/item/model"):
        (root / d).mkdir(parents=True, exist_ok=True)
    out = {}
    for m in models:
        tex, els = m.build()
        Image.fromarray(tex).save(root / f"textures/item/model/{m.name}.png", optimize=True)
        (root / f"models/item/{m.name}.json").write_text(json.dumps(m.json(els), separators=(",", ":")))
        out[m.name] = m.render(tex, els)
    return out

#!/usr/bin/env python3
"""Every custom item that is an object. Usage: models.py KUBEJS_ASSETS [SHEET.png [MOD_ASSETS]]"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

from voxel import Model, write

ALL = []


def new(name, view="iso", scale=None):
    ALL.append(Model(name, view, scale))
    return ALL[-1]


# ---- coins: a thick plate, a raised rim, a raised mark
def coin(name, mat, mark, ink=None):
    m = new(name, "tilt", 1.0)
    m.disc(8, 8, 6, 7, 9, mat + "@-1")
    for x0, y0, x1, y1 in [(5, 13, 11, 14), (5, 2, 11, 3), (2, 5, 3, 11), (13, 5, 14, 11), (3, 11, 5, 13), (11, 11, 13, 13), (3, 3, 5, 5), (11, 3, 13, 5)]:
        m.box(x0, y0, 6.5, x1, y1, 9.5, mat + ":metal")
    for x0, y0, x1, y1 in mark:
        m.box(x0, y0, 6, x1, y1, 7, ink or mat + "@1:flat")


coin("bronze_coin", "bronze", [(7, 5, 9, 11), (5, 7, 7, 9), (9, 7, 11, 9)])
coin("silver_coin", "silver", [(7, 4.5, 9, 11.5), (5, 8, 7, 10), (9, 8, 11, 10), (5.5, 5, 7, 7), (9, 5, 10.5, 7)])
# six tiers, each with its own mark: a dot, a star, a crown, a gem, a crystal, a loop that never ends
coin("gold_coin", "gold", [(5, 5, 11, 7.5), (5, 7.5, 6.5, 10.5), (9.5, 7.5, 11, 10.5), (7.25, 7.5, 8.75, 11)])
coin("platinum_coin", "glass", [(7, 4.5, 9, 6), (6, 6, 10, 7.5), (5, 7.5, 11, 9.5), (6, 9.5, 10, 11)])
coin("kyber_coin", "crimson", [(7, 4, 9, 12), (5.5, 5.5, 7, 8.5), (9, 7, 10.5, 10)], "white:glass")
coin("infinity_coin", "violet", [(4.5, 7, 6, 9), (6, 9, 7.25, 10), (6, 6, 7.25, 7), (7.25, 7, 8.75, 9), (8.75, 9, 10, 10), (8.75, 6, 10, 7), (10, 7, 11.5, 9)], "gold:metal")

# ---- circuits: a board with pins, traces and a raised chip
for name, board, chip, core, trace in [("acolyte_circuit", "green", "steel", "blue", "E"), ("adept_circuit", "purple", "steel", "orange", "P"), ("lord_circuit", "black", "gold", "red", "R")]:
    m = new(name, "iso", 0.95)
    g = "G"
    t = trace
    m.box(2, 6, 2, 14, 7.5, 14, board + ":flat", u=[f"{g}..{t}..{t}..{t}..{g}", f".{t}.{t}..{t}..{t}.{t}.", f"..{t}......{t}..", f"{t}{t}........{t}{t}", "............", f"{t}{t}........{t}{t}",
                                                 f"{t}{t}........{t}{t}", "............", f"{t}{t}........{t}{t}", f"..{t}......{t}..", f".{t}.{t}..{t}..{t}.{t}.", f"{g}..{t}..{t}..{t}..{g}"])
    m.box(5, 7.5, 5, 11, 9, 11, chip + ":metal").box(6.5, 9, 6.5, 9.5, 10, 9.5, core + ":glass")
    for i in (3, 5.5, 8, 10.5):
        for a in ((i, 5.5, 1, i + 1.5, 6.5, 2), (i, 5.5, 14, i + 1.5, 6.5, 15), (1, 5.5, i, 2, 6.5, i + 1.5), (14, 5.5, i, 15, 6.5, i + 1.5)):
            m.box(*a, "gold:flat")
    m.box(3, 7.5, 3, 4.5, 8.5, 5, "black").box(11.5, 7.5, 11, 13, 8.5, 13, "black")

# ---- seals: a heavy medal, each with its own outline and its own thing in the middle
m = new("seal_machines", "tilt", 1.0)
m.disc(8, 8, 5, 6.5, 9.5, "steel:metal")
for a in (0, 45, 22.5, -22.5):
    m.box(6.75, 1, 6.75, 9.25, 15, 9.25, "iron:metal", rot=("z", a, (8, 8, 8)))
    if a != 45:
        m.box(1, 6.75, 6.76, 15, 9.25, 9.24, "iron:metal", rot=("z", a, (8, 8, 8)))
m.disc(8, 8, 3.5, 5.5, 6.5, "gold:metal").box(6.5, 6.5, 4.75, 9.5, 9.5, 5.5, "blue:glass")
m = new("seal_magic", "tilt", 1.0)
m.box(3.5, 3.5, 7, 12.5, 12.5, 9, "purple:metal").box(3.5, 3.5, 7.01, 12.5, 12.5, 8.99, "violet:metal", rot=("z", 45, (8, 8, 8)))
for a in (0, 45):
    for x0, y0, x1, y1 in [(3, 3, 13, 4), (3, 12, 13, 13), (3, 4, 4, 12), (12, 4, 13, 12)]:
        m.box(x0, y0, 6.5 + a / 900, x1, y1, 9.5 - a / 900, "gold", rot=("z", a, (8, 8, 8)))
m.box(6.5, 6.5, 5.5, 9.5, 9.5, 7, "cyan:glass", rot=("z", 45, (8, 8, 8))).box(7.5, 4.5, 6.3, 8.5, 11.5, 7, "white:flat").box(4.5, 7.5, 6.3, 11.5, 8.5, 6.99, "white:flat")
m = new("seal_battle", "tilt", 1.0)
for y0, y1, x0 in [(12, 14, 3), (7, 12, 2.5), (5, 7, 3.5), (3.5, 5, 5), (2, 3.5, 6.5)]:
    m.box(x0, y0, 7, 16 - x0, y1, 9, "crimson:metal").box(x0 - 1, y0, 6.5, x0, y1, 9.5, "gold").box(16 - x0, y0, 6.5, 17 - x0, y1, 9.5, "gold")
m.box(2.5, 14, 6.5, 6, 15, 9.5, "gold").box(10, 14, 6.5, 13.5, 15, 9.5, "gold").box(6, 13.4, 6.5, 10, 14.2, 9.5, "gold")
for a in (45, -45):
    m.box(7.4, 4.5, 6.2 + a / 900, 8.6, 13, 6.8, "iron:metal", rot=("z", a, (8, 9, 8))).box(6.3, 5.6, 6.1 + a / 900, 9.7, 6.5, 6.9, "wood", rot=("z", a, (8, 9, 8)))
m = new("seal_harvest", "tilt", 1.0)
m.disc(8, 8, 5, 7, 9, "green:metal")
for x0, y0, x1, y1 in [(5, 12.5, 11, 14), (5, 2, 11, 3.5), (2, 5, 3.5, 11), (12.5, 5, 14, 11), (3, 11, 5, 13), (11, 11, 13, 13), (3, 3, 5, 5), (11, 3, 13, 5)]:
    m.box(x0, y0, 6.5, x1, y1, 9.5, "wood:wood")
m.box(7.5, 3.5, 6, 8.5, 10, 7, "gold")
for y in (5, 7, 9):
    m.box(5.2, y, 5.9, 7.5, y + 1.3, 6.9, "gold", rot=("z", -22.5, (7.5, y, 6.5))).box(8.5, y, 5.9, 10.8, y + 1.3, 6.9, "gold", rot=("z", 22.5, (8.5, y, 6.5)))
m.box(7.2, 10, 5.9, 8.8, 12, 6.9, "glow")

# ---- the Holocron: a stepped pyramid with gold edges and a lit core
m = new("holocron", "low", 0.86)
m.box(1.5, 0, 1.5, 14.5, 1.5, 14.5, "gold:metal")
for i in range(6):
    a, y = 2.5 + i * 0.92, 1.5 + i * 2.1
    m.box(a, y, a, 16 - a, y + 2.1, 16 - a, "red:glass" if i != 2 else "crimson:glass", n=["..Y..", ".YWY."] if i in (1,) else ["YWY"] if i == 2 else ["."], w=["YWY"] if i in (1, 2) else ["."])
    for x, z in ((a - 0.5, a - 0.5), (15.5 - a, a - 0.5), (a - 0.5, 15.5 - a), (15.5 - a, 15.5 - a)):
        m.box(x, y, z, x + 1, y + 2.1, z + 1, "gold")
m.box(7, 14, 7, 9, 16, 9, "glow:glass")
for a in ((6.5, 4, 2.6, 9.5, 7, 5), (2.6, 4, 6.5, 5, 7, 9.5)):
    m.box(*a, "glow", all=["LYL", "YWY", "LYL"])

# ---- goals
m = new("do_not_lick_battery", "iso", 0.82)
m.box(4, 1, 4, 12, 12, 12, "black:metal", n=["........", "....RR..", "...RR...", "..RRRR..", "....RR..", "...RR...", "..RR....", "........"], w=["......", ".GGGG.", ".GKKG.", ".GKKG.", ".GGGG.", ".GKKG.", ".GGGG.", "......"])
m.box(3.5, 0, 3.5, 12.5, 1.5, 12.5, "steel:metal").box(3.5, 11.5, 3.5, 12.5, 13, 12.5, "steel:metal")
m.box(5, 13, 6.5, 7, 15, 9.5, "red").box(9.5, 13, 7, 11, 14.5, 9, "blue").box(5.5, 15, 7.25, 6.5, 15.5, 8.75, "silver")
m.box(12.5, 3, 7, 13.25, 10, 9, "red").box(7, 14, 7.5, 9.5, 14.5, 8, "glow:flat").box(7.5, 14.5, 7.6, 8.5, 15.75, 7.9, "glow:flat", rot=("z", 22.5))

m = new("encyclopedia_of_too_much", "iso", 0.86)
m.box(1.5, 3, 2.5, 14.5, 4, 13.5, "teal").box(2, 4, 3, 14, 8.5, 13, "paper:wood").box(1.5, 8.5, 2.5, 14.5, 9.5, 13.5, "teal", u=["G..........G", "...cccccc...", "..c..CC..c..", "..c.CGGC.c..", "..c.CGGC.c..", "..c..CC..c..", "...cccccc...", "G..........G"])
m.box(14, 3, 2.5, 15, 9.5, 13.5, "teal", e=["GG...GG...G", "...........", "...........", "GG...GG...G"])
for x, z in ((1.25, 2.25), (1.25, 11.75), (12.25, 2.25)):
    m.box(x, 2.75, z, x + 2, 9.75, z + 2, "gold")
m.box(7, 5, 2.25, 9, 9.75, 3.25, "gold:metal", n=["GG", "GG", "KK", "GG"]).box(4, 1.5, 4, 5.5, 5, 3, "red") if False else m.box(7, 4, 2.25, 9, 9.75, 3.25, "gold:metal", n=["..", "KK", "KK", ".."])
m.box(3, 1.5, 12.4, 4.5, 6, 13.4, "red").box(4.5, 9.5, 5, 9, 11, 10, "crimson", rot=("y", 22.5)).box(4.8, 9.8, 5.2, 8.8, 10.7, 9.9, "paper:wood", rot=("y", 22.5))

m = new("golden_potato", "low")
T = lambda: ("z", 22.5, (8, 8, 8))
# a lumpy nugget of polished gold: a wide middle, a narrow end, dents for eyes and a tired face
m.box(3, 5, 4.5, 13, 11, 11.5, "potato:metal", rot=T(), n=["..........", ".gg....gg.", "..K...K...", "..........", "...KKKK...", ".........."])
m.box(1.5, 6, 5.5, 3, 10, 10.5, "potato", rot=T()).box(13, 5.6, 5.5, 14.6, 10.2, 10.5, "potato", rot=T(), e=[".....", "..g..", ".....", "...g.", "....."])
m.box(4.5, 11, 5.5, 12, 12.2, 10.5, "potato", rot=T(), u=[".......", ".g...g.", ".......", "...g...", "......."]).box(4.5, 3.9, 5.5, 11.5, 5, 10.5, "potato@-1", rot=T()).box(4.5, 6, 11.5, 12, 10.5, 12.6, "potato", rot=T())
for x, y, z in ((3.2, 13, 5), (13.6, 12.6, 6)):
    m.box(x, y - 0.8, z, x + 0.6, y + 1.4, z + 0.6, "white:flat").box(x - 0.8, y, z, x + 1.4, y + 0.6, z + 0.6, "white:flat")

m = new("overkill_ingot", "iso", 1.0)
# one ingot poured from every metal in turn, the most precious on top
for i, (c, y0, y1) in enumerate((("black", 3, 4.6), ("bronze", 4.6, 6.2), ("iron", 6.2, 7.8), ("gold", 7.8, 9.4), ("cyan", 9.4, 11))):
    a = i * 0.45
    m.box(0.5 + a, y0, 3.5 + a, 15.5 - a, y1, 12.5 - a, c + ":metal", u=["............", "...CWWWWC...", "...W....W...", "...CWWWWC...", "............"] if i == 4 else ["."])

# ---- the pot, and its lid as its own keepsake
def lid(m, y, tag=False):
    m.box(2.5, y, 3.5, 13.5, y + 1, 12.5, "silver:metal").box(3.5, y, 2.5, 12.5, y + 1, 13.5, "silver:metal")
    m.box(3.5, y + 1, 4.5, 12.5, y + 2, 11.5, "red").box(4.5, y + 1, 3.5, 11.5, y + 2, 12.5, "red").box(5, y + 2, 5, 11, y + 3, 11, "red", u=["......", ".gggg.", ".g..g.", ".g..g.", ".gggg.", "......"])
    return m.box(7.25, y + 3, 7.25, 8.75, y + 3.8, 8.75, "gold").box(6.5, y + 3.8, 6.5, 9.5, y + 5.2, 9.5, "gold:metal")


m = new("neutron_casserole", "iso", 0.8)
# red enamel, a cream rim, cut corners, two loop handles and an atom on the front
m.box(3.5, 0, 3.5, 12.5, 1, 12.5, "black")
m.box(2, 1, 3.5, 14, 6, 12.5, "red").box(3.5, 1, 2, 12.5, 6, 14, "red", n=[".........", "..W...W..", ".WGW.WGW.", "..W...W..", "........."], w=[".........", "..W...W..", ".WGW.WGW.", "..W...W..", "........."])
m.box(1.8, 6, 3.3, 14.2, 7, 12.7, "paper").box(3.3, 6, 1.8, 12.7, 7, 14.2, "paper")
for x0, x1, x2 in ((0, 1, 2), (15, 16, 14)):
    m.box(x0, 4, 6, x1, 5, 10, "gold:metal").box(min(x1, x2) if x0 == 0 else 14, 4, 6, max(x1, x2) if x0 == 0 else 15, 5, 7, "gold").box(1 if x0 == 0 else 14, 4, 9, 2 if x0 == 0 else 15, 5, 10, "gold")
lid(m, 7)
m = new("casserole_lid", "iso", 0.95)
lid(m, 4)
# it still drips
m.box(4.5, 2.5, 2.6, 5.5, 4, 3.4, "glow").box(9.5, 1.5, 2.6, 10.5, 4, 3.4, "glow").box(2.6, 2, 8, 3.4, 4, 9, "glow")

m = new("monument_to_dirt", "iso", 0.78)
m.box(2, 0, 2, 14, 1.5, 14, "stone").box(3, 1.5, 3, 13, 3, 13, "stone").box(5, 3, 5, 11, 5, 11, "white:metal", n=["GGGG"], w=["GGGG"])
m.box(3.5, 5, 3.5, 12.5, 13, 12.5, "dirt:rough").box(3.25, 12, 3.25, 12.75, 14, 12.75, "grass:rough")
for x, z in ((4, 3.24), (7, 3.24), (10, 3.24), (3.24, 5), (3.24, 9)):
    m.box(x, 11, z, x + (1.5 if z == 3.24 else 0.3), 12, z + (0.3 if z == 3.24 else 1.5), "grass:flat")
m.box(6, 14, 7.5, 7, 16, 8, "green").box(8, 14, 6, 8.5, 15.5, 7, "green").box(9, 14, 9, 10, 15.5, 9.5, "gold")

m = new("black_hole_in_a_jar", "iso", 0.8)
m.box(3, 0, 3, 13, 1, 13, "steel:metal").box(5.5, 3.5, 5.5, 10.5, 8, 10.5, "void:flat", rot=("y", 45))
m.box(4.2, 5, 4.2, 11.8, 5.6, 11.8, "orange:flat", rot=("z", 22.5)).box(5, 4.9, 5, 11, 5.7, 11, "glow:flat", rot=("z", 22.5)).box(7, 2.5, 7, 9, 8.5, 9, "void:flat")
m.box(3.5, 1, 3.5, 12.5, 11, 12.5, "glass:glass", alpha=40).box(5, 11, 5, 11, 12, 11, "glass:glass", alpha=110).box(4.5, 12, 4.5, 11.5, 13.5, 11.5, "purple").box(5.5, 13.5, 5.5, 10.5, 14.5, 10.5, "cork:rough")

m = new("bucket_of_nothing", "iso", 0.86)
m.box(4, 1, 4, 12, 2, 12, "steel:metal")
for y0, y1, a in ((2, 7, 3.5), (7, 12, 2.5)):
    b = 16 - a
    m.box(a, y0, a, b, y1, a + 1, "iron:metal", n=["." * 9, ".xRRRRRx.", "." * 9] if False else ["."]).box(a, y0, b - 1, b, y1, b, "iron:metal").box(a, y0, a + 1, a + 1, y1, b - 1, "iron:metal").box(b - 1, y0, a + 1, b, y1, b - 1, "iron:metal")
m.box(4.5, 2, 4.5, 11.5, 8, 11.5, "void:rough", u=["..W....v.", ".........", "....v....", ".v.....W.", "...W.....", "......v..", ".W.......", "....v..W."])
m.box(4.5, 4, 2.3, 11.5, 8, 3.5, "paper", n=["ttttttt", ".KK.KK.", "ttttttt"]).box(1.5, 10, 7, 2.5, 12, 9, "steel").box(13.5, 10, 7, 14.5, 12, 9, "steel")
m.box(1.7, 12, 7.5, 2.4, 14.5, 8.5, "steel").box(13.6, 12, 7.5, 14.3, 14.5, 8.5, "steel").box(1.7, 14.5, 7.5, 14.3, 15.2, 8.5, "steel")

m = new("quantum_paperweight", "iso", 0.86)
m.box(2, 0, 2, 14, 1.5, 14, "purple:metal").box(3, 1.5, 3, 13, 2.5, 13, "gold:metal")
m.box(6.5, 4, 6.5, 9.5, 7, 9.5, "blue:glass", rot=("y", 45)).box(4.8, 5.2, 4.8, 11.2, 5.7, 11.2, "cyan:flat", rot=("x", 22.5)).box(4.8, 5.2, 4.8, 11.2, 5.7, 11.2, "violet:flat", rot=("z", -22.5))
m.box(3.5, 2.5, 3.5, 12.5, 7.5, 12.5, "glass:glass", alpha=70).box(4.5, 7.5, 4.5, 11.5, 9.5, 11.5, "glass:glass", alpha=70).box(6, 9.5, 6, 10, 10.5, 10, "glass:glass", alpha=100)

m = new("self_aware_toaster", "iso", 0.86)
m.box(2, 1, 4, 14, 10, 12, "iron:metal", n=["............", "..RR....RR..", "..RX....RX..", "............", "...KKKKKK...", "....K..K....", "............"], w=["........", "..KKKK..", "..KkkK..", "..KkkK..", "..KKKK.."])
m.box(2.5, 10, 4.5, 13.5, 11, 11.5, "silver:metal", u=[".KKKKKKKKK.", ".KOOOOOOOK.", "...........", "...........", ".KOOOOOOOK.", ".KKKKKKKKK."])
m.box(4, 10.5, 5.4, 12, 14, 6.8, "cork:rough").box(4, 10.5, 9.2, 12, 13, 10.6, "cork:rough")
m.box(1, 6, 7, 2, 8, 9, "black").box(14, 3, 6, 14.75, 5, 10, "black").box(3, 0, 5, 5, 1, 11, "black").box(11, 0, 5, 13, 1, 11, "black")
m.box(3.5, 14, 6, 4, 15.5, 6.5, "steel") if False else m.box(12.5, 11, 10, 13, 15, 10.5, "steel").box(12, 15, 9.5, 13.5, 16, 11, "red:flat")

m = new("hoarding_license", "iso", 0.82)
m.box(1.5, 0, 3, 14.5, 7, 13, "wood:wood", n=["............", "............", "...TTTTTT...", "...TtTtTT...", "...TTTTTR...", "............"]).box(2.5, 7, 4, 13.5, 8, 12, "gold:rough")
for x, z, c, h in ((4, 5, "gold", 9.5), (7, 7, "gold", 10.5), (10, 5.5, "gold", 9.5), (5, 9, "cyan", 9.5), (9.5, 9, "red", 9.5), (7, 4.8, "green", 9)):
    m.box(x, 8, z, x + 2, h, z + 2, c + ":glass", rot=("y", 22.5))
m.box(1, 7, 11.5, 15, 13, 13, "wood:wood", rot=("x", -22.5, (8, 7, 13)))
for x in (1.25, 13):
    m.box(x, 0, 2.75, x + 1.75, 7.25, 13.25, "gold")
m.box(7, 4.5, 2.25, 9, 7.5, 3, "gold:metal", n=["GG", "KK", "GG"])

m = new("trophy_of_wasted_time", "iso", 0.8)
m.box(4, 0, 4, 12, 2, 12, "dark:wood", n=[".GGGGGG."]).box(5, 2, 5, 11, 3, 11, "gold:metal").box(7, 3, 7, 9, 6, 9, "gold")
m.box(5.5, 6, 5.5, 10.5, 7, 10.5, "gold:metal").box(4, 7, 4, 12, 13, 12, "gold:metal", n=["..WWWW..", ".WWKWWW.", ".WWKKWW.", ".WWWWWW.", "..WWWW.."]).box(3.5, 13, 3.5, 12.5, 14, 12.5, "gold:metal").box(4.5, 14, 4.5, 11.5, 14.1, 11.5, "void:flat")
for s in (0, 1):
    f = (lambda a, b: (a, b)) if not s else (lambda a, b: (16 - b, 16 - a))
    for a, b, y0, y1 in ((1.5, 4, 11, 12), (1.5, 2.5, 8, 11), (2.5, 4, 8, 9)):
        x0, x1 = f(a, b)
        m.box(x0, y0, 7.25, x1, y1, 8.75, "gold")

m = new("seed_of_regret", "iso", 0.95)
m.box(5, 2, 5, 11, 9, 11, "plum:rough", n=["......", ".V..V.", ".V..V.", "......", "..VV..", ".V..V."]).box(4, 3, 6, 5, 8, 10, "plum:rough").box(11, 3, 6, 12, 8, 10, "plum:rough").box(6, 3, 4, 10, 4.5, 5, "plum:rough").box(6, 3, 11, 10, 8, 12, "plum:rough")
m.box(6, 9, 6, 10, 10, 10, "plum:rough").box(6, 1, 6, 10, 2, 10, "plum:rough").box(7.5, 10, 7.5, 8.5, 13, 8.5, "dark:wood").box(8.5, 12, 7.5, 11, 13, 8.5, "dark:wood").box(10, 10.5, 7, 12, 12, 9, "green", rot=("z", -22.5)).box(6, 5.4, 4.7, 6.6, 6.6, 5, "cyan:flat")

m = new("chaos_snack", "tilt", 1.0)
m.box(5, 5, 6, 11, 11, 10, "red:glass").box(5.5, 5.5, 5.4, 10.5, 10.5, 10.6, "crimson:glass", n=["O....", ".OY..", "..YO.", "...O.", "....."]).box(6, 4.5, 6.5, 10, 11.5, 9.5, "red")
for s in (-1, 1):
    for i, (h, z) in enumerate(((1, 0.8), (2.2, 1.2), (3.4, 1.6))):
        x = 8 + s * (3.6 + i * 1.3)
        m.box(x - 0.65, 8 - h, 8 - z, x + 0.65, 8 + h, 8 + z, "purple" if i % 2 else "violet")

m = new("flower_power_bouquet", "low", 0.86)
for i, (y0, y1, a) in enumerate(((0, 2, 7), (2, 4, 6.2), (4, 6, 5.4), (6, 8.5, 4.6))):
    m.box(a, y0, a, 16 - a, y1, 16 - a, "paper", n=["CCCCCC"] if i == 1 else ["."], w=["CCCCCC"] if i == 1 else ["."])
m.box(4.2, 8.5, 4.2, 11.8, 9.5, 11.8, "green:rough")
for x, y, z, c, k in ((3.5, 9.5, 4, "pink", "glow"), (7, 11, 4, "gold", "orange"), (10, 9.5, 4.5, "blue", "white"), (4, 11, 8, "violet", "glow"), (8, 12.5, 8, "red", "glow"), (10.5, 11, 8.5, "white", "glow")):
    m.box(x - 0.5, y, z - 0.5, x + 2.5, y + 1.5, z + 2.5, c).box(x + 0.25, y + 0.5, z - 0.9, x + 1.75, y + 2, z + 1.75, k)

# ---- keepsakes
m = new("first_torch", "low", 0.95)
m.box(7, 1, 7, 9, 10, 9, "wood:wood").box(6.5, 5, 6.5, 9.5, 6.5, 9.5, "red").box(9.5, 4, 7, 10, 6, 8, "red", rot=("z", 22.5)).box(6.6, 9, 6.6, 9.4, 10.5, 9.4, "black")
m.box(6.5, 10.5, 6.5, 9.5, 13, 9.5, "orange:flat").box(7, 12, 7, 9, 14.5, 9, "glow:flat").box(7.5, 14, 7.5, 8.5, 15.5, 8.5, "glow:flat")

m = new("front_door_key", "tilt", 1.0)
for x0, y0, x1, y1 in ((5, 14, 11, 15), (5, 9, 11, 10), (4, 10, 5, 14), (11, 10, 12, 14)):
    m.box(x0, y0, 7, x1, y1, 9, "gold")
m.box(7, 1, 7.25, 9, 9, 8.75, "gold:metal").box(9, 1, 7.4, 11.5, 2.5, 8.6, "gold").box(9, 3.5, 7.4, 11, 5, 8.6, "gold").box(6.6, 8, 6.8, 9.4, 9, 9.2, "bronze").box(5, 10, 7.6, 11, 14, 8.4, "red:glass", alpha=170)
m.box(4.4, 6, 7.5, 5, 12.5, 8, "crimson", rot=("z", -22.5))

m = new("potato_sack", "iso", 0.86)
m.box(3, 0, 3.5, 13, 8, 12.5, "sack:wood", n=["..........", "...BBBB...", "...BWWB...", "...BWWB...", "...BBBB...", "...B..B..."]).box(4, 8, 4.5, 12, 10, 11.5, "sack:wood").box(5, 10, 5.5, 11, 11, 10.5, "crimson").box(4, 11, 4.5, 12, 12, 11.5, "sack:wood")
m.box(5, 11.5, 5.5, 8, 14, 8, "potato:rough").box(8, 11.5, 6, 11, 13.5, 9, "potato:rough").box(6, 11.5, 8, 9, 13.5, 10.5, "potato:rough")

m = new("foreman_tag", "tilt", 1.0)
m.box(3, 2, 7, 13, 11, 9, "gold:metal", n=["..........", "..KKKKK...", ".KK.KKKK..", "....K..K..", "...KK.....", "..KK......", ".KK.......", ".........."]).box(4, 11, 7, 12, 12.5, 9, "gold").box(5.5, 12.5, 7.4, 6.5, 15, 8.6, "steel").box(9.5, 12.5, 7.4, 10.5, 15, 8.6, "steel").box(5.5, 15, 7.4, 10.5, 16, 8.6, "steel")

m = new("bookmark", "tilt", 1.0)
m.box(5.5, 3, 7.5, 10.5, 13, 8.5, "crimson", n=["GGGGG", ".....", "..P..", ".PvP.", "PvWvP", ".PvP.", "..P..", ".....", "GGGGG"]).box(5, 13, 7, 11, 14.5, 9, "gold:metal").box(5.5, 1.5, 7.5, 7, 3, 8.5, "crimson").box(9, 1.5, 7.5, 10.5, 3, 8.5, "crimson").box(7.5, 14.5, 7.6, 8.5, 16, 8.4, "violet")

m = new("ender_passport", "tilt", 1.0)
m.box(3, 1.5, 6.5, 13, 14.5, 7.25, "teal", n=["..........", ".GGGGGGGG.", "..........", "...EEEE...", "..EEKKEE..", "..EKKKKE..", "..EEKKEE..", "...EEEE...", "..........", ".GGGGGGGG.", "...GGGG..."])
m.box(3.4, 2, 7.25, 12.6, 14, 8.75, "paper:wood").box(3, 1.5, 8.75, 13, 14.5, 9.5, "teal").box(12.6, 1.5, 6.6, 13.2, 14.5, 9.4, "teal")

m = new("breakfast_program", "tilt", 1.0)
m.box(2, 2, 7.25, 14, 14, 8.75, "blue", n=["...iIIIIIi..", "...iIIKKIi..", "...iIIKKIi..", "...iIIIIIi..", "............", ".TTTTTTTTTT.", ".TTTHHHHTTT.", ".TTHNNNNHTT.", ".TTHNNNNHTT.", ".TTHNNNNHTT.", ".TTTTTTTTTT."]).box(5, 10.5, 7, 11, 14, 7.25, "silver:metal", n=["......", "...KK.", "...KK."])

m = new("tongue_guard", "iso", 0.9)
m.box(3, 3, 3, 13, 4.5, 13, "black").box(3, 4.5, 3, 13, 8, 4.5, "cyan").box(3, 4.5, 4.5, 4.5, 8, 13, "cyan").box(11.5, 4.5, 4.5, 13, 8, 13, "cyan").box(5, 4.5, 1, 11, 6, 12, "pink:rough", u=["..mm..", "..mm..", "..mm.."]).box(5.5, 3.5, 0, 10.5, 5.5, 1.5, "pink:rough")

m = new("receipt_shoebox", "iso", 0.84)
m.box(2, 0, 3, 14, 7, 13, "orange", n=["............", "..TTTTTTTT..", "..TKKKKTTT..", "..TKKTTKKT..", "..TTTTTTTT.."]).box(1.5, 5.5, 2.5, 14.5, 7.5, 3.5, "bronze").box(1.5, 5.5, 12.5, 14.5, 7.5, 13.5, "bronze").box(1.5, 5.5, 3.5, 2.5, 7.5, 12.5, "bronze").box(13.5, 5.5, 3.5, 14.5, 7.5, 12.5, "bronze")
for i, (x, z, h, a) in enumerate(((3.5, 4.5, 12, 0), (6, 6, 13.5, -22.5), (4, 7.5, 11.5, 22.5), (7, 9, 12.5, 0), (4.5, 10.5, 13, -22.5))):
    m.box(x, 6, z, x + 5, h, z + 0.6, "white", rot=("z", a) if a else None, n=[".....", ".iii.", ".....", ".ii..", ".iR.."])

m = new("jar_lid", "iso", 0.95)
m.box(2, 3, 2, 14, 6.5, 14, "steel", **{f: ["I.I.I.I.I.I.", "i.i.i.i.i.i.", "i.i.i.i.i.i."] for f in "nswe"}).box(3, 6.5, 3, 13, 7.5, 13, "iron:metal").box(5, 7.5, 5, 11, 8.25, 11, "purple:glass", u=[".OYYO.", "OYVVYO", "YVVVVY", "YVVVVY", "OYVVYO", ".OYYO."])
for x, z in ((3.5, 3.5), (11.5, 3.5), (3.5, 11.5), (11.5, 11.5)):
    m.box(x, 7.5, z, x + 1, 8, z + 1, "gold")

m = new("florist_ribbon", "tilt", 1.0)
for s, a in ((1, 22.5), (-1, -22.5)):
    x = lambda v: 8 + s * v
    b = lambda x0, x1, *r: (min(x(x0), x(x1)), r[0], r[1], max(x(x0), x(x1)), r[2], r[3])
    m.box(*b(1, 6.5, 8, 7, 9.2, 9), "pink", rot=("z", a, (8, 9, 8))).box(*b(1, 6.5, 11.8, 7, 13, 9), "pink", rot=("z", a, (8, 11, 8))).box(*b(6, 7.2, 8.5, 6.9, 13.5, 9.1), "pink", rot=("z", a, (8, 10, 8))).box(*b(0.3, 2.3, 1.5, 7.4, 9, 8.6), "pink:rough", rot=("z", a, (8, 9.5, 8)))
m.box(6.5, 8.5, 6.5, 9.5, 12, 9.5, "gold:metal")

m = new("red_pen", "tilt", 1.0)
m.box(7, 4, 7, 9, 12, 9, "red:metal", rot=("z", -45, (8, 8, 8))).box(6.8, 12, 6.8, 9.2, 15.5, 9.2, "crimson:metal", rot=("z", -45, (8, 8, 8))).box(6.8, 11.2, 6.8, 9.2, 12, 9.2, "gold", rot=("z", -45, (8, 8, 8)))
m.box(9.2, 11, 7.6, 9.8, 15, 8.4, "gold", rot=("z", -45, (8, 8, 8))).box(7.2, 2.4, 7.2, 8.8, 4, 8.8, "gold", rot=("z", -45, (8, 8, 8))).box(7.6, 0.6, 7.6, 8.4, 2.4, 8.4, "silver", rot=("z", -45, (8, 8, 8)))

m = new("seed_apology", "tilt", 1.0)
m.box(1.5, 2, 7, 14.5, 11, 9, "white", n=["ii.........ii", ".ii.......ii.", "..ii.....ii..", "...ii...ii...", "....ii.ii....", ".....iii.....", "............."]).box(6.5, 4.5, 6.4, 9.5, 7.5, 7, "purple:glass", rot=("z", 45))
m.box(7.5, 11, 7.6, 8.5, 13.5, 8.4, "green").box(4.5, 13, 7.5, 7.5, 14.5, 8.5, "green", rot=("z", -22.5)).box(8.5, 13, 7.5, 11.5, 14.5, 8.5, "green", rot=("z", 22.5))

m = new("picket_sign", "tilt", 1.0)
m.box(7.25, 0, 7.5, 8.75, 8, 9, "wood:wood").box(1.5, 7, 6.5, 14.5, 15, 7.5, "paper", n=[".............", ".KGKG..RRRRR.", "WKGKGK.......", "WKGKGK.RRRR..", ".KGKG........", ".......RRRRR."])

m = new("one_piece_of_paper", "tilt", 1.0)
# framed, of course
m.box(1.5, 2, 8, 14.5, 14, 8.75, "white", n=[".............", "...GGGGGGG...", ".............", "...bbbbbbb...", "....bbbbb....", ".............", "...bbbbbbb...", ".............", "..bbb........", "............."])
for x0, y0, x1, y1 in ((0.5, 13, 15.5, 14.5), (0.5, 1.5, 15.5, 3), (0.5, 3, 2, 13), (14, 3, 15.5, 13)):
    m.box(x0, y0, 7.2, x1, y1, 9, "gold:metal")
m.disc(11, 5.6, 1.5, 7.3, 8, "red").box(10.2, 2.6, 7.5, 10.9, 4.4, 7.9, "red").box(11.1, 2.6, 7.5, 11.8, 4.4, 7.9, "red")

m = new("exit_interview", "tilt", 1.0)
m.box(3, 1, 8, 13, 14, 9, "wood:wood").box(4, 1.75, 7.4, 12, 12.75, 8, "paper", n=[".EEEE...", ".EKEKE..", ".EEEEE..", ".EKKKE..", "........", ".KKKKKK.", ".KKKK...", "........", ".R.R.RR.", "..R....."]).box(5.5, 12.5, 7, 10.5, 14, 8.5, "steel:metal").box(7, 14, 7.4, 9, 15.25, 8.2, "steel")

m = new("red_button", "iso", 0.86)
m.box(1.5, 0, 1.5, 14.5, 3.5, 14.5, "gold", **{f: ["GGKKGGKKGGKKG", "GKKGGKKGGKKGG", "KKGGKKGGKKGGK"] for f in "nswe"}).box(2.5, 3.5, 2.5, 13.5, 4.5, 13.5, "steel:metal").box(4, 4.5, 4, 12, 7, 12, "red:metal").box(5, 7, 5, 11, 8, 11, "red:metal")

m = new("runner_up_crown", "iso")
for x0, z0, x1, z1 in ((2.5, 2.5, 13.5, 3.75), (2.5, 12.25, 13.5, 13.5), (2.5, 3.75, 3.75, 12.25), (12.25, 3.75, 13.5, 12.25)):
    m.box(x0, 2.5, z0, x1, 7.5, z1, "silver:metal")
    m.box(x0 - 0.3, 1.75, z0 - 0.3, x1 + 0.3, 2.75, z1 + 0.3, "silver@-1")
for x, z, h in ((2.5, 2.5, 3.5), (11, 2.5, 3.5), (2.5, 12.25, 3.5), (11, 12.25, 3.5), (6.5, 2.5, 5), (6.5, 12.25, 5)):
    m.box(x, 7.5, z, x + 2.5 + (z and x == 6.5) * 0.5, 7.5 + h * 0.55, z + 1.25, "silver").box(x + 0.75, 7.5 + h * 0.55, z, x + 2, 7.5 + h, z + 1.25, "silver@1")
for x in (2.5, 12.25):
    m.box(x, 7.5, 6.5, x + 1.25, 10.25, 9.5, "silver").box(x, 10.25, 7.25, x + 1.25, 12.5, 8.75, "silver@1")
m.box(6.75, 4, 2, 9.25, 6, 2.6, "red:glass").box(3.75, 4.25, 2.1, 5, 5.5, 2.6, "blue:flat").box(11, 4.25, 2.1, 12.25, 5.5, 2.6, "green:flat").box(2, 4, 6.75, 2.6, 6, 9.25, "violet:glass")

m = new("chaos_salt", "iso", 0.88)
m.box(4.5, 1, 4.5, 11.5, 6, 11.5, "red:rough").box(4, 0, 4, 12, 1, 12, "glass").box(4, 1, 4, 12, 10, 12, "glass:glass", alpha=80).box(4, 10, 4, 12, 13, 12, "steel:metal").box(5, 13, 5, 11, 14, 11, "steel:metal", u=["......", ".K..K.", "......", ".K..K."])

m = new("range_card", "iso", 0.9)
# a paper target on a wooden stand
m.box(1.5, 0, 3, 3, 1.25, 13, "wood:wood").box(13, 0, 3, 14.5, 1.25, 13, "wood:wood").box(1.75, 1.25, 7.25, 2.75, 15, 8.75, "wood:wood").box(13.25, 1.25, 7.25, 14.25, 15, 8.75, "wood:wood").box(2.75, 13.5, 7.4, 13.25, 14.5, 8.6, "wood")
m.box(3.5, 2.5, 7.5, 12.5, 13.5, 8.25, "white", n=["RRRRRRRRR", "R.......R", "R.RRRRR.R", "R.R...R.R", "R.R.K.R.R", "R.R...R.R", "R.RRRRR.R", "R.......R", "RRRRRRRRR"])
for x, y in ((5, 10.4), (9.6, 5.6), (8.6, 8.8)):
    m.box(x, y, 7.2, x + 1, y + 1, 7.5, "black:flat")

m = new("last_excuse", "tilt", 1.0)
# an alarm clock with two bells, and the note that explains it
m.disc(8, 7, 5.5, 6.5, 10.5, "red").disc(8, 7, 4.5, 6, 6.5, "white:flat")
m.box(7.6, 7, 5.6, 8.4, 10.2, 6, "black:flat").box(8.4, 6.6, 5.6, 10.6, 7.4, 6, "black:flat").box(7.4, 10.8, 5.8, 8.6, 11.3, 6, "red:flat")
for x in (3.2, 9.8):
    m.box(x, 12, 7.2, x + 3, 13.5, 9.8, "gold:metal").box(x + 0.75, 13.5, 7.75, x + 2.25, 14.3, 9.25, "gold")
m.box(7.4, 12.5, 8, 8.6, 15, 9, "steel").box(3.8, 0.3, 7.5, 5.2, 2.6, 9.5, "steel").box(10.8, 0.3, 7.5, 12.2, 2.6, 9.5, "steel")
m.box(9, 1, 5, 14.5, 6, 5.4, "gold@1:flat", rot=("z", -22.5), n=[".....", ".kkk.", ".....", ".kk..", "....."])

# ---- papers and cards: thin, but with real depth where it matters
m = new("arcane_homework", "iso", 0.95)
# an open exercise book, a quill in its ink, marks in red
m.box(1, 1, 3, 15, 1.75, 14, "purple").box(1.75, 1.75, 3.6, 7.75, 3, 13.4, "paper", u=["......", ".PPPP.", "......", ".PPP..", "......", ".PPPP.", "......", ".PP..."]).box(8.25, 1.75, 3.6, 14.25, 3, 13.4, "paper", u=["......", ".PPPP.", "......", ".PPP..", "......", "..RRR.", "..R...", "..RR.."]).box(7.75, 1.75, 3.6, 8.25, 2.6, 13.4, "paper@-1")
m.box(10.5, 1, 0.2, 14, 4, 2.8, "black:glass").box(11.2, 4, 0.7, 13.3, 4.8, 2.3, "gold").box(11.9, 4.8, 1.2, 12.5, 14.5, 1.8, "white", rot=("z", 22.5, (12.2, 4.8, 1.5))).box(12.5, 8.5, 1.3, 14, 14.2, 1.7, "violet", rot=("z", 22.5, (12.2, 4.8, 1.5))).box(11, 9.5, 1.3, 11.9, 13.4, 1.7, "violet@1", rot=("z", 22.5, (12.2, 4.8, 1.5)))
m = new("blood_contract", "tilt")
m.box(3, 3, 7.6, 13, 13, 8.2, "paper", n=["..........", ".XXXXXXX..", "..........", ".XXXX.XX..", "..........", ".XXXXXX...", "..........", ".XXX......"]).box(2, 13, 7, 14, 15, 9, "paper@-1:wood").box(2, 1, 7, 14, 3, 9, "paper@-1:wood")
for x in (1, 14):
    m.box(x, 13.4, 7.4, x + 1, 14.6, 8.6, "dark").box(x, 1.4, 7.4, x + 1, 2.6, 8.6, "dark")
m.disc(10.5, 5, 2, 6.6, 7.6, "red:metal").box(10, 0.5, 6.7, 11, 3.2, 7.3, "red").box(9.8, 4.5, 6.3, 11.2, 5.6, 6.6, "crimson:flat")
m = new("gregtech_tax_return", "iso", 0.95)
# a pile of forms that does not lie straight, with the stamp still on it
for i, (dx, dz) in enumerate(((0, 0), (0.7, -0.4), (-0.5, 0.3), (0.4, 0.5), (-0.2, -0.3), (0.3, 0.1))):
    top = ["eeeeeeeeee", "eEEEEEEEEe", "..........", ".kkkk..kk.", "..........", ".kkk...kk.", "..........", ".kkkkk.kk."] if i == 5 else ["."]
    m.box(2.5 + dx, i * 1.1, 2 + dz, 13 + dx, i * 1.1 + 1.1, 14 + dz, "white" if i % 2 else "paper", u=top)
m.box(8, 6.6, 8.5, 12, 7.8, 12, "red").box(9.2, 7.8, 9.5, 10.8, 10.5, 11, "wood:wood").box(8.6, 10.5, 8.9, 11.4, 12.5, 11.6, "wood:wood")
m.box(3.5, 6.6, 3, 7.5, 6.72, 5, "red:flat", rot=("y", 22.5))
m = new("bee_union_card", "tilt", 1)
m.box(1, 3, 7.25, 15, 13, 8.5, "orange:metal").box(2, 4, 6.9, 14, 12, 7.25, "paper", n=["............", ".......KKKK.", "............", ".......kkk..", "............", ".......kk.R.", ".........RR.", "............"])
m.box(3, 6, 5.8, 7.5, 9.5, 6.9, "gold", n=["GKGK.", "GKGKK", "GKGKK", "GKGK."]).box(3.5, 9.5, 5.9, 5.2, 11.2, 6.6, "white:glass").box(5.4, 9.5, 5.9, 7, 10.8, 6.6, "white:glass").box(7.4, 7, 6.2, 8, 8, 6.9, "black")
m = new("gun_permit", "tilt")
m.box(1, 3, 7.25, 15, 13, 8.5, "cyan@-1:metal").box(2, 4, 6.9, 14, 12, 7.25, "white", n=["cccccccccccc", "............", ".......kkkk.", "............", ".......kkk..", "............", ".......kkkk.", "............"])
m.box(3, 5, 6.5, 7.5, 9.7, 6.9, "steel@-1", n=[".TTT.", ".KTK.", ".TTT.", "bbbbb", "bbbbb"]).box(10.5, 4.3, 6.4, 13.5, 6, 6.9, "red", rot=("z", 22.5))
m = new("hall_pass", "tilt")
m.box(1, 4, 7.5, 10.5, 12, 8.5, "violet", n=[".........", ".ppppp...", ".........", ".pppp....", ".........", ".RR.RR.R.", "..R..R.R."]).box(11, 4, 7.5, 15, 12, 8.5, "violet@-1", n=["....", ".GG.", ".GG.", "....", ".pp.", ".pp."])
for y in (4.5, 6.5, 8.5, 10.5):
    m.box(10.5, y, 7.7, 11, y + 1, 8.3, "purple:flat")
m.box(2, 12, 7.6, 4, 13.5, 8.4, "green", rot=("z", 22.5)).box(4.5, 12, 7.6, 6, 13, 8.4, "green@1", rot=("z", -22.5))
m = new("map_of_nowhere", "tilt")
m.box(2, 2.5, 7.5, 14, 13.5, 8.3, "paper", n=["....ee......", ".eee....BB..", ".ee....BBBB.", "............", "...R........", "............", "....R.....h.", ".BB..R...hh.", "BBBB......h.", ".BB........."]).box(1, 2, 7, 2.5, 14, 9, "paper@-1:wood").box(13.5, 2, 7, 15, 14, 9, "paper@-1:wood")
m.disc(8.5, 7.8, 2.5, 7.1, 7.5, "purple:flat").disc(8.5, 7.8, 1.5, 6.8, 7.1, "void:flat").box(8.2, 7.6, 6.6, 8.8, 8.2, 6.8, "white:flat")

# ---- the companion mod: blocks fill their own 16 units, items work like the ones above
MOD = []


def mod(name, view="iso", **kw):
    MOD.append(Model(name, view, ns="sithcompanion", **kw))
    return MOD[-1]


for flag in (False, True):
    m = mod("quest_mailbox" + "_full" * flag, block=True)
    m.box(6.5, 0, 6.5, 9.5, 6, 9.5, "wood:wood").box(3.5, 6, 2, 12.5, 7, 14, "steel:metal")
    m.box(3.5, 7, 2, 12.5, 12, 14, "blue:metal", n=[".........", ".IIIIIII.", ".IKKKKKI.", ".IIIIIII.", "........."], e=["............", "...GG..GG...", "..G..GG..G..", "...GG..GG...", "............"], w=["............", "...GG..GG...", "..G..GG..G..", "...GG..GG...", "............"])
    m.box(4.5, 12, 2, 11.5, 13.5, 14, "blue").box(5.5, 13.5, 2, 10.5, 14.25, 14, "blue@1")
    if flag:
        m.box(12.5, 8, 8, 13.2, 15, 9, "red:flat").box(12.5, 12.5, 4.5, 13.2, 15, 8, "red:flat").box(5, 8.6, 0.8, 11, 11, 2, "white", n=["iKKKKi", ".iRRi."])
    else:
        m.box(12.5, 8, 8, 13.2, 9, 14, "red:flat").box(12.5, 8, 11.5, 13.2, 11, 14, "red:flat")

m = mod("experience_fountain", block=True)
m.box(1, 0, 1, 15, 2, 15, "stone").box(2, 2, 2, 14, 3, 14, "stone@1").box(3, 3, 3, 13, 5, 13, "green:glass", u=["EEEEEEEEEE", "EeEEEEEEeE", "EEELLLLEEE", "EELLYYLLEE", "EELYYYYLEE", "EELYYYYLEE", "EELLYYLLEE", "EEELLLLEEE", "EeEEEEEEeE", "EEEEEEEEEE"])
for x0, z0, x1, z1 in ((1, 1, 15, 3), (1, 13, 15, 15), (1, 3, 3, 13), (13, 3, 15, 13)):
    m.box(x0, 3, z0, x1, 7, z1, "stone")
for x in (0.5, 13.5):
    for z in (0.5, 13.5):
        m.box(x, 0, z, x + 2, 8, z + 2, "gold:metal")
m = mod("party_cannon", block=True)
m.box(2, 0, 5, 4, 7, 11, "wood:wood").box(12, 0, 5, 14, 7, 11, "wood:wood").box(4, 4, 3, 12, 12, 15, "violet:metal", u=["GG......", "..GG....", "....GG..", "......GG", "GG......", "..GG....", "....GG..", "......GG", "GG......", "..GG....", "....GG..", "......GG"])
m.box(3.5, 3.5, 0.5, 12.5, 12.5, 3, "gold:metal", n=["GGGGGGGGG", "GKKKKKKKG", "GKKMKKCKG", "GKKKKKKKG", "GKLKKKKKG", "GKKKKEKKG", "GKBKKKKKG", "GKKKKKKKG", "GGGGGGGGG"]).box(6.5, 6.5, 15, 9.5, 9.5, 16, "gold")
for x in (0.5, 14):
    m.box(x, 1, 5.5, x + 1.5, 7, 10.5, "dark:wood", e=["..G..", ".....", "G.G.G", ".....", "..G.."], w=["..G..", ".....", "G.G.G", ".....", "..G.."])
m = mod("honest_duplicator", block=True)
face = ["............", ".WWWWWWWWWW.", ".WRRWWWRRWW.", ".WRRWWWRRWW.", ".WWWWWWWWWW.", "............", "..G......G..", "............"]
m.box(1, 0, 1, 15, 2, 15, "steel:metal", d=["." * 14] * 4 + ["....KKKKKK...."] * 6 + ["." * 14] * 4).box(2, 2, 2, 14, 13, 14, "red", n=face, s=face, e=face, w=face).box(1, 13, 1, 15, 15, 15, "steel:metal", u=["." * 14] * 3 + ["...RRRRRRRR..."] * 8 + ["." * 14] * 3)
for x in (1, 13.5):
    for z in (1, 13.5):
        m.box(x, 2, z, x + 1.5, 13, z + 1.5, "gold")

m = mod("matter_press", block=True)
m.box(0, 0, 0, 16, 3, 16, "steel:metal").box(3, 3, 3, 13, 4, 13, "dark:metal").box(5, 4, 5, 11, 8, 11, "purple:glass", u=["CCCCCC", "CWWWWC", "CWCCWC", "CWCCWC", "CWWWWC", "CCCCCC"])
m.box(4, 8, 4, 12, 10, 12, "gold:metal").box(6.5, 10, 6.5, 9.5, 13, 9.5, "steel@1:metal").box(1, 13, 1, 15, 16, 15, "steel:metal", u=["." * 14] * 4 + ["....KKKKKK...."] * 6 + ["." * 14] * 4)
for x in (0.5, 13.5):
    for z in (0.5, 13.5):
        m.box(x, 3, z, x + 2, 13, z + 2, "gold:metal")

for name, shell, gem in [("compactor", "bronze", "blue"), ("compactor_2", "gold", "orange"), ("compactor_3", "violet", "pink")]:
    m = mod(name, "iso")
    m.box(3, 2, 4, 13, 5, 12, shell + ":metal").box(4, 5, 5, 12, 7, 11, gem + ":glass").box(3, 7, 4, 13, 10, 12, shell + ":metal")
    m.box(6, 10, 6, 10, 11, 10, "steel:metal").box(5, 11, 7, 11, 12, 9, "steel@1:metal").box(2, 3, 6, 3, 9, 10, "steel:metal").box(13, 3, 6, 14, 9, 10, "steel:metal")

m = mod("fortune_cookie", "low")
m.box(2, 4, 5, 7, 8, 11, "cork@1", rot=("z", -22.5, (8, 6, 8))).box(9, 4, 5, 14, 8, 11, "cork@1", rot=("z", 22.5, (8, 6, 8))).box(5.5, 6, 5.6, 10.5, 10, 10.4, "cork").box(3.5, 3, 7, 12, 4.2, 9, "white", rot=("z", 22.5), n=["KK.KKK.."])
m = mod("friend_compass", "tilt")
m.disc(8, 8, 6, 6.8, 9.2, "gold:metal").disc(8, 8, 4.6, 6.2, 6.8, "white:flat")
m.box(7.4, 8, 5.7, 8.6, 11.8, 6.2, "pink:flat", rot=("z", -22.5, (8, 8, 6))).box(7.4, 4.4, 5.7, 8.6, 8, 6.2, "blue:flat", rot=("z", -22.5, (8, 8, 6))).box(7.2, 7.2, 5.4, 8.8, 8.8, 5.7, "gold").box(7, 14, 7.2, 9, 15.6, 8.8, "gold")
m = mod("oops_button", "iso")
m.box(2, 0, 2, 14, 3, 14, "white", **{f: ["............", ".BB.BB.BB.B.", "............"] for f in "nswe"}).box(3, 3, 3, 13, 4, 13, "steel:metal").box(4, 4, 4, 12, 7, 12, "blue:metal", u=["........", "..WWW...", ".W...W..", ".....W..", ".W...W..", "WWWWW...", ".W......", "........"])
m = mod("house_critic", "tilt")
m.box(1.5, 2.5, 7.5, 14.5, 12, 8.5, "paper", n=[".............", ".KKKKK.......", ".............", ".kkkk........", ".............", ".GGGGG.......", "............."])
m.box(3, 5, 6.6, 7, 9, 7.5, "potato@-1:flat", n=["....", "K..K", ".tt.", ".tt."]).box(2.6, 9, 6.2, 7.4, 10, 7.5, "red").box(3.6, 10, 6.4, 7.8, 11, 7.5, "red").box(5, 11, 6.7, 5.7, 11.7, 7.3, "red")
m = mod("scrapbook", "iso")
m.box(1.5, 3, 2.5, 14.5, 4, 13.5, "leather").box(2, 4, 3, 14, 7.5, 13, "paper:wood").box(1.5, 7.5, 2.5, 14.5, 8.5, 13.5, "leather", u=[".............", "..WWWWW......", "..WCCCW..RR..", "..WCECW.RRRR.", "..WEEEW.RRRR.", "..WWWWW..RR..", ".............", "...GGGGGGG...", "............."])
m.box(14, 3, 2.5, 15, 8.5, 13.5, "leather@-1").box(5, 2.8, 2.2, 6, 8.8, 13.8, "red").box(4.5, 8.5, 1.8, 6.5, 9.2, 3.2, "red")

if __name__ == "__main__":
    root = Path(sys.argv[1])
    shots = write(ALL, root)
    if len(sys.argv) > 3:
        shots |= write(MOD, sys.argv[3])
    if len(sys.argv) > 2:
        W, C = 9, 120
        im = Image.new("RGB", (W * C, (len(shots) + W - 1) // W * C), (139, 139, 139))
        d = ImageDraw.Draw(im)
        for k, (n, s) in enumerate(shots.items()):
            x, y = k % W * C, k // W * C
            im.paste(s, (x + 12, y + 2), s)
            d.text((x + 4, y + 104), n[:19], fill=(20, 20, 20))
        im.save(sys.argv[2])
    print(len(shots), "models")

"""16x16 icons for the silly goal items, in the style of the mods they come from.

Each icon is hand-drawn pixel art, or a real sprite recoloured. Colours are ramps sampled
from the mod textures of the ingredients, so the icons share the mods' palettes.
Art: one char per pixel, '.' is clear; a palette maps the other chars to colours.
"""
import colorsys

from silly_goals import png_read


def sprite(assets, tex):
    """16x16 RGBA list from 'ns:item/x'; first frame of animated textures."""
    ns, path = tex.split(':', 1)
    data = assets.read(f'assets/{ns}/textures/{path}.png')
    if data is None:
        raise SystemExit(f'texture {tex} not found')
    img = png_read(data)
    if img is None:
        raise SystemExit(f'texture {tex} is interlaced or 16-bit; pick another')
    w, _, px = img
    return [px[(y * w // 16) * w + x * w // 16] for y in range(16) for x in range(16)]


def lum(p):
    return 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]


def ramp(assets, tex, n=4):
    """n colours, dark to light, sampled from a texture's opaque pixels."""
    solid = sorted((p for p in sprite(assets, tex) if p[3] > 128), key=lum)
    out = []
    for i in range(n):
        part = solid[i * len(solid) // n:(i + 1) * len(solid) // n] or solid[-1:]
        out.append(tuple(sum(p[c] for p in part) // len(part) for c in range(3)))
    return out


def shades(chars, colors):
    return dict(zip(chars, colors))


def dark(c, f=0.45):
    return tuple(int(v * f) for v in c)


def recolor(px, colors, keep=None):
    """Map each pixel's brightness rank onto a ramp; keep(p) pixels stay as they are."""
    levels = sorted({round(lum(p)) for p in px if p[3] and not (keep and keep(p))})
    out = []
    for p in px:
        if not p[3] or (keep and keep(p)):
            out.append(p)
            continue
        i = levels.index(round(lum(p))) * len(colors) // len(levels)
        out.append(colors[i] + (p[3],))
    return out


def draw(px, art, pal, ox=0, oy=0):
    assert len({len(row) for row in art}) == 1, art
    out = list(px)
    for y, row in enumerate(art):
        for x, ch in enumerate(row):
            if ch != '.' and 0 <= x + ox < 16 and 0 <= y + oy < 16:
                out[(y + oy) * 16 + x + ox] = pal[ch] + (255,)
    return out


def blank():
    return [(0, 0, 0, 0)] * 256


def outline(px, color):
    """Dark edge on clear pixels that touch the drawing, like vanilla item icons."""
    out = list(px)
    for i, p in enumerate(px):
        x, y = i % 16, i // 16
        if not p[3] and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and px[(y + dy) * 16 + x + dx][3]
                            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            out[i] = color + (255,)
    return out


RED = [(90, 10, 14), (150, 20, 24), (210, 40, 36), (255, 90, 70)]
GLASS = [(70, 90, 110), (150, 190, 210), (205, 230, 240), (250, 255, 255)]
INK = (40, 30, 50)
WHITE = (250, 250, 245)


def icons(assets):
    """{goal id: 16x16 RGBA list}."""
    r = lambda tex, n=4: ramp(assets, tex, n)
    s = lambda tex: sprite(assets, tex)
    iron, gold = r('minecraft:item/iron_ingot'), r('minecraft:item/gold_ingot')
    out = {}

    model = r('hostilenetworks:item/blank_data_model')
    out['self_aware_toaster'] = draw(blank(), [
        '................',
        '...KK......KK...',
        '..KpqK....KpqK..',
        '..KpqK....KpqK..',
        '.KKKKKKKKKKKKKK.',
        'KddddddddddddddK',
        'KdccccccccccccbK',
        'KdcRrccccccRrcbK',
        'KdcrrccccccrrcbK',
        'KdccccccccccccbK',
        'KdccccKKKKccccbK',
        'KdccccccccccchbK',
        'KbbbbbbbbbbbbbbK',
        '.KKKKKKKKKKKKKK.',
        '.Kaa........aaK.',
        '.KKK........KKK.'],
        {**shades('abcd', iron), 'K': dark(iron[0]), 'p': model[2], 'q': model[3],
         'r': RED[1], 'R': RED[3], 'h': gold[3]})

    sculk = r('minecraft:block/sculk')
    out['encyclopedia_of_too_much'] = recolor(s('minecraft:item/enchanted_book'),
                                              sculk[1:] + [(90, 230, 220)], keep=lambda p: lum(p) > 150)

    ars = r('ars_nouveau:item/source_gem')
    paper = r('ars_nouveau:item/blank_parchment')
    out['arcane_homework'] = draw(blank(), [
        '..KKKKKKKKKK....',
        '..KeeeeeeeeeK...',
        '..KeiiiiiiieK...',
        '..KeeeeeeeeeeK..',
        '..KeiiiiieeaeK..',
        '..KeeeeeeeaAaK..',
        '..KeiiiiiiiaeK..',
        '..KeeeeeeeeeeK..',
        '..KeiiiiiiiieK..',
        '..KeeeeeeeeeeK..',
        '..KeiiiieeeeeK..',
        '..KeeeeeeeeeK...',
        '..KeiiiiieeK....',
        '..KeeeeeeeK.....',
        '..KKKKKKKK......',
        '................'],
        {'K': dark(paper[0]), 'e': paper[3], 'i': ars[1], 'a': ars[2], 'A': ars[3]})

    out['blood_contract'] = draw(blank(), [
        '................',
        '.KKKKKKKKKKKKKK.',
        'KddcccccccccccdK',
        '.KKcccccccccccK.',
        '..KcssssscccccK.',
        '..KcccccccccccK.',
        '..KcsssssssscK..',
        '..KcccccccccccK.',
        '..KcssssscccccK.',
        '..KcccccccccOOK.',
        '..KcssscccOrROK.',
        '.KKcccccccOrrOK.',
        'KddcccccccdOrdK.',
        '.KKKKKKKKKrKrKK.',
        '..........r.rr..',
        '............rR..'],
        {'K': dark(paper[0]), 'c': paper[3], 'd': paper[1], 's': RED[1],
         'O': RED[0], 'r': RED[2], 'R': RED[3]})

    dia = r('minecraft:item/diamond')
    gunm = r('minecraft:item/netherite_ingot')
    out['gun_permit'] = draw(blank(), [
        '................',
        '................',
        '.KKKKKKKKKKKKKK.',
        'KDDDDDDDDDDDDDDK',
        'KDwwwwwwwwwwwwDK',
        'KDwKKKKKwssswwDK',
        'KDwKgggKwwwwwwDK',
        'KDwKgGgKwssswwDK',
        'KDwKgggKwwwwwwDK',
        'KDwKKKKKwsswwwDK',
        'KDwwwwwwwwwwwwDK',
        'KDwRRwwwwiiiiwDK',
        'KDDDDDDDDDDDDDDK',
        '.KKKKKKKKKKKKKK.',
        '................',
        '................'],
        {'K': dark(dia[0]), 'D': dia[2], 'w': WHITE, 's': (150, 150, 160), 'g': gunm[1],
         'G': gunm[3], 'R': RED[2], 'i': INK})

    ins = r('mysticalagradditions:item/insanium_ingot')
    out['seed_of_regret'] = draw(blank(), [
        '........KKKK....',
        '.......KwwwwK...',
        '.......KwKKwK...',
        '.......KwK.KlK..',
        '.......KwK.KllK.',
        '.......KwK.KK...',
        '......KbcK......',
        '.....KbccdK.....',
        '....KbcccKdK....',
        '....KbccKcdK....',
        '...KbcccccKdK...',
        '...KbccccccdK...',
        '...KbccccccdK...',
        '....KacccddK....',
        '.....KaaddK.....',
        '......KKKK......'],
        {'K': dark(ins[0]), 'a': ins[0], 'd': ins[1], 'c': ins[2], 'b': ins[3],
         'w': (110, 100, 55), 'l': (150, 115, 55)})

    honey = r('minecraft:item/honeycomb')
    out['bee_union_card'] = draw(blank(), [
        '................',
        '.KKKKKKKKKKKKKK.',
        'KhhhhhhhhhhhhhhK',
        'Kh' 'cccwwcwwcccc' 'hK',
        'Kh' 'ccwWWwWWwccc' 'hK',
        'Kh' 'cccwwcwwcccc' 'hK',
        'Kh' 'ccKKKKKKKKKc' 'hK',
        'Kh' 'cKyybbyybyyK' 'hK',
        'Kh' 'KKyybbyybKyK' 'hK',
        'Kh' 'cKyybbyybyyK' 'hK',
        'Kh' 'ccKKKKKKKKKc' 'hK',
        'Kh' 'cmmmmmcmmmcc' 'hK',
        'KhhhhhhhhhhhhhhK',
        '.KKKKKKKKKKKKKK.',
        '................',
        '................'],
        {'K': (40, 28, 16), 'h': honey[2], 'c': (252, 238, 190), 'y': (255, 205, 50),
         'b': (110, 70, 30), 'w': (150, 200, 235), 'W': WHITE, 'm': honey[1]})

    wood = r('minecraft:block/oak_planks')
    out['hoarding_license'] = draw(blank(), [
        '.....KKKKKK.....',
        '...KKGgGdGgKK...',
        '.KoGgGgGgeGgGoK.',
        '.KKKKKKKKKKKKKK.',
        '.KwwwwwwwwwwwwK.',
        '.KiiiiiiiiiiiiK.',
        '.KKKKKKggKKKKKK.',
        '.KwwwwKgGKwwwwK.',
        '.KvvvvKKKKvvvvK.',
        '.KvvvvvvvvvvvvK.',
        '.KwwwwwwwwwwwwK.',
        '.KvvvvvvvvvvvvK.',
        '.KiiiiiiiiiiiiK.',
        '.KKKKKKKKKKKKKK.',
        '..gG........Gg..',
        '................'],
        {'K': dark(wood[0]), 'w': wood[2], 'v': wood[1], 'i': iron[2], 'g': gold[2], 'G': gold[3],
         'd': (120, 240, 230), 'e': (60, 220, 100), 'o': gold[1]})

    out['do_not_lick_battery'] = draw(s('powah:item/battery_nitro'), [
        'y..............y',
        '.y............y.',
        '..y..........Y..',
        '................',
        '................',
        '................',
        'Y..............y',
        '.y............y.',
        'y..............Y',
        '................',
        '................',
        '................',
        '................',
        '..Y..........y..',
        '.y............y.',
        'y..............Y'],
        {'y': (255, 220, 60), 'Y': (255, 250, 200)})

    chaos = r('draconicevolution:item/components/chaotic_energy_core')
    out['chaos_snack'] = draw(blank(), [
        '................',
        '................',
        '................',
        '................',
        '......KKKK......',
        'KK..KKRRrrKK..KK',
        'KWK.KRWRrrrK.KWK',
        'KwWKRRRrrrrdKWwK',
        'KwwKRrrrrrddKwwK',
        'KwWKrrrrrdddKWwK',
        'KWK.KrrrdddK.KWK',
        'KK..KKddddKK..KK',
        '......KKKK......',
        '................',
        '................',
        '................'],
        {'K': (25, 10, 20), 'w': (110, 50, 140), 'W': (175, 105, 205), 'R': (255, 130, 60),
         'r': chaos[3], 'd': chaos[2]})

    gt = r('gtceu:item/nan_certificate')
    out['gregtech_tax_return'] = draw(blank(), [
        '..KKKKKKKKK.....',
        '..KbbbbbbbbKK...',
        '..KbbbbbbbbKwK..',
        '..KwwwwwwwwKKKK.',
        '..KwiiiiiwwwwwK.',
        '..KwwwwwwwwwwwK.',
        '..KwiiiiiiiiiwK.',
        '..KwwwwwwwwwwwK.',
        '..KwiiiiiiiiiwK.',
        '..KwwwwwwwwwwwK.',
        '..KwiiiiwwRRRwK.',
        '..KwwwwwwRwwwRK.',
        '..KwiiiwwRwwwRK.',
        '..KwwwwwwwRRRwK.',
        '..KKKKKKKKKKKKK.',
        '................'],
        {'K': dark(gt[0]), 'b': gt[2], 'w': WHITE, 'i': (120, 120, 130), 'R': RED[2]})

    neut = r('avaritia:item/resource/neutron/neutron_ingot')
    meat = r('avaritia:item/foods/cosmic_meatballs/layer_0')
    out['neutron_casserole'] = draw(blank(), [
        '.....s...s......',
        '......s...s.....',
        '.....s...s......',
        '.......KKK......',
        '.......KcK......',
        '...KKKKKKKKKK...',
        '..KbcccccccccK..',
        '.KbbbbbbbbbbbbK.',
        '.KKKKKKKKKKKKKK.',
        'KKmMmmMmmMmMmmKK',
        'KaKKKKKKKKKKKKaK',
        'KKbccccccccccbKK',
        '.KbbbbbbbbbbbbK.',
        '.KabbbbbbbbbbaK.',
        '..KKKKKKKKKKKK..',
        '................'],
        {'K': dark(neut[0], .5), 'a': neut[1], 'b': neut[2], 'c': neut[3], 'm': meat[1],
         'M': meat[3], 's': (220, 220, 230)})

    mana = r('botania:item/mana_pearl')
    pink = r('botania:item/pixie_dust')
    head = ['.Pp.', 'PccP', 'pccp', '.pp.']
    px = draw(blank(), ['.ll..........ll.',
                        'lLll.llllll.llLl',
                        '.lLlllllllllllL.',
                        '..llllllllllll..'], {'l': (60, 130, 50), 'L': (110, 180, 80)}, 0, 4)
    for (x, y), (c1, c2, mid) in zip([(1, 2), (6, 0), (11, 2), (3, 4), (9, 4)],
                                     [(pink[3], pink[2], (255, 230, 120)), ((240, 200, 255), (190, 120, 230), (255, 230, 120)),
                                      (mana[3], mana[2], WHITE), ((255, 245, 170), (255, 210, 80), (230, 120, 40)),
                                      (RED[3], RED[2], (255, 230, 120))]):
        px = draw(px, head, {'P': c1, 'p': c2, 'c': mid}, x, y)
    px = draw(px, ['KwWwwwwwwwwK',
                   '.KwWwwwwwwK.',
                   '.KwwWwwwwwK.',
                   '..KbbBbbbK..',
                   '..KwwWwwwK..',
                   '...KwwWwK...',
                   '...KwwwwK...',
                   '....KwwK....',
                   '.....KK.....'],
              {'K': (90, 70, 60), 'w': (232, 220, 200), 'W': WHITE, 'b': mana[1], 'B': mana[3]}, 2, 7)
    out['flower_power_bouquet'] = outline(px, (30, 25, 35))

    sps = r('minecraft:item/amethyst_shard')
    out['black_hole_in_a_jar'] = draw(blank(), [
        '....KKKKKKKKK...',
        '....KlllllllK...',
        '....KLLLLLLLK...',
        '.....KgggggK....',
        '....KgwwwwwgK...',
        '...KgwwwwwwwgK..',
        '..KgwwpPPPpwwgK.',
        '..KgwpPOOOPpwgK.',
        '..KgwpPOOOPpwgK.',
        '..KgwwpPPPpwwgK.',
        '..KgwwwwwwwwwgK.',
        '..KgwswwwwwswgK.',
        '..KgwwwwwwwwwgK.',
        '...KgggggggggK..',
        '....KKKKKKKKK...',
        '................'],
        {'K': dark(GLASS[0]), 'g': GLASS[1], 'w': (30, 30, 50), 'l': sps[1], 'L': sps[3],
         'p': sps[1], 'P': sps[2], 'O': (6, 4, 10), 's': WHITE})

    quant = r('ae2:item/quantum_entangled_singularity')
    sky = r('ae2:item/fluix_crystal')
    out['quantum_paperweight'] = draw(blank(), [
        '................',
        '................',
        '.....KKKKKK.....',
        '...KKwwggggKK...',
        '..KwwggggggggK..',
        '.KwggggqqggggdK.',
        '.KwgggqQQqgggdK.',
        '.KggqQQWWQQqgdK.',
        '.KggggqQQqgggdK.',
        '.KgggggqqggggdK.',
        'KKKKKKKKKKKKKKKK',
        'KfFffffffffffffK',
        'KsSssssssssssssK',
        'KssssssssssssssK',
        '.KKKKKKKKKKKKKK.',
        '................'],
        {'K': dark(GLASS[0]), 'g': (185, 215, 230), 'w': WHITE, 'd': GLASS[1], 'q': quant[1],
         'Q': quant[2], 'W': quant[3], 'f': sky[2], 'F': sky[3], 's': (44, 44, 58), 'S': (70, 70, 90)})

    out['golden_potato'] = recolor(s('minecraft:item/baked_potato'), [dark(gold[0], .7)] + gold)

    fluix = r('ae2:item/fluix_crystal')
    out['bucket_of_nothing'] = draw(recolor(s('minecraft:item/bucket'), [dark(fluix[0], .6)] + fluix), [
        '................',
        '................',
        '................',
        '................',
        '.....s....S.....',
        '...S.....s......',
        '........S...s...',
        '................'],
        {'s': (170, 150, 230), 'S': WHITE})

    cobble = r('minecraft:block/cobblestone')
    dirt = r('minecraft:block/dirt')
    dirt_tex = s('minecraft:block/dirt')
    shade = lambda c, f: tuple(min(255, int(v * f)) for v in c[:3])
    px = blank()
    for fy in range(8):  # front face: the real dirt texture at half size
        for fx in range(8):
            px[(3 + fy) * 16 + 3 + fx] = dirt_tex[fy * 32 + fx * 2][:3] + (255,)
    for i in range(8):  # top face lighter, right face darker
        px[1 * 16 + 5 + i] = shade(dirt_tex[i * 2], 1.25) + (255,)
        px[2 * 16 + 4 + i] = shade(dirt_tex[32 + i * 2], 1.25) + (255,)
        px[(2 + i) * 16 + 11] = shade(dirt_tex[i * 32 + 30], .65) + (255,)
        px[(1 + i) * 16 + 12] = shade(dirt_tex[i * 32 + 28], .65) + (255,)
    px = outline(px, dark(dirt[0], .5))
    out['monument_to_dirt'] = draw(px, [
        '..KKKKKKKKKKK...',
        '...KccgGccK.....',
        '..KKKKKKKKKKK...',
        '.KeeeEeeeEeeeK..',
        'KKKKKKKKKKKKKKK.'],
        {'K': dark(dirt[0], .5), 'c': cobble[2], 'g': gold[2], 'G': gold[3],
         'e': (90, 150, 60), 'E': (130, 190, 80)}, 1, 11)

    ingot = s('minecraft:item/gold_ingot')
    rainbow = []
    for p in range(256):
        x, y = p % 16, p // 16
        q = ingot[p]
        if not q[3]:
            rainbow.append(q)
            continue
        v = 0.45 + 0.55 * lum(q) / 255
        rgb = colorsys.hsv_to_rgb(((x + y) / 20) % 1, 0.65, v)
        rainbow.append(tuple(int(c * 255) for c in rgb) + (255,))
    out['overkill_ingot'] = draw(rainbow, [
        '................',
        '..W.............',
        '.WWW........W...',
        '..W........WWW..',
        '............W...'],
        {'W': WHITE})

    matrix = r('avaritia:item/resource/crystal/crystal_matrix_ingot')
    out['trophy_of_wasted_time'] = draw(blank(), [
        '.KKKKKKKKKKKKKK.',
        'KKgGGGGGGGGGGgKK',
        'KgKgGGGGGGGGgKgK',
        'KgKggGGeEgggGKgK',
        'KgKgggeOOegggKgK',
        '.KgKgggeegggKgK.',
        '..KKggggggggKK..',
        '....KggggggK....',
        '.....KKggKK.....',
        '.......KK.......',
        '......KgGK......',
        '......KggK......',
        '....KKKKKKKK....',
        '...KmmmMMmmmK...',
        '..KmmmmmmmmmmK..',
        '..KKKKKKKKKKKK..'],
        {'K': dark(gold[0], .5), 'g': gold[2], 'G': gold[3], 'e': (120, 60, 200),
         'E': (230, 200, 255), 'O': (20, 10, 40), 'm': matrix[1], 'M': matrix[3]})

    for k, px in out.items():
        assert len(px) == 256, k
    return out

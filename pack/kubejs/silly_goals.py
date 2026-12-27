#!/usr/bin/env python3
"""Single source for the silly goal items. Run it after any change:

    python -I kubejs/silly_goals.py

It writes startup_scripts/silly_items.js, server_scripts/silly_recipes.js
and one texture per item. Each recipe is drawn as a picture of
its item; the texture is that picture with every slot coloured like its ingredient.
"""
import glob
import json
import os
import re
import struct
import sys
import zipfile
import zlib
from collections import Counter

HERE = os.path.dirname(os.path.abspath(__file__))
GAME = os.path.dirname(HERE)
VANILLA = os.path.expanduser('~/.local/share/PrismLauncher/libraries/com/mojang/minecraft/1.20.1/minecraft-1.20.1-client.jar')
sys.path.insert(0, HERE)  # python -I leaves the script folder off sys.path
from silly_models import MODELS, bounds, write_models  # noqa: E402

# Ingredient helpers. Strings are plain item ids.
def sing(name):
    return {'sing': name}

def aware(mob):
    return {'aware': mob}

def gun(name):
    return {'gun': name}

BOOK64 = {'book64': True}

# Creative items that Avaritia's own extreme-table recipes make. They are steps on the way to the
# tier 2 and 3 goals. (id, needs): needs is another creative item that its recipe uses.
CREATIVE = [('mekanism:creative_fluid_tank', None), ('mekanism:creative_chemical_tank', None),
            ('mekanism:creative_bin', None), ('botania:creative_pool', None), ('botania:mana_tablet', None),
            ('draconicevolution:creative_capacitor', None),
            ('draconicevolution:creative_op_capacitor', 'draconicevolution:creative_capacitor'),
            ('ae2:creative_energy_cell', None), ('mekanism:creative_energy_cube', None),
            ('storagedrawers:creative_storage_upgrade', None)]

# Each goal: id, name, tier (1-3), tooltip, how it is made.
# 'table': ('ec', tier) Extended Crafting,
#          ('grid',) crafting table, ('ars',) Enchanting Apparatus.
# 'block': True makes it a placeable block with the 3D model from silly_models.py.
# Patterns are pictures of the item. Every ingredient has a reason, and only a plain frame repeats.
# Each keepsake (recipes/keepsakes.txt) goes into its goal. Blank edge rows and columns are trimmed.
GOALS = [
    # ---------------- Tier 1, cheapest first ----------------
    dict(id='self_aware_toaster', name='Self-Aware Toaster', tier=1, table=('ec', 2), block=True,
         tip='It knows what you did to the Wither. Many, many times.',
         pattern=[' W D ',
                  'IIIII',
                  'IHSEI',
                  'ICOMI',
                  'F   F'],
         key={'W': aware('minecraft:wither'), 'D': aware('minecraft:ender_dragon'),
              'H': aware('minecraft:warden'), 'E': aware('minecraft:elder_guardian'),
              'I': 'minecraft:iron_block', 'S': 'hostilenetworks:sim_chamber',
              'C': 'computercraft:computer_advanced', 'O': 'kubejs:breakfast_program',
              'M': 'computercraft:monitor_advanced', 'F': 'hostilenetworks:loot_fabricator'}),
    dict(id='encyclopedia_of_too_much', name='Encyclopedia of Too Much', tier=1, table=('ec', 2),
         tip='Every enchantment, at levels nobody asked for.',
         pattern=['HHHHH',
                  'HBSBH',
                  'HBLBK',
                  'HHHHH'],
         key={'H': 'minecraft:leather', 'B': BOOK64, 'S': 'apotheosis:echoing_sculkshelf',
              'L': 'apotheosis:ender_library', 'K': 'kubejs:bookmark'}),
    dict(id='arcane_homework', name='Overdue Arcane Homework', tier=1, table=('ars',),
         tip='The wixies ate the first draft.',
         reagent='ars_nouveau:archmage_spell_book', source=10000,
         pedestals=['kubejs:hall_pass', 'minecraft:writable_book',
                    'ars_nouveau:thread_gliding', 'ars_nouveau:thread_undying',
                    'arseng:source_storage_cell_256k', 'ars_nouveau:source_gem_block',
                    'ars_nouveau:source_gem_block', 'ars_nouveau:wilden_tribute']),
    dict(id='blood_contract', name='Contract Signed in Blood (Yours)', tier=1, table=('ec', 2),
         tip='The fine print says you owe the altar forever.',
         pattern=['PPPPP',
                  'PRDAP',
                  'PGONP',
                  'PPPPP'],
         key={'P': 'minecraft:paper', 'R': 'bloodmagic:bettercapacityrune2',
              'D': 'bloodmagic:ritualdivinerdusk', 'A': 'bloodmagic:accelerationrune2',
              'G': 'bloodmagic:soulgemgreater', 'O': 'bloodmagic:archmagebloodorb', 'N': 'kubejs:red_pen'}),
    dict(id='gun_permit', name='Unnecessary Gun Permit', tier=1, table=('ec', 2),
         tip='Valid for one (1) minigun and all of your bad decisions.',
         pattern=['PPPPP',
                  'PRMSP',
                  'PICIP',
                  'PPGPP'],
         key={'P': 'minecraft:paper', 'R': gun('glock_17'), 'M': gun('minigun'), 'S': gun('ai_awp'),
              'I': 'minecraft:ink_sac', 'C': 'kubejs:range_card', 'G': 'kubejs:gold_coin'}),
    dict(id='seed_of_regret', name='Seed of Regret', tier=1, table=('ec', 2),
         tip='Grows nothing. Cost everything.',
         pattern=['  W  ',
                  ' NAD ',
                  '  V  ',
                  ' SSS '],
         key={'W': 'mysticalagriculture:awakened_supremium_watering_can',
              'N': 'mysticalagriculture:nether_star_seeds', 'A': 'kubejs:seed_apology',
              'D': 'mysticalagriculture:dragon_egg_seeds', 'V': 'mysticalagriculture:neutronium_seeds',
              'S': 'mysticalagradditions:insanium_block'}),
    dict(id='bee_union_card', name='Bee Union Membership Card', tier=1, table=('ec', 2),
         tip='Grants the right to negotiate with bees. They still say no.',
         pattern=['WWWWW',
                  'WHUCW',
                  'WSPTW',
                  'WWWWW'],
         key={'W': 'minecraft:honeycomb_block', 'H': 'modularbees:modular_beehive_core',
              'U': 'productivebees:upgrade_productivity_4', 'C': 'modularbees:modular_centrifuge_core',
              'S': 'modularbees:modular_beehive_stacker', 'P': 'kubejs:picket_sign',
              'T': 'modularbees:upgrade_time_2'}),
    dict(id='hoarding_license', name='Licence to Hoard', tier=1, table=('ec', 2), block=True,
         tip='Legally entitles you to keep all of it. Forever.',
         pattern=['CCCCC',
                  'CSBTC',
                  'CDKOC',
                  'CCCCC'],
         key={'C': 'minecraft:chest', 'S': 'sophisticatedbackpacks:stack_upgrade_omega_tier',
              'B': 'industrialforegoing:supreme_black_hole_unit',
              'T': 'sophisticatedstorage:stack_upgrade_omega_tier', 'D': 'storagedrawers:controller',
              'K': 'kubejs:front_door_key', 'O': 'miniutilities:the_final_opinium_core'}),
    dict(id='do_not_lick_battery', name='Very Powerful Battery (Do Not Lick)', tier=1, table=('ec', 2),
         tip='You licked it, did you not.',
         pattern=['  T  ',
                  ' CPC ',
                  ' CRC ',
                  ' CUC ',
                  ' CGC '],
         key={'T': 'powah:energizing_rod_nitro', 'C': 'powah:energy_cell_nitro', 'P': 'powah:solar_panel_nitro',
              'R': 'powah:reactor_nitro', 'U': 'fluxnetworks:gargantuan_flux_storage',
              'G': 'kubejs:tongue_guard'}),
    dict(id='chaos_snack', name='Chaos Snack', tier=1, table=('ec', 2),
         tip='Part of a balanced breakfast of pure entropy.',
         food=dict(hunger=4, saturation=1, effect=('minecraft:nausea', 300, 0)),
         pattern=['P N P',
                  'PHKHP',
                  'PSUSP'],
         key={'N': 'kubejs:chaos_salt', 'P': 'minecraft:paper', 'S': 'minecraft:sugar',
              'H': 'draconicadditions:item_stable_chaos', 'K': 'draconicevolution:chaotic_core',
              'U': 'draconicadditions:item_unstable_chaos'}),
    dict(id='gregtech_tax_return', name='GregTech Tax Return (Audited)', tier=1, table=('ec', 2),
         tip='Itemized deduction: your sanity.',
         pattern=['PPPPP',
                  'PHWEP',
                  'PCSCP',
                  'PPNPP'],
         key={'P': 'minecraft:paper', 'H': 'gtceu:high_performance_computation_array',
              'W': 'gtceu:wetware_processor_mainframe', 'E': 'gtceu:energy_cluster',
              'C': 'kubejs:platinum_coin', 'S': 'kubejs:receipt_shoebox', 'N': 'gtceu:nan_certificate'}),
    dict(id='neutron_casserole', name='Neutron Casserole', tier=1, table=('ec', 2), block=True,
         tip='Serves one. Weighs as much as a small moon. Place it, then right-click to eat.',
         eat=dict(hunger=20, saturation=4, effect=('minecraft:slowness', 600, 4)),
         pattern=['  L  ',
                  'NMCSN',
                  'NEIEN',
                  'NNNNN',
                  '  H  '],
         key={'L': 'kubejs:casserole_lid', 'N': 'avaritia:neutron_ingot', 'M': 'avaritia:cosmic_meatballs',
              'C': 'avaritia:endless_cake', 'S': 'avaritia:ultimate_stew', 'E': 'avaritia:endest_pearl',
              'I': 'avaritia:infinity_ingot', 'H': 'avaritia:densest_neutron_compressor'}),
    dict(id='flower_power_bouquet', name='Bouquet of Excessive Flower Power', tier=1, table=('ec', 2),
         tip='Contains roughly a hundred mana pools worth of feelings.',
         pattern=[' OLU ',
                  ' ZMY ',
                  '  R  ',
                  '  G  ',
                  '  G  '],
         key={'O': 'botania:floating_orechid', 'L': 'botania:floating_loonium',
              'U': 'botania:floating_shulk_me_not', 'Z': 'botanicalextramachinery:mazarine_spark',
              'M': 'botanicalextramachinery:catalyst_mana_infinity',
              'Y': 'botanicalextramachinery:aureate_spark', 'R': 'kubejs:florist_ribbon',
              'G': 'botanicadds:gaiasteel_block'}),
    dict(id='black_hole_in_a_jar', name='Black Hole in a Jar', tier=1, table=('ec', 2), block=True,
         tip='Do not open. Do not shake. Do not look.',
         pattern=[' CLC ',
                  'G S G',
                  'GIBIG',
                  'G I G',
                  ' CFC '],
         key={'C': 'mekanism:sps_casing', 'L': 'kubejs:jar_lid', 'G': 'mekanismgenerators:reactor_glass',
              'S': 'mekanism_extras:qio_drive_singularity', 'I': 'mekanism_extras:infinite_induction_cell',
              'B': 'evolvedmekanism:qio_drive_black_hole', 'F': 'mekanismgenerators:fusion_reactor_controller'}),
    dict(id='quantum_paperweight', name='Quantum Paperweight', tier=1, table=('ec', 2), block=True,
         tip='Holds down exactly one piece of paper. In every timeline.',
         pattern=[' GGG ',
                  'GOQDG',
                  'GGGGG',
                  'RRRRR',
                  '  P  '],
         key={'G': 'ae2:quartz_vibrant_glass', 'O': 'neoecoae:eco_quantum_omni_cell_256m',
              'Q': 'advanced_quantum_engineering:experimental_quantum_core',
              'D': 'advanced_ae:quantum_storage_256', 'R': 'ae2:quantum_ring', 'P': 'kubejs:one_piece_of_paper'}),
    dict(id='golden_potato', name='The Golden Potato of Mild Inconvenience', tier=1,
         table=('grid',),
         tip='1,000,000 potatoes went into this. Was it worth it?',
         food=dict(hunger=20, saturation=2, effect=('minecraft:levitation', 200, 0)),
         pattern=[' G ',
                  'GSG',
                  ' B '],
         key={'G': 'minecraft:gold_block', 'S': sing('potato'), 'B': 'kubejs:potato_sack'}),
    # ---------------- Tier 2: need tier 1 goals and Avaritia's creative items ----------------
    dict(id='bucket_of_nothing', name='Certified Bucket of Nothing', tier=2, table=('ec', 2), block=True,
         tip='Contains 0 mB of absolutely nothing. The empty slots are the point.',
         pattern=['T V K',
                  'E M E',
                  'E Q E',
                  ' EBE '],
         key={'T': 'mekanism:creative_fluid_tank', 'K': 'mekanism:creative_chemical_tank', 'V': sing('void'),
              'E': 'ae2:spatial_storage_cell_128', 'M': 'kubejs:map_of_nowhere',
              'Q': 'kubejs:quantum_paperweight', 'B': 'mekanism:creative_bin'}),
    dict(id='monument_to_dirt', name='Monument to Dirt', tier=2, table=('ec', 3), block=True,
         tip='Every magic mod, stacked on a mountain of dirt. Truly a work of art.',
         pattern=['   A   ',
                  '  B F  ',
                  '  S E  ',
                  '  CPC  ',
                  '  CTC  ',
                  'DDDDDDD'],
         key={'A': 'kubejs:arcane_homework', 'B': 'kubejs:blood_contract', 'F': 'kubejs:flower_power_bouquet',
              'S': 'kubejs:seed_of_regret', 'E': 'kubejs:encyclopedia_of_too_much', 'C': sing('cobblestone'),
              'P': 'botania:creative_pool', 'T': 'kubejs:foreman_tag', 'D': sing('dirt')}),
    dict(id='overkill_ingot', name='Ingot of Pure Overkill', tier=2, table=('ec', 2),
         tip='There was no reason to make this.',
         pattern=['IIIII',
                  'IJTKI',
                  'ILXCI',
                  'IOESI',
                  'IIIII'],
         key={'I': 'avaritia:infinity_ingot', 'J': 'kubejs:black_hole_in_a_jar',
              'T': 'kubejs:gregtech_tax_return', 'K': 'kubejs:chaos_snack', 'L': 'kubejs:do_not_lick_battery',
              'X': 'kubejs:bucket_of_nothing', 'C': 'kubejs:neutron_casserole',
              'O': 'draconicevolution:creative_op_capacitor', 'E': 'kubejs:last_excuse', 'S': sing('infinity')}),
    # ---------------- Tier 3 ----------------
    dict(id='trophy_of_wasted_time', name='Trophy of Wasted Time', tier=3, table=('ec', 3), block=True, stack=1,
         tip='Awarded for doing all of the silly things. Go outside.',
         pattern=['RGZHBPR',
                  'R MTO R',
                  '  XYW  ',
                  '   N   ',
                  '   N   ',
                  '  KKK  '],
         key={'R': sing('rotten_flesh'), 'G': 'kubejs:gun_permit', 'Z': 'kubejs:self_aware_toaster',
              'H': 'kubejs:hoarding_license', 'B': 'kubejs:bee_union_card', 'P': 'kubejs:golden_potato',
              'M': 'kubejs:monument_to_dirt', 'T': 'kubejs:first_torch', 'O': 'kubejs:overkill_ingot',
              'X': 'ae2:creative_energy_cell', 'Y': 'mekanism:creative_energy_cube',
              'W': 'storagedrawers:creative_storage_upgrade', 'N': 'avaritia:infinity_ingot',
              'K': 'extendedcrafting:the_ultimate_block'}),
]

# Joke singularities live in config/extendedcrafting/singularities; listed here for the quests.
SINGULARITIES = [('void', 'Void Singularity', '10,000 empty glass bottles in the Quantum Compressor.'),
                 ('dirt', 'Dirt Singularity', '50,000 dirt. Yes, really.'),
                 ('cobblestone', 'Cobblestone Singularity', '50,000 cobblestone. Your cobble generator finally has a purpose.'),
                 ('potato', 'Potato Singularity', '1,000,000 potatoes. All of them real.'),
                 ('rotten_flesh', 'Rotten Flesh Singularity', '20,000 rotten flesh. Mob farms, go.'),
                 ('infinity', 'Infinity Singularity', '64 Infinity Ingots, compressed. Peak wastefulness.')]


# ---------------------------------------------------------------- mod assets

class Assets:
    """Read models, textures and names from the mod jars and the vanilla client jar."""

    def __init__(self):
        self.jars = {}
        paths = sorted(glob.glob(os.path.join(GAME, 'mods', '*.jar'))) + [VANILLA]
        for p in paths:
            try:
                z = zipfile.ZipFile(p)
            except (OSError, zipfile.BadZipFile):
                continue
            for n in z.namelist():
                if n.startswith('assets/'):
                    self.jars.setdefault(n, z)
        self.names = {}
        for n, z in self.jars.items():
            if n.endswith('/lang/en_us.json'):
                try:
                    self.names.update(json.loads(z.read(n)))
                except ValueError:
                    pass

    def read(self, path):
        z = self.jars.get(path)
        return z.read(path) if z else None

    def name(self, item):
        ns, path = item.split(':', 1)
        return self.names.get(f'item.{ns}.{path}') or self.names.get(f'block.{ns}.{path}') \
            or path.replace('_', ' ').title()

    def texture(self, item):
        """First texture of an item's model, following parents; None when not found."""
        ns, path = item.split(':', 1)
        model = f'{ns}:item/{path}'
        for _ in range(6):
            mns, mpath = model.split(':', 1) if ':' in model else ('minecraft', model)
            raw = self.read(f'assets/{mns}/models/{mpath}.json')
            if raw is None:
                break
            m = json.loads(raw)
            tex = m.get('textures', {})
            for k in ('layer0', 'all', 'front', 'side', 'top', 'texture', 'particle'):
                if isinstance(tex.get(k), str) and not tex[k].startswith('#'):
                    t = tex[k] if ':' in tex[k] else 'minecraft:' + tex[k]
                    tns, tpath = t.split(':', 1)
                    png = self.read(f'assets/{tns}/textures/{tpath}.png')
                    if png:
                        return png
            model = m.get('parent', '')
            if not model:
                break
        png = self.read(f'assets/{ns}/textures/item/{path}.png') or self.read(f'assets/{ns}/textures/block/{path}.png')
        return png


# ---------------------------------------------------------------- PNG (stdlib only)

def png_read(data):
    """Decode a non-interlaced 8-bit-or-less PNG to (w, h, [(r,g,b,a)...])."""
    pos, chunks = 8, []
    while pos < len(data):
        n, typ = struct.unpack('>I4s', data[pos:pos + 8])
        chunks.append((typ, data[pos + 8:pos + 8 + n]))
        pos += 12 + n
    hdr = dict(chunks)[b'IHDR']
    w, h, depth, ctype, _, _, interlace = struct.unpack('>IIBBBBB', hdr)
    if interlace or depth not in (1, 2, 4, 8):
        return None
    plte = next((c for t, c in chunks if t == b'PLTE'), b'')
    trns = next((c for t, c in chunks if t == b'tRNS'), b'')
    raw = zlib.decompress(b''.join(c for t, c in chunks if t == b'IDAT'))
    chans = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    bpp = max(1, chans * depth // 8)
    stride = (w * chans * depth + 7) // 8
    rows, prev, i = [], bytearray(stride), 0
    for _ in range(h):
        f, line = raw[i], bytearray(raw[i + 1:i + 1 + stride])
        i += 1 + stride
        for x in range(stride):
            a = line[x - bpp] if x >= bpp else 0
            b = prev[x]
            c = prev[x - bpp] if x >= bpp else 0
            if f == 1:
                line[x] = (line[x] + a) & 255
            elif f == 2:
                line[x] = (line[x] + b) & 255
            elif f == 3:
                line[x] = (line[x] + (a + b) // 2) & 255
            elif f == 4:
                p = a + b - c
                pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
                line[x] = (line[x] + (a if pa <= pb and pa <= pc else b if pb <= pc else c)) & 255
        rows.append(line)
        prev = line
    px = []
    for line in rows:
        if depth < 8:
            vals = []
            for byte in line:
                for s in range(8 - depth, -1, -depth):
                    vals.append((byte >> s) & ((1 << depth) - 1))
            vals = vals[:w * chans]
        else:
            vals = list(line)
        for x in range(w):
            v = vals[x * chans:(x + 1) * chans]
            if ctype == 6:
                px.append(tuple(v))
            elif ctype == 2:
                px.append((*v, 255))
            elif ctype == 3:
                k = v[0]
                rgb = tuple(plte[k * 3:k * 3 + 3]) or (0, 0, 0)
                px.append((*rgb, trns[k] if k < len(trns) else 255))
            elif ctype == 0:
                g = v[0] * 255 // ((1 << depth) - 1)
                px.append((g, g, g, 255))
            else:
                px.append((v[0], v[0], v[0], v[1]))
    return w, h, px


def png_write(path, w, h, px):
    raw = b''.join(b'\x00' + bytes(c for p in px[y * w:(y + 1) * w] for c in p) for y in range(h))
    def chunk(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    with open(path, 'wb') as f:
        f.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
                + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


# ---------------------------------------------------------------- generation

def ing_id(v):
    """The id used for names, colours and validation."""
    if isinstance(v, str):
        return v
    if 'sing' in v:
        return 'extendedcrafting:singularity'
    if 'aware' in v:
        return 'hostilenetworks:data_model'
    if 'gun' in v:
        return 'tacz:modern_kinetic_gun'
    if 'tablet' in v:
        return 'botania:mana_tablet'
    return 'minecraft:enchanted_book'


def ing_label(v, assets):
    if isinstance(v, str):
        return assets.name(v)
    if 'sing' in v:
        return dict((k, n) for k, n, _ in SINGULARITIES).get(v['sing'], v['sing'].title() + ' Singularity')
    if 'aware' in v:
        return 'Self Aware ' + v['aware'].split(':')[1].replace('_', ' ').title() + ' Data Model'
    if 'gun' in v:
        return v['gun'].upper() + ' (TACZ)'
    if 'tablet' in v:
        return 'Creative Mana Tablet'
    return 'Enchanted Book (any enchant at level 64+)'


def ing_js(v):
    if isinstance(v, str):
        return f"item('{v}')"
    if 'sing' in v:
        return f"sing('{v['sing']}')"
    if 'aware' in v:
        return f"selfAware('{v['aware']}')"
    if 'gun' in v:
        return f"gun('{v['gun']}')"
    if 'tablet' in v:
        return 'creativeTablet'
    return 'book64'


def trim(pattern):
    rows = [r.replace('.', ' ') for r in pattern]
    while rows and not rows[0].strip():
        rows.pop(0)
    while rows and not rows[-1].strip():
        rows.pop()
    left = min(len(r) - len(r.lstrip()) for r in rows)
    right = max(len(r.rstrip()) for r in rows)
    return [r[left:right].ljust(right - left) for r in rows]


def counts(g):
    """{symbol or item: count} for quest text and validation."""
    if g['table'][0] == 'ars':
        return Counter([g['reagent']] + g['pedestals'])
    c = Counter(ch for row in g['pattern'] for ch in row if ch not in '. ')
    return c


def validate(known):
    errors = []
    ids = {'kubejs:' + g['id'] for g in GOALS}
    for g in GOALS:
        t = g['table']
        if g.get('block') and g['id'] not in MODELS:
            errors.append(f"{g['id']}: a block needs a model in silly_models.py")
        if t[0] in ('ec', 'grid'):
            size = {2: 5, 3: 7, 4: 9}[t[1]] if t[0] == 'ec' else 3
            p = g['pattern']
            if len(p) > size or any(len(r) != len(p[0]) for r in p) or len(p[0]) > size:
                errors.append(f"{g['id']}: pattern must be rectangular and at most {size}x{size}")
            used = set(counts(g))
            for ch in used - set(g['key']):
                errors.append(f"{g['id']}: '{ch}' has no key")
            for ch in set(g['key']) - used:
                errors.append(f"{g['id']}: key '{ch}' unused")
            items = [ing_id(v) for v in g['key'].values()]
        else:
            items = [g['reagent']] + g['pedestals']
        for i in items:
            if i.startswith('kubejs:'):
                if i in ids and [x['id'] for x in GOALS].index(i[7:]) > GOALS.index(g):
                    errors.append(f"{g['id']}: needs {i}, which comes later in GOALS")
            elif i not in known:
                errors.append(f"{g['id']}: {i} not found in the recipe dump")
    return errors


def known_items():
    """Every item id that appears in the recipe dump, plus a few that recipes never mention."""
    dump = os.path.join(HERE, 'exported', 'recipe_dump.json')
    text = open(dump).read() if os.path.exists(dump) else ''
    found = set(re.findall(r'"([a-z0-9_.-]+:[a-z0-9_/.-]+)\\?"', text))
    return found | {'extendedcrafting:singularity', 'hostilenetworks:data_model', 'tacz:modern_kinetic_gun',
                    'minecraft:enchanted_book', 'minecraft:potato'}


def write_items():
    rarity = lambda g: 'rare' if g['tier'] == 1 else 'epic'
    common = lambda g: (f".glow(true).rarity('{rarity(g)}').tooltip({json.dumps(g['tip'])})"
                        + (f".maxStackSize({g['stack']})" if g.get('stack') else ''))
    lines = ['// GENERATED by kubejs/silly_goals.py. Edit that file, then run it.',
             "StartupEvents.registry('item', event => {"]
    for g in GOALS:
        if g.get('block'):
            continue
        s = f"  event.create('{g['id']}').displayName({json.dumps(g['name'])}){common(g)}"
        if g.get('food'):
            f = g['food']
            e = f['effect']
            s += (f"\n    .food(food => food.hunger({f['hunger']}).saturation({f['saturation']}).alwaysEdible()"
                  f".effect('{e[0]}', {e[1]}, {e[2]}, 1))")
        lines.append(s)
    lines += ['})', '',
              '// Achievement blocks: placeable, with the 3D models from kubejs/silly_models.py.',
              "StartupEvents.registry('block', event => {"]
    for g in GOALS:
        if not g.get('block'):
            continue
        box = ', '.join(f'{v:g}' for v in bounds(g['id']))
        s = (f"  event.create('{g['id']}', 'cardinal').displayName({json.dumps(g['name'])})"
             f"\n    .model('kubejs:block/model/{g['id']}').box({box}, true).notSolid().renderType('translucent')"
             f"\n    .hardness(2).resistance(1200).noValidSpawns(true)")
        if g['id'] in GLOWS:
            s += f".lightLevel({GLOWS[g['id']]})"
        if g['id'] in GLASS_BLOCKS:
            s += '.glassSoundType()'
        s += f"\n    .item(i => i{common(g)})"
        lines.append(s)
    lines.append('})')
    open(os.path.join(HERE, 'startup_scripts', 'silly_items.js'), 'w').write('\n'.join(lines) + '\n')


GLOWS = {'black_hole_in_a_jar': 0.5, 'trophy_of_wasted_time': 0.6, 'quantum_paperweight': 0.4}
GLASS_BLOCKS = {'black_hole_in_a_jar', 'quantum_paperweight'}


RECIPE_HEAD = r'''// GENERATED by kubejs/silly_goals.py. Edit that file, then run it.
// Each recipe is a picture of its item; ingredients were picked with kubejs/recipe_cost.py.

const sing = id => ({ type: 'forge:nbt', item: 'extendedcrafting:singularity', count: 1, nbt: `{Id:"extendedcrafting:${id}"}` })

// Sith Companion's ingredient: "nbt" is the picture in EMI, "need" is what counts, and its numbers are minimums.
// Do not use Ingredient.custom() in a recipe: KubeJS reads it back from JSON and it then refuses every item.
const atLeast = (item, nbt, need) => ({ type: 'sithcompanion:at_least', item: item, nbt: nbt, need: need })

// Hostile Neural Networks: Self Aware tier starts at 1254 data (model_tiers/self_aware.json).
const selfAware = mob => atLeast('hostilenetworks:data_model', `{data_model:{id:"${mob}",data:1254}}`, `{data_model:{id:"${mob}",data:1254}}`)

// An enchanted book with any enchantment at level 64 or more (apothic_infnite levels).
const book64 = atLeast('minecraft:enchanted_book', '{StoredEnchantments:[{id:"minecraft:sharpness",lvl:64s}]}', '{StoredEnchantments:[{lvl:64s}]}')

// TACZ guns are one item with the gun in NBT.
const gun = id => ({ type: 'forge:partial_nbt', item: 'tacz:modern_kinetic_gun', nbt: `{GunId:"tacz:${id}"}` })

const item = id => ({ item: id })

ServerEvents.recipes(event => {
'''

RECIPE_TAIL = r'''})

// One singularity system: Avaritia's own singularities are disabled in
// kubejs/data/avaritia/singularities, so its Eternal Singularity comes from Extended Crafting.
ServerEvents.recipes(event => {
  event.remove({ id: 'avaritia:eternal_singularity' })
  event.shapeless('avaritia:eternal_singularity', ['extendedcrafting:ultimate_singularity'])
})
'''


def write_recipes():
    out = [RECIPE_HEAD]
    eat = [g for g in GOALS if g.get('eat')]
    for g in GOALS:
        t, res = g['table'], f"{{ item: 'kubejs:{g['id']}' }}"
        out.append(f"  // {g['name']}")
        if t[0] in ('ec', 'grid'):
            typ = "type: 'extendedcrafting:shaped_table', tier: %d" % t[1] if t[0] == 'ec' else "type: 'minecraft:crafting_shaped'"
            rows = ',\n      '.join(json.dumps(r).replace('"', "'") for r in trim(g['pattern']))
            keys = ',\n      '.join(f"{k}: {ing_js(v)}" for k, v in sorted(g['key'].items()))
            out.append(f"  event.custom({{\n    {typ},\n    pattern: [\n      {rows}\n    ],\n"
                       f"    key: {{\n      {keys}\n    }},\n    result: {res}\n  }})\n")
        else:
            peds = ', '.join(f"item('{p}')" for p in g['pedestals'])
            out.append(f"  event.custom({{\n    type: 'ars_nouveau:enchanting_apparatus',\n"
                       f"    reagent: [item('{g['reagent']}')],\n    pedestalItems: [{peds}],\n"
                       f"    output: {res},\n    sourceCost: {g['source']},\n    keepNbtOfReagent: false\n  }})\n")
    out.append(RECIPE_TAIL)
    for g in eat:  # placed food blocks: right-click eats the whole block
        f, e = g['eat'], g['eat']['effect']
        out.append(f"""
// {g['name']}: eat the placed block.
BlockEvents.rightClicked('kubejs:{g['id']}', event => {{
  if (String(event.hand) != 'MAIN_HAND') return
  let player = event.player
  player.foodData.eat({f['hunger']}, {f['saturation']})
  player.potionEffects.add('{e[0]}', {e[1]}, {e[2]})
  let pos = event.block.pos
  event.server.runCommandSilent(`playsound minecraft:entity.player.burp player @a ${{pos.x}} ${{pos.y}} ${{pos.z}}`)
  event.block.set('minecraft:air')
  event.cancel()
}})
""")
    open(os.path.join(HERE, 'server_scripts', 'silly_recipes.js'), 'w').write('\n'.join(out))


def write_textures(assets):
    from silly_sprites import icons
    folder = os.path.join(HERE, 'assets', 'kubejs', 'textures', 'item')
    os.makedirs(folder, exist_ok=True)
    art = icons(assets)
    for g in GOALS:
        png_write(os.path.join(folder, g['id'] + '.png'), 16, 16, art[g['id']])


def main():
    errors = validate(known_items())
    if errors:
        raise SystemExit('\n'.join(errors))
    assets = Assets()
    write_items()
    write_recipes()
    write_textures(assets)
    write_models(os.path.join(HERE, 'assets', 'kubejs', 'models', 'block', 'model'), assets)
    print(f'{len(GOALS)} goals written: items, recipes, textures')


if __name__ == '__main__':
    main()

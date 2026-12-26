#!/usr/bin/env python3
"""Single source for the silly goal items. Run it after any change:

    python -I kubejs/silly_goals.py

It writes startup_scripts/silly_items.js, server_scripts/silly_recipes.js, the
"Silly Goals" quest chapter and one texture per item. Each recipe is drawn as a picture of
its item; the texture is that picture with every slot coloured like its ingredient.
"""
import glob
import json
import os
import re
import secrets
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
TABLET = {'tablet': True}  # Botania mana tablet with creative:1b

# Creative items that Avaritia's own extreme-table recipes make. They are steps on the way to the
# tier 2 and 3 goals. (id, needs): needs is another creative item that its recipe uses.
CREATIVE = [('mekanism:creative_fluid_tank', None), ('mekanism:creative_chemical_tank', None),
            ('mekanism:creative_bin', None), ('botania:creative_pool', None), ('botania:mana_tablet', None),
            ('draconicevolution:creative_capacitor', None),
            ('draconicevolution:creative_op_capacitor', 'draconicevolution:creative_capacitor'),
            ('ae2:creative_energy_cell', None), ('mekanism:creative_energy_cube', None),
            ('storagedrawers:creative_storage_upgrade', None)]

# Each goal: id, name, tier (1-3), tooltip, how it is made.
# 'table': ('ec', tier) Extended Crafting, ('av',) Avaritia Extreme Table,
#          ('ars',) Enchanting Apparatus, ('compress', item, count) Neutron Compressor.
# 'block': True makes it a placeable block with the 3D model from silly_models.py.
# Patterns are pictures of the item: a frame, a centre piece, no item in more than about a
# third of the slots (validate() checks it). Blank edge rows and columns are trimmed.
GOALS = [
    # ---------------- Tier 1, cheapest first ----------------
    dict(id='self_aware_toaster', name='Self-Aware Toaster', tier=1, table=('ec', 2), block=True,
         tip='It knows what you did to the Wither. Many, many times.',
         pattern=['.W.D.',
                  'CPPPC',
                  'CHSEC',
                  'CPBPC',
                  'F...F'],
         key={'W': aware('minecraft:wither'), 'D': aware('minecraft:ender_dragon'),
              'H': aware('minecraft:warden'), 'E': aware('minecraft:elder_guardian'),
              'S': 'hostilenetworks:sim_chamber', 'C': 'computercraft:computer_advanced',
              'P': 'computercraft:monitor_advanced', 'B': 'advancedperipherals:me_bridge',
              'F': 'hostilenetworks:loot_fabricator'}),
    dict(id='encyclopedia_of_too_much', name='Encyclopedia of Too Much', tier=1, table=('ec', 2),
         tip='Every enchantment, at levels nobody asked for.',
         pattern=['SEEEE',
                  'SKBKR',
                  'SBLBR',
                  'SKBKR',
                  'SEEEE'],
         key={'S': 'apotheosis:soul_touched_sculkshelf', 'E': 'apotheosis:echoing_sculkshelf',
              'K': 'cyclic:ender_book', 'B': BOOK64, 'L': 'apotheosis:ender_library',
              'R': 'apotheosis:rectifier_t3'}),
    dict(id='arcane_homework', name='Overdue Arcane Homework', tier=1, table=('ars',),
         tip='The wixies ate the first draft.',
         reagent='ars_nouveau:archmage_spell_book', source=10000,
         pedestals=['ars_nouveau:thread_gliding', 'ars_nouveau:thread_undying',
                    'arseng:source_storage_cell_256k', 'arseng:source_storage_cell_256k',
                    'ars_nouveau:source_gem_block', 'ars_nouveau:source_gem_block',
                    'ars_nouveau:enchanters_shield', 'ars_nouveau:wilden_tribute']),
    dict(id='blood_contract', name='Contract Signed in Blood (Yours)', tier=1, table=('ec', 2),
         tip='The fine print says you owe the altar forever.',
         pattern=['RRRRR',
                  '.DPD.',
                  '.DAD.',
                  '.POP.',
                  'SSSSS'],
         key={'R': 'bloodmagic:bettercapacityrune2', 'S': 'bloodmagic:accelerationrune2',
              'D': 'bloodmagic:ritualdivinerdusk', 'P': 'bloodmagic:altarcapacityrune2',
              'A': 'bloodmagic:soulgemgreater', 'O': 'bloodmagic:archmagebloodorb'}),
    dict(id='gun_permit', name='Unnecessary Gun Permit', tier=1, table=('ec', 2),
         tip='Valid for one (1) minigun and all of your bad decisions.',
         pattern=['ABBBA',
                  'GTWHG',
                  'GMYZG',
                  'ABBBA'],
         key={'A': 'tacz:ammo_storage_diamond', 'B': 'tacz:ammo_box', 'G': 'tacz:gun_smith_table',
              'T': gun('minigun'), 'W': gun('m107'), 'H': gun('hm50b'),
              'M': gun('m95'), 'Y': gun('ai_awp'), 'Z': gun('mrad')}),
    dict(id='seed_of_regret', name='Seed of Regret', tier=1, table=('ec', 3),
         tip='Grows nothing. Cost everything.',
         pattern=['...W...',
                  '...S...',
                  '..AIA..',
                  '.SIGIS.',
                  '.AIUIA.',
                  '..SIS..',
                  '...A...'],
         key={'W': 'mysticalagriculture:awakened_supremium_watering_can',
              'S': 'mysticalagradditions:insanium_ingot_block',
              'A': 'mysticalagradditions:nether_star_crux',
              'I': 'mysticalagradditions:insanium_gemstone_block',
              'G': 'mysticalagriculture:awakened_supremium_upgrade',
              'U': 'mysticalagradditions:neutronium_crux'}),
    dict(id='bee_union_card', name='Bee Union Membership Card', tier=1, table=('ec', 3),
         tip='Grants the right to negotiate with bees. They still say no.',
         pattern=['...H...',
                  '.WPCPW.',
                  '.W.Y.W.',
                  '..BYB..',
                  '..YRY..',
                  '...B...',
                  '...T...'],
         key={'H': 'modularbees:modular_centrifuge_core', 'W': 'productivebees:upgrade_productivity_4',
              'P': 'modularbees:modular_beehive_overclocker', 'C': 'modularbees:modular_beehive_core',
              'Y': 'modularbees:modular_beehive_stacker', 'B': 'modularbees:modular_centrifuge_heater',
              'R': 'modularbees:modular_beehive_rack', 'T': 'modularbees:upgrade_time_2'}),
    dict(id='hoarding_license', name='Licence to Hoard', tier=1, table=('ec', 3), block=True,
         tip='Legally entitles you to keep all of it. Forever.',
         pattern=['.SSSSS.',
                  'MDDDDDM',
                  'MMRLRMM',
                  'MFFFFFM',
                  'MFFOFFM',
                  'IIIIIII'],
         key={'S': 'sophisticatedbackpacks:stack_upgrade_omega_tier', 'M': 'ironfurnaces:million_furnace',
              'D': 'storagedrawers:controller', 'R': 'ironfurnaces:rainbow_core',
              'L': 'miniutilities:the_final_opinium_core', 'F': 'industrialforegoing:supreme_black_hole_unit',
              'O': 'sophisticatedstorage:stack_upgrade_omega_tier', 'I': 'ironfurnaces:netherite_furnace'}),
    dict(id='do_not_lick_battery', name='Very Powerful Battery (Do Not Lick)', tier=1, table=('ec', 3),
         tip='You licked it, did you not.',
         pattern=['..TTT..',
                  '.CCCCC.',
                  '.DGUGD.',
                  '.DRSRD.',
                  '.DRSRD.',
                  '.DGUGD.',
                  '.CCCCC.'],
         key={'T': 'powah:energizing_rod_nitro', 'C': 'powah:energy_cell_nitro', 'D': 'powah:capacitor_nitro',
              'G': 'fluxnetworks:gargantuan_flux_storage', 'U': 'fluxnetworks:ultimate_flux_storage',
              'R': 'powah:reactor_nitro', 'S': 'powah:solar_panel_nitro'}),
    dict(id='chaos_snack', name='Chaos Snack', tier=1, table=('ec', 3),
         tip='Part of a balanced breakfast of pure entropy.',
         food=dict(hunger=4, saturation=1, effect=('minecraft:nausea', 300, 0)),
         pattern=['U.....U',
                  'WWKEKWW',
                  '.ECHCE.',
                  '.KHXHK.',
                  '.ECHCE.',
                  'WWKEKWW',
                  'U.....U'],
         key={'U': 'draconicadditions:item_unstable_chaos', 'W': 'draconicadditions:item_stable_chaos',
              'K': 'draconicevolution:chaotic_core', 'E': 'draconicevolution:chaotic_energy_core',
              'C': 'draconicevolution:item_chaotic_shield_capacity', 'H': 'draconicadditions:chaotic_harness',
              'X': 'draconicevolution:item_chaotic_large_shield_capacity'}),
    dict(id='gregtech_tax_return', name='GregTech Tax Return (Audited)', tier=1, table=('ec', 3),
         tip='Itemized deduction: your sanity.',
         pattern=['HHHHHH.',
                  'PWWWWPF',
                  'P.....P',
                  'PCCCCCP',
                  'P.....P',
                  'PBANABP',
                  'HSHSHSH'],
         key={'H': 'gtceu:high_performance_computation_array', 'P': 'gtceu:energy_cluster',
              'W': 'gtceu:wetware_processor_mainframe', 'F': 'gtceu:network_switch',
              'C': 'gtceu:crystal_processor_mainframe', 'B': 'gtceu:max_battery',
              'A': 'gtceu:uv_lapotronic_battery', 'N': 'gtceu:nan_certificate', 'S': 'gtceu:research_station'}),
    dict(id='neutron_casserole', name='Neutron Casserole', tier=1, table=('av',), block=True,
         tip='Serves one. Weighs as much as a small moon. Place it, then right-click to eat.',
         eat=dict(hunger=20, saturation=4, effect=('minecraft:slowness', 600, 4)),
         pattern=['....H....',
                  '...LKL...',
                  '.LLLLLLL.',
                  'NNNNNNNNN',
                  'DMSMSMSMD',
                  'DSMCICMSD',
                  'DMSMSMSMD',
                  '.BBBBBBB.',
                  '..E...E..'],
         key={'H': 'avaritia:densest_neutron_compressor', 'L': 'avaritia:crystal_matrix_ingot',
              'K': 'avaritia:infinity_catalyst', 'N': 'avaritia:neutron_gear', 'D': 'avaritia:neutron_ingot',
              'M': 'avaritia:cosmic_meatballs', 'S': 'avaritia:ultimate_stew', 'C': 'avaritia:endless_cake',
              'I': 'avaritia:infinity_ingot', 'B': 'avaritia:neutron', 'E': 'avaritia:endest_pearl'}),
    dict(id='flower_power_bouquet', name='Bouquet of Excessive Flower Power', tier=1, table=('ec', 4),
         tip='Contains roughly a hundred mana pools worth of feelings.',
         pattern=['.A..B..C.',
                  'AXABYBCZC',
                  '.A..B..C.',
                  '.L.LTL.L.',
                  '..L.T.L..',
                  '...GTG...',
                  '...GRG...',
                  '...GGG...',
                  '....G....'],
         key={'A': 'botanicalextramachinery:aureate_spark', 'X': 'botanicalextramachinery:mazarine_spark',
              'B': 'botania:floating_orechid', 'Y': 'botanicalextramachinery:catalyst_mana_infinity',
              'C': 'botania:floating_shulk_me_not', 'Z': 'botania:floating_loonium',
              'L': 'botania:terrasteel_block', 'T': 'botania:livingwood_log',
              'G': 'botanicadds:gaiasteel_block', 'R': 'mythicbotany:alfsteel_block'}),
    dict(id='black_hole_in_a_jar', name='Black Hole in a Jar', tier=1, table=('ec', 4), block=True,
         tip='Do not open. Do not shake. Do not look.',
         pattern=['..LLLLL..',
                  '...NNN...',
                  '..G...G..',
                  '.G.UUU.G.',
                  '.G.UBU.G.',
                  '.G.UUU.G.',
                  '.G..Q..G.',
                  '.NNNNNNN.',
                  '..FFFFF..'],
         key={'L': 'mekanism:sps_port', 'N': 'mekanism:sps_casing', 'G': 'mekanismgenerators:reactor_glass',
              'U': 'mekanism_extras:infinite_induction_cell', 'B': 'evolvedmekanism:qio_drive_black_hole',
              'Q': 'mekanism_extras:qio_drive_singularity', 'F': 'mekanismgenerators:fusion_reactor_controller'}),
    dict(id='quantum_paperweight', name='Quantum Paperweight', tier=1, table=('ec', 4), block=True,
         tip='Holds down exactly one piece of paper. In every timeline.',
         pattern=['...GGG...',
                  '..GQQQG..',
                  '.GQXSXQG.',
                  '.GQXOXQG.',
                  '.GQQQQQG.',
                  'RRRRRRRRR',
                  'CMCMCMCMC',
                  'FAFAFAFAF'],
         key={'G': 'ae2:quartz_vibrant_glass', 'Q': 'advanced_ae:data_entangler',
              'X': 'extendedae_plus:c-h716', 'S': 'advanced_quantum_engineering:experimental_quantum_core',
              'O': 'neoecoae:eco_quantum_omni_cell_256m', 'R': 'ae2:quantum_ring',
              'C': 'megacells:cell_component_256m', 'M': 'appflux:core_256m',
              'F': 'advanced_ae:quantum_storage_256', 'A': 'neoecoae:computation_high_energy_network_switch'}),
    dict(id='golden_potato', name='The Golden Potato of Mild Inconvenience', tier=1,
         table=('compress', 'minecraft:potato', 1000000),
         tip='1,000,000 potatoes went into this. Was it worth it?',
         food=dict(hunger=20, saturation=2, effect=('minecraft:levitation', 200, 0))),
    # ---------------- Tier 2: need tier 1 goals and Avaritia's creative items ----------------
    dict(id='bucket_of_nothing', name='Certified Bucket of Nothing', tier=2, table=('ec', 4), block=True,
         tip='Contains 0 mB of absolutely nothing. The empty slots are the point.',
         pattern=['..HHHHH..',
                  '.H.....H.',
                  'FBEBEBEBK',
                  'B...Q...B',
                  '.E.QSQ.E.',
                  '.B..Q..B.',
                  '..E...E..',
                  '..BENEB..',
                  '...AAA...'],
         key={'H': 'ae2:singularity', 'B': 'expatternprovider:infinity_cell',
              'E': 'ae2:spatial_storage_cell_128', 'F': 'mekanism:creative_fluid_tank',
              'K': 'mekanism:creative_chemical_tank', 'N': 'mekanism:creative_bin',
              'Q': 'kubejs:quantum_paperweight', 'S': sing('void'), 'A': 'ae2:spatial_anchor'}),
    dict(id='monument_to_dirt', name='Monument to Dirt', tier=2, table=('ec', 4), block=True,
         tip='Every magic mod, stacked on a mountain of dirt. Truly a work of art.',
         pattern=['....A....',
                  '...CBC...',
                  '...CFC...',
                  '...CSC...',
                  '...CEC...',
                  '..CPHTC..',
                  '.DDDRDDD.',
                  'DGDGDGDGD'],
         key={'A': 'kubejs:arcane_homework', 'B': 'kubejs:blood_contract', 'F': 'kubejs:flower_power_bouquet',
              'S': 'kubejs:seed_of_regret', 'E': 'kubejs:encyclopedia_of_too_much',
              'P': 'botania:creative_pool', 'T': TABLET, 'H': 'botania:gaia_ingot',
              'R': 'mythicbotany:alfsteel_ingot', 'G': 'botania:terrasteel_block',
              'C': sing('cobblestone'), 'D': sing('dirt')}),
    dict(id='overkill_ingot', name='Ingot of Pure Overkill', tier=2, table=('av',),
         tip='There was no reason to make this.',
         pattern=['...NNN...',
                  '..NJTKN..',
                  '.NIISIIN.',
                  'NLIIXIICN',
                  'NUIIOIIUN',
                  'GYGYGYGYG'],
         key={'N': 'avaritia:neutron_ingot', 'I': 'avaritia:infinity_ingot',
              'J': 'kubejs:black_hole_in_a_jar', 'T': 'kubejs:gregtech_tax_return', 'K': 'kubejs:chaos_snack',
              'L': 'kubejs:do_not_lick_battery', 'C': 'kubejs:neutron_casserole', 'X': 'kubejs:bucket_of_nothing',
              'S': sing('infinity'), 'U': 'extendedcrafting:ultimate_singularity',
              'O': 'draconicevolution:creative_op_capacitor', 'G': 'avaritia:neutron_gear',
              'Y': 'avaritia:infinity'}),
    # ---------------- Tier 3 ----------------
    dict(id='trophy_of_wasted_time', name='Trophy of Wasted Time', tier=3, table=('ec', 4), block=True, stack=1,
         tip='Awarded for doing all of the silly things. Go outside.',
         pattern=['CRCRCRCRC',
                  'HCOMPBZCH',
                  'H.CGXLC.H',
                  '..CYEWC..',
                  '...CCC...',
                  '....T....',
                  '....S....',
                  '...KKK...',
                  '..KKKKK..'],
         key={'C': sing('rotten_flesh'), 'R': 'extendedcrafting:the_ultimate_block',
              'H': 'extendedcrafting:ultimate_singularity',
              'O': 'kubejs:overkill_ingot', 'M': 'kubejs:monument_to_dirt', 'P': 'kubejs:golden_potato',
              'B': 'kubejs:bee_union_card', 'Z': 'kubejs:self_aware_toaster', 'G': 'kubejs:gun_permit',
              'L': 'kubejs:hoarding_license', 'X': 'ae2:creative_energy_cell',
              'Y': 'mekanism:creative_energy_cube', 'W': 'storagedrawers:creative_storage_upgrade',
              'E': 'avaritia:eternal_singularity', 'T': 'avaritia:infinity_catalyst',
              'S': 'avaritia:infinity_ingot', 'K': 'avaritia:crystal_matrix'}),
]

# Joke singularities live in config/extendedcrafting/singularities; listed here for the quests.
SINGULARITIES = [('void', 'Void Singularity', '10,000 empty glass bottles in the Quantum Compressor.'),
                 ('dirt', 'Dirt Singularity', '50,000 dirt. Yes, really.'),
                 ('cobblestone', 'Cobblestone Singularity', '50,000 cobblestone. Your cobble generator finally has a purpose.'),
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
    if g['table'][0] == 'compress':
        return Counter({g['table'][1]: g['table'][2]})
    c = Counter(ch for row in g['pattern'] for ch in row if ch not in '. ')
    return c


def validate(known):
    errors = []
    ids = {'kubejs:' + g['id'] for g in GOALS}
    for g in GOALS:
        t = g['table']
        if g.get('block') and g['id'] not in MODELS:
            errors.append(f"{g['id']}: a block needs a model in silly_models.py")
        if t[0] in ('ec', 'av'):
            size = {2: 5, 3: 7, 4: 9}[t[1]] if t[0] == 'ec' else 9
            p = g['pattern']
            if len(p) > size or any(len(r) != len(p[0]) for r in p) or len(p[0]) > size:
                errors.append(f"{g['id']}: pattern must be rectangular and at most {size}x{size}")
            used = set(counts(g))
            for ch in used - set(g['key']):
                errors.append(f"{g['id']}: '{ch}' has no key")
            for ch in set(g['key']) - used:
                errors.append(f"{g['id']}: key '{ch}' unused")
            c = counts(g)
            ch, n = c.most_common(1)[0]
            if n > 0.34 * sum(c.values()):
                errors.append(f"{g['id']}: '{ch}' fills {n} of {sum(c.values())} slots; keep it to a third")
            items = [ing_id(v) for v in g['key'].values()]
        elif t[0] == 'ars':
            items = [g['reagent']] + g['pedestals']
        else:
            items = [t[1]]
        for i in items:
            if i.startswith('kubejs:'):
                if i not in ids:
                    errors.append(f"{g['id']}: unknown goal {i}")
                elif [x['id'] for x in GOALS].index(i[7:]) > GOALS.index(g):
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

// Hostile Neural Networks: Self Aware tier starts at 1254 data (model_tiers/self_aware.json).
const selfAware = mob => Ingredient.custom('hostilenetworks:data_model', stack => {
  if (!stack.nbt) return false
  let model = stack.nbt.getCompound('data_model')
  return model.getString('id') == mob && model.getInt('data') >= 1254
}).toJson()

// An enchanted book with any enchantment at level 64 or more (apothic_infnite levels).
const book64 = Ingredient.custom('minecraft:enchanted_book', stack => {
  if (!stack.nbt) return false
  let list = stack.nbt.getList('StoredEnchantments', 10)
  for (let i = 0; i < list.size(); i++) {
    if (list.getCompound(i).getInt('lvl') >= 64) return true
  }
  return false
}).toJson()

// TACZ guns are one item with the gun in NBT.
const gun = id => ({ type: 'forge:partial_nbt', item: 'tacz:modern_kinetic_gun', nbt: `{GunId:"tacz:${id}"}` })

// Botania's creative mana tablet is the normal tablet with creative:1b.
const creativeTablet = { type: 'forge:partial_nbt', item: 'botania:mana_tablet', nbt: '{creative:1b}' }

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
        if t[0] in ('ec', 'av'):
            # Avaritia-table goals also get an Extended Crafting copy, which can be automated.
            types = ["type: 'extendedcrafting:shaped_table', tier: %d" % (t[1] if t[0] == 'ec' else 4)]
            if t[0] == 'av':
                types.insert(0, "type: 'avaritia:shaped_table', tier: 4")
            rows = ',\n      '.join(json.dumps(r).replace('"', "'") for r in trim(g['pattern']))
            keys = ',\n      '.join(f"{k}: {ing_js(v)}" for k, v in sorted(g['key'].items()))
            for typ in types:
                out.append(f"  event.custom({{\n    {typ},\n    pattern: [\n      {rows}\n    ],\n"
                           f"    key: {{\n      {keys}\n    }},\n    result: {res}\n  }})\n")
        elif t[0] == 'ars':
            peds = ', '.join(f"item('{p}')" for p in g['pedestals'])
            out.append(f"  event.custom({{\n    type: 'ars_nouveau:enchanting_apparatus',\n"
                       f"    reagent: [item('{g['reagent']}')],\n    pedestalItems: [{peds}],\n"
                       f"    output: {res},\n    sourceCost: {g['source']},\n    keepNbtOfReagent: false\n  }})\n")
        else:
            out.append(f"  event.custom({{\n    type: 'avaritia:compressor', ingredient: item('{t[1]}'),\n"
                       f"    inputCount: {t[2]}, result: {res}, timeCost: 1200\n  }})\n")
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


def write_quests(assets):
    path = os.path.join(GAME, 'config', 'ftbquests', 'quests', 'chapters', 'silly.snbt')
    old = open(path).read() if os.path.exists(path) else ''
    m = re.search(r'^\tid: "([0-9A-F]{16})"', old, re.M)
    used = set()

    def nid():
        while True:
            i = secrets.token_hex(8).upper()
            if i not in used:
                used.add(i)
                return i
    chapter = m.group(1) if m else nid()
    qid = {('sing', s): nid() for s, _, _ in SINGULARITIES}
    qid.update({g['id']: nid() for g in GOALS})
    qid.update({c: nid() for c, _ in CREATIVE})
    creative = {c for c, _ in CREATIVE}
    quests = []

    def quest(key, title, desc, item, x, y, deps, xp, size=None):
        d = ' '.join(f'"{qid[k]}"' for k in deps)
        sz = f'\n\t\t\tsize: {size}d' if size else ''
        quests.append(f'''\t\t{{
\t\t\tid: "{qid[key]}"
\t\t\ttitle: {json.dumps(title)}
\t\t\tdescription: {json.dumps(desc)}
\t\t\tx: {x}d
\t\t\ty: {y}d
\t\t\tdependencies: [{d}]{sz}
\t\t\trewards: [{{ id: "{nid()}", type: "xp_levels", xp_levels: {xp} }}]
\t\t\ttasks: [{{ id: "{nid()}", type: "item", item: {item}{', weak_nbt_match: true' if 'creative: 1b' in item else ''} }}]
\t\t}}''')
    for i, (s, title, desc) in enumerate(SINGULARITIES):
        quest(('sing', s), title, [desc], f'{{ Count: 1b, id: "extendedcrafting:singularity", tag: {{ Id: "extendedcrafting:{s}" }} }}',
              0, i * 1.5, [], 10)
    for i, (c, need) in enumerate(CREATIVE):
        tag = ', tag: { creative: 1b }' if c == 'botania:mana_tablet' else ''
        name = 'Creative Mana Tablet' if c == 'botania:mana_tablet' else assets.name(c)
        quest(c, name, ['Made in: Avaritia Extreme Crafting Table or Extended Crafting table (Avaritia recipe).'],
              f'{{ Count: 1b, id: "{c}"{tag} }}', 9, i * 0.9, [need] if need else [], 50)
    tier1 = [g for g in GOALS if g['tier'] == 1]
    where = {2: [], 3: []}
    for g in GOALS:
        c = counts(g)
        if g['table'][0] in ('ec', 'av'):
            parts = [f"{n}x {ing_label(g['key'][ch], assets)}" for ch, n in c.most_common()]
            table = {2: 'Advanced Table (5x5)', 3: 'Elite Table (7x7)', 4: 'Ultimate Table (9x9)'}[g['table'][1]] \
                if g['table'][0] == 'ec' else 'Avaritia Extreme Crafting Table or Ultimate Table (9x9)'
        elif g['table'][0] == 'ars':
            parts = [f"{n}x {assets.name(i)}" for i, n in c.most_common()]
            table = f"Enchanting Apparatus, {g['source']:,} source"
        else:
            parts = [f"{g['table'][2]:,}x {assets.name(g['table'][1])}"]
            table = 'Avaritia Neutron Compressor'
        desc = [g['tip'], '', f'Made in: {table}', 'Needs: ' + ', '.join(parts)]
        deps = []
        if g['table'][0] in ('ec', 'av'):
            for v in g['key'].values():
                if isinstance(v, str) and v.startswith('kubejs:'):
                    deps.append(v[7:])
                elif isinstance(v, dict) and 'sing' in v:
                    deps.append(('sing', v['sing']))
                elif ing_id(v) in creative:
                    deps.append(ing_id(v))
        item = f'{{ Count: 1b, id: "kubejs:{g["id"]}" }}'
        if g['tier'] == 1:
            i = tier1.index(g)
            x, y = 2.5 + (i % 4) * 1.5, (i // 4) * 1.5
            quest(g['id'], g['name'], desc, item, x, y, deps, 25)
        elif g['tier'] == 2:
            quest(g['id'], g['name'], desc, item, 11, 0.75 + len(where[2]) * 2.75, deps, 50, 1.5)
            where[2].append(g['id'])
        else:
            quest(g['id'], g['name'], desc, item, 13.5, 3.5, deps, 100, 2)
    body = '\n'.join(quests)
    open(path, 'w').write(f'''{{
\tdefault_hide_dependency_lines: false
\tdefault_quest_shape: ""
\tfilename: "silly"
\tgroup: ""
\ticon: {{ Count: 1b, id: "kubejs:trophy_of_wasted_time" }}
\tid: "{chapter}"
\torder_index: 99
\tquest_links: [ ]
\tquests: [
{body}
\t]
\ttitle: "Silly Goals"
}}
''')


def main():
    errors = validate(known_items())
    if errors:
        raise SystemExit('\n'.join(errors))
    assets = Assets()
    write_items()
    write_recipes()
    write_textures(assets)
    write_models(os.path.join(HERE, 'assets', 'kubejs', 'models', 'block', 'model'), assets)
    write_quests(assets)
    print(f'{len(GOALS)} goals written: items, recipes, textures, quests')


if __name__ == '__main__':
    main()

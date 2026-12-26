"""3D models for the silly goal items that are placeable achievement blocks. Faces use real block textures
from the mods, so the models match the pack. Coordinates are vanilla model units (0-16).
"""
import json
import os

DIRS = ('north', 'south', 'east', 'west', 'up', 'down')


def box(frm, to, tex, faces=None, rot=None):
    """One cuboid; tex is a texture variable, faces overrides it per side."""
    e = {'from': frm, 'to': to,
         'faces': {d: {'texture': '#' + (faces or {}).get(d, tex)} for d in DIRS}}
    if rot:
        axis, angle = rot
        e['rotation'] = {'origin': [(a + b) / 2 for a, b in zip(frm, to)], 'axis': axis, 'angle': angle}
    return e


def pair(frm, to, tex, faces=None):
    """A box and its mirror across x = 8."""
    return [box(frm, to, tex, faces), box([16 - to[0], frm[1], frm[2]], [16 - frm[0], to[1], to[2]], tex, faces)]


MODELS = {
    'black_hole_in_a_jar': ({'g': 'minecraft:block/light_blue_stained_glass', 'c': 'minecraft:block/crying_obsidian',
                             'r': 'minecraft:block/amethyst_block', 'l': 'mekanism:block/sps_casing'}, [
        box([6, 2.5, 6], [10, 6.5, 10], 'c', rot=('y', 45)),
        box([4.5, 4.25, 4.5], [11.5, 4.75, 11.5], 'r', rot=('y', 22.5)),
        box([4, 0, 4], [12, 9, 12], 'g'),
        box([5, 9, 5], [11, 10, 11], 'g'),
        box([4.5, 10, 4.5], [11.5, 12, 11.5], 'l')]),
    'trophy_of_wasted_time': ({'o': 'minecraft:block/gold_block', 'm': 'avaritia:block/resource/crystal_matrix',
                               'i': 'avaritia:block/resource/infinity',
                               'e': 'avaritia:item/resource/singularity/eternal_singularity'}, [
        box([4, 0, 4], [12, 1.5, 12], 'm'),
        box([5, 1.5, 5], [11, 2.5, 11], 'm'),
        box([7, 2.5, 7], [9, 6, 9], 'o'),
        box([5.5, 6, 5.5], [10.5, 7, 10.5], 'o'),
        box([4, 7, 4], [12, 13, 12], 'o', faces={'up': 'i'}),
        *pair([2, 8.5, 7.5], [4, 9.5, 8.5], 'o'),
        *pair([2, 9.5, 7.5], [3, 11.5, 8.5], 'o'),
        *pair([2, 11.5, 7.5], [4, 12.5, 8.5], 'o'),
        box([6.5, 9, 3.5], [9.5, 12, 4], 'e')]),
    'self_aware_toaster': ({'b': 'minecraft:block/iron_block', 'k': 'minecraft:block/black_concrete',
                            'r': 'minecraft:block/redstone_block', 'd': 'hostilenetworks:item/blank_data_model'}, [
        box([3, 0, 5], [13, 1, 11], 'k'),
        box([3, 1, 5], [13, 7, 11], 'b'),
        box([4, 6, 6.5], [12, 9.5, 7.5], 'd'),
        box([4, 6, 8.5], [12, 9.5, 9.5], 'd'),
        *pair([5, 3.5, 4.75], [6.5, 5, 5], 'r'),
        box([6, 2, 4.75], [10, 2.5, 5], 'k'),
        box([13, 3, 7.5], [14, 6, 8.5], 'k')]),
    'quantum_paperweight': ({'s': 'ae2:block/smooth_sky_stone_block', 'f': 'ae2:block/fluix_block',
                             'g': 'minecraft:block/light_blue_stained_glass', 'q': 'ae2:block/quantum_link'}, [
        box([3, 0, 3], [13, 2, 13], 's'),
        box([3.5, 2, 3.5], [12.5, 2.5, 12.5], 'f'),
        box([6.5, 3.5, 6.5], [9.5, 6.5, 9.5], 'q', rot=('y', 45)),
        box([4, 2.5, 4], [12, 7, 12], 'g'),
        box([5, 7, 5], [11, 8.5, 11], 'g'),
        box([6, 8.5, 6], [10, 9, 10], 'g')]),
    'monument_to_dirt': ({'m': 'minecraft:block/moss_block', 'd': 'minecraft:block/dirt',
                          'c': 'minecraft:block/chiseled_stone_bricks', 'o': 'minecraft:block/gold_block'}, [
        box([1, 0, 1], [15, 1, 15], 'm'),
        box([2, 1, 2], [14, 2, 14], 'd'),
        box([4.5, 2, 4.5], [11.5, 5, 11.5], 'c'),
        box([6, 3, 4.25], [10, 4, 4.5], 'o'),
        box([4.5, 5, 4.5], [11.5, 12, 11.5], 'd', rot=('y', 45))]),
    'neutron_casserole': ({'n': 'avaritia:block/resource/neutron', 'm': 'avaritia:block/resource/crystal_matrix',
                           'f': 'avaritia:block/cake/endless_cake_top'}, [
        box([2, 0, 3], [14, 4, 13], 'n'),
        *pair([1, 2.5, 6.5], [2, 3.5, 9.5], 'n'),
        box([2.5, 4, 3.5], [13.5, 4.5, 12.5], 'f'),
        box([3, 5.5, 4], [13, 7, 12], 'n'),  # lid lifted so the food shows
        box([7, 7, 7], [9, 8, 9], 'm')]),
    'hoarding_license': ({'w': 'minecraft:block/oak_planks', 'i': 'minecraft:block/iron_block',
                          'o': 'minecraft:block/gold_block', 'd': 'minecraft:block/diamond_block',
                          'e': 'minecraft:block/emerald_block'}, [
        box([1, 0, 1], [15, 9.5, 15], 'w'),
        box([0.75, 9.5, 0.75], [15.25, 10.5, 15.25], 'i'),
        box([1, 10.5, 1], [15, 13, 15], 'w'),
        box([7, 7.5, 0.5], [9, 11, 1], 'o'),
        box([2.5, 13, 2.5], [13.5, 14, 13.5], 'o'),
        box([4.5, 14, 4.5], [11.5, 15, 11.5], 'o'),
        box([9, 14, 5.5], [10.5, 15.5, 7], 'd'),
        box([5.5, 14, 9], [7, 15.5, 10.5], 'e')]),
    'bucket_of_nothing': ({'f': 'ae2:block/fluix_block', 'k': 'minecraft:block/black_concrete',
                           'i': 'minecraft:block/iron_block'}, [
        box([4, 0, 4], [12, 1, 12], 'f', faces={'up': 'k'}),
        box([4, 1, 4], [12, 10, 5], 'f', faces={'south': 'k'}),
        box([4, 1, 11], [12, 10, 12], 'f', faces={'north': 'k'}),
        box([4, 1, 5], [5, 10, 11], 'f', faces={'east': 'k'}),
        box([11, 1, 5], [12, 10, 11], 'f', faces={'west': 'k'}),
        *pair([3, 8, 7.5], [4, 13, 8.5], 'i'),
        box([3, 13, 7.5], [13, 14, 8.5], 'i')]),
}


def bounds(name):
    """One hitbox around all cuboids, as x0 y0 z0 x1 y1 z1 in model units."""
    els = MODELS[name][1]
    lo = [min(e['from'][i] for e in els) for i in range(3)]
    hi = [max(e['to'][i] for e in els) for i in range(3)]
    return [max(0, v) for v in lo] + [min(16, v) for v in hi]


def write_models(folder, assets):
    """Write models/block/model/<id>.json; every texture must exist in a jar."""
    os.makedirs(folder, exist_ok=True)
    for name, (tex, elements) in MODELS.items():
        for t in tex.values():
            ns, path = t.split(':', 1)
            if assets.read(f'assets/{ns}/textures/{path}.png') is None:
                raise SystemExit(f'{name}: texture {t} not found')
        model = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent',
                 'textures': {**tex, 'particle': '#' + next(iter(tex))}, 'elements': elements}
        with open(os.path.join(folder, name + '.json'), 'w') as f:
            json.dump(model, f, indent=1)

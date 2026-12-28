---
navigation:
  title: "Fractured Spire"
  icon: gtceu:sith_spire
  parent: machines/index.md
  position: 9
item_ids:
  - gtceu:sith_spire
  - sithcompanion:rune_core_1
  - sithcompanion:rune_core_2
  - sithcompanion:rune_core_3
---

# Fractured Spire

Imbuement and essences in bulk.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_spire.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Source in. Items in, items out. Energy Hatch optional, adds speed.

**Hatches:** in place of any <ItemLink id="ars_nouveau:sourcestone_large_bricks" />, up to 24.

**First recipe:** 4 x <ItemLink id="minecraft:amethyst_shard" /> + 4 x <ItemLink id="minecraft:lapis_lazuli" /> + 400 source = 8 x <ItemLink id="ars_nouveau:source_gem" />

* Relays and sourcelinks fill the Source Input Hatch.
* Recolors Kyber Crystals.
* Turns sourceberries, archwood logs, golden carrots, nether stars into source. Needs Source Output Hatch.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 28 x <ItemLink id="sithcompanion:rune_core_1" /> | 4 |
| 2 | 28 x <ItemLink id="sithcompanion:rune_core_2" /> | 16 |
| 3 | 28 x <ItemLink id="sithcompanion:rune_core_3" /> | 64 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="ars_nouveau:sourcestone_large_bricks" /> | 1,320 |
| <ItemLink id="ars_nouveau:sourcestone" /> | 1,174 |
| <ItemLink id="sithcompanion:trim" /> | 847 |
| <ItemLink id="sithcompanion:seam" /> | 539 |
| <ItemLink id="quark:blue_shingles" /> | 492 |
| <ItemLink id="sithcompanion:gem" /> | 84 |
| <ItemLink id="sithcompanion:rune_core_1" /> | 28 |
| <ItemLink id="gtceu:industrial_steam_casing" /> | 6 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_spire" />
  <RecipeFor id="sithcompanion:rune_core_1" />
  <RecipeFor id="sithcompanion:rune_core_2" />
  <RecipeFor id="sithcompanion:rune_core_3" />
</Row>

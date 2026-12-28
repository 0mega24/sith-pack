---
navigation:
  title: "Harvest Tree"
  icon: gtceu:sith_tree
  parent: machines/index.md
  position: 5
item_ids:
  - gtceu:sith_tree
---

# Harvest Tree

Grows crops, trees and essences.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_tree.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Water in. Seed in, harvest out. Energy Hatch optional, adds speed.

**Hatches:** in place of any <ItemLink id="botania:livingwood_log" />, up to 24.

**First recipe:** <ItemLink id="minecraft:oak_sapling" /> + 1,000 mB water = 32 x <ItemLink id="minecraft:oak_log" /> + 4 x <ItemLink id="minecraft:apple" />

* The seed is not consumed.
* Some crops also need mana, source or Life Essence.
* Fill a mana or source input hatch to multiply harvests that use only a seed by 4, or by 16 with both. Each parallel uses 1,000 mana from the mana hatch and 200 source from the source hatch, and both hatches are optional.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 51 x <ItemLink id="mysticalagriculture:inferium_block" /> | 4 |
| 2 | 51 x <ItemLink id="mysticalagriculture:prudentium_block" /> | 8 |
| 3 | 51 x <ItemLink id="mysticalagriculture:tertium_block" /> | 16 |
| 4 | 51 x <ItemLink id="mysticalagriculture:imperium_block" /> | 32 |
| 5 | 51 x <ItemLink id="mysticalagriculture:supremium_block" /> | 64 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="sithcompanion:leaf" /> | 2,991 |
| <ItemLink id="sithcompanion:bark" /> | 2,112 |
| <ItemLink id="sithcompanion:blossom" /> | 88 |
| <ItemLink id="mysticalagriculture:inferium_block" /> | 51 |
| <ItemLink id="botania:livingwood_log" /> | 44 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_tree" />
</Row>

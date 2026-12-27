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

**I/O:** Water in. Seed in, harvest out. No power.

**Hatches:** in place of any <ItemLink id="botania:livingwood_log" />, up to 24.

**First recipe:** <ItemLink id="minecraft:oak_sapling" /> + 1,000 mB water = 32 x <ItemLink id="minecraft:oak_log" /> + 4 x <ItemLink id="minecraft:apple" />

* The seed is not consumed.
* Some crops also need mana, source or Life Essence.

## Tiers

<Row>
  <ItemImage id="mysticalagriculture:inferium_block" scale="2" />
  <ItemImage id="mysticalagriculture:prudentium_block" scale="2" />
  <ItemImage id="mysticalagriculture:tertium_block" scale="2" />
  <ItemImage id="mysticalagriculture:imperium_block" scale="2" />
  <ItemImage id="mysticalagriculture:supremium_block" scale="2" />
</Row>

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

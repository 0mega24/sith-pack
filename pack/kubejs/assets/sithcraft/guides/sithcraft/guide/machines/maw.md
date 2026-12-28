---
navigation:
  title: "Blood Maw"
  icon: gtceu:sith_maw
  parent: machines/index.md
  position: 7
item_ids:
  - gtceu:sith_maw
  - sithcompanion:slate_block_1
  - sithcompanion:slate_block_2
  - sithcompanion:slate_block_3
  - sithcompanion:slate_block_4
  - sithcompanion:slate_block_5
---

# Blood Maw

Turns blood into slates, mob drops, mana and source.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_maw.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Life Essence in. Items in, items out. Energy Hatch optional, adds speed.

**Hatches:** in place of any <ItemLink id="bloodmagic:largebloodstonebrick" />, up to 24.

**First recipe:** <ItemLink id="minecraft:stone" /> + 800 mB Life Essence = <ItemLink id="bloodmagic:blankslate" />

* Mob heads are not consumed.
* Place two slate blocks at the root of each tooth, on the outside.
* Rotten flesh and beef turn back into Life Essence.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 20 x <ItemLink id="sithcompanion:slate_block_1" /> | 4 |
| 2 | 20 x <ItemLink id="sithcompanion:slate_block_2" /> | 8 |
| 3 | 20 x <ItemLink id="sithcompanion:slate_block_3" /> | 16 |
| 4 | 20 x <ItemLink id="sithcompanion:slate_block_4" /> | 32 |
| 5 | 20 x <ItemLink id="sithcompanion:slate_block_5" /> | 64 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="sithcompanion:fang" /> | 910 |
| <ItemLink id="sithcompanion:hide" /> | 502 |
| <ItemLink id="bloodmagic:largebloodstonebrick" /> | 351 |
| <ItemLink id="minecraft:nether_wart_block" /> | 221 |
| <ItemLink id="sithcompanion:slate_block_1" /> | 20 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_maw" />
  <RecipeFor id="sithcompanion:slate_block_1" />
  <RecipeFor id="sithcompanion:slate_block_2" />
  <RecipeFor id="sithcompanion:slate_block_3" />
  <RecipeFor id="sithcompanion:slate_block_4" />
  <RecipeFor id="sithcompanion:slate_block_5" />
</Row>

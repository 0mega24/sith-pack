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

**I/O:** Life Essence in. Items in, items out. No power.

**Hatches:** in place of any <ItemLink id="bloodmagic:largebloodstonebrick" />, up to 24.

**First recipe:** <ItemLink id="minecraft:stone" /> + 800 mB Life Essence = <ItemLink id="bloodmagic:blankslate" />

* Mob heads are not consumed.
* Rotten flesh and beef turn back into Life Essence.

## Tiers

<Row>
  <ItemImage id="sithcompanion:slate_block_1" scale="2" />
  <ItemImage id="sithcompanion:slate_block_2" scale="2" />
  <ItemImage id="sithcompanion:slate_block_3" scale="2" />
  <ItemImage id="sithcompanion:slate_block_4" scale="2" />
  <ItemImage id="sithcompanion:slate_block_5" scale="2" />
</Row>

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="sithcompanion:fang" /> | 712 |
| <ItemLink id="sithcompanion:hide" /> | 524 |
| <ItemLink id="bloodmagic:largebloodstonebrick" /> | 269 |
| <ItemLink id="minecraft:nether_wart_block" /> | 161 |
| <ItemLink id="sithcompanion:bloodcrystal" /> | 92 |
| <ItemLink id="sithcompanion:slate_block_1" /> | 12 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_maw" />
  <RecipeFor id="sithcompanion:slate_block_1" />
  <RecipeFor id="sithcompanion:slate_block_2" />
  <RecipeFor id="sithcompanion:slate_block_3" />
  <RecipeFor id="sithcompanion:slate_block_4" />
  <RecipeFor id="sithcompanion:slate_block_5" />
</Row>

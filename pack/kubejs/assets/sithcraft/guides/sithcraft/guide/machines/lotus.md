---
navigation:
  title: "Mana Lotus"
  icon: gtceu:sith_lotus
  parent: machines/index.md
  position: 8
item_ids:
  - gtceu:sith_lotus
---

# Mana Lotus

Mana infusion, runes and elven trade in bulk.

<GameScene fullWidth={true} zoom="1.6" interactive={true}>
  <ImportStructure src="../assets/machine_lotus.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Mana in. Items in, items out. Energy Hatch optional, adds speed.

**Hatches:** in place of any <ItemLink id="botania:livingrock_bricks" />, up to 24.

**First recipe:** 8 x <ItemLink id="minecraft:iron_ingot" /> + 20,000 mana = 8 x <ItemLink id="botania:manasteel_ingot" />

* Spreaders and sparks fill the Mana Input Hatch.
* Makes Botanical Extra Machinery ingots for about a quarter of the usual metal.
* Burns coal, wool, lava, nether stars, supremium essence to mana. Needs Mana Output Hatch.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 21 x <ItemLink id="botania:manasteel_block" /> | 4 |
| 2 | 21 x <ItemLink id="botania:elementium_block" /> | 16 |
| 3 | 21 x <ItemLink id="botania:terrasteel_block" /> | 32 |
| 4 | 21 x <ItemLink id="mythicbotany:alfsteel_block" /> | 64 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="sithcompanion:petal" /> | 548 |
| <ItemLink id="botania:green_petal_block" /> | 132 |
| <ItemLink id="botania:livingrock_bricks" /> | 81 |
| <ItemLink id="botania:yellow_petal_block" /> | 28 |
| <ItemLink id="botania:manasteel_block" /> | 21 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_lotus" />
</Row>

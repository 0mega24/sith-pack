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

**I/O:** Mana in. Items in, items out. No power.

**Hatches:** in place of any <ItemLink id="botania:livingrock_bricks" />, up to 24.

**First recipe:** 8 x <ItemLink id="minecraft:iron_ingot" /> + 20,000 mana = 8 x <ItemLink id="botania:manasteel_ingot" />

* Spreaders and sparks fill the Mana Input Hatch.
* Makes Botanical Extra Machinery ingots for about a quarter of the usual metal.

## Tiers

<Row>
  <ItemImage id="botania:manasteel_block" scale="2" />
  <ItemImage id="botania:elementium_block" scale="2" />
  <ItemImage id="botania:terrasteel_block" scale="2" />
  <ItemImage id="mythicbotany:alfsteel_block" scale="2" />
</Row>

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

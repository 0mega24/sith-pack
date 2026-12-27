---
navigation:
  title: "Crystal Crown"
  icon: gtceu:sith_crown
  parent: machines/index.md
  position: 6
item_ids:
  - gtceu:sith_crown
---

# Crystal Crown

Grows crystals from dust and seeds.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_crown.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Power and water in. Items in, crystals out.

**Hatches:** in place of any <ItemLink id="gtceu:industrial_steam_casing" />, up to 24.

**First recipe:** 2 x <ItemLink id="ae2:certus_quartz_dust" /> + 100 mB water = 3 x <ItemLink id="ae2:certus_quartz_crystal" />

* One Kyber Crystal grows from amethyst, source gems and fluix.
* Magic crystals need mana or source.

## Tiers

<Row>
  <ItemImage id="ae2:quartz_block" scale="2" />
  <ItemImage id="ae2:fluix_block" scale="2" />
  <ItemImage id="powah:niotic_crystal_block" scale="2" />
  <ItemImage id="powah:spirited_crystal_block" scale="2" />
  <ItemImage id="powah:nitro_crystal_block" scale="2" />
</Row>

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="sithcompanion:crownglass" /> | 909 |
| <ItemLink id="sithcompanion:crystal" /> | 434 |
| <ItemLink id="gtceu:industrial_steam_casing" /> | 294 |
| <ItemLink id="ae2:sky_stone_brick" /> | 69 |
| <ItemLink id="ae2:quartz_block" /> | 40 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_crown" />
</Row>

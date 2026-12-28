---
navigation:
  title: "Confluence"
  icon: gtceu:sith_conf
  parent: machines/index.md
  position: 10
item_ids:
  - gtceu:sith_conf
---

# Confluence

Fuses Botania, Ars Nouveau and Blood Magic.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_conf.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Items in, items out. Some recipes use mana, source or Life Essence.

**Hatches:** in place of any <ItemLink id="ae2:smooth_sky_stone_block" />, up to 24.

**First recipe:** <ItemLink id="botania:mana_powder" /> + <ItemLink id="ars_nouveau:source_gem" /> + <ItemLink id="bloodmagic:blankslate" /> = 4 x <ItemLink id="bloodmagic:arcaneashes" /> + 2 x <ItemLink id="botania:pixie_dust" />

* Makes awakened draconium without the ritual.
* Place the tier blocks on the four small leaves under the petals.
* A second route to Wyvern, Awakened and Chaotic Cores.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 24 x <ItemLink id="draconicevolution:draconium_block" /> | 4 |
| 2 | 24 x <ItemLink id="draconicevolution:awakened_draconium_block" /> | 16 |
| 3 | 24 x <ItemLink id="extendedcrafting:the_ultimate_block" /> | 64 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="ae2:smooth_sky_stone_block" /> | 618 |
| <ItemLink id="minecraft:polished_blackstone" /> | 574 |
| <ItemLink id="sithcompanion:cftrim" /> | 340 |
| <ItemLink id="sithcompanion:inlay" /> | 321 |
| <ItemLink id="gtceu:atomic_casing" /> | 62 |
| <ItemLink id="draconicevolution:draconium_block" /> | 24 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_conf" />
</Row>

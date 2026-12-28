---
navigation:
  title: "Starwringer"
  icon: gtceu:sith_wringer
  parent: machines/index.md
  position: 4
item_ids:
  - gtceu:sith_wringer
  - sithcompanion:umbral_lens_1
  - sithcompanion:umbral_lens_2
  - sithcompanion:umbral_lens_3
  - sithcompanion:umbral_lens_4
---

# Starwringer

Pulls raw ores from a star held in four blades.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_wringer.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Sample, power and Drilling Fluid in. Raw ores out.

**Hatches:** in place of any <ItemLink id="sithcompanion:umbral_casing" />, up to 24.

**First recipe:** <ItemLink id="minecraft:raw_iron" /> + 1,000 mB Drilling Fluid = 24 x <ItemLink id="minecraft:raw_iron" /> + 8 x <ItemLink id="gtceu:raw_nickel" /> + 2 x <ItemLink id="mekanism:raw_tin" />

* The sample is not consumed.
* Deepslate gives Overworld ores, netherrack Nether ores (tier 2), end stone End ores (tier 3).
* Each tier adds rarer outputs of the same vein and accepts more samples.
* Make lenses in a GregTech Assembler.
* Mana and source are optional. Each doubles output. Cost per parallel: 2,000 mana, 400 source.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 27 x <ItemLink id="sithcompanion:umbral_lens_1" /> | 2 |
| 2 | 27 x <ItemLink id="sithcompanion:umbral_lens_2" /> | 8 |
| 3 | 27 x <ItemLink id="sithcompanion:umbral_lens_3" /> | 32 |
| 4 | 27 x <ItemLink id="sithcompanion:umbral_lens_4" /> | 128 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="sithcompanion:umbral_trim" /> | 565 |
| <ItemLink id="sithcompanion:umbral_casing" /> | 484 |
| <ItemLink id="sithcompanion:umbral_plate" /> | 176 |
| <ItemLink id="sithcompanion:umbral_edge" /> | 161 |
| <ItemLink id="sithcompanion:umbral_ribs" /> | 158 |
| <ItemLink id="sithcompanion:umbral_lens_1" /> | 27 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_wringer" />
</Row>

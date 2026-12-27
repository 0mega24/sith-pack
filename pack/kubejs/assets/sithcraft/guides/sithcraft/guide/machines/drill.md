---
navigation:
  title: "World Drill"
  icon: gtceu:sith_drill
  parent: machines/index.md
  position: 4
item_ids:
  - gtceu:sith_drill
  - sithcompanion:drill_motor_1
  - sithcompanion:drill_motor_2
  - sithcompanion:drill_motor_3
  - sithcompanion:drill_motor_4
---

# World Drill

Mines the vein of the ore you insert.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_drill.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Power and Drilling Fluid in. One ore in, three ores out.

**Hatches:** in place of any <ItemLink id="gtceu:solid_machine_casing" />, up to 24.

**First recipe:** <ItemLink id="minecraft:raw_iron" /> + 1,000 mB Drilling Fluid = 24 x <ItemLink id="minecraft:raw_iron" /> + 8 x <ItemLink id="gtceu:raw_nickel" /> + 2 x <ItemLink id="mekanism:raw_tin" />

* The sample is not consumed.
* Bore Heads come from a GregTech Assembler.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 30 x <ItemLink id="sithcompanion:drill_motor_1" /> | 2 |
| 2 | 30 x <ItemLink id="sithcompanion:drill_motor_2" /> | 8 |
| 3 | 30 x <ItemLink id="sithcompanion:drill_motor_3" /> | 32 |
| 4 | 30 x <ItemLink id="sithcompanion:drill_motor_4" /> | 128 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="gtceu:yellow_large_metal_sheet" /> | 828 |
| <ItemLink id="gtceu:black_large_metal_sheet" /> | 648 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 280 |
| <ItemLink id="minecraft:cobbled_deepslate" /> | 93 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 84 |
| <ItemLink id="minecraft:iron_bars" /> | 76 |
| <ItemLink id="minecraft:tuff" /> | 59 |
| <ItemLink id="sithcompanion:dline" /> | 38 |
| <ItemLink id="sithcompanion:drill_motor_1" /> | 30 |
| <ItemLink id="sithcompanion:dlamp" /> | 9 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_drill" />
</Row>

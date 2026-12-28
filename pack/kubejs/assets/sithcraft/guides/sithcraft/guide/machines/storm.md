---
navigation:
  title: "Storm Spire"
  icon: gtceu:sith_storm
  parent: machines/index.md
  position: 1
item_ids:
  - gtceu:sith_storm
---

# Storm Spire

Charges, magnetizes and inscribes with lightning.

<GameScene fullWidth={true} zoom="1.2" interactive={true}>
  <ImportStructure src="../assets/machine_storm.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Power in. Items in, items out.

**Hatches:** in place of any <ItemLink id="gtceu:solid_machine_casing" />, up to 24.

**First recipe:** 4 x <ItemLink id="minecraft:iron_ingot" /> + 4 x <ItemLink id="minecraft:gold_ingot" /> = 8 x <ItemLink id="powah:steel_energized" />

* Runs twice as fast in a thunderstorm.
* Prints AE2 processors without presses.
* Lightning takes the color of the coils.
* <ItemLink id="sithcompanion:coil_casing" /> fills coil places outside the tier count. Complete machine: it glows like the tier coils.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 48 x <ItemLink id="gtceu:cupronickel_coil_block" /> | 2 |
| 2 | 48 x <ItemLink id="gtceu:kanthal_coil_block" /> | 4 |
| 3 | 48 x <ItemLink id="gtceu:nichrome_coil_block" /> | 8 |
| 4 | 48 x <ItemLink id="gtceu:rtm_alloy_coil_block" /> | 16 |
| 5 | 48 x <ItemLink id="gtceu:hssg_coil_block" /> | 32 |
| 6 | 48 x <ItemLink id="gtceu:naquadah_coil_block" /> | 64 |
| 7 | 48 x <ItemLink id="gtceu:trinium_coil_block" /> | 128 |
| 8 | 48 x <ItemLink id="gtceu:tritanium_coil_block" /> | 256 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="gtceu:black_large_metal_sheet" /> | 444 |
| <ItemLink id="sithcompanion:storm_line" /> | 309 |
| <ItemLink id="gtceu:clean_machine_casing" /> | 191 |
| <ItemLink id="sithcompanion:coil_casing" /> | 92 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 91 |
| <ItemLink id="gtceu:filter_casing" /> | 72 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 48 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_storm" />
</Row>

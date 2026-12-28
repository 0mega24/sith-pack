---
navigation:
  title: "Event Horizon"
  icon: gtceu:sith_horizon
  parent: machines/index.md
  position: 2
item_ids:
  - gtceu:sith_horizon
---

# Event Horizon

Compresses matter under extreme gravity.

<GameScene fullWidth={true} zoom="1.6" interactive={true}>
  <ImportStructure src="../assets/machine_horizon.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Power in. Items in, items out. Large stacks: use bigger buses.

**Hatches:** in place of any <ItemLink id="gtceu:clean_machine_casing" />, up to 24.

**First recipe:** 6 x <ItemLink id="minecraft:netherite_scrap" /> + 6 x <ItemLink id="minecraft:gold_ingot" /> = 2 x <ItemLink id="minecraft:netherite_ingot" />

* Nothing can be placed inside the horizon.
* Combines storage components, QIO drives and energy cells, skipping a size each step.
* Tier 4 (RTM Alloy coils): makes a singularity from mana and source alone.
* <ItemLink id="sithcompanion:coil_casing" /> fills coil places outside the tier count. Complete machine: it glows like the tier coils.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 64 x <ItemLink id="gtceu:cupronickel_coil_block" /> | 2 |
| 2 | 64 x <ItemLink id="gtceu:kanthal_coil_block" /> | 4 |
| 3 | 64 x <ItemLink id="gtceu:nichrome_coil_block" /> | 8 |
| 4 | 64 x <ItemLink id="gtceu:rtm_alloy_coil_block" /> | 16 |
| 5 | 64 x <ItemLink id="gtceu:hssg_coil_block" /> | 32 |
| 6 | 64 x <ItemLink id="gtceu:naquadah_coil_block" /> | 64 |
| 7 | 64 x <ItemLink id="gtceu:trinium_coil_block" /> | 128 |
| 8 | 64 x <ItemLink id="gtceu:tritanium_coil_block" /> | 256 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="gtceu:clean_machine_casing" /> | 712 |
| <ItemLink id="sithcompanion:plasma" /> | 356 |
| <ItemLink id="gtceu:black_large_metal_sheet" /> | 190 |
| <ItemLink id="sithcompanion:coil_casing" /> | 120 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 64 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 40 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_horizon" />
</Row>

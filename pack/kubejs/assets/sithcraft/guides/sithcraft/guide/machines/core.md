---
navigation:
  title: "Fusion Core"
  icon: gtceu:sith_core
  parent: machines/index.md
  position: 3
item_ids:
  - gtceu:sith_core
---

# Fusion Core

Burns the fuels of every mod for power.

<GameScene fullWidth={true} zoom="1" interactive={true}>
  <ImportStructure src="../assets/machine_core.snbt" />
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

**I/O:** Power out. Fuel in as items, fluid, mana or source.

**Hatches:** in place of any <ItemLink id="gtceu:robust_machine_casing" />, up to 24.

**First recipe:** 4 x <ItemLink id="powah:crystal_blazing" /> = 16384 EU/t for 10 s

* Some fuels leave metals behind.
* The output hatches limit how many fuels burn at once. Laser Source Hatches work too.

## Tiers

| Tier | Tier blocks | Parallels |
| --- | --- | --- |
| 1 | 91 x <ItemLink id="gtceu:cupronickel_coil_block" /> | 2 |
| 2 | 91 x <ItemLink id="gtceu:kanthal_coil_block" /> | 4 |
| 3 | 91 x <ItemLink id="gtceu:nichrome_coil_block" /> | 8 |
| 4 | 91 x <ItemLink id="gtceu:rtm_alloy_coil_block" /> | 16 |
| 5 | 91 x <ItemLink id="gtceu:hssg_coil_block" /> | 32 |
| 6 | 91 x <ItemLink id="gtceu:naquadah_coil_block" /> | 64 |
| 7 | 91 x <ItemLink id="gtceu:trinium_coil_block" /> | 128 |
| 8 | 91 x <ItemLink id="gtceu:tritanium_coil_block" /> | 256 |

To change the tier, see [Upgrade a machine](index.md#tiers).

## Blocks

| Block | Amount |
| --- | --- |
| <ItemLink id="gtceu:black_large_metal_sheet" /> | 2,030 |
| <ItemLink id="sithcompanion:winding" /> | 836 |
| <ItemLink id="gtceu:laminated_glass" /> | 754 |
| <ItemLink id="gtceu:robust_machine_casing" /> | 514 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 102 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 91 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_core" />
</Row>

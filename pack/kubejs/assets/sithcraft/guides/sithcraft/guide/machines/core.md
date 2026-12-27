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

<Row>
  <ItemImage id="gtceu:cupronickel_coil_block" scale="2" />
  <ItemImage id="gtceu:kanthal_coil_block" scale="2" />
  <ItemImage id="gtceu:nichrome_coil_block" scale="2" />
  <ItemImage id="gtceu:rtm_alloy_coil_block" scale="2" />
  <ItemImage id="gtceu:hssg_coil_block" scale="2" />
  <ItemImage id="gtceu:naquadah_coil_block" scale="2" />
  <ItemImage id="gtceu:trinium_coil_block" scale="2" />
  <ItemImage id="gtceu:tritanium_coil_block" scale="2" />
</Row>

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

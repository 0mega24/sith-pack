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
| <ItemLink id="gtceu:clean_machine_casing" /> | 712 |
| <ItemLink id="sithcompanion:plasma" /> | 356 |
| <ItemLink id="gtceu:black_large_metal_sheet" /> | 190 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 184 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 40 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_horizon" />
</Row>

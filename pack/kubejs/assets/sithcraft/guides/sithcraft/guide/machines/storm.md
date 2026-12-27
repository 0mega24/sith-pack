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
| <ItemLink id="gtceu:black_large_metal_sheet" /> | 444 |
| <ItemLink id="sithcompanion:storm_line" /> | 309 |
| <ItemLink id="gtceu:clean_machine_casing" /> | 191 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 140 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 91 |
| <ItemLink id="gtceu:filter_casing" /> | 72 |

## Crafting

<Row>
  <RecipeFor id="gtceu:sith_storm" />
</Row>

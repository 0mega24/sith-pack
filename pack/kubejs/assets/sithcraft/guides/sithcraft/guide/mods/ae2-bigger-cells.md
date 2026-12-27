---
navigation:
  title: "AE2: bigger and bigger cells"
  icon: megacells:item_storage_cell_1m
  parent: ae2/index.md
  position: 20
item_ids:
  - megacells:sky_steel_ingot
  - megacells:accumulation_processor
  - megacells:item_storage_cell_1m
  - megacells:bulk_item_cell
  - ae2omnicells:omni_cell_1k
  - ae2omnicells:quantum_omni_cell_64k
  - insaneae:item_storage_cell_1g
  - insaneae:insane_processor
---

# AE2: bigger and bigger cells

<Row>
  <ItemImage id="megacells:sky_steel_ingot" scale="2" />
  <ItemImage id="megacells:accumulation_processor" scale="2" />
  <ItemImage id="megacells:item_storage_cell_1m" scale="2" />
  <ItemImage id="megacells:bulk_item_cell" scale="2" />
  <ItemImage id="ae2omnicells:omni_cell_64k" scale="2" />
  <ItemImage id="insaneae:item_storage_cell_1g" scale="2" />
</Row>

A normal AE2 cell ends at 256k. These add-ons go on, up to numbers that need a dictionary. They are for the day when your network says "full".

| Mod | What is special |
|---|---|
| **MEGA Cells** | 1M to 256M. Also bulk cells: a huge amount of **one** item |
| **Omni Cells** | one cell for items, liquids and more together. The quantum ones have no limit of kinds |
| **Insane AE** | from 1G up, and crafting storage to match |

## Start here
1. Have a working network and 256k components first.
2. Throw charged certus, iron and a sky stone block into lava. You get <ItemLink id="megacells:sky_steel_ingot" />.
3. Make the <ItemLink id="megacells:accumulation_processor_press" /> and the <ItemLink id="megacells:accumulation_processor" />.
4. Make one <ItemLink id="megacells:item_storage_cell_1m" /> and put it in your drive.

<Row>
  <Recipe id="megacells:cells/cell_component_1m" />
  <Recipe id="megacells:cells/standard/item_storage_cell_1m" />
</Row>

## Before you buy bigger
Is it full of **bytes** or full of **kinds**? A cell holds only a fixed number of different items. If the kinds are full, a bigger cell does not help. Make a second cell or an omni cell, and move cobblestone into a bulk cell.

## Only in this pack
**GregTech Assembler, MV:** 2x <ItemImage id="ae2:sky_stone_block" scale="0.7" /> <ItemLink id="ae2:sky_stone_block" /> + 2x <ItemImage id="gtceu:steel_ingot" scale="0.7" /> <ItemLink id="gtceu:steel_ingot" /> + 2x <ItemImage id="ae2:charged_certus_quartz_crystal" scale="0.7" /> <ItemLink id="ae2:charged_certus_quartz_crystal" /> = 4x <ItemImage id="megacells:sky_steel_ingot" scale="0.7" /> <ItemLink id="megacells:sky_steel_ingot" />

**GregTech Circuit Assembler, HV:** 2x <ItemImage id="ae2:printed_silicon" scale="0.7" /> <ItemLink id="ae2:printed_silicon" /> + <ItemImage id="megacells:sky_steel_ingot" scale="0.7" /> <ItemLink id="megacells:sky_steel_ingot" /> + <ItemImage id="gtceu:micro_processor" scale="0.7" /> <ItemLink id="gtceu:micro_processor" /> + 144 mB molten tin = 4x <ItemImage id="megacells:accumulation_processor" scale="0.7" /> <ItemLink id="megacells:accumulation_processor" />

**GregTech Assembler, HV:** 2x <ItemImage id="ae2:cell_component_256k" scale="0.7" /> <ItemLink id="ae2:cell_component_256k" /> + 2x <ItemImage id="megacells:accumulation_processor" scale="0.7" /> <ItemLink id="megacells:accumulation_processor" /> + <ItemImage id="kubejs:adept_circuit" scale="0.7" /> <ItemLink id="kubejs:adept_circuit" /> = <ItemImage id="megacells:cell_component_1m" scale="0.7" /> <ItemLink id="megacells:cell_component_1m" />

**GregTech Circuit Assembler, EV:** 4x <ItemImage id="ae2:printed_silicon" scale="0.7" /> <ItemLink id="ae2:printed_silicon" /> + <ItemImage id="avaritia:diamond_lattice" scale="0.7" /> <ItemLink id="avaritia:diamond_lattice" /> + <ItemImage id="gtceu:quantum_processor" scale="0.7" /> <ItemLink id="gtceu:quantum_processor" /> + 144 mB molten tin = 2x <ItemImage id="insaneae:insane_processor" scale="0.7" /> <ItemLink id="insaneae:insane_processor" />

A stack of [collapsed cobblestone](sith-companion.md) makes a cell that never runs out of it.

## Where it leads
Quest chapter **Sigma**, pages "Bigger Cells" and "Far Too Many Bytes".

Next: [quantum and ECO](ae2-quantum.md), [network helpers](ae2-helpers.md), [drawers](storage.md).

## Let it run by itself
Give the bulk cell a higher priority than the other cells. Then stone sorts itself out. More ways: [automation](../auto/index.md).

---
navigation:
  title: "Packaged Auto"
  icon: packagedauto:packager
  parent: mods/group-storage.md
  position: 50
item_ids:
  - packagedauto:encoder
  - packagedauto:recipe_holder
  - packagedauto:packager
  - packagedauto:unpackager
  - packagedauto:distributor
  - packagedexcrafting:basic_crafter
  - packageddraconic:fusion_crafter
---

# Packaged Auto

<Row>
  <ItemImage id="packagedauto:encoder" scale="2" />
  <ItemImage id="packagedauto:recipe_holder" scale="2" />
  <ItemImage id="packagedauto:packager" scale="2" />
  <ItemImage id="packagedauto:unpackager" scale="2" />
  <ItemImage id="packagedexcrafting:ultimate_crafter" scale="2" />
  <ItemImage id="packageddraconic:fusion_crafter" scale="2" />
</Row>

A normal AE2 pattern has nine places. Some recipes here have 81. These three mods pack the parts into parcels, send them, and unpack them at the right machine.

## Start here
You need a working AE2 network with a pattern provider first.

1. Make the <ItemLink id="packagedauto:encoder" /> and a <ItemLink id="packagedauto:recipe_holder" />. Put the holder in, choose the kind of recipe, pull the recipe in from EMI, save.
2. Make a <ItemLink id="packagedauto:packager" /> and an <ItemLink id="packagedauto:unpackager" />. Both need power.
3. Put a holder with the **same recipe** in both.
4. Put the crafter for that recipe **directly next to the unpackager**.

<Row>
  <Recipe id="packagedauto:encoder" />
  <Recipe id="packagedauto:recipe_holder" />
</Row>

## Which crafter
| Recipe | Crafter |
|---|---|
| 3x3 to 9x9 tables | basic, advanced, elite, ultimate crafter |
| pedestals and core | combination crafter with marked pedestals |
| Draconic fusion | fusion crafter with marked injectors |

The packager can sit on an AE2 cable. Then your terminal knows the big recipes like any other.

## Only in this pack
**GregTech Assembler, HV:** <ItemImage id="packagedauto:crafter" scale="0.7" /> <ItemLink id="packagedauto:crafter" /> + <ItemImage id="extendedcrafting:basic_table" scale="0.7" /> <ItemLink id="extendedcrafting:basic_table" /> + <ItemImage id="gtceu:hv_robot_arm" scale="0.7" /> <ItemLink id="gtceu:hv_robot_arm" /> = <ItemImage id="packagedexcrafting:basic_crafter" scale="0.7" /> <ItemLink id="packagedexcrafting:basic_crafter" />

**GregTech Assembler, HV:** <ItemImage id="packagedauto:crafter" scale="0.7" /> <ItemLink id="packagedauto:crafter" /> + <ItemImage id="kubejs:holocron" scale="0.7" /> <ItemLink id="kubejs:holocron" /> + <ItemImage id="gtceu:hv_robot_arm" scale="0.7" /> <ItemLink id="gtceu:hv_robot_arm" /> = <ItemImage id="packagedexcrafting:ultimate_crafter" scale="0.7" /> <ItemLink id="packagedexcrafting:ultimate_crafter" />

**GregTech Assembler, EV:** <ItemImage id="packagedauto:crafter" scale="0.7" /> <ItemLink id="packagedauto:crafter" /> + <ItemImage id="draconicevolution:crafting_core" scale="0.7" /> <ItemLink id="draconicevolution:crafting_core" /> + 2x <ItemImage id="draconicevolution:wyvern_core" scale="0.7" /> <ItemLink id="draconicevolution:wyvern_core" /> + 2x <ItemImage id="draconicevolution:awakened_draconium_ingot" scale="0.7" /> <ItemLink id="draconicevolution:awakened_draconium_ingot" /> + <ItemImage id="kubejs:lord_circuit" scale="0.7" /> <ItemLink id="kubejs:lord_circuit" /> = <ItemImage id="packageddraconic:fusion_crafter" scale="0.7" /> <ItemLink id="packageddraconic:fusion_crafter" />

## Where it leads
Quest chapter **Iota**, page "Autocrafting Without AE2". You will want it in **Psi** and **Omega** for [singularities and big tables](extended-crafting.md) and for [Avaritia](avaritia.md).

Next: [Draconic fusion](draconic.md).

## Let it run by itself
That is all it does. Order one infinity ingot, go and make tea. More ways: [automation](../auto/index.md).

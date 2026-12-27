---
navigation:
  title: "AE2: mana, gas, source, power"
  icon: appbot:fluix_mana_pool
  parent: ae2/index.md
  position: 40
item_ids:
  - appbot:fluix_mana_pool
  - appbot:mana_storage_cell_1k
  - appmek:chemical_storage_cell_1k
  - arseng:me_source_jar
  - arseng:source_storage_cell_1k
  - appflux:fe_1k_cell
  - appflux:flux_accessor
  - appflux:induction_card
---

# AE2: mana, gas, source, power

<Row>
  <ItemImage id="appbot:fluix_mana_pool" scale="2" />
  <ItemImage id="appbot:mana_storage_cell_1k" scale="2" />
  <ItemImage id="appmek:chemical_storage_cell_1k" scale="2" />
  <ItemImage id="arseng:me_source_jar" scale="2" />
  <ItemImage id="appflux:fe_1k_cell" scale="2" />
  <ItemImage id="appflux:flux_accessor" scale="2" />
</Row>

AE2 stores items and liquids. Four add-ons teach it the liquids of the other mods, so everything you own is on one screen.

| Add-on | It stores | The door to the other mod |
|---|---|---|
| Applied Botanics | mana | <ItemLink id="appbot:fluix_mana_pool" /> |
| Applied Mekanistics | gases and other chemicals | import and export buses |
| Ars Energistique | source | <ItemLink id="arseng:me_source_jar" /> |
| Applied Flux | power (FE) | <ItemLink id="appflux:flux_accessor" /> |

## Start here
1. Choose the mod that you use most.
2. Make the empty cell housing, then the cell. Put it in any ME drive.
3. Place the door block next to your machines and connect it with a cable.

<Row>
  <Recipe id="appmek:chemical_storage_cell_1k" />
  <Recipe id="appflux:1k_fe_cell_assemble" />
</Row>

## The flux accessor
It gives power from your cells to the machine that it touches. An Induction Card in a normal interface or provider does the same. So the cable that brings the items also brings the power.

## Only in this pack
**GregTech Assembler, MV:** <ItemImage id="botania:mana_pool" scale="0.7" /> <ItemLink id="botania:mana_pool" /> + <ItemImage id="ae2:interface" scale="0.7" /> <ItemLink id="ae2:interface" /> = <ItemImage id="appbot:fluix_mana_pool" scale="0.7" /> <ItemLink id="appbot:fluix_mana_pool" />

**GregTech Assembler, MV:** <ItemImage id="ars_nouveau:source_jar" scale="0.7" /> <ItemLink id="ars_nouveau:source_jar" /> + <ItemImage id="ae2:interface" scale="0.7" /> <ItemLink id="ae2:interface" /> = <ItemImage id="arseng:me_source_jar" scale="0.7" /> <ItemLink id="arseng:me_source_jar" />

**GregTech Assembler, LV:** 2x <ItemImage id="ae2:quartz_glass" scale="0.7" /> <ItemLink id="ae2:quartz_glass" /> + 2x <ItemImage id="ae2:certus_quartz_crystal" scale="0.7" /> <ItemLink id="ae2:certus_quartz_crystal" /> + <ItemImage id="mekanism:ingot_osmium" scale="0.7" /> <ItemLink id="mekanism:ingot_osmium" /> = 2x <ItemImage id="appmek:chemical_cell_housing" scale="0.7" /> <ItemLink id="appmek:chemical_cell_housing" />

**GregTech Assembler, HV:** <ItemImage id="ae2:cell_component_1k" scale="0.7" /> <ItemLink id="ae2:cell_component_1k" /> + 4x <ItemImage id="fluxnetworks:flux_dust" scale="0.7" /> <ItemLink id="fluxnetworks:flux_dust" /> + <ItemImage id="powah:capacitor_basic" scale="0.7" /> <ItemLink id="powah:capacitor_basic" /> = <ItemImage id="appflux:core_1k" scale="0.7" /> <ItemLink id="appflux:core_1k" />

The mana cell housing normally needs Gaia Spirit. Here one manasteel ingot is enough.

## Where it leads
Quest chapter **Sigma**, page "Everything in One Network". The largest source cells go into the <ItemLink id="kubejs:arcane_homework" />.

Next: [Botania](botania.md), [Ars Nouveau](ars-nouveau.md), [Flux Networks](flux-networks.md).

## Let it run by itself
A pattern provider can now send mana, source or gas together with the items. That opens autocrafting for every magic mod. More ways: [automation](../auto/index.md).

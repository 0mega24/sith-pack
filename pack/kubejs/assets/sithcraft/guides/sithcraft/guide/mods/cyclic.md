---
navigation:
  title: "Cyclic"
  icon: cyclic:user
  parent: mods/group-machines.md
  position: 40
item_ids:
  - cyclic:user
  - cyclic:generator_fuel
  - cyclic:anvil
  - cyclic:disenchanter
  - cyclic:gem_amber
  - cyclic:battery
  - cyclic:collector
  - cyclic:harvester
---

# Cyclic

<Row>
  <ItemImage id="cyclic:user" scale="2" />
  <ItemImage id="cyclic:harvester" scale="2" />
  <ItemImage id="cyclic:collector" scale="2" />
  <ItemImage id="cyclic:anvil" scale="2" />
  <ItemImage id="cyclic:disenchanter" scale="2" />
  <ItemImage id="cyclic:generator_fuel" scale="2" />
</Row>

More than two hundred small ideas in one mod: apples, charms, machines, pipes, wands. Nobody uses all of it. Here are the good ones.

| Block | What it does |
|---|---|
| Combustion Generator | burns coal or wood for power. A good first generator |
| Item User | right-clicks for you with the item inside |
| Harvester | cuts and replants fields |
| Item Collector | picks up what lies on the floor |
| Anvil | repairs tools with power, not with levels |
| Disenchanter | takes an enchantment off and puts it on a book |
| Fan | pushes monsters or you |

## Start here
1. Make a <ItemLink id="cyclic:generator_fuel" /> and an <ItemLink id="cyclic:energy_pipe" /> line.
2. Make a <ItemLink id="cyclic:cable_wrench" />. Use it on a pipe end to turn it into a pulling end.
3. Make the <ItemLink id="cyclic:user" /> and put a bucket or a sword in it.
4. Later make <ItemLink id="cyclic:gem_amber" /> in the solidifier, for the better things.

<Row>
  <Recipe id="cyclic:battery" />
  <Recipe id="cyclic:user" />
</Row>

## What confuses people
Most machines have a small redstone button in their window. If it is on, the machine waits for a signal. If nothing happens, click that first.
A machine shows its area when you click the preview button.

## Only in this pack
**GregTech Assembler, MV:** 2x <ItemImage id="cyclic:gem_amber" scale="0.7" /> <ItemLink id="cyclic:gem_amber" /> + <ItemImage id="gtceu:mv_electric_motor" scale="0.7" /> <ItemLink id="gtceu:mv_electric_motor" /> + <ItemImage id="minecraft:dispenser" scale="0.7" /> <ItemLink id="minecraft:dispenser" /> = <ItemImage id="cyclic:user" scale="0.7" /> <ItemLink id="cyclic:user" />

<Row>
  <Recipe id="kubejs:cross/megatorch_1" />
  <Recipe id="kubejs:cross/xp_tome_1" />
</Row>

**GregTech Assembler, HV:** <ItemImage id="laserio:laser_connector_advanced" scale="0.7" /> <ItemLink id="laserio:laser_connector_advanced" /> + 2x <ItemImage id="powah:capacitor_blazing" scale="0.7" /> <ItemLink id="powah:capacitor_blazing" /> + <ItemImage id="minecraft:diamond_pickaxe" scale="0.7" /> <ItemLink id="minecraft:diamond_pickaxe" /> = <ItemImage id="cyclic:laser_cannon" scale="0.7" /> <ItemLink id="cyclic:laser_cannon" />

## Where it leads
Quest chapters **Kappa** (generator), **Eta** (disenchanter) and **Upsilon**.

Next: [little helpers](little-helpers.md), [Just Dire Things](just-dire-things.md), [experience](experience.md).

## Let it run by itself
User plus harvester plus item collector is a whole farm. Give all three one power line. More ways: [automation](../auto/index.md).

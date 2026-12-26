---
navigation:
  title: "Botany Pots"
  icon: botanypots:terracotta_hopper_botany_pot
  parent: mods/group-farming.md
  position: 10
item_ids:
  - botanypotstiers:elite_terracotta_botany_pot
  - botanypotstiers:ultra_terracotta_botany_pot
---

# Botany Pots

<Row>
  <ItemImage id="botanypots:terracotta_botany_pot" scale="2" />
  <ItemImage id="botanypots:terracotta_hopper_botany_pot" scale="2" />
  <ItemImage id="botanypotstiers:elite_terracotta_botany_pot" scale="2" />
  <ItemImage id="botanypotstiers:ultra_terracotta_botany_pot" scale="2" />
  <ItemImage id="minecraft:oak_sapling" scale="2" />
</Row>

A flower pot that farms. Seed and soil go in, harvest comes out. No water, no light, no walking.
Nearly every plant of every mod works, and with the trees add-on so do saplings.

## Start here
1. Make a <ItemLink id="botanypots:terracotta_botany_pot" />.
2. Right-click it with **soil** first: dirt for most plants, sand for cactus, soul sand for nether wart.
3. Right-click it with a seed. Wait. Right-click to harvest.
4. Now make the **hopper** version and put it on top of a chest. It harvests into the chest for ever.

<Row>
  <Recipe id="botanypots:botanypots/crafting/terracotta_botany_pot" />
  <Recipe id="kubejs:cross/terracotta_hopper_botany_pot_1" />
</Row>

## If nothing grows
- The soil is wrong for this seed. In EMI, look at the uses (U) of the seed: it shows the soil.
- The pot has no hopper and nobody clicks it.
- The chest below is full.

Better soil is faster. Inferium farmland and its big sisters work as soil too.

## Only in this pack
<Row>
  <Recipe id="kubejs:cross/elite_terracotta_botany_pot_1" />
  <Recipe id="kubejs:cross/ultra_terracotta_botany_pot_1" />
</Row>

The Elite pot is 8 times as fast with 8 times the harvest. The Ultra pot is 24 times as fast with 24 times the harvest.

## Where it leads
Quest chapter **Gamma**, page "Pots That Farm". The golden potato in chapter Omega wants a million potatoes. This is how people do it.

Next: [Mystical Agriculture](mystical-agriculture.md) for iron in a pot, [kitchen](cooking.md), [farm helpers](farm-helpers.md).

## Let it run by itself
A row of hopper pots with one pipe under it is a complete farm. Send the pipe to your storage. More ways: [farm and pots](../auto/farm.md), [automation](../auto/index.md).

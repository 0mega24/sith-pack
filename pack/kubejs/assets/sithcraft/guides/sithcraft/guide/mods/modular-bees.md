---
navigation:
  title: "Modular Bees"
  icon: modularbees:modular_beehive_core
  parent: mods/group-farming.md
  position: 90
item_ids:
  - modularbees:modular_beehive_core
  - modularbees:modular_beehive_part
  - modularbees:modular_beehive_alveary
  - modularbees:modular_beehive_feeder
  - modularbees:modular_centrifuge_core
  - modularbees:link_wand
  - modularbees:royal_treat
  - modularbees:scented_plank
---

# Modular Bees

<Row>
  <ItemImage id="modularbees:modular_beehive_core" scale="2" />
  <ItemImage id="modularbees:modular_beehive_part" scale="2" />
  <ItemImage id="modularbees:modular_beehive_alveary" scale="2" />
  <ItemImage id="modularbees:modular_beehive_feeder" scale="2" />
  <ItemImage id="modularbees:modular_centrifuge_core" scale="2" />
  <ItemImage id="modularbees:link_wand" scale="2" />
</Row>

The step after ten single hives: one cube for many bees, and a second cube that spins all combs. The bees stay inside, so the lag does too.

## Start here
You need [Productive Bees](productive-bees.md) first, with a centrifuge that works.

1. Spin honey blocks into <ItemLink id="modularbees:honey_jelly" />.
2. Make <ItemLink id="modularbees:scented_plank" />, then <ItemLink id="modularbees:modular_beehive_part" />.
3. Make the <ItemLink id="modularbees:modular_beehive_core" />.
4. Build the cube.

<Row>
  <Recipe id="modularbees:scented_plank" />
  <Recipe id="modularbees:modular_beehive_core" />
</Row>

## The cube
**3 x 3 x 3 blocks.** The core sits in the middle of one side, all other places are hive parts, also the one in the very middle. Then replace some parts:

- <ItemLink id="modularbees:modular_beehive_alveary" />: the bees live here. Put them in with their cages, five in each. Bees that live alone, like the Ashy Mining Bee, cannot move in.
- <ItemLink id="modularbees:modular_beehive_feeder" />: the flowers go in here.
- An export block: the combs come out here.

Right-click the core. If it does not open, one block is wrong or missing.
The <ItemLink id="modularbees:modular_centrifuge_core" /> is a second cube of the same size, but its bottom layer has only the four corners. Join the two with a link block in each and the <ItemLink id="modularbees:link_wand" />: click the hive link first, then the other, at most 32 blocks apart. The combs then jump over with no pipe.

## Only in this pack
<Recipe id="kubejs:cross/royal_treat_1" />

**GregTech Assembler, HV:** 4x <ItemImage id="modularbees:modular_beehive_part" scale="0.7" /> <ItemLink id="modularbees:modular_beehive_part" /> + 2x <ItemImage id="kubejs:acolyte_circuit" scale="0.7" /> <ItemLink id="kubejs:acolyte_circuit" /> + <ItemImage id="ae2:interface" scale="0.7" /> <ItemLink id="ae2:interface" /> = <ItemImage id="modularbees:me_beehive_export" scale="0.7" /> <ItemLink id="modularbees:me_beehive_export" />

The export block with an AE2 plug puts combs straight into your network.

## Where it leads
Quest chapter **Rho**. The <ItemLink id="modularbees:royal_treat" /> is a part of the <ItemLink id="kubejs:seal_harvest" />.

Next: [neural networks](neural-networks.md), the other half of that seal.

## Let it run by itself
It is built for that. One hive, one centrifuge, one export, and honey piped to a tank or a generator. More ways: [automation](../auto/index.md).

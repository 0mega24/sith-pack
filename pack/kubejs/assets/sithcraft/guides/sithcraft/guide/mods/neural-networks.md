---
navigation:
  title: "Hostile and Sanguine Networks"
  icon: hostilenetworks:sim_chamber
  parent: mods/group-fighting.md
  position: 70
item_ids:
  - hostilenetworks:deep_learner
  - hostilenetworks:data_model
  - hostilenetworks:blank_data_model
  - hostilenetworks:sim_chamber
  - hostilenetworks:loot_fabricator
  - hostilenetworks:prediction_matrix
  - sanguine_networks:virtual_sacrificer
---

# Hostile and Sanguine Networks

<Row>
  <ItemImage id="hostilenetworks:deep_learner" scale="2" />
  <ItemImage id="hostilenetworks:blank_data_model" scale="2" />
  <ItemImage id="hostilenetworks:prediction_matrix" scale="2" />
  <ItemImage id="hostilenetworks:sim_chamber" scale="2" />
  <ItemImage id="hostilenetworks:loot_fabricator" scale="2" />
  <ItemImage id="sanguine_networks:virtual_sacrificer" scale="2" />
</Row>

A machine dreams of a zombie, and out comes real rotten flesh. No dark room, no noise, only power.
This is the quiet way to blaze rods, ender pearls and later nether stars.

## Start here
1. Make a <ItemLink id="hostilenetworks:deep_learner" /> and a <ItemLink id="hostilenetworks:blank_data_model" />.
2. Right-click a monster with the blank model. Now it is the model of that monster.
3. Put the model in the deep learner and keep it with you. Kill some more of the same monster. The model learns with each one.
4. Make the <ItemLink id="hostilenetworks:sim_chamber" />. Put in the model and <ItemLink id="hostilenetworks:prediction_matrix" />, and give it power.
5. Make the <ItemLink id="hostilenetworks:loot_fabricator" />. It turns predictions into the drop that you choose.

<Row>
  <Recipe id="hostilenetworks:deep_learner" />
  <Recipe id="hostilenetworks:sim_chamber" />
</Row>

## Two machines, two outputs
The chamber gives a **world prediction** each time (overworld, nether or end) and sometimes a **monster prediction**. The monster prediction is the one for the fabricator.
A faulty model cannot run at all: fight a little more first. The model also learns inside the chamber, so it gets better by itself.
In the fabricator, click the drop you want. If you choose nothing, it makes nothing.

## Only in this pack
<Recipe id="kubejs:cross/prediction_matrix_1" />

**GregTech Assembler, MV:** <ItemImage id="minecraft:clock" scale="0.7" /> <ItemLink id="minecraft:clock" /> + 2x <ItemImage id="mekanism:basic_control_circuit" scale="0.7" /> <ItemLink id="mekanism:basic_control_circuit" /> + 4x <ItemImage id="minecraft:amethyst_shard" scale="0.7" /> <ItemLink id="minecraft:amethyst_shard" /> = 4x <ItemImage id="hostilenetworks:blank_data_model" scale="0.7" /> <ItemLink id="hostilenetworks:blank_data_model" />

**GregTech Assembler, LV:** 8x <ItemImage id="hostilenetworks:prediction_matrix" scale="0.7" /> <ItemLink id="hostilenetworks:prediction_matrix" /> + 16x <ItemImage id="minecraft:rotten_flesh" scale="0.7" /> <ItemLink id="minecraft:rotten_flesh" /> + 8x <ItemImage id="minecraft:lapis_lazuli" scale="0.7" /> <ItemLink id="minecraft:lapis_lazuli" /> = <ItemImage id="hostilenetworks:overworld_prediction" scale="0.7" /> <ItemLink id="hostilenetworks:overworld_prediction" />

**GregTech Assembler, HV:** <ItemImage id="hostilenetworks:sim_chamber" scale="0.7" /> <ItemLink id="hostilenetworks:sim_chamber" /> + <ItemImage id="bloodmagic:sacrificialdagger" scale="0.7" /> <ItemLink id="bloodmagic:sacrificialdagger" /> + <ItemImage id="evilcraft:dark_power_gem" scale="0.7" /> <ItemLink id="evilcraft:dark_power_gem" /> = <ItemImage id="sanguine_networks:virtual_sacrificer" scale="0.7" /> <ItemLink id="sanguine_networks:virtual_sacrificer" />

The virtual sacrificer stands near a [Blood Magic](blood-magic.md) altar and fills it from a model.

## Where it leads
Quest chapter **Tau**. The end prediction and the <ItemLink id="kubejs:exit_interview" /> go into the <ItemLink id="kubejs:seal_harvest" />. Four models that know everything make the <ItemLink id="kubejs:self_aware_toaster" />.

Next: [mob farms](mob-farms.md), [bosses](mutants.md).

## Let it run by itself
It is automatic by nature. Pipe the predictions from the chamber into the fabricator, and the drops into your storage. Keep the matrix in stock with an export bus. More ways: [mob drops](../auto/mobs.md), [automation](../auto/index.md).

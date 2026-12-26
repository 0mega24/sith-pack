---
navigation:
  title: "Little helpers"
  icon: torchmaster:megatorch
  parent: mods/group-comfort.md
  position: 20
item_ids:
  - torchmaster:megatorch
  - torchmaster:dreadlamp
  - elevatorid:elevator_white
  - itemcollectors:basic_collector
  - itemcollectors:advanced_collector
  - trashcans:item_trash_can
  - trashcans:ultimate_trash_can
  - entangled:block
  - simplemagnets:basicmagnet
  - chunkloaders:basic_chunk_loader
  - craftingstation:crafting_station
  - tiab:time_in_a_bottle
  - akashictome:tome
  - sleeping_bags:white_sleeping_bag
---

# Little helpers

<Row>
  <ItemImage id="torchmaster:megatorch" scale="2" />
  <ItemImage id="elevatorid:elevator_white" scale="2" />
  <ItemImage id="itemcollectors:basic_collector" scale="2" />
  <ItemImage id="trashcans:item_trash_can" scale="2" />
  <ItemImage id="chunkloaders:basic_chunk_loader" scale="2" />
  <ItemImage id="tiab:time_in_a_bottle" scale="2" />
</Row>

Many tiny mods, each with one good block. Look down the list and take what you miss.

| Block | What it does |
|---|---|
| <ItemLink id="torchmaster:megatorch" /> | no monsters appear in a large area around it |
| <ItemLink id="torchmaster:dreadlamp" /> | the same for bats, squid and animals |
| <ItemLink id="elevatorid:elevator_white" /> | stand on it, jump to go up, crouch to go down. Put a second one straight above |
| <ItemLink id="itemcollectors:basic_collector" /> | picks up items from the floor and puts them in the chest it stands on |
| <ItemLink id="trashcans:item_trash_can" /> | eats items. There is one for liquids and one for power |
| <ItemLink id="simplemagnets:basicmagnet" /> | pulls items to you |
| <ItemLink id="chunkloaders:basic_chunk_loader" /> | keeps the area awake when you are away |
| <ItemLink id="craftingstation:crafting_station" /> | a crafting table that keeps the items on it and sees the chest beside it |
| <ItemLink id="entangled:block" /> | copies a far chest: what you do here happens there |
| <ItemLink id="tiab:time_in_a_bottle" /> | collects time. Right-click a machine or plant and it runs faster |
| <ItemLink id="akashictome:tome" /> | puts all your guide books in one book |
| <ItemLink id="sleeping_bags:white_sleeping_bag" /> | sleep anywhere. Your bed at home stays your home |

## Start here
Make the elevator and the megatorch first. After that you have a safe house with two floors.

<Row>
  <Recipe id="kubejs:cross/elevator_white_1" />
  <Recipe id="torchmaster:megatorch" />
</Row>

<Recipe id="tiab:time_in_a_bottle" />

## The chunk loader
The world sleeps where nobody is. A farm far away stops when you leave. A chunk loader keeps it awake. Use a few, not fifty, because each one costs the server work.
You can also claim land on the big map and set it to stay loaded there.

## Only in this pack
<Row>
  <Recipe id="kubejs:cross/megatorch_1" />
  <Recipe id="kubejs:cross/basic_chunk_loader_1" />
</Row>

<Row>
  <Recipe id="kubejs:cross/basic_collector_1" />
  <Recipe id="kubejs:cross/crafting_station_1" />
</Row>

## Where it leads
Quest chapters **Beta** and **Upsilon**. The shop in the Market chapter sells some of these.

Next: [Cyclic](cyclic.md), [chargers and tesseracts](small-power.md), [screens and keys](screens-keys.md).

## Let it run by itself
Collector plus chest plus trash can is the end of nearly every farm. More ways: [automation](../auto/index.md).

---
navigation:
  title: "The Job: Farm and Pots"
  icon: botanypots:terracotta_hopper_botany_pot
  parent: auto/index.md
  position: 12
item_ids:
  - botanypots:terracotta_hopper_botany_pot
  - botanypots:terracotta_botany_pot
---

# The Job: Farm and Pots

A botany pot is a field with the size of one block. It needs soil, one seed, and nothing else: no water, no walking.

<GameScene fullWidth={true} zoom="7" interactive={true}>
  <ImportStructure src="../assets/pots1.snbt" />
  <BoxAnnotation color="#ffcc33" min="1 2 1" max="4 3 2">
    Three hopper pots: wheat, cane and pumpkin. Click a pot with soil, then with a seed.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 1" max="4 2 2">
    Hoppers below. The pot drops its harvest into them.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="0 1 1" max="1 2 2">
    One barrel for everything.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="25" />
</GameScene>

## Hoppers

1. Put a chest down, and a row of hoppers that ends in it.
2. Put a <ItemLink id="botanypots:terracotta_hopper_botany_pot" /> on each hopper. The plain pot does **not** drop its harvest, the hopper pot does.
3. Click with dirt, then with a seed. It grows again by itself.

In this pack the pot is made with inferium essence:

<Recipe id="kubejs:cross/terracotta_hopper_botany_pot_1" />

## Pipes

Leave out the hoppers. Run one pipe below all pots and set each end to pull. Good for ten pots or more.

## AE2 keeps a stock

Put an <ItemLink id="ae2:import_bus" /> below a pot, or a hopper line into an <ItemLink id="ae2:interface" />. Pots never stop, so give the network a limit: a partitioned cell, or a barrel with a storage bus.

## AE2 when asked

Plants do not grow faster because you ask. Let the pots fill the storage, and use orders for what comes after it: bread, paper, dye.

## A real field

![A field of essence](../assets/farm.png)

For big fields use the seeds of Mystical Agriculture: [the infusion altar](../build/infusion-altar.md). The farmland of a higher tier gives more.

## If the pot does nothing

* The seed does not like the soil. Cane wants sand, most other plants want dirt.
* The chest below is full. The pot waits.

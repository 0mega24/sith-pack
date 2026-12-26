---
navigation:
  title: "Logistics Networks"
  icon: logisticsnetworks:logistics_node
  parent: mods/group-storage.md
  position: 30
item_ids:
  - logisticsnetworks:logistics_node
  - logisticsnetworks:wrench
  - logisticsnetworks:iron_upgrade
  - logisticsnetworks:gold_upgrade
  - logisticsnetworks:diamond_upgrade
  - logisticsnetworks:netherite_upgrade
  - logisticsnetworks:dimensional_upgrade
  - logisticsnetworks:mekanism_chemical_upgrade
  - logisticsnetworks:ars_source_upgrade
---

# Logistics Networks

<Row>
  <ItemImage id="logisticsnetworks:logistics_node" scale="2" />
  <ItemImage id="logisticsnetworks:wrench" scale="2" />
  <ItemImage id="logisticsnetworks:iron_upgrade" scale="2" />
  <ItemImage id="logisticsnetworks:small_filter" scale="2" />
  <ItemImage id="logisticsnetworks:dimensional_upgrade" scale="2" />
</Row>

No pipes, no cable, no beam. You put a node on a chest and a node on a machine, give both the same network name, and items move. It carries items, liquids and power, and with an upgrade also gas and source.

## Start here
1. Make two <ItemLink id="logisticsnetworks:logistics_node" /> and one <ItemLink id="logisticsnetworks:wrench" />.
2. Click the chest with a node. Click the machine with the other node. A node sits **on** the block, it needs no space beside it.
3. Click the block with the wrench. Create a network and give it a name.
4. On the second block, choose the same network from the list.

<Row>
  <Recipe id="logisticsnetworks:logistics_node" />
  <Recipe id="logisticsnetworks:wrench" />
</Row>

## The node window
Each node has channels. Use channel 1 on both nodes.

- **Mode**: "Sender" on the chest, "Receiver" on the machine.
- **Type**: Item, Fluid or Energy.
- **Side**: the side of the block where it happens. This works like a pipe on that side: top of a furnace for ore, bottom for ingots.
- **Status**: Enabled. A new channel may be off.

For the way back use channel 2: "Sender" on the machine, "Receiver" on the chest.

## Faster and further
- An <ItemLink id="logisticsnetworks:iron_upgrade" /> in the node moves more at once. Gold, diamond and netherite move still more.
- To send to another dimension, **both** nodes need a <ItemLink id="logisticsnetworks:dimensional_upgrade" />.
- The wrench has a Copy/Paste mode. Set up one machine, then paste the settings on the next ten.
- A filter in the sender decides what may leave the chest.

## Only in this pack

A GregTech assembler makes two nodes from 2 iron ingots, 1 <ItemLink id="pipez:item_pipe" /> and 1 <ItemLink id="ae2:fluix_crystal" />. That is much cheaper than eyes of ender.

These two upgrades let a node carry Mekanism gas and Ars Nouveau source:

<Row>
  <Recipe id="kubejs:cross/mekanism_chemical_upgrade_1" />
  <Recipe id="kubejs:cross/ars_source_upgrade_1" />
</Row>

## If nothing moves
- Both nodes are "Receiver". One must send.
- The two nodes use different channel numbers, or different networks.
- The side is wrong. The machine does not give its result there.
- The redstone setting waits for a signal. Set it to "Always On".

## Where it leads
Quest chapter **Iota**, page "Pipes, Lasers, Nodes". Compare it with [pipes](../auto/pipes.md), [LaserIO](../auto/laserio.md) and [XNet](xnet.md) before you choose.

Next: [keep a stock with AE2](../auto/ae2-stock.md).

---
navigation:
  title: "XNet"
  icon: xnet:controller
  parent: mods/group-storage.md
  position: 40
item_ids:
  - xnet:controller
  - xnet:connector_blue
  - xnet:netcable_blue
  - xnet:router
  - xnet:wireless_router
  - xnet:antenna
---

# XNet

<Row>
  <ItemImage id="xnet:controller" scale="2" />
  <ItemImage id="xnet:netcable_blue" scale="2" />
  <ItemImage id="xnet:connector_blue" scale="2" />
  <ItemImage id="xnet:router" scale="2" />
  <ItemImage id="xnet:wireless_router" scale="2" />
  <ItemImage id="xnet:antenna" scale="2" />
</Row>

One thin cable carries items, liquids, power and redstone. One box decides what goes where. It looks hard for ten minutes and is then the tidiest way to run a room.

## Start here
1. Make one <ItemLink id="xnet:controller" />, some <ItemLink id="xnet:netcable_blue" />, and one connector for each chest or machine.
2. Place the controller and give it power.
3. Run the cable from the controller past your machines.
4. Put a <ItemLink id="xnet:connector_blue" /> **between the cable and the machine**. Give each one a name.

<Row>
  <Recipe id="xnet:controller" />
  <Recipe id="xnet:netcable_blue" />
</Row>

## The controller window
- **Left** is the list of your connected blocks.
- **Top** are eight numbers. Those are channels. Click 1, choose "Item", click Create.
- Click the crossing of channel 1 and your chest. Create it, choose **Ext** (take out).
- Click the crossing of channel 1 and your machine. Create it, choose **Ins** (put in).
- Switch the channel on. Items move.

All colors of cable are the same. A blue cable does not join a red one, so you can run two networks side by side.

## Only in this pack

<Recipe id="kubejs:cross/connector_blue_1" />

LaserIO connectors make four XNet connectors at once.

## Where it leads
Quest chapter **Iota**, page "Pipes, Lasers, Nodes". It is one of four ways to move things. Compare it with pipes, lasers and logistics nodes before you choose.

Next: [RFTools](rftools.md), [computers](computers.md).

## Let it run by itself
This **is** the automation. One controller can run a whole ore line. More ways: [automation](../auto/index.md).

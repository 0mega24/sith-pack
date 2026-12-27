---
navigation:
  title: "Your First Network"
  icon: ae2:drive
  parent: ae2/index.md
  position: 1
item_ids:
  - ae2:drive
  - ae2:energy_acceptor
  - ae2:crafting_terminal
  - ae2:terminal
  - ae2:item_storage_cell_1k
  - ae2:item_storage_cell_4k
  - ae2:item_storage_cell_64k
  - ae2:fluix_glass_cable
---

# Your First Network

Six blocks, and forty chests become one screen. Build this one first. Everything else in the mod is added to it later.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/firstme.snbt" />
  <BoxAnnotation color="#7fe07f" min="5 1 1" max="6 2 2">
    Power. Any FE source is good.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="4 1 1" max="5 2 2">
    The energy acceptor. It turns FE into the power of the network.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="3 1 1" max="4 3 2">
    Cable joins everything.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 2 0.8" max="4 3 1.8">
    The crafting terminal: your items, a search bar and a crafting grid.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="2 1 1" max="3 2 2">
    The drive. It holds the storage cells. This is where your things really are.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="25" />
</GameScene>

## Build it

1. Put an <ItemLink id="ae2:energy_acceptor" /> beside your power.
2. Put an <ItemLink id="ae2:drive" /> near it. Open it and put in at least one <ItemLink id="ae2:item_storage_cell_1k" />.
3. Join both with cable. Any color works, but two **different** colors do not join.
4. Put an <ItemLink id="ae2:crafting_terminal" /> on the cable.
5. Open the terminal. Shift-click your whole pocket into it.

## Two facts about cells

* A cell holds at most **63 different items**. A chest full of enchanted armor fills it at once. Keep single things in a chest.
* The items are in the cell, not in the drive. You can carry a cell to another drive with everything in it.

## You do not need a controller

[Channels](channels.md) are unlimited in this pack, so a network works without one. Many quests ask for it later. The <ItemLink id="ae2:controller" /> is made with an acolyte circuit and a GregTech hull:

<Recipe id="kubejs:cross/controller_2" />

## If the screen stays dark

* No power at the acceptor.
* The cable has a gap, or two colors.
* The drive has no cell in it.

<Row>
  <RecipeFor id="ae2:drive" />
  <RecipeFor id="ae2:energy_acceptor" />
  <RecipeFor id="ae2:crafting_terminal" />
</Row>

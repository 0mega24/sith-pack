---
navigation:
  title: "Level 3: Keep a Stock"
  icon: ae2:level_emitter
  parent: auto/index.md
  position: 4
item_ids:
  - ae2:export_bus
  - ae2:import_bus
  - ae2:level_emitter
---

# Level 3: Keep a Stock

Your [ME network](../ae2/first-network.md) already holds the ore. Now it feeds the machines, takes the results back, and stops when there is enough. You never touch it again.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/tier3.snbt" />
  <BoxAnnotation color="#ffcc33" min="8 3 3" max="9 4 4">
    Export bus, on the cable above the smelter. It pushes the item you put in its slot: raw iron.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="8 1 3" max="9 2 4">
    Import bus, on the cable below. It takes the ingots back into the network.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="7 2 3" max="8 3 4">
    Level emitter. It counts iron ingots and gives a redstone signal as long as there are fewer than 4,000.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="8 2 3" max="9 3 4">
    The smelter. Its redstone control is set to "High": it runs only with a signal.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="11 1 2" max="12 4 4">
    Controller and drives: the network itself.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="1 2 4" max="9 3 5">
    Power for the smelters.
  </BoxAnnotation>
  <LineAnnotation color="#54c483" from="2 2.5 4.5" to="8.5 2.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="2.5 2.5 4" to="2.5 2.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="5.5 2.5 4" to="5.5 2.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="8.5 2.5 4" to="8.5 2.5 4.5" thickness="0.16" />
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

1. Run a cable above the machine and one below it. Both belong to the same network.
2. Put an <ItemLink id="ae2:export_bus" /> on the upper cable, facing the machine. Click it and put raw iron in a slot.
3. Put an <ItemLink id="ae2:import_bus" /> on the lower cable, facing the machine. It needs no settings.
4. Put an <ItemLink id="ae2:level_emitter" /> on a cable beside the machine. Choose iron ingots, set 4,000, and choose the signal "when below".
5. Set the machine so that it needs a redstone signal.

## The smaller way: an interface

An <ItemLink id="ae2:interface" /> keeps items in its own slots. Set "64 coal" and it always holds 64 coal, taken from the network. Put a hopper or a pipe on it, and any old machine can use your network.

<RecipeFor id="ae2:interface" />

## If nothing moves

* The machine does not give on the bottom. A Mekanism machine needs its bottom set to output, see [Mekanism sides](../mek/sides.md).
* The bus is dark. It has no power, or its cable is not joined to the network.
* The level emitter works the wrong way round: the machine runs only when you have enough. Click the button with the two arrows.
* The bus is slow. Put an <ItemLink id="ae2:speed_card" /> in it.

Next: [make it when asked](ae2-order.md).

---
navigation:
  title: "The Job: Smelting"
  icon: minecraft:furnace
  parent: auto/index.md
  position: 10
item_ids:
  - minecraft:furnace
  - mekanism:energized_smelter
---

# The Job: Smelting

Raw ore in, ingots out, in four ways. Pick the one that fits what you have today.

## Hoppers

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/tier1.snbt" />
  <BoxAnnotation color="#ffcc33" min="9 4 3" max="12 5 4">
    Ore.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="9 3 4" max="12 4 5">
    Coal, in from the back.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="9 1 3" max="12 2 4">
    Ingots, out at the bottom.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

Three furnaces, three chests. All steps are on [the hopper page](hoppers.md). Use charcoal: wood is everywhere.

## Pipes

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/tier2.snbt" />
  <BoxAnnotation color="#ff88cc" min="10 3 3" max="11 4 4">
    This end pulls ore out of the barrel.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="9 1 3" max="10 2 4">
    Each lower end pulls ingots out of a smelter.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

Electric smelters need no coal, so there is one thing less to carry. Give the pipe an <ItemLink id="pipez:improved_upgrade" />, set it to "Round Robin", and all four work at once. Steps: [pipes](pipes.md).

## AE2 keeps a stock

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/tier3.snbt" />
  <BoxAnnotation color="#ffcc33" min="8 3 3" max="9 4 4">
    Raw iron out of the network.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="7 2 3" max="8 3 4">
    Stops at 4,000 ingots.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="8 1 3" max="9 2 4">
    Ingots back into the network.
  </BoxAnnotation>
  <LineAnnotation color="#54c483" from="2 2.5 4.5" to="8.5 2.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="2.5 2.5 4" to="2.5 2.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="5.5 2.5 4" to="5.5 2.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="8.5 2.5 4" to="8.5 2.5 4.5" thickness="0.16" />
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

Good for the metals you always need: iron, copper, tin and gold. Steps: [keep a stock](ae2-stock.md).

## AE2 makes it when asked

Good for things you need sometimes: glass, stone, bricks.

1. Put an <ItemLink id="ae2:pattern_provider" /> on top of an electric smelter.
2. Write a **processing** pattern: 1 sand in, 1 glass out.
3. Put an <ItemLink id="ae2:import_bus" /> on the side where the smelter gives its result.

A normal furnace also needs fuel from the side. Keep the electric smelter for this one.

## If the line stops

* Two kinds of ore in one furnace: the second waits until the output is empty. Filter the pipe, or use one machine for each ore.
* The chest at the end is full.

<RecipeFor id="mekanism:energized_smelter" />

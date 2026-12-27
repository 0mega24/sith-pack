---
navigation:
  title: "Level 1: Hoppers"
  icon: minecraft:hopper
  parent: auto/index.md
  position: 1
item_ids:
  - minecraft:hopper
---

# Level 1: Hoppers

A hopper pulls items from the block above it and pushes them into the block its spout points at. That is all it does, and it is enough for a surprising number of things.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/tier1.snbt" />
  <BoxAnnotation color="#ffcc33" min="9 4 3" max="12 5 4">
    Raw ore goes in these barrels.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="9 3 4" max="12 4 5">
    Coal. The hopper behind each furnace pushes it in from the side, so it lands in the fuel slot.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="9 2 3" max="12 3 4">
    Three furnaces. Top = things to cook, side = fuel, bottom = result.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="9 1 3" max="12 2 4">
    These hoppers pull the ingots out and pass them along to the barrel.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="1 3 5" max="6 5 6">
    An observer sees the cane grow and tells the piston to cut it.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 3" max="6 2 4">
    The cut cane falls in front and the hoppers carry it away.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

## Build a furnace that feeds itself

1. Put down a chest for the results.
2. Hold a hopper, **sneak** and click the chest. The spout must point at the chest.
3. Put the furnace on top of that hopper.
4. Put a second hopper on top of the furnace, spout down. A chest with ore goes above it.
5. Put a third hopper against the side of the furnace, spout into the furnace. A chest with coal goes above it.

## If nothing moves

* The spout points the wrong way. Break the hopper and place it again, and click on the block that must get the items.
* A redstone signal reaches the hopper. A hopper with power stands still. This is also how you switch one off.
* A hopper needs a chest above it or items that fall on it. It does not pull from the side.

<RecipeFor id="minecraft:hopper" />

Next: [pipes](pipes.md), when you have more than three machines.

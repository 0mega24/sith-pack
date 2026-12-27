---
navigation:
  title: "The Job: Potions"
  icon: minecraft:brewing_stand
  parent: auto/index.md
  position: 14
item_ids:
  - minecraft:brewing_stand
---

# The Job: Potions

A brewing stand is a machine with three doors. Top: the ingredient. Side: bottles and blaze powder. Bottom: the potions.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/brew.snbt" />
  <BoxAnnotation color="#ffcc33" min="2 5 1" max="3 6 2">
    The ingredient: nether wart first.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="1 4 1" max="2 5 2">
    Water bottles, in from the side.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 4 1" max="4 5 2">
    Blaze powder, also from the side. It is the fuel.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 3 1" max="3 4 2">
    The stand.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="2 2 1" max="3 3 2">
    The hopper below. A lever holds it back until the potions are ready.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="2 1 1" max="3 2 2">
    Finished potions.
  </BoxAnnotation>
  <IsometricCamera yaw="205" pitch="20" />
</GameScene>

## Hoppers

1. Chest, a hopper into the chest, then the brewing stand on top of the hopper.
2. One hopper above for the ingredient. One on each side: bottles and blaze powder.
3. Put a lever at the bottom hopper and switch it **on**. The hopper stops.
4. Put in bottles, then nether wart. When it is done, put in the next ingredient.
5. Switch the lever off. The potions fall into the chest.

## Why the lever?

A hopper does not know a finished potion from a bottle of water. Without the lever it takes the water away before the brewing starts.

## AE2 when asked

Put an <ItemLink id="ae2:pattern_provider" /> on the stand for each step, and one processing pattern for each: 3 water bottles and 1 nether wart in, 3 awkward potions out. The next pattern uses the awkward potion. Order the last one, and the network does all steps in order.

* Ingredients must go in at the top, and bottles at the side, but one provider touches only one side. The way around it is a tiny second network:
  1. Put the provider against an <ItemLink id="ae2:interface" /> that is **not** on your main network.
  2. On the cable of that interface, put two <ItemLink id="ae2:storage_bus" />: one on top of the stand, with the ingredients in its filter, and one on its side, with the bottles in its filter.
  3. An <ItemLink id="ae2:import_bus" /> of the main network takes the finished potions out. Filter it to the finished potion.
* Try it with one potion first.

## If it does not brew

* No blaze powder. The small bar at the left is empty.
* The bottles are glass bottles without water.

<RecipeFor id="minecraft:brewing_stand" />

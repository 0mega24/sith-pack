---
navigation:
  title: "Powah: Reactor"
  icon: powah:reactor_starter
  parent: build/index.md
  position: 21
item_ids:
  - powah:reactor_starter
  - powah:reactor_basic
  - powah:reactor_hardened
  - powah:reactor_blazing
  - powah:reactor_niotic
  - powah:reactor_spirited
  - powah:reactor_nitro
  - powah:uraninite
---

# Powah: Reactor

The easiest reactor of the whole pack. It builds itself, and it does not explode.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/preactor.snbt" />
  <BoxAnnotation color="#ff88cc" min="1 1 1" max="4 5 4">
    3 by 3 wide and 4 high: 36 reactor blocks.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

## Build it

1. Find a free place of 3 by 3, and 4 high.
2. Take all **36** reactor blocks in **one hand**.
3. Click the ground in the middle. The rest builds itself, block by block.

## Feed it

Click any block of it.

1. **Uraninite** is the fuel. It is an ore, and the [energizing orb](powah-orb.md) gets more out of it.
2. **Water** keeps it cold. Put in a bucket, or a pipe with water. Dry ice or snow helps more, but only when there is also water.
3. **Coal** makes the fuel last longer, and makes it hotter.
4. **Redstone** makes it faster, and also hotter.

A cold reactor gives more power. Start with fuel and water only, and look at the temperature before you add the rest.

## If it does not build or run

* You hold fewer than 36.
* A flower or a torch is in the way.
* It stops when it is full. Connect a cable, or a cell. It starts again by itself.

<RecipeFor id="powah:reactor_starter" />

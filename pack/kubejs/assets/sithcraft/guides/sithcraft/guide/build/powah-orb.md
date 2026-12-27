---
navigation:
  title: "Powah: Energizing Orb"
  icon: powah:energizing_orb
  parent: build/index.md
  position: 20
item_ids:
  - powah:energizing_orb
  - powah:energizing_rod_starter
  - powah:energizing_rod_basic
  - powah:wrench
---

# Powah: Energizing Orb

Items float in a glass ball, rods shoot lightning at them, and you get something better. It is as nice as it sounds.

<GameScene fullWidth={true} zoom="7" interactive={true}>
  <ImportStructure src="../assets/powah.snbt" />
  <BoxAnnotation color="#ff88cc" min="4 2 4" max="5 3 5">
    The orb. Click it with the items. It needs no cable.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="7 2 4" max="8 3 5">
    A rod. All power comes from the rods, so more rods are faster.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="7 1 4" max="8 2 5">
    An energy cell below the rod. A cable or any other power block also works.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="6 1 6" max="7 2 7">
    Solar panels, for a slow but free start.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="28" />
</GameScene>

## Build it

1. Put down the <ItemLink id="powah:energizing_orb" />.
2. Put an energy cell or a power cable within **4 blocks** of it.
3. Put a rod **on the power block**. The rod is the part that needs power, not the orb.
4. The orb and the rods find each other by themselves, up to 4 blocks apart.

## Use it

Click the orb with each item of the recipe. It starts at once. Click with an empty hand to take something out. The first thing most people make is <ItemLink id="powah:steel_energized" /> from iron and gold.

## If it does nothing

* The rod is more than 4 blocks away.
* The rod has no power. It must sit on the cell, with its foot on it.
* You moved the orb. Take the <ItemLink id="powah:wrench" />, set it to "Link", click the rod, then the orb.
* One wrong item is in the ball.

In this pack the orb does a lot of extra work:

<Row>
  <ItemImage id="powah:steel_energized" scale="2" />
  <ItemImage id="mekanism:alloy_infused" scale="2" />
</Row>

With redstone, in the metallurgic infuser: <ItemLink id="powah:steel_energized" /> gives <ItemLink id="mekanism:alloy_infused" />.
<Row>
  <ItemImage id="minecraft:netherite_scrap" scale="2" />
  <ItemImage id="minecraft:gold_ingot" scale="2" />
  <ItemImage id="evilcraft:dark_gem" scale="2" />
  <ItemImage id="minecraft:netherite_ingot" scale="2" />
</Row>

In the orb: <ItemLink id="minecraft:netherite_scrap" /> + <ItemLink id="minecraft:gold_ingot" /> + <ItemLink id="evilcraft:dark_gem" /> give <ItemLink id="minecraft:netherite_ingot" />.
<Row>
  <ItemImage id="minecraft:honeycomb_block" scale="2" />
  <ItemImage id="minecraft:glowstone" scale="2" />
  <ItemImage id="minecraft:honey_block" scale="2" />
</Row>

In the orb: <ItemLink id="minecraft:honeycomb_block" /> + <ItemLink id="minecraft:glowstone" /> give <ItemLink id="minecraft:honey_block" />.

<Row>
  <RecipeFor id="powah:energizing_orb" />
  <RecipeFor id="powah:energizing_rod_starter" />
</Row>

Next: [the reactor](powah-reactor.md).

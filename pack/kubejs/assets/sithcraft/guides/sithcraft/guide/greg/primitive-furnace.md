---
navigation:
  title: "Primitive Blast Furnace"
  icon: gtceu:primitive_blast_furnace
  parent: greg/index.md
  position: 2
item_ids:
  - gtceu:primitive_blast_furnace
  - gtceu:firebricks
---

# Primitive Blast Furnace

Your first steel comes from here. It is slow, it needs no power, and it does not care how long you are away.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/pbf.snbt" />
  <BoxAnnotation color="#ff88cc" min="2 2 1" max="3 3 2">
    The controller, second layer, in the middle of the front.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="1 1 1" max="4 2 4">
    The floor: 9 firebricks, all full.
  </BoxAnnotation>
  <BoxAnnotation color="#ff6655" min="2 2 2" max="3 5 3">
    Empty, all the way up. Do not close the top.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

## Build it

1. A floor of 3 by 3 <ItemLink id="gtceu:firebricks" />.
2. Three more layers on it, each a ring of 8 with an empty middle.
3. The <ItemLink id="gtceu:primitive_blast_furnace" /> takes the place of the front middle brick in the second layer.

It is 4 blocks tall, with a hole in the top like a chimney.

## Use it

Put in iron and a fuel: coal, charcoal or coke. Coke is the best. Steel comes out, and a little ash. Build two or three of them side by side: they may share a wall.

## If it does not form

* A block or a torch is in the chimney.
* You covered the top. Leave the hole open.
* One of the bricks is a normal brick. Look for the one with another color.
* Do not fall in while it works.

<Row>
  <RecipeFor id="gtceu:primitive_blast_furnace" />
  <RecipeFor id="gtceu:firebricks" />
</Row>

Next: [steam](boiler.md).

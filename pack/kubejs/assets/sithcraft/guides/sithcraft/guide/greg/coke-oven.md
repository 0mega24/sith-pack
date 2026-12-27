---
navigation:
  title: "Coke Oven"
  icon: gtceu:coke_oven
  parent: greg/index.md
  position: 1
item_ids:
  - gtceu:coke_oven
  - gtceu:coke_oven_bricks
  - gtceu:coke_oven_hatch
---

# Coke Oven

Turns logs into charcoal and coal into coke. You also get creosote, an oil that burns. It uses no power at all.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/coke.snbt" />
  <BoxAnnotation color="#ff88cc" min="2 2 1" max="3 3 2">
    The controller, in the middle of the front.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="1 1 2" max="2 4 4">
    Coke oven bricks everywhere else. The block in the very center stays empty.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="3 1 1" max="4 2 2">
    A hatch, if you like. It takes the place of a brick, and pipes and hoppers connect to it.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="22" />
</GameScene>

## Build it

1. Lay a square of 3 by 3 bricks on the floor.
2. Second layer: a ring of 8. The middle stays **empty**. The <ItemLink id="gtceu:coke_oven" /> goes in the center of the front.
3. Third layer: 3 by 3 bricks again.
4. Click the controller. It is formed when its screen shows the slots.

## Use it

Put in logs or coal and wait. Take the creosote out with a bucket or a pipe. When the oil tank is full, the oven stops.

## If it does not form

* There is a block in the middle. It must be air.
* These are <ItemLink id="gtceu:coke_oven_bricks" />, not normal bricks and not firebricks.
* The controller looks inward. Its front must face you.

<Row>
  <RecipeFor id="gtceu:coke_oven" />
  <RecipeFor id="gtceu:coke_oven_bricks" />
</Row>

Next: [your first steel](primitive-furnace.md).

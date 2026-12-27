---
navigation:
  title: "The Job: Mob Drops"
  icon: mob_grinding_utils:saw
  parent: auto/index.md
  position: 13
item_ids:
  - mob_grinding_utils:saw
  - mob_grinding_utils:fan
  - mob_grinding_utils:absorption_hopper
---

# The Job: Mob Drops

A dark room where monsters appear, a wind that pushes them, and a wall that hits back. You wait next door with a drink.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/mobs.snbt" />
  <BoxAnnotation color="#ffffff" min="1 2 1" max="2 4 4">
    Mob fans. They blow everything toward the other wall.
  </BoxAnnotation>
  <BoxAnnotation color="#ff6655" min="7 2 1" max="8 3 4">
    Mob mashers. They hit whatever touches them.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="8 2 1" max="9 3 4">
    A redstone signal. Fans and mashers do nothing without one.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="6 1 2" max="7 2 3">
    The absorption hopper in the floor. It picks up drops and experience around it.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="6 0 2" max="7 1 3">
    A chest below it.
  </BoxAnnotation>
  <IsometricCamera yaw="180" pitch="35" />
</GameScene>

## Hoppers

1. Build a closed room, 9 by 9 is fine, 4 high. No light at all.
2. Put the <ItemLink id="mob_grinding_utils:fan" /> on one wall and the <ItemLink id="mob_grinding_utils:saw" /> on the wall across.
3. Give both a redstone signal: a redstone block behind them is enough. A lever is better, because you can stop it.
4. Put the <ItemLink id="mob_grinding_utils:absorption_hopper" /> in the floor in front of the mashers, with a chest below.

## Pipes

One pipe under the hopper to a larger chest. A filter that throws away bows and armor keeps it tidy.

## AE2

Put a storage bus on the chest, or an import bus. Broken swords do not stack, so each of them takes a type in a storage cell. Do not let them in.

## No monsters at all

<ItemLink id="hostilenetworks:sim_chamber" /> makes the drops from a data model and power. No room, no noise, no teeth.

## If nobody comes

* There is light somewhere. Look for a torch, a window or lava.
* You stand too near. Monsters do not appear close to you. They also do not appear when you are very far away.
* The floor is slabs or glass. Use full blocks.
* The game is on Peaceful.

<Row>
  <RecipeFor id="mob_grinding_utils:saw" />
  <RecipeFor id="mob_grinding_utils:fan" />
  <RecipeFor id="mob_grinding_utils:absorption_hopper" />
</Row>

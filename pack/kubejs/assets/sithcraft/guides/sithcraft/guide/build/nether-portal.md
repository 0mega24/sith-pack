---
navigation:
  title: "Nether Portal"
  icon: minecraft:obsidian
  parent: build/index.md
  position: 14
item_ids:
  - minecraft:obsidian
  - minecraft:flint_and_steel
---

# Nether Portal

A door to a hot and rude place. You need 10 obsidian and a lighter.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/nether.snbt" />
  <BoxAnnotation color="#ffffff" min="4 1 4" max="9 7 5">
    The frame. This one is a little larger than it must be.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="5 2 4" max="8 6 5">
    The inside: at least 2 wide and 3 high. Light any block in here.
  </BoxAnnotation>
  <LineAnnotation color="#6a1fc4" from="5.0625 2.062 4.5" to="7.938 2.062 4.5" thickness="0.125" />
  <LineAnnotation color="#8438dc" from="5.0625 2.188 4.5" to="7.938 2.188 4.5" thickness="0.125" />
  <LineAnnotation color="#7a2ad0" from="5.0625 2.312 4.5" to="7.938 2.312 4.5" thickness="0.125" />
  <LineAnnotation color="#8f45e6" from="5.0625 2.438 4.5" to="7.938 2.438 4.5" thickness="0.125" />
  <LineAnnotation color="#6a1fc4" from="5.0625 2.562 4.5" to="7.938 2.562 4.5" thickness="0.125" />
  <LineAnnotation color="#8438dc" from="5.0625 2.688 4.5" to="7.938 2.688 4.5" thickness="0.125" />
  <LineAnnotation color="#5d18b0" from="5.0625 2.812 4.5" to="7.938 2.812 4.5" thickness="0.125" />
  <LineAnnotation color="#8f45e6" from="5.0625 2.938 4.5" to="7.938 2.938 4.5" thickness="0.125" />
  <LineAnnotation color="#6a1fc4" from="5.0625 3.062 4.5" to="7.938 3.062 4.5" thickness="0.125" />
  <LineAnnotation color="#9a55ee" from="5.0625 3.188 4.5" to="7.938 3.188 4.5" thickness="0.125" />
  <LineAnnotation color="#5d18b0" from="5.0625 3.312 4.5" to="7.938 3.312 4.5" thickness="0.125" />
  <LineAnnotation color="#8f45e6" from="5.0625 3.438 4.5" to="7.938 3.438 4.5" thickness="0.125" />
  <LineAnnotation color="#7c2fd8" from="5.0625 3.562 4.5" to="7.938 3.562 4.5" thickness="0.125" />
  <LineAnnotation color="#9a55ee" from="5.0625 3.688 4.5" to="7.938 3.688 4.5" thickness="0.125" />
  <LineAnnotation color="#5d18b0" from="5.0625 3.812 4.5" to="7.938 3.812 4.5" thickness="0.125" />
  <LineAnnotation color="#7a2ad0" from="5.0625 3.938 4.5" to="7.938 3.938 4.5" thickness="0.125" />
  <LineAnnotation color="#7c2fd8" from="5.0625 4.062 4.5" to="7.938 4.062 4.5" thickness="0.125" />
  <LineAnnotation color="#9a55ee" from="5.0625 4.188 4.5" to="7.938 4.188 4.5" thickness="0.125" />
  <LineAnnotation color="#8438dc" from="5.0625 4.312 4.5" to="7.938 4.312 4.5" thickness="0.125" />
  <LineAnnotation color="#7a2ad0" from="5.0625 4.438 4.5" to="7.938 4.438 4.5" thickness="0.125" />
  <LineAnnotation color="#7c2fd8" from="5.0625 4.562 4.5" to="7.938 4.562 4.5" thickness="0.125" />
  <LineAnnotation color="#6a1fc4" from="5.0625 4.688 4.5" to="7.938 4.688 4.5" thickness="0.125" />
  <LineAnnotation color="#8438dc" from="5.0625 4.812 4.5" to="7.938 4.812 4.5" thickness="0.125" />
  <LineAnnotation color="#7a2ad0" from="5.0625 4.938 4.5" to="7.938 4.938 4.5" thickness="0.125" />
  <LineAnnotation color="#8f45e6" from="5.0625 5.062 4.5" to="7.938 5.062 4.5" thickness="0.125" />
  <LineAnnotation color="#6a1fc4" from="5.0625 5.188 4.5" to="7.938 5.188 4.5" thickness="0.125" />
  <LineAnnotation color="#8438dc" from="5.0625 5.312 4.5" to="7.938 5.312 4.5" thickness="0.125" />
  <LineAnnotation color="#5d18b0" from="5.0625 5.438 4.5" to="7.938 5.438 4.5" thickness="0.125" />
  <LineAnnotation color="#8f45e6" from="5.0625 5.562 4.5" to="7.938 5.562 4.5" thickness="0.125" />
  <LineAnnotation color="#6a1fc4" from="5.0625 5.688 4.5" to="7.938 5.688 4.5" thickness="0.125" />
  <LineAnnotation color="#9a55ee" from="5.0625 5.812 4.5" to="7.938 5.812 4.5" thickness="0.125" />
  <LineAnnotation color="#5d18b0" from="5.0625 5.938 4.5" to="7.938 5.938 4.5" thickness="0.125" />
  <IsometricCamera yaw="205" pitch="12" />
</GameScene>

## Build it

1. Bottom: 2 obsidian in the floor.
2. Two sides: 3 obsidian each.
3. Top: 2 obsidian. The corners can be any block, or nothing. So 10 are enough.
4. Click the inside with a <ItemLink id="minecraft:flint_and_steel" />.

## No diamond pickaxe?

Obsidian appears where water runs over lava that stands still. Put a dirt mold beside a lava lake, fill it with lava from a bucket, and pour water over it. Take the water away again, and the block is already in its place.

## Before you step in

* Wear one piece of **gold**. Then piglins only look at you.
* Take a <ItemLink id="minecraft:shield" />, food, 20 blocks of cobblestone, and the lighter. A ghast can blow the portal out.
* Write down the coordinates of the portal on the other side. Build a small wall around it.
* A bed explodes there. Do not try to sleep.

One step in the Nether is eight steps at home. Two portals and a tunnel make a very fast road.

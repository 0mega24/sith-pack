---
navigation:
  title: "Drawers, barrels and chests"
  icon: storagedrawers:controller
  parent: mods/group-storage.md
  position: 20
item_ids:
  - storagedrawers:controller
  - storagedrawers:upgrade_template
  - storagedrawers:oak_full_drawers_1
  - sophisticatedstorage:controller
  - sophisticatedstorage:barrel
  - ironchest:iron_chest
  - iron_ender_chests:iron_ender_chest
  - packingtape:tape
---

# Drawers, barrels and chests

<Row>
  <ItemImage id="storagedrawers:oak_full_drawers_1" scale="2" />
  <ItemImage id="storagedrawers:controller" scale="2" />
  <ItemImage id="sophisticatedstorage:controller" scale="2" />
  <ItemImage id="ironchest:iron_chest" scale="2" />
  <ItemImage id="iron_ender_chests:iron_ender_chest" scale="2" />
  <ItemImage id="packingtape:tape" scale="2" />
</Row>

Five mods for boxes. They all work with pipes, and you need only two of them.

| You have | Use |
|---|---|
| a lot of one thing | **Storage Drawers**: one item each, with a picture on the front |
| a bit of everything | **Sophisticated Storage** or **Iron Chests**: bigger chests |
| one chest in two places | **Iron Ender Chests** |
| to move a full chest | <ItemLink id="packingtape:tape" />: tape it, pick it up, put it down, open it |

## Start here
1. Make four <ItemLink id="storagedrawers:oak_full_drawers_1" />. Right-click with cobblestone to put it in. Click twice fast to put in all you carry.
2. Left-click takes one out. Sneak and left-click takes a full stack.
3. Make an <ItemLink id="storagedrawers:upgrade_template" /> and one storage upgrade. A drawer then holds many more.
4. Place a <ItemLink id="storagedrawers:controller" /> that **touches** the drawers. Click the controller to sort everything you carry into the right drawer.

<Row>
  <Recipe id="storagedrawers:oak_full_drawers_1" />
  <Recipe id="storagedrawers:controller" />
</Row>

## The mistake
Drawers and controller must touch each other in one group. A gap of one block breaks the chain. For the corner of a room, use trim blocks as a bridge.
Take the content out before you put a smaller upgrade in.

## Only in this pack
<Row>
  <Recipe id="kubejs:cross/controller_1" />
  <Recipe id="kubejs:cross/iron_chest_1" />
</Row>

<Row>
  <Recipe id="kubejs:cross/iron_ender_chest_1" />
  <Recipe id="kubejs:cross/tape_1" />
</Row>

## Where it leads
Quest chapter **Beta**, page "Boxes and Drawers". The <ItemLink id="kubejs:front_door_key" /> is a gold ingot, a tripwire hook and an oak door. The far end is the <ItemLink id="kubejs:hoarding_license" />.

Next: [backpacks](backpacks.md), [matter press](sith-companion.md) for the millionth cobblestone, and an AE2 network when this wall is full.

## Let it run by itself
One pipe into the controller sorts for the whole wall. Later, one ME storage bus on the controller shows all drawers on your terminal. More ways: [automation](../auto/index.md).

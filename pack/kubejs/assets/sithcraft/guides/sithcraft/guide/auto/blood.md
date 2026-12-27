---
navigation:
  title: "The Job: Blood Altar"
  icon: bloodmagic:blankslate
  parent: auto/index.md
  position: 15
item_ids:
  - bloodmagic:blankslate
---

# The Job: Blood Altar

Slates, without you standing there. The altar makes it a little hard: it will take anything, and it gives back anything.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/bloodauto.snbt" />
  <BoxAnnotation color="#ffcc33" min="2 2 1" max="3 3 2">
    Export bus: stone goes in from above.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="3 1 1" max="4 2 2">
    Import bus, with a **filter**: only blank slates go out.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 1 1" max="3 2 2">
    The altar. It holds one kind of item at a time.
  </BoxAnnotation>
  <IsometricCamera yaw="205" pitch="25" />
</GameScene>

## The one rule

The altar has one slot. Whatever is in it is the input **and** the output. So the thing that takes items out needs a filter for the finished item. Without it, your stone goes in and out all day.

## Hoppers

A hopper above puts items in. It does not stop at one: a whole stack goes in, and the altar then needs blood for all of them. Put in one item at a time by hand, or use a pipe.

## Pipes

1. A pipe that pulls stone from a chest into the altar, slow, without upgrades.
2. A second pipe that pulls out of the altar, with a whitelist filter: <ItemLink id="bloodmagic:blankslate" />. A Pipez pipe needs an Advanced Upgrade or better before it can filter.

## AE2 keeps a stock

As in the model. Add a level emitter to stop at 64 slates.

## AE2 when asked

A pattern provider on the altar and a processing pattern: 1 stone in, 1 blank slate out. Set the provider to **blocking mode**, so it sends the next order only when the altar is empty.

## Where the blood comes from

Not from you, please. See [the Blood Altar](../build/blood-altar.md): the Well of Suffering ritual, or a mob room beside it.

In this pack a slate also starts from deepslate:

<Row>
  <ItemImage id="minecraft:cobbled_deepslate_slab" scale="2" />
  <ItemImage id="bloodmagic:blankslate" scale="2" />
</Row>

In the altar: <ItemLink id="minecraft:cobbled_deepslate_slab" /> gives <ItemLink id="bloodmagic:blankslate" />.

---
navigation:
  title: "Draconic: Fusion Crafting"
  icon: draconicevolution:crafting_core
  parent: build/index.md
  position: 22
item_ids:
  - draconicevolution:crafting_core
  - draconicevolution:basic_crafting_injector
  - draconicevolution:wyvern_crafting_injector
  - draconicevolution:awakened_crafting_injector
  - draconicevolution:chaotic_crafting_injector
---

# Draconic: Fusion Crafting

One item in the middle, many items around it, and a very large bill for power. The best things of this pack are made here.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/draco.snbt" />
  <BoxAnnotation color="#ff88cc" min="6 2 6" max="7 3 7">
    The core. The main item goes in here. Click it to start.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="2 1 5" max="3 4 8">
    Injectors. Each one holds one item and one part of the power. They look at the core.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="10 1 5" max="11 4 8">
    Injectors on the other side.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

## Build it

1. Put the <ItemLink id="draconicevolution:crafting_core" /> down with free space around it.
2. Put <ItemLink id="draconicevolution:basic_crafting_injector" /> at least three blocks away (two blocks of air between), and at most 16. Their front must point **at the core**, in a straight line, or a little beside it as in the model.
3. Connect power to **every** injector. Any side will do.
4. You need as many injectors as the recipe has items around it. Eight are enough for most, the largest recipes want twelve.

## Use it

1. Main item in the core, the others in the injectors: click them.
2. Open the core. It shows the recipe, the power it wants, and a "Craft" button.
3. The injectors charge. This can take a while. Then: lightning.

## The messages

* **One or more injectors are too close**: move them away from the core.
* **Injector tier too low**: the recipe asks for wyvern, draconic or chaotic injectors.
* **Not enough injectors**: add more of the same tier.
* Nothing at all: an injector looks the wrong way, or a solid block stands between it and the core. Glass is fine.

In this pack the [lord circuit](../goal.md) and awakened draconium are made here, and later every creative block.

<Row>
  <RecipeFor id="draconicevolution:crafting_core" />
  <RecipeFor id="draconicevolution:basic_crafting_injector" />
</Row>

---
navigation:
  title: "Botania: Portal to Alfheim"
  icon: botania:alfheim_portal
  parent: build/index.md
  position: 4
item_ids:
  - botania:alfheim_portal
  - botania:natura_pylon
---

# Botania: Portal to Alfheim

A door to the elves. You cannot go through, but your things can. Throw something in, and they send something better back.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/portal.snbt" />
  <BoxAnnotation color="#ff88cc" min="4 1 3" max="5 2 4">
    The gateway core, in the middle of the bottom.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="2 3 3" max="3 4 4">
    Glimmering livingwood: one in the middle of each side, and one in the middle of the top.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="6 3 3" max="7 4 4">
    Glimmering livingwood.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="4 5 3" max="5 6 4">
    Glimmering livingwood.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 2 3" max="3 3 4">
    Normal livingwood: all other 8 blocks of the frame.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 1" max="2 3 2">
    A mana pool with a natura pylon on it. You need at least two of these.
  </BoxAnnotation>
  <IsometricCamera yaw="205" pitch="12" />
</GameScene>

## Build it

1. Bottom: livingwood, the <ItemLink id="botania:alfheim_portal" />, livingwood.
2. Two sides, one step out and one up: livingwood, <ItemLink id="botania:glimmering_livingwood_log" />, livingwood.
3. Top: livingwood, glimmering livingwood, livingwood. The four corners stay empty.
4. Put two mana pools near it, and a <ItemLink id="botania:natura_pylon" /> **directly on top** of each. Keep them within 5 blocks of the core.
5. Let the pools fill. Opening the door costs 200,000 mana, and each item you trade 500.
6. Click the core with the <ItemLink id="botania:twig_wand" />.

## Trade

Throw in the items one kind after the other. The new item flies out at you.

* Manasteel becomes elementium, a mana diamond becomes dragonstone, livingwood becomes dreamwood.
* Throw in your Lexica Botania once. It comes back with new chapters.

In this pack the elves also take slates:

<Row>
  <ItemImage id="bloodmagic:reinforcedslate" scale="2" />
  <ItemImage id="minecraft:quartz_block" scale="2" />
  <ItemImage id="botania:elf_quartz" scale="2" />
</Row>

Thrown in the portal: <ItemLink id="bloodmagic:reinforcedslate" /> + 4x <ItemLink id="minecraft:quartz_block" /> give 5x <ItemLink id="botania:elf_quartz" />.

## If it does not open

* The pools are not full enough. With two pools, each needs 100,000 mana. This is nearly always the reason.
* The pylon stands beside the pool. It must be above it.
* These are mana pylons (blue). You need natura pylons (green).
* If one pool runs empty, the door closes. Keep the spreaders running.

<Row>
  <RecipeFor id="botania:alfheim_portal" />
  <RecipeFor id="botania:natura_pylon" />
</Row>

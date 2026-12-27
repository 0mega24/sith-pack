---
navigation:
  title: "Botania: First Mana"
  icon: botania:mana_pool
  parent: build/index.md
  position: 1
item_ids:
  - botania:mana_pool
  - botania:mana_spreader
  - botania:endoflame
  - botania:pure_daisy
  - botania:apothecary_default
  - botania:twig_wand
---

# Botania: First Mana

Flowers make mana, a spreader shoots it, a pool keeps it. Three blocks, and you have a magic battery.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/mana.snbt" />
  <BoxAnnotation color="#ffcc33" min="1 1 1" max="2 2 4">
    Endoflames. Throw coal on the grass beside them and they make mana.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="1 1 2" max="2 2 3">
    The mana spreader. The flowers fill it, and it shoots at the pool.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="6 1 2" max="7 2 3">
    The mana pool. Items thrown in here become magic items.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="3 1 4" max="4 2 5">
    The pure daisy. It turns wood and stone beside it into livingwood and livingrock.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="6 1 4" max="7 2 5">
    The petal apothecary: a bowl of water where flowers are made.
  </BoxAnnotation>
  <LineAnnotation color="#66ccff" from="2 1.5 2.5" to="6 1.5 2.5" thickness="0.12" />
  <IsometricCamera yaw="215" pitch="28" />
</GameScene>

## The daisy comes first

1. Make a petal apothecary and fill it with a bucket of water.
2. Throw in 4 white petals, then any seed. You get a <ItemLink id="botania:pure_daisy" />.
3. Plant it. Put logs and stone in the 8 places around it. Wait a minute: they change.

## Then the mana

1. Make a <ItemLink id="botania:mana_spreader" />, a <ItemLink id="botania:mana_pool" /> and a few <ItemLink id="botania:endoflame" />.
2. Place the flowers **within a few blocks** of the spreader. They connect by themselves.
3. Aim the spreader: take the <ItemLink id="botania:twig_wand" /> in bind mode, sneak and click the spreader, then sneak and click the pool.
4. Drop coal beside the flowers. One piece at a time is enough: each flower takes one.

Hold the wand and look at the pool to see how full it is.

## If the pool stays empty

* The spreader looks past the pool. Hold the wand: a beam shows where it goes.
* The coal lies too far from the flower.
* A block is in the way of the shot.

In this pack a pool also makes manasteel from steel, warp dust from quartz, and fluix pearls from fluix:

<Row>
  <ItemImage id="gtceu:steel_ingot" scale="2" />
  <ItemImage id="botania:manasteel_ingot" scale="2" />
</Row>

Thrown in a mana pool: <ItemLink id="gtceu:steel_ingot" /> gives <ItemLink id="botania:manasteel_ingot" />.
<Row>
  <ItemImage id="ae2:fluix_crystal" scale="2" />
  <ItemImage id="ae2:fluix_pearl" scale="2" />
</Row>

Thrown in a mana pool: <ItemLink id="ae2:fluix_crystal" /> gives <ItemLink id="ae2:fluix_pearl" />.

<Row>
  <RecipeFor id="botania:mana_spreader" />
  <RecipeFor id="botania:mana_pool" />
</Row>

Next: [the runic altar](runic-altar.md).

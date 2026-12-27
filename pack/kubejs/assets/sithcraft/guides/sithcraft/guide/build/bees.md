---
navigation:
  title: "Productive Bees"
  icon: productivebees:advanced_oak_beehive
  parent: build/index.md
  position: 30
item_ids:
  - productivebees:advanced_oak_beehive
  - productivebees:centrifuge
  - productivebees:honey_treat
  - productivebees:bee_cage
---

# Productive Bees

Bees that make iron, diamonds or worse. They want a hive, a flower they like, and patience.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/apiary.snbt" />
  <BoxAnnotation color="#ffcc33" min="10 1 6" max="11 4 7">
    An advanced hive. Three bees live in it, five when an expansion box sits on it.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="8 1 5" max="10 2 8">
    Flowers. Every kind of bee wants its own flower or block near the hive.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="6 2 6" max="7 3 7">
    The centrifuge. It turns combs into the real thing.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="32" />
</GameScene>

## Start

1. Find a normal bee nest. Take honeycomb with shears and honey with bottles. Put a campfire under the nest first, then nobody is angry.
2. Make a <ItemLink id="productivebees:bee_cage" />. Click a bee with it to catch it, click the ground to let it go.
3. Make an <ItemLink id="productivebees:advanced_oak_beehive" />, any wood works.
4. Let two bees out beside it, and plant their flower.

## The first metal

* Give two bees their food, and you get a small one. Some pairs make a new kind.
* Other kinds come from a gift: TNT for a normal bee makes a CreeBee.
* Search a bee in EMI. R shows its parents, U shows the flower or block that it wants.

## From comb to metal

1. Open the hive and take the combs.
2. Put them in the <ItemLink id="productivebees:centrifuge" />. You get the metal and honey.
3. The <ItemLink id="productivebees:powered_centrifuge" /> does it faster, with power.

## If no combs come

* The flower is wrong. An iron bee does not want a daisy, it wants what EMI shows.
* It is night or it rains. Most bees stay in.
* The hive is full.

To let it run alone: a pipe that pulls below each hive, into the centrifuge. See [pipes](../auto/pipes.md).

<Row>
  <RecipeFor id="productivebees:advanced_oak_beehive" />
  <RecipeFor id="productivebees:centrifuge" />
</Row>

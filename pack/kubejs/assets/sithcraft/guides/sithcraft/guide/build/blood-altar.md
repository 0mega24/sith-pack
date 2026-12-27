---
navigation:
  title: "Blood Altar"
  icon: bloodmagic:altar
  parent: build/index.md
  position: 10
item_ids:
  - bloodmagic:altar
  - bloodmagic:blankrune
  - bloodmagic:sacrificialdagger
  - bloodmagic:weakbloodorb
  - bloodmagic:divinationsigil
---

# Blood Altar

A bowl that turns blood into power. One block is enough to begin. Rings of runes around it make it stronger.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/blood.snbt" />
  <BoxAnnotation color="#ff88cc" min="6 2 6" max="7 3 7">
    The altar.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="5 1 5" max="8 2 8">
    Tier 2: a ring of 8 runes, one block below the altar.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="4 0 3" max="9 1 4">
    Tier 3: five runes on each of the four sides, one block lower and further out.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="3 1 3" max="4 3 4">
    Tier 3: a pillar of two blocks at each corner. Any full block works.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 3 3" max="4 4 4">
    Tier 3: glowstone on each pillar.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="32" />
</GameScene>

## Tier 1

1. Put the altar down. That is the whole structure.
2. Make a <ItemLink id="bloodmagic:sacrificialdagger" />. Stand beside the altar, hold the knife, and right-click into the **air**. One heart of yours is 200 LP.
3. Put in one stone. It becomes a <ItemLink id="bloodmagic:blankslate" />.

Eat well. Do not do this on your last hearts: the knife does not ask.

## Tier 2

8 runes, directly around the block below the altar. <ItemLink id="bloodmagic:blankrune" /> is enough. A better rune in the same place does the same and gives a bonus.

* <ItemLink id="bloodmagic:speedrune" />: 20 percent faster, each
* <ItemLink id="bloodmagic:altarcapacityrune" />: holds more
* <ItemLink id="bloodmagic:sacrificerune" />: more blood from monsters

## Tier 3

1. One layer lower: a line of 5 runes on each side, three blocks away from the center. The corners stay free.
2. On each corner a pillar of 2 blocks, and <ItemLink id="minecraft:glowstone" /> on top.

Click the altar with the <ItemLink id="bloodmagic:divinationsigil" />. It tells you the tier. If it did not go up, a block is in the wrong place.

## Tier 4

1. One layer lower again, three below the altar: a line of 7 runes on each side, five blocks away from the center. That is 28 runes.
2. On each corner a pillar of 4 blocks, starting one block above the ring. On top a <ItemLink id="bloodmagic:largebloodstonebrick" />: it ends two blocks higher than the altar.

## Tier 5

1. One more layer down, four below the altar: 13 runes on each side, eight blocks away from the center. That is 52 runes.
2. A <ItemLink id="minecraft:beacon" /> on each corner, at the same height as the runes. No pillars.

## If a craft stops

* Not enough blood. The item then loses its progress. Fill the altar first, then put the item in.
* The item needs a higher tier. EMI shows the tier in the recipe.
* You put in a stack. It crafts all of them at once and wants blood for all.

In this pack the altar also makes experience bottles from books, and joins soulium:

<Row>
  <ItemImage id="minecraft:book" scale="2" />
  <ItemImage id="minecraft:experience_bottle" scale="2" />
</Row>

In the altar: <ItemLink id="minecraft:book" /> gives <ItemLink id="minecraft:experience_bottle" />.
<Row>
  <ItemImage id="mysticalagriculture:soulium_dust" scale="2" />
  <ItemImage id="mysticalagriculture:soulium_ingot" scale="2" />
</Row>

In the altar: <ItemLink id="mysticalagriculture:soulium_dust" /> gives <ItemLink id="mysticalagriculture:soulium_ingot" />.

<Row>
  <RecipeFor id="bloodmagic:altar" />
  <RecipeFor id="bloodmagic:sacrificialdagger" />
</Row>

To let it run alone: [the job page](../auto/blood.md).

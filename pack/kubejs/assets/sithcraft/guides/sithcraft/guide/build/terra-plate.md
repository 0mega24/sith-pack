---
navigation:
  title: "Botania: Terrestrial Plate"
  icon: botania:terra_plate
  parent: build/index.md
  position: 3
item_ids:
  - botania:terra_plate
  - botania:terrasteel_ingot
---

# Botania: Terrestrial Plate

Terrasteel is 500,000 mana pressed into one ingot. The plate only works on a floor with the right pattern.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/terra.snbt" />
  <BoxAnnotation color="#ff88cc" min="3 2 3" max="4 3 4">
    The plate, in the middle, on top of the pattern.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 1 2" max="5 2 5">
    The pattern: livingrock in the corners and in the center, lapis blocks between them.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="0 1 3" max="1 2 4">
    Mana pools near it.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 2 0" max="4 3 1">
    A spreader aimed at the plate.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="35" />
</GameScene>

## Build it

1. Lay 3 by 3 on the floor like a chessboard: 5 <ItemLink id="botania:livingrock" /> in the corners and the center, 4 <ItemLink id="minecraft:lapis_block" /> on the sides.
2. Put the <ItemLink id="botania:terra_plate" /> on the block in the center.
3. Bring mana. A spreader works, but it is slow. Better: one <ItemLink id="botania:spark" /> on each pool, and one spark on the plate.
4. Throw these on the plate, all three, one of each: <ItemLink id="botania:manasteel_ingot" />, <ItemLink id="botania:mana_diamond" />, <ItemLink id="botania:mana_pearl" />.
5. Wait. Do not pick anything up.

## If it does not work

* Lapis in the corners. It must be on the sides.
* You picked up an item while it worked. All mana that was in the plate is gone. Sorry.
* A magnet in your pocket took the items. Switch it off, or stand far away.

In this pack the energizing orb makes it too, with a lot of power instead of mana:

<Row>
  <ItemImage id="botania:manasteel_ingot" scale="2" />
  <ItemImage id="botania:mana_pearl" scale="2" />
  <ItemImage id="botania:mana_diamond" scale="2" />
  <ItemImage id="botania:terrasteel_ingot" scale="2" />
</Row>

In the energizing orb: <ItemLink id="botania:manasteel_ingot" /> + <ItemLink id="botania:mana_pearl" /> + <ItemLink id="botania:mana_diamond" /> give <ItemLink id="botania:terrasteel_ingot" />.

<RecipeFor id="botania:terra_plate" />

Next: [the portal](elven-portal.md).

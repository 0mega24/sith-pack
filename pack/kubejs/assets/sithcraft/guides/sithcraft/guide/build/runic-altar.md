---
navigation:
  title: "Botania: Runic Altar"
  icon: botania:runic_altar
  parent: build/index.md
  position: 2
item_ids:
  - botania:runic_altar
  - botania:rune_mana
---

# Botania: Runic Altar

Runes are the parts of all better Botania things, and of the first circuit of this pack. The altar needs mana, some items, and one last stone.

<GameScene fullWidth={true} zoom="3" interactive={true}>
  <ImportStructure src="../assets/altar.snbt" />
  <BoxAnnotation color="#ff88cc" min="7 1 7" max="8 2 8">
    The altar. It needs no special floor.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="7 1 3" max="8 2 4">
    A mana pool. One is enough, four look better.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="7 1 4" max="8 2 5">
    A spreader takes mana from the pool behind it and shoots it at the altar.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="11 1 11" max="12 4 12">
    A pylon. Only for looks, here.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="32" />
</GameScene>

## Make a rune

1. Put a <ItemLink id="botania:mana_spreader" /> **between** a pool and the altar: it touches the pool and points at the altar.
2. Click the altar with each item of the recipe. They float above it.
3. The mana comes in. A circle on the screen shows how much is still missing.
4. When it is full, click with one <ItemLink id="botania:livingrock" /> so that it lies on the altar.
5. Click the altar with the <ItemLink id="botania:twig_wand" />. The rune pops out.

The first rune most people make is the <ItemLink id="botania:rune_mana" />.

## If it does not work

* You forgot the livingrock. Everybody forgets the livingrock.
* The spreader does not touch the pool, so it has nothing to shoot.
* An extra item lies on the altar. Right-click the altar with an empty hand to take it back.

In this pack some runes also come from other mods:

<Row>
  <ItemImage id="minecraft:string" scale="2" />
  <ItemImage id="ars_nouveau:air_essence" scale="2" />
  <ItemImage id="ars_nouveau:source_gem" scale="2" />
  <ItemImage id="botania:rune_air" scale="2" />
</Row>

On the runic altar: <ItemLink id="minecraft:string" /> + <ItemLink id="ars_nouveau:air_essence" /> + <ItemLink id="ars_nouveau:source_gem" /> give <ItemLink id="botania:rune_air" />.
<Row>
  <ItemImage id="gtceu:steel_plate" scale="2" />
  <ItemImage id="minecraft:blaze_powder" scale="2" />
  <ItemImage id="ars_nouveau:fire_essence" scale="2" />
  <ItemImage id="botania:rune_fire" scale="2" />
</Row>

On the runic altar: <ItemLink id="gtceu:steel_plate" /> + <ItemLink id="minecraft:blaze_powder" /> + <ItemLink id="ars_nouveau:fire_essence" /> give <ItemLink id="botania:rune_fire" />.

<RecipeFor id="botania:runic_altar" />

You need a mana rune for the [acolyte circuit](../goal.md). Next: [terrasteel](terra-plate.md).

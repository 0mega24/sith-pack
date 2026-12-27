---
navigation:
  title: "Ars Nouveau: Enchanting Apparatus"
  icon: ars_nouveau:enchanting_apparatus
  parent: build/index.md
  position: 11
item_ids:
  - ars_nouveau:enchanting_apparatus
  - ars_nouveau:arcane_core
  - ars_nouveau:arcane_pedestal
  - ars_nouveau:source_jar
  - ars_nouveau:agronomic_sourcelink
---

# Ars Nouveau: Enchanting Apparatus

The big crafting table of the wizards. Items lie on pedestals around it, one goes in the middle, and the magic comes out of a jar.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/ars.snbt" />
  <BoxAnnotation color="#ff88cc" min="6 2 6" max="7 3 7">
    The apparatus. The last item goes in here, and it starts at once.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="6 1 6" max="7 2 7">
    The arcane core, directly below it. Without this block nothing happens.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="9 1 6" max="10 2 7">
    Pedestals, up to 8, at most 3 blocks away. One item on each.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="11 1 6" max="12 2 7">
    A source jar. The magic comes from here.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="6 1 1" max="7 2 2">
    A sourcelink fills the jars. This one makes source from growing plants.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="30" />
</GameScene>

## Build it

1. Put down the <ItemLink id="ars_nouveau:arcane_core" /> and the <ItemLink id="ars_nouveau:enchanting_apparatus" /> on it.
2. Put 8 <ItemLink id="ars_nouveau:arcane_pedestal" /> around it, not more than 3 blocks away.
3. Put a <ItemLink id="ars_nouveau:source_jar" /> beside it, and a sourcelink near the jar.

## Make something

1. Put the items of the recipe on the pedestals. The order does not matter.
2. Look at the jar: is there enough source in it?
3. Click the apparatus with the item for the **middle**. It starts.

## If it does not start

* The middle item lies on a pedestal. EMI shows it in the center of the circle.
* There is an extra item on a pedestal that is too near.
* The jar is empty. An <ItemLink id="ars_nouveau:agronomic_sourcelink" /> works when plants near it grow. Bone meal does not count.

In this pack many things are made here, also from other mods: the [adept circuit](../goal.md), the enchantment library, a nether star from a skull, and most of the artifacts.

<Row>
  <RecipeFor id="ars_nouveau:enchanting_apparatus" />
  <RecipeFor id="ars_nouveau:arcane_core" />
  <RecipeFor id="ars_nouveau:arcane_pedestal" />
</Row>

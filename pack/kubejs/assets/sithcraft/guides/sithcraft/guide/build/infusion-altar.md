---
navigation:
  title: "Mystical Agriculture: Infusion Altar"
  icon: mysticalagriculture:infusion_altar
  parent: build/index.md
  position: 12
item_ids:
  - mysticalagriculture:infusion_altar
  - mysticalagriculture:infusion_pedestal
---

# Mystical Agriculture: Infusion Altar

Seeds that grow iron, diamonds or redstone are made here. One altar, eight pedestals.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/farm.snbt" />
  <BoxAnnotation color="#ff88cc" min="7 1 7" max="8 2 8">
    The altar: the seed goes in here.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="10 1 7" max="11 2 8">
    Four pedestals in a straight line, with two free blocks between them and the altar.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="4 1 7" max="5 2 8">
    Pedestal.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="7 1 10" max="8 2 11">
    Pedestal.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="7 1 4" max="8 2 5">
    Pedestal.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="9 1 9" max="10 2 10">
    Four pedestals on the diagonals, with one free block between.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="5 1 5" max="6 2 6">
    Pedestal.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="9 1 5" max="10 2 6">
    Pedestal.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="5 1 9" max="6 2 10">
    Pedestal.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="35" />
</GameScene>

## Build it

1. Put the <ItemLink id="mysticalagriculture:infusion_altar" /> down **first**. It shows you ghosts where the pedestals must go.
2. Put a <ItemLink id="mysticalagriculture:infusion_pedestal" /> in each ghost.

## Make a seed

1. Put the base seed in the altar: <ItemLink id="mysticalagriculture:prosperity_seed_base" /> for most of them.
2. On the pedestals: 4 times the essence, and 4 times the thing you want to grow, in turn.
3. Click the altar with the <ItemLink id="mysticalagriculture:wand" />, or give it a redstone signal. A button beside it is enough.

## Then the field

* Plant on farmland, with water near. Right-click the farmland with essence of the same tier as the seed: then a second seed drops now and then.
* A higher seed needs a higher essence: inferium, prudentium, tertium, imperium, supremium.
* Four small essences and an <ItemLink id="mysticalagriculture:infusion_crystal" /> make one of the next tier.

## If it does not start

* A pedestal is one block off. The ghosts tell you.
* The essence is from the wrong tier. EMI shows which.

In this pack source gems with mana pearls or mana diamonds also lead to <ItemLink id="mysticalagriculture:imperium_essence" />. Press R on it.

<Row>
  <RecipeFor id="mysticalagriculture:infusion_altar" />
  <RecipeFor id="mysticalagriculture:infusion_pedestal" />
  <RecipeFor id="mysticalagriculture:infusion_crystal" />
</Row>

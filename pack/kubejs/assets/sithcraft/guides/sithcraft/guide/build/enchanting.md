---
navigation:
  title: "Enchanting Room"
  icon: minecraft:enchanting_table
  parent: build/index.md
  position: 13
item_ids:
  - minecraft:enchanting_table
  - apotheosis:hellshelf
  - apotheosis:seashelf
  - apotheosis:library
  - apotheosis:ender_library
  - apotheosis:reforging_table
---

# Enchanting Room

A table and some shelves. In this pack the shelves are different from each other, and the table can go far above level 30.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/enchant.snbt" />
  <BoxAnnotation color="#ff88cc" min="3 1 3" max="4 2 4">
    The table.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 1 2" max="5 3 5">
    One block of air around it. Also no carpet and no torch.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="1 1 3" max="2 3 6">
    Shelves, two blocks away from the table, up to two high.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="6 1 1" max="7 2 2">
    The enchantment library. It stores books and gives them back at any level it has.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="0 1 1" max="1 2 2">
    The reforging table: it gives new properties to weapons and armor.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="30" />
</GameScene>

## Build it

1. Put the table down. Leave **one block of air** on all sides.
2. Put shelves around it, on the same level as the table and one higher.
3. Click the table. Three bars tell you what the shelves do.

## The three bars

* **Eterna**: how high the level is. More and better shelves give more.
* **Quanta**: how much luck changes the result. High is a gamble.
* **Arcana**: how many enchantments you get, and how rare they are.

<ItemLink id="minecraft:bookshelf" /> gives only eterna, and stops early. <ItemLink id="apotheosis:hellshelf" /> and <ItemLink id="apotheosis:seashelf" /> go further, and there are better ones after them. Hold the mouse on a shelf to see its numbers.

## The library

Put each book you do not need in the <ItemLink id="apotheosis:library" />. It takes the book apart. Two books of level 3 are worth one of level 4. But you can only take out a level that you have put in once.

## If the level is low

* A carpet or a torch is between the shelf and the table.
* The shelves are three blocks away. It must be exactly two.
* You are at the limit of this kind of shelf. More of the same do not help.

In this pack a hellshelf also comes from the dissolution chamber, and the library from the [enchanting apparatus](ars-apparatus.md).

<Row>
  <RecipeFor id="minecraft:enchanting_table" />
  <RecipeFor id="apotheosis:hellshelf" />
</Row>

---
navigation:
  title: "Sith Companion and the matter press"
  icon: sithcompanion:matter_press
  parent: mods/group-comfort.md
  position: 60
item_ids:
  - sithcompanion:matter_press
  - sithcompanion:compactor
  - sithcompanion:quest_mailbox
  - sithcompanion:party_cannon
  - sithcompanion:honest_duplicator
  - sithcompanion:friend_compass
  - sithcompanion:oops_button
  - sithcompanion:house_critic
  - sithcompanion:scrapbook
  - sithcompanion:fortune_cookie
  - sithcompanion:aspect_of_the_end
  - sithcompanion:aspect_of_the_void
  - sithcompanion:cobblestone_1
  - sithcompanion:cobblestone_2
  - sithcompanion:cobblestone_3
---

# Sith Companion and the matter press

<Row>
  <ItemImage id="sithcompanion:matter_press" scale="2" />
  <ItemImage id="sithcompanion:compactor" scale="2" />
  <ItemImage id="sithcompanion:quest_mailbox" scale="2" />
  <ItemImage id="sithcompanion:party_cannon" scale="2" />
  <ItemImage id="sithcompanion:friend_compass" scale="2" />
  <ItemImage id="sithcompanion:oops_button" scale="2" />
</Row>

You find this mod only here. It has small joys, a mailbox for quests, and a press for the millionth cobblestone.

| Thing | What it does |
|---|---|
| <ItemLink id="sithcompanion:quest_mailbox" /> | give it items and it hands them to every quest that wants them. Rewards come back |
| <ItemLink id="sithcompanion:party_cannon" /> | a dispenser that throws anything you put in, far and with confetti. An egg comes out as a chicken |
| <ItemLink id="sithcompanion:friend_compass" /> | an arrow to your nearest friend. Crouch, and it points at your bed |
| <ItemLink id="sithcompanion:oops_button" /> | takes back the last block you broke or placed, for thirty seconds. Five times, then you must sleep |
| <ItemLink id="sithcompanion:scrapbook" /> | writes down your first times |
| <ItemLink id="sithcompanion:honest_duplicator" /> | TNT on top, a button on the side: a lit copy drops out below, each time |

Hold <KeyBind id="key.sithcompanion.explain" /> on any item to see which quest wants it.

The cover color and the small item on an enchanted book tell you the enchantment: a feather is Feather Falling. The Roman numeral is the level, and a gold one means the highest level. A plus sign means the book holds more than one enchantment.

## Start here
Make the <ItemLink id="sithcompanion:matter_press" />.

<Row>
  <Recipe id="kubejs:cross/matter_press_1" />
  <Recipe id="kubejs:cross/compactor_1" />
</Row>

## The press
| Name | Holds | Opens again |
|---|---|---|
| Pressed | 160 | yes |
| Dense | 25,600 | yes |
| Collapsed | 409,600 | **no**. Not every item has one |

Put items in by hand, hopper or pipe. Give it a redstone signal and it opens them instead.
The pocket compactor does the same while you mine: in your bag, right-click it with the item on your mouse.

What for? Large recipes take pressed items. Dense ones make singularities. Collapsed ones become a network cell that never runs out.

## Crafting without a machine
Many recipes of this pack happen in the world: throw the items on the floor, then use TNT, water, lightning, a falling anvil, a piston, the void, an animal or a dance. EMI shows them with a small picture of what to do. All ways with pictures: [Crafting without a Table](world-crafting.md).

## The Aspects

<ItemLink id="sithcompanion:aspect_of_the_end" /> teleports you 8 blocks ahead on right-click, also in midair. It runs on FE: charge it like any other tool that takes power.

<ItemLink id="sithcompanion:aspect_of_the_void" /> goes 12 blocks. Sneak + right-click takes you to the block you look at, up to 60 blocks away. Make it at a Smithing Table from the Aspect of the End, a netherite template and a Wyvern Core.

## Kyber weapons

There are five kyber weapons. Each needs a kyber crystal, and the crystal sets the color. Right-click to ignite, hold right-click to deflect, and attack while you deflect for the special move. Sneak + right-click retracts the blade.

| Weapon | Special move |
|---|---|
| Twinfang | Slashing dash |
| Starchain | Grapple, 12 blocks |
| Faultline | Crystal eruption |
| Duskreaper | Draining sweep |
| Cometlance | Piercing throw |

They get stronger at a Smithing Table. The tooltip names the next material.

## The Force

Holocrons teach Force powers: Push, Pull, Leap, Sense, Heal and Lightning. Heal comes only from the Holocron of Light, Lightning only from the Holocron of Shadow. Hold <KeyBind id="key.sithcompanion.force_wheel" /> to choose a power, and press <KeyBind id="key.sithcompanion.force_use" /> to use it.

## Only in this pack
<Row>
  <Recipe id="kubejs:cross/quest_mailbox_1" />
  <Recipe id="kubejs:cross/party_cannon_1" />
</Row>

**On the floor, with a lit TNT:** <ItemImage id="sithcompanion:iron_ingot_1" scale="0.7" /> <ItemLink id="sithcompanion:iron_ingot_1" /> + <ItemImage id="sithcompanion:coal_1" scale="0.7" /> <ItemLink id="sithcompanion:coal_1" /> = <ItemImage id="sithcompanion:steel_ingot_1" scale="0.7" /> <ItemLink id="sithcompanion:steel_ingot_1" />

## Where it leads
Quest chapter **Beta**, page "Small Joys", and **Psi**, page "Pressed Flat".

Next: [singularities](extended-crafting.md), [keepsakes and goals](keepsakes.md), [experience](experience.md).

## Let it run by itself
A pipe from the mine into the press, a pipe from the press into a drawer. Your storage is quiet again. More ways: [automation](../auto/index.md).

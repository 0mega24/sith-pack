---
navigation:
  title: "Mob Grinding Utils"
  icon: mob_grinding_utils:saw
  parent: mods/group-fighting.md
  position: 60
item_ids:
  - mob_grinding_utils:spikes
  - mob_grinding_utils:tank
  - mob_grinding_utils:tinted_glass
  - mob_grinding_utils:entity_conveyor
  - mob_grinding_utils:dreadful_dirt
  - mob_grinding_utils:entity_spawner
---

# Mob Grinding Utils

<Row>
  <ItemImage id="mob_grinding_utils:dreadful_dirt" scale="2" />
  <ItemImage id="mob_grinding_utils:fan" scale="2" />
  <ItemImage id="mob_grinding_utils:saw" scale="2" />
  <ItemImage id="mob_grinding_utils:spikes" scale="2" />
  <ItemImage id="mob_grinding_utils:absorption_hopper" scale="2" />
  <ItemImage id="mob_grinding_utils:tank" scale="2" />
</Row>

A dark room where monsters appear, a wind that pushes them, and a saw at the end. You stay outside with tea. Drops and experience go into boxes.

## Start here
1. Build a closed room, 9 x 9 inside and 3 high. No light. Stay at least 24 blocks away while it works, or nothing spawns.
2. Put a <ItemLink id="mob_grinding_utils:fan" /> in one wall. Without upgrades it blows one row, about five blocks far. Width, height and distance upgrades make it sweep the room; more fans work too.
3. Put <ItemLink id="mob_grinding_utils:spikes" /> or a <ItemLink id="mob_grinding_utils:saw" /> (the saw) at that other wall.
4. Give the fan and the saw a **redstone signal**: a lever is enough.
5. Put an <ItemLink id="mob_grinding_utils:absorption_hopper" /> near the saw with a chest next to it.

<Row>
  <Recipe id="mob_grinding_utils:recipe_fan" />
  <Recipe id="mob_grinding_utils:recipe_saw" />
</Row>

<Recipe id="mob_grinding_utils:recipe_absorbtion_hopper" />

## Saw or spikes
Spikes are cheap, but their kills do not count as yours: no rare drops. The saw counts as a player for drops. It takes upgrades for looting, sharpness and more.
The absorption hopper picks up items **and** experience. Open it and set each side to items or liquid. A <ItemLink id="mob_grinding_utils:tank" /> next to it holds the experience.

<ItemLink id="mob_grinding_utils:dreadful_dirt" /> as a floor makes many more monsters. It burns up in sunlight, so cover the roof first.

## Only in this pack
<Row>
  <Recipe id="kubejs:cross/dreadful_dirt_1" />
  <Recipe id="kubejs:cross/spikes_1" />
</Row>

**GregTech Assembler, LV:** 2x <ItemImage id="gtceu:steel_plate" scale="0.7" /> <ItemLink id="gtceu:steel_plate" /> + <ItemImage id="minecraft:rabbit_foot" scale="0.7" /> <ItemLink id="minecraft:rabbit_foot" /> + <ItemImage id="evilcraft:dark_gem" scale="0.7" /> <ItemLink id="evilcraft:dark_gem" /> = 2x <ItemImage id="mob_grinding_utils:saw_upgrade_looting" scale="0.7" /> <ItemLink id="mob_grinding_utils:saw_upgrade_looting" />

## Where it leads
Quest chapter **Tau**, page "The Dark Room". It feeds the [Blood Magic](blood-magic.md) altar, the [experience fountain](experience.md) and the bounty boards.

Next: [neural networks](neural-networks.md), the same thing with no monsters, [cursed earth](miniutilities.md).

## Let it run by itself
It already does. Send the chest to your storage and put a trash can at the end for old bows and rotten armor. More ways: [mob drops](../auto/mobs.md), [automation](../auto/index.md).

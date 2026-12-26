---
navigation:
  title: "Blood Magic"
  icon: bloodmagic:altar
  parent: mods/group-magic.md
  position: 60
item_ids:
  - bloodmagic:soulforge
  - bloodmagic:soulsnare
  - bloodmagic:masterritualstone
---

# Blood Magic

<Row>
  <ItemImage id="bloodmagic:altar" scale="2" />
  <ItemImage id="bloodmagic:sacrificialdagger" scale="2" />
  <ItemImage id="bloodmagic:blankslate" scale="2" />
  <ItemImage id="bloodmagic:weakbloodorb" scale="2" />
  <ItemImage id="bloodmagic:soulforge" scale="2" />
  <ItemImage id="bloodmagic:masterritualstone" scale="2" />
</Row>

You pay with hearts and get slates, runes, magic tools and rituals. It sounds worse than it is: hearts grow back.
Good for this pack because its **slates** go into circuits, and its Alchemical Reaction Chamber gets more metal from ore.

## Start here
1. Make the <ItemLink id="bloodmagic:altar" /> and the <ItemLink id="bloodmagic:sacrificialdagger" />.
2. Stand next to the altar and right-click the air with the dagger. Each use takes one heart and gives 200 LP (blood) to the altar.
3. Right-click the altar with a stone. It becomes a <ItemLink id="bloodmagic:blankslate" />. Right-click with an empty hand to take it.
4. Put a diamond in for the <ItemLink id="bloodmagic:weakbloodorb" />. Right-click with the orb once, so it knows you. Then leave it in the altar to fill your own blood account.
5. Make eight blank runes and place them around the altar, one block lower. Now it is tier two.

<Row>
  <Recipe id="bloodmagic:blood_altar" />
  <Recipe id="bloodmagic:sacrificial_dagger" />
</Row>

## What goes wrong
- **Eat first.** Never use the dagger with less than three hearts.
- Do not put a full stack of stone in. The altar makes all of it at once, wants 64 times the blood, and loses progress when it runs dry.
- Tier two is a flat ring of runes one block below the altar. For the higher tiers, the guide book of the mod shows a ghost picture.
- Demon will is a second thing. Throw a <ItemLink id="bloodmagic:soulsnare" /> at a monster before you kill it, and use the drops in the <ItemLink id="bloodmagic:soulforge" />.

## Only in this pack
**Blood Altar, tier 1:** <ItemImage id="minecraft:cobbled_deepslate_slab" scale="0.7" /> <ItemLink id="minecraft:cobbled_deepslate_slab" /> + 1,000 LP = 2x <ItemImage id="bloodmagic:blankslate" scale="0.7" /> <ItemLink id="bloodmagic:blankslate" />

**Blood Infuser:** <ItemImage id="bloodmagic:blankslate" scale="0.7" /> <ItemLink id="bloodmagic:blankslate" /> = <ItemImage id="bloodmagic:reinforcedslate" scale="0.7" /> <ItemLink id="bloodmagic:reinforcedslate" />

**Alchemy Table:** <ItemImage id="evilcraft:dark_gem_crushed" scale="0.7" /> <ItemLink id="evilcraft:dark_gem_crushed" /> + <ItemImage id="minecraft:redstone" scale="0.7" /> <ItemLink id="minecraft:redstone" /> + <ItemImage id="minecraft:gunpowder" scale="0.7" /> <ItemLink id="minecraft:gunpowder" /> + <ItemImage id="minecraft:lapis_lazuli" scale="0.7" /> <ItemLink id="minecraft:lapis_lazuli" /> = 3x <ItemImage id="bloodmagic:arcaneashes" scale="0.7" /> <ItemLink id="bloodmagic:arcaneashes" />

**GregTech Assembler, MV:** <ItemImage id="bloodmagic:blankrune" scale="0.7" /> <ItemLink id="bloodmagic:blankrune" /> + <ItemImage id="gtceu:good_electronic_circuit" scale="0.7" /> <ItemLink id="gtceu:good_electronic_circuit" /> + <ItemImage id="bloodmagic:reinforcedslate" scale="0.7" /> <ItemLink id="bloodmagic:reinforcedslate" /> = 2x <ItemImage id="bloodmagic:speedrune" scale="0.7" /> <ItemLink id="bloodmagic:speedrune" />

The altar also makes many [relics](artifacts-relics.md), and a stack of bottles of experience.

## Where it leads
Quest chapter **Omicron**. An infused slate goes into the <ItemLink id="kubejs:adept_circuit" />, a demon slate into the <ItemLink id="kubejs:seal_magic" />. The far end is the <ItemLink id="kubejs:blood_contract" />.

Next: [EvilCraft](evilcraft.md), [mob farms](mob-farms.md).

See it built, block by block: [Blood Altar](../build/blood-altar.md).

## Let it run by itself
The Well of Suffering ritual hurts the monsters of a mob farm and puts their blood in the altar. Let a pipe put in **one** stone at a time. The [Sanguine Networks part of the neural networks](neural-networks.md) does it with no monsters at all. More ways: [the Blood Altar job](../auto/blood.md), [automation](../auto/index.md).

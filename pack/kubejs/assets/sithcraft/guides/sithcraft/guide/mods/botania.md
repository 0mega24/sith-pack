---
navigation:
  title: "Botania"
  icon: botania:mana_pool
  parent: mods/group-magic.md
  position: 10
item_ids:
  - botania:lexicon
---

# Botania

<Row>
  <ItemImage id="botania:lexicon" scale="2" />
  <ItemImage id="botania:pure_daisy" scale="2" />
  <ItemImage id="botania:mana_spreader" scale="2" />
  <ItemImage id="botania:mana_pool" scale="2" />
  <ItemImage id="botania:runic_altar" scale="2" />
  <ItemImage id="botania:terra_plate" scale="2" />
</Row>

Magic flowers make **mana**, a blue liquid. You shoot it into a pool and drop items in to change them. In this pack
mana is the cheap road to magic metals, to nicer ores and to one half of the first joint circuit.

## Start here
1. Find colored Botania flowers in the grass. Craft each one into petals.
2. Make the <ItemLink id="botania:lexicon" />. It is the real manual, with pictures.
3. Make the <ItemLink id="botania:apothecary_default" />. Fill it with water, throw in four white petals, then any seed. Out comes a <ItemLink id="botania:pure_daisy" />.
4. Plant the daisy. Put logs and stone in the eight blocks around it and wait. They turn into <ItemLink id="botania:livingwood_log" /> and <ItemLink id="botania:livingrock" />.
5. Make a <ItemLink id="botania:mana_pool" /> and a <ItemLink id="botania:mana_spreader" />.

<Row>
  <Recipe id="botania:apothecary_default" />
  <Recipe id="botania:mana_pool" />
</Row>

## The line of mana
**Flower -> spreader -> pool.** Nothing else moves mana, and most beginners forget the middle part.

- Plant a mana flower such as <ItemLink id="botania:endoflame" /> a few blocks from the spreader. It burns coal that lies on the floor next to it.
- Make a **Wand of the Forest**. In bind mode, sneak and right-click the spreader, then sneak and right-click the pool. Now the spreader aims at the pool.
- Throw iron into the pool. If there is enough mana, it comes back as <ItemLink id="botania:manasteel_ingot" />.

The <ItemLink id="botania:runic_altar" /> needs a spreader that aims at it. Add the parts, wait until it is full, put one livingrock on top, then right-click with the wand.

## Only in this pack
Any GregTech steel gives two manasteel, and glass next to a pure daisy becomes mana glass.

**Mana Pool:** <ItemImage id="gtceu:steel_ingot" scale="0.7" /> <ItemLink id="gtceu:steel_ingot" /> + 3,000 mana = 2x <ItemImage id="botania:manasteel_ingot" scale="0.7" /> <ItemLink id="botania:manasteel_ingot" />

**Runic Altar:** <ItemImage id="gtceu:steel_plate" scale="0.7" /> <ItemLink id="gtceu:steel_plate" /> + <ItemImage id="minecraft:blaze_powder" scale="0.7" /> <ItemLink id="minecraft:blaze_powder" /> + <ItemImage id="ars_nouveau:fire_essence" scale="0.7" /> <ItemLink id="ars_nouveau:fire_essence" /> + 8,000 mana = 3x <ItemImage id="botania:rune_fire" scale="0.7" /> <ItemLink id="botania:rune_fire" />

**Energizing Orb:** <ItemImage id="botania:manasteel_ingot" scale="0.7" /> <ItemLink id="botania:manasteel_ingot" /> + <ItemImage id="botania:mana_pearl" scale="0.7" /> <ItemLink id="botania:mana_pearl" /> + <ItemImage id="botania:mana_diamond" scale="0.7" /> <ItemLink id="botania:mana_diamond" /> + 5,000,000 FE = <ItemImage id="botania:terrasteel_ingot" scale="0.7" /> <ItemLink id="botania:terrasteel_ingot" />

A mana pool also cleans GregTech ores: throw crushed ore in and take purified ore out.

## Where it leads
Quest chapter **Nu**. Manasteel and a mana rune go into the <ItemLink id="kubejs:acolyte_circuit" />, the first part of the road to the Holocron. Terrasteel and Gaia Spirit ingots go into the <ItemLink id="kubejs:seal_magic" />.

Next: [Botania machines](botania-machines.md), [Mythic Botany](mythic-botany.md), [Ars Nouveau](ars-nouveau.md).

See it built, block by block: [mana](../build/mana.md), [Runic Altar](../build/runic-altar.md), [Terra Plate](../build/terra-plate.md), [Elven Portal](../build/elven-portal.md).

## Let it run by itself
A hopper can feed coal to the flowers: hopper into an <ItemLink id="botania:open_crate" /> that drops it next to them. Put a comparator on the pool to see how full it is. When you have power, change to [the machines](botania-machines.md). More ways: [automation](../auto/index.md).

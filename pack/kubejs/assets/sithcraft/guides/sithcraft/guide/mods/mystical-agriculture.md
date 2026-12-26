---
navigation:
  title: "Mystical Agriculture"
  icon: mysticalagriculture:inferium_essence
  parent: mods/group-farming.md
  position: 60
item_ids:
  - mysticalagriculture:inferium_essence
  - mysticalagriculture:prosperity_seed_base
  - mysticalagriculture:infusion_crystal
  - mysticalagriculture:inferium_farmland
  - mysticalagriculture:harvester
---

# Mystical Agriculture

<Row>
  <ItemImage id="mysticalagriculture:prosperity_shard" scale="2" />
  <ItemImage id="mysticalagriculture:inferium_essence" scale="2" />
  <ItemImage id="mysticalagriculture:infusion_altar" scale="2" />
  <ItemImage id="mysticalagriculture:infusion_pedestal" scale="2" />
  <ItemImage id="mysticalagriculture:iron_seeds" scale="2" />
  <ItemImage id="mysticalagriculture:harvester" scale="2" />
</Row>

Plant a seed, harvest **iron**. Or diamonds, or manasteel, or glowstone. One plant for nearly every material in the pack.
It is slow at first and then never stops. The best base for people who like farms more than machines.

## Start here
1. Mine <ItemLink id="mysticalagriculture:prosperity_ore" /> and <ItemLink id="mysticalagriculture:inferium_ore" />. Monsters and animals can also drop inferium.
2. Make the <ItemLink id="mysticalagriculture:infusion_crystal" />. It turns four essence into one of the next kind.
3. Make one <ItemLink id="mysticalagriculture:infusion_altar" /> and eight <ItemLink id="mysticalagriculture:infusion_pedestal" />.
4. Make a <ItemLink id="mysticalagriculture:prosperity_seed_base" />. Look up the seed you want with R.
5. Plant it on farmland next to water. Craft the harvest into the real thing.

<Row>
  <Recipe id="mysticalagriculture:infusion_altar" />
  <Recipe id="mysticalagriculture:infusion_crystal" />
</Row>

## The altar
Place the altar first. **It shows you in the world where the eight pedestals go.** Put the seed base on the altar and the eight other items on the pedestals, in any order.
Then click the altar with the <ItemLink id="mysticalagriculture:wand" />, or give it a redstone signal, for example a button on its side. Nothing happens without that. This is what people forget.

| Tier | Essence |
|---|---|
| 1 | inferium |
| 2 | prudentium |
| 3 | tertium |
| 4 | imperium |
| 5 | supremium |

Put a growth accelerator **under** the farmland, not next to it.

## Only in this pack
**GregTech Assembler, LV:** 4x <ItemImage id="mysticalagriculture:prosperity_shard" scale="0.7" /> <ItemLink id="mysticalagriculture:prosperity_shard" /> + 4x <ItemImage id="minecraft:wheat_seeds" scale="0.7" /> <ItemLink id="minecraft:wheat_seeds" /> = 6x <ItemImage id="mysticalagriculture:prosperity_seed_base" scale="0.7" /> <ItemLink id="mysticalagriculture:prosperity_seed_base" />

**Infusion Altar (first item in the middle):** 3x <ItemImage id="mysticalagriculture:tertium_essence" scale="0.7" /> <ItemLink id="mysticalagriculture:tertium_essence" /> + 4x <ItemImage id="ars_nouveau:source_gem" scale="0.7" /> <ItemLink id="ars_nouveau:source_gem" /> + 2x <ItemImage id="botania:mana_pearl" scale="0.7" /> <ItemLink id="botania:mana_pearl" /> = <ItemImage id="mysticalagriculture:imperium_essence" scale="0.7" /> <ItemLink id="mysticalagriculture:imperium_essence" />

**Infusion Altar (first item in the middle):** 7x <ItemImage id="mysticalagriculture:prudentium_essence" scale="0.7" /> <ItemLink id="mysticalagriculture:prudentium_essence" /> + <ItemImage id="botania:manasteel_ingot" scale="0.7" /> <ItemLink id="botania:manasteel_ingot" /> + <ItemImage id="ars_nouveau:source_gem" scale="0.7" /> <ItemLink id="ars_nouveau:source_gem" /> = 2x <ItemImage id="mysticalagriculture:tertium_essence" scale="0.7" /> <ItemLink id="mysticalagriculture:tertium_essence" />

**GregTech Assembler, LV:** 8x <ItemImage id="mysticalagriculture:inferium_essence" scale="0.7" /> <ItemLink id="mysticalagriculture:inferium_essence" /> + 8x <ItemImage id="minecraft:glass_bottle" scale="0.7" /> <ItemLink id="minecraft:glass_bottle" /> = 8x <ItemImage id="minecraft:experience_bottle" scale="0.7" /> <ItemLink id="minecraft:experience_bottle" />

The last one matters: any essence farm is an experience farm.

## Where it leads
Quest chapter **Pi**. Supremium essence is the frame of the <ItemLink id="kubejs:seal_harvest" />.

Next: [awakening and beyond](mystical-beyond.md), [botany pots](botany-pots.md) for seeds in a small space, [bees](productive-bees.md).

See it built, block by block: [Infusion Altar](../build/infusion-altar.md).

## Let it run by itself
A <ItemLink id="mysticalagriculture:harvester" /> cuts the 3x3 field in front of its face and replants. It wants two Soulium Ingots from the Nether. A hopper pot is smaller and needs no field at all, but it wants essence farmland of the seed's tier. More ways: [farm and pots](../auto/farm.md), [automation](../auto/index.md).

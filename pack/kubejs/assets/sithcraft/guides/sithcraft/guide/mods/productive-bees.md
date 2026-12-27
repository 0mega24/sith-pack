---
navigation:
  title: "Productive Bees"
  icon: productivebees:honey_treat
  parent: mods/group-farming.md
  position: 80
item_ids:
  - productivebees:powered_centrifuge
  - productivebees:upgrade_base
  - productivebees:breeding_chamber
  - productivebees:incubator
  - productivebees:gene_indexer
  - productivebees:expansion_box_oak
---

# Productive Bees

<Row>
  <ItemImage id="productivebees:bee_cage" scale="2" />
  <ItemImage id="productivebees:advanced_oak_beehive" scale="2" />
  <ItemImage id="productivebees:centrifuge" scale="2" />
  <ItemImage id="productivebees:honey_treat" scale="2" />
  <ItemImage id="productivebees:upgrade_base" scale="2" />
  <ItemImage id="productivebees:breeding_chamber" scale="2" />
</Row>

There is a bee for iron, one for diamonds, one for slime. They make combs, a centrifuge spins the combs, and you get the material. They ask for a flower and a nice home.

## Start here
1. Make a <ItemLink id="productivebees:bee_cage" />. Right-click a bee to catch it. Right-click the ground to let it out.
2. Make an <ItemLink id="productivebees:advanced_oak_beehive" /> and let the bee in.
3. Put the **flower that this bee likes** near the hive. EMI shows it.
4. Make the <ItemLink id="productivebees:centrifuge" />. Put combs in.
5. Get the first special bee by breeding two others.

<Row>
  <Recipe id="productivebees:hives/advanced_oak_beehive" />
  <Recipe id="productivebees:centrifuge" />
</Row>

## Why the bees do nothing
- **It is night or it rains.** Most bees stay at home. Genes change that.
- The flower is missing or too far. For a metal bee the "flower" is often a block of that metal.
- The hive is full. Take the combs out. An expansion box makes room for five bees in place of three, and only with it does the hive take upgrades.
- The front of the hive is blocked. They need one free block to fly out.

An iron bee comes from a Crystalline Bee (quartz nests in the Nether) and an Ashy Mining Bee (nests of sand, gravel or coarse dirt). Most bees pair for any flower. EMI shows it under "Bee Breeding".

## Only in this pack
**On the floor, with a lit TNT:** <ItemImage id="minecraft:honeycomb_block" scale="0.7" /> <ItemLink id="minecraft:honeycomb_block" /> + <ItemImage id="minecraft:gunpowder" scale="0.7" /> <ItemLink id="minecraft:gunpowder" /> = 6x <ItemImage id="productivebees:honey_treat" scale="0.7" /> <ItemLink id="productivebees:honey_treat" />

**GregTech Assembler, MV:** <ItemImage id="productivebees:upgrade_base" scale="0.7" /> <ItemLink id="productivebees:upgrade_base" /> + <ItemImage id="gtceu:good_electronic_circuit" scale="0.7" /> <ItemLink id="gtceu:good_electronic_circuit" /> + 2x <ItemImage id="minecraft:honeycomb_block" scale="0.7" /> <ItemLink id="minecraft:honeycomb_block" /> = 2x <ItemImage id="productivebees:upgrade_productivity" scale="0.7" /> <ItemLink id="productivebees:upgrade_productivity" />

<Recipe id="kubejs:cross/picket_sign_1" />

## Where it leads
Quest chapter **Rho**. Honey treats go into the <ItemLink id="kubejs:seal_harvest" />, and the Omega productivity upgrade goes into the <ItemLink id="kubejs:bee_union_card" />.

Next: [the modular hive](modular-bees.md), [Mystical Agriculture](mystical-agriculture.md) as the quieter way.

See it built, block by block: [bees](../build/bees.md).

## Let it run by itself
Pipe from the hive to the centrifuge, pipe from the centrifuge to storage. **Pipe the honey out as well.** When the honey tank is full, everything stops. More ways: [automation](../auto/index.md).

---
navigation:
  title: "Powah"
  icon: powah:energizing_orb
  parent: mods/group-power.md
  position: 10
item_ids:
  - powah:furnator_starter
  - powah:magmator_starter
  - powah:thermo_generator_starter
  - powah:dielectric_paste
  - powah:energy_cell_starter
  - powah:book
---

# Powah

<Row>
  <ItemImage id="powah:dielectric_paste" scale="2" />
  <ItemImage id="powah:furnator_starter" scale="2" />
  <ItemImage id="powah:energizing_orb" scale="2" />
  <ItemImage id="powah:steel_energized" scale="2" />
  <ItemImage id="powah:crystal_blazing" scale="2" />
  <ItemImage id="powah:reactor_basic" scale="2" />
</Row>

Generators, batteries and cables in seven steps, from starter to nitro. Its **energizing orb** is the most useful block: many of our own recipes run in it.

## Start here
1. Mix coal, clay and a bucket of lava into <ItemLink id="powah:dielectric_paste" />. Make a lot.
2. Craft the <ItemLink id="powah:book" />. It shows all of it with pictures.
3. Make one generator: a <ItemLink id="powah:furnator_starter" /> burns coal, a <ItemLink id="powah:magmator_starter" /> burns lava.
4. Make the <ItemLink id="powah:energizing_orb" /> and at least one <ItemLink id="powah:energizing_rod_starter" />.
5. Put iron and gold on the orb. You get <ItemLink id="powah:steel_energized" />.

<Row>
  <Recipe id="powah:crafting/dielectric_paste" />
  <Recipe id="powah:crafting/energizing_orb" />
</Row>

<Recipe id="powah:crafting/energizing_rod_starter" />

## The orb
- The orb stands in the middle. Rods stand near it and look at it. If they do not find each other, set the wrench to Link mode, then right-click the rod and the orb.
- **The rods get the power, not the orb.** Connect the cable to each rod.
- Right-click the orb with each item. When the recipe is complete, beams start. More rods, less waiting.

The reactor is a block of 3 x 3 x 4: 36 reactor blocks. Place one, hold the rest, and it fills in by itself. Feed it uraninite, then add water for more power.

## Only in this pack
**Energizing Orb:** <ItemImage id="sithcompanion:blaze_rod_1" scale="0.7" /> <ItemLink id="sithcompanion:blaze_rod_1" /> + <ItemImage id="minecraft:blaze_powder" scale="0.7" /> <ItemLink id="minecraft:blaze_powder" /> + 2,000,000 FE = 48x <ItemImage id="powah:crystal_blazing" scale="0.7" /> <ItemLink id="powah:crystal_blazing" />

**Energizing Orb:** 3x <ItemImage id="minecraft:netherite_scrap" scale="0.7" /> <ItemLink id="minecraft:netherite_scrap" /> + 2x <ItemImage id="minecraft:gold_ingot" scale="0.7" /> <ItemLink id="minecraft:gold_ingot" /> + <ItemImage id="evilcraft:dark_gem" scale="0.7" /> <ItemLink id="evilcraft:dark_gem" /> + 3,000,000 FE = <ItemImage id="minecraft:netherite_ingot" scale="0.7" /> <ItemLink id="minecraft:netherite_ingot" />

**Energizing Orb:** <ItemImage id="minecraft:diamond" scale="0.7" /> <ItemLink id="minecraft:diamond" /> + 2x <ItemImage id="ars_nouveau:source_gem" scale="0.7" /> <ItemLink id="ars_nouveau:source_gem" /> + 300,000 FE = 2x <ItemImage id="powah:crystal_niotic" scale="0.7" /> <ItemLink id="powah:crystal_niotic" />

**GregTech Assembler, LV:** 2x <ItemImage id="gtceu:red_alloy_plate" scale="0.7" /> <ItemLink id="gtceu:red_alloy_plate" /> + 2x <ItemImage id="powah:dielectric_paste" scale="0.7" /> <ItemLink id="powah:dielectric_paste" /> + 3x <ItemImage id="minecraft:copper_ingot" scale="0.7" /> <ItemLink id="minecraft:copper_ingot" /> = 2x <ItemImage id="powah:capacitor_basic" scale="0.7" /> <ItemLink id="powah:capacitor_basic" />

## Where it leads
Quest chapter **Kappa**, page "Powah". A blazing crystal goes into the <ItemLink id="kubejs:adept_circuit" />, a nitro crystal into the <ItemLink id="kubejs:seal_machines" />. The end is the <ItemLink id="kubejs:do_not_lick_battery" />.

Next: [Flux Networks](flux-networks.md), [charging](small-power.md), [Mythic Botany](mythic-botany.md).

See it built, block by block: [Energizing Orb](../build/powah-orb.md).

## Let it run by itself
Hoppers and pipes can fill the orb and take from it. Let the pipe pull only the result, or it steals the parts again. An AE2 pattern provider next to the orb does it on demand. More ways: [automation](../auto/index.md).

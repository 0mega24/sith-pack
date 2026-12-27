---
navigation:
  title: "Guns"
  icon: tacz:gun_smith_table
  parent: mods/group-fighting.md
  position: 20
item_ids:
  - tacz:gun_smith_table
  - tacz:workbench_a
  - tacz:workbench_c
  - tacz:ammo_box
  - tacz:ammo_storage
  - tacz:target
  - tacz:modern_kinetic_gun
  - appliedtacz:gun_smith_table
  - appliedtacz:tacz_assembler_ammo
  - applied_ammo_box:ammo_box
---

# Guns

<Row>
  <ItemImage id="tacz:gun_smith_table" scale="2" />
  <ItemImage id="tacz:ammo_box" scale="2" />
  <ItemImage id="tacz:ammo_storage" scale="2" />
  <ItemImage id="tacz:target" scale="2" />
</Row>

Real guns with recoil, sights and loud noises. You build them at a table, mostly from iron. The rounds are copper and gunpowder.
Good for people who do not like to stand next to a zombie.

## Start here
1. Make the <ItemLink id="tacz:gun_smith_table" /> from logs and iron.
2. Open it, choose a **pistol**. It shows the parts. Click Craft.
3. Make the <ItemLink id="tacz:ammo_box" /> and the **Ammo Assembly Table**. Make ammunition **for that gun**. The gun tells you the name of its ammo.
4. Carry the ammo, press <KeyBind id="key.tacz.reload.desc" /> to reload, shoot with left-click, aim with right-click.
5. Practice on a <ItemLink id="tacz:target" />.

<Row>
  <Recipe id="tacz:gun_smith_table" />
  <Recipe id="tacz:iron_ammo_box" />
</Row>

<Recipe id="tacz:ammo_workbench" />

## What confuses people
- All guns are one item with a different label inside. Search for the name of the gun in EMI, not for "gun".
- Each ammo type fits only its own guns.
- Attachments (sights, grips, silencer) come from the **Attachment Table**. Hold the gun and press <KeyBind id="key.tacz.refit.desc" /> for the refit screen.
- Shots are heard far away. A silencer helps.

The keys can be different on your computer: Options, Controls, search "TACZ".

## Only in this pack
**GregTech Assembler, LV:** 4x <ItemImage id="gtceu:steel_plate" scale="0.7" /> <ItemLink id="gtceu:steel_plate" /> + 4x <ItemImage id="minecraft:iron_ingot" scale="0.7" /> <ItemLink id="minecraft:iron_ingot" /> + <ItemImage id="minecraft:redstone_block" scale="0.7" /> <ItemLink id="minecraft:redstone_block" /> = <ItemImage id="tacz:gun_smith_table" scale="0.7" /> <ItemLink id="tacz:gun_smith_table" />

**GregTech Assembler, MV:** 6x <ItemImage id="gtceu:steel_plate" scale="0.7" /> <ItemLink id="gtceu:steel_plate" /> + 2x <ItemImage id="mekanism:alloy_infused" scale="0.7" /> <ItemLink id="mekanism:alloy_infused" /> + 4x <ItemImage id="minecraft:gold_ingot" scale="0.7" /> <ItemLink id="minecraft:gold_ingot" /> = <ItemImage id="tacz:ammo_storage_gold" scale="0.7" /> <ItemLink id="tacz:ammo_storage_gold" />

<Recipe id="kubejs:cross/range_card_1" />

A GregTech assembler makes every kind of ammunition from copper and gunpowder. Choose the kind with the number of the programmed circuit.

## Stronger guns

Put a gun and the next material in a Smithing Table, with the template slot empty. Each upgrade multiplies the damage by 1.7, and the gun's tooltip names the next material. The order is Infused Alloy, Manasteel Block, Imbued Slate, Atomic Alloy, Terrasteel Block, Nano Processor Mainframe, Wyvern Core, Neutronium Ingot, Awakened Core and Infinity Ingot. After all ten, a gun does about 200 times its first damage.

## More guns, knives and grenades

Daffa's Arsenal adds over 50 more guns. LesRaisins Tactical adds melee weapons, grenades, a flash shield and medicine. All of it is made at the Gun Smith Table.

## Guns on the AE2 network
The <ItemLink id="appliedtacz:gun_smith_table" /> takes parts from the network. The <ItemLink id="appliedtacz:tacz_assembler_ammo" /> makes ammo on order. The <ItemLink id="applied_ammo_box:ammo_box" /> feeds the gun in your hand from the network, with no magazine in your bag.

## Where it leads
Quest chapter **Epsilon**. The <ItemLink id="kubejs:range_card" />, a Glock 17, a minigun and an AI AWP go into the <ItemLink id="kubejs:gun_permit" /> in chapter Omega.

Next: [bows](bows-armor.md), [mutants](mutants.md), [mob farms](mob-farms.md) for gunpowder.

## Let it run by itself
Creeper farm for gunpowder, copper from the mine, an assembler with circuit, a chest. More ways: [automation](../auto/index.md).

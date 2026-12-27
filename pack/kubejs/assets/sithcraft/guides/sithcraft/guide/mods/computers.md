---
navigation:
  title: "Computers and turtles"
  icon: computercraft:computer_normal
  parent: mods/group-machines.md
  position: 80
item_ids:
  - computercraft:computer_normal
  - computercraft:turtle_normal
  - computercraft:monitor_normal
  - advancedperipherals:me_bridge
  - advancedperipherals:peripheral_casing
---

# Computers and turtles

<Row>
  <ItemImage id="computercraft:computer_normal" scale="2" />
  <ItemImage id="computercraft:turtle_normal" scale="2" />
  <ItemImage id="computercraft:monitor_advanced" scale="2" />
  <ItemImage id="computercraft:disk" scale="2" />
  <ItemImage id="advancedperipherals:me_bridge" scale="2" />
  <ItemImage id="advancedperipherals:player_detector" scale="2" />
</Row>

A real little computer in the game. You type, it does. A **turtle** is a computer with legs: it moves, digs and builds.
Advanced Peripherals adds sensors, a chat box and a bridge to your AE2 network.

## Start here
1. Make a <ItemLink id="computercraft:computer_normal" />. Our recipe makes two at once.
2. Right-click it and type `help`, then `programs`.
3. Try `worm`. It is a game. Yes, inside the game.
4. Make a <ItemLink id="computercraft:turtle_normal" /> and craft it together with a diamond pickaxe. Give it coal, type `refuel`, then `tunnel 10`.

<Row>
  <Recipe id="kubejs:cross/computer_normal_1" />
  <Recipe id="computercraft:monitor_normal" />
</Row>

## Good to know
- To stop a program, hold **Ctrl+T**. To restart, hold **Ctrl+R**.
- Put a monitor next to the computer and type `monitor right hello` to run the program hello on it.
- A turtle without a pickaxe cannot dig. It says so.
- A turtle uses fuel for each step. With none left it stands still.

## Only in this pack
**GregTech Assembler, MV:** <ItemImage id="computercraft:computer_advanced" scale="0.7" /> <ItemLink id="computercraft:computer_advanced" /> + 2x <ItemImage id="gtceu:good_electronic_circuit" scale="0.7" /> <ItemLink id="gtceu:good_electronic_circuit" /> + <ItemImage id="ae2:interface" scale="0.7" /> <ItemLink id="ae2:interface" /> = <ItemImage id="advancedperipherals:me_bridge" scale="0.7" /> <ItemLink id="advancedperipherals:me_bridge" />

<Recipe id="kubejs:cross/breakfast_program_1" />

**GregTech Assembler, HV:** <ItemImage id="advancedperipherals:peripheral_casing" scale="0.7" /> <ItemLink id="advancedperipherals:peripheral_casing" /> + 8x <ItemImage id="minecraft:end_stone" scale="0.7" /> <ItemLink id="minecraft:end_stone" /> + <ItemImage id="justdirethings:celestigem" scale="0.7" /> <ItemLink id="justdirethings:celestigem" /> = <ItemImage id="advancedperipherals:end_automata_core" scale="0.7" /> <ItemLink id="advancedperipherals:end_automata_core" />

## Where it leads
Quest chapter **Iota**, page "Hello, Turtle". The <ItemLink id="kubejs:breakfast_program" /> goes into the <ItemLink id="kubejs:self_aware_toaster" />, with an Advanced Computer and an Advanced Monitor.

Next: [neural networks](neural-networks.md), [RFTools](rftools.md) for screens without code.

## Let it run by itself
Name a program `startup` and it runs each time the computer wakes up. The <ItemLink id="advancedperipherals:me_bridge" /> can order a craft when something runs low. More ways: [automation](../auto/index.md).

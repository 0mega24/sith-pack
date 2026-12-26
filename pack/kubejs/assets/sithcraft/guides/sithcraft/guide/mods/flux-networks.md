---
navigation:
  title: "Flux Networks"
  icon: fluxnetworks:flux_plug
  parent: mods/group-power.md
  position: 30
item_ids:
  - fluxnetworks:flux_dust
  - fluxnetworks:flux_core
  - fluxnetworks:flux_plug
  - fluxnetworks:flux_point
  - fluxnetworks:flux_controller
  - fluxnetworks:basic_flux_storage
---

# Flux Networks

<Row>
  <ItemImage id="fluxnetworks:flux_dust" scale="2" />
  <ItemImage id="fluxnetworks:flux_core" scale="2" />
  <ItemImage id="fluxnetworks:flux_plug" scale="2" />
  <ItemImage id="fluxnetworks:flux_point" scale="2" />
  <ItemImage id="fluxnetworks:flux_controller" scale="2" />
  <ItemImage id="fluxnetworks:basic_flux_storage" scale="2" />
</Row>

One network name, and power is everywhere: other room, other side of the map, other dimension. No cable at all.

## Start here
1. Go down to bedrock. Throw redstone on it. Put <ItemLink id="minecraft:obsidian" /> two blocks above the bedrock, with one block of air between.
2. **Left-click the obsidian.** It falls and presses the redstone into <ItemLink id="fluxnetworks:flux_dust" />.
3. Make <ItemLink id="fluxnetworks:flux_core" />, then one plug and one point.
4. Put the plug on a generator or battery. Right-click it, make a new network, give it a name.
5. Put the point on a machine. Right-click it, choose the same network.

<Row>
  <Recipe id="fluxnetworks:fluxcore" />
  <Recipe id="fluxnetworks:fluxplug" />
</Row>

<Recipe id="fluxnetworks:fluxpoint" />

## Plug or point
**Plug = power goes in. Point = power comes out.** Everybody mixes them up once.
In the window you can set a limit and a priority. A higher priority gets power first.
The network belongs to you. Add friends in the member list, or set it to public.
The <ItemLink id="fluxnetworks:flux_controller" /> charges what you carry, anywhere. One per network.

## Only in this pack
**GregTech Assembler, MV:** 2x <ItemImage id="mekanism:energy_tablet" scale="0.7" /> <ItemLink id="mekanism:energy_tablet" /> + 8x <ItemImage id="fluxnetworks:flux_dust" scale="0.7" /> <ItemLink id="fluxnetworks:flux_dust" /> + 2x <ItemImage id="minecraft:obsidian" scale="0.7" /> <ItemLink id="minecraft:obsidian" /> = 4x <ItemImage id="fluxnetworks:flux_core" scale="0.7" /> <ItemLink id="fluxnetworks:flux_core" />

**GregTech Assembler, LV:** <ItemImage id="powah:energy_cell_basic" scale="0.7" /> <ItemLink id="powah:energy_cell_basic" /> + 2x <ItemImage id="powah:capacitor_hardened" scale="0.7" /> <ItemLink id="powah:capacitor_hardened" /> + 4x <ItemImage id="fluxnetworks:flux_dust" scale="0.7" /> <ItemLink id="fluxnetworks:flux_dust" /> = <ItemImage id="powah:energy_cell_hardened" scale="0.7" /> <ItemLink id="powah:energy_cell_hardened" />

**GregTech Assembler, MV:** <ItemImage id="entangled:block" scale="0.7" /> <ItemLink id="entangled:block" /> + <ItemImage id="fluxnetworks:flux_core" scale="0.7" /> <ItemLink id="fluxnetworks:flux_core" /> + <ItemImage id="ae2:fluix_pearl" scale="0.7" /> <ItemLink id="ae2:fluix_pearl" /> = 2x <ItemImage id="tesseract:tesseract" scale="0.7" /> <ItemLink id="tesseract:tesseract" />

An add-on gives much larger plugs and points. Look for "ultimate" in EMI when the normal ones are too small.

## Where it leads
Quest chapter **Kappa**, page "Flux Networks". Flux cores also go into wireless chargers and the AE2 cells that store power.

Next: [Powah](powah.md), [chargers and tesseracts](small-power.md), [AE2 guests](ae2-guests.md).

## Let it run by itself
Once a plug is on your battery, each new machine needs only a point. It is the best friend of every other automation. More ways: [automation](../auto/index.md).

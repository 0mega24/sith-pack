---
navigation:
  title: "Fission Reactor"
  icon: mekanismgenerators:fission_reactor_casing
  parent: mek/index.md
  position: 3
item_ids:
  - mekanismgenerators:fission_reactor_casing
  - mekanismgenerators:fission_fuel_assembly
  - mekanismgenerators:control_rod_assembly
  - mekanismgenerators:fission_reactor_port
  - mekanismgenerators:fission_reactor_logic_adapter
---

# Fission Reactor

It heats water to steam, and turbines make a great deal of power from the steam. It is safe as long as three things happen: water comes in, steam goes out, waste goes away.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/fission.snbt" />
  <BoxAnnotation color="#ffcc33" min="1 1 1" max="2 4 2">
    A tower of fuel assemblies.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="1 4 1" max="2 5 2">
    On top of each tower: one control rod assembly.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="0 1 2" max="1 2 3">
    Port: water in.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="4 1 2" max="5 2 3">
    Port: fissile fuel in.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="0 3 2" max="1 4 3">
    Port, set to output coolant: steam out.
  </BoxAnnotation>
  <BoxAnnotation color="#ff6655" min="4 3 2" max="5 4 3">
    Port, set to output waste.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 1 0" max="3 2 1">
    Logic adapter: a redstone signal that can stop the reactor.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="22" />
</GameScene>

## Build it

1. A box of <ItemLink id="mekanismgenerators:fission_reactor_casing" />. All edges are casing. The walls may be <ItemLink id="mekanismgenerators:reactor_glass" />, so you can look in.
2. Inside: towers of <ItemLink id="mekanismgenerators:fission_fuel_assembly" />, and one <ItemLink id="mekanismgenerators:control_rod_assembly" /> on top of each. Do not put two towers side by side at first: towers with space around them stay cooler.
3. Four ports in the walls. Sneak and click them with the <ItemLink id="mekanism:configurator" /> to choose: input, output coolant, output waste.
4. Red sparks run over it when the shape is right.

## Start it slowly

1. Connect water and wait until the tank is **full**.
2. Connect the steam to a turbine, and the waste to a <ItemLink id="mekanism:radioactive_waste_barrel" />.
3. Give it fuel. Set a very small burn rate, and press Activate.
4. Watch the temperature for some minutes. If it stays still, make the burn rate a little higher. Wait again.

## Keep the house

* **SCRAM** is the red button. It stops the reactor at once. Use it first and ask questions later.
* If the turbine is full, the steam has no way out, and the reactor gets hot. This is how most of them end.
* If damage goes up, SCRAM and let it cool. Above 100 percent damage it can melt down, and that is an explosion.
* There is **no radiation** in this pack. The hole in the floor is real, though.
* Set the logic adapter to a warning, such as high temperature, and let that signal stop the reactor.
* Build it away from home. Everybody says that they will move it later.

## If it does not form

* A tower has no control rod, or the rod is not on the top.
* An edge or corner is glass. Only the flat parts of the walls may be glass.

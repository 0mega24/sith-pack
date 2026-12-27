---
navigation:
  title: "Mekanism: The Colored Sides"
  icon: mekanism:configurator
  parent: mek/index.md
  position: 1
item_ids:
  - mekanism:configurator
  - mekanism:basic_energy_cube
  - mekanism:basic_universal_cable
---

# Mekanism: The Colored Sides

Every Mekanism machine has six sides, and each side has a job. The color shows the job. If items do not go in or come out, this is the page.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/mektube.snbt" />
  <BoxAnnotation color="#ffcc33" min="6 2 1" max="7 3 2">
    Ore comes in here, at the left.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="5 2 1" max="6 3 2">
    The smelter. Open it and look for the tab with the colored sides.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="4 2 1" max="5 3 2">
    The results leave here, at the right. That side of the machine must be an output.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="5 2 2" max="6 3 3">
    Power comes in at the back.
  </BoxAnnotation>
  <LineAnnotation color="#8f6fc0" from="2 2.5 1.5" to="5 2.5 1.5" thickness="0.16" />
  <LineAnnotation color="#8f6fc0" from="6 2.5 1.5" to="8 2.5 1.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="4 2.5 2.5" to="5.5 2.5 2.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="5.5 2.5 2" to="5.5 2.5 2.5" thickness="0.16" />
  <IsometricCamera yaw="205" pitch="25" />
</GameScene>

## Set the sides

1. Open the machine. Click the tab with the small cube at the left edge.
2. You see the machine unfolded: front, back, left, right, top and bottom.
3. Click a side until its color says what you want. Hold the mouse on it to read the name of the color.
4. Do this for each kind: items, energy, gas. They are different tabs at the top.

A new smelter takes items at the left and gives them at the right. It does not give at the bottom until you say so.

## Let it push

Switch on **auto-eject** in the same window. Now the machine pushes its results into the pipe or chest at every output side. Without it, a pipe must pull.

## If it does not work

* Left and right are meant as you see them when you stand in front of the machine.
* The pipe side is on "None". Sneak and click the end with the <ItemLink id="mekanism:configurator" />.
* An energy cube gives power on **one** side only at first: its front. Change it in the same way.
* The redstone setting is on "High" and there is no signal.

<RecipeFor id="mekanism:configurator" />

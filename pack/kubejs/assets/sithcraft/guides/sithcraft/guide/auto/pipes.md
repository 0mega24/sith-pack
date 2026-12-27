---
navigation:
  title: "Level 2: Pipes"
  icon: pipez:item_pipe
  parent: auto/index.md
  position: 2
item_ids:
  - pipez:item_pipe
  - pipez:energy_pipe
  - pipez:fluid_pipe
  - pipez:universal_pipe
  - pipez:wrench
  - mekanism:basic_logistical_transporter
---

# Level 2: Pipes

A pipe carries items between any number of blocks. Two mods make the most common ones, and both work the same way: **a pipe does nothing until one side is told to pull.**

## Pipez

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/tier2.snbt" />
  <BoxAnnotation color="#ffcc33" min="11 3 3" max="12 4 4">
    The barrel with ore.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="10 3 3" max="11 4 4">
    This end pulls out of the barrel. You can see it: the end that pulls is thicker than the others.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="9 2 3" max="10 3 4">
    A smelter. Its top takes ore, its bottom is set to give ingots.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="9 1 3" max="10 2 4">
    Under each smelter the pipe pulls again, this time at the bottom of the smelter.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 3" max="2 2 4">
    The barrel for the ingots.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="2 2 4" max="10 3 5">
    A second pipe, for power. It pulls at the energy cube.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

1. Put pipes from the chest over the machines. They connect by themselves.
2. Take the <ItemLink id="pipez:wrench" />. **Sneak and click** the end of the pipe at the chest. It gets thicker: now it pulls.
3. Every other end only gives. So the ore goes into the machines.
4. Do the same below the machines with a new pipe: pull at each machine, and let it end at a chest.

Click a thick end with an empty hand to open its settings. It fills the nearest machine first. To give every machine a share, put in an <ItemLink id="pipez:improved_upgrade" /> and set it to "Round Robin". Filters want an <ItemLink id="pipez:advanced_upgrade" />.

## Mekanism

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/mektube.snbt" />
  <BoxAnnotation color="#ffcc33" min="8 2 1" max="9 3 2">
    The barrel with ore.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="7 2 1" max="8 3 2">
    This side is set to Pull with the configurator.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="5 2 1" max="6 3 2">
    The smelter takes ore on one side and gives ingots on the other.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 2 1" max="2 3 2">
    The barrel for the ingots.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="3 2 2" max="6 3 3">
    A universal cable brings power to the back.
  </BoxAnnotation>
  <LineAnnotation color="#8f6fc0" from="2 2.5 1.5" to="5 2.5 1.5" thickness="0.16" />
  <LineAnnotation color="#8f6fc0" from="6 2.5 1.5" to="8 2.5 1.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="4 2.5 2.5" to="5.5 2.5 2.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="5.5 2.5 2" to="5.5 2.5 2.5" thickness="0.16" />
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

1. Put <ItemLink id="mekanism:basic_logistical_transporter" /> between the chest and the machine.
2. Take the <ItemLink id="mekanism:configurator" /> in "Configurate" mode. **Sneak and click** the side at the chest until it says "Pull".
3. The machine must give its result by itself: open it, side tab, and switch on auto-eject. See [Mekanism sides](../mek/sides.md).

## If nothing moves

* No end pulls. This is the reason in nine of ten cases.
* The ingots go back into the ore chest. You used one pipe for both ways. Use two pipes that do not touch.
* Two pipes side by side joined each other. Sneak and click the joint with the wrench to cut it.
* The machine does not accept items on that side.

Pipes can be faster: <ItemLink id="pipez:basic_upgrade" /> and the ones after it go into the end that pulls.

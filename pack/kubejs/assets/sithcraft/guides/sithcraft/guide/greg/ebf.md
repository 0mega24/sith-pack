---
navigation:
  title: "Electric Blast Furnace"
  icon: gtceu:electric_blast_furnace
  parent: greg/index.md
  position: 6
item_ids:
  - gtceu:electric_blast_furnace
  - gtceu:maintenance_hatch
  - gtceu:cupronickel_coil_block
  - gtceu:heatproof_machine_casing
  - gtceu:lv_muffler_hatch
  - gtceu:lv_energy_input_hatch
---

# Electric Blast Furnace

This furnace makes aluminium, stainless steel and every better metal after that. You will build it once and look at it for the rest of the game.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/ebf.snbt" />
  <BoxAnnotation color="#ff88cc" min="2 1 1" max="3 2 2">
    The controller. Click it: it tells you what is wrong.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 1 1" max="4 2 2">
    Input bus: ingots and dust, and the programmed circuit.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 1" max="2 2 2">
    Output bus: the finished ingots.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="1 1 2" max="2 2 4">
    Two energy hatches. The first recipes need both.
  </BoxAnnotation>
  <BoxAnnotation color="#ff6655" min="3 1 2" max="4 2 3">
    Maintenance hatch. A new one is broken. Repair it first.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="1 2 1" max="4 4 4">
    Two rings of heating coils, with an empty middle.
  </BoxAnnotation>
  <BoxAnnotation color="#ff6655" min="2 4 2" max="3 5 3">
    Muffler, in the middle of the top. Keep the block above it free.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="25" />
</GameScene>

## Build it

1. Bottom, 3 by 3: heatproof casings, with the controller in the front middle. The buses and hatches take the place of casings.
2. Two rings of 8 <ItemLink id="gtceu:cupronickel_coil_block" />. The middle stays empty.
3. Top, 3 by 3: heatproof casings, with the <ItemLink id="gtceu:lv_muffler_hatch" /> in the center.
4. Many recipes need a gas. Swap one bottom casing for a <ItemLink id="gtceu:lv_input_hatch" />.

## Start it

1. **Repair the maintenance hatch.** Take a wrench, a screwdriver, a soft mallet, a hammer, a wire cutter and a crowbar with you. Open the hatch and click its slot with an empty hand. <ItemLink id="gtceu:duct_tape" /> also works.
2. Connect power to both energy hatches.
3. Put a programmed circuit in the input bus when the recipe shows one.

Try steel first: wrought iron ingots, and oxygen in the input hatch.

## If it does not start

* **It forms, but nothing happens**: the maintenance hatch. It is always the maintenance hatch.
* **Not enough energy**: one LV hatch is too little for 120 EU/t. Use two.
* **The temperature is too low**: that metal needs better coils.
* **The muffler is blocked**: you put something above it. A lamp, probably.
* The output bus is full.

The coils are made in the assembler. EMI shows the recipe.

<Row>
  <RecipeFor id="gtceu:electric_blast_furnace" />
  <RecipeFor id="gtceu:maintenance_hatch" />
</Row>

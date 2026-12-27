---
navigation:
  title: "FE to EU"
  icon: gtceu:lv_4a_energy_converter
  parent: greg/index.md
  position: 5
item_ids:
  - gtceu:lv_1a_energy_converter
  - gtceu:lv_4a_energy_converter
  - gtceu:mv_1a_energy_converter
  - gtceu:mv_4a_energy_converter
---

# FE to EU

GregTech speaks EU. Mekanism, Powah and nearly all others speak FE. This block translates, so one good reactor can feed everything you own.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/convert.snbt" />
  <BoxAnnotation color="#ffcc33" min="6 1 1" max="7 2 2">
    An energy cube full of FE. A solar panel, a reactor or a Powah cell is just as good.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="4 1 1" max="6 2 2">
    A Mekanism cable, up to the converter.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="3 1 1" max="4 2 2">
    The converter. The marked front is where the EU comes out.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 1" max="3 2 2">
    From here on: a GregTech cable.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="2 2 1" max="3 3 2">
    A machine above the cable.
  </BoxAnnotation>
  <LineAnnotation color="#54c483" from="4 1.5 1.5" to="6 1.5 1.5" thickness="0.16" />
  <IsometricCamera yaw="205" pitch="25" />
</GameScene>

## Build it

1. Put down the converter with its **front** toward the GregTech side.
2. FE cable at any other side, GregTech cable at the front.
3. Click it with a soft mallet to change the direction: FE to EU, or EU to FE. The text above your bar tells you which one it is now.

## Which one?

The name says it: **LV 4A** gives 32 volts and up to 4 amps. That is enough for about four LV machines. Take the voltage of your machines, never a higher one.

## If nothing comes out

* It is in the wrong direction. A new one starts as "FE converter". Look at its tooltip, and use the mallet.
* The front points at a wall.
* Your FE cable does not give power there. A Mekanism energy cube only gives power on the side that is set to output, and that is the front at first.

<Row>
  <RecipeFor id="gtceu:lv_1a_energy_converter" />
  <RecipeFor id="gtceu:lv_4a_energy_converter" />
</Row>

## The other way is free

GregTech cables give their power to FE machines too. A Mekanism smelter beside a GregTech cable just works, with no converter: 1 EU is 4 FE.

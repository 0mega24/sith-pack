---
navigation:
  title: "Power and Voltage"
  icon: gtceu:tin_single_cable
  parent: greg/index.md
  position: 4
item_ids:
  - gtceu:lv_steam_turbine
  - gtceu:lv_battery_buffer_4x
  - gtceu:tin_single_cable
  - gtceu:tin_quadruple_cable
  - gtceu:lv_combustion
---

# Power and Voltage

Two numbers rule here. **Volts** say how hard the power pushes, **amps** say how much of it there is. A garden hose: pressure and width.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/gtpower.snbt" />
  <BoxAnnotation color="#ffcc33" min="7 1 1" max="8 2 3">
    Two steam turbines. Each one gives 1 amp of 32 volts at its front.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="5 1 1" max="7 2 3">
    A cable that is wide enough for both.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="4 1 1" max="5 2 2">
    A battery buffer. It keeps power for later, and gives it out at its front.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="0 1 2" max="4 2 3">
    Machines take power from the cable on any side except their front.
  </BoxAnnotation>
  <IsometricCamera yaw="210" pitch="30" />
</GameScene>

| Tier | Volts | You are here when you have |
| --- | --- | --- |
| LV | 32 | steel |
| MV | 128 | aluminium |
| HV | 512 | stainless steel |
| EV | 2,048 | titanium |
| IV | 8,192 | tungstensteel |

## Three rules

1. **Never give a machine more volts than it is made for.** An LV machine on an MV cable explodes. A transformer makes volts smaller.
2. **Do not send more amps than the cable holds.** A 1x cable holds the fewest, a 4x cable four times as many. Too many, and the cable burns away.
3. **Cables lose a little on each block.** Keep them short, and use cable with rubber. A bare wire loses more, and it bites.

## Build it

1. A steam turbine beside your boiler, with steam in.
2. A cable from the **front** of the turbine to a battery buffer. Put batteries in the buffer: without a battery it does nothing.
3. A cable from the front of the buffer along your machines.

## If a machine has no power

* The cable starts at the wrong side of the generator.
* The cable is not connected. Click it with a wire cutter on the side that must join.
* The recipe wants a higher tier than the machine. EMI shows the EU of each recipe.

Power from another mod? See the [converter](converter.md).

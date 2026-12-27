---
navigation:
  title: "Large Boiler"
  icon: gtceu:bronze_large_boiler
  parent: greg/index.md
  position: 3
item_ids:
  - gtceu:bronze_large_boiler
  - gtceu:bronze_firebox_casing
  - gtceu:bronze_pipe_casing
---

# Large Boiler

Water and fuel in, a lot of steam out. Steam runs the first machines, and turbines that make electricity.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/boiler.snbt" />
  <BoxAnnotation color="#ff88cc" min="2 2 1" max="3 3 2">
    The controller.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 1 1" max="4 2 2">
    Input bus: fuel goes in here.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 1" max="2 2 2">
    Input hatch: water goes in here.
  </BoxAnnotation>
  <BoxAnnotation color="#ff6655" min="2 1 1" max="3 2 2">
    Muffler: the smoke comes out. One block of air in front of it, always.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="2 4 2" max="3 5 3">
    Output hatch: steam, at the top.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="3 1 2" max="4 2 3">
    Maintenance hatch.
  </BoxAnnotation>
  <IsometricCamera yaw="215" pitch="22" />
</GameScene>

## Build it

1. Bottom layer: 3 by 3 <ItemLink id="gtceu:bronze_firebox_casing" />. The hatches for fuel and water, the muffler and the maintenance hatch take the place of some of them.
2. Three layers of <ItemLink id="gtceu:bronze_brick_casing" /> on it. In the middle of the first two of these layers goes a <ItemLink id="gtceu:bronze_pipe_casing" />.
3. The controller is in the front, just above the bottom layer.
4. The **ULV Output Hatch** for steam goes in one of the upper layers.

## Start it

**Water first, then fire.** Fill the water, then add fuel. It takes a while to get hot, and then the steam comes.

## Please read this one

A hot boiler without water is quiet. When water comes back into it, it explodes. If the water stopped: take out the fuel, let it get cold, and only then give it water again. An endless water source on the hatch keeps you safe.

## If it does not start

* The [maintenance hatch](ebf.md) needs its tools first.
* The muffler has a block in front of it.
* The steam tank is full, because nobody uses the steam.

<RecipeFor id="gtceu:bronze_large_boiler" />

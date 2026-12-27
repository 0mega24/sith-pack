---
navigation:
  title: "Draconic: Energy Core"
  icon: draconicevolution:energy_core
  parent: build/index.md
  position: 23
item_ids:
  - draconicevolution:energy_core
  - draconicevolution:energy_core_stabilizer
  - draconicevolution:energy_pylon
---

# Draconic: Energy Core

A battery the size of a moon. The small one is one block and four stabilizers, and it already holds more than you can use this week.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/ecore.snbt" />
  <BoxAnnotation color="#ff88cc" min="5 3 5" max="6 4 6">
    The core.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="10 3 5" max="11 4 6">
    Four stabilizers, one on each side, in a straight line with the core.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="0 3 5" max="1 4 6">
    Stabilizer.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="5 3 10" max="6 4 11">
    Stabilizer.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="5 3 0" max="6 4 1">
    Stabilizer.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="6 1 6" max="7 2 7">
    An energy pylon. Power goes in and out through this block.
  </BoxAnnotation>
  <LineAnnotation color="#ffcc33" from="10 3.5 5.5" to="1 3.5 5.5" thickness="0.12" />
  <LineAnnotation color="#ffcc33" from="5.5 3.5 10" to="5.5 3.5 1" thickness="0.12" />
  <IsometricCamera yaw="215" pitch="22" />
</GameScene>

## Build it

1. Put the <ItemLink id="draconicevolution:energy_core" /> high enough: it becomes a ball around this block.
2. Put four <ItemLink id="draconicevolution:energy_core_stabilizer" /> in straight lines from it, on the four sides, at most 15 blocks away. For the larger tiers leave room for the ball.
3. Click the core. Choose the tier with "Tier Up". It shows if the stabilizers are right.
4. Tier 1 needs no other blocks. Press "Activate".

## Get power in and out

1. Put an <ItemLink id="draconicevolution:energy_pylon" /> lower than the core and at most 18 blocks to the side. The core must be active.
2. Put a block of **glass** on top of it. The glass must be on the side of the core: a pylon above the core has its glass below. The glass becomes a ball.
3. Click the **ball** (not the pylon) to change between input and output. You need one for each.
4. Connect your cable to the pylon.

## Larger

From tier 2 on the core wants a real ball of draconium blocks around it, from tier 4 with redstone blocks inside. Tier 8 wants awakened draconium too. The button "Toggle Build Guide" shows ghosts where they go. "Assemble Core" places them from your pocket. From tier 5 on the stabilizers must be large too: nine stabilizers in a flat 3 by 3, each.

## If it says invalid

* **Stabilizer configuration invalid**: one is not on the line, or it is more than 15 blocks away.
* **Core structure invalid**: a block is missing. Use the build guide.

<Row>
  <RecipeFor id="draconicevolution:energy_core" />
  <RecipeFor id="draconicevolution:energy_core_stabilizer" />
  <RecipeFor id="draconicevolution:energy_pylon" />
</Row>

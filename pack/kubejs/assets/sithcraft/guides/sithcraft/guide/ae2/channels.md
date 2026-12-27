---
navigation:
  title: "Channels (Forget Them)"
  icon: ae2:fluix_smart_cable
  parent: ae2/index.md
  position: 2
item_ids:
  - ae2:controller
  - ae2:fluix_smart_cable
  - ae2:fluix_smart_dense_cable
  - ae2:fluix_covered_dense_cable
---

# Channels (Forget Them)

Every video about AE2 talks about channels: 8 on a cable, 32 on a thick cable, and long tears. **In this pack channels are unlimited.** Put as many devices on one cable as you like.

<GameScene fullWidth={true} zoom="5" interactive={true}>
  <ImportStructure src="../assets/channels.snbt" />
  <BoxAnnotation color="#ff88cc" min="0 1 1" max="1 3 2">
    A controller. It is not necessary in this pack, but it gives a network a good center.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="1 1 1" max="9 2 2">
    One thin cable.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 2 1" max="9 3 2">
    Eight devices. A hundred would also be fine.
  </BoxAnnotation>
  <IsometricCamera yaw="205" pitch="25" />
</GameScene>

## What that means for you

* The thick dense cable is only for looks.
* You never need to count. If a device is dark, it is not a channel problem.
* When a guide tells you to add a controller, a second cable or a P2P tunnel "for the channels", skip that part.

## What is still true

* All controller blocks of one network must touch each other. Two groups in one network, and it stops.
* Two cables of different colors do not join. Uncolored cable joins with every color.
* A part on a cable needs power. Hold the mouse on it: it says "Device Offline" when it has none.

<RecipeFor id="ae2:fluix_smart_cable" />

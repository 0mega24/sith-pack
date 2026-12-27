---
navigation:
  title: "LaserIO"
  icon: laserio:laser_node
  parent: auto/index.md
  position: 3
item_ids:
  - laserio:laser_node
  - laserio:laser_connector
  - laserio:laser_wrench
  - laserio:card_item
  - laserio:card_fluid
  - laserio:card_energy
---

# LaserIO

Boxes that send items through a beam of light. No pipes on the floor, and one box can do items, fluids and power together.

<GameScene fullWidth={true} zoom="6" interactive={true}>
  <ImportStructure src="../assets/laser.snbt" />
  <BoxAnnotation color="#ffcc33" min="8 1 1" max="9 2 2">
    The chest with ore.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="7 1 1" max="8 2 2">
    A node. On the side at the chest it holds an Item Card in Extract mode.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="4 2 1" max="5 3 2">
    A node above the furnace. Its bottom side holds an Item Card in Insert mode.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="1 1 1" max="2 2 2">
    A node beside the last chest, with an Insert card. A card that extracts, at the furnace, sends to it.
  </BoxAnnotation>
  <LineAnnotation color="#ff6655" from="7.5 1.5 1.5" to="4.5 2.5 1.5" thickness="0.12" />
  <LineAnnotation color="#ff6655" from="4.5 2.5 1.5" to="1.5 1.5 1.5" thickness="0.12" />
  <IsometricCamera yaw="210" pitch="25" />
</GameScene>

1. Put a <ItemLink id="laserio:laser_node" /> against each chest and machine.
2. Take the <ItemLink id="laserio:laser_wrench" />. **Sneak and click** the first node, then click the next one. A beam shows that they are joined. The beam reaches 8 blocks.
3. Click a node on the side that touches the chest and put an <ItemLink id="laserio:card_item" /> in it.
4. Click the card and choose: **Extract** where items come from, **Insert** where they must go.

## If nothing moves

* The card is in the wrong side of the node. The buttons at the top of the screen show which side you see.
* The two cards have different channels (the color). Only cards of the same color talk to each other.
* The node is more than 8 blocks away. Put a <ItemLink id="laserio:laser_connector" /> between them.
* It is slow. One card moves 8 items a second. Put a <ItemLink id="laserio:overclocker_card" /> in the card.

Do you want coal in the side and ore in the top of a furnace? Use two colors: one for coal, one for ore.

<Row>
  <RecipeFor id="laserio:laser_node" />
  <RecipeFor id="laserio:laser_wrench" />
</Row>

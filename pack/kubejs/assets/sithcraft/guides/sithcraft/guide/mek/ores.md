---
navigation:
  title: "Mekanism: More Metal from One Ore"
  icon: mekanism:enrichment_chamber
  parent: mek/index.md
  position: 2
item_ids:
  - mekanism:enrichment_chamber
  - mekanism:purification_chamber
  - mekanism:chemical_injection_chamber
  - mekanism:chemical_dissolution_chamber
  - mekanism:crusher
---

# Mekanism: More Metal from One Ore

Two ingots from one ore is easy. Five is a small factory. Each step keeps the machines of the step before, so nothing is wasted.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/meka.snbt" />
  <BoxAnnotation color="#ffffff" min="1 1 3" max="2 2 4">
    Purifying: ore becomes clumps.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="4 1 3" max="5 2 4">
    Crushing: clumps become dirty dust.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="7 1 3" max="8 2 4">
    Enriching: dirty dust becomes clean dust.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="10 1 3" max="11 2 4">
    Smelting: dust becomes ingots.
  </BoxAnnotation>
  <LineAnnotation color="#8f6fc0" from="2 1.5 3.5" to="4 1.5 3.5" thickness="0.16" />
  <LineAnnotation color="#8f6fc0" from="5 1.5 3.5" to="7 1.5 3.5" thickness="0.16" />
  <LineAnnotation color="#8f6fc0" from="8 1.5 3.5" to="10 1.5 3.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 1.5 4.5" to="11 1.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 1.5 4" to="1.5 1.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="4.5 1.5 4" to="4.5 1.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="7.5 1.5 4" to="7.5 1.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="10.5 1.5 4" to="10.5 1.5 4.5" thickness="0.16" />
  <IsometricCamera yaw="205" pitch="22" />
</GameScene>

| From one ore block | Machines in order | You also need |
| --- | --- | --- |
| 2 ingots | Enrichment Chamber, smelter | power |
| 3 ingots | Purification Chamber, Crusher, Enrichment Chamber, smelter | oxygen |
| 4 ingots | Chemical Injection Chamber, then the line for 3 | hydrogen chloride |
| 5 ingots | Chemical Dissolution Chamber, Chemical Washer, Chemical Crystallizer, then the line for 4 | sulfuric acid and water |

## Start with two

1. <ItemLink id="mekanism:enrichment_chamber" /> and <ItemLink id="mekanism:energized_smelter" /> side by side.
2. Set the right side of the first to output, and the left side of the second to input. Switch on auto-eject.
3. Ore in, two ingots out.

## Then three

Oxygen comes from an <ItemLink id="mekanism:electrolytic_separator" /> with water in it. It also makes hydrogen: let the hydrogen go, or burn it for power. If the hydrogen tank is full, the oxygen stops too.

## If it stops

* A gas tank is full. Open the machine and set the gas you do not want to "Dumping excess".
* Raw ore gives a little less than an ore block. Mine with Silk Touch to get the block.

One machine that does many at once: sneak and click it with a tier installer, and it becomes a factory.

Prefer GregTech? It gives fewer ingots and more by-products: [the Big Line](../auto/ore-line.md).

<Row>
  <RecipeFor id="mekanism:enrichment_chamber" />
  <RecipeFor id="mekanism:purification_chamber" />
</Row>

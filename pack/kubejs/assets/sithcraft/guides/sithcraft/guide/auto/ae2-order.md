---
navigation:
  title: "Level 4: Make It When Asked"
  icon: ae2:pattern_provider
  parent: auto/index.md
  position: 5
item_ids:
  - ae2:pattern_provider
  - ae2:molecular_assembler
  - ae2:pattern_encoding_terminal
  - ae2:blank_pattern
  - ae2:64k_crafting_storage
  - ae2:1k_crafting_storage
  - ae2:crafting_accelerator
  - ae2:crafting_unit
---

# Level 4: Make It When Asked

You click on an item that you do not have. The network makes it, with every part that it needs, and puts it on your screen. Four things together do this.

<GameScene fullWidth={true} zoom="4" interactive={true}>
  <ImportStructure src="../assets/tier4.snbt" />
  <BoxAnnotation color="#ffcc33" min="5 1 3" max="8 4 4">
    Pattern providers and molecular assemblers, one beside the other. The assembler is a crafting table for the network.
  </BoxAnnotation>
  <BoxAnnotation color="#ff88cc" min="8 1 5" max="10 4 6">
    The crafting CPU: storage, helpers and a screen in one solid block. It remembers the order.
  </BoxAnnotation>
  <BoxAnnotation color="#ffffff" min="8 3 3" max="9 4 4">
    The pattern terminal. Here you write a recipe on a blank pattern.
  </BoxAnnotation>
  <BoxAnnotation color="#ffcc33" min="3 1 4" max="4 2 5">
    A provider in front of real machines. It hands them the parts.
  </BoxAnnotation>
  <BoxAnnotation color="#66ccff" min="2 1 3" max="3 2 4">
    An interface between the machines. They push the results into it, and so back into the network.
  </BoxAnnotation>
  <BoxAnnotation color="#7fe07f" min="1 3 3" max="4 4 6">
    Power for the machines.
  </BoxAnnotation>
  <LineAnnotation color="#54c483" from="1.5 2.5 5.5" to="2 2.5 5.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="3 2.5 5.5" to="3.5 2.5 5.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 3.5 4.5" to="3.5 3.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 3 3.5" to="1.5 3.5 3.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 3 4.5" to="1.5 3.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="2.5 3 5.5" to="2.5 3.5 5.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="3.5 3 3.5" to="3.5 3.5 3.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="3.5 3 4.5" to="3.5 3.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 2.5 5" to="1.5 2.5 5.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="1.5 3.5 3.5" to="1.5 3.5 4.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="2.5 3.5 4.5" to="2.5 3.5 5.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="3.5 2.5 5" to="3.5 2.5 5.5" thickness="0.16" />
  <LineAnnotation color="#54c483" from="3.5 3.5 3.5" to="3.5 3.5 4.5" thickness="0.16" />
  <IsometricCamera yaw="210" pitch="22" />
</GameScene>

## Build it

1. **The CPU.** Put one crafting storage down. It is already a CPU. Larger ones must be a solid box, without holes. Each <ItemLink id="ae2:crafting_accelerator" /> lets it do one more thing at the same time.
2. **The crafter.** Put an <ItemLink id="ae2:pattern_provider" /> beside an <ItemLink id="ae2:molecular_assembler" />, and a cable on the provider.
3. **The pattern.** Open the <ItemLink id="ae2:pattern_encoding_terminal" />, put in blank patterns, lay out the recipe (EMI has a + button for it) and press the arrow.
4. **Put the pattern in the provider.** Now the item shows "Craft" on your terminal.
5. Click it with the middle mouse button, choose how many, and press Start.

## For machines instead of a crafting table

1. In the pattern terminal choose the **processing** tab. Write what goes in and what comes out. The network believes what you write, so write the truth.
2. Put the provider against the machine. It pushes the parts in.
3. The result must come back: let the machine push into an <ItemLink id="ae2:interface" /> on the network, or put an import bus on it.

## If it does not work

* "Missing" in red: the network has no pattern and no stock for that part.
* The order stops at the machine. The parts went in, but nothing came back. Look at step 3.
* The CPU is not one solid box, or it is too small for the order. A 1k storage is full very soon.
* Wrong amount in a processing pattern: the order waits forever for items that never come. Cancel it and correct the pattern.

<Row>
  <RecipeFor id="ae2:pattern_provider" />
  <RecipeFor id="ae2:molecular_assembler" />
  <RecipeFor id="ae2:pattern_encoding_terminal" />
</Row>

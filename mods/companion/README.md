# Sith Companion

The mod that belongs to Sithcraft. Forge 1.20.1.

![A party cannon, a matter press and an experience fountain in a garden](../../docs/images/garden.jpg)

| Thing | What it does |
|---|---|
| Quest Mailbox | Gives items to every quest that wants them, by hand, hopper or pipe. Rewards arrive in it |
| Experience Fountain | Turns bottles and compressed items into levels, and stores yours. It keeps them when you move it |
| Party Cannon | Throws eggs, snowballs, fireworks and all else you put in. An egg lands as a chicken |
| Honest TNT Duplicator | TNT and power in, more TNT out |
| Matter Press | Packs 160 items into one. With a redstone signal it opens them again |
| Pocket Compactor | The press for your pocket: right-click it with an item, and it presses that item while you mine |
| Scrapbook | Writes down your first times |
| House Critic's Card | Scores the room you stand in |
| Oops Button | Takes back the last block you broke or placed. A broken one costs what it dropped. Five times, then sleep |
| Friend Compass | Points at your friend, or at your bed |
| Fortune Cookie | Says something true |
| Enchanted books | Each enchantment has its own cover color and item. The level is in Roman numerals, gold at the highest. A plus means more than one |

![Enchanted books in many colors, each with a small item and a Roman numeral](../../docs/images/enchanted-books.webp)

Crouch at a friend with an empty hand for a high five. Hold **H** on an item to see which quest wants it. **F6** opens
the Sithcraft Helper.

The quest book opens each page in the middle, as large as it fits, with the name of every quest under its icon. A quest
that repeats shows its price or its pay.

## Keys and settings

The keys are in Options, Controls, Key Binds, under "Sith Companion": a key, a mouse button, or none.

| File | What you can change |
|---|---|
| `config/sithcompanion-common.toml` | Experience per level, highest enchantment levels, gun parts, fountain speed, high fives, pets that come home, parties, the time of the Oops Button, crouches for a dance |
| `config/sithcompanion-client.toml` | Floating items, names under quests, pages that open in the middle, enchanted book covers |

## Compressed items

47 materials have tiers: stone, crops, mob drops, metals and gems.

| Tier | Holds | Opens again | Good for |
|---|---|---|---|
| Pressed | 160 | yes | large recipes: 160 iron and 160 coal, one TNT, 160 steel |
| Dense | 25,600 | yes | with an AE2 singularity in the void: two metal singularities |
| Collapsed | 409,600 | no | an ME cell that never runs out of that item |

The Ultimate Singularity takes every metal singularity, or one dense item of each of the nine stones, the nine crops or
the nine mob drops.

The list is [compression.json](src/main/resources/compression.json). A pack can bring its own in
`config/sithcompanion/compression.json`, and KubeJS can add steps:

```js
event.custom({ type: 'sithcompanion:press', ingredient: { item: 'minecraft:snowball' }, count: 160,
  result: { item: 'minecraft:blue_ice' }, back: { item: 'minecraft:snowball', count: 120 } })
```

Leave `back` out and the step is one way. A step that gives back more than it takes does not load.

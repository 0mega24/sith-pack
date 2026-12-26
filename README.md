<p align="center">
  <b>Sithcraft: a Minecraft 1.20.1 pack where the mods need each other.</b><br>
  291 mods, 24 chapters from Alpha to Omega, and 3,612 recipes that cross from one mod to the next.<br>
  Four seals open the Holocron. The Holocron opens everything else.
</p>

<p align="center"><img src="art/items.png" alt="Custom items drawn as small 3D models"></p>

> [!NOTE]
> **Work in progress.** The recipes, items and mods are in the pack. The quest book still has its first
> version; the 24 chapters are planned in `recipes/chapters.txt`.

## Play

You need [Prism Launcher](https://prismlauncher.org) and about 7 GB of free memory.

1. Make an instance: Minecraft 1.20.1, Forge 47.4.0.
2. Put [packwiz-installer-bootstrap.jar](https://github.com/packwiz/packwiz-installer-bootstrap/releases)
   in the instance's `minecraft` folder.
3. In Settings, Custom commands, set the pre-launch command:

```sh
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/0mega24/sithcraft/main/pack/pack.toml
```

4. Press Launch. Each start fetches only what changed. Your keys, video settings and shaders are never touched.

## What is different

- **Better, not longer.** Most new recipes are a cheaper way to something you already know, through a mod you
  have not tried. The original recipe still works.
- **Something for the items nobody could make.** Creative tiers and loot-only relics get a real recipe.
- **Guns grow up.** The first pistol is iron. The minigun wants titanium, an atomic alloy and Blood Magic slates.
- **TNT is a crafting table.** Drop an iron block and a coal block, light the fuse, pick up twelve steel.
- **The world is a machine.** Drop an anvil on ingots for plates. Let lightning mix your alloys. Feed a hoglin a
  gold block. Six ways to craft with no machine at all, from the first day to the last, and all of them automate.
- **A place for the millionth cobblestone.** A Matter Press packs 160 items into one, and 160 of those into one
  more. See below.
- **Easy, not trivial.** Early game has no locks. Only the last table and the creative items need the Holocron.

## Compressed items

47 materials have tiers: stone, crops, mob drops, metals and gems.

| Tier | Holds | Opens again | Good for |
|---|---|---|---|
| Pressed | 160 | yes | bulk recipes: 160 iron and 160 coal, one TNT, 160 steel |
| Dense | 25,600 | yes | two singularities, without power: drop it into the void with an AE2 singularity |
| Collapsed | 409,600 | no | an ME cell that never runs out of that item |

- **Matter Press**: takes items by hand, hopper or pipe. A redstone signal makes it open tiers instead.
- **Pocket Compactor**: carry it or wear it. Right-click it with an item, and it presses that item while you mine.
  It leaves a stack loose for building.
- **Experience Fountain**: eats any tier. One dense rotten flesh is about 230 levels.
- **Four roads to the Ultimate Singularity**: every metal singularity, or one dense item of each of the nine
  stones, the nine crops, or the nine mob drops.

The materials are one file, [compression.json](mods/companion/src/main/resources/compression.json). A pack can bring
its own in `config/sithcompanion/compression.json`, and scripts can add steps:

```js
event.custom({ type: 'sithcompanion:press', ingredient: { item: 'minecraft:snowball' }, count: 160,
  result: { item: 'minecraft:blue_ice' }, back: { item: 'minecraft:snowball', count: 120 } })
```

Leave `back` out and the step is one way. A step that gives back more than it takes does not load.

## Folders

| Folder | What is in it |
|---|---|
| `pack/` | the [packwiz](https://packwiz.infra.link) pack: mod links, configs, quests, KubeJS scripts |
| `recipes/` | recipes and chapters as text, and the rules that write whole families of them |
| `art/` | the item models, built from boxes |
| `mods/companion/` | Sith Companion: world crafting, compressed items, Quest Mailbox, gun tuning, scrapbook |
| `mods/justdirethings/` | [Just Dire Things](mods/justdirethings/README.md) for Forge 1.20.1 |
| `mods/modularbees/` | [Modular Bees](mods/modularbees/README.md) for Forge 1.20.1, with more hive parts |

## Change something

**A recipe** is one line in `recipes/recipes.txt`: chapter, kind, machine, inputs, output, a short line about it.
This one makes four TNT from one, in an explosion:

```
8|short|blast|minecraft:tnt minecraft:gunpowder|minecraft:tnt*4|TNT duplication, now as an official recipe
```

`recipes/build.py` stops when an item does not exist, when two recipes want the same inputs in one machine, or when a
recipe can never match. It reads `out/recipe_dump.json`, which `recipe_dump.js` in the pack writes from a running game.

```sh
python3 recipes/build.py out
cp out/recipes.js pack/kubejs/server_scripts/cross_recipes.js
cp out/items.js pack/kubejs/startup_scripts/cross_items.js
python3 art/models.py pack/kubejs/assets/kubejs   # needs Pillow and NumPy
```

**A mod or a config** changes in `pack/`:

```sh
cd pack
packwiz curseforge add some-mod
packwiz refresh
```

**The three mods** are one Gradle build. It needs JDK 17. The second task starts a Forge server and plays through the
tests:

```sh
cd mods
./gradlew build
./gradlew :companion:runGameTestServer
```

## License

MIT for the scripts, recipes, models, text and Sith Companion. Just Dire Things is MIT by Direwolf20 and Modular Bees is
LGPL-3.0 by GlodBlock; each folder has its licence and says what changed. Every other mod is downloaded from its own page.

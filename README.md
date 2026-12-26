<p align="center">
  <b>Sith: a Minecraft 1.20.1 pack where the mods need each other.</b><br>
  288 mods, 24 chapters from Alpha to Omega, and 3,377 recipes that cross from one mod to the next.<br>
  Four seals open the Holocron. The Holocron opens everything else.
</p>

<p align="center"><img src="images/items.png" alt="65 custom items drawn as small 3D models"></p>

> [!NOTE]
> **Work in progress.** `pack/` is the pack as people play it today. The new recipes, items and
> companion mod in `design/`, `art/` and `mod/` are not in it yet.

## Play

You need [Prism Launcher](https://prismlauncher.org) and about 7 GB of free memory.

1. Make an instance: Minecraft 1.20.1, Forge 47.4.0.
2. Put [packwiz-installer-bootstrap.jar](https://github.com/packwiz/packwiz-installer-bootstrap/releases)
   in the instance's `minecraft` folder.
3. In Settings, Custom commands, set the pre-launch command:

```sh
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/0mega24/sith-pack/main/pack/pack.toml
```

4. Press Launch. Each start fetches only what changed. Your keys, video settings and shaders are never touched.

Two mods are local builds and are not in the list: Just Dire Things 1.5.7 and Modular Bees 3.4. Add them
to `mods` by hand.

## What is different

- **Better, not longer.** Most new recipes are a cheaper way to something you already know, through a mod you
  have not tried. The original recipe still works.
- **Something for the items nobody could make.** Creative tiers and loot-only relics get a real recipe.
- **Guns grow up.** The first pistol is iron. The minigun wants titanium, an atomic alloy and Blood Magic slates.
- **TNT is a crafting table.** Drop an iron block and a coal block, light the fuse, pick up twelve steel.
- **The world is a machine.** Drop an anvil on ingots for plates. Let lightning mix your alloys. Feed a hoglin a
  gold block. Six ways to craft with no machine at all, from the first day to the last, and all of them automate.
- **Easy, not trivial.** Early game has no locks. Only the last table and the creative items need the Holocron.

## Change something

| Folder | What is in it |
|---|---|
| `pack/` | the [packwiz](https://packwiz.infra.link) pack: mod links, configs, quests, KubeJS scripts |
| `design/recipes.txt` | one recipe a line: chapter, kind, machine, inputs, output, a short line about it |
| `design/chapters.txt` | the 24 chapters and their pages |
| `design/families.py` | rules that write whole families of recipes: plates, alloys, ore doubling, colors |
| `design/guns.py` | rules that rewrite every gun recipe through another mod |
| `art/models.py` | the item models, built from boxes |
| `mod/` | Sith Companion, a small Forge mod: world crafting, Quest Mailbox, gun tuning, scrapbook |

Recipes are text. This line makes four TNT from one, in an explosion:

```
8|short|blast|minecraft:tnt minecraft:gunpowder|minecraft:tnt*4|TNT duplication, now as an official recipe
```

```sh
python3 design/build.py out        # check every id, write out/recipes.js and out/items.js for KubeJS
python3 art/models.py out/assets   # models and textures (needs Pillow and NumPy)
python3 pack.py INSTANCE/minecraft # copy a Prism instance into pack/, then: cd pack && packwiz refresh
```

Build the mod with JDK 17. The second task starts a Forge server and plays through the tests:

```sh
cd mod && ./gradlew build runGameTestServer
```

`design/build.py` stops when an item does not exist, when two recipes want the same inputs in one machine, or
when a recipe can never match. `design/world_test.py` writes a script that crafts every TNT and water recipe in
a test world and reports what is left on the floor.

## License

MIT for the scripts, recipes, models and text. Each mod keeps its own licence and is downloaded from its own page.

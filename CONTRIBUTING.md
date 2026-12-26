# Change the pack

| Folder | What is in it |
|---|---|
| `pack/` | what players download: mod links, configs, scripts, the finished quest book ([packwiz](https://packwiz.infra.link)) |
| `quests/` | the quest book as text, one file for each chapter |
| `recipes/` | the recipes as text, and the rules that write whole families of them |
| `art/` | the item models, built from boxes |
| `mods/` | the source of three mods: Sith Companion, Just Dire Things, Modular Bees |

After any change in `pack/`, run `packwiz refresh` in that folder.

## A quest

A quest is one line in `quests/`: key, title, text, tasks, rewards, options. This one is in `01-alpha.txt`:

```
creeper | Creeper | Green, quiet, explodes. When it hisses, run. | kill:minecraft:creeper*3 | minecraft:gunpowder*8
```

You never place a quest. `-- Title` starts a frame, and the build puts the frames on the page and draws them. It stops
when an item does not exist. The top of `quests/build.py` lists every kind of task and option.

```sh
python3 quests/build.py pack     # needs Pillow
```

## A recipe

A recipe is one line in `recipes/recipes.txt`: chapter, kind, machine, inputs, output, a short line about it.

```
8|short|blast|minecraft:tnt minecraft:gunpowder|minecraft:tnt*4|TNT duplication, now as an official recipe
```

The build stops when an item does not exist, when two recipes want the same inputs in one machine, or when a recipe can
never match. It reads `out/recipe_dump.json`, which a running game writes.

```sh
python3 recipes/build.py out
cp out/recipes.js pack/kubejs/server_scripts/cross_recipes.js
cp out/items.js pack/kubejs/startup_scripts/cross_items.js
```

## A model

```sh
python3 art/models.py pack/kubejs/assets/kubejs     # needs Pillow and NumPy
```

## A mod

```sh
cd pack
packwiz curseforge add some-mod
packwiz refresh
```

## The Java mods

One Gradle build, JDK 17. The second task starts a Forge server and plays through the tests.

```sh
cd mods
./gradlew build
rm -rf companion/run/world companion/run/config/ftbquests     # quests of the last run count as done
./gradlew :companion:runGameTestServer
```

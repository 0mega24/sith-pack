# Change the pack

| Folder | What is in it |
|---|---|
| `pack/` | what players download: mod links, configs, scripts, the finished quest book ([packwiz](https://packwiz.infra.link)) |
| `quests/` | the quest book as text, one file for each chapter |
| `recipes/` | the recipes as text, and the rules that write whole families of them |
| `art/` | the item models, built from boxes |
| `mods/` | the source of three mods: Sith Companion, Just Dire Things, Modular Bees. And Devkit, a tool that players never get |
| `tools/` | the check of the pack, the file for Prism, the picture gallery |

After any change in `pack/`, run `packwiz refresh` in that folder.

The server throws away its settings at each new version and takes those of the pack: `pack/config/`, and
`pack/defaultconfigs/*-server.toml` for the world. So a setting that you change on the server is gone with the next
version: change it here. When a mod is added or updated, start a test server once and copy its new files here. Never copy
`config/resourceful-config-web.json`: it holds a password.

## A quest

A quest is one line in `quests/`: key, title, text, tasks, rewards, options. This one is in `01-alpha.txt`:

```
creeper | Creeper | Green, quiet, explodes. When it hisses, run. | kill:minecraft:creeper*3 | minecraft:gunpowder*8
```

A page has a title, a shape and a scene. The shape says how the road runs around the build: `ring`, `side`, `stage`,
`grid`, `comb`, or `shelf` for a page of frames.

```
== Petals and Mana | botania:mana_pool | Flowers that make magic, and a pool to keep it in | shape=ring scene=altar
```

You never place a quest. The first section is the road. Every other quest says which one it grows from, with `from=key`,
and the build finds the place where the lines are short and do not cross. An item that has a page in the guide gets a
link to it. The build stops when an item does not exist. The top of `quests/build.py` lists every kind of task and option.

```sh
make book     # needs Pillow
```

## A picture

`art/scenes/` holds the builds, cut out of real screenshots with shaders. `mods/devkit` makes the other pictures. Build
it, put it into the `mods` folder of a test game, and type:

| Command | You get, in `screenshots/devkit/` |
|---|---|
| `/devkit item ID` | one full turn of an item, 48 frames, transparent |
| `/devkit recipe ID` | a recipe as EMI shows it |
| `/devkit scene NAME from to yaw pitch` | the blocks between two corners, transparent |
| `/devkit cut NAME BLOCKS` | what you see now, shaders included, without all that is farther away than BLOCKS; cut by depth, so no backdrop leaks into glass or water |
| `/devkit missing` | `missing.txt`: every item and block with a texture or a name that is not there |
| `/devkit lens DEGREES` | not a picture: a longer lens for the next ones, 0 turns it off |
| `/devkit orbit SECONDS` | a camera flight around the block you look at, for a recording |
| `/devkit book` | every page of the quest book. `python3 tools/gallery.py GAME` turns them into [the gallery](docs/quest-book.md) |

## A page of the guide

The guide is Markdown, in `pack/kubejs/assets/sithcraft/guides/sithcraft/guide/`. `item_ids` at the top of a page
connects it to items: their tooltips and their quests then open it. The tags are those of
[GuideME](https://guideme.appliedenergistics.org).

## A recipe

A recipe is one line in `recipes/recipes.txt`: chapter, kind, machine, inputs, output, a short line about it.

```
8|short|blast|minecraft:tnt minecraft:gunpowder|minecraft:tnt*4|TNT duplication, now as an official recipe
```

The build stops when an item does not exist, when two recipes want the same inputs in one machine, or when a recipe can
never match. It reads `out/recipe_dump.json`. To get it, copy `recipes/recipe_dump.js`
into the server scripts of a test game, write `{}` into its `kubejs/config/dump_recipes.json`, start a world and
copy `kubejs/exported/recipe_dump.json` to `out/`.

```sh
python3 recipes/build.py out
cp out/recipes.js pack/kubejs/server_scripts/cross_recipes.js
cp out/items.js pack/kubejs/startup_scripts/cross_items.js
```

`python3 recipes/balance.py` then looks for loops, wrong prices and wrong chapters. The rules are in
[docs/balance.md](docs/balance.md).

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

## A version

[docs/releases.md](docs/releases.md) has the steps, and what an update must never break.

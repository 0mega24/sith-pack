# Sithcraft

A Minecraft 1.20.1 Forge modpack: tech, magic, bees, bosses and guns, joined by a quest book that starts at
"this is how you walk" and ends at "you have too much".

![A hall with the souvenirs from every chapter on the wall and the Holocron on a gold block](docs/images/hall.jpg)

| Mods | Quests | Recipes of its own | Minecraft | Memory |
|---|---|---|---|---|
| 291 | @Q@ | 3,674 | 1.20.1, Forge 47.4.0 | 7 GB for the game |

- **Good for a first modpack.** You keep your things when you die, one player can sleep for everyone, and the first
  chapter explains the keyboard.
- **The mods need each other.** A Mekanism circuit comes out of a GregTech assembler. A Botania rune goes into the first joint circuit.
  Most of these recipes are a cheaper second way, and the original still works.
- **Deep if you want it.** GregTech runs from the first bronze to the last fusion reactor. You can also skip it and
  keep bees.

**[Install](#install)** - [Quest book](docs/quest-book.md) - [Recipes](docs/recipes.md) - [The road](#the-road) -
[Crafting without machines](#crafting-without-machines) - [Small joys](#small-joys) - [Server](#run-a-server) -
[Updates](docs/releases.md)

## The quest book

24 chapters, Alpha to Omega, easy to absurd. A page is a road around the real thing: a lit portal, a running factory,
the altar you are about to build. Follow the road and you never get stuck. Leave it wherever a side quest looks nice.

| ![Around a mana pool in a ring of flowers](docs/images/pages/nu_1.webp) | ![A camp under a tree, and everything a pair of hands can do](docs/images/pages/alpha_1.webp) |
|---|---|
| **Petals and Mana** | **Hands, Feet and Screens** |
| ![Four ways to smelt iron: hoppers, pipes, a network, a network on order](docs/images/pages/iota_1.webp) | ![Coke oven, blast furnace, boiler and electric furnace side by side](docs/images/pages/lambda_1.webp) |
| **Let It Run by Itself** | **Stone, Bronze and Steam** |
| ![Bee houses in a comb of quests](docs/images/pages/rho_1.webp) | ![A souvenir from every chapter](docs/images/pages/omega_2.webp) |
| **Very Small Workers** | **The Keepsake Shelf** |

**[All pages of the book](docs/quest-book.md)**

A round quest is something to read, a pentagon is something to fight, a gear is a big step. The octagons in the title
lead to other chapters. Quests pay in levels, items and coins.

### A guide that knows this pack

Press **F6** for the Sithcraft Helper, or click **Helper page** in a quest. It shows how to automate one job with hoppers, with
pipes, with an AE2 network that keeps things in stock, and with one that crafts on order. Every multiblock turns in 3D,
layer by layer. Almost every mod has a page with its first steps and with the recipes that only this pack has.

### Coins, a shop and jobs that never run out

Six coins, nine of one for one of the next: bronze, silver, gold, platinum, kyber, infinity. The shop has five pages,
from torches and hats to an Infinity Ingot. A machine part goes on sale when you have made it once. Four bounty
boards buy what your base makes. The first one wants wheat, the last one wants 409,600 potatoes.

## The road

```mermaid
flowchart LR
  A["Alpha to Delta<br>house, kitchen, mine"] --> B["Epsilon to Theta<br>gear, world, Nether, End"]
  B --> C["Iota, Kappa<br>pipes and power"]
  C --> T["Lambda, Mu, Sigma<br>GregTech, Mekanism, AE2"]
  C --> M["Nu, Xi, Omicron<br>Botania, Ars, Blood"]
  C --> F["Pi, Rho, Tau<br>crops, bees, mobs"]
  T --> S["Phi, Chi, Psi<br>bosses, dragons, four seals"]
  M --> S
  F --> S
  S --> H(("Holocron")) --> O["Omega<br>infinity and nonsense"]
```

The middle has no fixed order. Start the chapter that looks nice: each one makes the others cheaper. The goal and the
power of each chapter are in [Balance](docs/balance.md).

## Recipes across mods

Three circuits carry the pack. Each one joins the mods of its stage, and the next one is built on it.

| 1. Acolyte Circuit | 2. Adept Circuit | 3. Lord Circuit |
|---|---|---|
| ![](docs/images/items/acolyte_circuit.webp) | ![](docs/images/items/adept_circuit.webp) | ![](docs/images/items/lord_circuit.webp) |
| ![Manasteel, a mana rune, GregTech circuits and a source gem](docs/images/recipes/recipe-acolyte.png) | ![An Ars Nouveau apparatus with parts from five mods](docs/images/recipes/adept_circuit.png) | ![Draconic fusion around an Adept Circuit](docs/images/recipes/lord_circuit.png) |
| Botania, Ars Nouveau, GregTech | Mekanism, AE2, Powah, Blood Magic, Botania | The late game of six mods |

Four seals and four Lord Circuits around a dragon heart open the largest table and every creative item:

![The Holocron](docs/images/items/holocron.webp) ![Four seals and four Lord Circuits around a dragon heart](docs/images/recipes/recipe-holocron.png)

The other recipes are shortcuts between mods, and the originals still work. **[See them](docs/recipes.md)**, or point at
any item in the game and press **R** for its recipes or **U** for its uses. **H** shows which quest wants it.

## Crafting without machines

Drop things in the right place and the world does the work. You can automate all of it.

| An anvil falls | Lightning strikes | TNT goes off |
|---|---|---|
| ![Blaze rods become powder under an anvil](docs/images/anvil.webp) | ![Iron and gold become energized steel](docs/images/storm.webp) | ![An iron block and a coal block become twelve steel](docs/images/tnt.webp) |
| Rods to powder, ingots to plates | Iron and gold to energized steel | Iron and coal to twelve steel |

Items can also soak in a pond, fall into the void and come back at a lodestone, be squeezed by a piston, or be fed to a
cow. Plants grow faster when you dance.

## Small joys

![A garden with a party cannon, a matter press and an experience fountain](docs/images/garden.jpg)

The pack has a small mod of its own. A mailbox hands your items to the quests that want them. A fountain turns junk into
levels. A cannon throws eggs. A card gives your living room a score, an Oops Button takes back the last block you broke,
and a scrapbook writes down your first times. [All of it](mods/companion/README.md).

## Install

You need [Prism Launcher](https://prismlauncher.org) and 7 GB of memory for the game.

1. In Prism choose **Add Instance**, then **Import**, and paste this address:

   ```
   https://github.com/0mega24/sithcraft/releases/latest/download/Sithcraft.zip
   ```

2. Press **Launch**. The first start downloads the mods.

That is all. The pack updates itself every time you press Launch, and your keys, video settings, map and shaders stay as
you set them. You played an older copy? [Move your things over](docs/releases.md#move-an-old-copy-over).

The builds in the quest book are lit with
[Complementary Reimagined](https://modrinth.com/shader/complementary-reimagined), which you add yourself.

## Run a server

In an empty folder with a Forge 47.4.0 server and Java 17:

```sh
java -jar packwiz-installer-bootstrap.jar -g -s server https://raw.githubusercontent.com/0mega24/sithcraft/main/pack/pack.toml
```

It fetches the 262 mods a server needs. Run it before each start, so the server has the same version as the players. Give
it 8 GB.

## Change it

[CONTRIBUTING.md](CONTRIBUTING.md) shows where things are and how to add a quest, a recipe or a mod.

## Credits

Sithcraft is by omega24. The scripts, quests, art and Sith Companion are [MIT](LICENSE). The pack also builds
[Just Dire Things](mods/justdirethings) by Direwolf20 (MIT) and [Modular Bees](mods/modularbees) by GlodBlock (LGPL-3.0)
from source. Every other mod comes from its own page, and all the thanks go to its author. The book uses the
[Monocraft](https://github.com/IdreesInc/Monocraft) font (OFL).

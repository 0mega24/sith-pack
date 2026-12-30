# Sithcraft

A Minecraft 1.20.1 Forge modpack: tech, magic, bees, bosses and guns, joined by a quest book that starts at
"this is how you walk" and ends at "you have too much".

![A hall with the souvenirs from every chapter on the wall and the Holocron on a gold block](docs/images/hall.jpg)

| Mods | Quests | Recipes of its own | Minecraft | Memory |
|---|---|---|---|---|
| 299 (272 on a server) | 3,459 | 4,252 | 1.20.1, Forge 47.4.0 | up to 6 GB for the game |

- **Good for a first modpack.** You keep your things when you die, one player can sleep for everyone, and the first
  chapter explains the keyboard.
- **The mods need each other.** A Mekanism circuit comes out of a GregTech assembler. A Botania rune goes into the first joint circuit.
  Most of these recipes are a cheaper second way, and nearly every original still works.
- **Deep if you want it.** GregTech runs from the first bronze to the last fusion reactor. You can also skip it and
  keep bees.

**[Install](#install)** - [Quest book](docs/quest-book.md) - [Recipes](docs/recipes.md) - [The road](#the-road) -
[Big machines](#big-machines) - [Crafting without machines](#crafting-without-machines) - [Small joys](#small-joys) - [Server](#run-a-server) -
[Updates](docs/releases.md)

## The quest book

24 chapters, Alpha to Omega, easy to absurd. Each page is a road of quests around a picture of the real thing: a lit
portal, a running factory, the altar you are about to build. Follow the road and you never get stuck. Leave it wherever a side quest looks nice.

| ![A camp under a tree, and everything a pair of hands can do](docs/images/pages/alpha_1.webp) | ![Around a mana pool in a ring of flowers](docs/images/pages/nu_1.webp) |
|---|---|
| **Hands, Feet and Screens** | **Petals and Mana** |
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

Six coins, each worth nine of the one before: bronze, silver, gold, platinum, kyber, infinity. The shop has five pages,
from torches and hats to an Infinity Ingot. A machine part goes on sale when you have made it once. Four bounty
boards buy what your base makes. The first one wants wheat, the last one wants 409,600 potatoes.

<img src="docs/images/items/bronze_coin.webp" width="96" alt="bronze coin"> <img src="docs/images/items/silver_coin.webp" width="96" alt="silver coin"> <img src="docs/images/items/gold_coin.webp" width="96" alt="gold coin"> <img src="docs/images/items/platinum_coin.webp" width="96" alt="platinum coin"> <img src="docs/images/items/kyber_coin.webp" width="96" alt="kyber coin"> <img src="docs/images/items/infinity_coin.webp" width="96" alt="infinity coin">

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

The middle has no fixed order. Start the chapter that looks nice: each one makes the others cheaper. Each chapter's
goal and power level are in [Balance](docs/balance.md).

## Recipes across mods

Three circuits carry the pack. Each one joins the mods of its stage, and the next one is built on it.

| 1. Acolyte Circuit | 2. Adept Circuit | 3. Lord Circuit |
|---|---|---|
| ![Acolyte Circuit](docs/images/items/acolyte_circuit.webp) | ![Adept Circuit](docs/images/items/adept_circuit.webp) | ![Lord Circuit](docs/images/items/lord_circuit.webp) |
| ![Manasteel, a mana rune, GregTech circuits and a source gem](docs/images/recipes/recipe-acolyte.png) | ![An Ars Nouveau apparatus with parts from five mods](docs/images/recipes/adept_circuit.png) | ![Draconic fusion around an Adept Circuit](docs/images/recipes/lord_circuit.png) |
| Botania, Ars Nouveau, GregTech | Mekanism, AE2, Powah, Blood Magic, Botania | The late game of six mods |

Four seals and four Lord Circuits around a dragon heart make the Holocron, which opens the largest table and every
creative item:

<img src="docs/images/items/seal_battle.webp" width="96" alt="Seal of Battle"> <img src="docs/images/items/seal_harvest.webp" width="96" alt="Seal of Harvest"> <img src="docs/images/items/seal_machines.webp" width="96" alt="Seal of Machines"> <img src="docs/images/items/seal_magic.webp" width="96" alt="Seal of Magic">

![The Holocron](docs/images/items/holocron.webp) ![Four seals and four Lord Circuits around a dragon heart](docs/images/recipes/recipe-holocron.png)

The other recipes are shortcuts between mods, and the originals still work. Only Avaritia's big-table recipes moved,
to the Extended Crafting tables. **[See them](docs/recipes.md)**, or point at
any item in the game and press **R** for its recipes or **U** for its uses. **H** shows which quest wants it.

## Big machines

Ten multiblocks as large as houses, for the late game. Each one takes 30 or more recipes from many mods, and the
GregTech Terminal builds it for you. Each has 3 to 8 tiers, and better parts raise it: faster, more at once, new
colors. The top tiers
shorten the long recipe ladders of the endgame.

| ![Event Horizon](docs/images/machines/horizon.webp) | ![Fusion Core](docs/images/machines/core.webp) | ![Blood Maw](docs/images/machines/maw.webp) |
|---|---|---|
| **Event Horizon** | **Fusion Core** | **Blood Maw** |
| ![Mana Lotus](docs/images/machines/lotus.webp) | ![Harvest Tree](docs/images/machines/tree.webp) | ![Storm Spire](docs/images/machines/storm.webp) |
| **Mana Lotus** | **Harvest Tree** | **Storm Spire** |
| ![Starwringer](docs/images/machines/wringer.webp) | ![Crystal Crown](docs/images/machines/crown.webp) | ![Fractured Spire](docs/images/machines/spire.webp) |
| **Starwringer** | **Crystal Crown** | **Fractured Spire** |

![Confluence](docs/images/machines/conf.webp)

**Confluence**

Hatches go in any casing. Mana and source hatches feed in from Botania and Ars Nouveau.

## Kyber, the Force and other sharp things

![The five kyber weapons side by side: Twinfang, Starchain, Faultline, Duskreaper and Cometlance](docs/images/kyber.webp)

Five kyber weapons (Twinfang, Starchain, Faultline, Duskreaper and Cometlance) come in six colors, each with its own
special move. Holocrons teach six Force powers, and the Aspect of the End and Aspect of the Void teleport you. Guns
stay useful all game: a smithing table upgrades each one up to ten times.

## Crafting without machines

Throw things on the ground and let something happen to them. 2,199 recipes work this way, nine ways in all, and you can
automate every one.

| Lightning strikes | An anvil falls | A piston squeezes |
|---|---|---|
| ![A bolt hits a creeper head and gunpowder, and TNT is left](docs/images/ways/lightning.webp) | ![An anvil falls on plates and a rod, and a gear lies on top](docs/images/ways/anvil.webp) | ![A piston squeezes coal blocks, and a diamond pops out](docs/images/ways/piston.webp) |
| Creeper head and gunpowder to 16 TNT | Four plates and a rod to a gear | Four coal blocks to a diamond |
| **It falls out of the world** | **You feed a bee** | **Something explodes** |
| ![An elytra and a diamond block fall into the void, and two elytra come back](docs/images/ways/void.webp) | ![A bee gets honeycomb and leaves a beehive](docs/images/ways/feed.webp) | ![TNT goes off and a budding amethyst is left](docs/images/ways/explosion.webp) |
| One elytra goes in, two come back | Honeycomb to a beehive | Amethyst and a source gem block to a budding amethyst |

Water, a dance and the Matter Press are the other three. **[All nine, with recipes to try](docs/world-crafting.md)**

## Small joys

![A garden with a party cannon, a matter press and an experience fountain](docs/images/garden.jpg)

The pack has a small mod of its own. A mailbox hands your items to the quests that want them. A fountain turns junk into
levels. A cannon throws eggs. A card gives your living room a score, an Oops Button takes back the last block you broke,
and a scrapbook writes down your first times. [All of it](mods/companion/README.md).

Every chapter hides a souvenir, 24 in all. They are silly and cheap, they have shapes of their own, and each one is good for
something later.

<img src="docs/images/items/first_torch.webp" width="96" alt="The First Torch"> <img src="docs/images/items/potato_sack.webp" width="96" alt="Blue-Ribbon Potato Sack"> <img src="docs/images/items/foreman_tag.webp" width="96" alt="Foreman's Tag"> <img src="docs/images/items/jar_lid.webp" width="96" alt="Containment Lid"> <img src="docs/images/items/red_pen.webp" width="96" alt="Pen That Writes in Red"> <img src="docs/images/items/receipt_shoebox.webp" width="96" alt="Shoebox of Receipts"> <img src="docs/images/items/red_button.webp" width="96" alt="The Red Button"> <img src="docs/images/items/runner_up_crown.webp" width="96" alt="Runner-Up Crown">

The last chapter has 20 big silly goals, and every one of them leads to the Trophy of Wasted Time.

<img src="docs/images/items/golden_potato.webp" width="96" alt="Golden Potato"> <img src="docs/images/items/black_hole_in_a_jar.webp" width="96" alt="Black Hole in a Jar"> <img src="docs/images/items/flower_power_bouquet.webp" width="96" alt="Flower Power Bouquet"> <img src="docs/images/items/self_aware_toaster.webp" width="96" alt="Self-Aware Toaster"> <img src="docs/images/items/bee_union_card.webp" width="96" alt="Bee Union Card"> <img src="docs/images/items/chaos_snack.webp" width="96" alt="Chaos Snack"> <img src="docs/images/items/gregtech_tax_return.webp" width="96" alt="GregTech Tax Return"> <img src="docs/images/items/trophy_of_wasted_time.webp" width="96" alt="Trophy of Wasted Time">

## Install

You need [Prism Launcher](https://prismlauncher.org) and 4 GB of memory for the game.

1. In Prism choose **Add Instance**, then **Import**, and paste this address:

   ```
   https://github.com/0mega24/sithcraft/releases/latest/download/Sithcraft.zip
   ```

2. Press **Launch**. The first start downloads the mods.

That is all. The pack updates itself every time you press Launch, and your keys, video settings, map and shaders stay as
you set them. You played an older copy? [Move your things over](docs/releases.md#move-an-old-copy-over).

The builds in the quest book are lit with
[Complementary Reimagined](https://modrinth.com/shader/complementary-reimagined), which you add yourself.

### Memory

A new install sets minimum memory to 2048 MB and maximum memory to 6144 MB. That fits both a server and single player,
so most players change nothing.

In a test, 4 GB was enough on a server; single player wants 5 GB. On a laptop with 16 GB or less whose memory is
usually quite full, set the maximum to 3072 MB if you only play on a server. Never go below 3 GB. Java and the graphics
driver use memory on top of the maximum. Measured with shaders off: with 3 GB the whole game takes about 5.5 GB, with
4 GB about 7 GB.

Older installs keep their own setting. Change it in Prism: right click the instance, Edit, Settings, Java. Set the
memory as above and add these Java arguments:

```
-XX:+UseStringDeduplication -XX:Tier4InvocationThreshold=20000 -XX:Tier4MinInvocationThreshold=2400 -XX:Tier4CompileThreshold=60000 -XX:Tier4BackEdgeThreshold=160000
```

| Argument                      | What it does                                                                         |
|-------------------------------|--------------------------------------------------------------------------------------|
| `-Xms`                        | Minimum memory, set by Prism. What Java reserves at the start.                       |
| `-Xmx`                        | Maximum memory, set by Prism. The most the game's data may use.                      |
| `-XX:+UseStringDeduplication` | Java keeps equal texts only once. Saves memory.                                      |
| `-XX:Tier4...` (4 numbers)    | Java translates busy code fast, later with more effort. These delay the second time. |

The four Tier4 numbers cut the work during the game start by about 15%, so the game starts faster.

Add these five Java arguments only if you set the game's maximum memory to 3072 MB. They make Java clean up its memory
later and in smaller steps, so the game pauses less often and for less time: when we flew over new land, the longest
pause was 40 ms without them and 21 ms with them. With more memory they make things worse: at 6 GB the game used 1.5 GB
more of your computer's memory.

```
-XX:MaxGCPauseMillis=20 -XX:G1MixedGCCountTarget=16 -XX:-G1UseAdaptiveIHOP -XX:InitiatingHeapOccupancyPercent=70 -XX:G1HeapWastePercent=12
```

## Resource packs

![Small marks on potions, machines and gear](docs/images/item-marks.webp)

The server sends a required resource pack (about 1.5 MB) with the item textures, item names and the four looks below.
Accept it once. You download it again only when it changes, and Sith Companion keeps it loaded, so joining and leaving
the server does not reload the textures.

Each look is also a separate resource pack:

- sithcraft-books: the enchanted books. Other packs can change their colors and items in
  assets/sithcompanion/enchanted_books.json.
- sithcraft-clear: a smaller, lower shield and totem in the hand, and a see-through pumpkin.
- sithcraft-casings: joined casings on the big machines.
- sithcraft-ae2-dark: dark blocks, cable parts and terminals for AE2 and 13 add-ons. Lights, screens, crystals and
  cable colors stay. Made after AE2 Dark Mode by Ridanisaurus (CC BY-NC-SA 4.0).

In single player, switch each pack on separately in Options, Resource Packs. The small marks on items have switches in
config/sithcompanion-client.toml.

### Dark mode
Mindful Darkness makes nearly every inventory and machine screen dark, for all mods.
Dark mode is always on, and its sun and moon buttons are hidden.
To switch it off, close the game and set dark_theme = false in config/mindfuldarkness-client.toml.
To get the buttons back, set hide_in_game_switcher = false in the same file.
RFTools and XNet get their dark colors from config/mcjtylib-client.toml, so they stay dark when you switch it off.
The screens to darken are listed in config/mindfuldarkness-client.toml. The quest book keeps its look.
Only clients need the mod. The server does not.

## Run a server

In an empty folder with a Forge 47.4.0 server and Java 17:

```sh
java -jar packwiz-installer-bootstrap.jar -g -s server https://raw.githubusercontent.com/0mega24/sithcraft/release/pack/pack.toml
```

It fetches the 272 mods a server needs. Run it before each start, so the server has the same version as the players. Give
it 8 GB.

The installer also fetches server-pack.properties. Copy its three settings into server.properties so that players get
the resource pack of the server, and do it again after each pack update.

## Change it

[CONTRIBUTING.md](CONTRIBUTING.md) shows where things are and how to add a quest, a recipe or a mod.

## Credits

Sithcraft is by omega24. The scripts, quests, art and Sith Companion are [MIT](LICENSE). The pack also builds
[Just Dire Things](mods/justdirethings) by Direwolf20 (MIT) and [Modular Bees](mods/modularbees) by GlodBlock (LGPL-3.0)
from source. Every other mod comes from its own page, and all the thanks go to its author. The book uses the
[Monocraft](https://github.com/IdreesInc/Monocraft) font (OFL).

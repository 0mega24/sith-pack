# Sithcraft

A Minecraft 1.20.1 Forge modpack: tech, magic, bees, bosses and guns, joined by a quest book that starts at
"this is how you walk" and ends at "you have too much".

![A hall with the souvenirs from every chapter on the wall and the Holocron on a gold block](docs/images/hall.jpg)

| Mods | Quests | Recipes of its own | Minecraft | Memory |
|---|---|---|---|---|
| 291 | 1,565 in 24 chapters and a market | 3,612 | 1.20.1, Forge 47.4.0 | 7 GB for the game |

- **Good for a first modpack.** You keep your things when you die, one player can sleep for everyone, and the first
  chapter explains the keyboard.
- **The mods need each other.** A Mekanism circuit comes out of a GregTech assembler. A Botania rune goes into the first joint circuit.
  Most of these recipes are a cheaper second way, and the original still works.
- **Deep if you want it.** GregTech runs from the first bronze to the last fusion reactor. You can also skip it and
  keep bees.

**[Install](#install)** - [Quest book](#the-quest-book) - [Recipes](#recipes-across-mods) -
[Crafting without machines](#crafting-without-machines) - [Small joys](#small-joys) - [Server](#run-a-server)

## The quest book

24 chapters, Alpha to Omega, easy to absurd. Every quest has its name under it, so you can read a page like a map.
Arrows beside a title mean: follow the line. A square means: any order. Quests pay in levels, items and coins.

![The first page of the book: walking, using your hands, reading the screens](docs/images/book.jpg)

| One quest | GregTech, page one |
|---|---|
| ![A quest about creepers: green, quiet, explodes](docs/images/book-quest.jpg) | ![Bronze, steel and rubber in separate frames](docs/images/book-gregtech.jpg) |
| **A kitchen that is one big machine** | **The shop, with prices** |
| ![Fridge, oven, sink and counters around a cooking table](docs/images/book-kitchen.jpg) | ![Food, tools and blocks with a price in coins](docs/images/book-shop.jpg) |
| **Three circuits, four seals, one Holocron** | **Goals for people who are done** |
| ![The page that leads to the Holocron](docs/images/book-holocron.jpg) | ![Creative items, singularities and a self-aware toaster](docs/images/book-silly.jpg) |

### Coins, a shop and jobs that never run out

Six coins, nine of one for one of the next: bronze, silver, gold, platinum, kyber, infinity. The shop has five pages,
from torches and hats to an Infinity Ingot. A machine part goes on sale when you have made it once. Four bounty
boards buy what your base makes. The first one wants wheat, the last one wants 409,600 potatoes.

![A bounty board that pays gold and platinum for circuits, alloys and boss fights](docs/images/book-bounties.jpg)

<details>
<summary><b>All 24 chapters</b></summary>

| | | | |
|---|---|---|---|
| Alpha: First Steps | Beta: A Place to Live | Gamma: Kitchen and Garden | Delta: Digging and Metals |
| Epsilon: Weapons and Armor | Zeta: The Wide World | Eta: Enchanting and Gems | Theta: Nether and End |
| Iota: Moving and Thinking | Kappa: Power | Lambda: GregTech | Mu: Mekanism |
| Nu: Botania | Xi: Ars Nouveau | Omicron: Blood and Shadow | Pi: Mystical Agriculture |
| Rho: Bees | Sigma: Applied Energistics | Tau: Mobs on Tap | Upsilon: Machines That Help |
| Phi: Bosses | Chi: Draconic Evolution | Psi: Four Seals | Omega: Pointless Greatness |

</details>

## Recipes across mods

Three circuits carry the pack. Each one joins the mods of its stage, and the next one is built on it.

| 1. Acolyte Circuit | 2. Adept Circuit | 3. Lord Circuit |
|---|---|---|
| ![Manasteel, a mana rune, GregTech circuits and a source gem](docs/images/recipe-acolyte.png) | ![An Ars Nouveau apparatus with parts from five mods](docs/images/recipe-adept.png) | ![Draconic fusion around an Adept Circuit](docs/images/recipe-lord.png) |
| Botania, Ars Nouveau, GregTech | Mekanism, AE2, Powah, Blood Magic, Botania | The late game of six mods |

| The Holocron | A faster start in Mekanism | A place for cobblestone |
|---|---|---|
| ![Four seals and four Lord Circuits around a dragon heart](docs/images/recipe-holocron.png) | ![Osmium, a GregTech circuit and redstone make four control circuits](docs/images/recipe-circuit.png) | ![160 cobblestone become one pressed cobblestone](docs/images/recipe-press.png) |
| Opens the largest table and every creative item | One LV machine, four circuits | 160 in one slot, then 25,600, then 409,600 |

Point at any item in the game and press **R** for its recipes or **U** for its uses. **H** shows which quest wants it.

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

You need [Prism Launcher](https://prismlauncher.org). After that, the pack updates itself
every time you press Launch.

1. In Prism, choose **Add Instance**, pick Minecraft **1.20.1** and Forge **47.4.0**.
2. Select the instance, choose **Folder**, and open the `minecraft` folder inside. Put
   [packwiz-installer-bootstrap.jar](https://github.com/packwiz/packwiz-installer-bootstrap/releases/latest) there.
3. Choose **Edit**, **Settings**, **Custom commands**, turn them on, and paste this as the pre-launch command:

   ```sh
   "$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/0mega24/sithcraft/main/pack/pack.toml
   ```

4. In the same settings, under **Java**, use Java 17 and give the game 7168 MB.
5. Press **Launch**. The first start downloads the mods.

Your keys, video settings and shaders stay as you set them. The pictures of the hall and the garden use
[Complementary Reimagined](https://modrinth.com/shader/complementary-reimagined), which you add yourself.

## Run a server

In an empty folder with a Forge 47.4.0 server and Java 17:

```sh
java -jar packwiz-installer-bootstrap.jar -g -s server https://raw.githubusercontent.com/0mega24/sithcraft/main/pack/pack.toml
```

It fetches the 262 mods a server needs. Run it again to update. Give the server 8 GB, and update the players at the same
time.

## Change it

[CONTRIBUTING.md](CONTRIBUTING.md) shows where things are and how to add a quest, a recipe or a mod.

## Credits

Sithcraft is by omega24. The scripts, quests, art and Sith Companion are [MIT](LICENSE). The pack also builds
[Just Dire Things](mods/justdirethings) by Direwolf20 (MIT) and [Modular Bees](mods/modularbees) by GlodBlock (LGPL-3.0)
from source. Every other mod comes from its own page, and all the thanks go to its author. The book uses the
[Monocraft](https://github.com/IdreesInc/Monocraft) font (OFL).

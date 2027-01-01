# Changes

What is new for players. The version is in `pack/pack.toml`. `make release` takes the notes from here.

## 0.13.2

- Fixed: with a shader pack on, flat items like ingots, rings, doors and tools looked dim in the EMI list beside the
  inventory. They are at full brightness again.
- Fixed: holiday chests (New Year, Valentine's Day, Halloween and others) no longer flicker at the seam between lid
  and base.

## 0.13.1

- LittleTiles hammer, chisel and other tools now start at the finest grid (32nd of a block) instead of 16. You can
  still pick a coarser grid, and things you already built stay the same.

## 0.13.0

- Added 38 new curios, 19 tech and 19 magic. Each has five grades, raised at a smithing table. You can wear six at
  once.
- The new curios work in the Apotheosis tables, with 10 affixes of their own for each set.
- 10 Apotheosis gems now have an extra line for these curios.
- Fixed: walking through a portal could freeze the game for good, because the map mod JourneyMap was waiting on
  itself.
- Apotheosis rarity color behind gear in inventory and hotbar is now a round disc instead of a square gradient.

## 0.12.0

- The Akashic Tome now comes filled with 25 guide books. Craft an old tome with a plain book to fill it. Anything
  already inside stays.
- New shop page Powers for Sale with 27 powers, flight among them. Each power costs coins plus goods.
- Moving a power into yourself now costs half the experience it did before.
- Fixed: Ability Totems did not count levels that came from quests, so a power looked too expensive.
- On a test computer with the 3 GB memory setting, the game now uses about 700 MB less right after joining
  (1.6 to 1.7 GB instead of 2.3 GB). After a long flight it is 800 MB less.
- The short freezes while exploring got much shorter. In the same 36 second flight the longest one dropped
  from 50 ms to 17 ms, and Java's memory clean-up pauses now add up to about a fifth of what they were
  (881 ms down to 184 ms).
- Fixed: the map (JourneyMap) saved its pictures between two frames, which froze the game for up to 0.14 seconds.
  It now saves in the background. The FTB Chunks claim map did the same, for up to 0.07 seconds,
  and kept old map parts in memory for five minutes. Now it is 30 seconds.
- Holding an Akashic Tome no longer drags the frame rate down. Before, it cost a lot of frames.
- While nobody is online, the server now also makes land ahead of time in the Nether,
  around where the portals near spawn lead, and in the Twilight Forest around where your portal came out.
- Tools can be upgraded: crouch and right-click a smithing table with a tool in your hand. The ten gun upgrade
  materials each make it 1.35 times as fast and give 1 point for perks like reach, auto smelting and a longer
  life. Reset is free.
- Added Precision Mining (client only). If a fast pickaxe breaks a whole row, hold it and press Alt and ` to
  break one block per click. Same keys turn it off.
- Holding ` for FTB Ultimine no longer opens the Keymap screen too. Keymap now has no default key, and existing
  installs get the same fix.

## 0.11.0

- New mod The Twilight Forest: a new dimension with bosses in a fixed order. Portal: 2x2 water in grass, flowers
  around, throw in a diamond. Its Uncrafting Table repairs gear but does not take things apart in this pack.
- New mod Farmer's Delight: knife, cutting board, cooking pot, stove, skillet, new crops and dozens of meals.
- New mod Lootr: each player gets their own loot from chests in dungeons and temples. Leave those chests standing
  for the others.
- New mod Supplementaries: signs, jars, flags, faucets, globes and more for your house.
- New mod Crash Assistant (client only): after a crash a window opens that can upload the logs and copy the link
  for whoever helps you. Nothing is uploaded until you click.
- 66 new quests: new pages The Twilight Forest (chapter Zeta) and Knife, Pot and Pan (chapter Gamma), plus
  additions in Beta and Zeta.
- The server now makes the land within 1,500 blocks of spawn ahead of time, while nobody is online.
  Exploring there is smoother.
- New installs start with lighter video settings (render distance 8). Existing installs keep theirs;
  to do the same by hand: Options, Video Settings.
- The list of files that the game loads ahead at the start now covers the new mods.
- Wild crops and road signs of the new mods show up only in land nobody has explored yet.

## 0.10.0

- New mod Ancient Forgemastery: ten gilded artifacts to find, craft and upgrade at a Forging Altar. Remnant Temples
  stand on plains, only in land nobody has explored yet.
- New mod More Relics: 25 and more relics in chests. They level like the other relics.
- New mod Gateways to Eternity: craft a pearl, open a portal, and beat waves of mobs for rewards.
- 18 new quests in Artifacts and Relics (chapter Zeta) and Arena Day (chapter Phi).
- Fixed: any potion finished every potion quest. Now it must be the right one.
- The new mods are needed on both the server and the client. The launcher gets them by itself.

## 0.9.0

- **Starwringer** replaces the World Drill. Each tier now accepts more samples and gives more outputs.
- The World Drill is removed. Its controller becomes a Starwringer controller, Bore Heads become Star Lenses of the
  same tier, line blocks become Umbral Cutting Edge, lamps become Ashen Blade Trim. Other blocks stay. Blood crystal
  blocks from old Blood Maws become hide blocks.
- The Confluence has a new shape: a closing flower bud on an octagonal base. Eight pointed petals in two layers of four
  curl their tips inward. In the middle floats a folded skin that flows slowly, in two colors that change with the tier.
  Each tier needs 24 tier blocks (was 48). Recipes and tiers are unchanged.
- The Blood Maw has a new shape: ten curved teeth around a pool of blood, open in front. It takes 20 slate blocks (was
  12).
- A Confluence or Blood Maw built before this version does not match the new shape. Break it and build it again; you
  can reuse the controller and hatches. The GregTech Terminal builds the new shape if you carry the blocks.
- Right-click a big multiblock controller with higher tier blocks to swap them in from your inventory. You get the old
  blocks back. Works while the machine runs, never downgrades, and swaps what it can if you have too few.
- The Harvest Tree takes optional mana and source. Each one makes seed-only harvests 4 times as large.
- All big machines except the Fusion Core run faster at each tier, up to 4x. The Fusion Core makes fuel last up to 4x
  longer instead.
- Storm Spire, Event Horizon, Crystal Crown and Starwringer overclock perfectly: 4x the power gives 4x the speed, so
  power per item stays the same.
- Magic machines take an optional Energy Hatch for more speed.
- Substation and Laser hatches fit all big machines.
- Fewer coils per tier: Storm Spire 48 (was 140), Event Horizon 64 (was 184), Fusion Core 60 (was 91). The other coil
  places take the new Cold Coil Casing. Machines built with coils everywhere still work.
- The best Blood Maw tier costs about a quarter of what it did.
- 9 new Mana Lotus recipes make mana; 4 new Fractured Spire recipes make source. New Storm Spire and Event Horizon
  recipes use mana or source: Spark, Corporea Spark, Trident, Void Jar, Black Hole Talisman, and a singularity from
  mana and source alone.
- The Starwringer takes optional mana and source, and each doubles the output.
- Mana and source hatches take the look of the machine they are in.
- Server list shows a Holocron icon and a colored message with a second line that changes each day.
- When you join, chat now shows the Sithcraft name and a new tip or thing to try each day.
- Redrawn light effects for the Event Horizon, Fusion Core, Storm Spire, Blood Maw, Confluence and Starwringer.
- Machine effects no longer show before the blocks around them have loaded.
- Fixed: the game could sometimes crash at startup because of Mindful Darkness, the dark menus mod.

## 0.8.6

- The sun and moon dark mode buttons are hidden above inventories, in the pause menu and on the title screen.
- Blocks that set a big machine's tier, like Block of Alfsteel, no longer show an extra tooltip line. The tiers are in the
  guide, the multiblock preview and the controller screen.

## 0.8.5

- New resource pack: sithcraft-ae2-dark. AE2 blocks, cable parts and terminals are dark now, to go with the dark
  screens of 0.8.4.
- It also covers 13 AE2 add-ons: MEGA Cells, ExtendedAE, Advanced AE, Applied Flux, ME Requester, Insane AE and others.
- Lights, screens, crystals and cable colors stay as they are.
- In this version, switch it on once in Options, Resource Packs. With the next server update, it is part of the
  server's resource pack and is on for everybody there.
- Made after AE2 Dark Mode by Ridanisaurus (Minecraft 1.21, CC BY-NC-SA 4.0), fitted to AE2 for 1.20.1.
- Bounties and shop trades no longer show a pop-up in the corner each time you finish one; other quests still do.
  On the server this starts with its next update.

## 0.8.4

- New mod: Mindful Darkness. Nearly every inventory and machine screen is dark now: Minecraft, EMI, AE2 and its
  add-ons, Mekanism, GregTech, RFTools and many more. The mod darkens the textures when the game loads, so it works
  for all mods.
- Dark mode is on by default. The sun and moon buttons above an inventory switch it off and on. The same buttons are
  also in the pause menu and on the title screen.
- RFTools and XNet screens get their dark colors from config/mcjtylib-client.toml, so they stay dark when you switch
  to light.
- Some boxes stay gray: the lists in the RFTools Crafter and the XNet Controller, and the slots of Draconic Evolution.
- The quest book keeps its look. The screens to darken are listed in config/mindfuldarkness-client.toml.
- Only clients need the mod. The server does not. The game takes about as long to start as before.
- Christmas chests now stay until January 6 (Epiphany). December 31 and January 1 keep their New Year look.

## 0.8.3

- New land is made faster: ModernFix is updated from 5.27.93 to 5.29.2. On the same computer with 6 processor threads,
  two areas of 1,089 chunks each: 57 to 63 s -> 36 to 43 s, and 70 s -> 47 s. This helps the server and single player.
- The land is the same: same heights and same biomes. An existing world gets no seams.
- Entity Culling is updated from 1.12.1 to 1.12.3. It fixes a crash with very fast entities.
- You and the server now get an update only when a version is released, not with each change on GitHub. The server
  sees a release within a minute.
- New installs (Sithcraft.zip) get this setting by themselves. They also start with 2 GB of memory and use 6 GB at most.
- If you already have the pack, nothing breaks if you do nothing, but you get changes a little before their release.
  To change it in Prism: Edit, Settings, Custom commands; in "Pre-launch command" replace /main/ with /release/.

## 0.8.2

- The multiblock preview has a page for each tier, with its tier blocks and colors.
- The preview camera now fits the whole machine.
- The controller screen shows the tier and the next upgrade at the top. Tier blocks have tooltips.
- The guide and a quest explain how to upgrade.

## 0.8.1

- The pack now holds every mod setting of the server, so nothing old can stay behind there. The values are the same: you
  notice no difference.

## 0.8.0

- Potions, splash potions, tipped arrows, Apotheosis potion charms and Botania brews show a small effect icon top left
  and the level as a Roman numeral. A clock means it lasts longer, a plus means more than one effect.
- Tiered items show their tier top right: GregTech voltage (LV, MV, HV and up), Mekanism I to IV, Mystical Agriculture
  essences I to VI and AE2 storage 1k to 256k. A spawner shows its mob's egg, a filled bee cage its bee's comb.
- Apotheosis gear shows its rarity color behind the item and in the tooltip. Sockets are small squares: hollow is
  empty, colored holds a gem.
- A green arrow marks gear that is better than what you wear or hold of the same kind, and stays off when enchantments
  or affixes make it unclear. Marks also show in the EMI item list and the hotbar, the arrow only in your own slots.
- Tooltips from Botania, GregTech, Applied Energistics 2, Mekanism, Blood Magic, Ars Nouveau, Mystical Agriculture,
  Draconic Evolution, Powah, Apotheosis and Quark carry a badge with the mod's item and name in its color.
- Ripe crops within 8 blocks get white sparkles. Fire on the screen stays lower when you burn.
  Every change above has its own switch in config/sithcompanion-client.toml.
- New resource pack sithcraft-casings joins the casings of our big machines into one surface with a line of light in
  the tier color, joins World Drill lamps into tubes and makes the Fusion Core window clearer.
- New resource pack sithcraft-clear: the shield and totem in your hand are smaller and lower, the pumpkin see-through.
  On our server both packs are always on. In single player, choose them in Options, Resource Packs.
- The server no longer writes a ModernFix error to its log at each start.

## 0.7.1

- The game starts faster. Side by side with 0.7.0 on the same computer, both with 3 GB on 8 processor threads, from
  Launch: title screen 53 s -> 35 s, in the world on a server 61 s -> 41 s, recipe viewer ready 82 s -> 61 s.
  A slower computer takes longer.
- The game reads about 50,000 pieces of Java code (classes) at the start, most of it on one processor core while the
  others wait. Sith Companion now lets the free cores read them ahead. This needs at least 4 processor threads; with
  fewer it does nothing.
- Gun models now load in the background. Before, the game stopped for them at the start and again at each join.
- The recipe viewer builds its recipes and its search with less repeated work.
- Nothing else changes: same mods, same look, same memory setting. You do not need to change anything by hand.

## 0.7.0

- The game now runs with 4 GB of memory when you play on a server, down from 7 GB. The frame rate is the same.
- Single player also starts with 4 GB, but set 5 GB for it, or new land loads slowly.
- In a test on the same computer, the memory in use after joining a server went from 3.7 GB to 2.1 GB.
- The whole game process went from about 10 GB to about 6.3 GB. Java and the graphics driver need some memory
  outside the 4 GB.
- Less graphics memory: the big texture sheet for blocks is a quarter of its former size (8192x8192 to 4096x4096).
- Starting takes about a fifth less processor time. On 8 processor threads, from Launch until the recipe viewer
  is ready took about 70 seconds before, about 60 seconds now.
- Models load when you first see them. The recipe viewer shares equal items. Mod files are no longer kept open
  twice. Gun animations are no longer read a second time by a library that does not use them.
- Removed: Inventory Particles (the small particles on items in the inventory). It used 280 MB alone.
- New installs get the 4 GB and matching Java settings by themselves. If you already have the pack, the update
  brings everything else by itself, but your launcher keeps its memory setting. To change it in Prism: right click
  the instance, Edit, Settings, Java; set maximum memory to 4096 MB, and put the line from the README into
  "Java arguments".

## 0.6.1

- The server now sends a resource pack when you join. It holds the item textures, item names and enchanted books of
  the pack. It is required: if you decline it, you cannot join. You only have to accept it once.
- The pack is about 1 MB. You download it again only when it has changed.
- Joining and leaving are faster. Minecraft normally reloads all textures on every join and every leave, which takes
  about 15 seconds here. Sith Companion now keeps the pack loaded, so joining, leaving or restarting the game does not
  reload while the pack is the same. A changed pack costs one reload.
- The enchanted books look is now its own resource pack, "sithcraft-books", and comes with the modpack. On the server
  it is always on. In single player, switch it on in Options, Resource Packs. The setting "enchantedBooks" in
  sithcompanion-client.toml is gone.

## 0.6.0

- Enchanted books look different now: each of the 111 enchantments has its own cover color and a small item on the
  cover (Feather Falling a feather, Looting rotten flesh). The level stands on the book in Roman numerals, gold at the
  highest level, none when there is only one level. A plus means more than one enchantment. The purple shimmer is gone
  so the colors show. Works in inventories, chests and EMI. Turn it off with "enchantedBooks" in
  sithcompanion-client.toml. Other packs can change colors and items in assets/sithcompanion/enchanted_books.json.
- Fixed: the Self-Aware Toaster and the Encyclopedia of Too Much could not be crafted, because their models and books
  were always refused, which also locked the Monument to Dirt and the Trophy. Now they take a model with 1254 data or
  more, and any book with an enchantment of level 64 or more.
- The 20 silly goals in chapter Omega have new recipes. Before, many were walls of the same item (five nearly equal
  sniper rifles in the gun permit, six computation arrays in the tax return). Now every ingredient has a reason, most
  fit the Advanced Table (5x5), and the Monument to Dirt and the Trophy use the Elite Table (7x7).
- No goal is needed more than once, and the Bucket of Nothing takes one Quantum Paperweight, not four.
- All 24 keepsakes are now really used: each goes into one goal or seal, as the quests always said. Before,
  20 of them did nothing there. 12 keepsakes have clearer recipes (the bookmark no longer eats a whole library).
- The Golden Potato: a million potatoes in the Quantum Compressor make a Potato Singularity, and that, gold and the
  potato sack make the item. That is a lot of potatoes.
- The Trophy needs less in total: about 15,000 nether stars (was 17,000) and 26,000 AE2 singularities. A bargain.
- EMI now shows the Self Aware models and the level 64 books in the recipes. Quest texts and guide pages match the
  new recipes. Goals that a player has already made stay.

## 0.5.2

- Avaritia's own crafting tables (Sculk, Nether, End, Extreme and the compressed ones) are gone. All big recipes are
  now only on the Extended Crafting tables, which have auto crafting versions. The 9x9 one is the Ultimate Table from
  Psi. This removes 67 doubled recipes. The Extreme Smithing Table stays: it makes the Endless Cake and the infinity
  elytra, clock and totem.
- The README has new pictures of the Fusion Core and the kyber weapons, and its text is clearer.

## 0.5.1

- Fixed: the game could freeze at random on the loading screen while mods loaded.

## 0.5.0

- **Fusion Core**: all fuels give far more power, from 8,192 EU/t for the first fuels up to 4,194,304 EU/t per fuel
  for chaos fragments, times the parallels. It works with Laser Source Hatches and up to four output hatches.
- The first tier of every machine does more at once.
- **30 new endgame recipes**: the Mana Lotus makes the Botanical Extra Machinery ingots. The Event Horizon skips storage
  sizes, QIO drives and energy cells, and makes 16 times more neutronium. The Confluence makes Infinity Catalysts and
  Endest Pearls.
- The final trophy costs about one seventeenth of what it did.
- The Harvest Tree grows potatoes and carrots.
- Four infinite loops for blood and iron are closed.
- Powah's better solar panels give more power. Evolved Mekanism's top generators give less.
- GregTech machines need maintenance a tenth as often.
- **Four new gun quests**: Stronger Guns (upgrades at the Smithing Table), Daffa's Arsenal, Batter Up and Things to
  Throw.
- Vein mining reaches 128 blocks and costs less hunger.
- Bullets no longer break glass.
- No more guide books in your inventory on first join. The quests show how to make them.
- Chunks of players who are away for a week stop loading.
- Startup on the client went from about 6,800 warnings and errors in the log to about 30. Known harmless messages go
  only to debug.log now.
- Fixed: a game crash when you clicked a block in the recipe viewer's preview of a big machine.
- Fixed: a file conflict that could silently drop recipes at startup.

## 0.4.0

- **Ten big machines**: Storm Spire, Event Horizon, Fusion Core, World Drill, Harvest Tree, Crystal Crown, Blood Maw,
  Mana Lotus, Fractured Spire and Confluence. 30 or more recipes each, across GregTech, AE2, Botania, Ars Nouveau, Blood
  Magic, Powah and more. The GregTech Terminal builds them, and they run in any rotation.
- Better coils, motors, seals and metals raise the tier: more speed, more parallels, more recipes, new colors.
- Hatches go in any casing of a machine. A Parallel Control Hatch multiplies the parallels.
- **Mana and Source Hatches**: a GregTech style input and output for Botania and Ars Nouveau.
- **Kyber weapons**: five of them, each with a special move, six crystal colors, and holocrons that teach the Force.
  Upgrades are in the smithing table.
- **Aspect of the End** and **Aspect of the Void**: right-click to teleport.
- **FramedBlocks and LittleTiles**: slopes, corners, panels, and pieces as small as a sixteenth of a block.
- **Keymap** replaces Controlling: a keyboard that shows what sits on every key. Many mod keys moved to Alt and a letter,
  so far fewer keys clash. Keys that you changed yourself stay.
- The recipes for the circuits, the seals and the Holocron are redrawn. The seals and the Holocron use the Advanced
  Crafting Table.
- The GregTech recipes for NeoECO cost half the processors, take half the time and give more. Duplicate recipes are gone.
- One minimap instead of two, and a backup every two hours instead of every 30 minutes.
- Quests and helper pages for all of it. Press F6.

## 0.3.0

- **A new quest book.** Every chapter has its own room, built and photographed in the game, and every page has a road to
  follow and the real thing on show: lit portals, running machines, whole factories. Your progress stays.
- **The Sithcraft Helper**, a guide inside the game: how to automate with hoppers, pipes and AE2, how to build each
  multiblock, and a page for almost every mod with the recipes that only this pack has. Press F6, or type `/helper`.
- More than 80 new recipes across mods, for the garden, the mob farms, the small machines and the bosses.
- The shop and the bounty boards pay fairer. A surprise box is a gamble again, not an income.
- An overloaded GregTech machine still explodes, but the house stays. Ores in your pocket no longer make you ill.
- Sith Companion 0.4.0: a broken fountain keeps its levels, the Oops Button takes back exactly what dropped, crouch at a
  friend for a high five. The souvenirs turn and float in the quest book.
- All keys of the pack are in the Controls screen and can be any key or mouse button. A key that you clear stays clear.
  Quest texts name the key that you chose. More switches are in the settings files, see the README of Sith Companion.
- Every souvenir is good for something else as well: each is part of a second recipe.
- Ten recipes that gave back more than they cost are gone.

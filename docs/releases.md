# Versions and updates

How a change reaches the players and the server, and how to move an old copy of the pack over.

## One branch, two readers

The launcher of each player and the server read `pack/pack.toml` on the **main** branch. A merge to main is the update:
there is no second step that somebody can forget.

| Who | When it looks | What it does |
|---|---|---|
| A player | each time they press Launch | fetches the files that changed, removes what left the pack |
| The server | every 5 minutes | fetches the new version beside the old one. Nobody online: restarts. Somebody online: a message in the chat, and 10 minutes |

A player with the old version open can play on until the server restarts. Then they close the game and press Launch.
GitHub shows a new version up to 5 minutes late. A launch in that time can stop with a hash error: press Launch again.

## What an update keeps

| Stays | Follows the pack |
|---|---|
| Worlds, the map, screenshots | Mods |
| Keys, video settings, shader packs | Scripts, recipes, the quest book, the guide |
| Quest progress: it hangs on the key of a quest, not on its place or its text | Mod settings |

So these never change in a normal version: the key of a quest, the order of its tasks and rewards, the id of an item, and
the list of mods that add blocks. `make check` compares them with the last version and stops when one is gone.

## Publish a version

Work on a branch. Nothing on it reaches a player.

1. Raise `version` in `pack/pack.toml` and write the section in `CHANGELOG.md`.
2. If Java code changed: raise `version` in `mods/companion/build.gradle`, then `make test` and `make jar N=3`. The file
   must be online before the pack points at it.
3. `make book`, then `make check`.
4. Start the game once with the branch. In the pre-launch command of a test instance, write the name of the branch
   instead of `main`.
5. Merge. Players and the server have it within minutes.
6. `make release` tags main as `v0.3.0` and puts `Sithcraft.zip` and the notes on the release page.

| The version goes from | when |
|---|---|
| 0.3.0 to 0.3.1 | a fix: text, a recipe, a setting |
| 0.3.0 to 0.4.0 | new quests, new mods, new items |
| 0.x to 1.0 | the first version that somebody finished |

**Undo.** `git revert` the merge and push: everybody goes back at their next start. The server keeps a copy of the world
from before each of the last three updates. It is only needed when the bad version added blocks.

**Another Forge version.** The server refuses it until its own setup changes. Each player changes it once in Prism:
Edit, Version, Forge.

## Move an old copy over

For everybody who got the pack as a folder or a zip before it updated itself. It takes ten minutes, and it is done once.

1. In Prism Launcher choose **Add Instance**, then **Import**, and paste this address:

   ```
   https://github.com/0mega24/sithcraft/releases/latest/download/Sithcraft.zip
   ```

2. Press Launch once. The first start downloads about 290 mods. Close the game in the main menu.
3. Select the old instance and choose **Folder**. Do the same with the new one. Copy these from the old `minecraft` folder
   to the new one, and say yes to replace:

   | Copy | What it is |
   |---|---|
   | `options.txt` | keys and video settings |
   | `servers.dat` | the server list |
   | `journeymap` | the map you uncovered |
   | `screenshots`, `shaderpacks`, `resourcepacks` | your own files |
   | `saves` | single player worlds, if you have some |

   Do not copy `mods`, `config` or `kubejs`: they belong to the pack now.
4. Press Launch and join. When all is there, delete the old instance.

Levels, items and quest progress are on the server. They do not move, and nothing happens to them.

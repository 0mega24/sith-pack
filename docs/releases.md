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

## Resource packs

Each folder in packs/ is one resource pack. `make packs N=2` uploads all of them and the server pack as release
packs-2. It then writes their addresses into pack/resourcepacks/ and pack/server-pack.properties. At each start, the
server copies the lines of server-pack.properties into its server.properties. Sith Companion keeps the server pack
loaded while it is the same, so a client reloads textures only when the pack changes. `make check` fails when art,
names or packs changed and the packs were not uploaded again. Run `make packs` with the next N, then commit the new
addresses.

## The list of classes

`pack/config/sithcompanion-classes.txt.gz` names the classes that Sith Companion loads ahead at the start.
A name that no longer exists is skipped, so an old list does no harm; it only helps less. Record a new list after
many mods changed or when the start got slower.

To record a list, build the recorder (first command below). On a test instance, add the `-javaagent` argument to the
Java arguments, delete `config/sithcompanion-classes.txt.gz` there, start the game, join a world, wait until the
recipe viewer is ready and close the game. Then write the list from A.txt. Start twice more with the new list
in place to record B.txt and C.txt, then write the list from all three. The extra starts find classes that must not
be loaded ahead because they could freeze the start; the tool leaves them out. Before you publish, start the game
several times, also with few processor cores.

```
python3 tools/classes.py agent                            # builds out/recorder.jar
# Java argument for the test instance, with full paths:
-javaagent:/full/path/out/recorder.jar=/full/path/A.txt
python3 tools/classes.py list A.txt
python3 tools/classes.py list A.txt B.txt C.txt
```

## Move an old copy over

For everybody who has the pack as a folder or a zip from before it updated itself. It is done once. Keys, the map,
the server list and the worlds stay where they are.

1. Close the game. In Prism Launcher select the instance and choose **Folder**, then open `minecraft`.
2. Download [packwiz-installer-bootstrap.jar](https://github.com/packwiz/packwiz-installer-bootstrap/releases/latest) and
   put it in that folder.
3. Delete the `mods` folder.
4. Back in Prism: **Edit**, **Settings**, **Custom commands**. Switch them on and paste this as the pre-launch command:

   ```
   "$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/0mega24/sithcraft/main/pack/pack.toml
   ```

5. Still in **Settings**, open **Java**. Set maximum memory to 4096 MB and add the [Java arguments](../README.md#memory).
6. Press Launch. The first start downloads about 290 mods, later ones only what changed.

Rather start clean? Choose **Add Instance**, **Import**, and paste this address:

```
https://github.com/0mega24/sithcraft/releases/latest/download/Sithcraft.zip
```

Levels, items and quest progress are on the server. They do not move, and nothing happens to them.

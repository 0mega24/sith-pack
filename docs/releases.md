# Versions and updates

How a change reaches the players and the server, and how to move an old copy of the pack over.

## One release, two readers

A merge to main reaches nobody. `make release` is the update: it moves the branch **release** to main and publishes
the GitHub release (tag `vX.Y.Z`). The launcher of each player reads `pack/pack.toml` on the **release** branch. The
server reads the newest GitHub release.

| Who | When it looks | What it does |
|---|---|---|
| A player | each time they press Launch | fetches the files that changed, removes what left the pack |
| The server | every minute | asks GitHub for the newest release and fetches the files of its tag beside the old version. Nobody online: restarts at once. Somebody online: a message in the chat, and 10 minutes |

The releases mods-N and packs-N (the jar and the resource packs) are not marked "latest", so the server ignores them.

A player with the old version open can play on until the server restarts. Then they close the game and press Launch.
GitHub shows a moved branch to launchers up to 5 minutes late. A launch in that time can stop with a hash error: press
Launch again.

An instance made before 0.8.3 still has main in its pre-launch command, so it gets merges before they are released. To
fix it in Prism: Edit, Settings, Custom commands, Pre-launch command: replace `/main/` with `/release/`.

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
   instead of `release`.
5. Merge. Players and the server get nothing yet.
6. `make release` moves the branch `release` to main, tags main as `v0.3.0` and puts `Sithcraft.zip` and the notes on
   the release page. Players and the server have it within minutes.

| The version goes from | when |
|---|---|
| 0.3.0 to 0.3.1 | a fix: text, a recipe, a setting |
| 0.3.0 to 0.4.0 | new quests, new mods, new items |
| 0.x to 1.0 | the first version that somebody finished |

**Undo.** `git revert` the merge, raise the version, then `make release`: everybody goes back at their next start. The
server keeps a copy of the world from before each of the last three updates. It is only needed when the bad version
added blocks.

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

This is for everybody who has the pack as a folder or a zip from before it updated itself. You do it once.

Please do not reuse the old folder. The updater only deletes files that it installed itself, so your old quests,
recipes and settings would stay and mix with the new ones. Make a new instance and copy a few files over instead.

1. Close the game.
2. In Prism Launcher choose **Add Instance**, then **Import**, and paste this address:

   ```
   https://github.com/0mega24/sithcraft/releases/latest/download/Sithcraft.zip
   ```

   Do not press **Launch** yet.
3. Select the old instance, choose **Folder**, then open `minecraft`. Copy the items below that are there. If one
   is missing, skip it.
   - `options.txt`: your keys and video settings
   - `servers.dat`: your server list
   - `journeymap`: your map
   - `shaderpacks`: your shaders
   - `saves`: your single player worlds
4. Select the new instance, choose **Folder**, open `minecraft` and paste them there.
5. Set the memory as shown in [Memory](../README.md#memory).
6. Press **Launch**. The first start downloads about 290 mods. Later starts only download what changed.
7. When everything works, you can delete the old instance. Keep it until then.

Do not copy anything else. Do not copy `mods`, `config` or `kubejs`.

Your levels, items and quest progress on the server are stored on the server. They do not move, and nothing
happens to them.

# Versions and updates

How a change reaches the players and the server, and how to move an old copy of the pack over.

## One release, two readers

A merge to main reaches nobody. `make release` is the update: GitHub builds our own mods, publishes the release (tag
`vX.Y.Z`) and moves the branch **release** to it. The launcher of each player reads `pack/pack.toml` on the
**release** branch. The server reads the newest GitHub release.

| Who | When it looks | What it does |
|---|---|---|
| A player | each time they press Launch | fetches the files that changed, removes what left the pack |
| The server | every minute | asks GitHub for the newest release and fetches the files of its tag beside the old version. Nobody online: restarts at once. Somebody online: a message in the chat, and 10 minutes |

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

A new install starts with lighter video settings, from `OPTIONS` in `tools/prism.py`. An update never writes them.

So these never change in a normal version: the key of a quest, the order of its tasks and rewards, the id of an item, and
the list of mods that add blocks. `make check` compares them with the last version and stops when one is gone.

## Publish a version

Work on a branch. Nothing on it reaches a player. Each pull request runs `make check` and
nothing else.

1. Raise `version` in `pack/pack.toml` and write the section in `CHANGELOG.md`.
2. If Java code changed: `make test`, on your own machine. It starts a game server, so it is not in CI. `make release`
   runs it again when `mods/` changed since the last version. Sith Companion has the version of the pack, from `pack/pack.toml`.
   Nobody raises a second number.
3. `make book`, then `make check`.
4. Start the game once before the merge: `make files URL=http://localhost:8000/files`, then
   `python3 -m http.server -d out/release 8000`. In the pre-launch command of a test instance, write
   `http://localhost:8000/pack/pack.toml` as the address. With a new mod that has blocks or items, put the authors' mod
   `mods/devkit` in that instance and run `/devkit sheet`. The sheet of all pictures is 4096x4096 and was 76% full in
   0.12.0. A full sheet doubles, and so does its video memory.
5. Merge. Players and the server get nothing yet.
6. `make release` needs the merge and a clean, newest main. It stops when `CHANGELOG.md` has no section for the
   version or the version was released before. It starts the GitHub workflow `.github/workflows/release.yml` on
   main and shows its progress. GitHub builds Sith Companion, Just Dire Things, Modular Bees and the resource packs
   from main, writes the download links and hashes into the pack. It makes one commit beside
   main with them. That commit gets the tag `v0.3.0` and the release page with `Sithcraft.zip` and the notes. Then the
   branch `release` moves to it. The server reads the tag, launchers read the branch. Players and the server have it
   within minutes.

`pack/` on main has no links to our own files: the three mods, the resource packs and `server-pack.properties`. Never
add them by hand. A file that is the same as in the last version keeps its old link, so nobody downloads it again.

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

## Land around spawn

`pack/kubejs/server_scripts/pregenerate.js` tells Chunky to make the land within 1,500 blocks of spawn. It starts 10
seconds after the server, pauses when somebody joins and goes on when the last player leaves. Land that exists is
skipped. It takes about 15 minutes on 8 cores and 670 MB of disk. A mod that adds plants or buildings must come in
before the land is made: they show up only in new land.

## Resource packs

Each folder in packs/ is one resource pack. At each release, GitHub builds all of them and the server pack and writes
their addresses into pack/resourcepacks/ and pack/server-pack.properties in the release commit. At each start, the
server copies the lines of server-pack.properties into its server.properties. Sith Companion keeps the server pack
loaded while it is the same, so a client reloads textures only when the pack changes. Older versions still link to
the releases mods-N and packs-N, so never delete those releases.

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
6. Press **Launch**. The first start downloads about 300 mods. Later starts only download what changed.
7. When everything works, you can delete the old instance. Keep it until then.

Do not copy anything else. Do not copy `mods`, `config` or `kubejs`.

Your levels, items and quest progress on the server are stored on the server. They do not move, and nothing
happens to them.

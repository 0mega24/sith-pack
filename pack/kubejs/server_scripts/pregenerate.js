// The server makes the land around spawn, and where portals lead, while nobody is there, so walking into new land does not slow it down.
// Chunky is on the server only. It skips land that exists, so starting it again at each start costs little.
const LAND = 1500 // blocks from spawn in each direction
const FOREST = 'twilightforest:twilight_forest'
const chunky = (server, line) => server.runCommandSilent('chunky ' + line)
const area = (server, world, x, z, radius) => chunky(server, `start ${world} square ${Math.round(x)} ${Math.round(z)} ${radius}`)

// A step in the Twilight Forest is an eighth of one here, so a portal 100 blocks from spawn comes out 800 blocks away. Nobody can guess
// where that will be: the server remembers where the last one came out.
const inForest = {}
let newForest = false
const forest = server => {
  let d = server.persistentData, spawn = server.overworld().sharedSpawnPos
  let known = d.contains('sithForestX')
  area(server, FOREST, known ? d.getInt('sithForestX') : spawn.x * 8, known ? d.getInt('sithForestZ') : spawn.z * 8, 600)
}
if (Platform.isLoaded('chunky') && Platform.isLoaded('twilightforest')) ServerEvents.tick(event => {
  let server = event.server
  if (server.tickCount % 100 != 0) return
  server.players.forEach(p => {
    let now = p.level.dimension.toString() == FOREST, id = p.uuid.toString()
    if (now && !inForest[id]) {
      let d = server.persistentData
      if (!d.contains('sithForestX') || Math.abs(d.getInt('sithForestX') - p.x) > 300 || Math.abs(d.getInt('sithForestZ') - p.z) > 300) {
        d.putInt('sithForestX', p.x)
        d.putInt('sithForestZ', p.z)
        newForest = true
      }
    }
    inForest[id] = now
  })
})

ServerEvents.loaded(event => {
  if (!Platform.isLoaded('chunky')) return
  let server = event.server
  // Chunky takes no task while the server is still starting
  server.scheduleInTicks(200, () => {
    if (server.playerCount > 0) return
    let spawn = server.overworld().sharedSpawnPos
    chunky(server, 'continue') // tasks from before the restart
    area(server, 'minecraft:overworld', spawn.x, spawn.z, LAND)
    area(server, 'minecraft:the_nether', spawn.x / 8, spawn.z / 8, 400) // every portal on that land comes out within 190 blocks
    if (Platform.isLoaded('twilightforest')) forest(server)
  })
})
PlayerEvents.loggedIn(event => {
  if (Platform.isLoaded('chunky')) chunky(event.server, 'pause')
})
PlayerEvents.loggedOut(event => {
  if (!Platform.isLoaded('chunky')) return
  let server = event.server
  server.scheduleInTicks(100, () => {
    if (server.playerCount > 0) return
    chunky(server, 'continue')
    if (!newForest) return
    newForest = false
    chunky(server, 'cancel ' + FOREST) // around the old place
    chunky(server, 'confirm')
    forest(server)
  })
})

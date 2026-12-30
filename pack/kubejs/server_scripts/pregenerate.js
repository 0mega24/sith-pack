// The server makes the land around spawn while nobody is there, so walking into new land does not slow it down.
// Chunky is on the server only. It skips land that exists, so starting it again at each start costs little.
const LAND = 1500 // blocks from spawn in each direction
const chunky = (server, line) => server.runCommandSilent('chunky ' + line)
ServerEvents.loaded(event => {
  if (!Platform.isLoaded('chunky')) return
  let server = event.server
  // Chunky takes no task while the server is still starting
  server.scheduleInTicks(200, () => {
    if (server.playerCount > 0) return
    chunky(server, 'world minecraft:overworld')
    chunky(server, 'spawn')
    chunky(server, 'radius ' + LAND)
    chunky(server, 'continue') // a task from before the restart
    chunky(server, 'start')
  })
})
PlayerEvents.loggedIn(event => {
  if (Platform.isLoaded('chunky')) chunky(event.server, 'pause')
})
PlayerEvents.loggedOut(event => {
  if (!Platform.isLoaded('chunky')) return
  let server = event.server
  server.scheduleInTicks(100, () => {
    if (server.playerCount == 0) chunky(server, 'continue')
  })
})

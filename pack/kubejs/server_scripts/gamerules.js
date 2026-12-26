// Fire does not spread, and players keep their items on death: the server is for fun, not loss.
ServerEvents.loaded(event => {
  event.server.runCommandSilent('gamerule doFireTick false')
  event.server.runCommandSilent('gamerule keepInventory true')
})

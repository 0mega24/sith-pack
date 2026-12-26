// One player in bed skips the night: the server is small, and waiting for everyone is no fun.
ServerEvents.loaded(event => {
  event.server.runCommandSilent('gamerule playersSleepingPercentage 1')
})

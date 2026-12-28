// A line for the day when somebody joins. The lines are in config/sithcompanion-list.json, next to those of the server list
const LIST = JsonIO.read('config/sithcompanion-list.json')
PlayerEvents.loggedIn(event => {
  if (!LIST) return
  let days = LIST.get('days'), date = Java.loadClass('java.time.LocalDate').now()
  // a new line at midnight, the same for everybody that day
  event.player.tell(Text.of(LIST.get('title')))
  event.player.tell(Text.of(String(days.get(date.toEpochDay() % days.size()))).color('#d9c3a0'))
})

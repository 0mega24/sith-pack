// A tier block says which big machines take it, and what it gives there
ItemEvents.tooltip(event => {
  let lines = {}
  global.sithMachines.list.forEach(m => global.sithMachines.parts(m).forEach((b, i) => {
    let id = String(b.id)
    lines[id] = lines[id] || []
    lines[id].push(Text.translatable('sith.part', m.title, String(i + 1), String(m.times[i])).aqua())
  }))
  Object.keys(lines).forEach(id => event.add(id, lines[id]))
})

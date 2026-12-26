#!/usr/bin/env python3
"""Write a KubeJS script that really does every explosion and water recipe in a test world.

Usage: world_test.py DESIGN_JSON > kubejs/server_scripts/zz_world_test.js, then join a creative world.
The result is in kubejs/exported/world.json about 20 seconds later.
"""
import json
import sys

KIND = {"On the floor, next to exploding TNT": "tnt", "Thrown in water": "water"}
cells = [[KIND[r["m"]], r["i"], r["o"]] for r in json.load(open(sys.argv[1]))["recipes"] if r["m"] in KIND]
print("const CELLS =", json.dumps(cells))
print("""let wt = 0, wres = []
const near = (s, x, y, z) => { let g = []; s.overworld().getEntities().forEach(e => { if (e.item && Math.abs(e.x - x) < 7 && Math.abs(e.z - z) < 7 && Math.abs(e.y - y) < 9) g.push(e.item.count + ' ' + e.item.id) }); return g }
ServerEvents.tick(event => {
  let s = event.server, c = x => s.runCommandSilent(x)
  if (!s.players.length || wt > 361) return
  wt++
  CELLS.forEach((r, n) => {
    let x = 8 + (n % 8) * 16, z = 8 + Math.floor(n / 8) * 16, y = 220
    if (wt == 20) c(`forceload add ${x} ${z}`)
    if (wt == 80) { c(`fill ${x-5} ${y-1} ${z-5} ${x+5} ${y+5} ${z+5} minecraft:bedrock hollow`); if (r[0] != 'tnt') c(`setblock ${x} ${y} ${z} minecraft:${r[0]}`) }
    if (wt == 120) {
      r[1].forEach(i => c(`summon minecraft:item ${x}.5 ${y}.3 ${z}.5 {Item:{id:"${i[0]}",Count:${i[1]}b},Motion:[0.0,0.0,0.0]}`))
      if (r[0] == 'tnt') c(`summon minecraft:tnt ${x+1}.5 ${y} ${z}.5 {Fuse:40}`)
    }
    if (wt == 360) {
      let got = near(s, x, y, z)
      wres.push({ how: r[0], want: r[2][1] + ' ' + r[2][0], ok: got.indexOf(r[2][1] + ' ' + r[2][0]) >= 0, got: got })
      c(`fill ${x-5} ${y-1} ${z-5} ${x+5} ${y+5} ${z+5} minecraft:air`)
    }
  })
  if (wt == 361) { JsonIO.write('kubejs/exported/world.json', { r: wres }); c('forceload remove all') }
})""")

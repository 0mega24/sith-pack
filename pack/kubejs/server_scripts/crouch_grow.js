// Crouch to grow: each time a player starts to crouch, every plant that AE2's growth accelerator
// can speed up (block tag ae2:growth_acceleratable: crops, saplings, sugar cane, bamboo, ...) in a
// 5x5 area around them, one block down to one block up, has a chance to get one random tick, as
// the accelerator gives. Server only.
const TAG = 'ae2:growth_acceleratable'
const BlockPos = Java.loadClass('net.minecraft.core.BlockPos')
const CHANCE = 0.5 // per plant, per crouch; a random tick itself grows a crop only sometimes
const RADIUS = 2 // 5x5

// Crouch state of the last tick, by player UUID: only the start of a crouch counts.
const crouching = {}

PlayerEvents.loggedOut(event => {
  delete crouching[event.player.uuid.toString()]
})

PlayerEvents.tick(event => {
  const player = event.player
  const id = player.uuid.toString()
  const now = player.isCrouching()
  const started = now && !crouching[id]
  crouching[id] = now
  if (!started) return

  const level = event.level
  // Plain JS numbers: Java integers here would join as text in x + dx.
  const x = Math.floor(player.x)
  const y = Math.floor(player.y)
  const z = Math.floor(player.z)
  for (let dx = -RADIUS; dx <= RADIUS; dx++) {
    for (let dz = -RADIUS; dz <= RADIUS; dz++) {
      for (let dy = -1; dy <= 1; dy++) {
        // A real BlockPos: with three JS numbers, getBlock picks another overload.
        // let, not const: Rhino keeps a const inside a loop at its first value.
        let block = level.getBlock(new BlockPos(x + dx, y + dy, z + dz))
        if (!block.hasTag(TAG) || Math.random() >= CHANCE) continue
        block.blockState.randomTick(level, block.pos, level.random)
      }
    }
  }
})

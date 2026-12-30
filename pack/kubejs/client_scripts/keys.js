// Better default keys, set once. A key the player has changed stays as it is, and all of them can be changed later.
// "alt c" is Alt and C, an empty text is no key.
const KEYS = {
  'key.ars_nouveau.open_book': 'alt c', 'key.evilcraft.exaltedCrafting': 'alt e', 'key.draconicevolution.tool_config': 'alt k', 'chunkloaders.keys.open_screen': 'alt l',
  'key.moreartifacts.eye.teleport': 'alt f', 'key.moreartifacts.dragon.eye': 'alt y', 'key.ars_elemental.open_pouch': 'alt q',
  'key.ars_nouveau.switch_armarium_slot': 'alt i', 'key.ars_nouveau.choose_armarium_slot': 'alt p', 'key.ars_nouveau.head_curio_hotkey': 'alt o',
  // armor and jetpacks: one key for the same job in every mod
  'keybind.ironjetpacks.engine': 'alt v', 'gtceu.key.enable_jetpack': 'alt v', 'keybind.ironjetpacks.hover': 'alt h', 'gtceu.key.armor_hover': 'alt h',
  'gtceu.key.armor_mode_switch': 'alt m', 'gtceu.key.armor_charging': 'alt n', 'gtceu.key.enable_boots': 'alt period', 'key.avaritia.neutron_ring': 'alt comma',
  'key.mekanism.head_mode': 'alt u', 'key.mekanism.chest_mode': 'alt g', 'key.mekanism.legs_mode': 'alt j', 'key.mekanism.feet_mode': 'alt b',
  // guns
  'key.tacz.crawl.desc': 'x', 'key.tacz.fire_select.desc': 'n', 'key.tacz.inspect.desc': 'comma', 'key.tacz.zoom.desc': 'semicolon',
  // rarely used, and in the way
  'key.mekanism.key_hud': '', 'key.logisticsnetworks.toggle_wrench_hud': '', 'key.curiotiab.hide': '', 'iris.keybind.reload': '', 'quark.keybind.lock_rotation': '', 'key.toastcontrol.clear': '',
  'key.journeymap.toggle_waypoints': '', 'key.journeymap.minimap_preset': '', 'key.journeymap.minimap_type': '', 'key.ftbchunks.minimap.zoomIn': '', 'key.ftbchunks.minimap.zoomOut': ''
}
// what came after the first set, for games that have that one
const LATER = {
  'prsm.key.toggle': 'alt grave.accent',
  'keymap.keyOpenKeymap': '' // had the key of FTB Ultimine. The screen is in Options, Controls
}
const KEYS_DONE = 'kubejs/config/sith_keys.json'
let keysSet = false
ClientEvents.tick(event => {
  if (keysSet) return
  keysSet = true
  let done = JsonIO.read(KEYS_DONE)
  if (done && done.version >= 2) return
  let Mapping = Java.loadClass('net.minecraft.client.KeyMapping'), Input = Java.loadClass('com.mojang.blaze3d.platform.InputConstants'), Mod = Java.loadClass('net.minecraftforge.client.settings.KeyModifier')
  let options = Java.loadClass('net.minecraft.client.Minecraft').getInstance().options, n = 0
  options.keyMappings.forEach(k => {
    let want = LATER[String(k.getName())]
    if (want === undefined && !done) want = KEYS[String(k.getName())]
    if (want === undefined || !k.isDefault()) return
    let [mod, key] = want.startsWith('alt ') ? [Mod.ALT, want.substring(4)] : [Mod.NONE, want]
    k.setKeyModifierAndCode(mod, key ? Input.getKey('key.keyboard.' + key) : Input.UNKNOWN)
    n++
  })
  Mapping.resetMapping()
  options.save()
  JsonIO.write(KEYS_DONE, { version: 2, changed: n })
  if (done) return
  // two mods draw a map in the corner: JourneyMap keeps it, M still opens the claims
  try {
    let C = Java.loadClass('dev.ftb.mods.ftbchunks.client.FTBChunksClientConfig')
    C.MINIMAP_ENABLED.set(false)
    C.saveConfig()
  } catch (x) { console.warn('keys.js: minimap stays: ' + x) }
})

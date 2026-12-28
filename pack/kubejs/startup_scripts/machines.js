// The big machines. Their shape, blocks and light live in Sith Companion; here is what they do
const MACHINES = [
  {"id": "storm", "title": "Storm Spire", "tip": ["Charges and inscribes with lightning", "Runs twice as fast in a thunderstorm", "Higher coils: more parallels, higher tiers"], "names": ["Cupronickel", "Kanthal", "Nichrome", "RTM Alloy", "HSS-G", "Naquadah", "Trinium", "Tritanium"], "io": [6, 6, 2, 2], "hull": "gtceu:solid_machine_casing", "casing": "gtceu:block/casings/gcym/nonconducting_casing", "overlay": "gtceu:block/multiblock/fusion_reactor", "times": [2, 4, 8, 16, 32, 64, 128, 256], "magic": false},
  {"id": "horizon", "title": "Event Horizon", "tip": ["Compresses matter under extreme gravity", "Makes singularities and storage parts", "Higher coils: more parallels, higher tiers"], "names": ["Cupronickel", "Kanthal", "Nichrome", "RTM Alloy", "HSS-G", "Naquadah", "Trinium", "Tritanium"], "io": [6, 6, 2, 2], "hull": "gtceu:clean_machine_casing", "casing": "gtceu:block/casings/solid/machine_casing_clean_stainless_steel", "overlay": "gtceu:block/multiblock/gcym/large_material_press", "times": [2, 4, 8, 16, 32, 64, 128, 256], "magic": false},
  {"id": "core", "title": "Fusion Core", "tip": ["Burns fuels of every mod for power", "Some fuels leave metals behind", "Higher coils: more parallels, stronger fuels"], "names": ["Cupronickel", "Kanthal", "Nichrome", "RTM Alloy", "HSS-G", "Naquadah", "Trinium", "Tritanium"], "io": [6, 6, 2, 2], "hull": "gtceu:robust_machine_casing", "casing": "gtceu:block/casings/solid/machine_casing_robust_tungstensteel", "overlay": "gtceu:block/multiblock/fusion_reactor", "times": [2, 4, 8, 16, 32, 64, 128, 256], "magic": false},
  {"id": "wringer", "title": "Starwringer", "tip": ["Wrings raw ores from a caged star", "Needs an ore sample and Drilling Fluid", "Higher lenses: more and rarer outputs", "Optional mana and source: each doubles the output"], "names": ["Steel", "Electrum", "Netherite", "Draconium"], "io": [1, 9, 1, 1], "hull": "sithcompanion:umbral_casing", "casing": "sithcompanion:block/m/umbral_casing", "overlay": "gtceu:block/multiblock/bedrock_ore_miner", "times": [2, 8, 32, 128], "magic": false},
  {"id": "tree", "title": "Harvest Tree", "tip": ["Grows crops, trees and essences", "The seed is not consumed. Uses water", "Higher essence blocks: more parallels, higher tiers", "Optional mana/source: seed-only output x4 each"], "names": ["Inferium", "Prudentium", "Tertium", "Imperium", "Supremium"], "io": [6, 6, 2, 2], "hull": "botania:livingwood_log", "casing": "botania:block/livingwood_log", "overlay": "gtceu:block/multiblock/gcym/large_brewer", "times": [4, 8, 16, 32, 64], "magic": true},
  {"id": "crown", "title": "Crystal Crown", "tip": ["Grows crystals from dust and seeds", "Uses water", "Higher crystal blocks: more parallels, higher tiers"], "names": ["Quartz", "Fluix", "Niotic", "Spirited", "Nitro"], "io": [6, 6, 2, 2], "hull": "gtceu:industrial_steam_casing", "casing": "gtceu:block/casings/gcym/industrial_steam_casing", "overlay": "gtceu:block/multiblock/gcym/large_autoclave", "times": [4, 8, 16, 32, 64], "magic": false},
  {"id": "maw", "title": "Blood Maw", "tip": ["Slates, mob drops, mana and source from blood", "Uses Life Essence", "Higher slate blocks: more parallels, higher tiers"], "names": ["Blank", "Reinforced", "Imbued", "Demonic", "Ethereal"], "io": [6, 6, 2, 2], "hull": "bloodmagic:largebloodstonebrick", "casing": "bloodmagic:block/largebloodstonebrick", "overlay": "gtceu:block/multiblock/research_station", "times": [4, 8, 16, 32, 64], "magic": true},
  {"id": "lotus", "title": "Mana Lotus", "tip": ["Mana infusion, runes and elven trade in bulk", "Uses mana from an input hatch", "Higher metal blocks: more parallels, higher tiers"], "names": ["Manasteel", "Elementium", "Terrasteel", "Alfsteel"], "io": [6, 6, 2, 2], "hull": "botania:livingrock_bricks", "casing": "botania:block/livingrock_bricks", "overlay": "gtceu:block/multiblock/gcym/large_brewer", "times": [4, 16, 32, 64], "magic": true},
  {"id": "spire", "title": "Fractured Spire", "tip": ["Imbuement and essences in bulk", "Uses source from an input hatch", "Higher keystones: more parallels, higher tiers"], "names": ["Novice", "Apprentice", "Archmage"], "io": [6, 6, 2, 2], "hull": "ars_nouveau:sourcestone_large_bricks", "casing": "ars_nouveau:block/sourcestone_large_bricks", "overlay": "gtceu:block/multiblock/research_station", "times": [4, 16, 64], "magic": true},
  {"id": "conf", "title": "Confluence", "tip": ["Fuses Botania, Ars Nouveau and Blood Magic", "For parts no single mod can make", "Higher metal blocks: more parallels, higher tiers"], "names": ["Draconium", "Awakened Draconium", "Ultimate"], "io": [6, 6, 2, 2], "hull": "ae2:smooth_sky_stone_block", "casing": "ae2:block/smooth_sky_stone_block", "overlay": "gtceu:block/multiblock/fusion_reactor", "times": [4, 16, 64], "magic": true}
]
const $R = 'com.gregtechceu.gtceu.api.recipe'
const $Big = Java.loadClass('dev.omega.sithcompanion.machine.BigMachine')
const $Design = Java.loadClass('dev.omega.sithcompanion.machine.Design')
const $Mod = Java.loadClass($R + '.modifier.ModifierFunction')
const $Par = Java.loadClass($R + '.modifier.ParallelLogic')
const $Content = Java.loadClass($R + '.content.ContentModifier')
const $EU = Java.loadClass('com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability')
const $Energy = Java.loadClass($R + '.ingredient.EnergyStack')
const $Items = Java.loadClass('com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability')
const $Types = Java.loadClass('com.gregtechceu.gtceu.api.registry.GTRegistries').RECIPE_TYPES
// what runs through the hatches of Botania and Ars Nouveau: how a recipe names it, and how it is told to the player
const num = n => String(n).replace(/\B(?=(\d{3})+$)/g, ',')
const TANKS = { mana: n => 'Mana: ' + num(n), source: n => 'Source: ' + num(n) }  // no percent sign: the recipe page reads it as a format code
const cap = s => s[0].toUpperCase() + s.substring(1)

// what may stand in place of the plain casing: anywhere the plan shows it
// the auto-builder would fill the casing with hatches nobody needs: it only places what must be there
// and the preview would leave a hole for each: previewCount 0 keeps them out of it
const quiet = p => { p.limited.forEach(q => { q.candidates = null; q.previewCount = 0 }); return p }
const TANK = (kind, way) => quiet(Predicates.blocks('sithcompanion:' + kind + '_' + way + '_hatch', 'sithcompanion:large_' + kind + '_' + way + '_hatch').setMaxGlobalLimited(4))
const HATCHES = m => {
  let any = (what, min, max) => { let p = Predicates.abilities(what).setMinGlobalLimited(min).setMaxGlobalLimited(max); return min ? p : quiet(p) }
  let q = any(PartAbility.IMPORT_ITEMS, 1, 4).or(any(PartAbility.EXPORT_ITEMS, 1, 4)).or(any(PartAbility.IMPORT_FLUIDS, ['wringer', 'tree', 'crown', 'maw'].includes(m.id) ? 1 : 0, 3)).or(any(PartAbility.EXPORT_FLUIDS, 0, 3))
  q = q.or(any(m.id == 'core' ? [PartAbility.OUTPUT_ENERGY, PartAbility.SUBSTATION_OUTPUT_ENERGY, PartAbility.OUTPUT_LASER] : [PartAbility.INPUT_ENERGY, PartAbility.SUBSTATION_INPUT_ENERGY, PartAbility.INPUT_LASER], m.magic ? 0 : 1, m.id == 'core' ? 4 : 2))
  q = q.or(any(PartAbility.PARALLEL_HATCH, 0, 1))
  Object.keys(TANKS).forEach(k => { q = q.or(TANK(k, 'input')).or(TANK(k, 'output')) })
  return q
}

// the tier gives the parallels, a Parallel Control Hatch multiplies them
const hatched = a => { let h = a.getParallelHatch(); return h.isPresent() ? h.get().getCurrentParallel() : 1 }
const atOnce = (m, a) => m.times[a.grade() - 1] * hatched(a)
// and speed: up to four times as fast at the best tier, for a recipe that needs only the first. In the core a fuel lasts longer instead
const haste = (m, a, need) => Math.pow(4, (a.grade() - Math.max(1, need)) / (m.names.length - 1))
global.sithMachines = { list: MACHINES, atOnce: atOnce }

const cut = (recipe, most) => {
  let r = recipe.copy(), all = r.outputs.get($Items.CAP)
  r.outputs.put($Items.CAP, all.subList(0, Math.min(most, all.size())))
  return r
}
// what mana and source on top do. Only for what eats nothing but its seed: the rest would copy its input
const FEED = { tree: { mana: 1000, source: 200, grow: 4 }, wringer: { mana: 2000, source: 400, grow: 2 } }
// a recipe without power of its own takes an Energy Hatch for speed: a step for each voltage from HV on
const steps = (a, ticks, each) => {
  let e = a.getEnergyContainer(), volt = a.getOverclockVoltage(), n = 0, eu = 480
  while (eu <= volt && eu <= e.getEnergyStored() && ticks * Math.pow(each, n + 1) >= 1) { n++; eu *= 4 }
  return n
}
const seedOnly = recipe => { let l = recipe.inputs.get($Items.CAP); return !!l && l.toArray().every(c => c.chance == 0) }
const boost = (m, a, recipe) => {
  let no = s => $Mod.cancel(Text.of(s).red()), tier = a.grade(), x = atOnce(m, a), need = recipe.data.getInt('tier')
  if (need > tier) return no('Requires tier ' + need + ': ' + m.names[need - 1])
  let time = m.id == 'core' ? haste(m, a, need) : 1 / haste(m, a, need)
  if (m.id == 'storm' && a.getLevel().isThundering()) time /= 2
  for (let k of Object.keys(TANKS)) {
    let eats = recipe.data.getInt(k), gives = recipe.data.getInt(k + '_out')
    if (eats > 0) {
      let have = a.stock(k)
      if (eats > have) return no('Not enough ' + k + ': ' + num(have) + ' / ' + num(eats))
      x = Math.min(x, Math.floor(have / eats))
    }
    if (gives > 0) {
      let room = a.room(k)
      if (gives > room) return no('Output hatch full: ' + k)
      x = Math.min(x, Math.floor(room / gives))
    }
  }
  // a generator: as many as its power hatches carry away
  if (m.id == 'core') {
    let e = a.getEnergyContainer(), most = e.getOutputVoltage() * e.getOutputAmperage()
    x = Math.min(x, Math.floor(most / recipe.getOutputEUt().getTotalEU()))
    if (x < 1) return no('Energy output too low: ' + num(most) + ' EU/t')
  }
  // a higher tier brings up more: cut the outputs that this one does not reach
  let most = recipe.data.getInt('out' + tier)
  if (most > 0) recipe = cut(recipe, most)
  let feed = FEED[m.id], fed = feed && seedOnly(recipe) ? Object.keys(TANKS).filter(k => a.stock(k) >= (recipe.data.getInt(k) + feed[k]) * x) : []
  let grown = fed.length ? $Mod.builder().outputModifier($Content.multiplier(Math.pow(feed.grow, fed.length))).build() : null
  if (grown) recipe = grown.apply(recipe)
  let n = m.id == 'core' ? $Par.getParallelAmountWithoutEU(a, recipe, x) : $Par.getParallelAmount(a, recipe, x)
  if (n == 0) return $Mod.NULL
  let b = $Mod.builder().modifyAllContents($Content.multiplier(n))
  let powered = m.id == 'core' || recipe.getInputEUt().getTotalEU() > 0, each = m.magic ? 0.5 : 0.25
  if (powered) b = b.eutMultiplier(n)  // a recipe without power stays without: a multiplier would make it an output of 0
  let up = powered ? 0 : steps(a, recipe.duration * time, each)
  b = b.parallels(n).durationMultiplier(time * Math.pow(each, up)).build()
  if (!fed.length && !up && !(most > 0)) return b
  return b.compose(r => {
    let g = most > 0 ? cut(r, most) : r.copy()
    if (grown) {
      let d = g.data.copy()
      fed.forEach(k => d.putInt(k, d.getInt(k) + feed[k]))
      g = grown.apply(g)
      g.data = d
    }
    if (up) $EU.putEUContent(g.tickInputs, new $Energy(480 * Math.pow(4, up - 1)))
    return g
  })
}
const many = (recipe, k) => recipe.data.getInt(k) * Math.max(1, recipe.parallels) * Math.max(1, recipe.subtickParallels)
const enough = (a, recipe) => Object.keys(TANKS).every(k => a.stock(k) >= many(recipe, k) && a.room(k) >= many(recipe, k + '_out'))
// four times the power, four times the speed. Below one tick: more at once, as long as the hatches for mana and source keep up
const faster = (a, recipe) => {
  let more = GTRecipeModifiers.OC_PERFECT_SUBTICK.getModifier(a, recipe), plain = GTRecipeModifiers.OC_PERFECT.getModifier(a, recipe)
  let x = more.apply(recipe)
  return x && enough(a, x) ? more : plain  // never a function of this script: Java gets it too late and the server stops
}
const start = (a, recipe) => {
  if (!enough(a, recipe)) return false
  for (let k of Object.keys(TANKS)) a.drain(k, many(recipe, k))
  return true
}
const finish = a => {
  let l = a.recipeLogic, r = l.lastRecipe
  // this also runs when a recipe is broken off: pay only for a finished one
  if (r && l.progress >= l.duration) Object.keys(TANKS).forEach(k => a.fill(k, many(r, k + '_out')))
}

GTCEuStartupEvents.registry('gtceu:recipe_type', event => MACHINES.forEach(m => {
  event.create('sith_' + m.id).category('multiblock').setEUIO(m.id == 'core' ? 'out' : 'in').setMaxIOSize(m.io[0], m.io[1], m.io[2], m.io[3])
    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, FillDirection.LEFT_TO_RIGHT)
}))

// two or more lines, one by one: GregTech takes no list here, and says nothing about it
const tell = (b, m) => {
  let a = Text.of(m.tip[0]).white(), c = Text.of(m.tip[1]).gray(), d = Text.of(m.tip[2]).aqua(), up = Text.translatable('sith.swap').gray(), hull = Text.translatable('sith.hatches', Text.translatable('block.' + m.hull.replace(':', '.'))).gray()
  let all = [a, c, d]
  if (m.tip[3]) all.push(Text.of(m.tip[3]).lightPurple())
  if (m.magic) all.push(Text.of('No power needed. HV+ Energy Hatch: 2x speed per voltage.').yellow())
  return b.tooltips.apply(b, all.concat([hull, up]))
}
GTCEuStartupEvents.registry('gtceu:machine', event => MACHINES.forEach(m => {
  let mods = [(a, r) => boost(m, a, r)]
  if (!m.magic && m.id != 'core') mods.push((a, r) => faster(a, r))
  let b = tell(event.create('sith_' + m.id, 'multiblock').machine(h => new $Big(h, m.id)).rotationState(RotationState.ALL).allowExtendedFacing(true).allowFlip(false).recipeTypes('sith_' + m.id).langValue(m.title), m)
    .appearanceBlock(() => Block.getBlock(m.hull))
    .recipeModifiers(mods).beforeWorking((a, r) => start(a, r)).afterWorking(a => finish(a))
    .pattern(d => $Design.of(m.id).pattern(d, HATCHES(m), 24))
    .shapeInfos(d => $Design.of(m.id).pages(d))
    .workableCasingModel(m.casing, m.overlay)
    .additionalDisplay((a, l) => {
      if (!a.isFormed() || a.getLevel().isClientSide()) return
      // on top: below the lines of GregTech nobody would see them
      let up = $Design.of(m.id).parts()[a.grade()], top = [
        Text.of('Tier ' + a.grade() + ' / ' + m.names.length + ': ' + m.names[a.grade() - 1]).aqua(),
        Text.of('Parallels: ' + atOnce(m, a)).aqua(),
        Text.of((m.id == 'core' ? 'Fuel life: ' : 'Tier speed: ') + Math.round(haste(m, a, 1) * 10) / 10 + 'x').aqua()
      ]
      if (up) top.push(Text.translatable('sith.next', String(a.grade() + 1), String(a.weakest()), $Design.of(m.id).parts()[a.grade() - 1].name, up.name).gray())
      top.reverse().forEach(x => l.add(0, x))
      Object.keys(TANKS).forEach(k => { let n = a.stock(k); if (n > 0) l.add(Text.of(cap(k) + ': ' + num(n)).lightPurple()) })
    })
  if (m.id == 'core') b.generator(true)
}))
StartupEvents.postInit(() => MACHINES.forEach(m => {
  let t = $Types.get(new ResourceLocation('gtceu', 'sith_' + m.id))
  t.addDataInfo(d => { let n = d.getInt('tier'); return n > 1 ? 'Tier ' + n + ': ' + m.names[n - 1] : '' })
  m.names.forEach((name, i) => t.addDataInfo(d => {
    let had = d.getInt('out' + i), n = d.getInt('out' + (i + 1))
    return had > 0 && n > had ? 'Tier ' + (i + 1) + ' (' + name + '): ' + (n - had > 1 ? 'outputs ' + (had + 1) + ' to ' + n : 'output ' + n) : ''
  }))
  Object.keys(TANKS).forEach(k => {
    t.addDataInfo(d => { let n = d.getInt(k); return n > 0 ? TANKS[k](n) : '' })
    t.addDataInfo(d => { let n = d.getInt(k + '_out'); return n > 0 ? TANKS[k](n) + ' (output)' : '' })
  })
}))

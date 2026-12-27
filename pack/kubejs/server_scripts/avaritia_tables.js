// One kind of big table: every Avaritia table recipe moves to the Extended Crafting tables, which have
// auto crafting versions. Avaritia tiers and EC tiers use the same grid sizes: 1 = 3x3, 2 = 5x5, 3 = 7x7, 4 = 9x9.
// Avaritia's own crafting tables have nothing left to do and go. Its Extreme Smithing Table stays.
const AVARITIA_TABLES = ['compressed', 'double_compressed', 'sculk', 'nether', 'end', 'extreme'].map(n => `avaritia:${n}_crafting_table`)

ServerEvents.recipes(event => {
  let move = (r, json) => event.custom(json).id('kubejs:avaritia_to_ec/' + String(r.getId()).replace(':', '/'))
  let isTable = i => AVARITIA_TABLES.indexOf(String(i)) >= 0

  event.forEachRecipe({ type: 'avaritia:shaped_table' }, r => {
    let j = JSON.parse(String(r.json))
    if (isTable(j.result.item)) return
    Object.keys(j.key).forEach(k => { if (isTable(j.key[k].item)) j.key[k] = { item: 'extendedcrafting:ultimate_table' } })
    move(r, { type: 'extendedcrafting:shaped_table', tier: j.tier || 4, pattern: j.pattern, key: j.key, result: j.result })
  })

  event.forEachRecipe({ type: 'avaritia:shapeless_table' }, r => {
    let j = JSON.parse(String(r.json))
    move(r, { type: 'extendedcrafting:shapeless_table', tier: j.tier || 4, ingredients: j.ingredients, result: j.result })
  })

  // This recipe has no result field; its output is always the catalyst. The second version only adds an Eternal Singularity.
  event.forEachRecipe({ id: 'avaritia:infinity_catalyst' }, r => {
    let j = JSON.parse(String(r.json))
    move(r, { type: 'extendedcrafting:shapeless_table', tier: 4, ingredients: j.ingredients, result: { item: 'avaritia:infinity_catalyst' } })
  })

  // This one keeps the catalyst, which an EC table cannot do; a GregTech machine can. Ancient debris has enough other recipes.
  event.recipes.gtceu.assembler('kubejs:avaritia/upgrade_smithing_template').notConsumable('avaritia:infinity_catalyst')
    .itemInputs('avaritia:upgrade_smithing_template', '4x avaritia:crystal_matrix', '20x avaritia:crystal_matrix_ingot', '12x avaritia:neutron_ingot')
    .itemOutputs('2x avaritia:upgrade_smithing_template').duration(400).EUt(30720)

  ;['shaped_table', 'shapeless_table', 'infinity_catalyst', 'no_consume_catalyst_shaped'].forEach(t => event.remove({ type: 'avaritia:' + t }))
  AVARITIA_TABLES.forEach(t => { event.remove({ output: t }); event.remove({ input: t }) })
})

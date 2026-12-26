// Copy every Avaritia Extreme Crafting Table recipe to the Extended Crafting tables, which
// can be automated (Auto Crafting Tables). Avaritia tiers and EC tiers use the same grid
// sizes: 1 = 3x3, 2 = 5x5, 3 = 7x7, 4 = 9x9. The Avaritia recipes stay as they are.
// Not copied: avaritia:no_consume_catalyst_shaped (EC cannot keep the catalyst) and
// avaritia:extreme_smithing (a smithing recipe, not a grid).
ServerEvents.recipes(event => {
  let copy = (r, json) => {
    let id = String(r.getId()).replace(':', '/')
    event.custom(json).id('kubejs:avaritia_to_ec/' + id)
  }

  event.forEachRecipe({ type: 'avaritia:shaped_table' }, r => {
    let j = JSON.parse(String(r.json))
    if (String(j.result.item).startsWith('kubejs:')) return // silly_recipes.js adds those itself
    copy(r, { type: 'extendedcrafting:shaped_table', tier: j.tier || 4, pattern: j.pattern, key: j.key, result: j.result })
  })

  event.forEachRecipe({ type: 'avaritia:shapeless_table' }, r => {
    let j = JSON.parse(String(r.json))
    copy(r, { type: 'extendedcrafting:shapeless_table', tier: j.tier || 4, ingredients: j.ingredients, result: j.result })
  })

  // The Infinity Catalyst recipe has no result field; its output is always the catalyst.
  event.forEachRecipe({ type: 'avaritia:infinity_catalyst' }, r => {
    let j = JSON.parse(String(r.json))
    copy(r, { type: 'extendedcrafting:shapeless_table', tier: 4, ingredients: j.ingredients, result: { item: 'avaritia:infinity_catalyst' } })
  })
})

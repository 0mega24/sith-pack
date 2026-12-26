// priority: -1000
// Recipe dump for cost analysis. Runs only while kubejs/config/dump_recipes.json exists.
// Writes kubejs/exported/recipe_dump.json: every recipe JSON as text (after KubeJS edits) and
// the items of every item tag those recipes use. Text and a regex avoid Rhino's Gson iterators.
ServerEvents.recipes(event => {
  if (JsonIO.read('kubejs/config/dump_recipes.json') == null) return
  let recipes = []
  let tags = {}
  let tagRe = /"tag"\s*:\s*"([^"]+)"/g
  event.forEachRecipe({}, r => {
    let text = String(r.json)
    let m
    while ((m = tagRe.exec(text)) != null) {
      if (m[1] in tags || !/^[a-z0-9_.-]+:[a-z0-9_./-]+$/.test(m[1])) continue
      var ids = []
      Ingredient.of('#' + m[1]).itemIds.forEach(id => ids.push(String(id)))
      tags[m[1]] = ids
    }
    recipes.push({ id: String(r.getId()), type: String(r.getType()), json: text })
  })
  JsonIO.write('kubejs/exported/recipe_dump.json', { recipes: recipes, tags: tags })
  console.info(`recipe dump: ${recipes.length} recipes, ${Object.keys(tags).length} tags`)
})

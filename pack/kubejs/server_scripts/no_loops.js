// Recipes of other mods that take an item apart for more than our own cheap ways to make it cost.
// recipes/balance.py finds these loops.
ServerEvents.recipes(event => {
  event.remove({ id: 'cyclic:crusher/tnt' }) // 5 gunpowder for one TNT; the blast recipe makes three TNT from one gunpowder
  event.remove({ id: 'bloodmagic:arc/reversion/netherite_ingot' }) // 4 scrap and 4 gold; ingots from 3 or 2 scrap exist
})

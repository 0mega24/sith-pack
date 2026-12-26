// Recipes of other mods that take an item apart for more than our own cheap ways to make it cost.
// recipes/balance.py finds these loops.
ServerEvents.recipes(event => {
  event.remove({ id: 'cyclic:crusher/tnt' }) // 5 gunpowder for one TNT; the blast recipe makes three TNT from one gunpowder
  event.remove({ id: 'bloodmagic:arc/reversion/netherite_ingot' }) // 4 scrap and 4 gold; ingots from 3 or 2 scrap exist
  event.remove({ id: 'cyclic:crusher/powered_rail' }) // more metal than the rails cost
  event.remove({ id: 'cyclic:crusher/activator_rail' })
  event.remove({ id: 'cyclic:crusher/rail' })
  event.remove({ id: 'bloodmagic:alchemytable/gold_ore_from_gilded' }) // three gold for the one in the gilded blackstone
  event.remove({ id: 'mekanism:sawing/torch' }) // coal from torches, and torches from coke
  event.remove({ id: 'cyclic:crusher/packed_ice' }) // nine ice for a block that costs four and a half
  event.remove({ id: 'cyclic:crusher/blue_ice' })
  event.remove({ id: 'mekanism:compat/ae2/sky_stone_dust_to_sky_stone' }) // eight dust from one block, and a block from each
})

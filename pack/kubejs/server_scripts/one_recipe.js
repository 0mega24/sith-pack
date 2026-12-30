// The same item from the same parts in two places: the second recipe goes.
ServerEvents.recipes(event => {
  // three mods smelt the same dust: GregTech keeps it
  ;['copper', 'iron', 'gold'].forEach(m => {
    event.remove({ id: 'bloodmagic:smelting/ingot_' + m })
    event.remove({ id: 'bloodmagic:smelting/blasting_ingot_' + m })
    event.remove({ id: 'mekanism:processing/' + m + '/ingot/from_dust_smelting' })
  })
  event.remove({ id: 'mekanism:processing/netherite/ingot_from_dust_smelting' })
  // Quark smelts blocks of raw metal
  ;['copper', 'iron', 'gold'].forEach(m => ['', '_2'].forEach(n => event.remove({ id: 'fortune_on_netherite_forge:craft_' + m + '_block' + n })))
  ;['oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry'].forEach(w => event.remove({ id: 'gtceu:shapeless/' + w + '_chest_boat' }))
  event.remove({ id: 'gtceu:shapeless/bamboo_chest_raft' })
  ;['cyclic:crafting/quartz', 'cyclic:flint_block_rev', 'cyclic:eye_teleport_rev', 'cyclic:eye_redstone_rev', 'mekanism:charcoal', 'terralith:dispenser_alt',
    'productivebees:botanicadds/terrasteel_bee', 'productivebees:mythicbotany/terrasteel_bee', 'productivebees:mythicbotany/gaiasteel_bee'].forEach(id => event.remove({ id: id }))
  // GregTech and Cyclic have a block of flint already
  event.remove({ id: 'supplementaries:flint_block' })
  // flint above a stick is the knife of GregTech, so the one of Farmer's Delight lies across
  event.remove({ id: 'farmersdelight:flint_knife' })
  event.shaped('farmersdelight:flint_knife', [' F', 'S '], { F: 'minecraft:flint', S: 'minecraft:stick' }).id('farmersdelight:flint_knife')
})

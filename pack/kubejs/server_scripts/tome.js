// The Akashic Tome is crafted with every guide book inside. A plain book fills an older one, its own books stay.
ServerEvents.recipes(event => {
  const books = {}
  const add = (mod, id, tag) => {
    // the tome looks a book up by the mod that made the item, all others carry their name along
    const own = id.split(':')[0] == mod || id == 'patchouli:guide_book'
    if (!own) tag = Object.assign({ 'akashictome:definedMod': mod }, tag)
    books[mod] = tag ? { id: id, Count: NBT.b(1), tag: tag } : { id: id, Count: NBT.b(1) }
  }
  ;['ae2:guide', 'aeallpattern:guide', 'botania:lexicon', 'ars_nouveau:worn_notebook', 'rftoolsbase:manual', 'powah:book',
    'draconicevolution:info_tablet', 'evilcraft:origins_of_darkness', 'ftbquests:book'].forEach(id => add(id.split(':')[0], id))
  ;['sithcraft:guide', 'logisticsnetworks:guide', 'ae_monitornet:guide'].forEach(g => add(g.split(':')[0], 'guideme:guide', { guideId: g }))
  ;['advancedperipherals:manual', 'apotheosis:apoth_chronicle', 'bloodmagic:guide', 'buildinggadgets2:buildinggadgets2book',
    'cyclic:guide_book', 'extendedcrafting:guide', 'industrialforegoing:industrial_foregoing', 'justdirethings:justdirethingsbook',
    'laserio:laseriobook', 'modularbees:modular_guide', 'mysticalagriculture:guide', 'packagedauto:guide', 'productivebees:guide']
    .forEach(b => add(b.split(':')[0], 'patchouli:guide_book', { 'patchouli:book': b }))
  const tome = Item.of('akashictome:tome', { 'akashictome:data': books })

  event.replaceOutput({ output: 'akashictome:tome' }, 'akashictome:tome', tome)
  event.shapeless(tome, ['minecraft:book', 'waystones:warp_dust']).id('kubejs:cross/tome_1')
  event.shapeless(tome, ['akashictome:tome', 'minecraft:book']).modifyResult((grid, result) => {
    const old = grid.find('akashictome:tome').nbt
    if (old && old.contains('akashictome:data')) result.nbt.getCompound('akashictome:data').merge(old.getCompound('akashictome:data'))
    return result
  }).id('kubejs:tome_fill')
})

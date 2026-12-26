// Extended Crafting 6 ships no recipe that makes The Ultimate Ingot, only ingot <-> nugget/block.
// Without this, the endgame quest and the Trophy of Wasted Time (silly goals) cannot be made.
ServerEvents.recipes(event => {
  event.custom({
    type: 'extendedcrafting:shaped_table',
    tier: 4,
    pattern: [
      'CCCCCCCCC',
      'CEEEEEEEC',
      'CEEEEEEEC',
      'CEEEEEEEC',
      'CEEEUEEEC',
      'CEEEEEEEC',
      'CEEEEEEEC',
      'CEEEEEEEC',
      'CCCCCCCCC'
    ],
    key: {
      C: { item: 'extendedcrafting:crystaltine_ingot' },
      E: { item: 'extendedcrafting:enhanced_ender_ingot' },
      U: { item: 'extendedcrafting:ultimate_singularity' }
    },
    result: { item: 'extendedcrafting:the_ultimate_ingot', count: 9 }
  }).id('kubejs:the_ultimate_ingot')
})

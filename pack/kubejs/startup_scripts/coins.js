// Quest coins. Quests pay them (config/ftbquests, from sith-prism/quests.py); the shop takes them.
// Textures: kubejs/assets/kubejs/textures/item/<name>.png. Recipes: server_scripts/coins.js.
// One literal create() for each item: sith-prism/items.py reads these names.
StartupEvents.registry('item', event => {
  event.create('bronze_coin').displayName('Bronze Coin')
  event.create('silver_coin').displayName('Silver Coin').rarity('uncommon')
  event.create('gold_coin').displayName('Gold Coin').rarity('rare')
})

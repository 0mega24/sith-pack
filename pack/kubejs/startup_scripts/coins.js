// Quest coins: quests and bounties pay them, the shop takes them. Models: art/models.py.
StartupEvents.registry('item', event => {
  event.create('bronze_coin').displayName('Bronze Coin')
  event.create('silver_coin').displayName('Silver Coin').rarity('uncommon')
  event.create('gold_coin').displayName('Gold Coin').rarity('uncommon')
  event.create('platinum_coin').displayName('Platinum Coin').rarity('rare')
  event.create('kyber_coin').displayName('Kyber Coin').rarity('epic')
  event.create('infinity_coin').displayName('Infinity Coin').rarity('epic').glow(true)
})

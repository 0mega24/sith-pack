// Remove AE2 facades and enchanted books above the Apotheosis cap from creative tabs.
// JEI, REI and EMI all build their item lists from creative tabs, so this hides them in all three.

// Apotheosis max levels, generated from the I:"Max Level" values in
// config/apotheosis/enchantments.cfg. Books above these come from other mods (level 64 spam).
// Enchants not listed here are never hidden. Regenerate when that config changes.
const APOTH_MAX = {"apotheosis:bane_of_illagers":10,"apotheosis:berserkers_fury":3,"apotheosis:capturing":7,"apotheosis:chainsaw":1,"apotheosis:chromatic":1,"apotheosis:crescendo":5,"apotheosis:earths_boon":5,"apotheosis:endless_quiver":1,"apotheosis:exploitation":1,"apotheosis:growth_serum":1,"apotheosis:icy_thorns":5,"apotheosis:infusion":1,"apotheosis:knowledge":3,"apotheosis:life_mending":3,"apotheosis:miners_fervor":5,"apotheosis:natures_blessing":7,"apotheosis:obliteration":1,"apotheosis:rebounding":5,"apotheosis:reflective":7,"apotheosis:scavenger":3,"apotheosis:shield_bash":7,"apotheosis:spearfishing":7,"apotheosis:splitting":1,"apotheosis:stable_footing":1,"apotheosis:tempting":1,"ars_elemental:mirror_shield":5,"ars_elemental:soulbound":1,"ars_nouveau:mana_boost":7,"ars_nouveau:mana_regen":7,"ars_nouveau:reactive":8,"cyclic:auto_smelt":1,"cyclic:beekeeper":6,"cyclic:beheading":7,"cyclic:curse":1,"cyclic:disarm":7,"cyclic:ender":7,"cyclic:excavate":9,"cyclic:experience_boost":7,"cyclic:growth":7,"cyclic:laststand":6,"cyclic:launch":7,"cyclic:life_leech":6,"cyclic:magnet":7,"cyclic:multishot":1,"cyclic:quickshot":7,"cyclic:reach":9,"cyclic:steady":1,"cyclic:step":1,"cyclic:traveler":1,"cyclic:venom":6,"draconicevolution:reaper_enchantment":9,"evilcraft:breaking":8,"evilcraft:life_stealing":6,"evilcraft:poison_tip":7,"evilcraft:unusing":1,"evilcraft:vengeance":8,"holy_enchantments:divine_damage":9,"holy_enchantments:divine_protection":8,"minecraft:aqua_affinity":1,"minecraft:bane_of_arthropods":10,"minecraft:binding_curse":1,"minecraft:blast_protection":9,"minecraft:channeling":1,"minecraft:depth_strider":7,"minecraft:efficiency":9,"minecraft:feather_falling":11,"minecraft:fire_aspect":5,"minecraft:fire_protection":9,"minecraft:flame":1,"minecraft:fortune":8,"minecraft:frost_walker":7,"minecraft:impaling":10,"minecraft:infinity":1,"minecraft:knockback":5,"minecraft:looting":8,"minecraft:loyalty":9,"minecraft:luck_of_the_sea":8,"minecraft:lure":8,"minecraft:mending":1,"minecraft:multishot":1,"minecraft:piercing":8,"minecraft:power":9,"minecraft:projectile_protection":11,"minecraft:protection":8,"minecraft:punch":5,"minecraft:quick_charge":5,"minecraft:respiration":7,"minecraft:riptide":9,"minecraft:sharpness":9,"minecraft:silk_touch":1,"minecraft:smite":10,"minecraft:soul_speed":7,"minecraft:sweeping":8,"minecraft:swift_sneak":5,"minecraft:thorns":5,"minecraft:unbreaking":8,"minecraft:vanishing_curse":1,"miniutilities:experience_harvester":20,"miniutilities:molten_head":1,"miniutilities:shotgun":19,"more_bows_and_arrows:anti_gravity":1,"more_bows_and_arrows:bonus_shot":7,"more_bows_and_arrows:defensive_shot":7,"more_bows_and_arrows:fluid_movement":7,"more_bows_and_arrows:monster_hunter":1,"more_bows_and_arrows:quick_pull":1,"more_bows_and_arrows:tempo_thief":1,"mysticalagriculture:mystical_enlightenment":9,"mysticalagriculture:soul_siphoner":9,"mythicbotany:hammer_mobility":9}

const overCapBook = Ingredient.custom(stack => {
  if (stack.id != 'minecraft:enchanted_book' || !stack.nbt) return false
  let list = stack.nbt.getList('StoredEnchantments', 10)
  for (let i = 0; i < list.size(); i++) {
    let e = list.getCompound(i)
    let max = APOTH_MAX[e.getString('id')]
    if (max && e.getInt('lvl') > max) return true
  }
  return false
})

for (const tab of ['minecraft:ingredients', 'apotheosis:ench']) {
  StartupEvents.modifyCreativeTab(tab, event => event.remove(overCapBook))
}
StartupEvents.modifyCreativeTab('ae2:facades', event => event.remove('ae2:facade'))

// Their recipes are on the Extended Crafting tables (server_scripts/avaritia_tables.js).
StartupEvents.modifyCreativeTab('avaritia:avaritia_group', event => ['compressed', 'double_compressed', 'sculk', 'nether', 'end', 'extreme'].forEach(n => event.remove(`avaritia:${n}_crafting_table`)))

// It has no recipe here: GregTech and Cyclic make the same block.
StartupEvents.modifyCreativeTab('supplementaries:supplementaries', event => event.remove('supplementaries:flint_block'))

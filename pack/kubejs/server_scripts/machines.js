// What the big machines do and what their blocks cost
// machine, name, tier, EU a tick (below zero: it gives), seconds, inputs, outputs, what runs through mana and source hatches, circuit number
const WORK = [
  ["storm", "energized", 1, 120, 5, [], ["4x minecraft:iron_ingot", "4x minecraft:gold_ingot"], [], ["8x powah:steel_energized"], [], {}, 0],
  ["storm", "charged", 1, 30, 2, [], ["8x ae2:certus_quartz_crystal"], [], ["8x ae2:charged_certus_quartz_crystal"], [], {}, 1],
  ["storm", "blazing", 1, 120, 5, [], ["4x minecraft:blaze_rod"], [], ["5x powah:crystal_blazing"], [], {}, 0],
  ["storm", "dry_ice", 1, 120, 5, [], ["6x minecraft:blue_ice"], [], ["4x powah:dry_ice"], [], {}, 0],
  ["storm", "infused", 1, 120, 4, [], ["8x minecraft:iron_ingot", "8x minecraft:redstone"], [], ["8x mekanism:alloy_infused"], [], {}, 0],
  ["storm", "magnetic_iron", 1, 120, 4, [], ["8x gtceu:iron_rod"], [], ["8x gtceu:magnetic_iron_rod"], [], {}, 0],
  ["storm", "flux", 1, 120, 5, [], ["16x minecraft:redstone", "minecraft:obsidian"], [], ["16x fluxnetworks:flux_dust"], [], {}, 0],
  ["storm", "ender", 1, 120, 5, [], ["4x ae2omnicells:ender_ingot"], [], ["4x ae2omnicells:charged_ender_ingot"], [], {}, 0],
  ["storm", "air", 1, 120, 5, [], ["4x ars_nouveau:source_gem", "4x minecraft:feather", "4x minecraft:amethyst_shard"], [], ["6x ars_nouveau:air_essence"], [], {}, 0],
  ["storm", "mana", 1, 120, 10, [], ["4x powah:crystal_blazing", "4x minecraft:lapis_lazuli"], [], [], [], {"mana_out": 60000}, 0],
  ["storm", "source", 1, 120, 10, [], ["8x minecraft:amethyst_shard", "8x minecraft:redstone"], [], [], [], {"source_out": 6000}, 0],
  ["storm", "magnetic_steel", 2, 480, 4, [], ["8x gtceu:steel_rod"], [], ["8x gtceu:magnetic_steel_rod"], [], {}, 0],
  ["storm", "logic", 2, 480, 6, [], ["8x minecraft:gold_ingot", "8x ae2:silicon", "8x minecraft:redstone"], [], ["8x ae2:logic_processor"], [], {}, 0],
  ["storm", "calculation", 2, 480, 6, [], ["8x ae2:certus_quartz_crystal", "8x ae2:silicon", "8x minecraft:redstone"], [], ["8x ae2:calculation_processor"], [], {}, 0],
  ["storm", "engineering", 2, 480, 6, [], ["7x minecraft:diamond", "8x ae2:silicon", "8x minecraft:redstone"], [], ["8x ae2:engineering_processor"], [], {}, 0],
  ["storm", "reinforced", 2, 480, 6, [], ["8x mekanism:alloy_infused", "12x mekanism:dust_diamond"], [], ["8x mekanism:alloy_reinforced"], [], {}, 0],
  ["storm", "charged_redstone", 2, 480, 5, [], ["8x appflux:redstone_crystal"], [], ["8x appflux:charged_redstone"], [], {}, 0],
  ["storm", "energized_crystal", 2, 480, 6, [], ["8x ae2:charged_certus_quartz_crystal", "2x powah:steel_energized"], [], ["10x neoecoae:energized_crystal"], [], {}, 0],
  ["storm", "energized_fluix", 2, 480, 6, [], ["8x ae2:fluix_crystal", "4x neoecoae:energized_crystal"], [], ["10x neoecoae:energized_fluix_crystal"], [], {}, 0],
  ["storm", "niotic", 3, 480, 8, [], ["4x minecraft:diamond", "2x minecraft:redstone"], [], ["4x powah:crystal_niotic"], [], {}, 2],
  ["storm", "atomic", 3, 1920, 8, [], ["8x mekanism:alloy_reinforced", "24x mekanism:dust_refined_obsidian"], [], ["8x mekanism:alloy_atomic"], [], {}, 0],
  ["storm", "sky_steel", 3, 1920, 10, [], ["4x ae2:charged_certus_quartz_crystal", "4x minecraft:iron_ingot", "4x ae2:sky_stone_block"], ["1000 minecraft:lava"], ["5x megacells:sky_steel_ingot"], [], {}, 0],
  ["storm", "uraninite", 3, 1920, 8, [], ["4x mekanism:ingot_uranium", "2x powah:crystal_blazing"], [], ["6x powah:uraninite"], [], {}, 0],
  ["storm", "energy_processor", 3, 1920, 10, [], ["8x appflux:charged_redstone", "8x ae2:silicon", "8x minecraft:redstone"], [], ["8x appflux:energy_processor"], [], {}, 0],
  ["storm", "omni_processor", 3, 1920, 10, [], ["8x ae2omnicells:charged_ender_ingot", "8x ae2:silicon", "8x minecraft:redstone"], [], ["8x ae2omnicells:omni_link_processor"], [], {}, 0],
  ["storm", "spirited", 4, 1920, 8, [], ["4x minecraft:emerald", "2x powah:crystal_blazing"], [], ["4x powah:crystal_spirited"], [], {}, 0],
  ["storm", "magnetic_neodymium", 5, 7680, 6, [], ["4x gtceu:neodymium_rod"], [], ["4x gtceu:magnetic_neodymium_rod"], [], {}, 0],
  ["storm", "nitro", 5, 7680, 20, [], ["minecraft:nether_star", "2x minecraft:redstone_block", "9x powah:crystal_blazing"], [], ["18x powah:crystal_nitro"], [], {}, 0],
  ["storm", "accumulation", 5, 7680, 10, [], ["4x megacells:sky_steel_ingot", "4x ae2:silicon", "4x ae2:fluix_dust"], [], ["4x megacells:accumulation_processor"], [], {}, 0],
  ["storm", "complex_processor", 5, 7680, 10, [], ["4x minecraft:netherite_scrap", "4x ae2:silicon", "4x minecraft:redstone"], [], ["4x ae2omnicells:complex_link_processor"], [], {}, 0],
  ["storm", "magnetic_samarium", 7, 122880, 6, [], ["4x gtceu:samarium_rod"], [], ["4x gtceu:magnetic_samarium_rod"], [], {}, 0],
  ["horizon", "matter", 1, 480, 5, [], ["64x minecraft:cobblestone"], [], ["ae2:matter_ball"], [], {}, 0],
  ["horizon", "sky_stone", 1, 480, 10, [], ["16x minecraft:obsidian", "ae2:matter_ball"], [], ["16x ae2:sky_stone_block"], [], {}, 0],
  ["horizon", "netherite", 1, 480, 10, [], ["6x minecraft:netherite_scrap", "6x minecraft:gold_ingot"], [], ["2x minecraft:netherite_ingot"], [], {}, 0],
  ["horizon", "dense_steel", 1, 480, 10, [], ["8x gtceu:steel_plate"], [], ["gtceu:dense_steel_plate"], [], {}, 0],
  ["horizon", "refined_obsidian", 1, 480, 8, [], ["8x mekanism:dust_refined_obsidian", "6x mekanism:ingot_osmium"], [], ["8x mekanism:ingot_refined_obsidian"], [], {}, 0],
  ["horizon", "refined_glowstone", 1, 480, 8, [], ["8x minecraft:glowstone_dust", "6x mekanism:ingot_osmium"], [], ["8x mekanism:ingot_refined_glowstone"], [], {}, 0],
  ["horizon", "plastic", 1, 480, 8, [], ["8x mekanism:hdpe_pellet"], [], ["3x mekanism:hdpe_sheet"], [], {}, 0],
  ["horizon", "dark_quartz", 1, 480, 5, [], ["8x minecraft:quartz", "minecraft:charcoal"], [], ["8x botania:quartz_dark"], [], {}, 0],
  ["horizon", "redstone", 1, 480, 5, [], ["160x minecraft:redstone"], [], ["sithcompanion:redstone_1"], [], {}, 0],
  ["horizon", "lapis", 1, 480, 5, [], ["160x minecraft:lapis_lazuli"], [], ["sithcompanion:lapis_lazuli_1"], [], {}, 0],
  ["horizon", "coal", 1, 480, 5, [], ["160x minecraft:coal"], [], ["sithcompanion:coal_1"], [], {}, 0],
  ["horizon", "glowstone", 1, 480, 5, [], ["160x minecraft:glowstone_dust"], [], ["sithcompanion:glowstone_dust_1"], [], {}, 1],
  ["horizon", "bloodstone", 1, 480, 10, [], ["16x minecraft:stone", "bloodmagic:weakbloodshard"], [], ["32x bloodmagic:largebloodstonebrick"], [], {}, 0],
  ["horizon", "crying", 1, 480, 10, [], ["8x minecraft:obsidian", "minecraft:ghast_tear"], [], ["8x minecraft:crying_obsidian"], [], {}, 0],
  ["horizon", "diamond", 2, 480, 20, [], ["64x minecraft:coal_block"], [], ["2x minecraft:diamond_block"], [], {}, 2],
  ["horizon", "dark_gem", 2, 480, 15, [], ["16x minecraft:coal_block", "2x bloodmagic:blankslate"], [], ["6x evilcraft:dark_gem"], [], {}, 0],
  ["horizon", "heart", 2, 1920, 20, [], ["8x minecraft:nautilus_shell", "8x minecraft:prismarine_crystals"], [], ["minecraft:heart_of_the_sea"], [], {}, 0],
  ["horizon", "refined_netherite", 2, 1920, 15, [], ["2x mekanism:ingot_refined_obsidian", "4x minecraft:ancient_debris"], [], ["4x minecraft:netherite_ingot"], [], {}, 0],
  ["horizon", "cell_64k", 2, 1920, 10, [], ["2x ae2:cell_component_16k", "4x ae2:engineering_processor", "2x powah:crystal_niotic"], [], ["ae2:cell_component_64k"], [], {}, 0],
  ["horizon", "singularity", 3, 1920, 10, [], ["256x ae2:matter_ball"], [], ["ae2:singularity"], [], {}, 3],
  ["horizon", "draconium", 3, 1920, 15, [], ["64x minecraft:end_stone", "2x ae2:matter_ball", "4x minecraft:dragon_breath"], [], ["5x draconicevolution:draconium_dust"], [], {}, 0],
  ["horizon", "echo", 3, 1920, 20, [], ["64x minecraft:sculk", "16x minecraft:amethyst_shard", "2x ae2:matter_ball"], [], ["minecraft:echo_shard"], [], {}, 0],
  ["horizon", "cell_256k", 3, 1920, 10, [], ["2x ae2:cell_component_64k", "8x ae2:engineering_processor", "ae2:singularity"], [], ["ae2:cell_component_256k"], [], {}, 0],
  ["horizon", "entangled", 4, 7680, 10, [], ["4x ae2:singularity", "4x ae2:ender_dust"], [], ["8x ae2:quantum_entangled_singularity"], [], {}, 0],
  ["horizon", "dense_tungstensteel", 4, 7680, 10, [], ["8x gtceu:tungsten_steel_plate"], [], ["gtceu:dense_tungsten_steel_plate"], [], {}, 0],
  ["horizon", "cell_1m", 5, 30720, 15, [], ["2x ae2:cell_component_256k", "4x megacells:accumulation_processor", "2x ae2:singularity"], [], ["megacells:cell_component_1m"], [], {}, 0],
  ["horizon", "star", 5, 7680, 30, [], ["2x minecraft:wither_skeleton_skull", "4x minecraft:soul_sand", "2x ae2:singularity"], [], ["minecraft:nether_star"], [], {}, 0],
  ["horizon", "cell_4m", 6, 30720, 15, [], ["2x megacells:cell_component_1m", "8x megacells:accumulation_processor", "4x ae2:singularity"], [], ["megacells:cell_component_4m"], [], {}, 0],
  ["horizon", "neutron", 7, 122880, 30, [], ["6x gtceu:dense_steel_plate", "4x ae2:singularity", "minecraft:nether_star"], [], ["4x avaritia:neutron_pile"], [], {}, 0],
  ["horizon", "gravi_star", 8, 491520, 24, [], ["gtceu:quantum_star", "2x gtceu:neutronium_ingot"], [], ["gtceu:gravi_star"], [], {}, 0],
  ["core", "glowstone", 1, -128, 20, [], ["8x minecraft:glowstone"], [], [], [], {}, 0],
  ["core", "blazing", 1, -256, 20, [], ["4x powah:crystal_blazing"], [], [], [], {}, 0],
  ["core", "coal", 1, -256, 40, [], ["sithcompanion:coal_1"], [], [], [], {}, 0],
  ["core", "lava", 1, -128, 20, [], [], ["8000 minecraft:lava"], ["6x minecraft:obsidian"], [], {}, 0],
  ["core", "blood", 1, -256, 20, [], [], ["5000 bloodmagic:life_essence_fluid"], [], [], {}, 0],
  ["core", "mana", 1, -256, 20, [], [], [], [], [], {"mana": 100000}, 1],
  ["core", "source", 1, -256, 20, [], [], [], [], [], {"source": 5000}, 2],
  ["core", "flux", 1, -256, 20, [], ["16x fluxnetworks:flux_dust"], [], [], [], {}, 0],
  ["core", "inferium", 1, -256, 20, [], ["32x mysticalagriculture:inferium_essence"], [], [], [], {}, 0],
  ["core", "rose", 1, -128, 20, [], ["4x minecraft:wither_rose"], [], ["2x minecraft:coal_block"], [], {}, 0],
  ["core", "niotic", 2, -512, 30, [], ["2x powah:crystal_niotic"], [], [], [], {}, 0],
  ["core", "ender", 2, -512, 20, [], ["8x minecraft:ender_pearl"], [], [], [], {}, 0],
  ["core", "uraninite", 2, -1024, 30, [], ["4x powah:uraninite"], [], [], [], {}, 0],
  ["core", "yellowcake", 2, -1024, 30, [], ["4x mekanism:yellow_cake_uranium"], [], [], [], {}, 0],
  ["core", "will", 2, -512, 30, [], ["2x bloodmagic:defaultcrystal"], [], [], [], {}, 0],
  ["core", "iron", 2, -512, 40, [], ["8x gtceu:silicon_dust", "8x gtceu:magnesium_dust"], [], ["12x minecraft:iron_ingot"], [], {}, 0],
  ["core", "star", 3, -2048, 60, [], ["minecraft:nether_star"], [], ["2x minecraft:netherite_scrap", "4x minecraft:raw_gold_block", "4x minecraft:raw_iron_block"], [], {}, 0],
  ["core", "spirited", 3, -1024, 30, [], ["2x powah:crystal_spirited"], [], [], [], {}, 0],
  ["core", "osmium", 3, -2048, 40, [], ["8x gtceu:silver_dust", "8x gtceu:copper_dust"], [], ["10x mekanism:ingot_osmium"], [], {}, 0],
  ["core", "breath", 3, -1024, 30, [], ["4x minecraft:dragon_breath"], [], [], [], {}, 0],
  ["core", "oxygen", 3, -2048, 40, [], ["8x gtceu:carbon_dust"], ["1000 gtceu:helium"], [], ["8000 gtceu:oxygen"], {}, 0],
  ["core", "dark_gem", 3, -1024, 30, [], ["4x evilcraft:dark_power_gem"], [], [], [], {}, 0],
  ["core", "nitro", 4, -2048, 40, [], ["powah:crystal_nitro"], [], [], [], {}, 0],
  ["core", "supremium", 4, -4096, 30, [], ["4x mysticalagriculture:supremium_essence"], [], [], [], {}, 0],
  ["core", "deuterium", 5, -8192, 40, [], [], ["1000 gtceu:deuterium", "1000 gtceu:tritium"], [], ["1000 gtceu:helium"], {}, 0],
  ["core", "gaia", 5, -8192, 60, [], ["botania:life_essence"], [], [], [], {"mana_out": 500000}, 0],
  ["core", "netherite", 5, -2048, 120, [], ["16x minecraft:netherite_scrap", "64x minecraft:glowstone_dust"], [], ["5x minecraft:netherite_ingot"], [], {}, 0],
  ["core", "singularity", 6, -32768, 60, [], ["ae2:singularity"], [], [], [], {}, 0],
  ["core", "naquadah", 6, -32768, 30, [], ["2x gtceu:naquadah_ingot"], [], ["2x gtceu:lead_ingot"], [], {}, 0],
  ["core", "antimatter", 7, -131072, 60, [], ["mekanism:pellet_antimatter"], [], [], [], {}, 0],
  ["core", "neutronium", 7, -131072, 60, [], ["avaritia:neutron_ingot"], [], [], [], {}, 0],
  ["core", "chaos", 8, -524288, 120, [], ["draconicevolution:small_chaos_frag"], [], ["8x draconicevolution:draconium_dust"], [], {}, 0],
  ["drill", "iron", 1, 120, 20, ["minecraft:raw_iron"], [], ["1000 gtceu:drilling_fluid"], ["24x minecraft:raw_iron", "8x gtceu:raw_nickel", "2x mekanism:raw_tin"], [], {}, 0],
  ["drill", "copper", 1, 120, 20, ["minecraft:raw_copper"], [], ["1000 gtceu:drilling_fluid"], ["24x minecraft:raw_copper", "8x gtceu:raw_malachite", "2x minecraft:raw_gold"], [], {}, 0],
  ["drill", "coal", 1, 120, 20, ["minecraft:coal"], [], ["1000 gtceu:drilling_fluid"], ["32x minecraft:coal", "8x gtceu:raw_graphite", "minecraft:diamond"], [], {}, 0],
  ["drill", "tin", 1, 120, 20, ["mekanism:raw_tin"], [], ["1000 gtceu:drilling_fluid"], ["24x mekanism:raw_tin", "8x gtceu:raw_cassiterite", "2x mekanism:raw_osmium"], [], {}, 0],
  ["drill", "redstone", 1, 120, 20, ["minecraft:redstone"], [], ["1000 gtceu:drilling_fluid"], ["32x minecraft:redstone", "8x gtceu:raw_ruby", "4x gtceu:raw_cinnabar"], [], {}, 0],
  ["drill", "lapis", 1, 120, 20, ["minecraft:lapis_lazuli"], [], ["1000 gtceu:drilling_fluid"], ["32x minecraft:lapis_lazuli", "8x gtceu:raw_sodalite", "4x gtceu:raw_lazurite"], [], {}, 0],
  ["drill", "certus", 1, 120, 20, ["ae2:certus_quartz_crystal"], [], ["1000 gtceu:drilling_fluid"], ["16x ae2:certus_quartz_crystal", "8x ae2:sky_stone_block", "4x minecraft:quartz"], [], {}, 0],
  ["drill", "amethyst", 1, 120, 20, ["minecraft:amethyst_shard"], [], ["1000 gtceu:drilling_fluid"], ["16x minecraft:amethyst_shard", "4x ars_nouveau:source_gem", "16x minecraft:calcite"], [], {}, 0],
  ["drill", "inferium", 1, 120, 20, ["mysticalagriculture:inferium_essence"], [], ["1000 gtceu:drilling_fluid"], ["24x mysticalagriculture:inferium_essence", "6x mysticalagriculture:prosperity_shard", "8x minecraft:cobbled_deepslate"], [], {}, 0],
  ["drill", "salt", 1, 120, 20, ["gtceu:raw_salt"], [], ["1000 gtceu:drilling_fluid"], ["24x gtceu:raw_salt", "12x gtceu:raw_rock_salt", "4x gtceu:raw_lepidolite"], [], {}, 0],
  ["drill", "gold", 2, 480, 20, ["minecraft:raw_gold"], [], ["1000 gtceu:drilling_fluid"], ["16x minecraft:raw_gold", "8x gtceu:raw_magnetite", "4x minecraft:raw_copper"], [], {}, 0],
  ["drill", "lead", 2, 480, 20, ["mekanism:raw_lead"], [], ["1000 gtceu:drilling_fluid"], ["16x mekanism:raw_lead", "8x gtceu:raw_galena", "6x gtceu:raw_silver"], [], {}, 0],
  ["drill", "osmium", 2, 480, 20, ["mekanism:raw_osmium"], [], ["1000 gtceu:drilling_fluid"], ["24x mekanism:raw_osmium", "8x mekanism:fluorite_gem", "4x mekanism:raw_uranium"], [], {}, 0],
  ["drill", "fluorite", 2, 480, 20, ["mekanism:fluorite_gem"], [], ["1000 gtceu:drilling_fluid"], ["16x mekanism:fluorite_gem", "8x mekanism:raw_lead", "4x gtceu:raw_barite"], [], {}, 0],
  ["drill", "quartz", 2, 480, 20, ["minecraft:quartz"], [], ["1000 gtceu:drilling_fluid"], ["32x minecraft:quartz", "8x gtceu:raw_nether_quartz", "4x minecraft:glowstone_dust"], [], {}, 0],
  ["drill", "sulfur", 2, 480, 20, ["gtceu:raw_sulfur"], [], ["1000 gtceu:drilling_fluid"], ["24x gtceu:raw_sulfur", "8x gtceu:raw_pyrite", "4x minecraft:blaze_powder"], [], {}, 0],
  ["drill", "aluminium", 2, 480, 20, ["gtceu:raw_bauxite"], [], ["1000 gtceu:drilling_fluid"], ["24x gtceu:raw_bauxite", "8x gtceu:raw_ilmenite", "4x gtceu:raw_aluminium"], [], {}, 0],
  ["drill", "diamond", 2, 480, 20, ["minecraft:diamond"], [], ["1000 gtceu:drilling_fluid"], ["4x minecraft:diamond", "12x gtceu:raw_graphite", "16x minecraft:coal"], [], {}, 0],
  ["drill", "emerald", 2, 480, 20, ["minecraft:emerald"], [], ["1000 gtceu:drilling_fluid"], ["4x minecraft:emerald", "8x gtceu:raw_beryllium", "4x gtceu:raw_thorium"], [], {}, 0],
  ["drill", "demonite", 2, 480, 20, ["bloodmagic:rawdemonite"], [], ["1000 gtceu:drilling_fluid"], ["8x bloodmagic:rawdemonite", "8x minecraft:raw_iron", "4x minecraft:netherrack"], [], {}, 0],
  ["drill", "uranium", 2, 480, 20, ["powah:uraninite_raw"], [], ["1000 gtceu:drilling_fluid"], ["12x powah:uraninite_raw", "8x mekanism:raw_uranium", "4x gtceu:raw_pitchblende"], [], {}, 0],
  ["drill", "manganese", 2, 480, 20, ["gtceu:raw_pyrolusite"], [], ["1000 gtceu:drilling_fluid"], ["24x gtceu:raw_pyrolusite", "8x gtceu:raw_tantalite", "4x gtceu:raw_grossular"], [], {}, 0],
  ["drill", "chromium", 3, 1920, 20, ["gtceu:raw_chromite"], [], ["1000 gtceu:drilling_fluid"], ["16x gtceu:raw_chromite", "8x gtceu:raw_bastnasite", "4x gtceu:raw_vanadium_magnetite"], [], {}, 0],
  ["drill", "molybdenum", 3, 1920, 20, ["gtceu:raw_molybdenite"], [], ["1000 gtceu:drilling_fluid"], ["16x gtceu:raw_molybdenite", "8x gtceu:raw_wulfenite", "4x gtceu:raw_powellite"], [], {}, 0],
  ["drill", "tungsten", 3, 1920, 20, ["gtceu:raw_scheelite"], [], ["1000 gtceu:drilling_fluid"], ["12x gtceu:raw_scheelite", "6x gtceu:raw_tungstate", "4x gtceu:raw_lithium"], [], {}, 0],
  ["drill", "rare_earth", 3, 1920, 20, ["gtceu:raw_monazite"], [], ["1000 gtceu:drilling_fluid"], ["16x gtceu:raw_monazite", "8x gtceu:raw_neodymium", "4x gtceu:raw_bastnasite"], [], {}, 0],
  ["drill", "debris", 3, 1920, 30, ["minecraft:ancient_debris"], [], ["1000 gtceu:drilling_fluid"], ["minecraft:ancient_debris", "8x minecraft:raw_gold", "16x minecraft:quartz"], [], {}, 0],
  ["drill", "draconium", 3, 1920, 30, ["draconicevolution:draconium_dust"], [], ["1000 gtceu:drilling_fluid"], ["4x draconicevolution:draconium_dust", "16x minecraft:end_stone", "2x minecraft:ender_pearl"], [], {}, 0],
  ["drill", "platinum", 4, 7680, 20, ["gtceu:raw_cooperite"], [], ["1000 gtceu:drilling_fluid"], ["12x gtceu:raw_cooperite", "6x gtceu:raw_bornite", "3x gtceu:raw_palladium"], [], {}, 0],
  ["drill", "naquadah", 4, 30720, 30, ["gtceu:raw_naquadah"], [], ["1000 gtceu:drilling_fluid"], ["8x gtceu:raw_naquadah", "4x gtceu:raw_plutonium", "2x draconicevolution:draconium_dust"], [], {}, 0],
  ["tree", "oak", 1, 0, 10, ["minecraft:oak_sapling"], [], ["1000 minecraft:water"], ["32x minecraft:oak_log", "4x minecraft:apple"], [], {}, 0],
  ["tree", "cherry", 1, 0, 10, ["minecraft:cherry_sapling"], [], ["1000 minecraft:water"], ["32x minecraft:cherry_log", "8x minecraft:pink_petals"], [], {}, 0],
  ["tree", "mangrove", 1, 0, 10, ["minecraft:mangrove_propagule"], [], ["1000 minecraft:water"], ["32x minecraft:mangrove_log", "8x minecraft:moss_block"], [], {}, 0],
  ["tree", "rubber", 1, 0, 10, ["gtceu:rubber_sapling"], [], ["1000 minecraft:water"], ["16x gtceu:rubber_log", "12x gtceu:sticky_resin"], [], {}, 0],
  ["tree", "livingwood", 1, 0, 10, [], ["16x minecraft:oak_log"], ["1000 minecraft:water"], ["16x botania:livingwood_log"], [], {"mana": 2000}, 0],
  ["tree", "wheat", 1, 0, 10, ["minecraft:wheat_seeds"], [], ["1000 minecraft:water"], ["32x minecraft:wheat", "4x minecraft:hay_block"], [], {}, 0],
  ["tree", "cane", 1, 0, 10, ["minecraft:sugar_cane"], [], ["1000 minecraft:water"], ["48x minecraft:sugar_cane"], [], {}, 0],
  ["tree", "bamboo", 1, 0, 10, ["minecraft:bamboo"], [], ["1000 minecraft:water"], ["64x minecraft:bamboo"], [], {}, 0],
  ["tree", "kelp", 1, 0, 10, ["minecraft:kelp"], [], ["2000 minecraft:water"], ["32x minecraft:kelp", "4x minecraft:sea_pickle"], [], {}, 0],
  ["tree", "wart", 1, 0, 10, ["minecraft:nether_wart"], [], ["1000 minecraft:water"], ["32x minecraft:nether_wart"], [], {}, 0],
  ["tree", "inferium", 1, 0, 10, ["mysticalagriculture:inferium_seeds"], [], ["1000 minecraft:water"], ["16x mysticalagriculture:inferium_essence"], [], {}, 0],
  ["tree", "petals", 1, 0, 10, ["botania:fertilizer"], [], ["1000 minecraft:water"], ["6x botania:white_petal", "6x botania:red_petal", "6x botania:blue_petal", "6x botania:yellow_petal"], [], {"mana": 5000}, 0],
  ["tree", "sourceberry", 1, 0, 10, ["ars_nouveau:sourceberry_bush"], [], ["1000 minecraft:water"], ["24x ars_nouveau:sourceberry_bush"], [], {}, 0],
  ["tree", "blood_tree", 1, 0, 10, ["minecraft:crimson_fungus"], [], ["500 bloodmagic:life_essence_fluid"], ["32x minecraft:crimson_stem", "4x minecraft:shroomlight"], [], {}, 0],
  ["tree", "chorus", 2, 0, 10, ["minecraft:chorus_flower"], [], ["1000 minecraft:water"], ["24x minecraft:chorus_fruit"], [], {}, 0],
  ["tree", "blue_archwood", 2, 0, 10, ["ars_nouveau:blue_archwood_sapling"], [], ["1000 minecraft:water"], ["24x ars_nouveau:blue_archwood_log"], [], {"source": 200}, 0],
  ["tree", "red_archwood", 2, 0, 10, ["ars_nouveau:red_archwood_sapling"], [], ["1000 minecraft:water"], ["24x ars_nouveau:red_archwood_log"], [], {"source": 200}, 0],
  ["tree", "purple_archwood", 2, 0, 10, ["ars_nouveau:purple_archwood_sapling"], [], ["1000 minecraft:water"], ["24x ars_nouveau:purple_archwood_log"], [], {"source": 200}, 0],
  ["tree", "green_archwood", 2, 0, 10, ["ars_nouveau:green_archwood_sapling"], [], ["1000 minecraft:water"], ["24x ars_nouveau:green_archwood_log"], [], {"source": 200}, 0],
  ["tree", "magebloom", 2, 0, 10, ["ars_nouveau:magebloom_crop"], [], ["1000 minecraft:water"], ["16x ars_nouveau:magebloom"], [], {"source": 200}, 0],
  ["tree", "prudentium", 2, 0, 10, ["mysticalagriculture:prudentium_block"], [], ["2000 minecraft:water"], ["12x mysticalagriculture:prudentium_essence"], [], {}, 0],
  ["tree", "honey", 2, 0, 10, ["minecraft:bee_nest"], ["8x minecraft:honeycomb"], ["1000 minecraft:water"], ["4x minecraft:honey_block", "12x minecraft:honeycomb"], [], {}, 0],
  ["tree", "certus_seed", 2, 0, 15, ["mysticalagriculture:certus_quartz_seeds"], [], ["1000 minecraft:water"], ["8x mysticalagriculture:certus_quartz_essence"], [], {}, 0],
  ["tree", "dreamwood", 3, 0, 10, [], ["16x botania:livingwood_log"], ["1000 minecraft:water"], ["16x botania:dreamwood_log"], [], {"mana": 8000}, 0],
  ["tree", "tertium", 3, 0, 10, ["mysticalagriculture:tertium_block"], [], ["3000 minecraft:water"], ["9x mysticalagriculture:tertium_essence"], [], {}, 0],
  ["tree", "iron", 3, 0, 10, ["mysticalagriculture:iron_seeds"], [], ["1000 minecraft:water"], ["8x mysticalagriculture:iron_essence"], [], {}, 0],
  ["tree", "osmium", 3, 0, 10, ["mysticalagriculture:osmium_seeds"], [], ["1000 minecraft:water"], ["8x mysticalagriculture:osmium_essence"], [], {}, 0],
  ["tree", "manasteel", 3, 0, 10, ["mysticalagriculture:manasteel_seeds"], [], ["1000 minecraft:water"], ["8x mysticalagriculture:manasteel_essence"], [], {"mana": 3000}, 0],
  ["tree", "imperium", 4, 0, 15, ["mysticalagriculture:imperium_block"], [], ["4000 minecraft:water"], ["6x mysticalagriculture:imperium_essence"], [], {}, 0],
  ["tree", "diamond", 4, 0, 10, ["mysticalagriculture:diamond_seeds"], [], ["1000 minecraft:water"], ["4x mysticalagriculture:diamond_essence"], [], {}, 0],
  ["tree", "terrasteel", 4, 0, 10, ["mysticalagriculture:terrasteel_seeds"], [], ["1000 minecraft:water"], ["4x mysticalagriculture:terrasteel_essence"], [], {"mana": 10000}, 0],
  ["tree", "supremium", 5, 0, 20, ["mysticalagriculture:supremium_block"], [], ["8000 minecraft:water"], ["4x mysticalagriculture:supremium_essence"], [], {}, 0],
  ["tree", "nether_star", 5, 0, 30, ["mysticalagriculture:nether_star_seeds"], [], ["4000 bloodmagic:life_essence_fluid"], ["2x mysticalagriculture:nether_star_essence"], [], {}, 0],
  ["crown", "certus", 1, 30, 5, [], ["2x ae2:certus_quartz_dust"], ["100 minecraft:water"], ["3x ae2:certus_quartz_crystal"], [], {}, 0],
  ["crown", "amethyst", 1, 30, 5, [], ["2x minecraft:amethyst_shard"], ["100 minecraft:water"], ["3x minecraft:amethyst_shard"], [], {}, 1],
  ["crown", "quartz", 1, 30, 5, [], ["2x gtceu:nether_quartz_dust"], ["100 minecraft:water"], ["3x minecraft:quartz"], [], {}, 0],
  ["crown", "lapis", 1, 30, 5, [], ["2x gtceu:lapis_dust"], ["100 minecraft:water"], ["3x minecraft:lapis_lazuli"], [], {}, 0],
  ["crown", "prismarine", 1, 30, 5, [], ["2x minecraft:prismarine_shard"], ["500 minecraft:water"], ["4x minecraft:prismarine_crystals"], [], {}, 0],
  ["crown", "source", 1, 0, 5, [], ["2x minecraft:amethyst_shard"], ["100 minecraft:water"], ["3x ars_nouveau:source_gem"], [], {"source": 500}, 2],
  ["crown", "mana_quartz", 1, 0, 5, [], ["4x minecraft:quartz"], ["100 minecraft:water"], ["4x botania:quartz_mana"], [], {"mana": 1000}, 3],
  ["crown", "apatite", 1, 120, 5, [], ["2x gtceu:apatite_dust"], ["200 minecraft:water"], ["3x gtceu:apatite_gem"], [], {}, 0],
  ["crown", "sodalite", 1, 120, 5, [], ["2x gtceu:sodalite_dust"], ["200 minecraft:water"], ["3x gtceu:sodalite_gem"], [], {}, 0],
  ["crown", "cinnabar", 1, 120, 5, [], ["2x gtceu:cinnabar_dust"], ["200 minecraft:water"], ["3x gtceu:cinnabar_gem"], [], {}, 0],
  ["crown", "quartzite", 1, 120, 5, [], ["2x gtceu:quartzite_dust"], ["200 minecraft:water"], ["3x gtceu:quartzite_gem"], [], {}, 0],
  ["crown", "ruby", 1, 120, 10, [], ["4x gtceu:ruby_dust"], ["500 minecraft:water"], ["5x gtceu:ruby_gem"], [], {}, 0],
  ["crown", "sapphire", 1, 120, 10, [], ["4x gtceu:sapphire_dust"], ["500 minecraft:water"], ["5x gtceu:sapphire_gem"], [], {}, 0],
  ["crown", "fluix", 2, 120, 5, [], ["ae2:charged_certus_quartz_crystal", "minecraft:redstone", "minecraft:quartz"], ["100 minecraft:water"], ["4x ae2:fluix_crystal"], [], {}, 0],
  ["crown", "redstone_crystal", 2, 120, 10, [], ["4x minecraft:redstone_block", "ae2:fluix_crystal"], ["200 minecraft:water"], ["6x appflux:redstone_crystal"], [], {}, 0],
  ["crown", "energized", 2, 480, 10, [], ["2x neoecoae:energized_crystal_dust", "2x ae2:charged_certus_quartz_crystal"], ["200 minecraft:water"], ["6x neoecoae:energized_crystal"], [], {}, 0],
  ["crown", "energium", 2, 480, 20, [], ["7x gtceu:energium_dust"], ["1000 minecraft:water"], ["gtceu:energy_crystal"], [], {}, 0],
  ["crown", "monazite", 2, 480, 5, [], ["2x gtceu:monazite_dust"], ["200 minecraft:water"], ["3x gtceu:monazite_gem"], [], {}, 0],
  ["crown", "dark_gem", 2, 480, 20, [], ["4x evilcraft:dark_gem_crushed"], ["500 bloodmagic:life_essence_fluid"], ["5x evilcraft:dark_gem"], [], {}, 0],
  ["crown", "will", 2, 0, 20, [], ["bloodmagic:defaultcrystal"], ["2000 bloodmagic:life_essence_fluid"], ["2x bloodmagic:defaultcrystal"], [], {"source": 1000}, 0],
  ["crown", "kyber", 2, 480, 30, [], ["4x minecraft:amethyst_shard", "2x ars_nouveau:source_gem", "2x ae2:fluix_crystal"], ["1000 minecraft:water"], ["sithcompanion:kyber_white"], [], {}, 0],
  ["crown", "niotic", 3, 480, 10, [], ["4x minecraft:diamond", "ae2:fluix_crystal"], ["500 minecraft:water"], ["5x powah:crystal_niotic"], [], {}, 0],
  ["crown", "lapotron", 3, 1920, 24, [], ["12x gtceu:lapotron_dust"], ["1000 minecraft:water"], ["gtceu:lapotron_gem"], [], {}, 0],
  ["crown", "budding", 3, 1920, 30, [], ["4x ae2:quartz_block", "ae2:charged_certus_quartz_crystal"], ["2000 minecraft:water"], ["ae2:damaged_budding_quartz"], [], {}, 0],
  ["crown", "mana_diamond", 3, 0, 10, [], ["4x minecraft:diamond"], ["500 minecraft:water"], ["4x botania:mana_diamond"], [], {"mana": 30000}, 4],
  ["crown", "spirited", 4, 1920, 10, [], ["4x minecraft:emerald", "ae2:fluix_crystal"], ["500 minecraft:water"], ["5x powah:crystal_spirited"], [], {}, 0],
  ["crown", "flawed_budding", 4, 7680, 30, [], ["ae2:damaged_budding_quartz", "8x ae2:charged_certus_quartz_crystal", "2x powah:crystal_spirited"], ["4000 minecraft:water"], ["ae2:flawed_budding_quartz"], [], {}, 0],
  ["crown", "dragonstone", 4, 0, 15, [], ["4x botania:mana_diamond", "2x ars_nouveau:source_gem"], ["500 minecraft:water"], ["5x botania:dragonstone"], [], {"mana": 40000}, 0],
  ["crown", "echo", 4, 1920, 30, [], ["minecraft:echo_shard", "32x minecraft:sculk", "8x minecraft:amethyst_shard"], ["2000 bloodmagic:life_essence_fluid"], ["2x minecraft:echo_shard"], [], {}, 0],
  ["crown", "nitro", 5, 1920, 20, [], ["minecraft:nether_star", "4x powah:crystal_blazing"], ["1000 minecraft:water"], ["18x powah:crystal_nitro"], [], {}, 0],
  ["crown", "end_crystal", 5, 7680, 20, [], ["2x minecraft:ghast_tear", "2x minecraft:ender_eye", "14x minecraft:glass"], ["1000 minecraft:water"], ["2x minecraft:end_crystal"], [], {}, 0],
  ["maw", "slate", 1, 0, 5, [], ["minecraft:stone"], ["800 bloodmagic:life_essence_fluid"], ["bloodmagic:blankslate"], [], {}, 0],
  ["maw", "zombie", 1, 0, 10, ["minecraft:zombie_head"], [], ["200 bloodmagic:life_essence_fluid"], ["32x minecraft:rotten_flesh", "4x minecraft:iron_ingot"], [], {}, 0],
  ["maw", "spider", 1, 0, 10, ["minecraft:cobweb"], [], ["200 bloodmagic:life_essence_fluid"], ["32x minecraft:string", "8x minecraft:spider_eye"], [], {}, 0],
  ["maw", "skeleton", 1, 0, 10, ["minecraft:skeleton_skull"], [], ["200 bloodmagic:life_essence_fluid"], ["32x minecraft:bone", "16x minecraft:arrow"], [], {}, 0],
  ["maw", "creeper", 1, 0, 10, ["minecraft:creeper_head"], [], ["200 bloodmagic:life_essence_fluid"], ["32x minecraft:gunpowder"], [], {}, 0],
  ["maw", "cow", 1, 0, 10, ["minecraft:bucket"], ["8x minecraft:wheat"], ["200 bloodmagic:life_essence_fluid"], ["16x minecraft:leather", "16x minecraft:beef"], [], {}, 0],
  ["maw", "slime", 1, 0, 10, ["minecraft:slime_block"], [], ["300 bloodmagic:life_essence_fluid"], ["24x minecraft:slime_ball"], [], {}, 0],
  ["maw", "squid", 1, 0, 10, ["minecraft:ink_sac"], [], ["200 bloodmagic:life_essence_fluid"], ["16x minecraft:ink_sac", "4x minecraft:glow_ink_sac"], [], {}, 0],
  ["maw", "feast", 1, 0, 10, [], ["32x minecraft:rotten_flesh"], [], [], ["1500 bloodmagic:life_essence_fluid"], {}, 0],
  ["maw", "beef", 1, 0, 10, [], ["16x minecraft:beef", "4x gtceu:salt_dust"], [], [], ["2500 bloodmagic:life_essence_fluid"], {}, 0],
  ["maw", "shard", 1, 0, 15, [], ["bloodmagic:blankslate", "2x minecraft:quartz"], ["1500 bloodmagic:life_essence_fluid"], ["2x bloodmagic:weakbloodshard"], [], {}, 0],
  ["maw", "mana", 1, 0, 10, [], [], ["2000 bloodmagic:life_essence_fluid"], [], [], {"mana_out": 20000}, 1],
  ["maw", "source", 1, 0, 10, [], ["2x minecraft:amethyst_shard"], ["2000 bloodmagic:life_essence_fluid"], [], [], {"source_out": 2000}, 0],
  ["maw", "slate_2", 2, 0, 5, [], ["bloodmagic:blankslate"], ["1600 bloodmagic:life_essence_fluid"], ["bloodmagic:reinforcedslate"], [], {}, 2],
  ["maw", "ender", 2, 0, 10, ["minecraft:ender_eye"], [], ["1000 bloodmagic:life_essence_fluid"], ["8x minecraft:ender_pearl"], [], {}, 0],
  ["maw", "blaze", 2, 0, 10, ["minecraft:blaze_powder"], [], ["1000 bloodmagic:life_essence_fluid"], ["8x minecraft:blaze_rod"], [], {}, 0],
  ["maw", "guardian", 2, 0, 10, ["minecraft:sponge"], [], ["600 bloodmagic:life_essence_fluid"], ["16x minecraft:prismarine_shard", "8x minecraft:prismarine_crystals", "8x minecraft:cod"], [], {}, 0],
  ["maw", "phantom", 2, 0, 10, ["minecraft:phantom_membrane"], [], ["1000 bloodmagic:life_essence_fluid"], ["6x minecraft:phantom_membrane"], [], {}, 0],
  ["maw", "piglin", 2, 0, 10, ["minecraft:piglin_head"], [], ["1000 bloodmagic:life_essence_fluid"], ["4x minecraft:gold_ingot", "8x minecraft:porkchop"], [], {}, 0],
  ["maw", "wilden", 2, 0, 15, [], ["8x minecraft:beef", "2x ars_nouveau:source_gem"], ["2000 bloodmagic:life_essence_fluid"], ["2x ars_nouveau:wilden_horn", "2x ars_nouveau:wilden_spike", "2x ars_nouveau:wilden_wing"], [], {}, 0],
  ["maw", "slate_3", 3, 0, 10, [], ["bloodmagic:reinforcedslate"], ["4000 bloodmagic:life_essence_fluid"], ["bloodmagic:infusedslate"], [], {}, 0],
  ["maw", "ghast", 3, 0, 10, ["minecraft:ghast_tear"], [], ["2000 bloodmagic:life_essence_fluid"], ["4x minecraft:ghast_tear", "8x minecraft:gunpowder"], [], {}, 0],
  ["maw", "wither_skeleton", 3, 0, 20, ["minecraft:wither_skeleton_skull"], ["8x minecraft:bone"], ["8000 bloodmagic:life_essence_fluid"], ["minecraft:wither_skeleton_skull", "16x minecraft:coal"], [], {}, 0],
  ["maw", "shulker", 3, 0, 15, ["minecraft:shulker_shell"], ["4x minecraft:chorus_fruit"], ["4000 bloodmagic:life_essence_fluid"], ["2x minecraft:shulker_shell"], [], {}, 0],
  ["maw", "will", 3, 0, 15, [], ["4x bloodmagic:weakbloodshard", "2x ae2:certus_quartz_crystal"], ["3000 bloodmagic:life_essence_fluid"], ["bloodmagic:defaultcrystal"], [], {}, 0],
  ["maw", "dark_power", 3, 0, 15, [], ["evilcraft:dark_gem", "minecraft:gold_ingot"], ["2000 bloodmagic:life_essence_fluid"], ["evilcraft:dark_power_gem"], [], {}, 0],
  ["maw", "slate_4", 4, 0, 15, [], ["bloodmagic:infusedslate"], ["12000 bloodmagic:life_essence_fluid"], ["bloodmagic:demonslate"], [], {}, 3],
  ["maw", "wither", 4, 0, 30, [], ["2x minecraft:wither_skeleton_skull", "4x minecraft:soul_sand"], ["20000 bloodmagic:life_essence_fluid"], ["minecraft:nether_star"], [], {}, 0],
  ["maw", "breath", 4, 0, 15, [], ["8x minecraft:glass_bottle", "4x minecraft:chorus_fruit"], ["6000 bloodmagic:life_essence_fluid"], ["8x minecraft:dragon_breath"], [], {}, 0],
  ["maw", "totem", 4, 0, 30, [], ["4x minecraft:emerald", "4x minecraft:gold_ingot", "bloodmagic:infusedslate"], ["10000 bloodmagic:life_essence_fluid"], ["minecraft:totem_of_undying"], [], {}, 0],
  ["maw", "slate_5", 5, 0, 20, [], ["bloodmagic:demonslate"], ["25000 bloodmagic:life_essence_fluid"], ["bloodmagic:etherealslate"], [], {}, 4],
  ["maw", "gaia", 5, 0, 40, [], ["4x bloodmagic:demonslate", "botania:gaia_ingot"], ["40000 bloodmagic:life_essence_fluid"], ["3x botania:life_essence"], [], {}, 0],
  ["lotus", "manasteel", 1, 0, 5, [], ["8x minecraft:iron_ingot"], [], ["8x botania:manasteel_ingot"], [], {"mana": 20000}, 0],
  ["lotus", "pearl", 1, 0, 5, [], ["8x minecraft:ender_pearl"], [], ["8x botania:mana_pearl"], [], {"mana": 40000}, 0],
  ["lotus", "diamond", 1, 0, 5, [], ["4x minecraft:diamond"], [], ["4x botania:mana_diamond"], [], {"mana": 35000}, 0],
  ["lotus", "powder", 1, 0, 5, [], ["8x minecraft:redstone"], [], ["8x botania:mana_powder"], [], {"mana": 4000}, 1],
  ["lotus", "quartz", 1, 0, 5, [], ["8x minecraft:quartz"], [], ["8x botania:quartz_mana"], [], {"mana": 1500}, 2],
  ["lotus", "glass", 1, 0, 5, [], ["16x minecraft:glass"], [], ["16x botania:mana_glass"], [], {"mana": 2000}, 0],
  ["lotus", "string", 1, 0, 5, [], ["8x minecraft:string"], [], ["8x botania:mana_string"], [], {"mana": 8000}, 0],
  ["lotus", "livingrock", 1, 0, 5, [], ["32x minecraft:stone"], [], ["32x botania:livingrock"], [], {"mana": 1000}, 0],
  ["lotus", "grain", 1, 0, 5, [], ["4x minecraft:wheat_seeds", "4x botania:mana_powder"], [], ["4x botania:grass_seeds"], [], {}, 0],
  ["lotus", "redstone", 1, 0, 5, [], ["8x minecraft:redstone", "2x minecraft:glowstone_dust"], [], ["12x minecraft:redstone"], [], {"mana": 6000}, 5],
  ["lotus", "glowstone", 1, 0, 5, [], ["8x minecraft:glowstone_dust", "2x minecraft:redstone"], [], ["12x minecraft:glowstone_dust"], [], {"mana": 6000}, 6],
  ["lotus", "sugar", 1, 0, 5, [], ["16x minecraft:sugar_cane"], [], ["24x minecraft:sugar", "8x minecraft:paper"], [], {"mana": 1000}, 0],
  ["lotus", "fluix", 1, 0, 10, [], ["4x ae2:certus_quartz_crystal", "4x minecraft:quartz", "4x minecraft:redstone"], [], ["10x ae2:fluix_crystal"], [], {"mana": 20000}, 0],
  ["lotus", "source_gem", 1, 0, 10, [], ["4x minecraft:amethyst_shard", "4x minecraft:lapis_lazuli"], [], ["8x ars_nouveau:source_gem"], [], {"mana": 30000}, 0],
  ["lotus", "to_source", 1, 0, 10, [], ["botania:mana_powder"], [], [], [], {"mana": 50000, "source_out": 5000}, 3],
  ["lotus", "flowers", 1, 0, 10, [], ["32x minecraft:honeycomb"], [], [], [], {"mana_out": 30000}, 0],
  ["lotus", "elementium", 2, 0, 10, [], ["2x botania:manasteel_block", "botania:pixie_dust"], [], ["11x botania:elementium_ingot"], [], {"mana": 10000}, 0],
  ["lotus", "elf_glass", 2, 0, 5, [], ["16x botania:mana_glass"], [], ["16x botania:elf_glass"], [], {"mana": 4000}, 0],
  ["lotus", "pixie", 2, 0, 10, [], ["4x botania:mana_pearl", "4x minecraft:glow_berries"], [], ["5x botania:pixie_dust"], [], {"mana": 8000}, 0],
  ["lotus", "dragonstone", 2, 0, 10, [], ["4x botania:mana_diamond"], [], ["5x botania:dragonstone"], [], {"mana": 8000}, 4],
  ["lotus", "terrasteel", 2, 0, 10, [], ["botania:manasteel_ingot", "botania:mana_pearl", "botania:mana_diamond"], [], ["botania:terrasteel_ingot"], [], {"mana": 400000}, 7],
  ["lotus", "rune_water", 2, 0, 10, [], ["2x botania:manasteel_ingot", "2x botania:mana_powder", "2x minecraft:prismarine_shard"], [], ["4x botania:rune_water"], [], {"mana": 10000}, 0],
  ["lotus", "rune_fire", 2, 0, 10, [], ["2x botania:manasteel_ingot", "2x botania:mana_powder", "2x minecraft:blaze_powder"], [], ["4x botania:rune_fire"], [], {"mana": 10000}, 0],
  ["lotus", "rune_earth", 2, 0, 10, [], ["2x botania:manasteel_ingot", "2x botania:mana_powder", "2x minecraft:moss_block"], [], ["4x botania:rune_earth"], [], {"mana": 10000}, 0],
  ["lotus", "rune_air", 2, 0, 10, [], ["2x botania:manasteel_ingot", "2x botania:mana_powder", "2x minecraft:feather"], [], ["4x botania:rune_air"], [], {"mana": 10000}, 0],
  ["lotus", "rune_mana", 2, 0, 10, [], ["5x botania:manasteel_ingot", "botania:mana_pearl", "2x ars_nouveau:source_gem"], [], ["2x botania:rune_mana"], [], {"mana": 15000}, 0],
  ["lotus", "energized", 2, 0, 10, [], ["8x botania:manasteel_ingot", "4x powah:crystal_blazing"], [], ["12x powah:steel_energized"], [], {"mana": 10000}, 0],
  ["lotus", "alfsteel", 3, 0, 20, [], ["botania:terrasteel_ingot", "2x botania:elementium_ingot", "botania:pixie_dust"], [], ["mythicbotany:alfsteel_ingot"], [], {"mana": 700000}, 0],
  ["lotus", "slate", 3, 0, 10, [], ["4x botania:livingrock", "2x botania:rune_fire"], [], ["2x bloodmagic:infusedslate"], [], {"mana": 60000}, 0],
  ["lotus", "terra_block", 3, 0, 60, [], ["8x botania:manasteel_ingot", "8x botania:mana_pearl", "8x botania:mana_diamond", "2x mekanism:alloy_atomic"], [], ["10x botania:terrasteel_ingot"], [], {"mana": 3000000}, 0],
  ["lotus", "gaia", 4, 0, 20, [], ["botania:terrasteel_ingot", "4x botania:life_essence"], [], ["botania:gaia_ingot"], [], {"mana": 400000}, 0],
  ["lotus", "gaia_spirit", 4, 0, 60, [], ["2x minecraft:nether_star", "4x botania:terrasteel_ingot", "4x botania:dragonstone"], [], ["12x botania:life_essence"], [], {"mana": 2000000}, 0],
  ["spire", "source_gem", 1, 0, 5, [], ["4x minecraft:amethyst_shard", "4x minecraft:lapis_lazuli"], [], ["8x ars_nouveau:source_gem"], [], {"source": 400}, 0],
  ["spire", "sourcestone", 1, 0, 5, [], ["32x minecraft:deepslate", "ars_nouveau:source_gem"], [], ["32x ars_nouveau:sourcestone"], [], {}, 0],
  ["spire", "fiber", 1, 0, 5, [], ["4x ars_nouveau:magebloom"], [], ["20x ars_nouveau:magebloom_fiber"], [], {"source": 200}, 0],
  ["spire", "parchment", 1, 0, 5, [], ["4x minecraft:paper", "4x ars_nouveau:magebloom_fiber"], [], ["6x ars_nouveau:blank_parchment"], [], {"source": 100}, 0],
  ["spire", "to_mana", 1, 0, 10, [], ["ars_nouveau:source_gem"], [], [], [], {"source": 5000, "mana_out": 45000}, 1],
  ["spire", "ink", 1, 0, 5, [], ["4x minecraft:lapis_lazuli", "4x minecraft:glass_bottle"], [], ["8x minecraft:experience_bottle"], [], {"source": 500}, 0],
  ["spire", "ashes", 1, 0, 5, [], ["4x minecraft:redstone", "4x minecraft:gunpowder"], [], ["8x bloodmagic:arcaneashes"], [], {"source": 200}, 0],
  ["spire", "torch", 1, 0, 5, [], ["2x ars_nouveau:source_gem", "8x minecraft:glowstone_dust"], [], ["4x ars_nouveau:sconce"], [], {}, 0],
  ["spire", "gem_dust", 1, 0, 5, [], ["2x minecraft:amethyst_shard", "2x botania:mana_powder"], [], ["4x apotheosis:gem_dust"], [], {"source": 500}, 0],
  ["spire", "fire", 2, 0, 5, [], ["ars_nouveau:source_gem", "minecraft:blaze_powder"], [], ["3x ars_nouveau:fire_essence"], [], {"source": 1000}, 0],
  ["spire", "water", 2, 0, 5, [], ["ars_nouveau:source_gem", "minecraft:prismarine_crystals"], [], ["3x ars_nouveau:water_essence"], [], {"source": 1000}, 0],
  ["spire", "earth", 2, 0, 5, [], ["ars_nouveau:source_gem", "minecraft:moss_block"], [], ["3x ars_nouveau:earth_essence"], [], {"source": 1000}, 0],
  ["spire", "air", 2, 0, 5, [], ["ars_nouveau:source_gem", "minecraft:feather"], [], ["3x ars_nouveau:air_essence"], [], {"source": 1000}, 0],
  ["spire", "conjuration", 2, 0, 10, [], ["2x ars_nouveau:source_gem", "minecraft:book", "botania:mana_powder"], [], ["3x ars_nouveau:conjuration_essence"], [], {"source": 2000}, 0],
  ["spire", "abjuration", 2, 0, 10, [], ["2x ars_nouveau:source_gem", "minecraft:sugar", "bloodmagic:arcaneashes"], [], ["3x ars_nouveau:abjuration_essence"], [], {"source": 2000}, 0],
  ["spire", "manipulation", 2, 0, 10, [], ["2x ars_nouveau:source_gem", "minecraft:ender_pearl", "ae2:fluix_dust"], [], ["4x ars_nouveau:manipulation_essence"], [], {"source": 2000}, 0],
  ["spire", "warp", 2, 0, 10, [], ["2x ars_nouveau:blank_parchment", "2x minecraft:ender_pearl"], [], ["3x ars_nouveau:warp_scroll"], [], {"source": 1000}, 0],
  ["spire", "runes", 2, 0, 10, [], ["4x ars_nouveau:fire_essence", "4x ars_nouveau:water_essence", "2x botania:manasteel_ingot"], [], ["2x botania:rune_fire", "2x botania:rune_water"], [], {"source": 3000}, 0],
  ["spire", "kyber_blue", 2, 0, 10, [], ["sithcompanion:kyber_white", "2x ars_nouveau:water_essence"], [], ["sithcompanion:kyber_blue"], [], {"source": 1000}, 0],
  ["spire", "kyber_green", 2, 0, 10, [], ["sithcompanion:kyber_white", "2x ars_nouveau:earth_essence"], [], ["sithcompanion:kyber_green"], [], {"source": 1000}, 0],
  ["spire", "kyber_red", 2, 0, 10, [], ["sithcompanion:kyber_white", "2x ars_nouveau:fire_essence"], ["1000 bloodmagic:life_essence_fluid"], ["sithcompanion:kyber_red"], [], {}, 0],
  ["spire", "kyber_yellow", 2, 0, 10, [], ["sithcompanion:kyber_white", "2x ars_nouveau:air_essence"], [], ["sithcompanion:kyber_yellow"], [], {"source": 1000}, 0],
  ["spire", "kyber_purple", 2, 0, 10, [], ["sithcompanion:kyber_white", "2x ars_nouveau:manipulation_essence"], [], ["sithcompanion:kyber_purple"], [], {"source": 1000}, 0],
  ["spire", "fluix", 2, 0, 10, [], ["4x ae2:charged_certus_quartz_crystal", "4x minecraft:redstone", "4x minecraft:quartz"], [], ["12x ae2:fluix_crystal"], [], {"source": 1000}, 0],
  ["spire", "flux", 2, 0, 10, [], ["16x minecraft:redstone", "2x ars_nouveau:fire_essence"], [], ["20x fluxnetworks:flux_dust"], [], {"source": 1000}, 0],
  ["spire", "slate", 3, 0, 10, [], ["bloodmagic:reinforcedslate", "2x ars_nouveau:manipulation_essence"], [], ["bloodmagic:infusedslate"], [], {"source": 5000}, 0],
  ["spire", "anima", 3, 0, 20, [], ["minecraft:wither_skeleton_skull", "4x ars_nouveau:source_gem", "2x minecraft:golden_apple"], [], ["2x ars_elemental:anima_essence"], [], {"source": 5000}, 0],
  ["spire", "mastery", 3, 0, 30, [], ["ars_nouveau:wilden_tribute", "2x ars_nouveau:fire_essence", "2x ars_nouveau:water_essence", "2x ars_nouveau:earth_essence", "2x ars_nouveau:air_essence"], [], ["ars_elemental:mark_of_mastery"], [], {"source": 10000}, 0],
  ["spire", "tribute", 3, 0, 30, [], ["4x ars_nouveau:wilden_horn", "4x ars_nouveau:wilden_spike", "4x ars_nouveau:wilden_wing", "minecraft:nether_star"], [], ["2x ars_nouveau:wilden_tribute"], [], {"source": 20000}, 0],
  ["spire", "totem", 3, 0, 30, [], ["2x minecraft:gold_block", "2x minecraft:emerald", "4x ars_nouveau:abjuration_essence"], [], ["minecraft:totem_of_undying"], [], {"source": 10000}, 0],
  ["spire", "entangled", 3, 0, 20, [], ["2x ae2:singularity", "4x ars_nouveau:manipulation_essence"], [], ["4x ae2:quantum_entangled_singularity"], [], {"source": 5000}, 0],
  ["conf", "trio", 1, 0, 10, [], ["botania:mana_powder", "ars_nouveau:source_gem", "bloodmagic:blankslate"], [], ["4x bloodmagic:arcaneashes", "2x botania:pixie_dust"], [], {}, 0],
  ["conf", "mana", 1, 0, 10, [], ["bloodmagic:weakbloodshard", "2x ars_nouveau:source_gem"], ["1000 bloodmagic:life_essence_fluid"], [], [], {"mana_out": 80000}, 0],
  ["conf", "source", 1, 0, 10, [], ["bloodmagic:weakbloodshard", "2x botania:mana_powder"], [], [], [], {"mana": 20000, "source_out": 8000}, 0],
  ["conf", "blood", 1, 0, 10, [], ["2x ars_nouveau:source_gem", "2x botania:mana_powder"], [], [], ["5000 bloodmagic:life_essence_fluid"], {"mana": 10000, "source": 500}, 1],
  ["conf", "slate", 1, 0, 15, [], ["4x bloodmagic:reinforcedslate", "2x botania:rune_fire", "4x ars_nouveau:source_gem"], [], ["5x bloodmagic:infusedslate"], [], {"mana": 20000}, 0],
  ["conf", "terrasteel", 1, 0, 15, [], ["3x botania:manasteel_ingot", "2x botania:mana_pearl", "2x botania:mana_diamond", "2x ars_nouveau:earth_essence", "bloodmagic:infusedslate"], [], ["3x botania:terrasteel_ingot"], [], {"mana": 700000}, 0],
  ["conf", "draconium", 1, 0, 20, [], ["8x draconicevolution:draconium_dust", "2x botania:rune_fire", "ars_nouveau:fire_essence"], [], ["10x draconicevolution:draconium_ingot"], [], {}, 0],
  ["conf", "draconium_core", 1, 0, 20, [], ["4x draconicevolution:draconium_ingot", "4x minecraft:gold_ingot", "minecraft:diamond", "ars_nouveau:manipulation_essence"], [], ["2x draconicevolution:draconium_core"], [], {}, 0],
  ["conf", "fluix_block", 1, 0, 15, [], ["8x ae2:charged_certus_quartz_crystal", "8x minecraft:redstone", "4x botania:quartz_mana", "4x ars_nouveau:source_gem"], [], ["32x ae2:fluix_crystal"], [], {"mana": 10000}, 0],
  ["conf", "nether_star", 1, 0, 30, [], ["3x minecraft:wither_skeleton_skull", "2x bloodmagic:infusedslate", "botania:rune_fire"], [], ["minecraft:nether_star"], [], {"source": 5000}, 0],
  ["conf", "kyber", 1, 0, 20, [], ["2x botania:mana_diamond", "4x ars_nouveau:source_gem", "2x bloodmagic:weakbloodshard", "8x minecraft:amethyst_shard"], [], ["4x sithcompanion:kyber_white"], [], {}, 0],
  ["conf", "atomic", 1, 0, 20, [], ["8x mekanism:alloy_infused", "2x botania:mana_diamond", "2x bloodmagic:infusedslate", "2x ars_nouveau:fire_essence"], [], ["6x mekanism:alloy_atomic"], [], {}, 0],
  ["conf", "refined_obsidian", 1, 0, 15, [], ["8x mekanism:dust_refined_obsidian", "2x botania:rune_earth", "4x ars_nouveau:earth_essence"], [], ["10x mekanism:ingot_refined_obsidian"], [], {}, 0],
  ["conf", "echo", 1, 0, 30, [], ["4x minecraft:amethyst_shard", "2x bloodmagic:defaultcrystal", "2x ars_nouveau:manipulation_essence", "16x minecraft:sculk"], [], ["2x minecraft:echo_shard"], [], {}, 0],
  ["conf", "gaia", 2, 0, 20, [], ["botania:terrasteel_ingot", "bloodmagic:demonslate", "4x ars_nouveau:source_gem_block", "minecraft:nether_star"], [], ["2x botania:gaia_ingot"], [], {}, 0],
  ["conf", "awaken", 2, 0, 30, [], ["4x draconicevolution:draconium_block", "botania:life_essence", "2x bloodmagic:demonslate", "4x ars_nouveau:source_gem_block", "draconicevolution:dragon_heart"], [], ["4x draconicevolution:awakened_draconium_block"], [], {}, 0],
  ["conf", "wyvern_core", 2, 0, 30, [], ["4x draconicevolution:draconium_core", "4x draconicevolution:draconium_ingot", "minecraft:nether_star", "bloodmagic:infusedslate", "ars_nouveau:abjuration_essence"], [], ["2x draconicevolution:wyvern_core"], [], {}, 0],
  ["conf", "ethereal", 2, 0, 30, [], ["2x bloodmagic:demonslate", "botania:gaia_ingot", "4x ars_nouveau:source_gem_block"], ["20000 bloodmagic:life_essence_fluid"], ["3x bloodmagic:etherealslate"], [], {}, 0],
  ["conf", "life", 2, 0, 40, [], ["botania:gaia_ingot", "4x bloodmagic:demonslate", "8x ars_nouveau:conjuration_essence"], [], ["4x botania:life_essence"], [], {"mana": 500000}, 0],
  ["conf", "alfsteel", 2, 0, 20, [], ["2x botania:terrasteel_ingot", "2x botania:elementium_ingot", "2x botania:pixie_dust", "2x bloodmagic:demonslate", "ars_nouveau:source_gem_block"], [], ["3x mythicbotany:alfsteel_ingot"], [], {"mana": 500000}, 0],
  ["conf", "nitro", 2, 0, 20, [], ["minecraft:nether_star", "4x powah:crystal_blazing", "2x botania:rune_fire", "2x ars_nouveau:fire_essence"], [], ["22x powah:crystal_nitro"], [], {}, 0],
  ["conf", "singularity", 2, 0, 30, [], ["32x ae2:matter_ball", "2x bloodmagic:demonslate", "2x botania:mana_pearl", "2x ars_nouveau:manipulation_essence"], [], ["ae2:singularity"], [], {}, 0],
  ["conf", "netherite", 2, 0, 20, [], ["8x minecraft:netherite_scrap", "6x minecraft:gold_ingot", "botania:terrasteel_ingot", "bloodmagic:infusedslate"], [], ["4x minecraft:netherite_ingot"], [], {}, 0],
  ["conf", "elytra", 2, 0, 60, [], ["8x minecraft:phantom_membrane", "2x botania:gaia_ingot", "4x ars_nouveau:air_essence", "bloodmagic:demonslate"], [], ["minecraft:elytra"], [], {}, 0],
  ["conf", "hellforged", 2, 0, 20, [], ["2x bloodmagic:rawdemonite", "2x minecraft:iron_ingot", "botania:rune_fire", "ars_nouveau:fire_essence"], [], ["3x bloodmagic:ingot_hellforged"], [], {}, 0],
  ["conf", "supremium", 2, 0, 30, [], ["4x mysticalagriculture:imperium_essence", "botania:rune_mana", "bloodmagic:infusedslate", "2x ars_nouveau:source_gem"], [], ["mysticalagriculture:supremium_essence"], [], {}, 0],
  ["conf", "dragon_egg", 3, 0, 120, [], ["4x draconicevolution:awakened_draconium_block", "16x minecraft:dragon_breath", "2x botania:gaia_ingot", "2x bloodmagic:etherealslate", "16x ars_nouveau:source_gem_block", "2x draconicevolution:dragon_heart"], [], ["minecraft:dragon_egg"], [], {}, 0],
  ["conf", "awakened_core", 3, 0, 60, [], ["2x draconicevolution:wyvern_core", "5x draconicevolution:awakened_draconium_ingot", "2x botania:gaia_ingot", "2x bloodmagic:etherealslate", "4x ars_nouveau:source_gem_block"], [], ["draconicevolution:awakened_core"], [], {}, 0],
  ["conf", "chaos", 3, 0, 60, [], ["4x botania:gaia_ingot", "4x bloodmagic:etherealslate", "16x ars_nouveau:source_gem_block", "4x draconicevolution:awakened_core", "draconicevolution:large_chaos_frag"], [], ["draconicevolution:chaotic_core"], [], {}, 0],
  ["conf", "star_block", 3, 0, 60, [], ["6x minecraft:wither_skeleton_skull", "4x bloodmagic:demonslate", "2x botania:life_essence"], [], ["4x minecraft:nether_star"], [], {"source": 40000}, 0],
  ["conf", "infinity", 3, 0, 120, [], ["avaritia:neutron_ingot", "2x botania:gaia_ingot", "2x bloodmagic:etherealslate", "8x ars_nouveau:source_gem_block", "2x draconicevolution:awakened_draconium_ingot"], [], ["2x avaritia:crystal_matrix_ingot"], [], {}, 0]
]

const fluid = s => { let p = s.split(' '); return Fluid.of(p[1], Number(p[0])) }
ServerEvents.recipes(e => {
  WORK.forEach(w => {
    let [m, id, tier, eu, time, keep, items, fluids, out, outFluids, tanks, circuit] = w
    // one mod taken out of the pack must not take all other recipes with it
    let gone = keep.concat(items, out).find(i => Item.of(i).isEmpty()) || fluids.concat(outFluids).find(f => fluid(f).isEmpty())
    if (gone) return console.warn('Big machines: no ' + gone + ', skipped ' + m + '/' + id)
    let r = e.recipes.gtceu['sith_' + m]('sith:' + m + '/' + id).duration(time * 20)
    keep.forEach(i => r.notConsumable(i))
    if (items.length) r.itemInputs(items)
    if (circuit) r.circuit(circuit)
    if (fluids.length) r.inputFluids(fluids.map(fluid))
    if (out.length) r.itemOutputs(out)
    if (outFluids.length) r.outputFluids(outFluids.map(fluid))
    if (eu) r.EUt(eu)
    if (tier > 1) r.addData('tier', tier)
    Object.keys(tanks).forEach(k => r.addData(k, tanks[k]))
  })
})

ServerEvents.recipes(e => {
  let K = 'sithcompanion:', G = 'gtceu:', C = v => '#gtceu:circuits/' + v

  // the controllers: the best of each mod that has a part in the machine
  let c = (m, rows, key) => e.shaped('gtceu:sith_' + m, rows, key)
  c('storm', ['LEL', 'CHC', 'NKN'], { L: 'minecraft:lightning_rod', E: G + 'hv_emitter', C: C('hv'), H: G + 'hv_machine_hull', N: 'neoecoae:energized_crystal_block', K: 'powah:capacitor_niotic' })
  c('horizon', ['SES', 'CHC', 'PKP'], { S: 'ae2:singularity', E: G + 'ev_field_generator', C: C('ev'), H: G + 'ev_machine_hull', P: G + 'dense_steel_plate', K: 'megacells:cell_component_1m' })
  c('core', ['NFN', 'CHC', 'KAK'], { N: 'minecraft:nether_star', F: G + 'iv_field_generator', C: C('iv'), H: G + 'iv_machine_hull', K: 'powah:capacitor_nitro', A: 'draconicevolution:awakened_draconium_block' })
  c('drill', ['MRM', 'CHC', 'PDP'], { M: G + 'hv_electric_motor', R: G + 'hv_robot_arm', C: C('hv'), H: G + 'hv_machine_hull', P: G + 'hv_electric_pump', D: 'mekanism:atomic_disassembler' })
  c('tree', ['ETE', 'SGS', 'RPR'], { E: 'mysticalagriculture:prudentium_block', T: 'botania:terrasteel_ingot', S: 'botania:rune_spring', G: 'botania:glimmering_livingwood_log', R: 'ars_nouveau:earth_essence', P: G + 'mv_electric_pump' })
  c('crown', ['DGD', 'CHC', 'FAF'], { D: 'botania:mana_diamond', G: 'ae2:growth_accelerator', C: C('hv'), H: 'ae2:controller', F: 'ae2:fluix_block', A: 'ars_nouveau:source_gem_block' })
  c('maw', ['WEW', 'SAS', 'DOD'], { W: 'minecraft:wither_skeleton_skull', E: 'evilcraft:dark_power_gem', S: 'bloodmagic:infusedslate', A: 'bloodmagic:altar', D: 'minecraft:diamond_block', O: 'bloodmagic:magicianbloodorb' })
  c('lotus', ['DTD', 'RPR', 'SGS'], { D: 'botania:dragonstone', T: 'botania:terrasteel_ingot', R: 'botania:rune_mana', P: 'botania:mana_pool', S: 'ars_nouveau:source_gem_block', G: 'botania:spark' })
  c('spire', ['MBM', 'SES', 'TRT'], { M: 'ars_nouveau:manipulation_essence', B: 'ars_nouveau:archmage_spell_book', S: 'ars_nouveau:source_gem_block', E: 'ars_nouveau:enchanting_apparatus', T: 'ars_nouveau:wilden_tribute', R: 'botania:rune_mana' })
  c('conf', ['TNS', 'DGD', 'WAW'], { T: 'botania:terrasteel_block', N: 'botania:gaia_ingot', S: 'ars_nouveau:wilden_tribute', D: 'bloodmagic:demonslate', G: K + 'inlay', W: 'draconicevolution:wyvern_core', A: 'bloodmagic:archmagebloodorb' })

  // blocks made by hand: eight in, eight out, with the price in the middle
  let ring = (n, id, edge, mid) => e.shaped(n + 'x ' + K + id, ['EEE', 'EME', 'EEE'], { E: edge, M: mid })
  ring(8, 'bark', 'botania:livingwood_log', 'mysticalagriculture:prudentium_essence'); ring(8, 'leaf', '#minecraft:leaves', 'mysticalagriculture:inferium_essence'); ring(8, 'blossom', 'minecraft:cherry_leaves', 'botania:mana_pearl')
  ring(8, 'crownglass', 'ae2:quartz_glass', 'botania:mana_diamond'); ring(8, 'crystal', 'minecraft:amethyst_block', 'ae2:fluix_block')
  ring(8, 'fang', 'minecraft:bone_block', 'bloodmagic:reinforcedslate'); ring(8, 'hide', 'minecraft:red_nether_bricks', 'bloodmagic:reinforcedslate'); ring(8, 'bloodcrystal', 'minecraft:nether_wart_block', 'bloodmagic:infusedslate')
  ring(4, 'petal', '#botania:petals', 'botania:mana_pearl')
  ring(8, 'trim', 'ars_nouveau:sourcestone_large_bricks', 'minecraft:gold_block'); ring(8, 'seam', 'ars_nouveau:sourcestone_large_bricks', 'ars_nouveau:source_gem_block'); ring(4, 'gem', 'ars_nouveau:source_gem', 'botania:mana_diamond')
  ring(8, 'cftrim', 'ae2:smooth_sky_stone_block', 'draconicevolution:draconium_ingot')
  e.shaped('16x ' + K + 'inlay', ['RBR', 'TNS', 'RDR'], { R: 'ae2:smooth_sky_stone_block', B: 'bloodmagic:infusedslate', T: 'botania:terrasteel_ingot', N: 'minecraft:nether_star', S: 'ars_nouveau:source_gem_block', D: 'draconicevolution:draconium_ingot' })

  // blocks made in an assembler
  let asm = (out, eu, items) => e.recipes.gtceu.assembler('sith:block/' + out.replace(/^\S+ /, '').split(':')[1]).itemInputs(items).itemOutputs(out).EUt(eu).duration(100)
  asm('8x ' + K + 'storm_line', 480, ['8x gtceu:black_large_metal_sheet', '4x gtceu:electrum_double_wire', '4x powah:steel_energized', '2x neoecoae:energized_crystal'])
  asm('8x ' + K + 'plasma', 1920, ['8x gtceu:black_large_metal_sheet', '8x powah:crystal_blazing', '4x ae2:sky_stone_block', '2x mekanism:ingot_refined_obsidian'])
  asm('4x ' + K + 'winding', 1920, ['4x gtceu:black_large_metal_sheet', '8x gtceu:annealed_copper_double_wire', '2x powah:steel_energized'])
  asm('2x ' + K + 'dlamp', 120, ['2x gtceu:yellow_large_metal_sheet', '2x minecraft:sea_lantern', '2x gtceu:steel_plate'])
  asm('4x ' + K + 'dline', 120, ['4x gtceu:yellow_large_metal_sheet', '2x powah:crystal_blazing', '4x gtceu:annealed_copper_double_wire'])
  // two casings of GregTech without a recipe of their own
  asm('2x gtceu:industrial_steam_casing', 120, ['2x gtceu:solid_machine_casing', '4x gtceu:gold_plate'])
  asm('2x gtceu:atomic_casing', 1920, ['gtceu:tungsten_steel_frame', '4x gtceu:tungsten_steel_plate', '2x mekanism:alloy_atomic'])

  // the tier blocks: each one is made from the one before it
  let motors = ['mv', 'hv', 'ev', 'iv'], steel = ['steel', 'stainless_steel', 'titanium', 'tungsten_steel'], bit = ['minecraft:diamond', 'powah:crystal_niotic', 'draconicevolution:draconium_ingot', 'draconicevolution:awakened_draconium_ingot']
  motors.forEach((v, i) => asm(K + 'drill_motor_' + (i + 1), 120 * Math.pow(4, i), [i ? K + 'drill_motor_' + i : 'gtceu:solid_machine_casing', G + v + '_electric_motor', '4x gtceu:' + steel[i] + '_plate', '2x ' + bit[i]]))
  let up = (id, first, corner, side) => corner.forEach((m, i) => e.shaped(K + id + '_' + (i + 1), ['CSC', 'SMS', 'CSC'], { C: m, S: side[i], M: i ? K + id + '_' + i : first }))
  up('slate_block', 'minecraft:polished_blackstone', ['blank', 'reinforced', 'infused', 'demon', 'ethereal'].map(s => 'bloodmagic:' + s + 'slate'), ['minecraft:redstone', 'minecraft:gold_ingot', 'evilcraft:dark_gem', 'botania:mana_diamond', 'botania:gaia_ingot'])
  up('rune_core', 'ars_nouveau:smooth_sourcestone', ['ars_nouveau:source_gem', 'ars_nouveau:manipulation_essence', 'ars_elemental:mark_of_mastery'], ['botania:manasteel_ingot', 'botania:elementium_ingot', 'ars_nouveau:source_gem_block'])

  // hatches for mana and source. An input hatch becomes an output hatch, and back
  let hatch = (kind, tank, gem, big) => {
    let id = (l, w) => K + l + kind + '_' + w + '_hatch'
    e.shaped(id('', 'input'), ['GTG', 'CHC', 'GGG'], { G: gem, T: tank, C: C('mv'), H: G + 'mv_machine_hull' }).id('sith:hatch/' + kind)
    e.shaped(id('large_', 'input'), ['BTB', 'CHC', 'BTB'], { B: big, T: id('', 'input'), C: C('ev'), H: G + 'ev_machine_hull' }).id('sith:hatch/large_' + kind)
    ;['', 'large_'].forEach(l => { e.shapeless(id(l, 'output'), [id(l, 'input')]); e.shapeless(id(l, 'input'), [id(l, 'output')]) })
  }
  hatch('mana', 'botania:mana_pool', 'botania:manasteel_ingot', 'botania:terrasteel_ingot')
  hatch('source', 'ars_nouveau:source_jar', 'ars_nouveau:source_gem', 'ars_nouveau:source_gem_block')

  // the two swords
  e.shaped(K + 'aspect_of_the_end', [' EP', 'ESE', 'CE '], { E: 'minecraft:ender_eye', P: 'botania:mana_pearl', S: 'minecraft:diamond_sword', C: 'powah:capacitor_basic_large' })
  e.smithing(K + 'aspect_of_the_void', 'minecraft:netherite_upgrade_smithing_template', K + 'aspect_of_the_end', 'draconicevolution:wyvern_core')
})

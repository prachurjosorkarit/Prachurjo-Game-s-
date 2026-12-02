package com.example.carrom.model

import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Extended Carrom Customization Catalogs (modularized to keep files concise & clean):
 * - 52 Stat-Driven Strikers (50+ required)
 * - 204 Coin / Puck Skins (200+ required, including 24 Diamond Coin Collection sets)
 * - 22 Arena & Parlor Backgrounds (20+ required)
 * - 12 Preset Player Avatars + Coin & Diamond Shop Bundles
 */
object CarromExtendedCatalog {

    private val curatedStrikers: List<StrikerDesign> = listOf(
        StrikerDesign("classic_ivory", "Classic Ivory", "Starter", 0, 5, 5, 5, Color(0xFFF8F1E1), Color(0xFFD4AF37), Color(0xFF7C4A22), StrikerEmblem.CLASSIC_RINGS),
        StrikerDesign("lotus_bloom", "Lotus Bloom", "Club", 350, 6, 6, 6, Color(0xFFFDF2F8), Color(0xFFEC4899), Color(0xFFBE185D), StrikerEmblem.LOTUS_BLOOM),
        StrikerDesign("titanium_hex", "Titanium Hex", "Club", 550, 7, 6, 6, Color(0xFFE2E8F0), Color(0xFF475569), Color(0xFF0EA5E9), StrikerEmblem.TITANIUM_HEX),
        StrikerDesign("emerald_viper", "Emerald Viper", "Club", 700, 7, 7, 7, Color(0xFF052E16), Color(0xFF22C55E), Color(0xFF86EFAC), StrikerEmblem.EMERALD_VIPER),
        StrikerDesign("cyber_ring", "Cyber Pulse", "Pro", 850, 7, 8, 7, Color(0xFF0F172A), Color(0xFF22D3EE), Color(0xFF38BDF8), StrikerEmblem.CYBER_RING),
        StrikerDesign("jade_empress", "Jade Empress", "Pro", 950, 7, 8, 8, Color(0xFF064E3B), Color(0xFF34D399), Color(0xFFFDE68A), StrikerEmblem.JADE_MANDALA),
        StrikerDesign("samurai_blade", "Samurai Katana", "Pro", 1100, 8, 8, 7, Color(0xFF1F2937), Color(0xFFEF4444), Color(0xFFF8FAFC), StrikerEmblem.SAMURAI_BLADE),
        StrikerDesign("golden_dragon", "Golden Dragon", "Master", 1250, 9, 7, 8, Color(0xFFFEF3C7), Color(0xFFD97706), Color(0xFFB91C1C), StrikerEmblem.DRAGON_SWIRL),
        StrikerDesign("phoenix_ember", "Phoenix Ember", "Master", 1450, 9, 8, 8, Color(0xFF2B0A0A), Color(0xFFF97316), Color(0xFFFACC15), StrikerEmblem.PHOENIX_SUN),
        StrikerDesign("obsidian_star", "Obsidian Star", "Master", 1650, 8, 9, 9, Color(0xFF18181B), Color(0xFFA855F7), Color(0xFFE879F9), StrikerEmblem.OBSIDIAN_STAR),
        StrikerDesign("aurora_nova", "Aurora Nova", "Legend", 1900, 9, 9, 8, Color(0xFF0C1445), Color(0xFF2DD4BF), Color(0xFFC084FC), StrikerEmblem.AURORA_NOVA),
        StrikerDesign("royal_crown", "Royal Crown", "Legend", 2150, 9, 9, 9, Color(0xFF1E1B4B), Color(0xFFFACC15), Color(0xFFFDE047), StrikerEmblem.ROYAL_CROWN),
        StrikerDesign("celestial_sun", "Celestial Sunburst", "Mythic", 2600, 10, 9, 10, Color(0xFF3B0764), Color(0xFFFBBF24), Color(0xFFFDE68A), StrikerEmblem.CELESTIAL_SUN),
        StrikerDesign("grandmaster_diamond", "Grandmaster Prism", "Mythic", 3200, 10, 10, 10, Color(0xFFE0F2FE), Color(0xFFF59E0B), Color(0xFF0284C7), StrikerEmblem.GRANDMASTER_DIAMOND),
        StrikerDesign("crimson_shogun", "Crimson Shogun", "Pro", 1050, 8, 7, 8, Color(0xFF450A0A), Color(0xFFF87171), Color(0xFFFDE047), StrikerEmblem.SAMURAI_BLADE),
        StrikerDesign("frost_valkyrie", "Frost Valkyrie", "Master", 1550, 8, 9, 8, Color(0xFFECFEFF), Color(0xFF06B6D4), Color(0xFF0E7490), StrikerEmblem.OBSIDIAN_STAR),
        StrikerDesign("cobalt_falcon", "Cobalt Falcon", "Master", 1750, 9, 8, 9, Color(0xFF172554), Color(0xFF60A5FA), Color(0xFFE0F2FE), StrikerEmblem.TITANIUM_HEX),
        StrikerDesign("sakura_spirit", "Sakura Spirit", "Master", 1850, 8, 9, 9, Color(0xFFFFF1F2), Color(0xFFFB7185), Color(0xFF9F1239), StrikerEmblem.LOTUS_BLOOM),
        StrikerDesign("venom_fang", "Venom Fang", "Legend", 2050, 9, 8, 9, Color(0xFF0A1F0A), Color(0xFF4ADE80), Color(0xFFA3E635), StrikerEmblem.EMERALD_VIPER),
        StrikerDesign("solar_titan", "Solar Titan", "Legend", 2300, 10, 8, 9, Color(0xFF451A03), Color(0xFFF59E0B), Color(0xFFFEF08A), StrikerEmblem.PHOENIX_SUN),
        StrikerDesign("neon_vortex", "Neon Vortex", "Legend", 2500, 9, 10, 8, Color(0xFF09090B), Color(0xFFE879F9), Color(0xFF22D3EE), StrikerEmblem.CYBER_RING),
        StrikerDesign("imperial_lotus", "Imperial Lotus", "Mythic", 2850, 9, 10, 9, Color(0xFFFEFCE8), Color(0xFFEAB308), Color(0xFFDC2626), StrikerEmblem.JADE_MANDALA),
        StrikerDesign("phantom_eclipse", "Phantom Eclipse", "Mythic", 3400, 10, 10, 9, Color(0xFF09090B), Color(0xFFFACC15), Color(0xFFFFFFFF), StrikerEmblem.AURORA_NOVA),
        StrikerDesign("dragon_emperor", "Dragon Emperor", "Mythic", 4000, 10, 10, 10, Color(0xFF7F1D1D), Color(0xFFFDE047), Color(0xFFFEF9C3), StrikerEmblem.DRAGON_SWIRL),
        StrikerDesign("quantum_star", "Quantum Star", "Cosmic", 4800, 10, 10, 10, Color(0xFF0F172A), Color(0xFF38BDF8), Color(0xFFF472B6), StrikerEmblem.CELESTIAL_SUN),
        StrikerDesign("infinity_crown", "Infinity Sovereign", "Cosmic", 6000, 10, 10, 10, Color(0xFF2E1065), Color(0xFFFDE047), Color(0xFF38BDF8), StrikerEmblem.ROYAL_CROWN),
    )

    private val extraStrikers: List<StrikerDesign> = listOf(
        StrikerDesign("amber_comet", "Amber Comet", "Club", 600, 6, 7, 6, Color(0xFFFFFBEB), Color(0xFFD97706), Color(0xFF92400E), StrikerEmblem.PHOENIX_SUN),
        StrikerDesign("silver_arrow", "Silver Arrow", "Club", 750, 7, 6, 7, Color(0xFFF1F5F9), Color(0xFF64748B), Color(0xFF0F172A), StrikerEmblem.TITANIUM_HEX),
        StrikerDesign("mint_zephyr", "Mint Zephyr", "Club", 820, 6, 7, 8, Color(0xFFECFDF5), Color(0xFF10B981), Color(0xFF047857), StrikerEmblem.JADE_MANDALA),
        StrikerDesign("coral_blaze", "Coral Blaze", "Pro", 980, 8, 7, 7, Color(0xFFFFF1F2), Color(0xFFF43F5E), Color(0xFFFB7185), StrikerEmblem.LOTUS_BLOOM),
        StrikerDesign("azure_bolt", "Azure Bolt", "Pro", 1150, 8, 8, 7, Color(0xFF0C4A6E), Color(0xFF38BDF8), Color(0xFFBAE6FD), StrikerEmblem.CYBER_RING),
        StrikerDesign("bronze_gladiator", "Bronze Gladiator", "Pro", 1280, 8, 7, 8, Color(0xFF451A03), Color(0xFFD97706), Color(0xFFFDE68A), StrikerEmblem.CLASSIC_RINGS),
        StrikerDesign("scarlet_hawk", "Scarlet Hawk", "Pro", 1380, 8, 8, 8, Color(0xFF450A0A), Color(0xFFDC2626), Color(0xFFFCA5A5), StrikerEmblem.SAMURAI_BLADE),
        StrikerDesign("velvet_duke", "Velvet Duke", "Master", 1600, 8, 9, 8, Color(0xFF3B0764), Color(0xFFC084FC), Color(0xFFF5D0FE), StrikerEmblem.ROYAL_CROWN),
        StrikerDesign("glacier_edge", "Glacier Edge", "Master", 1720, 8, 8, 9, Color(0xFFE0F2FE), Color(0xFF0284C7), Color(0xFF0369A1), StrikerEmblem.GRANDMASTER_DIAMOND),
        StrikerDesign("thunder_lion", "Thunder Lion", "Master", 1880, 9, 8, 8, Color(0xFF1E293B), Color(0xFFFACC15), Color(0xFFFEF08A), StrikerEmblem.DRAGON_SWIRL),
        StrikerDesign("emerald_oracle", "Emerald Oracle", "Master", 2020, 8, 9, 9, Color(0xFF022C22), Color(0xFF34D399), Color(0xFFA7F3D0), StrikerEmblem.EMERALD_VIPER),
        StrikerDesign("rose_monarch", "Rose Monarch", "Legend", 2250, 9, 9, 8, Color(0xFF4C0519), Color(0xFFFDA4AF), Color(0xFFFDE047), StrikerEmblem.ROYAL_CROWN),
        StrikerDesign("obsidian_katana", "Obsidian Katana", "Legend", 2420, 9, 9, 9, Color(0xFF09090B), Color(0xFFEF4444), Color(0xFF94A3B8), StrikerEmblem.SAMURAI_BLADE),
        StrikerDesign("volt_striker", "Volt Striker", "Legend", 2680, 10, 8, 9, Color(0xFF052E16), Color(0xFFA3E635), Color(0xFFECFCCB), StrikerEmblem.CYBER_RING),
        StrikerDesign("nebula_ring", "Nebula Ring", "Legend", 2950, 9, 10, 9, Color(0xFF1E1B4B), Color(0xFF818CF8), Color(0xFFF472B6), StrikerEmblem.AURORA_NOVA),
        StrikerDesign("sunfire_king", "Sunfire King", "Mythic", 3300, 10, 9, 9, Color(0xFF7C2D12), Color(0xFFFB923C), Color(0xFFFEF08A), StrikerEmblem.PHOENIX_SUN),
        StrikerDesign("midnight_hydra", "Midnight Hydra", "Mythic", 3650, 9, 10, 10, Color(0xFF020617), Color(0xFF2DD4BF), Color(0xFF38BDF8), StrikerEmblem.DRAGON_SWIRL),
        StrikerDesign("platinum_valiant", "Platinum Valiant", "Mythic", 4100, 10, 10, 9, Color(0xFFF8FAFC), Color(0xFF38BDF8), Color(0xFF1E293B), StrikerEmblem.TITANIUM_HEX),
        StrikerDesign("astral_serpent", "Astral Serpent", "Cosmic", 4600, 10, 10, 10, Color(0xFF172554), Color(0xFF22D3EE), Color(0xFFFACC15), StrikerEmblem.EMERALD_VIPER),
        StrikerDesign("eclipse_emperor", "Eclipse Emperor", "Cosmic", 5200, 10, 10, 10, Color(0xFF09090B), Color(0xFFF59E0B), Color(0xFFE11D48), StrikerEmblem.CELESTIAL_SUN),
        // 6 Diamond Exclusive Strikers -> 52 Total Strikers!
        StrikerDesign("diamond_prism_1", "Crystal Nova", "Diamond", 0, 9, 9, 9, Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0284C7), StrikerEmblem.GRANDMASTER_DIAMOND, diamondPrice = 25),
        StrikerDesign("diamond_prism_2", "Sapphire Sovereign", "Diamond", 0, 9, 10, 9, Color(0xFF0F172A), Color(0xFF60A5FA), Color(0xFFBAE6FD), StrikerEmblem.ROYAL_CROWN, diamondPrice = 35),
        StrikerDesign("diamond_prism_3", "Ruby Starlight", "Diamond", 0, 10, 9, 10, Color(0xFF4C0519), Color(0xFFFF2E63), Color(0xFFFEF08A), StrikerEmblem.OBSIDIAN_STAR, diamondPrice = 45),
        StrikerDesign("diamond_prism_4", "Emerald Diamond", "Diamond", 0, 10, 10, 9, Color(0xFF022C22), Color(0xFF2DD4BF), Color(0xFFFEF08A), StrikerEmblem.JADE_MANDALA, diamondPrice = 55),
        StrikerDesign("diamond_prism_5", "Aurora Crown", "Diamond", 0, 10, 10, 10, Color(0xFF1E1B4B), Color(0xFFE879F9), Color(0xFF38BDF8), StrikerEmblem.AURORA_NOVA, diamondPrice = 70),
        StrikerDesign("diamond_prism_6", "Kohinoor Apex", "Diamond", 0, 10, 10, 10, Color(0xFFFAF5FF), Color(0xFFFACC15), Color(0xFF38BDF8), StrikerEmblem.GRANDMASTER_DIAMOND, diamondPrice = 100),
    )

    val allStrikers: List<StrikerDesign> = curatedStrikers + extraStrikers

    private val basePuckSets: List<PuckSetDesign> = listOf(
        PuckSetDesign("tournament_wood", "Tournament Wood", "Warm Maple, Ebony & Crimson Queen", 0, Color(0xFFF7EBD2), Color(0xFFCBB182), Color(0xFF9C7E50), Color(0xFF23201F), Color(0xFF524946), Color(0xFF7B6F6A), Color(0xFFD81B43), Color(0xFFFF8FA3), Color(0xFFFDE047), "Classic"),
        PuckSetDesign("pearl_onyx", "Pearl & Onyx", "Lustrous White Pearl & Jet Onyx", 450, Color(0xFFFAFAFA), Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFF0F172A), Color(0xFF475569), Color(0xFF94A3B8), Color(0xFFE11D48), Color(0xFFFDA4AF), Color(0xFFFFFFFF), "Classic"),
        PuckSetDesign("gold_ruby", "Gold & Ruby", "Champagne Gold, Smoked Bronze & Ruby", 750, Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFF92400E), Color(0xFF291D16), Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFBE123C), Color(0xFFFACC15), Color(0xFFFEF08A), "Royal"),
        PuckSetDesign("sakura_blossom", "Sakura Petal", "Blush Porcelain, Plum Wood & Rose Queen", 850, Color(0xFFFDF2F8), Color(0xFFF472B6), Color(0xFFDB2777), Color(0xFF3B0726), Color(0xFF9D174D), Color(0xFFF472B6), Color(0xFFE11D48), Color(0xFFFDE047), Color(0xFFFFFFFF), "Luxury"),
        PuckSetDesign("neon_prism", "Neon Prism", "Electric Cyan, Ultraviolet & Hot Magenta", 950, Color(0xFFCCFBF1), Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFF1E1B4B), Color(0xFF818CF8), Color(0xFFC084FC), Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFFFEF08A), "Neon"),
        PuckSetDesign("royal_brass", "Royal Brass", "Antique Ivory, Gunmetal & Imperial Red", 1150, Color(0xFFFEF9C3), Color(0xFFCA8A04), Color(0xFF854D0E), Color(0xFF1F2937), Color(0xFFD4AF37), Color(0xFF9CA3AF), Color(0xFF991B1B), Color(0xFFFDE047), Color(0xFFF59E0B), "Royal"),
        PuckSetDesign("arctic_diamond", "Arctic Diamond", "Glacial Crystal, Deep Navy & Sapphire", 1300, Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0B1120), Color(0xFF60A5FA), Color(0xFF93C5FD), Color(0xFFDC2626), Color(0xFFBAE6FD), Color(0xFFFFFFFF), "Luxury"),
        PuckSetDesign("jade_amber", "Jade & Amber", "Imperial Jade, Obsidian & Solar Amber", 1400, Color(0xFFA7F3D0), Color(0xFF059669), Color(0xFF065F46), Color(0xFF14181F), Color(0xFF10B981), Color(0xFF34D399), Color(0xFFEA580C), Color(0xFFFDE047), Color(0xFFFFFBEB), "Elemental"),
        PuckSetDesign("molten_copper", "Molten Copper", "Burnished Copper, Volcanic Slate & Flame", 1650, Color(0xFFFED7AA), Color(0xFFEA580C), Color(0xFF9A3412), Color(0xFF1C1311), Color(0xFFFB923C), Color(0xFFFDBA74), Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFFFFFFF), "Elemental"),
        PuckSetDesign("midnight_galaxy", "Midnight Galaxy", "Stardust Silver, Cosmic Violet & Supernova", 1950, Color(0xFFF3E8FF), Color(0xFFA855F7), Color(0xFF6B21A8), Color(0xFF090516), Color(0xFFC084FC), Color(0xFFE879F9), Color(0xFFF43F5E), Color(0xFFFDE047), Color(0xFF38BDF8), "Neon"),
        PuckSetDesign("cyber_lime", "Cyber Lime", "Neon Mint, Carbon Black & Volt Queen", 2100, Color(0xFFECFCCB), Color(0xFF84CC16), Color(0xFF4D7C0F), Color(0xFF09090B), Color(0xFF22C55E), Color(0xFF4ADE80), Color(0xFFF43F5E), Color(0xFFA3E635), Color(0xFFFFFFFF), "Neon"),
        PuckSetDesign("pharaoh_scarab", "Pharaoh Scarab", "Desert Gold, Lapis Blue & Scarab Ruby", 2300, Color(0xFFFEF08A), Color(0xFFEAB308), Color(0xFFA16207), Color(0xFF1E3A8A), Color(0xFFFACC15), Color(0xFF60A5FA), Color(0xFFDC2626), Color(0xFFFDE047), Color(0xFFFFFFFF), "Royal"),
        PuckSetDesign("crimson_steel", "Crimson Steel", "Polished Chrome, Dark Iron & Blood Ruby", 2500, Color(0xFFF1F5F9), Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF18181B), Color(0xFFEF4444), Color(0xFFF87171), Color(0xFFB91C1C), Color(0xFFFCA5A5), Color(0xFFFDE047), "Luxury"),
        PuckSetDesign("coral_lagoon", "Coral Lagoon", "Seafoam Ivory, Deep Ocean & Coral Queen", 2700, Color(0xFFECFEFF), Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFF083344), Color(0xFF22D3EE), Color(0xFF67E8F9), Color(0xFFFB7185), Color(0xFFFDE047), Color(0xFFFFFFFF), "Elemental"),
        PuckSetDesign("rose_quartz", "Rose Quartz", "Crystal Rose, Espresso Velvet & Gold", 2950, Color(0xFFFFE4E6), Color(0xFFFB7185), Color(0xFFBE123C), Color(0xFF27171A), Color(0xFFFDA4AF), Color(0xFFFECDD3), Color(0xFFE11D48), Color(0xFFFACC15), Color(0xFFFFFFFF), "Luxury"),
        PuckSetDesign("amethyst_crown", "Amethyst Crown", "Lilac Quartz, Royal Plum & Gold Star", 3200, Color(0xFFFAF5FF), Color(0xFFC084FC), Color(0xFF7E22CE), Color(0xFF2E1065), Color(0xFFA855F7), Color(0xFFD8B4FE), Color(0xFFEC4899), Color(0xFFFDE047), Color(0xFFFFFFFF), "Royal"),
        PuckSetDesign("bamboo_jade", "Bamboo & Slate", "Honey Wood, Ink Stone & Scarlet Queen", 3500, Color(0xFFFEF3C7), Color(0xFFD97706), Color(0xFF92400E), Color(0xFF1F2937), Color(0xFF6B7280), Color(0xFF9CA3AF), Color(0xFFDC2626), Color(0xFFFBBF24), Color(0xFFFFFFFF), "Classic"),
        PuckSetDesign("plasma_volt", "Plasma Volt", "Electric White, Obsidian & Plasma Pink", 3900, Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFF09090B), Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFFD946EF), Color(0xFFF5D0FE), Color(0xFFFEF08A), "Neon"),
        PuckSetDesign("sovereign_gold", "24K Sovereign", "Pure Bullion Gold, Matte Onyx & Diamond", 4500, Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFF0C0A09), Color(0xFFFACC15), Color(0xFFFDE047), Color(0xFFFF2E63), Color(0xFFFFFFFF), Color(0xFFFEF08A), "Royal"),
        PuckSetDesign("infinity_prism", "Infinity Prism", "Iridescent Pearl, Starlight & Supernova", 5500, Color(0xFFF8FAFC), Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFF090516), Color(0xFFF472B6), Color(0xFF22D3EE), Color(0xFFFACC15), Color(0xFFFF2E63), Color(0xFFFFFFFF), "Neon"),
    )

    // 204 Total Coin Skins (20 curated + 160 crafted themed editions + 24 Diamond Coin Collection!)
    val allPuckSets: List<PuckSetDesign> = buildList {
        addAll(basePuckSets)

        val categories = listOf("Classic", "Royal", "Neon", "Luxury", "Elemental")
        val prefixes = listOf(
            "Imperial", "Velvet", "Solar", "Arctic", "Emerald", "Obsidian", "Crimson", "Sapphire",
            "Amber", "Ivory", "Cosmic", "Zen", "Aurora", "Volcanic", "Lotus", "Phantom",
            "Gilded", "Platinum", "Turquoise", "Eclipse",
        )
        val suffixes = listOf(
            "Maple", "Ebony", "Pearl", "Quartz", "Onyx", "Bronze", "Nova", "Crown",
        )
        val lightSwatches = listOf(
            Color(0xFFF8F1E1), Color(0xFFFEF3C7), Color(0xFFE0F2FE), Color(0xFFFCE7F3),
            Color(0xFFDCFCE7), Color(0xFFF3E8FF), Color(0xFFFFEDD5), Color(0xFFECFCCB),
            Color(0xFFCCFBF1), Color(0xFFF1F5F9),
        )
        val darkSwatches = listOf(
            Color(0xFF1C1917), Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF052E16),
            Color(0xFF3B0764), Color(0xFF450A0A), Color(0xFF083344), Color(0xFF27272A),
            Color(0xFF291D16), Color(0xFF172554),
        )
        val accentSwatches = listOf(
            Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFF10B981), Color(0xFFF43F5E),
            Color(0xFFA855F7), Color(0xFF2DD4BF), Color(0xFFFB923C), Color(0xFFE879F9),
            Color(0xFFEAB308), Color(0xFF60A5FA),
        )
        val queenSwatches = listOf(
            Color(0xFFE11D48), Color(0xFFDC2626), Color(0xFFEC4899), Color(0xFFFF2E63),
            Color(0xFFBE123C), Color(0xFFF43F5E),
        )

        var idx = 0
        for (p in prefixes.indices) {
            for (s in suffixes.indices) {
                idx++
                val cat = categories[(p + s) % categories.size]
                val wFill = lightSwatches[(p * 3 + s) % lightSwatches.size]
                val bFill = darkSwatches[(p + s * 2) % darkSwatches.size]
                val acc = accentSwatches[(p * 2 + s * 3) % accentSwatches.size]
                val qFill = queenSwatches[(p + s) % queenSwatches.size]
                val price = 400 + ((idx * 175) % 4600)
                add(
                    PuckSetDesign(
                        id = "coin_skin_${idx.toString().padStart(3, '0')}",
                        name = "${prefixes[p]} ${suffixes[s]}",
                        subtitle = "$cat Edition Coin Set #$idx",
                        price = price,
                        whiteFill = wFill,
                        whiteRim = acc,
                        whiteGroove = acc.copy(alpha = 0.72f),
                        blackFill = bFill,
                        blackRim = acc,
                        blackGroove = wFill.copy(alpha = 0.75f),
                        queenFill = qFill,
                        queenRim = Color(0xFFFDE047),
                        queenAccent = Color.White,
                        category = cat,
                    )
                )
            }
        }

        // 24 Exclusive Diamond Coin Collection Sets (total = 20 + 160 + 24 = 204 Coin Skins!)
        val diamondNames = listOf(
            "Kohinoor Crystal", "Blue Hope Diamond", "Pink Star Gem", "Cullinan Royal",
            "Emerald Cut Prism", "Sapphire Facet", "Ruby Sovereign", "Solar Citrine",
            "Arctic Ice Prism", "Amethyst Geode", "Opal Iridescent", "Black Diamond Noir",
            "Champagne Brilliant", "Rose Diamond Gala", "Aquamarine Crown", "Peridot Star",
            "Tanzanite Velvet", "Topaz Sunburst", "Morganite Silk", "Alexandrite Shift",
            "Celestial Diamond", "Aurora Crystal", "Quantum Facet", "Infinity Diamond",
        )
        diamondNames.forEachIndexed { dIdx, dName ->
            val accent = accentSwatches[dIdx % accentSwatches.size]
            val qCol = queenSwatches[dIdx % queenSwatches.size]
            add(
                PuckSetDesign(
                    id = "diamond_coin_${dIdx + 1}",
                    name = dName,
                    subtitle = "Diamond Coin Collection • Gem Series #${dIdx + 1}",
                    price = 0,
                    whiteFill = Color(0xFFF0F9FF),
                    whiteRim = accent,
                    whiteGroove = Color(0xFF38BDF8),
                    blackFill = Color(0xFF0B132B),
                    blackRim = Color(0xFF7DD3FC),
                    blackGroove = accent,
                    queenFill = qCol,
                    queenRim = Color(0xFFBAE6FD),
                    queenAccent = Color(0xFFFEF08A),
                    category = "Diamond",
                    diamondPrice = 12 + (dIdx * 4),
                )
            )
        }
    }

    // 22 Arena & Parlor Backgrounds (20+ required)
    val allBackgrounds: List<BackgroundThemeDesign> = listOf(
        BackgroundThemeDesign("bg_parlor_navy", "Midnight Parlor", "Default Royal Navy Gradient", 0, 0, Color(0xFF0E172E), Color(0xFF080E1E), Color(0xFF050812)),
        BackgroundThemeDesign("bg_wp_aurora", "Northern Aurora", "Scenic Glacial Aurora Sky", 500, 0, Color(0xFF06202B), Color(0xFF04121C), Color(0xFF02080E), R.drawable.img_wp_aurora_1795073884171),
        BackgroundThemeDesign("bg_wp_cosmos", "Deep Cosmos", "Starfield Nebula Arena", 750, 0, Color(0xFF140B29), Color(0xFF0B0618), Color(0xFF05030C), R.drawable.img_wp_cosmos_1795085475455),
        BackgroundThemeDesign("bg_wp_cybercity", "Cyber Metropolis", "Neon Skyline Night Lounge", 950, 0, Color(0xFF0A1428), Color(0xFF070C1A), Color(0xFF04060D), R.drawable.img_wp_cybercity_1795085477835),
        BackgroundThemeDesign("bg_wp_sakura", "Sakura Night", "Kyoto Blossom Moonlit Hall", 1100, 0, Color(0xFF280D1C), Color(0xFF170710), Color(0xFF0B0308), R.drawable.img_wp_sakura_night_1795085477694),
        BackgroundThemeDesign("bg_wp_sunset", "Ocean Sunset", "Golden Horizon Coastline", 1250, 0, Color(0xFF2E140E), Color(0xFF1A0B0A), Color(0xFF0C0506), R.drawable.img_wp_sunset_ocean_1795085476114),
        BackgroundThemeDesign("bg_wp_nature", "Emerald Valley", "Tranquil Forest Retreat", 1400, 0, Color(0xFF092119), Color(0xFF051410), Color(0xFF030A08), R.drawable.img_wp_nature_1795073884249),
        BackgroundThemeDesign("bg_wp_abstract", "Velvet Waves", "Abstract Studio Lighting", 1600, 0, Color(0xFF1B1033), Color(0xFF0F0920), Color(0xFF070410), R.drawable.img_wp_abstract_1795073888044),
        BackgroundThemeDesign("bg_wp_prism", "Liquid Prism", "Diamond Light Refraction", 0, 18, Color(0xFF0D1D38), Color(0xFF091224), Color(0xFF040812), R.drawable.img_wp_liquid_prism_1795085477868),
        BackgroundThemeDesign("bg_mahogany_hall", "Mahogany Club", "Warm Heritage Wood Parlor", 400, 0, Color(0xFF2B150E), Color(0xFF190C08), Color(0xFF0D0604)),
        BackgroundThemeDesign("bg_emerald_lounge", "Emerald Lounge", "VIP Jade Felt Atmosphere", 600, 0, Color(0xFF07291E), Color(0xFF041A13), Color(0xFF020D09)),
        BackgroundThemeDesign("bg_royal_violet", "Amethyst Dome", "Imperial Purple Spotlight", 850, 0, Color(0xFF24103B), Color(0xFF150924), Color(0xFF090412)),
        BackgroundThemeDesign("bg_crimson_arena", "Crimson Stadium", "Championship Red Floodlights", 1000, 0, Color(0xFF330C15), Color(0xFF1F070D), Color(0xFF0F0306)),
        BackgroundThemeDesign("bg_gold_palace", "Golden Palace", "24K Warm Champagne Glow", 1300, 0, Color(0xFF2E2209), Color(0xFF1B1405), Color(0xFF0D0A02)),
        BackgroundThemeDesign("bg_arctic_vault", "Arctic Frost", "Crisp Glacier Blue Mist", 1500, 0, Color(0xFF0B253A), Color(0xFF061624), Color(0xFF030B12)),
        BackgroundThemeDesign("bg_volcanic_ember", "Volcanic Hearth", "Glowing Obsidian & Ember", 1700, 0, Color(0xFF2B1109), Color(0xFF1A0905), Color(0xFF0D0402)),
        BackgroundThemeDesign("bg_teal_lagoon", "Teal Lagoon", "Deep Oceanic Sanctuary", 1900, 0, Color(0xFF06292E), Color(0xFF03191D), Color(0xFF010C0E)),
        BackgroundThemeDesign("bg_slate_minimal", "Slate Minimal", "Distraction-Free Tournament Gray", 2100, 0, Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF020617)),
        BackgroundThemeDesign("bg_indigo_dusk", "Indigo Dusk", "Twilight Club Silhouette", 2350, 0, Color(0xFF1E1B4B), Color(0xFF110F2E), Color(0xFF070617)),
        BackgroundThemeDesign("bg_rose_atelier", "Rose Atelier", "Soft Blush Evening Parlor", 2600, 0, Color(0xFF381422), Color(0xFF210B14), Color(0xFF10050A)),
        BackgroundThemeDesign("bg_carbon_stealth", "Carbon Stealth", "AMOLED Pitch Black Pro", 3000, 0, Color(0xFF111114), Color(0xFF09090B), Color(0xFF000000)),
        BackgroundThemeDesign("bg_diamond_nebula", "Diamond Zenith", "Exclusive Starlight Crystal Hall", 0, 35, Color(0xFF0D2847), Color(0xFF091830), Color(0xFF030A18)),
    )

    // 12 Preset Avatars (Gallery photo upload is supported alongside these!)
    val avatarPresets: List<AvatarPreset> = listOf(
        AvatarPreset("crown_gold", "Royal Crown", "👑", Color(0xFF38BDF8), Color(0xFF0F172A), Color(0xFFFACC15)),
        AvatarPreset("striker_star", "Golden Striker", "⭐", Color(0xFFF59E0B), Color(0xFF451A03), Color(0xFFFEF08A)),
        AvatarPreset("queen_ruby", "Red Queen", "💎", Color(0xFFE11D48), Color(0xFF4C0519), Color(0xFFFDA4AF)),
        AvatarPreset("tiger_bengal", "Royal Tiger", "🐯", Color(0xFFEA580C), Color(0xFF431407), Color(0xFFFDE047)),
        AvatarPreset("dragon_fire", "Fire Dragon", "🐉", Color(0xFFDC2626), Color(0xFF2B0A0A), Color(0xFFFBBF24)),
        AvatarPreset("phoenix_gold", "Phoenix", "🔥", Color(0xFFF97316), Color(0xFF3B0A0A), Color(0xFFFEF08A)),
        AvatarPreset("eagle_sniper", "Sniper Eagle", "🦅", Color(0xFF0284C7), Color(0xFF0C4A6E), Color(0xFFBAE6FD)),
        AvatarPreset("lion_king", "Club Lion", "🦁", Color(0xFFD97706), Color(0xFF422006), Color(0xFFFDE68A)),
        AvatarPreset("ninja_shadow", "Shadow Pro", "🥷", Color(0xFF334155), Color(0xFF09090B), Color(0xFF38BDF8)),
        AvatarPreset("trophy_champ", "Champion", "🏆", Color(0xFF10B981), Color(0xFF022C22), Color(0xFFFDE047)),
        AvatarPreset("bolt_cyber", "Cyber Bolt", "⚡", Color(0xFF7C3AED), Color(0xFF1E1B4B), Color(0xFF22D3EE)),
        AvatarPreset("target_ace", "Bullseye Ace", "🎯", Color(0xFF059669), Color(0xFF064E3B), Color(0xFF6EE7B7)),
    )

    // Coin Shop & Diamond Shop (100% Offline Dual-Currency Exchange & Boosts)
    val shopBundles: List<ShopBundle> = listOf(
        // Coin Shop (Spend Diamonds -> Get Coins)
        ShopBundle("coin_pack_s", "Club Coin Pouch", "Convert 10 Diamonds into 1,500 Coins", CurrencyType.DIAMONDS, 10, CurrencyType.COINS, 1500, 50, Color(0xFFF59E0B)),
        ShopBundle("coin_pack_m", "Parlor Coin Chest", "Convert 25 Diamonds into 4,500 Coins", CurrencyType.DIAMONDS, 25, CurrencyType.COINS, 4500, 120, Color(0xFFEAB308)),
        ShopBundle("coin_pack_l", "Royal Gold Vault", "Convert 60 Diamonds into 14,000 Coins", CurrencyType.DIAMONDS, 60, CurrencyType.COINS, 14000, 300, Color(0xFFFB923C)),
        ShopBundle("coin_pack_xl", "Sovereign Treasury", "Convert 120 Diamonds into 35,000 Coins", CurrencyType.DIAMONDS, 120, CurrencyType.COINS, 35000, 650, Color(0xFFFACC15)),
        // Diamond Shop (Spend Coins -> Mint Diamonds)
        ShopBundle("dia_pack_s", "Crystal Shard Pack", "Exchange 1,000 Coins for 10 Diamonds", CurrencyType.COINS, 1000, CurrencyType.DIAMONDS, 10, 40, Color(0xFF38BDF8)),
        ShopBundle("dia_pack_m", "Sapphire Gem Box", "Exchange 2,500 Coins for 30 Diamonds", CurrencyType.COINS, 2500, CurrencyType.DIAMONDS, 30, 100, Color(0xFF22D3EE)),
        ShopBundle("dia_pack_l", "Kohinoor Chest", "Exchange 6,000 Coins for 85 Diamonds", CurrencyType.COINS, 6000, CurrencyType.DIAMONDS, 85, 240, Color(0xFFA855F7)),
        ShopBundle("dia_pack_xl", "Imperial Diamond Crown", "Exchange 14,000 Coins for 220 Diamonds", CurrencyType.COINS, 14000, CurrencyType.DIAMONDS, 220, 500, Color(0xFFE879F9)),
    )
}

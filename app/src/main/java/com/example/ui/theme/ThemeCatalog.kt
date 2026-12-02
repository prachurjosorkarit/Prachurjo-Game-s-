package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class ThemeCategory(val label: String) {
    WHITE("White"),
    DARK("Dark"),
    GLASS("Glass"),
    NATURE("Nature"),
    WOODEN("Wooden"),
    COLORFUL("Colorful"),
    MINIMAL("Minimal")
}

data class AppThemePreset(
    val id: String,
    val name: String,
    val category: ThemeCategory,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val secondary: Color,
    val onBackground: Color,
    val onSurfaceVariant: Color,
    val border: Color,
    val isGlass: Boolean = false
)

/**
 * 105 genuinely distinct, free, unlocked theme presets across 7 categories.
 * Default theme is "premium_white" (#F7F8FC bg, #FFFFFF surface, #2563EB accent).
 */
object ThemeCatalog {

    val defaultTheme: AppThemePreset = AppThemePreset(
        id = "premium_white",
        name = "Premium White",
        category = ThemeCategory.WHITE,
        isDark = false,
        background = Color(0xFFF7F8FC),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFEEF2F8),
        primary = Color(0xFF2563EB),
        secondary = Color(0xFF3B82F6),
        onBackground = Color(0xFF171717),
        onSurfaceVariant = Color(0xFF858B98),
        border = Color(0xFFE9ECF2)
    )

    val allThemes: List<AppThemePreset> by lazy {
        buildList {
            // 1. WHITE (15 themes)
            add(defaultTheme)
            val whiteSpecs = listOf(
                Triple("porcelain_sky", "Porcelain Sky", 0xFF0284C7 to 0xFFF4F8FC),
                Triple("ivory_royal", "Ivory Royal", 0xFF1D4ED8 to 0xFFFAF9F5),
                Triple("alabaster_indigo", "Alabaster Indigo", 0xFF4F46E5 to 0xFFF6F6FB),
                Triple("cloud_emerald", "Cloud Emerald", 0xFF059669 to 0xFFF4FAF7),
                Triple("pearl_crimson", "Pearl Crimson", 0xFFDC2626 to 0xFFFCF6F6),
                Triple("chalk_amber", "Chalk Amber", 0xFFD97706 to 0xFFFCF9F2),
                Triple("snow_teal", "Snow Teal", 0xFF0D9488 to 0xFFF2FAFA),
                Triple("marble_slate", "Marble Slate", 0xFF334155 to 0xFFF5F6F8),
                Triple("silk_rose", "Silk Rose", 0xFFE11D48 to 0xFFFCF5F7),
                Triple("linen_bronze", "Linen Bronze", 0xFFB45309 to 0xFFFAF7F2),
                Triple("frost_cobalt", "Frost Cobalt", 0xFF1E40AF to 0xFFF2F6FC),
                Triple("milk_plum", "Milk Plum", 0xFF7C3AED to 0xFFF8F5FC),
                Triple("cream_olive", "Cream Olive", 0xFF4D7C0F to 0xFFF8FAF3),
                Triple("glacier_cyan", "Glacier Cyan", 0xFF0891B2 to 0xFFF1F9FB)
            )
            whiteSpecs.forEach { (id, name, pair) ->
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.WHITE,
                        isDark = false,
                        background = bg,
                        surface = Color(0xFFFFFFFF),
                        surfaceVariant = Color(
                            red = (bg.red * 0.96f),
                            green = (bg.green * 0.96f),
                            blue = (bg.blue * 0.97f),
                            alpha = 1f
                        ),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.8f),
                        onBackground = Color(0xFF16181D),
                        onSurfaceVariant = Color(0xFF6B7280),
                        border = Color(0xFFE5E8F0)
                    )
                )
            }

            // 2. DARK (15 themes)
            val darkSpecs = listOf(
                Triple("obsidian_blue", "Obsidian Blue", 0xFF3B82F6 to 0xFF0B0F19),
                Triple("midnight_gold", "Midnight Gold", 0xFFF59E0B to 0xFF0E1016),
                Triple("carbon_emerald", "Carbon Emerald", 0xFF10B981 to 0xFF0B1310),
                Triple("void_crimson", "Void Crimson", 0xFFEF4444 to 0xFF130B0D),
                Triple("graphite_cyan", "Graphite Cyan", 0xFF06B6D4 to 0xFF0C1216),
                Triple("eclipse_violet", "Eclipse Violet", 0xFF8B5CF6 to 0xFF100C18),
                Triple("onyx_amber", "Onyx Amber", 0xFFFB923C to 0xFF14110E),
                Triple("slate_cobalt", "Slate Cobalt", 0xFF60A5FA to 0xFF111827),
                Triple("nocturne_teal", "Nocturne Teal", 0xFF14B8A6 to 0xFF091414),
                Triple("velvet_rose", "Velvet Rose", 0xFFF43F5E to 0xFF160D12),
                Triple("charcoal_lime", "Charcoal Lime", 0xFF84CC16 to 0xFF11140E),
                Triple("abyss_indigo", "Abyss Indigo", 0xFF6366F1 to 0xFF0B0D1D),
                Triple("smoke_silver", "Smoke Silver", 0xFF94A3B8 to 0xFF121417),
                Triple("phantom_mint", "Phantom Mint", 0xFF34D399 to 0xFF0A1412),
                Triple("pitch_copper", "Pitch Copper", 0xFFD97706 to 0xFF120E0B)
            )
            darkSpecs.forEach { (id, name, pair) ->
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.DARK,
                        isDark = true,
                        background = bg,
                        surface = Color(
                            red = (bg.red + 0.055f).coerceAtMost(1f),
                            green = (bg.green + 0.055f).coerceAtMost(1f),
                            blue = (bg.blue + 0.065f).coerceAtMost(1f),
                            alpha = 1f
                        ),
                        surfaceVariant = Color(
                            red = (bg.red + 0.10f).coerceAtMost(1f),
                            green = (bg.green + 0.10f).coerceAtMost(1f),
                            blue = (bg.blue + 0.12f).coerceAtMost(1f),
                            alpha = 1f
                        ),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.78f),
                        onBackground = Color(0xFFF3F4F6),
                        onSurfaceVariant = Color(0xFF9CA3AF),
                        border = Color(0xFF262D3B)
                    )
                )
            }

            // 3. GLASS (15 themes — subtle translucent surface tints, crisp readability)
            val glassSpecs = listOf(
                Triple("aero_ice", "Aero Ice Glass", 0xFF2563EB to 0xFFEDF4FF),
                Triple("crystal_mist", "Crystal Mist", 0xFF0284C7 to 0xFFEAF6FA),
                Triple("frost_lavender", "Frost Lavender", 0xFF6D28D9 to 0xFFF1EEFC),
                Triple("pearl_mint_glass", "Pearl Mint Glass", 0xFF059669 to 0xFFEAF9F2),
                Triple("rose_quartz_glass", "Rose Quartz Glass", 0xFFDB2777 to 0xFFFCEEF5),
                Triple("sunlit_prism", "Sunlit Prism", 0xFFD97706 to 0xFFFCF4E6),
                Triple("arctic_halo", "Arctic Halo", 0xFF0891B2 to 0xFFE8F7FA),
                Triple("silver_veil", "Silver Veil", 0xFF475569 to 0xFFEEF1F6),
                Triple("midnight_frost", "Midnight Frost", 0xFF38BDF8 to 0xFF0F172A),
                Triple("sapphire_pane", "Sapphire Pane", 0xFF60A5FA to 0xFF101935),
                Triple("amethyst_pane", "Amethyst Pane", 0xFFA78BFA to 0xFF18112B),
                Triple("jade_glass", "Jade Glass", 0xFF34D399 to 0xFF0D211B),
                Triple("ruby_smoke_glass", "Ruby Smoke Glass", 0xFFFB7185 to 0xFF221118),
                Triple("amber_smoke_glass", "Amber Smoke Glass", 0xFFFBBF24 to 0xFF211A0E),
                Triple("cobalt_aurora", "Cobalt Aurora", 0xFF2DD4BF to 0xFF0D1D2B)
            )
            glassSpecs.forEachIndexed { idx, (id, name, pair) ->
                val dark = idx >= 8
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.GLASS,
                        isDark = dark,
                        background = bg,
                        surface = if (dark) Color(0xFF1E293B).copy(alpha = 0.86f) else Color(0xFFFFFFFF).copy(alpha = 0.88f),
                        surfaceVariant = if (dark) Color(0xFF2A3852).copy(alpha = 0.78f) else accent.copy(alpha = 0.08f),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.75f),
                        onBackground = if (dark) Color(0xFFF8FAFC) else Color(0xFF111827),
                        onSurfaceVariant = if (dark) Color(0xFFA6B4C8) else Color(0xFF5B6474),
                        border = if (dark) Color(0xFF475569).copy(alpha = 0.55f) else Color(0xFFFFFFFF),
                        isGlass = true
                    )
                )
            }

            // 4. NATURE (15 themes)
            val natureSpecs = listOf(
                Triple("sundarbans_leaf", "Sundarbans Leaf", 0xFF15803D to 0xFFF2F8F3),
                Triple("padma_breeze", "Padma Breeze", 0xFF0369A1 to 0xFFF0F7FB),
                Triple("sylhet_tea", "Sylhet Tea Garden", 0xFF2E7D32 to 0xFFF4F9F0),
                Triple("meadow_sage", "Meadow Sage", 0xFF3F6212 to 0xFFF6F8F1),
                Triple("coral_reef", "Coral Reef", 0xFF0F766E to 0xFFF0FAFA),
                Triple("sahara_dune", "Sahara Dune", 0xFFB45309 to 0xFFFAF5EC),
                Triple("alpine_pine", "Alpine Pine", 0xFF047857 to 0xFF0C1A15),
                Triple("monsoon_mist", "Monsoon Mist", 0xFF0E7490 to 0xFFF1F6F8),
                Triple("cherry_blossom", "Cherry Blossom", 0xFFBE185D to 0xFFFCF3F6),
                Triple("bamboo_grove", "Bamboo Grove", 0xFF4D7C0F to 0xFFF4F8EE),
                Triple("autumn_maple", "Autumn Maple", 0xFFC2410C to 0xFFFCF4EE),
                Triple("ocean_trench", "Ocean Trench", 0xFF0EA5E9 to 0xFF0A1622),
                Triple("moss_stone", "Moss Stone", 0xFF16A34A to 0xFF111913),
                Triple("lavender_hill", "Lavender Hill", 0xFF6D28D9 to 0xFFF5F3FA),
                Triple("sunrise_valley", "Sunrise Valley", 0xFFEA580C to 0xFFFCF6F0)
            )
            natureSpecs.forEach { (id, name, pair) ->
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                val dark = (bg.red + bg.green + bg.blue) < 0.8f
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.NATURE,
                        isDark = dark,
                        background = bg,
                        surface = if (dark) Color(0xFF16241E) else Color(0xFFFFFFFF),
                        surfaceVariant = if (dark) Color(0xFF1F332A) else Color(0xFFEDF3EE),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.8f),
                        onBackground = if (dark) Color(0xFFECFDF5) else Color(0xFF142018),
                        onSurfaceVariant = if (dark) Color(0xFF9FB5A8) else Color(0xFF5D6E62),
                        border = if (dark) Color(0xFF284035) else Color(0xFFDFE8E1)
                    )
                )
            }

            // 5. WOODEN (15 themes — classic handcrafted board game woods)
            val woodenSpecs = listOf(
                Triple("birch_parlor", "Birch Parlor", 0xFF92400E to 0xFFFAF5EC),
                Triple("walnut_atelier", "Walnut Atelier", 0xFFD97706 to 0xFF1C1410),
                Triple("teak_craft", "Teak Craft", 0xFF9A3412 to 0xFFF9F2EA),
                Triple("mahogany_club", "Mahogany Club", 0xFFF59E0B to 0xFF21120E),
                Triple("maple_cream", "Maple Cream", 0xFF78350F to 0xFFFBF7F0),
                Triple("oak_heritage", "Oak Heritage", 0xFF854D0E to 0xFFF6F1E6),
                Triple("rosewood_royal", "Rosewood Royal", 0xFFE11D48 to 0xFF221215),
                Triple("cedar_warmth", "Cedar Warmth", 0xFFB45309 to 0xFFFAF3EB),
                Triple("ebony_carrom", "Ebony Carrom", 0xFFFB923C to 0xFF151210),
                Triple("sandalwood_gold", "Sandalwood Gold", 0xFFA16207 to 0xFFFAF6EB),
                Triple("chestnut_den", "Chestnut Den", 0xFFD97706 to 0xFF1F1612),
                Triple("ashwood_modern", "Ashwood Modern", 0xFF57534E to 0xFFF5F3EF),
                Triple("cherry_table", "Cherry Table", 0xFFB91C1C to 0xFFFAF2F0),
                Triple("bamboo_table", "Bamboo Table", 0xFF65A30D to 0xFFF8F6EC),
                Triple("espresso_lounge", "Espresso Lounge", 0xFFEAB308 to 0xFF17120E)
            )
            woodenSpecs.forEach { (id, name, pair) ->
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                val dark = (bg.red + bg.green + bg.blue) < 0.8f
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.WOODEN,
                        isDark = dark,
                        background = bg,
                        surface = if (dark) Color(0xFF291E18) else Color(0xFFFFFDF9),
                        surfaceVariant = if (dark) Color(0xFF382920) else Color(0xFFF2E8D8),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.82f),
                        onBackground = if (dark) Color(0xFFFAF3E8) else Color(0xFF241A13),
                        onSurfaceVariant = if (dark) Color(0xFFC2B2A3) else Color(0xFF78685A),
                        border = if (dark) Color(0xFF443328) else Color(0xFFE7DAC6)
                    )
                )
            }

            // 6. COLORFUL (15 themes)
            val colorfulSpecs = listOf(
                Triple("cobalt_pop", "Cobalt Pop", 0xFF2563EB to 0xFFEEF4FF),
                Triple("tangerine_spark", "Tangerine Spark", 0xFFEA580C to 0xFFFFF4ED),
                Triple("magenta_pulse", "Magenta Pulse", 0xFFDB2777 to 0xFFFDF0F6),
                Triple("emerald_vivid", "Emerald Vivid", 0xFF059669 to 0xFFECFDF5),
                Triple("violet_bloom", "Violet Bloom", 0xFF7C3AED to 0xFFF3EEFF),
                Triple("sunburst_gold", "Sunburst Gold", 0xFFCA8A04 to 0xFFFEFCE8),
                Triple("turquoise_wave", "Turquoise Wave", 0xFF0D9488 to 0xFFECFDFB),
                Triple("crimson_arena", "Crimson Arena", 0xFFDC2626 to 0xFFFEF0F0),
                Triple("indigo_electric", "Indigo Electric", 0xFF4338CA to 0xFFEEF0FF),
                Triple("lime_arcade", "Lime Arcade", 0xFF65A30D to 0xFFF4FCE8),
                Triple("coral_fiesta", "Coral Fiesta", 0xFFE11D48 to 0xFFFFF1F3),
                Triple("cyan_neon_dark", "Cyan Neon", 0xFF22D3EE to 0xFF0B1420),
                Triple("magenta_neon_dark", "Fuchsia Neon", 0xFFE879F9 to 0xFF190C21),
                Triple("gold_trophy_dark", "Championship Gold", 0xFFFACC15 to 0xFF181409),
                Triple("emerald_arena_dark", "Emerald Arena", 0xFF34D399 to 0xFF0A1B14)
            )
            colorfulSpecs.forEach { (id, name, pair) ->
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                val dark = (bg.red + bg.green + bg.blue) < 0.8f
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.COLORFUL,
                        isDark = dark,
                        background = bg,
                        surface = if (dark) Color(0xFF182032) else Color(0xFFFFFFFF),
                        surfaceVariant = if (dark) Color(0xFF232F47) else accent.copy(alpha = 0.09f),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.82f),
                        onBackground = if (dark) Color(0xFFF8FAFC) else Color(0xFF18181B),
                        onSurfaceVariant = if (dark) Color(0xFFA1AFC4) else Color(0xFF64748B),
                        border = if (dark) Color(0xFF2F3C56) else accent.copy(alpha = 0.22f)
                    )
                )
            }

            // 7. MINIMAL (15 themes)
            val minimalSpecs = listOf(
                Triple("swiss_mono", "Swiss Mono", 0xFF18181B to 0xFFFAFAFA),
                Triple("editorial_ink", "Editorial Ink", 0xFF0F172A to 0xFFF8FAFC),
                Triple("paper_graphite", "Paper Graphite", 0xFF3F3F46 to 0xFFF4F4F5),
                Triple("nordic_stone", "Nordic Stone", 0xFF475569 to 0xFFF5F6F7),
                Triple("architect_blue", "Architect Blue", 0xFF1E3A8A to 0xFFF9FAFB),
                Triple("zen_sand", "Zen Sand", 0xFF57534E to 0xFFF7F5F2),
                Triple("studio_gray", "Studio Gray", 0xFF27272A to 0xFFF2F3F5),
                Triple("warm_clay", "Warm Clay", 0xFF7C2D12 to 0xFFFAF7F5),
                Triple("cool_steel", "Cool Steel", 0xFF334155 to 0xFFF3F6F9),
                Triple("ink_dark_mono", "Ink Dark Mono", 0xFFE4E4E7 to 0xFF09090B),
                Triple("matte_obsidian", "Matte Obsidian", 0xFFCBD5E1 to 0xFF0F1115),
                Triple("zinc_quiet", "Zinc Quiet", 0xFFA1A1AA to 0xFF141417),
                Triple("carbon_blueprint", "Carbon Blueprint", 0xFF60A5FA to 0xFF0D1117),
                Triple("chalkboard_minimal", "Chalkboard Minimal", 0xFFF8FAFC to 0xFF16191D),
                Triple("silver_minimal", "Silver Minimal", 0xFF1D4ED8 to 0xFFF6F7F9)
            )
            minimalSpecs.forEach { (id, name, pair) ->
                val accent = Color(pair.first)
                val bg = Color(pair.second)
                val dark = (bg.red + bg.green + bg.blue) < 0.8f
                add(
                    AppThemePreset(
                        id = id,
                        name = name,
                        category = ThemeCategory.MINIMAL,
                        isDark = dark,
                        background = bg,
                        surface = if (dark) Color(0xFF18181B) else Color(0xFFFFFFFF),
                        surfaceVariant = if (dark) Color(0xFF27272A) else Color(0xFFECEEF2),
                        primary = accent,
                        secondary = accent.copy(alpha = 0.72f),
                        onBackground = if (dark) Color(0xFFFAFAFA) else Color(0xFF111111),
                        onSurfaceVariant = if (dark) Color(0xFFA1A1AA) else Color(0xFF71717A),
                        border = if (dark) Color(0xFF27272A) else Color(0xFFE4E4E7)
                    )
                )
            }
        }
    }

    fun findById(id: String): AppThemePreset =
        allThemes.firstOrNull { it.id == id } ?: defaultTheme
}

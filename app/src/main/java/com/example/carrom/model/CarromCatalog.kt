package com.example.carrom.model

import androidx.compose.ui.graphics.Color
import com.example.R

enum class BoardFinishPattern {
    WOOD_GRAIN,
    ROYAL_INLAY,
    EMERALD_FELT,
    CYBER_GRID,
    SANDALWOOD,
    SAPPHIRE_SILK,
    BAMBOO_SLATS,
    VELVET_ROYAL,
    MARBLE_VEINS,
    SAKURA_PETALS,
    ARCTIC_CRYSTAL,
    LAVA_FORGE,
}

data class BoardDesign(
    val id: String,
    val name: String,
    val subtitle: String,
    val price: Int,
    val frameOuter: Color,
    val frameInner: Color,
    val frameAccent: Color,
    val surfaceLight: Color,
    val surfaceDark: Color,
    val lineColor: Color,
    val accentRed: Color,
    val pocketRing: Color,
    val pattern: BoardFinishPattern,
    val diamondPrice: Int = 0,
)

enum class StrikerEmblem {
    CLASSIC_RINGS,
    DRAGON_SWIRL,
    ROYAL_CROWN,
    CYBER_RING,
    LOTUS_BLOOM,
    PHOENIX_SUN,
    TITANIUM_HEX,
    OBSIDIAN_STAR,
    JADE_MANDALA,
    GRANDMASTER_DIAMOND,
    AURORA_NOVA,
    SAMURAI_BLADE,
    EMERALD_VIPER,
    CELESTIAL_SUN,
}

data class StrikerDesign(
    val id: String,
    val name: String,
    val tier: String,
    val price: Int,
    val force: Int,
    val aim: Int,
    val glide: Int,
    val baseColor: Color,
    val rimColor: Color,
    val accentColor: Color,
    val emblem: StrikerEmblem,
    val diamondPrice: Int = 0,
) {
    val maxSpeedMultiplier: Float
        get() = 0.88f + (force * 0.032f)

    val aimLengthFactor: Float
        get() = 0.28f + (aim * 0.058f)

    val frictionBonus: Float
        get() = 1f - (glide * 0.012f)
}

data class PuckSetDesign(
    val id: String,
    val name: String,
    val subtitle: String,
    val price: Int,
    val whiteFill: Color,
    val whiteRim: Color,
    val whiteGroove: Color,
    val blackFill: Color,
    val blackRim: Color,
    val blackGroove: Color,
    val queenFill: Color,
    val queenRim: Color,
    val queenAccent: Color,
    val category: String = "Classic",
    val diamondPrice: Int = 0,
) {
    val isDiamondCollection: Boolean get() = diamondPrice > 0 || category == "Diamond"
}

data class TrailFxDesign(
    val id: String,
    val name: String,
    val subtitle: String,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val sparkColor: Color,
    val isRainbow: Boolean = false,
)

data class BackgroundThemeDesign(
    val id: String,
    val name: String,
    val subtitle: String,
    val price: Int,
    val diamondPrice: Int = 0,
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val drawableRes: Int? = null,
)

data class AvatarPreset(
    val id: String,
    val name: String,
    val symbol: String,
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color,
)

data class TrickShotCoinSpec(
    val type: PieceType,
    val x: Float,
    val y: Float,
)

data class TrickShotChallenge(
    val id: String,
    val levelNumber: Int,
    val title: String,
    val objective: String,
    val maxShots: Int,
    val rewardCoins: Int,
    val rewardDiamonds: Int = 5,
    val coins: List<TrickShotCoinSpec>,
    val accentColor: Color,
)

data class CareerStageSpec(
    val stageNumber: Int,
    val title: String,
    val tierName: String,
    val ruleSet: CarromRuleSet,
    val difficulty: AiDifficulty,
    val rewardCoins: Int,
    val rewardDiamonds: Int,
    val accentColor: Color,
)

enum class AiDifficulty(
    val id: String,
    val label: String,
    val bnLabel: String,
    val subtitle: String,
    val entryFee: Int,
    val winReward: Int,
    val diamondReward: Int,
    val aimErrorDeg: Float,
    val powerVariance: Float,
    val skillWeight: Float,
    val badgeColor: Color,
) {
    BEGINNER("beginner", "Beginner", "নবিশ", "Gentle starter warm-up", 0, 120, 2, 6.5f, 0.17f, 0.45f, Color(0xFF34D399)),
    EASY("easy", "Easy", "সহজ", "Relaxed club table", 50, 220, 3, 4.4f, 0.13f, 0.62f, Color(0xFF10B981)),
    MEDIUM("medium", "Medium", "মাঝারি", "Balanced tactical play", 100, 400, 5, 2.6f, 0.09f, 0.78f, Color(0xFF38BDF8)),
    HARD("hard", "Hard", "কঠিন", "Sharp cuts & Queen hunting", 250, 750, 8, 1.45f, 0.055f, 0.89f, Color(0xFFF59E0B)),
    EXPERT("expert", "Expert", "বিশেষজ্ঞ", "Bank rebounds & safety shots", 450, 1300, 14, 0.78f, 0.032f, 0.96f, Color(0xFFA855F7)),
    MASTER("master", "Master", "মাস্টার", "Laser precision Grandmaster", 700, 2200, 25, 0.35f, 0.018f, 1.0f, Color(0xFFE11D48));

    companion object {
        fun fromId(id: String): AiDifficulty = when (id.lowercase()) {
            "rookie", "beginner" -> BEGINNER
            "easy" -> EASY
            "club", "medium" -> MEDIUM
            "hard" -> HARD
            "pro", "expert" -> EXPERT
            "grandmaster", "master" -> MASTER
            else -> MEDIUM
        }
    }
}

enum class TournamentFormat(val label: String, val bnLabel: String) {
    FOUR_PLAYER("4-Player Bracket", "৪ প্লেয়ার ব্র্যাকেট"),
    EIGHT_PLAYER("8-Player Bracket", "৮ প্লেয়ার ব্র্যাকেট"),
    SIXTEEN_PLAYER("16-Player Bracket", "১৬ প্লেয়ার ব্র্যাকেট"),
    KNOCKOUT("Knockout Cup", "নকআউট কাপ"),
    LEAGUE("League Series", "লিগ সিরিজ"),
    CHAMPIONSHIP("World Championship", "বিশ্ব চ্যাম্পিয়নশিপ"),
}

data class TournamentCup(
    val id: String,
    val name: String,
    val subtitle: String,
    val format: TournamentFormat,
    val playersCount: Int,
    val entryFee: Int,
    val prizeCoins: Int,
    val prizeDiamonds: Int,
    val rounds: List<Pair<String, AiDifficulty>>,
    val accentColor: Color,
    val trophyTitle: String,
)

data class ShopBundle(
    val id: String,
    val title: String,
    val subtitle: String,
    val currencyCost: CurrencyType,
    val price: Int,
    val rewardCurrency: CurrencyType,
    val rewardAmount: Int,
    val bonusXp: Int = 0,
    val accentColor: Color,
)

data class OfflineLeaderboardEntry(
    val name: String,
    val rankTitle: String,
    val xp: Int,
    val wins: Int,
    val winRate: Int,
    val isPlayer: Boolean = false,
)

object CarromCatalog {

    // 32 Custom Luxury & Themed Carrom Boards (30+ required)
    val boards: List<BoardDesign> = listOf(
        BoardDesign("classic_rosewood", "Tournament Rosewood", "Official Championship Birch & Rosewood", 0, Color(0xFF2B1710), Color(0xFF4A281C), Color(0xFFD4AF37), Color(0xFFF3DEC0), Color(0xFFE5C79B), Color(0xFF2A1C15), Color(0xFFC81E3A), Color(0xFFB8860B), BoardFinishPattern.WOOD_GRAIN),
        BoardDesign("royal_mahogany", "Royal Mahogany", "Hand-rubbed Mahogany with 24K Inlay", 500, Color(0xFF240B0C), Color(0xFF53181B), Color(0xFFF5C84C), Color(0xFFEFD6B0), Color(0xFFDCBA86), Color(0xFF3A1214), Color(0xFFD91E36), Color(0xFFE5B84B), BoardFinishPattern.ROYAL_INLAY),
        BoardDesign("emerald_club", "Emerald Club", "Private Parlor Walnut & Emerald Felt", 800, Color(0xFF16100B), Color(0xFF332318), Color(0xFFD4AF37), Color(0xFF115E48), Color(0xFF0B4434), Color(0xFFE6C87A), Color(0xFFF43F5E), Color(0xFFD4AF37), BoardFinishPattern.EMERALD_FELT),
        BoardDesign("ivory_sandalwood", "Ivory Sandalwood", "Sunlit Pale Cream & Terracotta Trim", 950, Color(0xFF422818), Color(0xFF70462A), Color(0xFFF3D5A5), Color(0xFFFBF3E4), Color(0xFFEEE0C5), Color(0xFF5B341E), Color(0xFFD94826), Color(0xFFC28E46), BoardFinishPattern.SANDALWOOD),
        BoardDesign("obsidian_neon", "Obsidian Cyber", "Matte Carbon Slate with Neon Cyan Lines", 1150, Color(0xFF0A0D14), Color(0xFF172033), Color(0xFF38BDF8), Color(0xFF161D2C), Color(0xFF0E1420), Color(0xFF38BDF8), Color(0xFFFF2E63), Color(0xFF22D3EE), BoardFinishPattern.CYBER_GRID),
        BoardDesign("bamboo_zen", "Bamboo Zen", "Warm Honey Bamboo with Forest Accent", 1300, Color(0xFF1F2B1D), Color(0xFF374C33), Color(0xFFA3E635), Color(0xFFE7D3A2), Color(0xFFD7BC7E), Color(0xFF233820), Color(0xFFDC2626), Color(0xFF84CC16), BoardFinishPattern.BAMBOO_SLATS),
        BoardDesign("midnight_sapphire", "Midnight Sapphire", "Deep Indigo Lounge & Silver Filigree", 1450, Color(0xFF091024), Color(0xFF19284C), Color(0xFF93C5FD), Color(0xFF162544), Color(0xFF0F1B33), Color(0xFFBFDBFE), Color(0xFFFB7185), Color(0xFF60A5FA), BoardFinishPattern.SAPPHIRE_SILK),
        BoardDesign("sakura_silk", "Sakura Blossom", "Kyoto Cherry Wood & Blush Silk Finish", 1600, Color(0xFF33111E), Color(0xFF5D1D36), Color(0xFFF9A8D4), Color(0xFFFCE7F3), Color(0xFFFBCFE8), Color(0xFF831843), Color(0xFFBE123C), Color(0xFFF472B6), BoardFinishPattern.SAKURA_PETALS),
        BoardDesign("arctic_crystal", "Arctic Crystal", "Frosted Glacial Glass & Titanium Frame", 1800, Color(0xFF0F1E2E), Color(0xFF1E3A5F), Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF0C4A6E), Color(0xFFE11D48), Color(0xFF38BDF8), BoardFinishPattern.ARCTIC_CRYSTAL),
        BoardDesign("pharaoh_marble", "Pharaoh Marble", "Imperial White Carrara Marble & Gold Veins", 2000, Color(0xFF1C160C), Color(0xFF423217), Color(0xFFFACC15), Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFF92400E), Color(0xFFB91C1C), Color(0xFFF59E0B), BoardFinishPattern.MARBLE_VEINS),
        BoardDesign("crimson_velvet", "Grandmaster Velvet", "Imperial Crimson Arena & Burnished Gold", 2300, Color(0xFF1A070A), Color(0xFF3E0F17), Color(0xFFFACC15), Color(0xFF5E1622), Color(0xFF420D16), Color(0xFFFDE68A), Color(0xFFFACC15), Color(0xFFF59E0B), BoardFinishPattern.VELVET_ROYAL),
        BoardDesign("lava_obsidian", "Volcanic Forge", "Basalt Obsidian & Molten Amber Inlay", 2700, Color(0xFF140907), Color(0xFF36140C), Color(0xFFFB923C), Color(0xFF231512), Color(0xFF140B09), Color(0xFFFB923C), Color(0xFFFACC15), Color(0xFFF97316), BoardFinishPattern.LAVA_FORGE),
        BoardDesign("sahara_dunes", "Sahara Gold", "Warm Desert Sandstone & Bronze Frame", 2900, Color(0xFF3B2410), Color(0xFF6B421D), Color(0xFFFBBF24), Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFF78350F), Color(0xFFDC2626), Color(0xFFD97706), BoardFinishPattern.SANDALWOOD),
        BoardDesign("amethyst_royal", "Amethyst Palace", "Velvet Violet Lounge & Platinum Trim", 3200, Color(0xFF1A0B2E), Color(0xFF3B1A63), Color(0xFFD8B4FE), Color(0xFF2E1065), Color(0xFF1E0A42), Color(0xFFE9D5FF), Color(0xFFF472B6), Color(0xFFC084FC), BoardFinishPattern.VELVET_ROYAL),
        BoardDesign("ocean_pearl", "Ocean Pearl", "Deep Teal Lagoon & Seafoam Inlay", 3500, Color(0xFF062329), Color(0xFF0D444F), Color(0xFF5EEAD4), Color(0xFFCCFBF1), Color(0xFF99F6E4), Color(0xFF115E59), Color(0xFFE11D48), Color(0xFF14B8A6), BoardFinishPattern.ARCTIC_CRYSTAL),
        BoardDesign("jade_dynasty", "Jade Dynasty", "Imperial Green Jade Marble & Gold Lines", 3800, Color(0xFF052E16), Color(0xFF14532D), Color(0xFFFACC15), Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFF166534), Color(0xFFDC2626), Color(0xFFEAB308), BoardFinishPattern.MARBLE_VEINS),
        BoardDesign("tokyo_synth", "Tokyo Synthwave", "Neon Magenta Grid & Midnight Carbon", 4200, Color(0xFF160726), Color(0xFF311052), Color(0xFFF472B6), Color(0xFF1E1033), Color(0xFF11071F), Color(0xFFF472B6), Color(0xFF22D3EE), Color(0xFFE879F9), BoardFinishPattern.CYBER_GRID),
        BoardDesign("espresso_teak", "Espresso Teak", "Aged Burmese Teak & Antique Copper", 4600, Color(0xFF1C100B), Color(0xFF3D2317), Color(0xFFD97706), Color(0xFFD6B58E), Color(0xFFC0986B), Color(0xFF2E170D), Color(0xFFB91C1C), Color(0xFFB45309), BoardFinishPattern.WOOD_GRAIN),
        BoardDesign("solar_eclipse", "Solar Eclipse", "Pitch Onyx Core & Corona Gold Lines", 5000, Color(0xFF09090B), Color(0xFF27272A), Color(0xFFFACC15), Color(0xFF18181B), Color(0xFF09090B), Color(0xFFFACC15), Color(0xFFFB923C), Color(0xFFFDE047), BoardFinishPattern.LAVA_FORGE),
        BoardDesign("silver_monarch", "Silver Monarch", "Brushed Platinum & Slate Marble", 5500, Color(0xFF1E293B), Color(0xFF334155), Color(0xFFE2E8F0), Color(0xFFF1F5F9), Color(0xFFCBD5E1), Color(0xFF334155), Color(0xFFDC2626), Color(0xFF94A3B8), BoardFinishPattern.MARBLE_VEINS),
        BoardDesign("emerald_matrix", "Matrix Pulse", "Black Carbon Arena & Neon Emerald Grid", 6000, Color(0xFF02140B), Color(0xFF063820), Color(0xFF4ADE80), Color(0xFF071A10), Color(0xFF030D08), Color(0xFF22C55E), Color(0xFFFACC15), Color(0xFF4ADE80), BoardFinishPattern.CYBER_GRID),
        BoardDesign("rose_gold_gala", "Rose Gold Gala", "Champagne Blush & 18K Rose Gold Frame", 6800, Color(0xFF3D1C22), Color(0xFF6B323C), Color(0xFFFDA4AF), Color(0xFFFFF1F2), Color(0xFFFFE4E6), Color(0xFF881337), Color(0xFFE11D48), Color(0xFFFB7185), BoardFinishPattern.SAKURA_PETALS),
        BoardDesign("cosmic_nebula", "Cosmic Nebula", "Deep Space Indigo & Starlight Filigree", 7800, Color(0xFF09071C), Color(0xFF1E1B4B), Color(0xFF818CF8), Color(0xFF17133B), Color(0xFF0C0A24), Color(0xFFA5B4FC), Color(0xFFF43F5E), Color(0xFF38BDF8), BoardFinishPattern.SAPPHIRE_SILK),
        BoardDesign("sovereign_diamond", "Sovereign 24K", "Ultimate Solid Gold Frame & Royal Ebony", 9500, Color(0xFF422006), Color(0xFFA16207), Color(0xFFFEF08A), Color(0xFF1F1610), Color(0xFF120C08), Color(0xFFFDE047), Color(0xFFFF2E63), Color(0xFFFACC15), BoardFinishPattern.ROYAL_INLAY),
        // 8 New Championship & Diamond Edition Boards -> 32 Total!
        BoardDesign("bengal_heritage", "Bengal Heritage", "Dhaka Jamdani Teak & Brass Filigree", 1500, Color(0xFF2F180D), Color(0xFF5A2D18), Color(0xFFF59E0B), Color(0xFFF5E6C8), Color(0xFFE2C799), Color(0xFF431F0E), Color(0xFFDC2626), Color(0xFFD97706), BoardFinishPattern.ROYAL_INLAY),
        BoardDesign("royal_walnut_gold", "Vienna Walnut", "Dark European Walnut & Leaf Gold", 2400, Color(0xFF1B110B), Color(0xFF3B2416), Color(0xFFEAB308), Color(0xFFE8D1B3), Color(0xFFD4B48C), Color(0xFF2E1B0E), Color(0xFFB91C1C), Color(0xFFCA8A04), BoardFinishPattern.WOOD_GRAIN),
        BoardDesign("turquoise_oasis", "Turquoise Oasis", "Persian Turquoise & Cream Travertine", 3100, Color(0xFF083344), Color(0xFF155E75), Color(0xFF22D3EE), Color(0xFFECFEFF), Color(0xFFCFFAFE), Color(0xFF0E7490), Color(0xFFE11D48), Color(0xFF06B6D4), BoardFinishPattern.MARBLE_VEINS),
        BoardDesign("aurora_borealis", "Aurora Borealis", "Arctic Midnight & Shimmering Teal Veil", 4400, Color(0xFF041C2C), Color(0xFF0F3D56), Color(0xFF2DD4BF), Color(0xFF0A2636), Color(0xFF051824), Color(0xFF5EEAD4), Color(0xFFF472B6), Color(0xFF38BDF8), BoardFinishPattern.SAPPHIRE_SILK),
        BoardDesign("copper_steampunk", "Bronze Atelier", "Riveted Copper Frame & Warm Parchment", 5200, Color(0xFF2B1408), Color(0xFF5E2C12), Color(0xFFFB923C), Color(0xFFFDE6C4), Color(0xFFEAC899), Color(0xFF471F0A), Color(0xFFDC2626), Color(0xFFEA580C), BoardFinishPattern.SANDALWOOD),
        BoardDesign("cherry_autumn", "Kyoto Maple", "Crimson Lacquer & Golden Bamboo Deck", 6400, Color(0xFF3B0A0A), Color(0xFF7F1D1D), Color(0xFFFBBF24), Color(0xFFFEE2E2), Color(0xFFFECACA), Color(0xFF7F1D1D), Color(0xFFD97706), Color(0xFFF59E0B), BoardFinishPattern.SAKURA_PETALS),
        BoardDesign("diamond_ice_palace", "Diamond Palace", "Crystal Prism Board • Diamond Exclusive", 0, Color(0xFF0B2239), Color(0xFF1D4E89), Color(0xFFBAE6FD), Color(0xFFF0F9FF), Color(0xFFE0F2FE), Color(0xFF0369A1), Color(0xFF06B6D4), Color(0xFF38BDF8), BoardFinishPattern.ARCTIC_CRYSTAL, diamondPrice = 60),
        BoardDesign("imperial_obsidian_diamond", "Imperial Obsidian", "Pure Diamond Inlay & Starlight Gold", 0, Color(0xFF09090B), Color(0xFF1E1B4B), Color(0xFF38BDF8), Color(0xFF0F172A), Color(0xFF020617), Color(0xFF7DD3FC), Color(0xFFFACC15), Color(0xFF38BDF8), BoardFinishPattern.ROYAL_INLAY, diamondPrice = 95),
    )

    // 52 Stat-Driven Strikers (50+ required)
    val strikers: List<StrikerDesign> = CarromExtendedCatalog.allStrikers

    // 204 Coin / Puck Skins (200+ required, including 24 Diamond Coin Collection sets!)
    val puckSets: List<PuckSetDesign> = CarromExtendedCatalog.allPuckSets

    // 12 Custom 60 FPS Shot Trails & Impact Spark FX
    val trailEffects: List<TrailFxDesign> = listOf(
        TrailFxDesign("classic_gold", "Classic Gold", "Warm golden dust & wood sparks", 0, Color(0xFFE5B84B), Color(0xFFFDE047), Color(0xFFFFFFFF)),
        TrailFxDesign("emerald_plasma", "Emerald Plasma", "Glowing jade stream & green sparks", 600, Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFFA7F3D0)),
        TrailFxDesign("ruby_flame", "Ruby Flame", "Blazing crimson fire trail", 850, Color(0xFFE11D48), Color(0xFFFB923C), Color(0xFFFDE047)),
        TrailFxDesign("cyber_cyan", "Cyber Cyan", "Electric neon blue light ribbon", 1000, Color(0xFF06B6D4), Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        TrailFxDesign("violet_nova", "Violet Nova", "Royal amethyst cosmic trail", 1250, Color(0xFFA855F7), Color(0xFFE879F9), Color(0xFFF5D0FE)),
        TrailFxDesign("sakura_wind", "Sakura Wind", "Soft rose blossom petal aura", 1500, Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFFFFFFFF)),
        TrailFxDesign("arctic_frost", "Arctic Frost", "Icy glacial shimmer & crystals", 1750, Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFFFFFFFF)),
        TrailFxDesign("lava_sparks", "Molten Lava", "Volcanic orange embers & sparks", 2100, Color(0xFFF97316), Color(0xFFEF4444), Color(0xFFFACC15)),
        TrailFxDesign("royal_lightning", "Royal Lightning", "High-voltage gold & sky arcs", 2600, Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFFFFFFFF)),
        TrailFxDesign("matrix_volt", "Matrix Volt", "Neon green laser surge", 3000, Color(0xFF22C55E), Color(0xFFA3E635), Color(0xFFECFCCB)),
        TrailFxDesign("cosmic_stardust", "Cosmic Stardust", "Deep nebula indigo & magenta glow", 3800, Color(0xFF818CF8), Color(0xFFF43F5E), Color(0xFFFEF08A)),
        TrailFxDesign("rainbow_prism", "Rainbow Prism", "Full spectrum mythic rainbow trail!", 5000, Color(0xFFF43F5E), Color(0xFF38BDF8), Color(0xFFFDE047), isRainbow = true),
    )

    // 22 Arena & Parlor Backgrounds (20+ required)
    val backgrounds: List<BackgroundThemeDesign> = CarromExtendedCatalog.allBackgrounds

    // 12 Selectable Preset Player Avatars (plus Gallery Photo Picker upload!)
    val avatarPresets: List<AvatarPreset> = CarromExtendedCatalog.avatarPresets

    // 6 Offline Tournament Formats (4P, 8P, 16P, Knockout, League, Championship)
    val tournaments: List<TournamentCup> = listOf(
        TournamentCup(
            id = "tourney_4p",
            name = "4-Player Club Cup",
            subtitle = "4-Player Fast Knockout • Semifinal & Final",
            format = TournamentFormat.FOUR_PLAYER,
            playersCount = 4,
            entryFee = 100,
            prizeCoins = 700,
            prizeDiamonds = 12,
            rounds = listOf("Semifinal" to AiDifficulty.BEGINNER, "Final" to AiDifficulty.EASY),
            accentColor = Color(0xFF10B981),
            trophyTitle = "4P Club Cup",
        ),
        TournamentCup(
            id = "tourney_8p",
            name = "8-Player City Open",
            subtitle = "8-Player Bracket • QF → SF → Final",
            format = TournamentFormat.EIGHT_PLAYER,
            playersCount = 8,
            entryFee = 250,
            prizeCoins = 1600,
            prizeDiamonds = 25,
            rounds = listOf("Quarterfinal" to AiDifficulty.EASY, "Semifinal" to AiDifficulty.MEDIUM, "Final" to AiDifficulty.HARD),
            accentColor = Color(0xFF38BDF8),
            trophyTitle = "City Open Shield",
        ),
        TournamentCup(
            id = "tourney_16p",
            name = "16-Player Grand Bracket",
            subtitle = "16-Player Full Bracket • R16 → QF → SF → Final",
            format = TournamentFormat.SIXTEEN_PLAYER,
            playersCount = 16,
            entryFee = 450,
            prizeCoins = 3400,
            prizeDiamonds = 45,
            rounds = listOf(
                "Round of 16" to AiDifficulty.EASY,
                "Quarterfinal" to AiDifficulty.MEDIUM,
                "Semifinal" to AiDifficulty.HARD,
                "Grand Final" to AiDifficulty.EXPERT,
            ),
            accentColor = Color(0xFF2DD4BF),
            trophyTitle = "Grand 16 Chalice",
        ),
        TournamentCup(
            id = "tourney_knockout",
            name = "Royal Knockout Cup",
            subtitle = "High-Stakes Sudden Elimination",
            format = TournamentFormat.KNOCKOUT,
            playersCount = 8,
            entryFee = 600,
            prizeCoins = 4200,
            prizeDiamonds = 55,
            rounds = listOf("Knockout R1" to AiDifficulty.MEDIUM, "Knockout Semi" to AiDifficulty.HARD, "Knockout Final" to AiDifficulty.EXPERT),
            accentColor = Color(0xFFF59E0B),
            trophyTitle = "Royal Knockout Crown",
        ),
        TournamentCup(
            id = "tourney_league",
            name = "Premier League Series",
            subtitle = "4-Match League Standings & Title Playoff",
            format = TournamentFormat.LEAGUE,
            playersCount = 8,
            entryFee = 800,
            prizeCoins = 5800,
            prizeDiamonds = 75,
            rounds = listOf(
                "Matchday 1" to AiDifficulty.MEDIUM,
                "Matchday 2" to AiDifficulty.HARD,
                "Matchday 3" to AiDifficulty.EXPERT,
                "League Final" to AiDifficulty.MASTER,
            ),
            accentColor = Color(0xFFC084FC),
            trophyTitle = "Premier League Cup",
        ),
        TournamentCup(
            id = "tourney_championship",
            name = "World Championship",
            subtitle = "Ultimate 16-Player Master World Crown",
            format = TournamentFormat.CHAMPIONSHIP,
            playersCount = 16,
            entryFee = 1200,
            prizeCoins = 10000,
            prizeDiamonds = 150,
            rounds = listOf(
                "Group Stage" to AiDifficulty.HARD,
                "Quarterfinal" to AiDifficulty.EXPERT,
                "Semifinal" to AiDifficulty.EXPERT,
                "World Final" to AiDifficulty.MASTER,
            ),
            accentColor = Color(0xFFE11D48),
            trophyTitle = "World Carrom Crown",
        ),
    )

    // 12 Career Mode Progression Stages (Beginner -> Master)
    val careerStages: List<CareerStageSpec> = listOf(
        CareerStageSpec(1, "Street Table", "Beginner", CarromRuleSet.CLASSIC, AiDifficulty.BEGINNER, 250, 5, Color(0xFF34D399)),
        CareerStageSpec(2, "Neighborhood Club", "Beginner", CarromRuleSet.FREESTYLE, AiDifficulty.BEGINNER, 350, 6, Color(0xFF10B981)),
        CareerStageSpec(3, "Dhaka Parlor", "Easy", CarromRuleSet.DISC_POOL, AiDifficulty.EASY, 500, 8, Color(0xFF2DD4BF)),
        CareerStageSpec(4, "District Qualifier", "Easy", CarromRuleSet.CLASSIC, AiDifficulty.EASY, 650, 10, Color(0xFF38BDF8)),
        CareerStageSpec(5, "Metro League", "Medium", CarromRuleSet.FREESTYLE, AiDifficulty.MEDIUM, 850, 14, Color(0xFF0EA5E9)),
        CareerStageSpec(6, "Division Finals", "Medium", CarromRuleSet.CLASSIC, AiDifficulty.MEDIUM, 1100, 18, Color(0xFF6366F1)),
        CareerStageSpec(7, "National Arena", "Hard", CarromRuleSet.DISC_POOL, AiDifficulty.HARD, 1450, 22, Color(0xFFF59E0B)),
        CareerStageSpec(8, "Royal Invitational", "Hard", CarromRuleSet.CLASSIC, AiDifficulty.HARD, 1850, 28, Color(0xFFFB923C)),
        CareerStageSpec(9, "Continental Cup", "Expert", CarromRuleSet.FREESTYLE, AiDifficulty.EXPERT, 2400, 35, Color(0xFFA855F7)),
        CareerStageSpec(10, "Elite Masters", "Expert", CarromRuleSet.CLASSIC, AiDifficulty.EXPERT, 3200, 45, Color(0xFFD946EF)),
        CareerStageSpec(11, "Grandmaster Hall", "Master", CarromRuleSet.CLASSIC, AiDifficulty.MASTER, 4500, 65, Color(0xFFF43F5E)),
        CareerStageSpec(12, "World Sovereign", "Master", CarromRuleSet.CLASSIC, AiDifficulty.MASTER, 7500, 120, Color(0xFFE11D48)),
    )

    // 10 Handcrafted Offline Trick-Shot Puzzle Challenges
    val trickShotChallenges: List<TrickShotChallenge> = listOf(
        TrickShotChallenge(
            id = "ts_01", levelNumber = 1, title = "Corner Sniper",
            objective = "Pocket 2 White coins in 2 shots!", maxShots = 2, rewardCoins = 300, rewardDiamonds = 5,
            coins = listOf(
                TrickShotCoinSpec(PieceType.WHITE, 0.22f, 0.22f),
                TrickShotCoinSpec(PieceType.WHITE, 0.78f, 0.22f),
            ),
            accentColor = Color(0xFF10B981),
        ),
        TrickShotChallenge(
            id = "ts_02", levelNumber = 2, title = "Twin Split",
            objective = "Pocket 2 paired coins in 2 shots!", maxShots = 2, rewardCoins = 450, rewardDiamonds = 6,
            coins = listOf(
                TrickShotCoinSpec(PieceType.WHITE, 0.45f, 0.42f),
                TrickShotCoinSpec(PieceType.WHITE, 0.55f, 0.42f),
            ),
            accentColor = Color(0xFF38BDF8),
        ),
        TrickShotChallenge(
            id = "ts_03", levelNumber = 3, title = "Queen Clutch",
            objective = "Pocket & Cover the Red Queen in 2 shots!", maxShots = 2, rewardCoins = 600, rewardDiamonds = 8,
            coins = listOf(
                TrickShotCoinSpec(PieceType.QUEEN, 0.28f, 0.28f),
                TrickShotCoinSpec(PieceType.WHITE, 0.72f, 0.28f),
            ),
            accentColor = Color(0xFFE11D48),
        ),
        TrickShotChallenge(
            id = "ts_04", levelNumber = 4, title = "Triangle Sweep",
            objective = "Clear all 3 coins in 3 shots!", maxShots = 3, rewardCoins = 750, rewardDiamonds = 10,
            coins = listOf(
                TrickShotCoinSpec(PieceType.WHITE, 0.24f, 0.26f),
                TrickShotCoinSpec(PieceType.WHITE, 0.50f, 0.34f),
                TrickShotCoinSpec(PieceType.WHITE, 0.76f, 0.26f),
            ),
            accentColor = Color(0xFFF59E0B),
        ),
        TrickShotChallenge(
            id = "ts_05", levelNumber = 5, title = "Pocket Guard",
            objective = "Clear 3 coins around a blocker in 3 shots!", maxShots = 3, rewardCoins = 900, rewardDiamonds = 12,
            coins = listOf(
                TrickShotCoinSpec(PieceType.WHITE, 0.16f, 0.16f),
                TrickShotCoinSpec(PieceType.WHITE, 0.84f, 0.16f),
                TrickShotCoinSpec(PieceType.WHITE, 0.50f, 0.48f),
                TrickShotCoinSpec(PieceType.BLACK, 0.36f, 0.36f),
            ),
            accentColor = Color(0xFFA855F7),
        ),
        TrickShotChallenge(
            id = "ts_06", levelNumber = 6, title = "Double Corner",
            objective = "Pocket 4 corner coins in 4 shots!", maxShots = 4, rewardCoins = 1100, rewardDiamonds = 15,
            coins = listOf(
                TrickShotCoinSpec(PieceType.WHITE, 0.18f, 0.18f),
                TrickShotCoinSpec(PieceType.WHITE, 0.82f, 0.18f),
                TrickShotCoinSpec(PieceType.WHITE, 0.18f, 0.70f),
                TrickShotCoinSpec(PieceType.WHITE, 0.82f, 0.70f),
            ),
            accentColor = Color(0xFF2DD4BF),
        ),
        TrickShotChallenge(
            id = "ts_07", levelNumber = 7, title = "Center Diamond",
            objective = "Clear all 4 center coins + Queen in 4 shots!", maxShots = 4, rewardCoins = 1350, rewardDiamonds = 18,
            coins = listOf(
                TrickShotCoinSpec(PieceType.QUEEN, 0.50f, 0.44f),
                TrickShotCoinSpec(PieceType.WHITE, 0.43f, 0.50f),
                TrickShotCoinSpec(PieceType.WHITE, 0.57f, 0.50f),
                TrickShotCoinSpec(PieceType.WHITE, 0.50f, 0.57f),
            ),
            accentColor = Color(0xFFFB7185),
        ),
        TrickShotChallenge(
            id = "ts_08", levelNumber = 8, title = "Rail Ricochet",
            objective = "Clear 4 diagonal coins in 4 shots!", maxShots = 4, rewardCoins = 1600, rewardDiamonds = 20,
            coins = listOf(
                TrickShotCoinSpec(PieceType.WHITE, 0.25f, 0.25f),
                TrickShotCoinSpec(PieceType.WHITE, 0.38f, 0.38f),
                TrickShotCoinSpec(PieceType.WHITE, 0.62f, 0.38f),
                TrickShotCoinSpec(PieceType.WHITE, 0.75f, 0.25f),
            ),
            accentColor = Color(0xFFF97316),
        ),
        TrickShotChallenge(
            id = "ts_09", levelNumber = 9, title = "Royal Gauntlet",
            objective = "Clear 5 White coins + Queen in 5 shots!", maxShots = 5, rewardCoins = 2000, rewardDiamonds = 25,
            coins = listOf(
                TrickShotCoinSpec(PieceType.QUEEN, 0.50f, 0.32f),
                TrickShotCoinSpec(PieceType.WHITE, 0.22f, 0.22f),
                TrickShotCoinSpec(PieceType.WHITE, 0.78f, 0.22f),
                TrickShotCoinSpec(PieceType.WHITE, 0.35f, 0.52f),
                TrickShotCoinSpec(PieceType.WHITE, 0.65f, 0.52f),
            ),
            accentColor = Color(0xFFFACC15),
        ),
        TrickShotChallenge(
            id = "ts_10", levelNumber = 10, title = "Grandmaster Finale",
            objective = "Clear 6 coins + Queen in 5 shots for Jackpot!", maxShots = 5, rewardCoins = 3000, rewardDiamonds = 40,
            coins = listOf(
                TrickShotCoinSpec(PieceType.QUEEN, 0.50f, 0.50f),
                TrickShotCoinSpec(PieceType.WHITE, 0.20f, 0.20f),
                TrickShotCoinSpec(PieceType.WHITE, 0.80f, 0.20f),
                TrickShotCoinSpec(PieceType.WHITE, 0.42f, 0.44f),
                TrickShotCoinSpec(PieceType.WHITE, 0.58f, 0.44f),
                TrickShotCoinSpec(PieceType.WHITE, 0.26f, 0.66f),
                TrickShotCoinSpec(PieceType.WHITE, 0.74f, 0.66f),
            ),
            accentColor = Color(0xFFE11D48),
        ),
    )

    val shopBundles: List<ShopBundle> = CarromExtendedCatalog.shopBundles

    fun boardById(id: String): BoardDesign = boards.firstOrNull { it.id == id } ?: boards.first()
    fun strikerById(id: String): StrikerDesign = strikers.firstOrNull { it.id == id } ?: strikers.first()
    fun puckSetById(id: String): PuckSetDesign = puckSets.firstOrNull { it.id == id } ?: puckSets.first()
    fun trailById(id: String): TrailFxDesign = trailEffects.firstOrNull { it.id == id } ?: trailEffects.first()
    fun backgroundById(id: String): BackgroundThemeDesign = backgrounds.firstOrNull { it.id == id } ?: backgrounds.first()
    fun avatarById(id: String): AvatarPreset = avatarPresets.firstOrNull { it.id == id } ?: avatarPresets.first()
    fun tournamentById(id: String): TournamentCup = tournaments.firstOrNull { it.id == id } ?: tournaments.first()
    fun challengeById(id: String): TrickShotChallenge = trickShotChallenges.firstOrNull { it.id == id } ?: trickShotChallenges.first()

    fun effectiveBoard(career: CareerProfile): BoardDesign {
        val base = boardById(career.equippedBoardId)
        if (!career.customBoardEnabled) return base
        val surf = Color(career.customBoardSurfaceHex)
        val frame = Color(career.customBoardFrameHex)
        val acc = Color(career.customBoardAccentHex)
        return base.copy(
            name = "Custom ${base.name}",
            frameOuter = frame,
            frameInner = frame.copy(
                red = (frame.red * 1.25f).coerceAtMost(1f),
                green = (frame.green * 1.25f).coerceAtMost(1f),
                blue = (frame.blue * 1.25f).coerceAtMost(1f),
            ),
            frameAccent = acc,
            surfaceLight = surf,
            surfaceDark = surf.copy(
                red = (surf.red * 0.90f).coerceAtLeast(0f),
                green = (surf.green * 0.90f).coerceAtLeast(0f),
                blue = (surf.blue * 0.90f).coerceAtLeast(0f),
            ),
            pocketRing = acc,
        )
    }

    fun rankTitleForXp(xp: Int): Pair<String, Int> = when {
        xp >= 5000 -> "Grandmaster" to 5000
        xp >= 2800 -> "Royal Master" to 5000
        xp >= 1500 -> "Carrom Pro" to 2800
        xp >= 700 -> "Club Shark" to 1500
        xp >= 250 -> "Table Regular" to 700
        else -> "Club Rookie" to 250
    }

    fun offlineLeaderboard(career: CareerProfile): List<OfflineLeaderboardEntry> {
        val bots = listOf(
            OfflineLeaderboardEntry("Arif Sovereign", "Grandmaster", 8420, 148, 84),
            OfflineLeaderboardEntry("Nadia Queen", "Grandmaster", 6790, 112, 79),
            OfflineLeaderboardEntry("Rafi Striker", "Royal Master", 4920, 88, 74),
            OfflineLeaderboardEntry("Tanvir Ace", "Royal Master", 3650, 67, 71),
            OfflineLeaderboardEntry("Sadia Blaze", "Carrom Pro", 2680, 52, 68),
            OfflineLeaderboardEntry("Imran CutShot", "Carrom Pro", 1950, 39, 64),
            OfflineLeaderboardEntry("Farhan Spin", "Club Shark", 1320, 29, 61),
            OfflineLeaderboardEntry("Mehedi Bank", "Club Shark", 890, 21, 58),
            OfflineLeaderboardEntry("Rima Focus", "Table Regular", 520, 14, 55),
            OfflineLeaderboardEntry("Sajib Starter", "Club Rookie", 180, 5, 48),
        )
        val (rankTitle, _) = rankTitleForXp(career.xp)
        val me = OfflineLeaderboardEntry(
            name = career.playerName,
            rankTitle = rankTitle,
            xp = career.xp,
            wins = career.matchesWon,
            winRate = career.winRatePercent,
            isPlayer = true,
        )
        return (bots + me).sortedByDescending { it.xp }
    }
}

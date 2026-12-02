package com.example.games.arcade

import androidx.compose.ui.graphics.Color

enum class ArcadeCategory(val label: String, val bnLabel: String, val accent: Color) {
    ALL("All (112)", "সব গেম (১১২)", Color(0xFFF5C451)),
    STRATEGY("Strategy", "স্ট্র্যাটেজি", Color(0xFF38BDF8)),
    PUZZLE("2048 & Merge", "পাজল ও মার্জ", Color(0xFFA855F7)),
    MEMORY("Memory", "মেমোরি", Color(0xFF34D399)),
    MINES("Mines & Logic", "মাইন ও লজিক", Color(0xFFFB7185)),
    SLIDE("Sliding & Lights", "স্লাইড ও লাইট", Color(0xFFF59E0B)),
    ACTION("Snake & Breaker", "স্নেক ও ব্রেকার", Color(0xFF2DD4BF)),
    REFLEX("Reflex & Speed", "রিফ্লেক্স", Color(0xFFF43F5E)),
    BRAIN("Math, Dice & More", "ম্যাথ ও ডাইস", Color(0xFF818CF8)),
}

enum class ArcadeEngineType {
    TIC_TAC_GOMOKU,
    MERGE_2048,
    MEMORY_MATCH,
    MINESWEEPER,
    SLIDING_PUZZLE,
    LIGHTS_OUT,
    SNAKE_ARENA,
    BRICK_BREAKER,
    TAP_REFLEX,
    REVERSI_OTHELLO,
    SUDOKU_MATH,
    CLASSIC_DUEL,
}

data class ArcadeGameSpec(
    val id: String,
    val number: Int,
    val title: String,
    val bnTitle: String,
    val subtitle: String,
    val category: ArcadeCategory,
    val engine: ArcadeEngineType,
    val accent: Color,
    val boardSize: Int = 4,
    val variant: Int = 0, // Engine-specific rule/theme/speed variant
    val rewardCoins: Int = 220,
    val rewardDiamonds: Int = 2,
    val badge: String = "OFFLINE",
)

/**
 * 105 Distinct, 100% Playable Offline Mini-Games (Combined with 7 Flagship Games = 112 Total Offline Games!)
 * Every single entry launches a real, animated, interactive Jetpack Compose game with unique rules,
 * grid sizes, color palettes, targets, and Coins/Diamonds/XP rewards.
 */
object ArcadeCatalog {

    val games: List<ArcadeGameSpec> = buildList {
        var idx = 1
        fun addGame(
            id: String,
            title: String,
            bnTitle: String,
            subtitle: String,
            category: ArcadeCategory,
            engine: ArcadeEngineType,
            accent: Color,
            boardSize: Int = 4,
            variant: Int = 0,
            coins: Int = 220,
            diamonds: Int = 2,
            badge: String = "PLAY",
        ) {
            add(ArcadeGameSpec(id, idx++, title, bnTitle, subtitle, category, engine, accent, boardSize, variant, coins, diamonds, badge))
        }

        // -----------------------------------------------------------------
        // 1. TIC-TAC-TOE & GOMOKU STRATEGY (10 Games)
        // -----------------------------------------------------------------
        addGame("ttt_classic", "Classic Tic-Tac-Toe", "ক্লাসিক কাটাকুটি", "3×3 Grid • 3 in a Row vs AI", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFF38BDF8), 3, 0, 180, 1, "3×3")
        addGame("ttt_royal_gold", "Royal Gold X-O", "রয়্যাল গোল্ড X-O", "3×3 Luxury Gold • 2P / AI", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFFF5C451), 3, 1, 190, 1, "3×3")
        addGame("ttt_4x4", "Quadra X-O 4×4", "কোয়াড্রা ৪×৪", "4×4 Board • Connect 3", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFF34D399), 4, 0, 220, 2, "4×4")
        addGame("ttt_4x4_line4", "Four-Line 4×4", "ফোর-লাইন ৪×৪", "4×4 Board • Connect 4", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFFA855F7), 4, 2, 260, 2, "4-IN-ROW")
        addGame("gomoku_5x5", "Gomoku Mini 5×5", "গোমোকু মিনি ৫×৫", "5×5 Tactical • Connect 4", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFFFB923C), 5, 2, 300, 3, "5×5")
        addGame("gomoku_6x6", "Grand Gomoku 6×6", "গ্র্যান্ড গোমোকু", "6×6 Board • Connect 4", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFF2DD4BF), 6, 2, 340, 3, "6×6")
        addGame("gomoku_7x7", "Master Five 7×7", "মাস্টার ফাইভ ৭×৭", "7×7 Pro • Connect 5", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFFE11D48), 7, 3, 420, 4, "5-IN-ROW")
        addGame("ttt_neon_grid", "Neon Cyber X-O", "নিয়ন সাইবার X-O", "Glowing Neon 3×3", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFFE879F9), 3, 4, 200, 1, "NEON")
        addGame("ttt_wood_classic", "Wooden Noughts", "উডেন কাটাকুটি", "Classic Teak 4×4", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFFD97706), 4, 5, 230, 2, "WOOD")
        addGame("ttt_emerald_5", "Emerald Line 5×5", "এমেরাল্ড লাইন", "Emerald Club 5×5", ArcadeCategory.STRATEGY, ArcadeEngineType.TIC_TAC_GOMOKU, Color(0xFF10B981), 5, 6, 310, 3, "5×5")

        // -----------------------------------------------------------------
        // 2. 2048 & NUMBER MERGE (10 Games)
        // -----------------------------------------------------------------
        addGame("m2048_classic", "Classic 2048", "ক্লাসিক ২০৪৮", "4×4 Merge to 2048", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFF59E0B), 4, 0, 280, 2, "4×4")
        addGame("m2048_mini3", "Mini 512 Sprint", "মিনি ৫১২ স্প্রিন্ট", "Fast 3×3 Grid Merge", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFF38BDF8), 3, 0, 220, 2, "3×3")
        addGame("m2048_mega5", "Mega 4096 Pro", "মেগা ৪০৯৬ প্রো", "Huge 5×5 Merge Board", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFA855F7), 5, 0, 360, 3, "5×5")
        addGame("m2048_power3", "Triple Merge (3s)", "ট্রিপল মার্জ", "Power-of-3 Tile Merge", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFEC4899), 4, 1, 300, 3, "3-6-12")
        addGame("m2048_diamond", "Diamond 2048", "ডায়মন্ড ২০৪৮", "Crystal Blue 4×4 Merge", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFF22D3EE), 4, 2, 290, 3, "CRYSTAL")
        addGame("m2048_emerald", "Emerald Vault 2048", "এমেরাল্ড ২০৪৮", "Jade Club Tile Merge", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFF10B981), 4, 3, 280, 2, "JADE")
        addGame("m2048_royal_gold", "24K Gold Merge", "গোল্ড মার্জ", "Golden Tiles 4×4", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFFACC15), 4, 4, 310, 3, "GOLD")
        addGame("m2048_neon5", "Neon Cyber 4096", "নিয়ন ৪০৯৬", "Neon 5×5 Power Grid", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFE879F9), 5, 5, 380, 4, "NEON")
        addGame("m2048_ruby3", "Ruby 3×3 Blitz", "রুবি ৩×৩ ব্লিটজ", "Tight 3×3 Triple Merge", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFF43F5E), 3, 1, 250, 2, "BLITZ")
        addGame("m2048_wooden", "Teak Wood 2048", "টিক উড ২০৪৮", "Classic Wood Tile Board", ArcadeCategory.PUZZLE, ArcadeEngineType.MERGE_2048, Color(0xFFD97706), 4, 6, 280, 2, "WOOD")

        // -----------------------------------------------------------------
        // 3. MEMORY CARD MATCH (10 Games)
        // -----------------------------------------------------------------
        addGame("mem_royal", "Royal Crown Match", "রয়্যাল ক্রাউন ম্যাচ", "4×4 Luxury Icons", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFFF5C451), 4, 0, 240, 2, "4×4")
        addGame("mem_gems", "Gemstone Pairs", "জেমস্টোন পেয়ার", "3×4 Quick Gem Flip", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFF38BDF8), 3, 1, 190, 1, "3×4")
        addGame("mem_chess", "Chess Pieces Memory", "দাবা মেমোরি", "Match ♔♕♖♗♘♙ Pairs", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFFA855F7), 4, 2, 250, 2, "CHESS")
        addGame("mem_fruits", "Fruit Fiesta Match", "ফ্রুট ফিয়েস্তা", "4×4 Juicy Fruit Deck", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFF34D399), 4, 3, 230, 2, "FRUITS")
        addGame("mem_animals", "Wildlife Safari", "সাফারি মেমোরি", "4×4 Animal Pairs", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFFFB923C), 4, 4, 240, 2, "SAFARI")
        addGame("mem_space", "Space Galaxy Flip", "স্পেস গ্যালাক্সি", "4×5 Cosmic Deck (20)", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFF818CF8), 5, 5, 320, 3, "20 CARDS")
        addGame("mem_sports", "Sports Trophy Match", "স্পোর্টস মেমোরি", "4×4 Sports & Medals", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFF2DD4BF), 4, 6, 240, 2, "SPORTS")
        addGame("mem_music", "Music Beats Flip", "মিউজিক মেমোরি", "3×4 Musical Notes", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFFEC4899), 3, 7, 200, 1, "MUSIC")
        addGame("mem_master20", "Grandmaster 20", "গ্র্যান্ডমাস্টার ২০", "4×5 Expert Memory", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFFE11D48), 5, 0, 350, 3, "EXPERT")
        addGame("mem_nature", "Nature Flora Match", "ন্যাচার মেমোরি", "4×4 Flowers & Trees", ArcadeCategory.MEMORY, ArcadeEngineType.MEMORY_MATCH, Color(0xFF10B981), 4, 8, 240, 2, "NATURE")

        // -----------------------------------------------------------------
        // 4. MINESWEEPER & TREASURE LOGIC (10 Games)
        // -----------------------------------------------------------------
        addGame("mine_easy6", "Safe Garden 6×6", "সেফ গার্ডেন ৬×৬", "6×6 Grid • 5 Mines", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFF34D399), 6, 5, 220, 2, "5 MINES")
        addGame("mine_classic7", "Classic Mines 7×7", "ক্লাসিক মাইনস ৭×৭", "7×7 Grid • 8 Mines", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFF38BDF8), 7, 8, 280, 2, "8 MINES")
        addGame("mine_pro8", "Pro Mines 8×8", "প্রো মাইনস ৮×৮", "8×8 Grid • 11 Mines", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFFF59E0B), 8, 11, 340, 3, "11 MINES")
        addGame("mine_master9", "Master Sweeper 9×9", "মাস্টার সুইপার", "9×9 Grid • 15 Mines", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFFE11D48), 9, 15, 440, 4, "15 MINES")
        addGame("mine_treasure", "Gold Treasure Dig", "গোল্ড ট্রেজার ডিগ", "7×7 • Avoid 7 Traps", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFFFACC15), 7, 7, 270, 2, "GOLD")
        addGame("mine_sonar", "Deep Sea Sonar", "ডিপ সি সোনার", "8×8 • 10 Sea Mines", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFF0EA5E9), 8, 10, 320, 3, "OCEAN")
        addGame("mine_cyber", "Cyber Firewall", "সাইবার ফায়ারওয়াল", "7×7 • 9 Viruses", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFFA855F7), 7, 9, 300, 3, "CYBER")
        addGame("mine_volcano", "Volcano Rush", "ভলকানো রাশ", "8×8 • 13 Lava Bombs", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFFFB923C), 8, 13, 380, 3, "HARD")
        addGame("mine_arctic", "Arctic Ice Field", "আর্কটিক আইস", "6×6 • 6 Ice Cracks", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFF7DD3FC), 6, 6, 240, 2, "ICE")
        addGame("mine_royal", "Royal Diamond Mine", "ডায়মন্ড মাইন", "9×9 • 12 Hidden Mines", ArcadeCategory.MINES, ArcadeEngineType.MINESWEEPER, Color(0xFF2DD4BF), 9, 12, 400, 4, "9×9")

        // -----------------------------------------------------------------
        // 5. SLIDING TILE PUZZLES (10 Games)
        // -----------------------------------------------------------------
        addGame("slide_8", "Classic 8-Puzzle", "ক্লাসিক ৮-পাজল", "3×3 Sliding Numbers", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFF38BDF8), 3, 0, 220, 2, "3×3")
        addGame("slide_15", "Royal 15-Puzzle", "রয়্যাল ১৫-পাজল", "4×4 Classic Slide", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFFF5C451), 4, 0, 320, 3, "4×4")
        addGame("slide_alpha3", "Alphabet Slide 3×3", "অ্যালফাবেট ৩×৩", "Order A through H", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFF34D399), 3, 1, 230, 2, "A–H")
        addGame("slide_alpha4", "Alphabet Slide 4×4", "অ্যালফাবেট ৪×৪", "Order A through O", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFFA855F7), 4, 1, 330, 3, "A–O")
        addGame("slide_roman3", "Roman Numerals 3×3", "রোমান ৩×৩", "Order I to VIII", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFFFB923C), 3, 2, 240, 2, "I–VIII")
        addGame("slide_roman4", "Roman Empire 4×4", "রোমান ৪×৪", "Order I to XV", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFFE11D48), 4, 2, 350, 3, "I–XV")
        addGame("slide_neon3", "Neon Matrix 3×3", "নিয়ন ম্যাট্রিক্স", "Glowing Cyber Slide", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFFE879F9), 3, 3, 230, 2, "NEON")
        addGame("slide_wood4", "Wooden 15-Tile", "উডেন ১৫-টাইল", "Teak Carved 4×4", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFFD97706), 4, 4, 320, 3, "WOOD")
        addGame("slide_emerald4", "Emerald Mosaic 4×4", "এমেরাল্ড মোজাইক", "Jade Polished 4×4", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFF10B981), 4, 5, 320, 3, "JADE")
        addGame("slide_24", "Master 24-Puzzle", "মাস্টার ২৪-পাজল", "Expert 5×5 Slide Grid", ArcadeCategory.SLIDE, ArcadeEngineType.SLIDING_PUZZLE, Color(0xFF2DD4BF), 5, 0, 480, 5, "5×5")

        // -----------------------------------------------------------------
        // 6. LIGHTS OUT & CIRCUIT TOGGLE (10 Games)
        // -----------------------------------------------------------------
        addGame("light_3x3", "Mini Circuit 3×3", "মিনি সার্কিট ৩×৩", "Turn Off All 9 Nodes", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFF38BDF8), 3, 0, 200, 1, "3×3")
        addGame("light_4x4", "Lights Out 4×4", "লাইটস আউট ৪×৪", "Classic 4×4 Grid", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFFF5C451), 4, 0, 280, 2, "4×4")
        addGame("light_5x5", "Cyber Matrix 5×5", "সাইবার ম্যাট্রিক্স", "Pro 5×5 Logic Toggle", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFFA855F7), 5, 0, 380, 4, "5×5")
        addGame("light_star", "Starlight Grid", "স্টারলাইট গ্রিড", "Golden Star Nodes 4×4", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFFFACC15), 4, 1, 290, 2, "GOLD")
        addGame("light_emerald", "Emerald Laser Lock", "এমেরাল্ড লক", "Jade Circuit 4×4", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFF10B981), 4, 2, 290, 2, "JADE")
        addGame("light_ruby", "Ruby Core Override", "রুবি কোর", "Crimson Matrix 5×5", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFFF43F5E), 5, 3, 390, 4, "HARD")
        addGame("light_quantum", "Quantum Flip 3×3", "কোয়ান্টাম ফ্লিপ", "Fast 3×3 Neon Pulse", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFF22D3EE), 3, 4, 210, 2, "FAST")
        addGame("light_temple", "Temple Runes 4×4", "টেম্পল রুনস", "Ancient Gold Switches", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFFFB923C), 4, 5, 290, 3, "RUNES")
        addGame("light_neon5", "Neon Switchboard", "নিয়ন সুইচবোর্ড", "Electric 5×5 Grid", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFFE879F9), 5, 6, 400, 4, "NEON")
        addGame("light_zen4", "Midnight Glow 4×4", "মিডনাইট গ্লো", "Relaxed Indigo Puzzle", ArcadeCategory.SLIDE, ArcadeEngineType.LIGHTS_OUT, Color(0xFF818CF8), 4, 7, 280, 2, "ZEN")

        // -----------------------------------------------------------------
        // 7. SNAKE ARCADE ARENA (10 Games)
        // -----------------------------------------------------------------
        addGame("snake_classic", "Classic Retro Snake", "ক্লাসিক স্নেক", "Smooth Arcade Snake", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFF22C55E), 15, 0, 260, 2, "CLASSIC")
        addGame("snake_neon", "Neon Cyber Viper", "নিয়ন ভাইপার", "Glowing Cyan Trail", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFF38BDF8), 15, 1, 280, 2, "NEON")
        addGame("snake_gold", "Golden Cobra", "গোল্ডেন কোবরা", "24K Gold Luxury Snake", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFFFACC15), 15, 2, 300, 3, "GOLD")
        addGame("snake_turbo", "Turbo Speed Snake", "টার্বো স্নেক", "High-Speed Reflex Mode", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFFF43F5E), 15, 3, 360, 3, "TURBO")
        addGame("snake_wrap", "Zen Portal Snake", "জেন পোর্টাল স্নেক", "Pass Through Walls!", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFFA855F7), 15, 4, 240, 2, "PORTAL")
        addGame("snake_maze", "Fortress Maze Snake", "মেজ স্নেক", "Center Wall Obstacles", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFFFB923C), 15, 5, 380, 4, "MAZE")
        addGame("snake_diamond", "Diamond Eater", "ডায়মন্ড ইটার", "Collect Sparkling Gems", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFF22D3EE), 15, 6, 320, 3, "GEMS")
        addGame("snake_ruby", "Crimson Python", "ক্রিমসন পাইথন", "Fast Arena • 13×13", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFFE11D48), 13, 7, 310, 3, "13×13")
        addGame("snake_emerald", "Jungle Emerald", "জঙ্গল স্নেক", "Lush 17×17 Arena", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFF10B981), 17, 8, 300, 3, "17×17")
        addGame("snake_royal", "Royal Serpent Pro", "রয়্যাল সার্পেন্ট", "Pro Speed + Portal", ArcadeCategory.ACTION, ArcadeEngineType.SNAKE_ARENA, Color(0xFF818CF8), 15, 9, 340, 3, "PRO")

        // -----------------------------------------------------------------
        // 8. BRICK BREAKER & PADDLE BOUNCE (10 Games)
        // -----------------------------------------------------------------
        addGame("brick_classic", "Classic Arkanoid", "ক্লাসিক ব্রিক ব্রেকার", "5-Row Arcade Smash", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFF38BDF8), 5, 0, 280, 2, "CLASSIC")
        addGame("brick_neon", "Neon Laser Smash", "নিয়ন স্ম্যাশ", "Glowing Cyber Bricks", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFFE879F9), 5, 1, 300, 3, "NEON")
        addGame("brick_gold", "Royal Gold Fortress", "গোল্ড ফোর্ট্রেস", "6-Row Golden Wall", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFFFACC15), 6, 2, 340, 3, "6 ROWS")
        addGame("brick_turbo", "Hyper Speed Breaker", "হাইপার স্পিড", "Fast Ball Physics!", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFFF43F5E), 5, 3, 380, 4, "TURBO")
        addGame("brick_emerald", "Emerald Wall", "এমেরাল্ড ওয়াল", "Jade Pyramid Bricks", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFF10B981), 5, 4, 290, 2, "PYRAMID")
        addGame("brick_diamond", "Diamond Tower", "ডায়মন্ড টাওয়ার", "Crystal Brick Rows", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFF22D3EE), 6, 5, 350, 3, "CRYSTAL")
        addGame("brick_ruby", "Ruby Vault Smash", "রুবি ভল্ট", "Crimson Speed Bricks", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFFE11D48), 5, 6, 320, 3, "RUBY")
        addGame("brick_wide", "Chill Wide Paddle", "ইজি ওয়াইড প্যাডল", "Extra-Wide Easy Paddle", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFF34D399), 4, 7, 220, 2, "EASY")
        addGame("brick_galaxy", "Galaxy Bounce", "গ্যালাক্সি বাউন্স", "Cosmic Checker Wall", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFF818CF8), 6, 8, 340, 3, "GALAXY")
        addGame("brick_master", "Grandmaster Wall", "গ্র্যান্ডমাস্টার ওয়াল", "7-Row Precision Wall", ArcadeCategory.ACTION, ArcadeEngineType.BRICK_BREAKER, Color(0xFFFB923C), 7, 9, 440, 4, "EXPERT")

        // -----------------------------------------------------------------
        // 9. TAP REFLEX, WHACK & SPEED CHALLENGES (10 Games)
        // -----------------------------------------------------------------
        addGame("ref_whack", "Whack-a-Crown", "হোয়াক-আ-ক্রাউন", "25s Rapid Crown Tap", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFFFACC15), 3, 0, 240, 2, "WHACK")
        addGame("ref_gem_rush", "Diamond Tap Rush", "ডায়মন্ড ট্যাপ রাশ", "Tap Blue Gems, Avoid Bombs", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFF38BDF8), 3, 1, 260, 2, "GEMS")
        addGame("ref_stroop", "Color Stroop Sprint", "কালার স্ট্রুপ", "Match INK Color Fast!", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFFA855F7), 4, 2, 280, 3, "BRAIN")
        addGame("ref_reaction", "Pro Reaction Timer", "রিঅ্যাকশন টেস্ট", "Tap When Green (ms)", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFF10B981), 1, 3, 220, 2, "SPEED")
        addGame("ref_sniper", "Target Sniper 4×4", "টার্গেট স্নাইপার", "Hit 16 Moving Targets", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFFE11D48), 4, 0, 300, 3, "4×4")
        addGame("ref_balloon", "Balloon Pop Blitz", "বেলুন পপ ব্লিটজ", "Pop Glowing Balloons", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFFEC4899), 3, 4, 230, 2, "POP")
        addGame("ref_speed_tap", "15s Rapid Clicker", "১৫ সেকেন্ড স্পিড", "Beat 70 Taps in 15s!", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFFFB923C), 1, 5, 220, 2, "15 SEC")
        addGame("ref_meteor", "Meteor Shield Tap", "মিটিওর শিল্ড", "Tap Falling Meteors", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFF2DD4BF), 4, 1, 290, 3, "DEFEND")
        addGame("ref_number_order", "1-to-16 Speed Tap", "১-১৬ স্পিড ট্যাপ", "Tap 1 to 16 in Order!", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFF818CF8), 4, 6, 320, 3, "ORDER")
        addGame("ref_odd_one", "Spot the Odd Tile", "আলাদা রঙ খুঁজুন", "Find Different Shade!", ArcadeCategory.REFLEX, ArcadeEngineType.TAP_REFLEX, Color(0xFF34D399), 4, 7, 290, 3, "VISION")

        // -----------------------------------------------------------------
        // 10. REVERSI / OTHELLO STRATEGY (6 Games)
        // -----------------------------------------------------------------
        addGame("rev_classic8", "Classic Othello 8×8", "ক্লাসিক ওথেলো ৮×৮", "Full 8×8 Disc Flip AI", ArcadeCategory.STRATEGY, ArcadeEngineType.REVERSI_OTHELLO, Color(0xFF10B981), 8, 0, 380, 4, "8×8")
        addGame("rev_mini6", "Mini Reversi 6×6", "মিনি রিভার্সি ৬×৬", "Fast 6×6 Strategy", ArcadeCategory.STRATEGY, ArcadeEngineType.REVERSI_OTHELLO, Color(0xFF34D399), 6, 0, 280, 2, "6×6")
        addGame("rev_royal_gold", "Royal Gold Othello", "রয়্যাল গোল্ড ওথেলো", "Gold & Obsidian Discs", ArcadeCategory.STRATEGY, ArcadeEngineType.REVERSI_OTHELLO, Color(0xFFF5C451), 8, 1, 390, 4, "GOLD")
        addGame("rev_neon", "Neon Cyber Flip", "নিয়ন ফ্লিপ", "Electric 6×6 Arena", ArcadeCategory.STRATEGY, ArcadeEngineType.REVERSI_OTHELLO, Color(0xFF38BDF8), 6, 2, 290, 3, "NEON")
        addGame("rev_ruby", "Crimson Court 8×8", "ক্রিমসন ওথেলো", "Ruby & Pearl Discs", ArcadeCategory.STRATEGY, ArcadeEngineType.REVERSI_OTHELLO, Color(0xFFE11D48), 8, 3, 390, 4, "RUBY")
        addGame("rev_2p", "2P Pass-Play Reversi", "২P রিভার্সি", "Local 2-Player Board", ArcadeCategory.STRATEGY, ArcadeEngineType.REVERSI_OTHELLO, Color(0xFFA855F7), 8, 4, 340, 3, "2P")

        // -----------------------------------------------------------------
        // 11. SUDOKU & MATH LOGIC (5 Games)
        // -----------------------------------------------------------------
        addGame("math_sudoku4", "Mini Sudoku 4×4", "মিনি সুডোকু ৪×৪", "Fill 1–4 Every Row/Box", ArcadeCategory.BRAIN, ArcadeEngineType.SUDOKU_MATH, Color(0xFF38BDF8), 4, 0, 260, 2, "4×4")
        addGame("math_sudoku6", "Pro Sudoku 6×6", "প্রো সুডোকু ৬×৬", "Fill 1–6 Every Row/Box", ArcadeCategory.BRAIN, ArcadeEngineType.SUDOKU_MATH, Color(0xFFA855F7), 6, 1, 360, 4, "6×6")
        addGame("math_sprint_add", "Mental Math Sprint", "ম্যাথ স্প্রিন্ট", "Solve 12 Quick Sums", ArcadeCategory.BRAIN, ArcadeEngineType.SUDOKU_MATH, Color(0xFF34D399), 4, 2, 250, 2, "MATH")
        addGame("math_multiply", "Times Table Blitz", "গুণ স্প্রিন্ট", "Fast Multiplication Quiz", ArcadeCategory.BRAIN, ArcadeEngineType.SUDOKU_MATH, Color(0xFFF59E0B), 4, 3, 280, 3, "× PRO")
        addGame("math_magic3", "Magic Square 15", "ম্যাজিক স্কয়ার ১৫", "Every Line Sums to 15", ArcadeCategory.BRAIN, ArcadeEngineType.SUDOKU_MATH, Color(0xFFF43F5E), 3, 4, 310, 3, "SUM 15")

        // -----------------------------------------------------------------
        // 12. SIMON SAYS, YATZY DICE, HIGH-LOW & BATTLESHIP (4 Games)
        // -----------------------------------------------------------------
        addGame("cls_simon", "Simon Color Memory", "সাইমন কালার মেমোরি", "Repeat Glowing Sequence", ArcadeCategory.BRAIN, ArcadeEngineType.CLASSIC_DUEL, Color(0xFF38BDF8), 4, 0, 280, 3, "SIMON")
        addGame("cls_yatzy", "Royal 5-Dice Yatzy", "রয়্যাল ৫-ডাইস ইয়াটজি", "Hold & Roll for Combos", ArcadeCategory.BRAIN, ArcadeEngineType.CLASSIC_DUEL, Color(0xFFF5C451), 5, 1, 300, 3, "5 DICE")
        addGame("cls_highlow", "High-Low Card Duel", "হাই-লো কার্ড ডুয়েল", "Predict Higher or Lower", ArcadeCategory.BRAIN, ArcadeEngineType.CLASSIC_DUEL, Color(0xFFE11D48), 1, 2, 240, 2, "CARDS")
        addGame("cls_battleship", "Naval Battleship 6×6", "নেভাল ব্যাটলশিপ", "Sink All Hidden Ships!", ArcadeCategory.BRAIN, ArcadeEngineType.CLASSIC_DUEL, Color(0xFF2DD4BF), 6, 3, 360, 4, "NAVAL")
    }
}

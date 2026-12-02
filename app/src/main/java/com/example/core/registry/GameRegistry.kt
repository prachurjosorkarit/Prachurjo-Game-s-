package com.example.core.registry

import androidx.annotation.DrawableRes
import com.example.R

enum class GameCategory(val label: String) {
    ALL("All"),
    BOARD("Board"),
    STRATEGY("Strategy"),
    TRADITIONAL("Traditional"),
    PUZZLE("Puzzle"),
    ARCADE("Arcade"),
    CARD("Card")
}

enum class GamePlayMode(val label: String, val subtitle: String) {
    LOCAL_2P("Local 2P", "Pass & Play on one device"),
    LOCAL_4P("Local 4P", "2v2 Partners across board"),
    VS_AI("Player vs AI", "Smart offline opponent"),
    PRACTICE("Practice", "Free play & skill training"),
    PUZZLES("Puzzles", "Validated tactical puzzles")
}

enum class GameStatus {
    AVAILABLE,
    COMING_SOON
}

/**
 * Common GameDescriptor interface so future games can be registered
 * as independent modules without rewriting Home, Games, or navigation.
 */
data class GameDescriptor(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: GameCategory,
    val status: GameStatus,
    val version: String,
    val description: String,
    val supportedModes: List<GamePlayMode>,
    val route: String,
    @DrawableRes val heroDrawableRes: Int? = null,
    val accentHex: Long = 0xFF2563EB,
    val playersLabel: String = "1–2 Players",
    val averageMinutes: Int = 10
)

object GameRegistry {
    const val GAME_CARROM = "carrom"
    const val GAME_CHESS = "chess"
    const val GAME_SIXTEEN_GUTI = "sixteen_guti"

    val playableGames: List<GameDescriptor> = listOf(
        GameDescriptor(
            id = GAME_CARROM,
            name = "Carrom",
            subtitle = "Realistic 3D Physics Board",
            category = GameCategory.BOARD,
            status = GameStatus.AVAILABLE,
            version = "1.0.0",
            description = "Authentic tabletop Carrom with deterministic physics, striker aim & power control, Queen & Cover rules, 2P/4P local modes, Practice, and shot-evaluating AI.",
            supportedModes = listOf(
                GamePlayMode.VS_AI,
                GamePlayMode.LOCAL_2P,
                GamePlayMode.LOCAL_4P,
                GamePlayMode.PRACTICE
            ),
            route = "play/carrom",
            heroDrawableRes = R.drawable.img_hero_carrom,
            accentHex = 0xFFB45309,
            playersLabel = "1–4 Players",
            averageMinutes = 12
        ),
        GameDescriptor(
            id = GAME_CHESS,
            name = "Chess",
            subtitle = "FIDE Rules • 3D & 2D Views",
            category = GameCategory.STRATEGY,
            status = GameStatus.AVAILABLE,
            version = "1.0.0",
            description = "Complete standard Chess with castling, en passant, promotion, check/checkmate, draw detection, SAN notation, chess clocks, tactical puzzles, and 5-level alpha-beta AI.",
            supportedModes = listOf(
                GamePlayMode.VS_AI,
                GamePlayMode.LOCAL_2P,
                GamePlayMode.PRACTICE,
                GamePlayMode.PUZZLES
            ),
            route = "play/chess",
            heroDrawableRes = R.drawable.img_hero_chess,
            accentHex = 0xFF2563EB,
            playersLabel = "1–2 Players",
            averageMinutes = 15
        ),
        GameDescriptor(
            id = GAME_SIXTEEN_GUTI,
            name = "16 Guti",
            subtitle = "Sholo Guti • Traditional Strategy",
            category = GameCategory.TRADITIONAL,
            status = GameStatus.AVAILABLE,
            version = "1.0.0",
            description = "Classic South Asian 37-point Sholo Guti with multi-jump chain captures, documented regional rule variants, 3D & 2D views, undo, and alpha-beta tactical AI.",
            supportedModes = listOf(
                GamePlayMode.VS_AI,
                GamePlayMode.LOCAL_2P,
                GamePlayMode.PRACTICE
            ),
            route = "play/sixteen_guti",
            heroDrawableRes = R.drawable.img_hero_shologuti,
            accentHex = 0xFF0F766E,
            playersLabel = "1–2 Players",
            averageMinutes = 10
        )
    )

    val comingSoonGames: List<GameDescriptor> = listOf(
        comingSoon("ludo", "Ludo", "Classic 4-player race board", GameCategory.BOARD, 0xFFDC2626),
        comingSoon("checkers", "Checkers", "King-me diagonal captures", GameCategory.BOARD, 0xFF9A3412),
        comingSoon("backgammon", "Backgammon", "Dice & doubling cube tactics", GameCategory.BOARD, 0xFF78350F),
        comingSoon("reversi", "Reversi", "Disc-flipping territory battle", GameCategory.STRATEGY, 0xFF15803D),
        comingSoon("connect_four", "Connect Four", "Vertical 4-in-a-row duel", GameCategory.BOARD, 0xFF2563EB),
        comingSoon("tic_tac_toe", "Tic Tac Toe", "Quick 3×3 & 5×5 grids", GameCategory.BOARD, 0xFF4F46E5),
        comingSoon("dots_boxes", "Dots & Boxes", "Classic pen-and-paper chains", GameCategory.BOARD, 0xFF0284C7),
        comingSoon("sudoku", "Sudoku", "Clean 9×9 logic grids", GameCategory.PUZZLE, 0xFF0D9488),
        comingSoon("game_2048", "2048", "Tile merging number puzzle", GameCategory.PUZZLE, 0xFFD97706),
        comingSoon("block_puzzle", "Block Puzzle", "Wooden polyomino board", GameCategory.PUZZLE, 0xFFB45309),
        comingSoon("minesweeper", "Minesweeper", "Classic minefield deduction", GameCategory.PUZZLE, 0xFF475569),
        comingSoon("snake", "Snake", "Modern precision arcade", GameCategory.ARCADE, 0xFF16A34A),
        comingSoon("brick_breaker", "Brick Breaker", "Physics paddle & ricochet", GameCategory.ARCADE, 0xFFEA580C),
        comingSoon("solitaire", "Solitaire", "Klondike offline card deck", GameCategory.CARD, 0xFF1E40AF),
        comingSoon("memory_cards", "Memory Cards", "Pattern recall card pairs", GameCategory.CARD, 0xFF7C3AED)
    )

    val allGames: List<GameDescriptor> = playableGames + comingSoonGames

    fun findById(id: String): GameDescriptor? = allGames.firstOrNull { it.id == id }

    private fun comingSoon(
        id: String,
        name: String,
        subtitle: String,
        category: GameCategory,
        accentHex: Long
    ) = GameDescriptor(
        id = id,
        name = name,
        subtitle = subtitle,
        category = category,
        status = GameStatus.COMING_SOON,
        version = "Planned",
        description = "Planned modular expansion for future releases of Prachurjo Games.",
        supportedModes = emptyList(),
        route = "",
        accentHex = accentHex
    )
}

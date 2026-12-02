package com.example.games.ludo

import androidx.compose.ui.graphics.Color

enum class LudoColor(
    val displayName: String,
    val bnName: String,
    val primary: Color,
    val dark: Color,
    val light: Color,
    val startTrackIndex: Int,
) {
    RED("Red", "লাল", Color(0xFFEF4444), Color(0xFF991B1B), Color(0xFFFEE2E2), 0),
    GREEN("Green", "সবুজ", Color(0xFF22C55E), Color(0xFF166534), Color(0xFFDCFCE7), 13),
    YELLOW("Yellow", "হলুদ", Color(0xFFEAB308), Color(0xFF854D0E), Color(0xFFFEF9C3), 26),
    BLUE("Blue", "নীল", Color(0xFF3B82F6), Color(0xFF1E40AF), Color(0xFFDBEAFE), 39),
}

/**
 * All 6 Offline Ludo Player Modes:
 * - 1 Player vs AI (1v1) & 1P vs 3 AI
 * - 2 Players (2 separate Dice)
 * - 2 Players Dual-Color (Each player controls 2 colors: P1 = Red+Blue, P2 = Green+Yellow!)
 * - 3 Players (3 separate Dice)
 * - 4 Players (4 separate Dice)
 */
enum class LudoMode(
    val label: String,
    val bnLabel: String,
    val activeColors: List<LudoColor>,
    val humanColors: Set<LudoColor>,
    val isDualColorTwoPlayer: Boolean = false,
) {
    ONE_PLAYER_AI(
        label = "1P vs AI",
        bnLabel = "১P বনাম AI",
        activeColors = listOf(LudoColor.RED, LudoColor.YELLOW),
        humanColors = setOf(LudoColor.RED),
    ),
    FOUR_PLAYER_AI(
        label = "1P vs 3 AI",
        bnLabel = "১P বনাম ৩ AI",
        activeColors = listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE),
        humanColors = setOf(LudoColor.RED),
    ),
    TWO_PLAYER_LOCAL(
        label = "2 Players",
        bnLabel = "২ প্লেয়ার",
        activeColors = listOf(LudoColor.RED, LudoColor.YELLOW),
        humanColors = setOf(LudoColor.RED, LudoColor.YELLOW),
    ),
    TWO_PLAYER_DUAL_COLOR(
        label = "2P Dual Color",
        bnLabel = "২P ডাবল কালার",
        activeColors = listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE),
        humanColors = setOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE),
        isDualColorTwoPlayer = true,
    ),
    THREE_PLAYER_LOCAL(
        label = "3 Players",
        bnLabel = "৩ প্লেয়ার",
        activeColors = listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW),
        humanColors = setOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW),
    ),
    FOUR_PLAYER_LOCAL(
        label = "4 Players",
        bnLabel = "৪ প্লেয়ার",
        activeColors = listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE),
        humanColors = setOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE),
    );

    /** For 2P Dual Color mode: Turn 0 = Player 1 (Red+Blue), Turn 1 = Player 2 (Green+Yellow). */
    val turnSeats: List<List<LudoColor>>
        get() = if (isDualColorTwoPlayer) {
            listOf(
                listOf(LudoColor.RED, LudoColor.BLUE),
                listOf(LudoColor.GREEN, LudoColor.YELLOW),
            )
        } else {
            activeColors.map { listOf(it) }
        }
}

data class LudoBoardTheme(
    val id: String,
    val name: String,
    val subtitle: String,
    val frameOuter: Color,
    val frameAccent: Color,
    val cellLight: Color,
    val cellBorder: Color,
    val starBg: Color,
)

data class LudoDiceSkin(
    val id: String,
    val name: String,
    val bodyTop: Color,
    val bodyBottom: Color,
    val border: Color,
    val pipNormal: Color,
    val pipSix: Color,
)

enum class LudoTokenSkinStyle {
    ROYAL_PIN,
    CROWN_JEWEL,
    NEON_ORB,
    STAR_BADGE,
    CLASSIC_WOOD,
    DIAMOND_PUCK,
}

data class LudoTokenSkin(
    val id: String,
    val name: String,
    val style: LudoTokenSkinStyle,
    val rimColor: Color,
    val glowColor: Color,
)

object LudoCatalog {
    val themes: List<LudoBoardTheme> = listOf(
        LudoBoardTheme("classic_wooden", "Classic Wooden", "Warm Teak & Ivory", Color(0xFF3E2215), Color(0xFFD4AF37), Color(0xFFFFF8EC), Color(0xFFD6C3A5), Color(0xFFFEF3C7)),
        LudoBoardTheme("premium_dark", "Premium Dark", "Obsidian Gold Club", Color(0xFF0B1120), Color(0xFFF5C451), Color(0xFF1E293B), Color(0xFF334155), Color(0xFF312E81)),
        LudoBoardTheme("marble_royal", "Marble Royal", "Alabaster & Silver", Color(0xFF1E293B), Color(0xFFE2E8F0), Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFFE0F2FE)),
        LudoBoardTheme("neon_cyber", "Neon Cyber", "Electric Synth Grid", Color(0xFF090517), Color(0xFF38BDF8), Color(0xFF151229), Color(0xFF3B2F63), Color(0xFF1E1B4B)),
        LudoBoardTheme("glass_frosted", "Glass Theme", "Crystal Frost Club", Color(0xFF0C4A6E), Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFF93C5FD), Color(0xFFBAE6FD)),
        LudoBoardTheme("nature_emerald", "Nature Theme", "Emerald Forest Felt", Color(0xFF064E3B), Color(0xFF34D399), Color(0xFFECFDF5), Color(0xFFA7F3D0), Color(0xFFD1FAE5)),
    )

    val diceSkins: List<LudoDiceSkin> = listOf(
        LudoDiceSkin("ivory_classic", "Ivory Classic", Color(0xFFFFFDF7), Color(0xFFE7E0D0), Color(0xFFD4AF37), Color(0xFF111827), Color(0xFFDC2626)),
        LudoDiceSkin("royal_gold", "24K Gold", Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFFFFFBEB), Color(0xFF3E1F08), Color(0xFFB91C1C)),
        LudoDiceSkin("obsidian_neon", "Obsidian Neon", Color(0xFF1E293B), Color(0xFF090D1A), Color(0xFF38BDF8), Color(0xFF38BDF8), Color(0xFFFACC15)),
        LudoDiceSkin("ruby_crystal", "Ruby Crystal", Color(0xFFFDA4AF), Color(0xFFBE123C), Color(0xFFFFE4E6), Color(0xFFFFFFFF), Color(0xFFFEF08A)),
        LudoDiceSkin("emerald_jade", "Emerald Jade", Color(0xFF6EE7B7), Color(0xFF047857), Color(0xFFECFDF5), Color(0xFF022C22), Color(0xFFFEF08A)),
        LudoDiceSkin("diamond_ice", "Diamond Ice", Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFFFFFFFF), Color(0xFF0C4A6E), Color(0xFFE11D48)),
    )

    val tokenSkins: List<LudoTokenSkin> = listOf(
        LudoTokenSkin("royal_pin", "3D Royal Pin", LudoTokenSkinStyle.ROYAL_PIN, Color.White, Color(0xFFFACC15)),
        LudoTokenSkin("crown_jewel", "Crown Jewels", LudoTokenSkinStyle.CROWN_JEWEL, Color(0xFFFEF08A), Color(0xFFF59E0B)),
        LudoTokenSkin("neon_orb", "Neon Orbs", LudoTokenSkinStyle.NEON_ORB, Color(0xFF7DD3FC), Color(0xFF38BDF8)),
        LudoTokenSkin("star_badge", "Star Badges", LudoTokenSkinStyle.STAR_BADGE, Color.White, Color(0xFF34D399)),
        LudoTokenSkin("classic_wood", "Carved Wood", LudoTokenSkinStyle.CLASSIC_WOOD, Color(0xFFFDE68A), Color(0xFFD97706)),
        LudoTokenSkin("diamond_puck", "Diamond Cut", LudoTokenSkinStyle.DIAMOND_PUCK, Color(0xFFE0F2FE), Color(0xFFE879F9)),
    )
}

/**
 * Authentic 15x15 Cross Ludo Coordinate System:
 * - Main loop has 52 cells (indices 0..51 clockwise starting from Red's start square (6,1))
 * - Progress per token:
 *   -1 = In Home Yard
 *   0..50 = On main 52-cell loop (globalIndex = (color.startTrackIndex + progress) % 52)
 *   51..55 = Colored Home Stretch (5 safe cells leading into center)
 *   56 = Finished inside Center Home Triangle!
 */
object LudoBoardGeometry {
    val mainTrack: List<Pair<Int, Int>> = listOf(
        6 to 1, 6 to 2, 6 to 3, 6 to 4, 6 to 5,
        5 to 6, 4 to 6, 3 to 6, 2 to 6, 1 to 6, 0 to 6,
        0 to 7, 0 to 8,
        1 to 8, 2 to 8, 3 to 8, 4 to 8, 5 to 8,
        6 to 9, 6 to 10, 6 to 11, 6 to 12, 6 to 13, 6 to 14,
        7 to 14, 8 to 14,
        8 to 13, 8 to 12, 8 to 11, 8 to 10, 8 to 9,
        9 to 8, 10 to 8, 11 to 8, 12 to 8, 13 to 8, 14 to 8,
        14 to 7, 14 to 6,
        13 to 6, 12 to 6, 11 to 6, 10 to 6, 9 to 6,
        8 to 5, 8 to 4, 8 to 3, 8 to 2, 8 to 1, 8 to 0,
        7 to 0, 6 to 0,
    )

    val safeTrackIndices: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    fun homeStretchCell(color: LudoColor, stepIndex: Int): Pair<Int, Int> {
        val s = stepIndex.coerceIn(0, 4)
        return when (color) {
            LudoColor.RED -> 7 to (1 + s)
            LudoColor.GREEN -> (1 + s) to 7
            LudoColor.YELLOW -> 7 to (13 - s)
            LudoColor.BLUE -> (13 - s) to 7
        }
    }

    fun yardSlotCoord(color: LudoColor, tokenIndex: Int): Pair<Float, Float> {
        val (baseR, baseC) = when (color) {
            LudoColor.RED -> 0f to 0f
            LudoColor.GREEN -> 0f to 9f
            LudoColor.YELLOW -> 9f to 9f
            LudoColor.BLUE -> 9f to 0f
        }
        val (dr, dc) = when (tokenIndex) {
            0 -> 1.85f to 1.85f
            1 -> 1.85f to 4.15f
            2 -> 4.15f to 1.85f
            else -> 4.15f to 4.15f
        }
        return (baseR + dr) to (baseC + dc)
    }

    fun homeFinishCoord(color: LudoColor, tokenIndex: Int): Pair<Float, Float> {
        val jitter = (tokenIndex - 1.5f) * 0.28f
        return when (color) {
            LudoColor.RED -> (7.5f + jitter) to 6.55f
            LudoColor.GREEN -> 6.55f to (7.5f + jitter)
            LudoColor.YELLOW -> (7.5f + jitter) to 8.45f
            LudoColor.BLUE -> 8.45f to (7.5f + jitter)
        }
    }

    fun tokenBoardCoord(color: LudoColor, tokenIndex: Int, progress: Int): Pair<Float, Float> {
        return when {
            progress < 0 -> yardSlotCoord(color, tokenIndex)
            progress in 0..50 -> {
                val globalIdx = (color.startTrackIndex + progress) % 52
                val (r, c) = mainTrack[globalIdx]
                (r + 0.5f) to (c + 0.5f)
            }
            progress in 51..55 -> {
                val (r, c) = homeStretchCell(color, progress - 51)
                (r + 0.5f) to (c + 0.5f)
            }
            else -> homeFinishCoord(color, tokenIndex)
        }
    }

    fun globalTrackIndex(color: LudoColor, progress: Int): Int? {
        if (progress !in 0..50) return null
        return (color.startTrackIndex + progress) % 52
    }
}

data class LudoGameState(
    val mode: LudoMode = LudoMode.FOUR_PLAYER_AI,
    val tokens: Map<LudoColor, List<Int>> = defaultTokens(LudoMode.FOUR_PLAYER_AI),
    val currentTurnIndex: Int = 0,
    val diceValue: Int = 6,
    val playerLastDice: Map<LudoColor, Int> = LudoColor.entries.associateWith { 6 },
    val hasRolled: Boolean = false,
    val consecutiveSixes: Int = 0,
    val finishedSeats: List<Int> = emptyList(),
    val winnerLabel: String? = null,
    val winnerColor: LudoColor? = null,
    val statusText: String = "Tap your active Dice to Roll!",
    val lastCaptureCoord: Pair<Float, Float>? = null,
) {
    val activeColorsForTurn: List<LudoColor>
        get() = mode.turnSeats[currentTurnIndex % mode.turnSeats.size]

    val activeColor: LudoColor
        get() = activeColorsForTurn.first()

    val isCurrentHuman: Boolean
        get() = activeColorsForTurn.any { it in mode.humanColors }

    companion object {
        fun defaultTokens(mode: LudoMode): Map<LudoColor, List<Int>> =
            mode.activeColors.associateWith { listOf(-1, -1, -1, -1) }
    }
}

object LudoRulesEngine {
    const val HOME_GOAL = 56

    fun canMoveToken(progress: Int, roll: Int): Boolean {
        if (progress >= HOME_GOAL) return false
        if (progress == -1) return roll == 6
        return progress + roll <= HOME_GOAL
    }

    /** Returns all movable (LudoColor, tokenIndex) pairs for the active player (supports 2P Dual Color!). */
    fun movableTokens(state: LudoGameState, roll: Int = state.diceValue): List<Pair<LudoColor, Int>> {
        val out = mutableListOf<Pair<LudoColor, Int>>()
        for (color in state.activeColorsForTurn) {
            val list = state.tokens[color] ?: continue
            list.indices.forEach { idx ->
                if (canMoveToken(list[idx], roll)) {
                    out.add(color to idx)
                }
            }
        }
        return out
    }

    /** Backwards-compatible helper for single-color turns */
    fun movableTokenIndices(state: LudoGameState, roll: Int = state.diceValue): List<Int> {
        val list = state.tokens[state.activeColor] ?: return emptyList()
        return list.indices.filter { canMoveToken(list[it], roll) }
    }

    fun targetProgress(currentProgress: Int, roll: Int): Int {
        return if (currentProgress == -1) 0 else currentProgress + roll
    }

    fun chooseAiToken(state: LudoGameState, roll: Int): Int? =
        chooseAiMove(state, roll)?.second

    fun chooseAiMove(state: LudoGameState, roll: Int): Pair<LudoColor, Int>? {
        val movable = movableTokens(state, roll)
        if (movable.isEmpty()) return null
        val friendlySet = state.activeColorsForTurn.toSet()

        return movable.maxByOrNull { (color, idx) ->
            val cur = state.tokens[color]!![idx]
            val next = targetProgress(cur, roll)
            var score = next * 2

            if (next == HOME_GOAL) score += 1200

            val nextGlobal = LudoBoardGeometry.globalTrackIndex(color, next)
            if (nextGlobal != null && nextGlobal !in LudoBoardGeometry.safeTrackIndices) {
                val hitsOpponent = state.tokens.any { (otherCol, otherList) ->
                    otherCol !in friendlySet && otherList.any { op ->
                        LudoBoardGeometry.globalTrackIndex(otherCol, op) == nextGlobal
                    }
                }
                if (hitsOpponent) score += 980
            }

            if (cur == -1 && roll == 6) score += 640
            if (nextGlobal != null && nextGlobal in LudoBoardGeometry.safeTrackIndices) score += 330
            if (cur <= 50 && next in 51..55) score += 460
            val curGlobal = LudoBoardGeometry.globalTrackIndex(color, cur)
            if (curGlobal != null && curGlobal !in LudoBoardGeometry.safeTrackIndices) score += 110
            score
        }
    }

    fun nextTurnIndex(state: LudoGameState): Int {
        val count = state.mode.turnSeats.size
        var idx = (state.currentTurnIndex + 1) % count
        var guard = 0
        while (idx in state.finishedSeats && guard < count) {
            idx = (idx + 1) % count
            guard++
        }
        return idx
    }
}

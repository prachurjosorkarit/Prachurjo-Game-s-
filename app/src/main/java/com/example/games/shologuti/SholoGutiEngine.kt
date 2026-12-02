package com.example.games.shologuti

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

/**
 * Authentic Traditional Bangladesh / Bengal Sholo Guti (16 Beads) 37-Node Board!
 *
 * Geometry in normalized coordinates (row 0..8, col 0..4):
 * - Top Crown Triangle (6 nodes):
 *     Row 0: col 0, 2, 4  (IDs 0, 1, 2)
 *     Row 1: col 1, 2, 3  (IDs 3, 4, 5)
 * - Central 5x5 Grid (25 nodes):
 *     Row 2..6, col 0..4  (IDs 6..30, where ID = 6 + (row-2)*5 + col)
 *     Center empty node at start = Row 4, Col 2 (ID 18)
 * - Bottom Crown Triangle (6 nodes):
 *     Row 7: col 1, 2, 3  (IDs 31, 32, 33)
 *     Row 8: col 0, 2, 4  (IDs 34, 35, 36)
 *
 * Starting Setup:
 * - Top / AI (16 beads): Rows 0, 1, 2, 3 (IDs 0..15)
 * - Empty: Row 4 (IDs 16..20 -> wait! Let's check exact count!)
 *   Wait: Row 0(3) + Row 1(3) + Row 2(5) + Row 3(5) = 16 beads!!
 *   Row 4 has 5 nodes (IDs 16, 17, 18, 19, 20) — ALL 5 middle row nodes start EMPTY!
 *   Row 5(5) + Row 6(5) + Row 7(3) + Row 8(3) = 16 beads!! (IDs 21..36)
 *   16 + 5 + 16 = 37 exact authentic Sholo Guti nodes!
 */
data class GutiNode(
    val id: Int,
    val row: Int,
    val col: Int,
    val nx: Float, // 0.08f .. 0.92f
    val ny: Float, // 0.06f .. 0.94f
)

enum class GutiPlayer {
    PLAYER_1, // Bottom (16 Gold/Sapphire Beads)
    PLAYER_2; // Top / AI (16 Ruby Beads)

    fun opposite(): GutiPlayer = if (this == PLAYER_1) PLAYER_2 else PLAYER_1
}

enum class GutiDifficulty(val label: String, val depth: Int) {
    EASY("Beginner", 1),
    MEDIUM("Club Pro", 2),
    HARD("Master", 3),
}

data class GutiMove(
    val fromId: Int,
    val toId: Int,
    val capturedId: Int? = null,
) {
    val isCapture: Boolean get() = capturedId != null
}

data class SholoGutiTheme(
    val id: String,
    val name: String,
    val boardBg: Color,
    val frameColor: Color,
    val lineColor: Color,
    val p1Fill: Color,
    val p1Rim: Color,
    val p2Fill: Color,
    val p2Rim: Color,
)

object SholoGutiCatalog {
    val themes = listOf(
        SholoGutiTheme("heritage_teak", "Heritage Teak", Color(0xFFF3DEC0), Color(0xFF3E2215), Color(0xFF5C3420), Color(0xFF0284C7), Color(0xFFBAE6FD), Color(0xFFDC2626), Color(0xFFFCA5A5)),
        SholoGutiTheme("emerald_felt", "Royal Emerald", Color(0xFF064E3B), Color(0xFF022C22), Color(0xFF6EE7B7), Color(0xFFFACC15), Color(0xFFFEF08A), Color(0xFFFB7185), Color(0xFFFFE4E6)),
        SholoGutiTheme("obsidian_gold", "Obsidian Gold", Color(0xFF0F172A), Color(0xFF020617), Color(0xFF38BDF8), Color(0xFFF5C451), Color(0xFFFEF9C3), Color(0xFFEC4899), Color(0xFFFBCFE8)),
    )
}

data class SholoGutiState(
    val board: List<GutiPlayer?> = SholoGutiEngine.initialBoard(),
    val turn: GutiPlayer = GutiPlayer.PLAYER_1,
    val chainLockedNodeId: Int? = null, // Non-null when a bead just captured and can chain-jump again!
    val chainCount: Int = 0,
    val lastMove: GutiMove? = null,
    val winner: GutiPlayer? = null,
) {
    val p1Remaining: Int get() = board.count { it == GutiPlayer.PLAYER_1 }
    val p2Remaining: Int get() = board.count { it == GutiPlayer.PLAYER_2 }
}

object SholoGutiEngine {
    val nodes: List<GutiNode> = buildList {
        fun addNode(id: Int, row: Int, col: Int) {
            val nx = 0.12f + (col / 4f) * 0.76f
            val ny = 0.06f + (row / 8f) * 0.88f
            add(GutiNode(id, row, col, nx, ny))
        }
        // Top crown (IDs 0..5)
        addNode(0, 0, 0); addNode(1, 0, 2); addNode(2, 0, 4)
        addNode(3, 1, 1); addNode(4, 1, 2); addNode(5, 1, 3)
        // Central 5x5 grid (IDs 6..30)
        var id = 6
        for (r in 2..6) {
            for (c in 0..4) {
                addNode(id++, r, c)
            }
        }
        // Bottom crown (IDs 31..36)
        addNode(31, 7, 1); addNode(32, 7, 2); addNode(33, 7, 3)
        addNode(34, 8, 0); addNode(35, 8, 2); addNode(36, 8, 4)
    }

    val edges: List<Pair<Int, Int>> = buildList {
        fun link(a: Int, b: Int) {
            if (a < b) add(a to b) else add(b to a)
        }
        // Top Crown horizontal & converging lines to apex node (row 2, col 2 = ID 8)
        link(0, 1); link(1, 2)
        link(3, 4); link(4, 5)
        link(0, 3); link(3, 8)
        link(1, 4); link(4, 8)
        link(2, 5); link(5, 8)

        // Central 5x5 grid (rows 2..6, cols 0..4)
        fun gridId(r: Int, c: Int) = 6 + (r - 2) * 5 + c
        for (r in 2..6) {
            for (c in 0..4) {
                val cur = gridId(r, c)
                if (c < 4) link(cur, gridId(r, c + 1)) // horizontal
                if (r < 6) link(cur, gridId(r + 1, c)) // vertical
                // Authentic Alquerque / Sholo Guti diagonals exist on nodes where (r + c) is even!
                if ((r + c) % 2 == 0) {
                    if (r < 6 && c < 4) link(cur, gridId(r + 1, c + 1))
                    if (r < 6 && c > 0) link(cur, gridId(r + 1, c - 1))
                }
            }
        }

        // Bottom Crown lines diverging from bottom apex (row 6, col 2 = ID 28)
        link(28, 31); link(31, 34)
        link(28, 32); link(32, 35)
        link(28, 33); link(33, 36)
        link(31, 32); link(32, 33)
        link(34, 35); link(35, 36)
    }.distinct()

    val adjacency: Map<Int, List<Int>> = buildMap {
        val m = mutableMapOf<Int, MutableList<Int>>()
        for ((a, b) in edges) {
            m.getOrPut(a) { mutableListOf() }.add(b)
            m.getOrPut(b) { mutableListOf() }.add(a)
        }
        for ((k, v) in m) put(k, v.toList())
    }

    /** Precomputed collinear jump triples: (fromId, overId, landId) along exact straight board lines */
    val jumpTriples: Map<Int, List<Pair<Int, Int>>> = buildMap {
        val byCoord = nodes.associateBy { it.row to it.col }
        for (a in nodes) {
            val jumps = mutableListOf<Pair<Int, Int>>()
            val neighbors = adjacency[a.id].orEmpty()
            for (midId in neighbors) {
                val mid = nodes[midId]
                val dr = mid.row - a.row
                val dc = mid.col - a.col
                // Landing node must be directly collinear with same step (dr, dc) AND connected to mid!
                val land = byCoord[(mid.row + dr) to (mid.col + dc)]
                if (land != null && land.id in adjacency[midId].orEmpty()) {
                    jumps.add(midId to land.id)
                }
            }
            put(a.id, jumps)
        }
    }

    fun initialBoard(): List<GutiPlayer?> = List(37) { id ->
        when {
            id in 0..15 -> GutiPlayer.PLAYER_2 // Top 16 beads
            id in 21..36 -> GutiPlayer.PLAYER_1 // Bottom 16 beads
            else -> null // Middle 5 nodes (16..20) start empty
        }
    }

    fun legalMovesForNode(state: SholoGutiState, nodeId: Int): List<GutiMove> {
        if (state.winner != null) return emptyList()
        if (state.board[nodeId] != state.turn) return emptyList()
        if (state.chainLockedNodeId != null && state.chainLockedNodeId != nodeId) return emptyList()

        val opp = state.turn.opposite()
        val captures = mutableListOf<GutiMove>()
        for ((overId, landId) in jumpTriples[nodeId].orEmpty()) {
            if (state.board[overId] == opp && state.board[landId] == null) {
                captures.add(GutiMove(nodeId, landId, capturedId = overId))
            }
        }
        // During a chain multi-jump, only further captures from the same bead are allowed
        if (state.chainLockedNodeId != null) return captures

        val slides = adjacency[nodeId].orEmpty()
            .filter { state.board[it] == null }
            .map { GutiMove(nodeId, it) }

        return captures + slides
    }

    fun allLegalMoves(state: SholoGutiState): List<GutiMove> {
        if (state.winner != null) return emptyList()
        if (state.chainLockedNodeId != null) return legalMovesForNode(state, state.chainLockedNodeId)
        val out = mutableListOf<GutiMove>()
        for (id in 0 until 37) {
            if (state.board[id] == state.turn) {
                out.addAll(legalMovesForNode(state, id))
            }
        }
        return out
    }

    fun applyMove(state: SholoGutiState, move: GutiMove): SholoGutiState {
        val nextBoard = state.board.toMutableList()
        val mover = nextBoard[move.fromId] ?: return state
        nextBoard[move.fromId] = null
        nextBoard[move.toId] = mover
        if (move.capturedId != null) {
            nextBoard[move.capturedId] = null
        }
        val finalized = nextBoard.toList()
        val opp = mover.opposite()

        // Check immediate victory if opponent has 0 beads left
        if (finalized.none { it == opp }) {
            return state.copy(
                board = finalized,
                chainLockedNodeId = null,
                chainCount = if (move.isCapture) state.chainCount + 1 else 0,
                lastMove = move,
                winner = mover,
            )
        }

        // Check if chain multi-capture is available from landing node!
        if (move.isCapture) {
            val probe = state.copy(board = finalized, turn = mover, chainLockedNodeId = move.toId)
            val moreCaptures = legalMovesForNode(probe, move.toId)
            if (moreCaptures.isNotEmpty()) {
                return state.copy(
                    board = finalized,
                    turn = mover,
                    chainLockedNodeId = move.toId,
                    chainCount = state.chainCount + 1,
                    lastMove = move,
                )
            }
        }

        val nextTurn = opp
        val nextState = state.copy(
            board = finalized,
            turn = nextTurn,
            chainLockedNodeId = null,
            chainCount = if (move.isCapture) state.chainCount + 1 else 0,
            lastMove = move,
        )
        // If next player has no legal moves, current mover wins!
        return if (allLegalMoves(nextState).isEmpty()) {
            nextState.copy(winner = mover)
        } else {
            nextState
        }
    }

    fun endChainTurn(state: SholoGutiState): SholoGutiState {
        if (state.chainLockedNodeId == null) return state
        return state.copy(
            turn = state.turn.opposite(),
            chainLockedNodeId = null,
            chainCount = 0,
        )
    }

    fun pickAiMove(state: SholoGutiState, difficulty: GutiDifficulty): GutiMove? {
        val moves = allLegalMoves(state)
        if (moves.isEmpty()) return null
        val captures = moves.filter { it.isCapture }
        if (difficulty == GutiDifficulty.EASY) {
            return if (captures.isNotEmpty()) captures.random() else moves.random()
        }

        val maximizingP2 = state.turn == GutiPlayer.PLAYER_2
        val scored = moves.map { move ->
            val after = applyMove(state, move)
            val score = minimax(after, difficulty.depth - 1, Int.MIN_VALUE / 2, Int.MAX_VALUE / 2, maximizingP2)
            move to score
        }
        return scored.maxByOrNull { it.second }?.first
    }

    private fun minimax(
        state: SholoGutiState,
        depth: Int,
        alpha: Int,
        beta: Int,
        aiIsP2: Boolean,
    ): Int {
        if (state.winner != null) {
            val aiWon = (state.winner == GutiPlayer.PLAYER_2) == aiIsP2
            return if (aiWon) 10000 + depth else -10000 - depth
        }
        if (depth <= 0) return evaluate(state, aiIsP2)

        val moves = allLegalMoves(state).sortedByDescending { if (it.isCapture) 1 else 0 }
        if (moves.isEmpty()) return evaluate(state, aiIsP2)

        val isAiTurn = (state.turn == GutiPlayer.PLAYER_2) == aiIsP2
        var a = alpha
        var b = beta
        if (isAiTurn) {
            var best = Int.MIN_VALUE / 2
            for (m in moves.take(18)) {
                val sc = minimax(applyMove(state, m), depth - 1, a, b, aiIsP2)
                if (sc > best) best = sc
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE / 2
            for (m in moves.take(18)) {
                val sc = minimax(applyMove(state, m), depth - 1, a, b, aiIsP2)
                if (sc < best) best = sc
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    private fun evaluate(state: SholoGutiState, aiIsP2: Boolean): Int {
        var score = 0
        for (n in nodes) {
            val owner = state.board[n.id] ?: continue
            val centerControl = (4 - abs(n.row - 4)) * 4 + (2 - abs(n.col - 2)) * 4
            val valBead = 120 + centerControl
            val isAi = (owner == GutiPlayer.PLAYER_2) == aiIsP2
            score += if (isAi) valBead else -valBead
        }
        return score
    }
}

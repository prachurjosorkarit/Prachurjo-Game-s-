package com.example.games.sixteenguti.engine

import kotlin.math.abs
import kotlin.random.Random

enum class GutiPlayer(val label: String) {
    PLAYER_ONE("Player 1 (Ivory)"),
    PLAYER_TWO("Player 2 (Ebony)");
    fun opposite(): GutiPlayer = if (this == PLAYER_ONE) PLAYER_TWO else PLAYER_ONE
}

enum class SixteenGutiMode(val label: String) {
    VS_AI("Player vs AI"),
    LOCAL_2P("Local 2P"),
    PRACTICE("Practice")
}

enum class SixteenGutiDifficulty(val label: String, val searchDepth: Int, val noise: Int) {
    BEGINNER("Beginner", 1, 35),
    NORMAL("Normal", 2, 10),
    EXPERT("Expert", 3, 0)
}

/**
 * Documented regional rule variants for 16 Guti (Sholo Guti):
 * - STANDARD_OPTIONAL_CAPTURE (default): Classic Bangladeshi/Indian Sholo Guti on the 37-point board.
 *   Players may move 1 step along any drawn line or capture by jumping over an adjacent opponent bead
 *   along a straight board line to an empty point immediately beyond it. Multi-jump chain captures are
 *   supported in a single turn, and players may optionally end a chain or choose a non-capture move.
 * - TOURNAMENT_MANDATORY_CAPTURE: Strict tournament variant where captures are mandatory whenever
 *   available, and multi-jump capture chains must continue until no further capture exists for that bead.
 */
enum class SixteenGutiRuleVariant(val label: String, val description: String) {
    STANDARD_OPTIONAL_CAPTURE(
        "Standard Sholo Guti (Default)",
        "Classic 37-point South Asian rules. Single steps & straight-line jump captures with multi-jump combos; captures are optional."
    ),
    TOURNAMENT_MANDATORY_CAPTURE(
        "Tournament (Mandatory Capture)",
        "Strict competitive rules on the 37-point board. Captures and follow-up multi-jumps are mandatory whenever legal."
    )
}

data class GutiNode(
    val id: Int,
    val gridX: Int, // 0..4
    val gridY: Int, // 0..8
    val label: String
)

data class GutiJump(
    val from: Int,
    val over: Int,
    val to: Int
)

data class GutiMove(
    val from: Int,
    val to: Int,
    val capturedNode: Int? = null
) {
    val isCapture: Boolean get() = capturedNode != null
}

enum class SixteenGutiOutcome {
    ONGOING,
    PLAYER_ONE_WINS,
    PLAYER_TWO_WINS,
    DRAW_STAGNATION
}

/**
 * Canonical 37-point Sholo Guti board graph:
 * - Top Triangle Crown (6 points): row 0 (cols 0,2,4), row 1 (cols 1,2,3) -> connected through apex (2,2)
 * - Central 5x5 Alquerque Grid (25 points): rows 2..6, cols 0..4 with orthogonal edges + even-parity diagonals
 * - Bottom Triangle Crown (6 points): row 7 (cols 1,2,3), row 8 (cols 0,2,4) -> connected through apex (2,6)
 */
object SixteenGutiBoardGraph {

    val nodes: List<GutiNode> = buildList {
        var id = 0
        // Top crown (0..5)
        add(GutiNode(id++, 0, 0, "A9"))
        add(GutiNode(id++, 2, 0, "C9"))
        add(GutiNode(id++, 4, 0, "E9"))
        add(GutiNode(id++, 1, 1, "B8"))
        add(GutiNode(id++, 2, 1, "C8"))
        add(GutiNode(id++, 3, 1, "D8"))
        // Central 5x5 grid (6..30): rows 2..6, cols 0..4
        for (r in 2..6) {
            for (c in 0..4) {
                val file = ('A' + c)
                val rank = 9 - r
                add(GutiNode(id++, c, r, "$file$rank"))
            }
        }
        // Bottom crown (31..36)
        add(GutiNode(id++, 1, 7, "B2"))
        add(GutiNode(id++, 2, 7, "C2"))
        add(GutiNode(id++, 3, 7, "D2"))
        add(GutiNode(id++, 0, 8, "A1"))
        add(GutiNode(id++, 2, 8, "C1"))
        add(GutiNode(id++, 4, 8, "E1"))
    }

    val edges: List<Pair<Int, Int>> by lazy {
        val pairs = linkedSetOf<Pair<Int, Int>>()
        fun link(a: Int, b: Int) {
            if (a != b) pairs.add(if (a < b) a to b else b to a)
        }
        fun gridId(c: Int, r: Int): Int = 6 + (r - 2) * 5 + c

        // Top crown edges
        link(0, 1); link(1, 2) // Row 0 horizontal
        link(3, 4); link(4, 5) // Row 1 horizontal
        link(0, 3); link(1, 4); link(2, 5) // Row 0 -> Row 1 rays
        val topApex = gridId(2, 2) // (2,2) = node 8
        link(3, topApex); link(4, topApex); link(5, topApex)

        // Central 5x5 grid edges
        for (r in 2..6) {
            for (c in 0..4) {
                val cur = gridId(c, r)
                if (c < 4) link(cur, gridId(c + 1, r))
                if (r < 6) link(cur, gridId(c, r + 1))
                // Classic Sholo Guti diamond diagonals at even parity (c + r) % 2 == 0
                if ((c + r) % 2 == 0) {
                    if (c < 4 && r < 6) link(cur, gridId(c + 1, r + 1))
                    if (c > 0 && r < 6) link(cur, gridId(c - 1, r + 1))
                    if (c < 4 && r > 2) link(cur, gridId(c + 1, r - 1))
                    if (c > 0 && r > 2) link(cur, gridId(c - 1, r - 1))
                }
            }
        }

        // Bottom crown edges
        val bottomApex = gridId(2, 6) // (2,6) = node 28
        link(bottomApex, 31); link(bottomApex, 32); link(bottomApex, 33)
        link(31, 32); link(32, 33) // Row 7 horizontal
        link(31, 34); link(32, 35); link(33, 36) // Row 7 -> Row 8 rays
        link(34, 35); link(35, 36) // Row 8 horizontal

        pairs.toList()
    }

    val adjacency: Map<Int, List<Int>> by lazy {
        val map = mutableMapOf<Int, MutableList<Int>>()
        for (n in nodes) map[n.id] = mutableListOf()
        for ((a, b) in edges) {
            map[a]!!.add(b)
            map[b]!!.add(a)
        }
        map
    }

    /**
     * All geometrically collinear 2-step jumps (from -> over -> to) along drawn board lines.
     * Ensures captures strictly follow straight lines across the 5x5 grid AND through both crowns!
     */
    val jumpsByNode: Map<Int, List<GutiJump>> by lazy {
        val result = mutableMapOf<Int, MutableList<GutiJump>>()
        for (n in nodes) result[n.id] = mutableListOf()

        for (from in nodes) {
            for (overId in adjacency[from.id].orEmpty()) {
                val over = nodes[overId]
                val dx1 = over.gridX - from.gridX
                val dy1 = over.gridY - from.gridY
                for (toId in adjacency[overId].orEmpty()) {
                    if (toId == from.id) continue
                    val to = nodes[toId]
                    val dx2 = to.gridX - over.gridX
                    val dy2 = to.gridY - over.gridY
                    // Strictly collinear and in the same direction (cross == 0 and dot > 0)
                    val cross = dx1 * dy2 - dy1 * dx2
                    val dot = dx1 * dx2 + dy1 * dy2
                    if (cross == 0 && dot > 0) {
                        result[from.id]!!.add(GutiJump(from.id, overId, toId))
                    }
                }
            }
        }
        result
    }
}

data class SixteenGutiState(
    val board: List<GutiPlayer?> = SixteenGutiEngine.initialBoard(),
    val currentPlayer: GutiPlayer = GutiPlayer.PLAYER_ONE,
    val ruleVariant: SixteenGutiRuleVariant = SixteenGutiRuleVariant.STANDARD_OPTIONAL_CAPTURE,
    val chainPieceNode: Int? = null, // Non-null when a bead just captured and can keep jumping
    val chainCount: Int = 0,
    val nonCaptureMoves: Int = 0,
    val moveHistory: List<String> = emptyList(),
    val lastMove: GutiMove? = null,
    val outcome: SixteenGutiOutcome = SixteenGutiOutcome.ONGOING,
    val achievedMultiJump: Boolean = false
) {
    val playerOneCount: Int get() = board.count { it == GutiPlayer.PLAYER_ONE }
    val playerTwoCount: Int get() = board.count { it == GutiPlayer.PLAYER_TWO }
    val playerOneCaptured: Int get() = 16 - playerTwoCount
    val playerTwoCaptured: Int get() = 16 - playerOneCount
}

object SixteenGutiEngine {

    /**
     * Initial placement:
     * - Player 2 (Top / Ebony): 16 beads on nodes 0..15 (Top crown 0..5 + grid rows 2 & 3 -> 6..15)
     * - Middle row 4 (nodes 16..20): 5 empty nodes
     * - Player 1 (Bottom / Ivory): 16 beads on nodes 21..36 (grid rows 5 & 6 -> 21..30 + bottom crown 31..36)
     */
    fun initialBoard(): List<GutiPlayer?> = List(37) { idx ->
        when {
            idx in 0..15 -> GutiPlayer.PLAYER_TWO
            idx in 21..36 -> GutiPlayer.PLAYER_ONE
            else -> null
        }
    }

    fun initialState(
        variant: SixteenGutiRuleVariant = SixteenGutiRuleVariant.STANDARD_OPTIONAL_CAPTURE
    ): SixteenGutiState = SixteenGutiState(
        board = initialBoard(),
        currentPlayer = GutiPlayer.PLAYER_ONE,
        ruleVariant = variant
    )

    fun legalCapturesFrom(state: SixteenGutiState, nodeId: Int): List<GutiMove> {
        if (state.board[nodeId] != state.currentPlayer) return emptyList()
        val opp = state.currentPlayer.opposite()
        return SixteenGutiBoardGraph.jumpsByNode[nodeId].orEmpty().mapNotNull { jump ->
            if (state.board[jump.over] == opp && state.board[jump.to] == null) {
                GutiMove(from = jump.from, to = jump.to, capturedNode = jump.over)
            } else null
        }
    }

    fun legalMoves(state: SixteenGutiState): List<GutiMove> {
        if (state.outcome != SixteenGutiOutcome.ONGOING) return emptyList()

        // During an active multi-jump chain, only follow-up captures from that bead are legal
        if (state.chainPieceNode != null) {
            return legalCapturesFrom(state, state.chainPieceNode)
        }

        val captures = mutableListOf<GutiMove>()
        val steps = mutableListOf<GutiMove>()

        for (i in state.board.indices) {
            if (state.board[i] != state.currentPlayer) continue
            captures.addAll(legalCapturesFrom(state, i))
            for (adj in SixteenGutiBoardGraph.adjacency[i].orEmpty()) {
                if (state.board[adj] == null) {
                    steps.add(GutiMove(from = i, to = adj, capturedNode = null))
                }
            }
        }

        return if (state.ruleVariant == SixteenGutiRuleVariant.TOURNAMENT_MANDATORY_CAPTURE && captures.isNotEmpty()) {
            captures
        } else {
            captures + steps
        }
    }

    fun legalMovesFrom(state: SixteenGutiState, nodeId: Int): List<GutiMove> =
        legalMoves(state).filter { it.from == nodeId }

    fun applyMove(state: SixteenGutiState, move: GutiMove): SixteenGutiState {
        val legal = legalMoves(state)
        if (move !in legal) return state

        val nextBoard = state.board.toMutableList()
        nextBoard[move.from] = null
        nextBoard[move.to] = state.currentPlayer
        if (move.capturedNode != null) {
            nextBoard[move.capturedNode] = null
        }

        val fromLabel = SixteenGutiBoardGraph.nodes[move.from].label
        val toLabel = SixteenGutiBoardGraph.nodes[move.to].label
        val notation = if (move.isCapture) "$fromLabel×$toLabel" else "$fromLabel–$toLabel"

        val nextHistory = state.moveHistory + notation
        val nextChainCount = if (move.isCapture) state.chainCount + 1 else 0
        val multiJumpAchieved = state.achievedMultiJump || nextChainCount >= 2

        // Check immediate win by clearing opponent beads
        val oppCount = nextBoard.count { it == state.currentPlayer.opposite() }
        if (oppCount == 0) {
            val winOutcome = if (state.currentPlayer == GutiPlayer.PLAYER_ONE) {
                SixteenGutiOutcome.PLAYER_ONE_WINS
            } else {
                SixteenGutiOutcome.PLAYER_TWO_WINS
            }
            return state.copy(
                board = nextBoard,
                chainPieceNode = null,
                chainCount = nextChainCount,
                nonCaptureMoves = 0,
                moveHistory = nextHistory,
                lastMove = move,
                outcome = winOutcome,
                achievedMultiJump = multiJumpAchieved
            )
        }

        // Check if multi-jump continuation is available for the landing bead
        if (move.isCapture) {
            val tempChainState = state.copy(board = nextBoard, chainPieceNode = move.to)
            val followUpCaps = legalCapturesFrom(tempChainState, move.to)
            if (followUpCaps.isNotEmpty()) {
                return state.copy(
                    board = nextBoard,
                    chainPieceNode = move.to,
                    chainCount = nextChainCount,
                    nonCaptureMoves = 0,
                    moveHistory = nextHistory,
                    lastMove = move,
                    outcome = SixteenGutiOutcome.ONGOING,
                    achievedMultiJump = multiJumpAchieved
                )
            }
        }

        return finalizeTurn(
            state.copy(
                board = nextBoard,
                chainPieceNode = null,
                chainCount = 0,
                nonCaptureMoves = if (move.isCapture) 0 else state.nonCaptureMoves + 1,
                moveHistory = nextHistory,
                lastMove = move,
                achievedMultiJump = multiJumpAchieved
            )
        )
    }

    /** Allow player to stop a multi-jump chain early under Standard Optional rules. */
    fun endCaptureChain(state: SixteenGutiState): SixteenGutiState {
        if (state.chainPieceNode == null) return state
        if (state.ruleVariant == SixteenGutiRuleVariant.TOURNAMENT_MANDATORY_CAPTURE) return state
        return finalizeTurn(state.copy(chainPieceNode = null, chainCount = 0))
    }

    private fun finalizeTurn(state: SixteenGutiState): SixteenGutiState {
        val nextPlayer = state.currentPlayer.opposite()
        val switched = state.copy(currentPlayer = nextPlayer)
        val outcome = when {
            switched.nonCaptureMoves >= 50 -> SixteenGutiOutcome.DRAW_STAGNATION
            legalMoves(switched).isEmpty() -> {
                if (state.currentPlayer == GutiPlayer.PLAYER_ONE) SixteenGutiOutcome.PLAYER_ONE_WINS
                else SixteenGutiOutcome.PLAYER_TWO_WINS
            }
            else -> SixteenGutiOutcome.ONGOING
        }
        return switched.copy(outcome = outcome)
    }

    fun serializeState(state: SixteenGutiState): String {
        val b = state.board.joinToString("") {
            when (it) {
                GutiPlayer.PLAYER_ONE -> "1"
                GutiPlayer.PLAYER_TWO -> "2"
                null -> "0"
            }
        }
        val turn = if (state.currentPlayer == GutiPlayer.PLAYER_ONE) "1" else "2"
        val variant = state.ruleVariant.name
        val hist = state.moveHistory.joinToString(",")
        return "$b|$turn|$variant|${state.nonCaptureMoves}|$hist"
    }

    fun deserializeState(payload: String): SixteenGutiState? {
        val parts = payload.split("|")
        if (parts.size < 4 || parts[0].length != 37) return null
        val board = parts[0].map { ch ->
            when (ch) {
                '1' -> GutiPlayer.PLAYER_ONE
                '2' -> GutiPlayer.PLAYER_TWO
                else -> null
            }
        }
        val turn = if (parts[1] == "2") GutiPlayer.PLAYER_TWO else GutiPlayer.PLAYER_ONE
        val variant = SixteenGutiRuleVariant.entries.firstOrNull { it.name == parts[2] }
            ?: SixteenGutiRuleVariant.STANDARD_OPTIONAL_CAPTURE
        val nonCap = parts[3].toIntOrNull() ?: 0
        val hist = parts.getOrNull(4)?.takeIf { it.isNotBlank() }?.split(",") ?: emptyList()
        return SixteenGutiState(
            board = board,
            currentPlayer = turn,
            ruleVariant = variant,
            nonCaptureMoves = nonCap,
            moveHistory = hist
        )
    }
}

/**
 * Minimax with Alpha-Beta pruning AI for 16 Guti (Sholo Guti).
 * Evaluates bead advantage, multi-jump capture chains, center dominance, and mobility.
 */
object SixteenGutiAi {

    fun chooseMove(
        state: SixteenGutiState,
        difficulty: SixteenGutiDifficulty,
        rng: Random = Random.Default
    ): GutiMove? {
        val legal = SixteenGutiEngine.legalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()

        val ordered = legal.sortedByDescending { if (it.isCapture) 100 else 0 }
        val aiPlayer = state.currentPlayer
        var bestMove = ordered.first()
        var bestScore = Int.MIN_VALUE + 100
        var alpha = -1_000_000
        val beta = 1_000_000

        for (move in ordered) {
            val next = SixteenGutiEngine.applyMove(state, move)
            val nextDepth = if (next.currentPlayer == aiPlayer) difficulty.searchDepth else difficulty.searchDepth - 1
            val rawScore = minimax(next, nextDepth, alpha, beta, aiPlayer)
            val score = rawScore + if (difficulty.noise > 0) rng.nextInt(-difficulty.noise, difficulty.noise + 1) else 0
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
            if (rawScore > alpha) alpha = rawScore
        }
        return bestMove
    }

    private fun minimax(
        state: SixteenGutiState,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        maximizingPlayer: GutiPlayer
    ): Int {
        when (state.outcome) {
            SixteenGutiOutcome.PLAYER_ONE_WINS ->
                return if (maximizingPlayer == GutiPlayer.PLAYER_ONE) 100_000 + depth * 50 else -100_000 - depth * 50
            SixteenGutiOutcome.PLAYER_TWO_WINS ->
                return if (maximizingPlayer == GutiPlayer.PLAYER_TWO) 100_000 + depth * 50 else -100_000 - depth * 50
            SixteenGutiOutcome.DRAW_STAGNATION -> return 0
            SixteenGutiOutcome.ONGOING -> {}
        }
        if (depth <= 0) return evaluate(state, maximizingPlayer)

        val moves = SixteenGutiEngine.legalMoves(state).sortedByDescending { if (it.isCapture) 10 else 0 }
        if (moves.isEmpty()) return evaluate(state, maximizingPlayer)

        var alpha = alphaInit
        var beta = betaInit
        val isMax = state.currentPlayer == maximizingPlayer

        if (isMax) {
            var value = Int.MIN_VALUE + 100
            for (move in moves) {
                val next = SixteenGutiEngine.applyMove(state, move)
                val nextD = if (next.currentPlayer == state.currentPlayer) depth else depth - 1
                value = maxOf(value, minimax(next, nextD, alpha, beta, maximizingPlayer))
                alpha = maxOf(alpha, value)
                if (alpha >= beta) break
            }
            return value
        } else {
            var value = Int.MAX_VALUE - 100
            for (move in moves) {
                val next = SixteenGutiEngine.applyMove(state, move)
                val nextD = if (next.currentPlayer == state.currentPlayer) depth else depth - 1
                value = minOf(value, minimax(next, nextD, alpha, beta, maximizingPlayer))
                beta = minOf(beta, value)
                if (alpha >= beta) break
            }
            return value
        }
    }

    fun evaluate(state: SixteenGutiState, forPlayer: GutiPlayer): Int {
        var score = 0
        for (i in state.board.indices) {
            val owner = state.board[i] ?: continue
            val node = SixteenGutiBoardGraph.nodes[i]
            val centerBonus = (4 - abs(node.gridX - 2) - abs(node.gridY - 4)).coerceAtLeast(0) * 6
            val degreeBonus = (SixteenGutiBoardGraph.adjacency[i]?.size ?: 0) * 3
            val pieceValue = 120 + centerBonus + degreeBonus
            score += if (owner == forPlayer) pieceValue else -pieceValue
        }
        // Threat bonus for available captures
        val currentCaps = SixteenGutiEngine.legalMoves(state).count { it.isCapture }
        score += if (state.currentPlayer == forPlayer) currentCaps * 35 else -currentCaps * 35
        return score
    }
}

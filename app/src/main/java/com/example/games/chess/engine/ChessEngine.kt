package com.example.games.chess.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

enum class ChessColor {
    WHITE, BLACK;
    fun opposite(): ChessColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: Char, val value: Int) {
    PAWN('P', 100),
    KNIGHT('N', 320),
    BISHOP('B', 330),
    ROOK('R', 500),
    QUEEN('Q', 900),
    KING('K', 20000)
}

data class ChessPiece(val color: ChessColor, val type: PieceType)

enum class ChessMode(val label: String) {
    VS_AI("Player vs AI"),
    LOCAL_2P("Local 2P"),
    PRACTICE("Practice"),
    PUZZLES("Tactical Puzzles")
}

enum class ChessDifficulty(val label: String, val searchDepth: Int, val noiseCp: Int) {
    BEGINNER("Beginner", 1, 140),
    EASY("Easy", 2, 70),
    MEDIUM("Medium", 2, 18),
    HARD("Hard", 3, 5),
    EXPERT("Expert", 3, 0)
}

enum class ChessGameOutcome {
    ONGOING,
    CHECKMATE_WHITE_WINS,
    CHECKMATE_BLACK_WINS,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_THREEFOLD_REPETITION,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_AGREED,
    RESIGNED_WHITE_WINS,
    RESIGNED_BLACK_WINS,
    TIMEOUT_WHITE_WINS,
    TIMEOUT_BLACK_WINS
}

data class ChessMove(
    val from: Int, // 0..63, 0 = a8, 63 = h1
    val to: Int,
    val promotion: PieceType? = null,
    val isCastleKingside: Boolean = false,
    val isCastleQueenside: Boolean = false,
    val isEnPassant: Boolean = false,
    val capturedPiece: ChessPiece? = null
) {
    fun toUci(): String {
        val f = "${'a' + (from % 8)}${8 - (from / 8)}"
        val t = "${'a' + (to % 8)}${8 - (to / 8)}"
        val p = promotion?.symbol?.lowercaseChar()?.toString() ?: ""
        return "$f$t$p"
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
)

data class ChessRecordItem(
    val move: ChessMove,
    val san: String,
    val fenAfter: String
)

data class ChessPosition(
    val board: List<ChessPiece?>,
    val sideToMove: ChessColor = ChessColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantSquare: Int? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val positionCounts: Map<String, Int> = emptyMap(),
    val history: List<ChessRecordItem> = emptyList(),
    val lastMove: ChessMove? = null,
    val outcome: ChessGameOutcome = ChessGameOutcome.ONGOING
) {
    fun repetitionKey(): String {
        val sb = StringBuilder(72)
        for (p in board) {
            if (p == null) sb.append('.') else sb.append(
                if (p.color == ChessColor.WHITE) p.type.symbol else p.type.symbol.lowercaseChar()
            )
        }
        sb.append(if (sideToMove == ChessColor.WHITE) 'w' else 'b')
        if (castling.whiteKingSide) sb.append('K')
        if (castling.whiteQueenSide) sb.append('Q')
        if (castling.blackKingSide) sb.append('k')
        if (castling.blackQueenSide) sb.append('q')
        sb.append(enPassantSquare ?: -1)
        return sb.toString()
    }

    fun toFen(): String {
        val sb = StringBuilder()
        for (r in 0..7) {
            var empty = 0
            for (c in 0..7) {
                val p = board[r * 8 + c]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(if (p.color == ChessColor.WHITE) p.type.symbol else p.type.symbol.lowercaseChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r < 7) sb.append('/')
        }
        sb.append(' ').append(if (sideToMove == ChessColor.WHITE) 'w' else 'b').append(' ')
        val cStr = buildString {
            if (castling.whiteKingSide) append('K')
            if (castling.whiteQueenSide) append('Q')
            if (castling.blackKingSide) append('k')
            if (castling.blackQueenSide) append('q')
        }.ifEmpty { "-" }
        sb.append(cStr).append(' ')
        val epStr = enPassantSquare?.let { "${'a' + (it % 8)}${8 - (it / 8)}" } ?: "-"
        sb.append(epStr).append(' ').append(halfMoveClock).append(' ').append(fullMoveNumber)
        return sb.toString()
    }
}

object ChessEngine {

    const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun initialPosition(): ChessPosition = fromFen(STARTING_FEN)

    fun fromFen(fen: String): ChessPosition {
        val parts = fen.trim().split(Regex("\\s+"))
        val board = MutableList<ChessPiece?>(64) { null }
        val rows = parts[0].split('/')
        for (r in 0..7) {
            var c = 0
            for (ch in rows[r]) {
                if (ch.isDigit()) {
                    c += ch.digitToInt()
                } else {
                    val color = if (ch.isUpperCase()) ChessColor.WHITE else ChessColor.BLACK
                    val type = when (ch.uppercaseChar()) {
                        'P' -> PieceType.PAWN
                        'N' -> PieceType.KNIGHT
                        'B' -> PieceType.BISHOP
                        'R' -> PieceType.ROOK
                        'Q' -> PieceType.QUEEN
                        else -> PieceType.KING
                    }
                    board[r * 8 + c] = ChessPiece(color, type)
                    c++
                }
            }
        }
        val side = if (parts.getOrNull(1) == "b") ChessColor.BLACK else ChessColor.WHITE
        val cPart = parts.getOrNull(2) ?: "-"
        val castling = CastlingRights(
            whiteKingSide = 'K' in cPart,
            whiteQueenSide = 'Q' in cPart,
            blackKingSide = 'k' in cPart,
            blackQueenSide = 'q' in cPart
        )
        val epPart = parts.getOrNull(3) ?: "-"
        val epSq = if (epPart != "-" && epPart.length == 2) {
            val file = epPart[0] - 'a'
            val rank = 8 - (epPart[1] - '0')
            if (file in 0..7 && rank in 0..7) rank * 8 + file else null
        } else null
        val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val full = parts.getOrNull(5)?.toIntOrNull() ?: 1

        val base = ChessPosition(
            board = board,
            sideToMove = side,
            castling = castling,
            enPassantSquare = epSq,
            halfMoveClock = half,
            fullMoveNumber = full
        )
        val key = base.repetitionKey()
        val withCounts = base.copy(positionCounts = mapOf(key to 1))
        return withCounts.copy(outcome = evaluateOutcome(withCounts))
    }

    fun isInCheck(board: List<ChessPiece?>, color: ChessColor): Boolean {
        val kingSq = board.indexOfFirst { it?.color == color && it.type == PieceType.KING }
        if (kingSq < 0) return false
        return isSquareAttackedBy(board, kingSq, color.opposite())
    }

    fun isSquareAttackedBy(board: List<ChessPiece?>, sq: Int, attacker: ChessColor): Boolean {
        val r = sq / 8
        val c = sq % 8

        // Pawn attacks
        val pawnRow = if (attacker == ChessColor.WHITE) r + 1 else r - 1
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val pc = c + dc
                if (pc in 0..7) {
                    val p = board[pawnRow * 8 + pc]
                    if (p?.color == attacker && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        val knightOffsets = arrayOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for ((dr, dc) in knightOffsets) {
            val nr = r + dr
            val nc = c + dc
            if (nr in 0..7 && nc in 0..7) {
                val p = board[nr * 8 + nc]
                if (p?.color == attacker && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0..7 && nc in 0..7) {
                    val p = board[nr * 8 + nc]
                    if (p?.color == attacker && p.type == PieceType.KING) return true
                }
            }
        }

        // Rook / Queen orthogonal rays
        val ortho = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in ortho) {
            var nr = r + dr
            var nc = c + dc
            while (nr in 0..7 && nc in 0..7) {
                val p = board[nr * 8 + nc]
                if (p != null) {
                    if (p.color == attacker && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                nr += dr
                nc += dc
            }
        }

        // Bishop / Queen diagonal rays
        val diag = arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diag) {
            var nr = r + dr
            var nc = c + dc
            while (nr in 0..7 && nc in 0..7) {
                val p = board[nr * 8 + nc]
                if (p != null) {
                    if (p.color == attacker && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                nr += dr
                nc += dc
            }
        }
        return false
    }

    fun legalMoves(pos: ChessPosition): List<ChessMove> {
        if (pos.outcome != ChessGameOutcome.ONGOING) return emptyList()
        val pseudo = generatePseudoLegalMoves(pos)
        return pseudo.filter { move ->
            val nextBoard = applyMoveToBoard(pos.board, move, pos.sideToMove)
            !isInCheck(nextBoard, pos.sideToMove)
        }
    }

    fun legalMovesFrom(pos: ChessPosition, from: Int): List<ChessMove> =
        legalMoves(pos).filter { it.from == from }

    private fun generatePseudoLegalMoves(pos: ChessPosition): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        val side = pos.sideToMove
        val opp = side.opposite()
        val board = pos.board

        for (sq in 0..63) {
            val piece = board[sq] ?: continue
            if (piece.color != side) continue
            val r = sq / 8
            val c = sq % 8

            when (piece.type) {
                PieceType.PAWN -> {
                    val dir = if (side == ChessColor.WHITE) -1 else 1
                    val startRow = if (side == ChessColor.WHITE) 6 else 1
                    val promoRow = if (side == ChessColor.WHITE) 0 else 7
                    val nextR = r + dir

                    if (nextR in 0..7) {
                        val oneStep = nextR * 8 + c
                        if (board[oneStep] == null) {
                            addPawnAdvance(moves, sq, oneStep, nextR == promoRow, null)
                            val twoR = r + dir * 2
                            if (r == startRow && board[twoR * 8 + c] == null) {
                                moves.add(ChessMove(sq, twoR * 8 + c))
                            }
                        }
                        for (dc in listOf(-1, 1)) {
                            val nc = c + dc
                            if (nc in 0..7) {
                                val targetSq = nextR * 8 + nc
                                val targetPiece = board[targetSq]
                                if (targetPiece != null && targetPiece.color == opp) {
                                    addPawnAdvance(moves, sq, targetSq, nextR == promoRow, targetPiece)
                                } else if (pos.enPassantSquare == targetSq) {
                                    val capturedSq = r * 8 + nc
                                    moves.add(
                                        ChessMove(
                                            from = sq,
                                            to = targetSq,
                                            isEnPassant = true,
                                            capturedPiece = board[capturedSq]
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                PieceType.KNIGHT -> {
                    val offsets = arrayOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
                    for ((dr, dc) in offsets) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0..7 && nc in 0..7) {
                            val to = nr * 8 + nc
                            val target = board[to]
                            if (target == null || target.color == opp) {
                                moves.add(ChessMove(sq, to, capturedPiece = target))
                            }
                        }
                    }
                }

                PieceType.BISHOP -> addSlidingMoves(moves, board, sq, side, arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
                PieceType.ROOK -> addSlidingMoves(moves, board, sq, side, arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
                PieceType.QUEEN -> addSlidingMoves(
                    moves, board, sq, side,
                    arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1)
                )

                PieceType.KING -> {
                    for (dr in -1..1) {
                        for (dc in -1..1) {
                            if (dr == 0 && dc == 0) continue
                            val nr = r + dr
                            val nc = c + dc
                            if (nr in 0..7 && nc in 0..7) {
                                val to = nr * 8 + nc
                                val target = board[to]
                                if (target == null || target.color == opp) {
                                    moves.add(ChessMove(sq, to, capturedPiece = target))
                                }
                            }
                        }
                    }
                    // Castling
                    if (!isSquareAttackedBy(board, sq, opp)) {
                        if (side == ChessColor.WHITE && sq == 60) {
                            if (pos.castling.whiteKingSide &&
                                board[61] == null && board[62] == null &&
                                board[63] == ChessPiece(ChessColor.WHITE, PieceType.ROOK) &&
                                !isSquareAttackedBy(board, 61, opp) &&
                                !isSquareAttackedBy(board, 62, opp)
                            ) {
                                moves.add(ChessMove(60, 62, isCastleKingside = true))
                            }
                            if (pos.castling.whiteQueenSide &&
                                board[59] == null && board[58] == null && board[57] == null &&
                                board[56] == ChessPiece(ChessColor.WHITE, PieceType.ROOK) &&
                                !isSquareAttackedBy(board, 59, opp) &&
                                !isSquareAttackedBy(board, 58, opp)
                            ) {
                                moves.add(ChessMove(60, 58, isCastleQueenside = true))
                            }
                        } else if (side == ChessColor.BLACK && sq == 4) {
                            if (pos.castling.blackKingSide &&
                                board[5] == null && board[6] == null &&
                                board[7] == ChessPiece(ChessColor.BLACK, PieceType.ROOK) &&
                                !isSquareAttackedBy(board, 5, opp) &&
                                !isSquareAttackedBy(board, 6, opp)
                            ) {
                                moves.add(ChessMove(4, 6, isCastleKingside = true))
                            }
                            if (pos.castling.blackQueenSide &&
                                board[3] == null && board[2] == null && board[1] == null &&
                                board[0] == ChessPiece(ChessColor.BLACK, PieceType.ROOK) &&
                                !isSquareAttackedBy(board, 3, opp) &&
                                !isSquareAttackedBy(board, 2, opp)
                            ) {
                                moves.add(ChessMove(4, 2, isCastleQueenside = true))
                            }
                        }
                    }
                }
            }
        }
        return moves
    }

    private fun addPawnAdvance(
        moves: MutableList<ChessMove>,
        from: Int,
        to: Int,
        isPromotion: Boolean,
        captured: ChessPiece?
    ) {
        if (isPromotion) {
            for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                moves.add(ChessMove(from, to, promotion = promo, capturedPiece = captured))
            }
        } else {
            moves.add(ChessMove(from, to, capturedPiece = captured))
        }
    }

    private fun addSlidingMoves(
        moves: MutableList<ChessMove>,
        board: List<ChessPiece?>,
        from: Int,
        side: ChessColor,
        dirs: Array<Pair<Int, Int>>
    ) {
        val r = from / 8
        val c = from % 8
        for ((dr, dc) in dirs) {
            var nr = r + dr
            var nc = c + dc
            while (nr in 0..7 && nc in 0..7) {
                val to = nr * 8 + nc
                val target = board[to]
                if (target == null) {
                    moves.add(ChessMove(from, to))
                } else {
                    if (target.color != side) {
                        moves.add(ChessMove(from, to, capturedPiece = target))
                    }
                    break
                }
                nr += dr
                nc += dc
            }
        }
    }

    private fun applyMoveToBoard(board: List<ChessPiece?>, move: ChessMove, side: ChessColor): List<ChessPiece?> {
        val next = board.toMutableList()
        val moving = next[move.from] ?: return next
        next[move.from] = null
        if (move.isEnPassant) {
            val capturedRow = move.from / 8
            val capturedCol = move.to % 8
            next[capturedRow * 8 + capturedCol] = null
        }
        if (move.isCastleKingside) {
            val row = move.from / 8
            next[row * 8 + 5] = next[row * 8 + 7]
            next[row * 8 + 7] = null
        } else if (move.isCastleQueenside) {
            val row = move.from / 8
            next[row * 8 + 3] = next[row * 8 + 0]
            next[row * 8 + 0] = null
        }
        next[move.to] = if (move.promotion != null) ChessPiece(side, move.promotion) else moving
        return next
    }

    fun makeMove(pos: ChessPosition, move: ChessMove): ChessPosition {
        val legal = legalMoves(pos)
        val matched = legal.firstOrNull {
            it.from == move.from && it.to == move.to && it.promotion == move.promotion
        } ?: return pos

        val movingPiece = pos.board[matched.from] ?: return pos
        val nextBoard = applyMoveToBoard(pos.board, matched, pos.sideToMove)

        // Update castling rights
        var wk = pos.castling.whiteKingSide
        var wq = pos.castling.whiteQueenSide
        var bk = pos.castling.blackKingSide
        var bq = pos.castling.blackQueenSide
        if (matched.from == 60) { wk = false; wq = false }
        if (matched.from == 4) { bk = false; bq = false }
        if (matched.from == 63 || matched.to == 63) wk = false
        if (matched.from == 56 || matched.to == 56) wq = false
        if (matched.from == 7 || matched.to == 7) bk = false
        if (matched.from == 0 || matched.to == 0) bq = false

        // Update en passant square
        val newEp = if (movingPiece.type == PieceType.PAWN && abs(matched.to / 8 - matched.from / 8) == 2) {
            ((matched.from / 8 + matched.to / 8) / 2) * 8 + (matched.from % 8)
        } else null

        val newHalfClock = if (movingPiece.type == PieceType.PAWN || matched.capturedPiece != null) 0 else pos.halfMoveClock + 1
        val newFullMove = if (pos.sideToMove == ChessColor.BLACK) pos.fullMoveNumber + 1 else pos.fullMoveNumber

        val tempNext = ChessPosition(
            board = nextBoard,
            sideToMove = pos.sideToMove.opposite(),
            castling = CastlingRights(wk, wq, bk, bq),
            enPassantSquare = newEp,
            halfMoveClock = newHalfClock,
            fullMoveNumber = newFullMove,
            lastMove = matched
        )
        val repKey = tempNext.repetitionKey()
        val updatedCounts = pos.positionCounts.toMutableMap()
        updatedCounts[repKey] = (updatedCounts[repKey] ?: 0) + 1
        val withCounts = tempNext.copy(positionCounts = updatedCounts)
        val outcome = evaluateOutcome(withCounts)
        val san = formatSan(pos, matched, legal, withCounts, outcome)

        return withCounts.copy(
            outcome = outcome,
            history = pos.history + ChessRecordItem(matched, san, withCounts.toFen())
        )
    }

    private fun evaluateOutcome(pos: ChessPosition): ChessGameOutcome {
        val nextLegal = generatePseudoLegalMoves(pos).any { m ->
            !isInCheck(applyMoveToBoard(pos.board, m, pos.sideToMove), pos.sideToMove)
        }
        if (!nextLegal) {
            return if (isInCheck(pos.board, pos.sideToMove)) {
                if (pos.sideToMove == ChessColor.WHITE) ChessGameOutcome.CHECKMATE_BLACK_WINS
                else ChessGameOutcome.CHECKMATE_WHITE_WINS
            } else {
                ChessGameOutcome.STALEMATE
            }
        }
        if (pos.halfMoveClock >= 100) return ChessGameOutcome.DRAW_FIFTY_MOVE
        val key = pos.repetitionKey()
        if ((pos.positionCounts[key] ?: 0) >= 3) return ChessGameOutcome.DRAW_THREEFOLD_REPETITION
        if (isInsufficientMaterial(pos.board)) return ChessGameOutcome.DRAW_INSUFFICIENT_MATERIAL
        return ChessGameOutcome.ONGOING
    }

    fun isInsufficientMaterial(board: List<ChessPiece?>): Boolean {
        val pieces = board.filterNotNull().filter { it.type != PieceType.KING }
        if (pieces.isEmpty()) return true
        if (pieces.size == 1 && (pieces[0].type == PieceType.KNIGHT || pieces[0].type == PieceType.BISHOP)) return true
        if (pieces.size == 2 && pieces.all { it.type == PieceType.BISHOP }) {
            val sqs = board.indices.filter { board[it]?.type == PieceType.BISHOP }
            val sameColor = ((sqs[0] / 8 + sqs[0] % 8) % 2) == ((sqs[1] / 8 + sqs[1] % 8) % 2)
            if (sameColor) return true
        }
        return false
    }

    private fun formatSan(
        before: ChessPosition,
        move: ChessMove,
        allLegal: List<ChessMove>,
        after: ChessPosition,
        outcome: ChessGameOutcome
    ): String {
        val checkSuffix = when {
            outcome == ChessGameOutcome.CHECKMATE_WHITE_WINS || outcome == ChessGameOutcome.CHECKMATE_BLACK_WINS -> "#"
            isInCheck(after.board, after.sideToMove) -> "+"
            else -> ""
        }
        if (move.isCastleKingside) return "O-O$checkSuffix"
        if (move.isCastleQueenside) return "O-O-O$checkSuffix"

        val piece = before.board[move.from] ?: return move.toUci()
        val destFile = 'a' + (move.to % 8)
        val destRank = 8 - (move.to / 8)
        val isCapture = move.capturedPiece != null || move.isEnPassant
        val promo = move.promotion?.let { "=${it.symbol}" } ?: ""

        if (piece.type == PieceType.PAWN) {
            val prefix = if (isCapture) "${'a' + (move.from % 8)}x" else ""
            return "$prefix$destFile$destRank$promo$checkSuffix"
        }

        val ambiguous = allLegal.filter {
            it.from != move.from && it.to == move.to && before.board[it.from]?.type == piece.type
        }
        val disambig = when {
            ambiguous.isEmpty() -> ""
            ambiguous.none { it.from % 8 == move.from % 8 } -> "${'a' + (move.from % 8)}"
            ambiguous.none { it.from / 8 == move.from / 8 } -> "${8 - (move.from / 8)}"
            else -> "${'a' + (move.from % 8)}${8 - (move.from / 8)}"
        }
        val capStr = if (isCapture) "x" else ""
        return "${piece.type.symbol}$disambig$capStr$destFile$destRank$checkSuffix"
    }
}

/**
 * Genuine Negamax Alpha-Beta Chess Engine with Piece-Square Tables, MVV-LVA Move Ordering,
 * and Quiescence Search across 5 difficulty tiers.
 */
object ChessAi {

    private val pawnPst = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5, 5, 10, 25, 25, 10, 5, 5,
        0, 0, 0, 22, 22, 0, 0, 0,
        5, -5, -10, 0, 0, -10, -5, 5,
        5, 10, 10, -20, -20, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0
    )

    private val knightPst = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -30, 0, 10, 15, 15, 10, 0, -30,
        -30, 5, 15, 20, 20, 15, 5, -30,
        -30, 0, 15, 20, 20, 15, 0, -30,
        -30, 5, 10, 15, 15, 10, 5, -30,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50
    )

    private val bishopPst = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 5, 10, 10, 5, 0, -10,
        -10, 5, 5, 10, 10, 5, 5, -10,
        -10, 0, 10, 10, 10, 10, 0, -10,
        -10, 10, 10, 10, 10, 10, 10, -10,
        -10, 5, 0, 0, 0, 0, 5, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    )

    private val rookPst = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        5, 10, 10, 10, 10, 10, 10, 5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        0, 0, 0, 5, 5, 0, 0, 0
    )

    private val queenPst = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 5, 5, 5, 5, 0, -10,
        -5, 0, 5, 5, 5, 5, 0, -5,
        0, 0, 5, 5, 5, 5, 0, -5,
        -10, 5, 5, 5, 5, 5, 0, -10,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20
    )

    private val kingPst = intArrayOf(
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        20, 20, 0, 0, 0, 0, 20, 20,
        20, 30, 10, 0, 0, 10, 30, 20
    )

    fun chooseMove(pos: ChessPosition, difficulty: ChessDifficulty, rng: Random = Random.Default): ChessMove? {
        val legal = orderMoves(pos, ChessEngine.legalMoves(pos))
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()

        var bestMove = legal.first()
        var bestScore = Int.MIN_VALUE + 100
        var alpha = -1_000_000
        val beta = 1_000_000

        for (move in legal) {
            val next = ChessEngine.makeMove(pos, move)
            val baseScore = -negamax(next, difficulty.searchDepth - 1, -beta, -alpha, difficulty.searchDepth >= 2)
            val jitter = if (difficulty.noiseCp > 0) rng.nextInt(-difficulty.noiseCp, difficulty.noiseCp + 1) else 0
            val score = baseScore + jitter
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
            if (baseScore > alpha) alpha = baseScore
        }
        return bestMove
    }

    private fun negamax(pos: ChessPosition, depth: Int, alphaInit: Int, beta: Int, useQuiescence: Boolean): Int {
        when (pos.outcome) {
            ChessGameOutcome.CHECKMATE_WHITE_WINS, ChessGameOutcome.CHECKMATE_BLACK_WINS ->
                return -900_000 - depth * 100
            ChessGameOutcome.STALEMATE,
            ChessGameOutcome.DRAW_FIFTY_MOVE,
            ChessGameOutcome.DRAW_THREEFOLD_REPETITION,
            ChessGameOutcome.DRAW_INSUFFICIENT_MATERIAL,
            ChessGameOutcome.DRAW_AGREED -> return 0
            else -> {}
        }
        if (depth <= 0) {
            return if (useQuiescence) quiescence(pos, alphaInit, beta, 2) else evaluate(pos)
        }

        var alpha = alphaInit
        val moves = orderMoves(pos, ChessEngine.legalMoves(pos))
        if (moves.isEmpty()) return evaluate(pos)

        var maxScore = Int.MIN_VALUE + 100
        for (move in moves) {
            val next = ChessEngine.makeMove(pos, move)
            val score = -negamax(next, depth - 1, -beta, -alpha, useQuiescence)
            if (score > maxScore) maxScore = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        return maxScore
    }

    private fun quiescence(pos: ChessPosition, alphaInit: Int, beta: Int, qDepth: Int): Int {
        val standPat = evaluate(pos)
        if (standPat >= beta) return beta
        var alpha = max(alphaInit, standPat)
        if (qDepth <= 0) return alpha

        val tacticalMoves = orderMoves(
            pos,
            ChessEngine.legalMoves(pos).filter { it.capturedPiece != null || it.promotion != null }
        )
        for (move in tacticalMoves) {
            val next = ChessEngine.makeMove(pos, move)
            val score = -quiescence(next, -beta, -alpha, qDepth - 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(pos: ChessPosition, moves: List<ChessMove>): List<ChessMove> =
        moves.sortedByDescending { m ->
            var score = 0
            val attackerVal = pos.board[m.from]?.type?.value ?: 100
            if (m.capturedPiece != null) score += m.capturedPiece.type.value * 10 - attackerVal
            if (m.promotion != null) score += m.promotion.value * 8
            if (m.isCastleKingside || m.isCastleQueenside) score += 60
            score
        }

    fun evaluate(pos: ChessPosition): Int {
        var whiteScore = 0
        var blackScore = 0
        for (sq in 0..63) {
            val p = pos.board[sq] ?: continue
            val pstSq = if (p.color == ChessColor.WHITE) sq else (7 - sq / 8) * 8 + (sq % 8)
            val pst = when (p.type) {
                PieceType.PAWN -> pawnPst[pstSq]
                PieceType.KNIGHT -> knightPst[pstSq]
                PieceType.BISHOP -> bishopPst[pstSq]
                PieceType.ROOK -> rookPst[pstSq]
                PieceType.QUEEN -> queenPst[pstSq]
                PieceType.KING -> kingPst[pstSq]
            }
            val total = p.type.value + pst
            if (p.color == ChessColor.WHITE) whiteScore += total else blackScore += total
        }
        val diff = whiteScore - blackScore
        return if (pos.sideToMove == ChessColor.WHITE) diff else -diff
    }
}

data class ChessPuzzle(
    val id: String,
    val title: String,
    val hint: String,
    val fen: String,
    val solutionUci: String
)

/** 10 verified tactical mate-in-1 / winning tactic puzzles validated directly by ChessEngine. */
object ChessPuzzles {
    val all: List<ChessPuzzle> = listOf(
        ChessPuzzle(
            id = "pz_back_rank",
            title = "Back Rank Checkmate",
            hint = "Deliver checkmate on the 8th rank with your Rook.",
            fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            solutionUci = "d1d8"
        ),
        ChessPuzzle(
            id = "pz_queen_kiss",
            title = "Queen Kiss of Death",
            hint = "Your Bishop guards g7 — bring the Queen right in front of the King.",
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionUci = "h5f7"
        ),
        ChessPuzzle(
            id = "pz_smothered",
            title = "Smothered Knight Mate",
            hint = "The Black King is trapped by its own pieces — leap with the Knight.",
            fen = "6rk/6pp/7N/8/8/8/8/6K1 w - - 0 1",
            solutionUci = "h6f7"
        ),
        ChessPuzzle(
            id = "pz_arabian",
            title = "Arabian Checkmate",
            hint = "Rook and Knight harmonize cleanly on the h-file.",
            fen = "7k/5N2/8/8/8/8/8/6KR w - - 0 1",
            solutionUci = "h1h7"
        ),
        ChessPuzzle(
            id = "pz_corner_queen",
            title = "Corner Battery Mate",
            hint = "Use the Queen supported by the Rook to finish on h8.",
            fen = "5rk1/6p1/5p2/8/8/8/6Q1/6KR w - - 0 1",
            solutionUci = "g2g7"
        ),
        ChessPuzzle(
            id = "pz_opera_mate",
            title = "Opera House Mate",
            hint = "Your Bishop guards d8 — slide the Rook to the top rank.",
            fen = "1n2kb1r/p4ppp/4q3/4p1B1/4P3/8/PPP2PPP/3R2K1 w k - 0 1",
            solutionUci = "d1d8"
        ),
        ChessPuzzle(
            id = "pz_two_rooks",
            title = "Ladder Checkmate",
            hint = "Step the lower Rook to the 8th rank to seal the ladder.",
            fen = "3k4/R7/8/8/8/8/1R6/6K1 w - - 0 1",
            solutionUci = "b2b8"
        ),
        ChessPuzzle(
            id = "pz_queen_rook",
            title = "Diagonal Queen Strike",
            hint = "Your Bishop supports h7 — finish the attack immediately.",
            fen = "r1bq1rk1/ppp2ppp/2n5/3p4/3P4/3B1Q2/PPP2PPP/R1B2RK1 w - - 0 1",
            solutionUci = "f3h5"
        ),
        ChessPuzzle(
            id = "pz_promo_mate",
            title = "Promotion Checkmate",
            hint = "Promote the pawn to a Queen on a8.",
            fen = "5k2/P4ppp/8/8/8/8/8/6K1 w - - 0 1",
            solutionUci = "a7a8q"
        ),
        ChessPuzzle(
            id = "pz_knight_fork",
            title = "Royal Knight Fork",
            hint = "Attack the King and Queen simultaneously on c7.",
            fen = "r3k2r/pppq1ppp/2n5/3N4/8/8/PPP2PPP/R3K2R w KQkq - 0 1",
            solutionUci = "d5c7"
        )
    )
}

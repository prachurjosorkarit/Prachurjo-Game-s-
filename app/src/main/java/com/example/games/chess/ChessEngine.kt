package com.example.games.chess

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

enum class ChessColor {
    WHITE, BLACK;
    fun opposite(): ChessColor = if (this == WHITE) BLACK else WHITE
}

enum class ChessPieceType(val value: Int, val whiteGlyph: String, val blackGlyph: String) {
    PAWN(100, "♙", "♟"),
    KNIGHT(320, "♘", "♞"),
    BISHOP(330, "♗", "♝"),
    ROOK(500, "♖", "♜"),
    QUEEN(900, "♕", "♛"),
    KING(20000, "♔", "♚"),
}

data class ChessPiece(
    val type: ChessPieceType,
    val color: ChessColor,
    val hasMoved: Boolean = false,
)

data class Square(val row: Int, val col: Int) {
    val isValid: Boolean get() = row in 0..7 && col in 0..7
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val captured: ChessPiece? = null,
    val promotion: ChessPieceType? = null,
    val isCastlingKingside: Boolean = false,
    val isCastlingQueenside: Boolean = false,
    val isEnPassant: Boolean = false,
) {
    fun toAlgebraic(moverType: ChessPieceType): String {
        if (isCastlingKingside) return "O-O"
        if (isCastlingQueenside) return "O-O-O"
        val fileChar = 'a' + to.col
        val rankChar = '8' - to.row
        val piecePrefix = when (moverType) {
            ChessPieceType.PAWN -> if (captured != null) "${'a' + from.col}" else ""
            ChessPieceType.KNIGHT -> "N"
            ChessPieceType.BISHOP -> "B"
            ChessPieceType.ROOK -> "R"
            ChessPieceType.QUEEN -> "Q"
            ChessPieceType.KING -> "K"
        }
        val cap = if (captured != null) "x" else ""
        val promo = promotion?.let { "=${it.name.first()}" } ?: ""
        return "$piecePrefix$cap$fileChar$rankChar$promo"
    }
}

enum class ChessDifficulty(val label: String, val depth: Int, val randomness: Int) {
    EASY("Beginner", 1, 90),
    MEDIUM("Club Pro", 2, 25),
    HARD("Grandmaster", 3, 5),
}

enum class ChessStatus {
    ACTIVE,
    CHECK,
    CHECKMATE_WHITE_WINS,
    CHECKMATE_BLACK_WINS,
    STALEMATE,
}

data class ChessBoardTheme(
    val id: String,
    val name: String,
    val subtitle: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val frameOuter: Color,
    val frameAccent: Color,
    val highlightSelected: Color,
    val highlightLastMove: Color,
)

data class ChessPieceStyle(
    val id: String,
    val name: String,
    val whiteFill: Color,
    val whiteStroke: Color,
    val blackFill: Color,
    val blackStroke: Color,
    val badgeBgWhite: Color,
    val badgeBgBlack: Color,
)

object ChessCatalog {
    val boardThemes: List<ChessBoardTheme> = listOf(
        ChessBoardTheme("classic_wooden", "Classic Wooden", "Warm Mahogany & Ivory", Color(0xFFF3DEC0), Color(0xFF7B4A2A), Color(0xFF3A1F14), Color(0xFFD4AF37), Color(0xFF38BDF8), Color(0xFFF59E0B)),
        ChessBoardTheme("premium_dark", "Premium Dark", "Obsidian Slate & Gold", Color(0xFF64748B), Color(0xFF1E293B), Color(0xFF090D1A), Color(0xFFF5C451), Color(0xFF38BDF8), Color(0xFFFACC15)),
        ChessBoardTheme("marble_royal", "Marble", "Alabaster & Silver Stone", Color(0xFFF8FAFC), Color(0xFF64748B), Color(0xFF1E293B), Color(0xFFE2E8F0), Color(0xFF38BDF8), Color(0xFFF59E0B)),
        ChessBoardTheme("neon_cyber", "Neon", "Cyber Grid & Electric Glow", Color(0xFFCBD5E1), Color(0xFF1E1B4B), Color(0xFF090517), Color(0xFF38BDF8), Color(0xFFE879F9), Color(0xFF22D3EE)),
        ChessBoardTheme("glass_theme", "Glass Theme", "Glacial Frost & Sapphire", Color(0xFFE0F2FE), Color(0xFF0369A1), Color(0xFF0C4A6E), Color(0xFF7DD3FC), Color(0xFFFDE047), Color(0xFF2DD4BF)),
        ChessBoardTheme("nature_theme", "Nature Theme", "Emerald Forest & Cream", Color(0xFFECFDF5), Color(0xFF15803D), Color(0xFF064E3B), Color(0xFF34D399), Color(0xFFFACC15), Color(0xFF38BDF8)),
    )

    val pieceStyles: List<ChessPieceStyle> = listOf(
        ChessPieceStyle("staunton", "Royal Staunton", Color(0xFFFFFBEB), Color(0xFF92400E), Color(0xFF1E1B18), Color(0xFFFACC15), Color(0x33FFFBEB), Color(0x44000000)),
        ChessPieceStyle("gold_obsidian", "24K Gold & Onyx", Color(0xFFFEF08A), Color(0xFFB45309), Color(0xFF0F172A), Color(0xFF38BDF8), Color(0x33FACC15), Color(0x440F172A)),
        ChessPieceStyle("neon_cyber", "Cyber Crystal", Color(0xFFE0F2FE), Color(0xFF0284C7), Color(0xFF3B0764), Color(0xFFE879F9), Color(0x3338BDF8), Color(0x443B0764)),
        ChessPieceStyle("jade_dynasty", "Jade Dynasty", Color(0xFFD1FAE5), Color(0xFF047857), Color(0xFF450A0A), Color(0xFFFDA4AF), Color(0x3334D399), Color(0x44450A0A)),
        ChessPieceStyle("marble_imperial", "Imperial Marble", Color(0xFFFFFFFF), Color(0xFF475569), Color(0xFF1E293B), Color(0xFFE2E8F0), Color(0x44FFFFFF), Color(0x550F172A)),
        ChessPieceStyle("crimson_royal", "Ruby & Champagne", Color(0xFFFFF7ED), Color(0xFFEA580C), Color(0xFF4C0519), Color(0xFFFDA4AF), Color(0x33FDE68A), Color(0x554C0519)),
    )
}

data class ChessGameState(
    val board: List<List<ChessPiece?>>,
    val turn: ChessColor = ChessColor.WHITE,
    val status: ChessStatus = ChessStatus.ACTIVE,
    val lastMove: ChessMove? = null,
    val enPassantTarget: Square? = null,
    val capturedByWhite: List<ChessPiece> = emptyList(),
    val capturedByBlack: List<ChessPiece> = emptyList(),
    val moveLog: List<String> = emptyList(),
    val moveCount: Int = 0,
) {
    /** Positive = White leads in material (pawns), Negative = Black leads */
    val materialBalancePawns: Int
        get() {
            val wCap = capturedByWhite.sumOf { it.type.value } / 100
            val bCap = capturedByBlack.sumOf { it.type.value } / 100
            return wCap - bCap
        }
}

object ChessEngine {

    fun initialState(): ChessGameState {
        val backRank = listOf(
            ChessPieceType.ROOK,
            ChessPieceType.KNIGHT,
            ChessPieceType.BISHOP,
            ChessPieceType.QUEEN,
            ChessPieceType.KING,
            ChessPieceType.BISHOP,
            ChessPieceType.KNIGHT,
            ChessPieceType.ROOK,
        )
        val board = List(8) { row ->
            List(8) { col ->
                when (row) {
                    0 -> ChessPiece(backRank[col], ChessColor.BLACK)
                    1 -> ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
                    6 -> ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE)
                    7 -> ChessPiece(backRank[col], ChessColor.WHITE)
                    else -> null
                }
            }
        }
        return ChessGameState(board = board)
    }

    fun legalMovesFrom(state: ChessGameState, from: Square): List<ChessMove> {
        val piece = state.board[from.row][from.col] ?: return emptyList()
        if (piece.color != state.turn) return emptyList()
        val pseudo = pseudoLegalMoves(state.board, from, piece, includeCastling = true, enPassantTarget = state.enPassantTarget)
        return pseudo.filter { move ->
            val nextBoard = applyMoveToBoard(state.board, move)
            !isKingInCheck(nextBoard, piece.color)
        }
    }

    fun allLegalMoves(board: List<List<ChessPiece?>>, color: ChessColor, enPassantTarget: Square? = null): List<ChessMove> {
        val out = ArrayList<ChessMove>(36)
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                if (p.color != color) continue
                val pseudo = pseudoLegalMoves(board, Square(r, c), p, includeCastling = true, enPassantTarget = enPassantTarget)
                for (m in pseudo) {
                    val nb = applyMoveToBoard(board, m)
                    if (!isKingInCheck(nb, color)) out.add(m)
                }
            }
        }
        return out
    }

    fun applyMove(state: ChessGameState, move: ChessMove): ChessGameState {
        val mover = state.board[move.from.row][move.from.col]
        val nextBoard = applyMoveToBoard(state.board, move)
        val nextTurn = state.turn.opposite()
        val nextEp = if (mover?.type == ChessPieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else null
        val inCheck = isKingInCheck(nextBoard, nextTurn)
        val hasReplies = allLegalMoves(nextBoard, nextTurn, nextEp).isNotEmpty()
        val nextStatus = when {
            !hasReplies && inCheck -> if (nextTurn == ChessColor.BLACK) ChessStatus.CHECKMATE_WHITE_WINS else ChessStatus.CHECKMATE_BLACK_WINS
            !hasReplies -> ChessStatus.STALEMATE
            inCheck -> ChessStatus.CHECK
            else -> ChessStatus.ACTIVE
        }
        val capWhite = if (move.captured != null && state.turn == ChessColor.WHITE) state.capturedByWhite + move.captured else state.capturedByWhite
        val capBlack = if (move.captured != null && state.turn == ChessColor.BLACK) state.capturedByBlack + move.captured else state.capturedByBlack
        val suffix = when (nextStatus) {
            ChessStatus.CHECKMATE_WHITE_WINS, ChessStatus.CHECKMATE_BLACK_WINS -> "#"
            ChessStatus.CHECK -> "+"
            else -> ""
        }
        val notation = (mover?.let { move.toAlgebraic(it.type) } ?: "") + suffix
        return state.copy(
            board = nextBoard,
            turn = nextTurn,
            status = nextStatus,
            lastMove = move,
            enPassantTarget = nextEp,
            capturedByWhite = capWhite,
            capturedByBlack = capBlack,
            moveLog = (state.moveLog + notation).takeLast(24),
            moveCount = state.moveCount + 1,
        )
    }

    fun findKingSquare(board: List<List<ChessPiece?>>, color: ChessColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == color && p.type == ChessPieceType.KING) return Square(r, c)
            }
        }
        return null
    }

    fun isKingInCheck(board: List<List<ChessPiece?>>, color: ChessColor): Boolean {
        val kingSq = findKingSquare(board, color) ?: return false
        return isSquareAttacked(board, kingSq, color.opposite())
    }

    fun pickBestMove(state: ChessGameState, difficulty: ChessDifficulty): ChessMove? {
        val moves = allLegalMoves(state.board, state.turn)
        if (moves.isEmpty()) return null
        val maximizing = state.turn == ChessColor.WHITE
        val scored = moves.map { move ->
            val nextBoard = applyMoveToBoard(state.board, move)
            val score = minimax(
                board = nextBoard,
                depth = (difficulty.depth - 1).coerceAtLeast(0),
                alpha = Int.MIN_VALUE / 2,
                beta = Int.MAX_VALUE / 2,
                maximizingWhite = !maximizing,
            ) + (if (difficulty.randomness > 0) (-difficulty.randomness..difficulty.randomness).random() else 0)
            move to score
        }
        return if (maximizing) scored.maxByOrNull { it.second }?.first else scored.minByOrNull { it.second }?.first
    }

    private fun minimax(
        board: List<List<ChessPiece?>>,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingWhite: Boolean,
    ): Int {
        val color = if (maximizingWhite) ChessColor.WHITE else ChessColor.BLACK
        if (depth == 0) return evaluateBoard(board)
        val moves = allLegalMoves(board, color)
        if (moves.isEmpty()) {
            return if (isKingInCheck(board, color)) {
                if (maximizingWhite) -50000 - depth else 50000 + depth
            } else 0
        }
        // Order captures first for faster alpha-beta pruning
        val ordered = moves.sortedByDescending { it.captured?.type?.value ?: 0 }
        var a = alpha
        var b = beta
        if (maximizingWhite) {
            var best = Int.MIN_VALUE / 2
            for (m in ordered) {
                val score = minimax(applyMoveToBoard(board, m), depth - 1, a, b, false)
                if (score > best) best = score
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE / 2
            for (m in ordered) {
                val score = minimax(applyMoveToBoard(board, m), depth - 1, a, b, true)
                if (score < best) best = score
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    private fun evaluateBoard(board: List<List<ChessPiece?>>): Int {
        var score = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                val centerBonus = (3.5 - abs(3.5 - c)).toInt() * 6 + (3.5 - abs(3.5 - r)).toInt() * 6
                val advanceBonus = when (p.type) {
                    ChessPieceType.PAWN -> if (p.color == ChessColor.WHITE) (6 - r) * 12 else (r - 1) * 12
                    ChessPieceType.KNIGHT, ChessPieceType.BISHOP -> centerBonus
                    ChessPieceType.QUEEN -> centerBonus / 2
                    else -> 0
                }
                val total = p.type.value + advanceBonus
                score += if (p.color == ChessColor.WHITE) total else -total
            }
        }
        return score
    }

    private fun applyMoveToBoard(board: List<List<ChessPiece?>>, move: ChessMove): List<List<ChessPiece?>> {
        val grid = board.map { it.toMutableList() }.toMutableList()
        val moving = grid[move.from.row][move.from.col] ?: return board
        grid[move.from.row][move.from.col] = null
        val placedType = move.promotion ?: moving.type
        grid[move.to.row][move.to.col] = moving.copy(type = placedType, hasMoved = true)
        if (move.isEnPassant) {
            grid[move.from.row][move.to.col] = null
        }
        if (move.isCastlingKingside) {
            val rook = grid[move.from.row][7]
            grid[move.from.row][7] = null
            grid[move.from.row][5] = rook?.copy(hasMoved = true)
        } else if (move.isCastlingQueenside) {
            val rook = grid[move.from.row][0]
            grid[move.from.row][0] = null
            grid[move.from.row][3] = rook?.copy(hasMoved = true)
        }
        return grid.map { it.toList() }
    }

    private fun isSquareAttacked(board: List<List<ChessPiece?>>, target: Square, byColor: ChessColor): Boolean {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                if (p.color != byColor) continue
                if (p.type == ChessPieceType.PAWN) {
                    val dir = if (byColor == ChessColor.WHITE) -1 else 1
                    if (r + dir == target.row && (c - 1 == target.col || c + 1 == target.col)) return true
                } else {
                    val moves = pseudoLegalMoves(board, Square(r, c), p, includeCastling = false)
                    if (moves.any { it.to == target }) return true
                }
            }
        }
        return false
    }

    private fun pseudoLegalMoves(
        board: List<List<ChessPiece?>>,
        from: Square,
        piece: ChessPiece,
        includeCastling: Boolean,
        enPassantTarget: Square? = null,
    ): List<ChessMove> {
        val moves = ArrayList<ChessMove>(16)
        when (piece.type) {
            ChessPieceType.PAWN -> {
                val dir = if (piece.color == ChessColor.WHITE) -1 else 1
                val startRow = if (piece.color == ChessColor.WHITE) 6 else 1
                val promoRow = if (piece.color == ChessColor.WHITE) 0 else 7
                val one = Square(from.row + dir, from.col)
                if (one.isValid && board[one.row][one.col] == null) {
                    if (one.row == promoRow) {
                        moves.add(ChessMove(from, one, promotion = ChessPieceType.QUEEN))
                    } else {
                        moves.add(ChessMove(from, one))
                        val two = Square(from.row + dir * 2, from.col)
                        if (from.row == startRow && two.isValid && board[two.row][two.col] == null) {
                            moves.add(ChessMove(from, two))
                        }
                    }
                }
                for (dc in listOf(-1, 1)) {
                    val capSq = Square(from.row + dir, from.col + dc)
                    if (!capSq.isValid) continue
                    val target = board[capSq.row][capSq.col]
                    if (target != null && target.color != piece.color) {
                        moves.add(
                            ChessMove(
                                from = from,
                                to = capSq,
                                captured = target,
                                promotion = if (capSq.row == promoRow) ChessPieceType.QUEEN else null,
                            )
                        )
                    } else if (enPassantTarget != null && capSq == enPassantTarget) {
                        val epVictim = board[from.row][capSq.col]
                        if (epVictim != null && epVictim.color != piece.color && epVictim.type == ChessPieceType.PAWN) {
                            moves.add(ChessMove(from = from, to = capSq, captured = epVictim, isEnPassant = true))
                        }
                    }
                }
            }

            ChessPieceType.KNIGHT -> {
                val jumps = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
                for ((dr, dc) in jumps) {
                    val sq = Square(from.row + dr, from.col + dc)
                    if (!sq.isValid) continue
                    val target = board[sq.row][sq.col]
                    if (target == null || target.color != piece.color) {
                        moves.add(ChessMove(from, sq, captured = target))
                    }
                }
            }

            ChessPieceType.BISHOP -> addRayMoves(board, from, piece, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1), moves)
            ChessPieceType.ROOK -> addRayMoves(board, from, piece, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1), moves)
            ChessPieceType.QUEEN -> addRayMoves(
                board, from, piece,
                listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1),
                moves,
            )

            ChessPieceType.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val sq = Square(from.row + dr, from.col + dc)
                        if (!sq.isValid) continue
                        val target = board[sq.row][sq.col]
                        if (target == null || target.color != piece.color) {
                            moves.add(ChessMove(from, sq, captured = target))
                        }
                    }
                }
                if (includeCastling && !piece.hasMoved && !isSquareAttacked(board, from, piece.color.opposite())) {
                    val row = from.row
                    val opp = piece.color.opposite()
                    // Kingside
                    val kRook = board[row][7]
                    if (kRook != null && kRook.type == ChessPieceType.ROOK && kRook.color == piece.color && !kRook.hasMoved &&
                        board[row][5] == null && board[row][6] == null &&
                        !isSquareAttacked(board, Square(row, 5), opp) &&
                        !isSquareAttacked(board, Square(row, 6), opp)
                    ) {
                        moves.add(ChessMove(from, Square(row, 6), isCastlingKingside = true))
                    }
                    // Queenside
                    val qRook = board[row][0]
                    if (qRook != null && qRook.type == ChessPieceType.ROOK && qRook.color == piece.color && !qRook.hasMoved &&
                        board[row][1] == null && board[row][2] == null && board[row][3] == null &&
                        !isSquareAttacked(board, Square(row, 3), opp) &&
                        !isSquareAttacked(board, Square(row, 2), opp)
                    ) {
                        moves.add(ChessMove(from, Square(row, 2), isCastlingQueenside = true))
                    }
                }
            }
        }
        return moves
    }

    private fun addRayMoves(
        board: List<List<ChessPiece?>>,
        from: Square,
        piece: ChessPiece,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>,
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val target = board[r][c]
                if (target == null) {
                    out.add(ChessMove(from, Square(r, c)))
                } else {
                    if (target.color != piece.color) {
                        out.add(ChessMove(from, Square(r, c), captured = target))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }
}

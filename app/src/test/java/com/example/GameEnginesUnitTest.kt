package com.example

import com.example.core.audio.SoundEngine
import com.example.core.rendering.Camera3DState
import com.example.core.rendering.CameraViewMode
import com.example.core.rendering.ProjectiveCamera3D
import com.example.games.carrom.engine.BOARD_PLAY_LIMIT
import com.example.games.carrom.engine.CarromAi
import com.example.games.carrom.engine.CarromDifficulty
import com.example.games.carrom.engine.CarromDisc
import com.example.games.carrom.engine.CarromGameState
import com.example.games.carrom.engine.CarromMode
import com.example.games.carrom.engine.CarromPhysicsEngine
import com.example.games.carrom.engine.CarromPieceType
import com.example.games.carrom.engine.POCKET_COORD
import com.example.games.carrom.engine.QueenStatus
import com.example.games.chess.engine.ChessAi
import com.example.games.chess.engine.ChessColor
import com.example.games.chess.engine.ChessDifficulty
import com.example.games.chess.engine.ChessEngine
import com.example.games.chess.engine.ChessGameOutcome
import com.example.games.chess.engine.ChessMove
import com.example.games.chess.engine.ChessPuzzles
import com.example.games.chess.engine.PieceType
import com.example.games.sixteenguti.engine.GutiMove
import com.example.games.sixteenguti.engine.GutiPlayer
import com.example.games.sixteenguti.engine.SixteenGutiAi
import com.example.games.sixteenguti.engine.SixteenGutiBoardGraph
import com.example.games.sixteenguti.engine.SixteenGutiDifficulty
import com.example.games.sixteenguti.engine.SixteenGutiEngine
import com.example.games.sixteenguti.engine.SixteenGutiOutcome
import com.example.games.sixteenguti.engine.SixteenGutiRuleVariant
import com.example.games.sixteenguti.engine.SixteenGutiState
import com.example.ui.theme.ThemeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GameEnginesUnitTest {

    // ======================== CARROM TESTS ========================

    @Test
    fun carromInitialRackHas19CoinsAnd1Striker() {
        val rack = CarromPhysicsEngine.createInitialRack()
        assertEquals(20, rack.size)
        assertEquals(9, rack.count { it.type == CarromPieceType.WHITE })
        assertEquals(9, rack.count { it.type == CarromPieceType.BLACK })
        assertEquals(1, rack.count { it.type == CarromPieceType.QUEEN })
        assertEquals(1, rack.count { it.type == CarromPieceType.STRIKER })
    }

    @Test
    fun carromPhysicsKeepsDiscsInsideBoardBoundariesAndTransfersMomentum() {
        var state = CarromGameState(mode = CarromMode.LOCAL_2P)
        state = CarromPhysicsEngine.shoot(state, 0.25f, -3.5f)
        assertTrue(state.isSimulating)

        var ticks = 0
        while (state.isSimulating && ticks < 600) {
            state = CarromPhysicsEngine.stepSimulation(state, 1f / 60f)
            for (d in state.discs.filter { !it.pocketed }) {
                assertTrue("Disc X out of bounds: ${d.x}", abs(d.x) <= BOARD_PLAY_LIMIT)
                assertTrue("Disc Y out of bounds: ${d.y}", abs(d.y) <= BOARD_PLAY_LIMIT)
            }
            ticks++
        }
        assertFalse("Simulation should settle to rest", state.isSimulating)
        // Center rack should have dispersed after break shot
        val movedCoins = state.discs.filter { it.type != CarromPieceType.STRIKER && (abs(it.x) > 0.22f || abs(it.y) > 0.22f) }
        assertTrue("Break shot should scatter coins", movedCoins.isNotEmpty())
    }

    @Test
    fun carromPocketDetectionCapturesCoinHeadingIntoCorner() {
        val discs = listOf(
            CarromDisc(id = 0, type = CarromPieceType.STRIKER, x = 0f, y = 0.6f),
            CarromDisc(id = 1, type = CarromPieceType.WHITE, x = POCKET_COORD - 0.14f, y = -POCKET_COORD + 0.14f, vx = 1.6f, vy = -1.6f),
            CarromDisc(id = 2, type = CarromPieceType.BLACK, x = 0f, y = 0f)
        )
        var state = CarromGameState(mode = CarromMode.LOCAL_2P, discs = discs, isSimulating = true)
        repeat(120) {
            if (state.isSimulating) state = CarromPhysicsEngine.stepSimulation(state, 1f / 60f)
        }
        assertTrue("Target white coin should be pocketed", state.discs.first { it.id == 1 }.pocketed)
    }

    @Test
    fun carromQueenCoverAndReturnRulesWorkCorrectly() {
        val base = CarromGameState(mode = CarromMode.LOCAL_2P, currentPlayer = 0)
        // Pocket Queen only -> enters PENDING_COVER_WHITE and keeps turn
        val afterQueenOnly = CarromPhysicsEngine.resolveTurnRules(
            base.copy(
                discs = base.discs.map { if (it.type == CarromPieceType.QUEEN) it.copy(pocketed = true) else it },
                turnPocketedTypes = listOf(CarromPieceType.QUEEN)
            )
        )
        assertEquals(QueenStatus.PENDING_COVER_WHITE, afterQueenOnly.queenStatus)
        assertEquals(0, afterQueenOnly.currentPlayer)

        // Fail to cover on next shot -> Queen returns to board and turn switches to player 1
        val afterMiss = CarromPhysicsEngine.resolveTurnRules(
            afterQueenOnly.copy(turnPocketedTypes = emptyList())
        )
        assertEquals(QueenStatus.ON_BOARD, afterMiss.queenStatus)
        assertEquals(1, afterMiss.currentPlayer)
        assertFalse(afterMiss.discs.first { it.type == CarromPieceType.QUEEN }.pocketed)
    }

    @Test
    fun carromStrikerFoulReturnsOwnCoinAndSwitchesTurn() {
        val base = CarromGameState(mode = CarromMode.LOCAL_2P, currentPlayer = 0)
        val firstWhiteId = base.discs.first { it.type == CarromPieceType.WHITE }.id
        val withOnePocketed = base.copy(
            discs = base.discs.map {
                when {
                    it.id == firstWhiteId -> it.copy(pocketed = true)
                    it.type == CarromPieceType.STRIKER -> it.copy(pocketed = true)
                    else -> it
                }
            },
            turnPocketedTypes = listOf(CarromPieceType.STRIKER)
        )
        val afterFoul = CarromPhysicsEngine.resolveTurnRules(withOnePocketed)
        assertEquals(1, afterFoul.currentPlayer)
        assertFalse("Returned own coin should be back on board", afterFoul.discs.first { it.id == firstWhiteId }.pocketed)
    }

    @Test
    fun carromAiPlansValidShotAcrossDifficulties() {
        CarromDifficulty.entries.forEach { diff ->
            val state = CarromGameState(mode = CarromMode.VS_AI, difficulty = diff, currentPlayer = 1)
            val shot = CarromAi.planBestShot(state)
            val positioned = CarromPhysicsEngine.positionStriker(state, shot.baselineT)
            val fired = CarromPhysicsEngine.shoot(positioned, shot.vx, shot.vy)
            assertTrue("AI shot should launch striker cleanly for $diff", fired.isSimulating)
        }
    }

    @Test
    fun carromStateSerializationRoundTripsExactBoard() {
        val original = CarromGameState(
            mode = CarromMode.VS_AI,
            difficulty = CarromDifficulty.EXPERT,
            discs = CarromPhysicsEngine.createInitialRack().mapIndexed { index, disc ->
                when (index) {
                    1 -> disc.copy(x = 0.4215f, y = -0.3125f, pocketed = false)
                    2 -> disc.copy(pocketed = true)
                    else -> disc
                }
            },
            currentPlayer = 1,
            strikerPosNormalized = 0.35f,
            queenStatus = QueenStatus.PENDING_COVER_WHITE,
            whiteScore = 4,
            blackScore = 2,
            shotCount = 7
        )
        val payload = CarromPhysicsEngine.serializeState(original)
        val restored = CarromPhysicsEngine.deserializeState(payload)
        assertNotNull("Deserialized Carrom state should not be null", restored)
        assertEquals(original.mode, restored!!.mode)
        assertEquals(original.difficulty, restored.difficulty)
        assertEquals(original.currentPlayer, restored.currentPlayer)
        assertEquals(original.queenStatus, restored.queenStatus)
        assertEquals(original.whiteScore, restored.whiteScore)
        assertEquals(original.blackScore, restored.blackScore)
        assertEquals(original.shotCount, restored.shotCount)
        assertEquals(original.strikerPosNormalized, restored.strikerPosNormalized, 0.001f)
        assertEquals(original.discs.size, restored.discs.size)
        assertEquals(0.4215f, restored.discs[1].x, 0.001f)
        assertEquals(-0.3125f, restored.discs[1].y, 0.001f)
        assertTrue(restored.discs[2].pocketed)
        assertNull(CarromPhysicsEngine.deserializeState("invalid-payload"))
    }

    // ======================== CHESS TESTS ========================

    @Test
    fun chessInitialPositionHas20LegalMovesAndRoundTripsFen() {
        val pos = ChessEngine.initialPosition()
        assertEquals(20, ChessEngine.legalMoves(pos).size)
        assertEquals(ChessEngine.STARTING_FEN, pos.toFen())
    }

    @Test
    fun chessCastlingMovesKingAndRookLegally() {
        val pos = ChessEngine.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val legal = ChessEngine.legalMovesFrom(pos, 60) // e1
        val ksCastle = legal.firstOrNull { it.isCastleKingside }
        val qsCastle = legal.firstOrNull { it.isCastleQueenside }
        assertNotNull(ksCastle)
        assertNotNull(qsCastle)

        val afterKs = ChessEngine.makeMove(pos, ksCastle!!)
        assertEquals(PieceType.KING, afterKs.board[62]?.type) // g1
        assertEquals(PieceType.ROOK, afterKs.board[61]?.type) // f1
        assertNull(afterKs.board[63])
    }

    @Test
    fun chessEnPassantCapturesPassingPawn() {
        // White pawn on e5 (sq 28), Black plays d7-d5 (sq 11 -> 27)
        var pos = ChessEngine.fromFen("4k3/3p4/8/4P3/8/8/8/4K3 b - - 0 1")
        pos = ChessEngine.makeMove(pos, ChessMove(11, 27))
        assertEquals(19, pos.enPassantSquare) // d6
        val epMove = ChessEngine.legalMovesFrom(pos, 28).firstOrNull { it.isEnPassant }
        assertNotNull("En passant should be legal", epMove)
        val afterEp = ChessEngine.makeMove(pos, epMove!!)
        assertNull("Captured pawn on d5 must be removed", afterEp.board[27])
        assertEquals(PieceType.PAWN, afterEp.board[19]?.type)
    }

    @Test
    fun chessPawnPromotionOffersAllFourPieces() {
        val pos = ChessEngine.fromFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val promos = ChessEngine.legalMovesFrom(pos, 8).filter { it.to == 0 }
        assertEquals(4, promos.size)
        val promoted = ChessEngine.makeMove(pos, promos.first { it.promotion == PieceType.QUEEN })
        assertEquals(PieceType.QUEEN, promoted.board[0]?.type)
    }

    @Test
    fun chessDetectsScholarsCheckmateAndStalemate() {
        // Scholar's mate: 1. e4 e5 2. Qh5 Nc6 3. Bc4 Nf6 4. Qxf7#
        var pos = ChessEngine.initialPosition()
        val uciSeq = listOf("e2e4", "e7e5", "d1h5", "b8c6", "f1c4", "g8f6", "h5f7")
        for (uci in uciSeq) {
            val move = ChessEngine.legalMoves(pos).first { it.toUci() == uci }
            pos = ChessEngine.makeMove(pos, move)
        }
        assertEquals(ChessGameOutcome.CHECKMATE_WHITE_WINS, pos.outcome)

        // Classic Stalemate
        val stale = ChessEngine.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertEquals(ChessGameOutcome.STALEMATE, stale.outcome)
    }

    @Test
    fun chessAllBundledPuzzlesHaveLegalSolutions() {
        assertEquals(10, ChessPuzzles.all.size)
        for (pz in ChessPuzzles.all) {
            val pos = ChessEngine.fromFen(pz.fen)
            val sol = ChessEngine.legalMoves(pos).firstOrNull { it.toUci() == pz.solutionUci }
            assertNotNull("Puzzle ${pz.id} solution ${pz.solutionUci} must be legal", sol)
        }
    }

    @Test
    fun chessAiFindsMateInOneAndAlwaysPlaysLegalMoves() {
        val matePos = ChessEngine.fromFen("6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1")
        val move = ChessAi.chooseMove(matePos, ChessDifficulty.EXPERT)
        assertNotNull(move)
        assertEquals("d1d8", move!!.toUci())
    }

    // ======================== 16 GUTI (SHOLO GUTI) TESTS ========================

    @Test
    fun sixteenGutiGraphHas37NodesAnd16BeadsPerPlayer() {
        assertEquals(37, SixteenGutiBoardGraph.nodes.size)
        val state = SixteenGutiEngine.initialState()
        assertEquals(16, state.playerOneCount)
        assertEquals(16, state.playerTwoCount)
        assertEquals(5, state.board.count { it == null })
    }

    @Test
    fun sixteenGutiSupportsMultiJumpCapturesAndMandatoryVariant() {
        // Place P1 bead at node 16 (A5), P2 beads at 17 (B5) and 19 (D5), empty at 18 (C5) and 20 (E5)
        val customBoard = MutableList<GutiPlayer?>(37) { null }
        customBoard[16] = GutiPlayer.PLAYER_ONE
        customBoard[17] = GutiPlayer.PLAYER_TWO
        customBoard[19] = GutiPlayer.PLAYER_TWO
        customBoard[0] = GutiPlayer.PLAYER_TWO // extra enemy so game continues after 2 jumps

        val mandatoryState = SixteenGutiState(
            board = customBoard,
            currentPlayer = GutiPlayer.PLAYER_ONE,
            ruleVariant = SixteenGutiRuleVariant.TOURNAMENT_MANDATORY_CAPTURE
        )
        val legal = SixteenGutiEngine.legalMoves(mandatoryState)
        assertTrue("Tournament variant forces capture moves only", legal.all { it.isCapture })
        assertEquals(1, legal.size)
        assertEquals(GutiMove(16, 18, 17), legal.first())

        // Apply first jump -> must keep turn in multi-jump chain at node 18!
        val afterJump1 = SixteenGutiEngine.applyMove(mandatoryState, legal.first())
        assertEquals(GutiPlayer.PLAYER_ONE, afterJump1.currentPlayer)
        assertEquals(18, afterJump1.chainPieceNode)

        // Apply second jump 18 -> 20 capturing 19
        val jump2 = SixteenGutiEngine.legalMoves(afterJump1).first()
        assertEquals(GutiMove(18, 20, 19), jump2)
        val afterJump2 = SixteenGutiEngine.applyMove(afterJump1, jump2)
        assertTrue(afterJump2.achievedMultiJump)
        assertEquals(GutiPlayer.PLAYER_TWO, afterJump2.currentPlayer)
        assertEquals(1, afterJump2.playerTwoCount)
    }

    @Test
    fun sixteenGutiDetectsWinAndSerializesCleanly() {
        val board = MutableList<GutiPlayer?>(37) { null }
        board[16] = GutiPlayer.PLAYER_ONE
        board[17] = GutiPlayer.PLAYER_TWO
        val state = SixteenGutiState(board = board, currentPlayer = GutiPlayer.PLAYER_ONE)
        val finished = SixteenGutiEngine.applyMove(state, GutiMove(16, 18, 17))
        assertEquals(SixteenGutiOutcome.PLAYER_ONE_WINS, finished.outcome)

        val serialized = SixteenGutiEngine.serializeState(state)
        val restored = SixteenGutiEngine.deserializeState(serialized)
        assertNotNull(restored)
        assertEquals(state.board, restored!!.board)
    }

    @Test
    fun sixteenGutiAiPrefersCaptureAndReturnsLegalMoves() {
        val board = MutableList<GutiPlayer?>(37) { null }
        board[16] = GutiPlayer.PLAYER_TWO
        board[17] = GutiPlayer.PLAYER_ONE
        board[36] = GutiPlayer.PLAYER_ONE
        val state = SixteenGutiState(board = board, currentPlayer = GutiPlayer.PLAYER_TWO)
        val move = SixteenGutiAi.chooseMove(state, SixteenGutiDifficulty.EXPERT)
        assertNotNull(move)
        assertTrue("AI should take available capture", move!!.isCapture)
        assertEquals(18, move.to)
    }

    // ======================== PLATFORM, THEMES, AUDIO & 3D CAMERA TESTS ========================

    @Test
    fun themeCatalogHasOver100DistinctThemesWithPremiumWhiteDefault() {
        val themes = ThemeCatalog.allThemes
        assertTrue("Must contain >= 100 themes, got ${themes.size}", themes.size >= 100)
        assertEquals(themes.size, themes.map { it.id }.toSet().size)
        assertEquals("premium_white", ThemeCatalog.defaultTheme.id)
        assertEquals("Premium White", ThemeCatalog.defaultTheme.name)
    }

    @Test
    fun soundLibraryHasOver100DistinctOriginalCues() {
        val sounds = SoundEngine.soundLibrary
        assertTrue("Must contain >= 100 sounds, got ${sounds.size}", sounds.size >= 100)
        assertEquals(sounds.size, sounds.map { it.id }.toSet().size)
    }

    @Test
    fun projectiveCameraUnprojectionIsAccurateAcrossCameraAngles() {
        val configs = listOf(
            Camera3DState(CameraViewMode.TOP_2D, 0f, 0f, 1.0f),
            Camera3DState(CameraViewMode.ANGLED_3D, 28f, 0f, 1.0f),
            Camera3DState(CameraViewMode.FREE_3D, 36f, 22f, 1.2f),
            Camera3DState(CameraViewMode.FREE_3D, 18f, -30f, 0.85f)
        )
        val testPoints = listOf(-0.6f to -0.5f, 0.4f to 0.65f, 0f to 0f, 0.72f to -0.35f)
        for (cfg in configs) {
            val cam = ProjectiveCamera3D(1080f, 1080f, cfg)
            for ((bx, by) in testPoints) {
                val screen = cam.project(bx, by, 0f)
                val back = cam.unprojectToBoard(screen)
                assertEquals("X roundtrip failed for $cfg", bx, back.x, 0.002f)
                assertEquals("Y roundtrip failed for $cfg", by, back.y, 0.002f)
            }
        }
    }
}

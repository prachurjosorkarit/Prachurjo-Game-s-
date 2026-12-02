package com.example.games.chess.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.SoundEngine
import com.example.core.datastore.BoardMaterialPreset
import com.example.core.datastore.StudioPreferences
import com.example.core.rendering.Camera3DState
import com.example.core.rendering.CameraControlStrip
import com.example.core.rendering.CameraViewMode
import com.example.core.rendering.ProjectiveCamera3D
import com.example.core.rendering.VirtualRoomBackdrop
import com.example.core.rendering.resolveBoardMaterial
import com.example.games.chess.engine.ChessAi
import com.example.games.chess.engine.ChessColor
import com.example.games.chess.engine.ChessDifficulty
import com.example.games.chess.engine.ChessEngine
import com.example.games.chess.engine.ChessGameOutcome
import com.example.games.chess.engine.ChessMode
import com.example.games.chess.engine.ChessMove
import com.example.games.chess.engine.ChessPiece
import com.example.games.chess.engine.ChessPosition
import com.example.games.chess.engine.ChessPuzzles
import com.example.games.chess.engine.PieceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.floor

@Composable
fun ChessScreen(
    initialMode: ChessMode = ChessMode.VS_AI,
    initialFen: String? = null,
    initialPuzzleIndex: Int = 0,
    prefs: StudioPreferences,
    soundEngine: SoundEngine,
    playerName: String,
    onMatchFinished: (mode: String, result: String, scoreSummary: String, moves: Int, durationSec: Int, replaySan: String) -> Unit,
    onCastlePerformed: () -> Unit,
    onPuzzleSolved: (puzzleId: String) -> Unit,
    onSaveSession: (mode: String, difficulty: String, summary: String, fenPayload: String) -> Unit,
    onBack: () -> Unit
) {
    var mode by remember { mutableStateOf(initialMode) }
    var difficulty by remember { mutableStateOf(ChessDifficulty.MEDIUM) }
    var puzzleIdx by remember { mutableIntStateOf(initialPuzzleIndex.coerceIn(0, ChessPuzzles.all.lastIndex)) }
    var position by remember {
        mutableStateOf(
            when {
                initialFen != null -> ChessEngine.fromFen(initialFen)
                initialMode == ChessMode.PUZZLES -> ChessEngine.fromFen(ChessPuzzles.all[puzzleIdx].fen)
                else -> ChessEngine.initialPosition()
            }
        )
    }
    var undoStack by remember { mutableStateOf<List<ChessPosition>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<ChessPosition>>(emptyList()) }
    var selectedSquare by remember { mutableStateOf<Int?>(null) }
    var pendingPromotionMoves by remember { mutableStateOf<List<ChessMove>>(emptyList()) }
    var boardFlipped by remember { mutableStateOf(false) }

    // Clock state (in seconds; 0 means untimed)
    var clockMinutes by remember { mutableIntStateOf(prefs.chessDefaultMinutes) }
    var whiteTimeSec by remember { mutableIntStateOf(prefs.chessDefaultMinutes * 60) }
    var blackTimeSec by remember { mutableIntStateOf(prefs.chessDefaultMinutes * 60) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showCameraControls by remember { mutableStateOf(false) }
    var puzzleBanner by remember { mutableStateOf<String?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var resultRecorded by remember { mutableStateOf(false) }

    var cameraState by remember {
        mutableStateOf(
            Camera3DState(
                mode = if (prefs.defaultCamera3D) CameraViewMode.ANGLED_3D else CameraViewMode.TOP_2D,
                pitchDegrees = 24f
            )
        )
    }
    val material = remember(prefs.boardMaterialId) { resolveBoardMaterial(prefs.boardMaterialId) }
    val legalFromSelected = remember(position, selectedSquare) {
        selectedSquare?.let { ChessEngine.legalMovesFrom(position, it) } ?: emptyList()
    }

    fun startNewMatch(newMode: ChessMode = mode, newDiff: ChessDifficulty = difficulty, newClockMin: Int = clockMinutes) {
        mode = newMode
        difficulty = newDiff
        clockMinutes = newClockMin
        whiteTimeSec = newClockMin * 60
        blackTimeSec = newClockMin * 60
        elapsedSeconds = 0
        undoStack = emptyList()
        redoStack = emptyList()
        selectedSquare = null
        pendingPromotionMoves = emptyList()
        puzzleBanner = null
        showHint = false
        resultRecorded = false
        position = if (newMode == ChessMode.PUZZLES) {
            ChessEngine.fromFen(ChessPuzzles.all[puzzleIdx].fen)
        } else {
            ChessEngine.initialPosition()
        }
    }

    fun applyValidatedMove(move: ChessMove) {
        if (mode == ChessMode.PUZZLES) {
            val puzzle = ChessPuzzles.all[puzzleIdx]
            if (move.toUci() == puzzle.solutionUci) {
                undoStack = undoStack + position
                position = ChessEngine.makeMove(position, move)
                selectedSquare = null
                soundEngine.play("chess_puzzle_ok")
                soundEngine.haptic(28L, 150)
                puzzleBanner = "Puzzle Solved! ${puzzle.title} completed."
                onPuzzleSolved(puzzle.id)
            } else {
                soundEngine.play("chess_illegal")
                puzzleBanner = "Not the strongest move — try again or tap Hint."
                selectedSquare = null
            }
            return
        }

        undoStack = undoStack + position
        redoStack = emptyList()
        val next = ChessEngine.makeMove(position, move)
        position = next
        selectedSquare = null

        if (move.isCastleKingside || move.isCastleQueenside) {
            soundEngine.play("chess_castle")
            onCastlePerformed()
        } else if (move.promotion != null) {
            soundEngine.play("chess_promote")
        } else if (move.capturedPiece != null || move.isEnPassant) {
            soundEngine.play("chess_capture")
        } else {
            soundEngine.play("chess_move")
        }
        soundEngine.haptic(16L, 90)

        when {
            next.outcome == ChessGameOutcome.CHECKMATE_WHITE_WINS || next.outcome == ChessGameOutcome.CHECKMATE_BLACK_WINS ->
                soundEngine.play("chess_checkmate")
            ChessEngine.isInCheck(next.board, next.sideToMove) ->
                soundEngine.play("chess_check")
            next.outcome != ChessGameOutcome.ONGOING ->
                soundEngine.play("chess_draw")
        }
    }

    BackHandler {
        if (!showPauseDialog) {
            isPaused = true
            showPauseDialog = true
        } else {
            onBack()
        }
    }

    // Chess clock ticking
    LaunchedEffect(position.sideToMove, position.outcome, isPaused, clockMinutes, mode) {
        if (position.outcome != ChessGameOutcome.ONGOING || isPaused || mode == ChessMode.PUZZLES) return@LaunchedEffect
        while (position.outcome == ChessGameOutcome.ONGOING && !isPaused) {
            delay(1000L)
            elapsedSeconds++
            if (clockMinutes > 0) {
                if (position.sideToMove == ChessColor.WHITE) {
                    whiteTimeSec = (whiteTimeSec - 1).coerceAtLeast(0)
                    if (whiteTimeSec == 0) {
                        position = position.copy(outcome = ChessGameOutcome.TIMEOUT_BLACK_WINS)
                    }
                } else {
                    blackTimeSec = (blackTimeSec - 1).coerceAtLeast(0)
                    if (blackTimeSec == 0) {
                        position = position.copy(outcome = ChessGameOutcome.TIMEOUT_WHITE_WINS)
                    }
                }
            }
        }
    }

    // AI Turn Execution (runs off Main Thread on Dispatchers.Default)
    LaunchedEffect(position, mode, difficulty, isPaused) {
        if (mode == ChessMode.VS_AI &&
            position.sideToMove == ChessColor.BLACK &&
            position.outcome == ChessGameOutcome.ONGOING &&
            !isPaused
        ) {
            delay(360L)
            val aiMove = withContext(Dispatchers.Default) {
                ChessAi.chooseMove(position, difficulty)
            }
            if (aiMove != null) {
                applyValidatedMove(aiMove)
            }
        }
    }

    // Record finished match
    LaunchedEffect(position.outcome) {
        if (position.outcome != ChessGameOutcome.ONGOING && !resultRecorded && mode != ChessMode.PUZZLES) {
            resultRecorded = true
            val result = when (position.outcome) {
                ChessGameOutcome.CHECKMATE_WHITE_WINS,
                ChessGameOutcome.RESIGNED_WHITE_WINS,
                ChessGameOutcome.TIMEOUT_WHITE_WINS -> if (mode == ChessMode.VS_AI) "WIN" else "LOCAL_P1"
                ChessGameOutcome.CHECKMATE_BLACK_WINS,
                ChessGameOutcome.RESIGNED_BLACK_WINS,
                ChessGameOutcome.TIMEOUT_BLACK_WINS -> if (mode == ChessMode.VS_AI) "LOSS" else "LOCAL_P2"
                else -> "DRAW"
            }
            val replaySan = position.history.joinToString(" ") { it.san }
            onMatchFinished(
                mode.label,
                result,
                outcomeLabel(position.outcome),
                position.history.size,
                elapsedSeconds,
                replaySan
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        VirtualRoomBackdrop(prefs = prefs)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                isPaused = true
                                showPauseDialog = true
                            },
                            modifier = Modifier.testTag("chess_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Chess menu")
                        }
                        Column {
                            Text("Chess 3D", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (mode == ChessMode.PUZZLES) {
                                    "Puzzle ${puzzleIdx + 1}/${ChessPuzzles.all.size}: ${ChessPuzzles.all[puzzleIdx].title}"
                                } else {
                                    "${mode.label}${if (mode == ChessMode.VS_AI) " • ${difficulty.label}" else ""}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row {
                        IconButton(onClick = { boardFlipped = !boardFlipped }, modifier = Modifier.testTag("chess_flip_btn")) {
                            Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = "Flip board")
                        }
                        IconButton(onClick = { showCameraControls = !showCameraControls }, modifier = Modifier.testTag("chess_cam_btn")) {
                            Icon(Icons.Rounded.Tune, contentDescription = "3D Camera")
                        }
                        IconButton(onClick = { showRulesDialog = true }, modifier = Modifier.testTag("chess_rules_btn")) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "Chess rules")
                        }
                        IconButton(onClick = {
                            isPaused = true
                            showPauseDialog = true
                        }, modifier = Modifier.testTag("chess_pause_btn")) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Pause")
                        }
                    }
                }
            }

            // Player Clocks & Turn Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChessPlayerClockCard(
                    name = if (mode == ChessMode.VS_AI) "AI (${difficulty.label})" else "Black",
                    secondsLeft = if (clockMinutes > 0) blackTimeSec else null,
                    isActive = position.sideToMove == ChessColor.BLACK && position.outcome == ChessGameOutcome.ONGOING,
                    inCheck = ChessEngine.isInCheck(position.board, ChessColor.BLACK),
                    isWhite = false,
                    modifier = Modifier.weight(1f)
                )
                ChessPlayerClockCard(
                    name = if (mode == ChessMode.VS_AI) playerName else "White",
                    secondsLeft = if (clockMinutes > 0) whiteTimeSec else null,
                    isActive = position.sideToMove == ChessColor.WHITE && position.outcome == ChessGameOutcome.ONGOING,
                    inCheck = ChessEngine.isInCheck(position.board, ChessColor.WHITE),
                    isWhite = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (showCameraControls) {
                CameraControlStrip(cameraState = cameraState, onChange = { cameraState = it })
            }

            // Puzzle hint / status ribbon
            if (mode == ChessMode.PUZZLES) {
                val puzzle = ChessPuzzles.all[puzzleIdx]
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = puzzleBanner ?: if (showHint) "Hint: ${puzzle.hint}" else "White to move — find the winning tactical strike!",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            showHint = true
                            soundEngine.play("chess_puzzle_hint")
                        }) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hint")
                        }
                        TextButton(onClick = {
                            puzzleIdx = (puzzleIdx + 1) % ChessPuzzles.all.size
                            startNewMatch(ChessMode.PUZZLES)
                        }) {
                            Text("Next")
                        }
                    }
                }
            }

            // Interactive 3D / 2D Chessboard Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(position, selectedSquare, boardFlipped, cameraState, mode) {
                        detectTapGestures { tapOffset ->
                            if (position.outcome != ChessGameOutcome.ONGOING) return@detectTapGestures
                            if (mode == ChessMode.VS_AI && position.sideToMove == ChessColor.BLACK) return@detectTapGestures

                            val cam = ProjectiveCamera3D(
                                canvasWidth = size.width.toFloat(),
                                canvasHeight = size.height.toFloat(),
                                cameraState = cameraState,
                                boardFillRatio = 0.88f
                            )
                            val b = cam.unprojectToBoard(tapOffset)
                            val limit = 0.88f
                            if (b.x !in -limit..limit || b.y !in -limit..limit) {
                                selectedSquare = null
                                return@detectTapGestures
                            }
                            val rawCol = floor(((b.x + limit) / (2f * limit)) * 8f).toInt().coerceIn(0, 7)
                            val rawRow = floor(((b.y + limit) / (2f * limit)) * 8f).toInt().coerceIn(0, 7)
                            val sq = if (boardFlipped) (7 - rawRow) * 8 + (7 - rawCol) else rawRow * 8 + rawCol

                            val matchingMoves = legalFromSelected.filter { it.to == sq }
                            if (matchingMoves.isNotEmpty()) {
                                if (matchingMoves.size > 1 && matchingMoves.any { it.promotion != null }) {
                                    pendingPromotionMoves = matchingMoves
                                } else {
                                    applyValidatedMove(matchingMoves.first())
                                }
                            } else {
                                val clickedPiece = position.board[sq]
                                if (clickedPiece != null && clickedPiece.color == position.sideToMove) {
                                    selectedSquare = sq
                                    soundEngine.play("chess_pickup")
                                } else {
                                    selectedSquare = null
                                }
                            }
                        }
                    }
                    .testTag("chess_board_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cam = ProjectiveCamera3D(
                        canvasWidth = size.width,
                        canvasHeight = size.height,
                        cameraState = cameraState,
                        boardFillRatio = 0.88f
                    )
                    drawChessBoard3D(
                        cam = cam,
                        position = position,
                        selectedSquare = selectedSquare,
                        legalMoves = legalFromSelected,
                        boardFlipped = boardFlipped,
                        material = material,
                        prefs = prefs
                    )
                }
            }

            // SAN Move History Tape
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (position.history.isEmpty()) {
                        Text(
                            text = "Tap any piece to view legal moves • Full FIDE rules active",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        position.history.forEachIndexed { idx, rec ->
                            val prefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                            Text(
                                text = "$prefix${rec.san}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (idx == position.history.lastIndex) FontWeight.Bold else FontWeight.Normal,
                                color = if (idx == position.history.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar (Undo / Redo / Draw / Resign)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                val stepsBack = if (mode == ChessMode.VS_AI && undoStack.size >= 2 && position.sideToMove == ChessColor.WHITE) 2 else 1
                                val targetIdx = (undoStack.size - stepsBack).coerceAtLeast(0)
                                redoStack = redoStack + position
                                position = undoStack[targetIdx]
                                undoStack = undoStack.take(targetIdx)
                                selectedSquare = null
                                soundEngine.play("chess_undo")
                            }
                        },
                        enabled = undoStack.isNotEmpty(),
                        modifier = Modifier.testTag("chess_undo_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Undo")
                    }

                    TextButton(
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                undoStack = undoStack + position
                                position = redoStack.last()
                                redoStack = redoStack.dropLast(1)
                                selectedSquare = null
                            }
                        },
                        enabled = redoStack.isNotEmpty(),
                        modifier = Modifier.testTag("chess_redo_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Redo")
                    }

                    if (mode != ChessMode.PUZZLES && position.outcome == ChessGameOutcome.ONGOING) {
                        TextButton(
                            onClick = { position = position.copy(outcome = ChessGameOutcome.DRAW_AGREED) },
                            modifier = Modifier.testTag("chess_draw_btn")
                        ) {
                            Text("Draw")
                        }
                        TextButton(
                            onClick = {
                                val resOutcome = if (position.sideToMove == ChessColor.WHITE) {
                                    ChessGameOutcome.RESIGNED_BLACK_WINS
                                } else {
                                    ChessGameOutcome.RESIGNED_WHITE_WINS
                                }
                                position = position.copy(outcome = resOutcome)
                            },
                            modifier = Modifier.testTag("chess_resign_btn")
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = "Resign", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resign")
                        }
                    }
                }
            }
        }
    }

    // Pawn Promotion Chooser Dialog
    if (pendingPromotionMoves.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { pendingPromotionMoves = emptyList() },
            title = { Text("Promote Pawn") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pendingPromotionMoves.forEach { move ->
                        val label = move.promotion?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Queen"
                        Button(
                            onClick = {
                                pendingPromotionMoves = emptyList()
                                applyValidatedMove(move)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(label.take(1))
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Pause / Setup Dialog
    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = {
                showPauseDialog = false
                isPaused = false
            },
            title = { Text("Chess Match Setup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(ChessMode.VS_AI, ChessMode.LOCAL_2P).forEach { m ->
                            FilterChip(selected = mode == m, onClick = { startNewMatch(newMode = m) }, label = { Text(m.label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(ChessMode.PRACTICE, ChessMode.PUZZLES).forEach { m ->
                            FilterChip(selected = mode == m, onClick = { startNewMatch(newMode = m) }, label = { Text(m.label) })
                        }
                    }
                    if (mode == ChessMode.VS_AI) {
                        Text("AI Level", style = MaterialTheme.typography.labelLarge)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            ChessDifficulty.entries.forEach { d ->
                                FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d.label) })
                            }
                        }
                    }
                    Text("Clock Control", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(0 to "No Clock", 3 to "3 min", 5 to "5 min", 10 to "10 min", 15 to "15 min").forEach { (m, lbl) ->
                            FilterChip(selected = clockMinutes == m, onClick = { startNewMatch(newClockMin = m) }, label = { Text(lbl) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPauseDialog = false
                    isPaused = false
                }) { Text("Resume") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = {
                        startNewMatch()
                        showPauseDialog = false
                        isPaused = false
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restart")
                    }
                    TextButton(onClick = {
                        if (mode != ChessMode.PUZZLES) {
                            onSaveSession(
                                mode.label,
                                difficulty.label,
                                "Move ${position.fullMoveNumber} • ${if (position.sideToMove == ChessColor.WHITE) "White" else "Black"} to play",
                                position.toFen()
                            )
                        }
                        onBack()
                    }) { Text("Save & Exit") }
                }
            }
        )
    }

    // Rules Dialog
    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = { Text("Chess Rules & Engine") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Standard FIDE Rules", fontWeight = FontWeight.Bold)
                    Text("Full legal move enforcement including King safety, Castling (O-O & O-O-O), En Passant, 4-piece Pawn Promotion, Checkmate, Stalemate, 50-Move rule, Threefold Repetition, and Insufficient Material draws.")
                    Text("Offline Alpha-Beta AI", fontWeight = FontWeight.Bold)
                    Text("All 5 difficulty levels run a local Negamax Alpha-Beta engine with Piece-Square Tables and Quiescence search — 100% offline with zero external dependencies.")
                }
            },
            confirmButton = { Button(onClick = { showRulesDialog = false }) { Text("Close") } }
        )
    }

    // Outcome Dialog
    if (position.outcome != ChessGameOutcome.ONGOING && mode != ChessMode.PUZZLES) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(outcomeLabel(position.outcome), fontWeight = FontWeight.Bold) },
            text = {
                Text("Completed in ${position.history.size} half-moves.\nMatch history & SAN replay have been saved locally.")
            },
            confirmButton = {
                Button(onClick = { startNewMatch() }) { Text("Rematch") }
            },
            dismissButton = {
                OutlinedButton(onClick = onBack) { Text("Exit") }
            }
        )
    }
}

private fun outcomeLabel(outcome: ChessGameOutcome): String = when (outcome) {
    ChessGameOutcome.ONGOING -> "In Progress"
    ChessGameOutcome.CHECKMATE_WHITE_WINS -> "Checkmate — White Wins!"
    ChessGameOutcome.CHECKMATE_BLACK_WINS -> "Checkmate — Black Wins!"
    ChessGameOutcome.STALEMATE -> "Draw by Stalemate"
    ChessGameOutcome.DRAW_FIFTY_MOVE -> "Draw (50-Move Rule)"
    ChessGameOutcome.DRAW_THREEFOLD_REPETITION -> "Draw (Threefold Repetition)"
    ChessGameOutcome.DRAW_INSUFFICIENT_MATERIAL -> "Draw (Insufficient Material)"
    ChessGameOutcome.DRAW_AGREED -> "Draw by Agreement"
    ChessGameOutcome.RESIGNED_WHITE_WINS -> "Black Resigned — White Wins"
    ChessGameOutcome.RESIGNED_BLACK_WINS -> "White Resigned — Black Wins"
    ChessGameOutcome.TIMEOUT_WHITE_WINS -> "Black Flagged — White Wins"
    ChessGameOutcome.TIMEOUT_BLACK_WINS -> "White Flagged — Black Wins"
}

@Composable
private fun ChessPlayerClockCard(
    name: String,
    secondsLeft: Int?,
    isActive: Boolean,
    inCheck: Boolean,
    isWhite: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(
            width = if (isActive) 2.dp else 1.dp,
            color = when {
                inCheck -> Color(0xFFDC2626)
                isActive -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            },
            shape = RoundedCornerShape(14.dp)
        ),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(if (isWhite) Color(0xFFF8FAFC) else Color(0xFF1F2937), RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(4.dp))
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (inCheck) {
                        Text("CHECK!", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (secondsLeft != null) {
                val mins = secondsLeft / 60
                val secs = secondsLeft % 60
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (secondsLeft <= 30) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun DrawScope.drawChessBoard3D(
    cam: ProjectiveCamera3D,
    position: ChessPosition,
    selectedSquare: Int?,
    legalMoves: List<ChessMove>,
    boardFlipped: Boolean,
    material: BoardMaterialPreset,
    prefs: StudioPreferences
) {
    val outer = 0.99f
    val inner = 0.88f
    val boardDepth = 0.06f

    // Board shadow on table
    if (prefs.shadowQuality > 0) {
        drawPath(
            chessQuad(
                cam.project(-outer - 0.04f, -outer + 0.03f, -0.05f),
                cam.project(outer + 0.04f, -outer + 0.03f, -0.05f),
                cam.project(outer + 0.05f, outer + 0.08f, -0.05f),
                cam.project(-outer - 0.05f, outer + 0.08f, -0.05f)
            ),
            Color.Black.copy(alpha = prefs.graphicsQuality.shadowAlpha)
        )
    }

    // Extruded wooden base skirt
    drawPath(
        chessQuad(
            cam.project(-outer, outer, 0f),
            cam.project(outer, outer, 0f),
            cam.project(outer, outer, -boardDepth),
            cam.project(-outer, outer, -boardDepth)
        ),
        Color(material.frameHex)
    )

    // Outer frame bevel
    drawPath(
        chessQuad(
            cam.project(-outer, -outer, 0f),
            cam.project(outer, -outer, 0f),
            cam.project(outer, outer, 0f),
            cam.project(-outer, outer, 0f)
        ),
        Brush.linearGradient(
            listOf(Color(material.frameAccentHex), Color(material.frameHex))
        )
    )

    val lightSq = Color(material.lightHex)
    val darkSq = Color(material.darkHex)
    val cellSize = (2f * inner) / 8f

    val checkedKingSq = if (ChessEngine.isInCheck(position.board, position.sideToMove)) {
        position.board.indexOfFirst { it?.color == position.sideToMove && it.type == PieceType.KING }
    } else -1

    val legalDestSet = legalMoves.map { it.to }.toSet()

    // Draw 64 perspective tiles back-to-front
    for (visR in 0..7) {
        for (visC in 0..7) {
            val sq = if (boardFlipped) (7 - visR) * 8 + (7 - visC) else visR * 8 + visC
            val isLight = ((sq / 8) + (sq % 8)) % 2 == 0
            val x0 = -inner + visC * cellSize
            val y0 = -inner + visR * cellSize
            val x1 = x0 + cellSize
            val y1 = y0 + cellSize

            val baseColor = if (isLight) lightSq else darkSq
            val qPath = chessQuad(
                cam.project(x0, y0),
                cam.project(x1, y0),
                cam.project(x1, y1),
                cam.project(x0, y1)
            )
            drawPath(qPath, baseColor)

            // Last move highlight
            val last = position.lastMove
            if (last != null && (last.from == sq || last.to == sq)) {
                drawPath(qPath, Color(0xFFF59E0B).copy(alpha = 0.34f))
            }
            // Selected square highlight
            if (selectedSquare == sq) {
                drawPath(qPath, Color(0xFF2563EB).copy(alpha = 0.42f))
            }
            // King in Check crimson glow
            if (sq == checkedKingSq) {
                drawPath(qPath, Color(0xFFDC2626).copy(alpha = 0.56f))
            }

            // Legal move dot / capture ring
            if (sq in legalDestSet) {
                val center = cam.project((x0 + x1) * 0.5f, (y0 + y1) * 0.5f, 0.006f)
                val r = cellSize * 0.17f * cam.scaleAt((x0 + x1) * 0.5f, (y0 + y1) * 0.5f)
                if (position.board[sq] != null) {
                    drawCircle(Color(0xFF2563EB).copy(alpha = 0.85f), radius = r * 2.1f, center = center, style = Stroke(width = 4.2f))
                } else {
                    drawCircle(Color(0xFF2563EB).copy(alpha = 0.72f), radius = r, center = center)
                }
            }
        }
    }

    // Draw 3D sculpted pieces back-to-front so nearer rows naturally overlap farther pieces
    val textPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }

    for (visR in 0..7) {
        for (visC in 0..7) {
            val sq = if (boardFlipped) (7 - visR) * 8 + (7 - visC) else visR * 8 + visC
            val piece = position.board[sq] ?: continue
            val cx = -inner + (visC + 0.5f) * cellSize
            val cy = -inner + (visR + 0.5f) * cellSize
            val scale = cam.scaleAt(cx, cy)
            val basePt = cam.project(cx, cy, 0f)
            val liftZ = if (selectedSquare == sq) 0.085f else 0.032f
            val topPt = cam.project(cx, cy, liftZ)
            val baseR = cellSize * 0.36f * scale

            // Directional contact shadow
            if (prefs.shadowQuality > 0) {
                drawCircle(
                    color = Color.Black.copy(alpha = if (prefs.shadowQuality == 2) 0.34f else 0.20f),
                    radius = baseR * 1.05f,
                    center = Offset(basePt.x + baseR * 0.22f, basePt.y + baseR * 0.24f)
                )
            }

            // 3D pedestal base + rim
            val isWhite = piece.color == ChessColor.WHITE
            val bodyColor = when {
                isWhite && prefs.chessPieceStyle == "Royal Gold" -> Color(0xFFFEF3C7)
                isWhite -> Color(0xFFFAF7F0)
                prefs.chessPieceStyle == "Royal Gold" -> Color(0xFF3B2416)
                else -> Color(0xFF23262E)
            }
            val rimColor = if (isWhite) Color(0xFFCBBBA4) else Color(0xFF0E1015)

            drawCircle(color = rimColor, radius = baseR, center = basePt)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = if (isWhite) 0.7f else 0.24f), bodyColor, rimColor),
                    center = Offset(topPt.x - baseR * 0.26f, topPt.y - baseR * 0.26f),
                    radius = baseR * 1.4f
                ),
                radius = baseR * 0.92f,
                center = topPt
            )
            drawCircle(
                color = if (isWhite) Color(0xFF8B7355).copy(alpha = 0.5f) else Color(0xFF94A3B8).copy(alpha = 0.45f),
                radius = baseR * 0.78f,
                center = topPt,
                style = Stroke(width = 1.6f)
            )

            // Crisp Staunton Unicode piece crest centered on top of the 3D pedestal
            val glyph = chessUnicode(piece)
            textPaint.textSize = baseR * 1.52f
            textPaint.color = if (isWhite) android.graphics.Color.rgb(28, 25, 23) else android.graphics.Color.rgb(245, 242, 234)
            drawContext.canvas.nativeCanvas.drawText(
                glyph,
                topPt.x,
                topPt.y + baseR * 0.52f,
                textPaint
            )
        }
    }
}

private fun chessUnicode(piece: ChessPiece): String = when (piece.type) {
    PieceType.KING -> if (piece.color == ChessColor.WHITE) "♔" else "♚"
    PieceType.QUEEN -> if (piece.color == ChessColor.WHITE) "♕" else "♛"
    PieceType.ROOK -> if (piece.color == ChessColor.WHITE) "♖" else "♜"
    PieceType.BISHOP -> if (piece.color == ChessColor.WHITE) "♗" else "♝"
    PieceType.KNIGHT -> if (piece.color == ChessColor.WHITE) "♘" else "♞"
    PieceType.PAWN -> if (piece.color == ChessColor.WHITE) "♙" else "♟"
}

private fun chessQuad(a: Offset, b: Offset, c: Offset, d: Offset): Path = Path().apply {
    moveTo(a.x, a.y)
    lineTo(b.x, b.y)
    lineTo(c.x, c.y)
    lineTo(d.x, d.y)
    close()
}

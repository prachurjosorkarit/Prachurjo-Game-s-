package com.example.games.sixteenguti.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.HelpOutline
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.games.sixteenguti.engine.GutiMove
import com.example.games.sixteenguti.engine.GutiPlayer
import com.example.games.sixteenguti.engine.SixteenGutiAi
import com.example.games.sixteenguti.engine.SixteenGutiBoardGraph
import com.example.games.sixteenguti.engine.SixteenGutiDifficulty
import com.example.games.sixteenguti.engine.SixteenGutiEngine
import com.example.games.sixteenguti.engine.SixteenGutiMode
import com.example.games.sixteenguti.engine.SixteenGutiOutcome
import com.example.games.sixteenguti.engine.SixteenGutiRuleVariant
import com.example.games.sixteenguti.engine.SixteenGutiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.hypot

@Composable
fun SixteenGutiScreen(
    initialMode: SixteenGutiMode = SixteenGutiMode.VS_AI,
    initialPayload: String? = null,
    prefs: StudioPreferences,
    soundEngine: SoundEngine,
    playerName: String,
    onMatchFinished: (mode: String, result: String, scoreSummary: String, moves: Int, durationSec: Int, replay: String) -> Unit,
    onMultiJumpAchieved: () -> Unit,
    onSaveSession: (mode: String, difficulty: String, summary: String, payload: String) -> Unit,
    onBack: () -> Unit
) {
    val defaultVariant = if (prefs.sixteenGutiMandatoryCapture) {
        SixteenGutiRuleVariant.TOURNAMENT_MANDATORY_CAPTURE
    } else {
        SixteenGutiRuleVariant.STANDARD_OPTIONAL_CAPTURE
    }
    var mode by remember { mutableStateOf(initialMode) }
    var difficulty by remember { mutableStateOf(SixteenGutiDifficulty.NORMAL) }
    var gameState by remember {
        mutableStateOf(
            initialPayload?.let { SixteenGutiEngine.deserializeState(it) }
                ?: SixteenGutiEngine.initialState(defaultVariant)
        )
    }
    var undoStack by remember { mutableStateOf<List<SixteenGutiState>>(emptyList()) }
    var selectedNode by remember { mutableStateOf<Int?>(null) }
    var isPaused by remember { mutableStateOf(false) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showCameraControls by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var resultRecorded by remember { mutableStateOf(false) }
    var multiJumpNotified by remember { mutableStateOf(false) }

    var cameraState by remember {
        mutableStateOf(
            Camera3DState(
                mode = if (prefs.defaultCamera3D) CameraViewMode.ANGLED_3D else CameraViewMode.TOP_2D,
                pitchDegrees = 22f
            )
        )
    }
    val material = remember(prefs.boardMaterialId) { resolveBoardMaterial(prefs.boardMaterialId) }

    val activeSelected = gameState.chainPieceNode ?: selectedNode
    val legalMovesForSelected = remember(gameState, activeSelected) {
        activeSelected?.let { SixteenGutiEngine.legalMovesFrom(gameState, it) } ?: emptyList()
    }

    fun startNewMatch(
        newMode: SixteenGutiMode = mode,
        newDiff: SixteenGutiDifficulty = difficulty,
        newVariant: SixteenGutiRuleVariant = gameState.ruleVariant
    ) {
        mode = newMode
        difficulty = newDiff
        gameState = SixteenGutiEngine.initialState(newVariant)
        undoStack = emptyList()
        selectedNode = null
        elapsedSeconds = 0
        resultRecorded = false
        multiJumpNotified = false
    }

    fun executeMove(move: GutiMove) {
        undoStack = undoStack + gameState
        val next = SixteenGutiEngine.applyMove(gameState, move)
        gameState = next
        selectedNode = next.chainPieceNode

        if (move.isCapture) {
            if (next.chainCount >= 2) {
                soundEngine.play("guti_chain_2")
                if (!multiJumpNotified) {
                    multiJumpNotified = true
                    onMultiJumpAchieved()
                }
            } else {
                soundEngine.play("guti_capture")
            }
            soundEngine.haptic(26L, 145)
        } else {
            soundEngine.play("guti_move")
            soundEngine.haptic(14L, 80)
        }

        if (next.outcome == SixteenGutiOutcome.PLAYER_ONE_WINS) {
            soundEngine.play("guti_win")
        } else if (next.outcome == SixteenGutiOutcome.PLAYER_TWO_WINS) {
            soundEngine.play(if (mode == SixteenGutiMode.VS_AI) "guti_defeat" else "guti_win")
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

    // Match timer
    LaunchedEffect(isPaused, gameState.outcome) {
        while (!isPaused && gameState.outcome == SixteenGutiOutcome.ONGOING) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    // AI Turn Execution (handles multi-jump chains seamlessly step-by-step so player sees each jump!)
    LaunchedEffect(gameState, mode, difficulty, isPaused) {
        if (mode == SixteenGutiMode.VS_AI &&
            gameState.currentPlayer == GutiPlayer.PLAYER_TWO &&
            gameState.outcome == SixteenGutiOutcome.ONGOING &&
            !isPaused
        ) {
            delay(480L)
            val aiMove = withContext(Dispatchers.Default) {
                SixteenGutiAi.chooseMove(gameState, difficulty)
            }
            if (aiMove != null) {
                executeMove(aiMove)
            }
        }
    }

    // Record finished match
    LaunchedEffect(gameState.outcome) {
        if (gameState.outcome != SixteenGutiOutcome.ONGOING && !resultRecorded) {
            resultRecorded = true
            val result = when (gameState.outcome) {
                SixteenGutiOutcome.PLAYER_ONE_WINS -> if (mode == SixteenGutiMode.VS_AI) "WIN" else "LOCAL_P1"
                SixteenGutiOutcome.PLAYER_TWO_WINS -> if (mode == SixteenGutiMode.VS_AI) "LOSS" else "LOCAL_P2"
                else -> "DRAW"
            }
            onMatchFinished(
                mode.label,
                result,
                "Captured: P1 ${gameState.playerOneCaptured} – ${gameState.playerTwoCaptured} P2",
                gameState.moveHistory.size,
                elapsedSeconds,
                gameState.moveHistory.joinToString(" ")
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
            // Top Bar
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
                            modifier = Modifier.testTag("guti_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "16 Guti Menu")
                        }
                        Column {
                            Text("16 Guti (Sholo Guti)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${mode.label}${if (mode == SixteenGutiMode.VS_AI) " • ${difficulty.label}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row {
                        IconButton(onClick = { showCameraControls = !showCameraControls }, modifier = Modifier.testTag("guti_cam_btn")) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Camera")
                        }
                        IconButton(onClick = { showRulesDialog = true }, modifier = Modifier.testTag("guti_rules_btn")) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "16 Guti rules")
                        }
                        IconButton(onClick = {
                            isPaused = true
                            showPauseDialog = true
                        }, modifier = Modifier.testTag("guti_pause_btn")) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Pause")
                        }
                    }
                }
            }

            // Scoreboard Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GutiScoreCard(
                    title = if (mode == SixteenGutiMode.VS_AI) playerName else "Player 1",
                    remaining = gameState.playerOneCount,
                    captured = gameState.playerOneCaptured,
                    isActive = gameState.currentPlayer == GutiPlayer.PLAYER_ONE && gameState.outcome == SixteenGutiOutcome.ONGOING,
                    beadColor = Color(0xFFF6EFE0),
                    modifier = Modifier.weight(1f)
                )
                GutiScoreCard(
                    title = if (mode == SixteenGutiMode.VS_AI) "AI (${difficulty.label})" else "Player 2",
                    remaining = gameState.playerTwoCount,
                    captured = gameState.playerTwoCaptured,
                    isActive = gameState.currentPlayer == GutiPlayer.PLAYER_TWO && gameState.outcome == SixteenGutiOutcome.ONGOING,
                    beadColor = Color(0xFF282524),
                    modifier = Modifier.weight(1f)
                )
            }

            if (showCameraControls) {
                CameraControlStrip(cameraState = cameraState, onChange = { cameraState = it })
            }

            // Active Multi-Jump Chain Banner
            if (gameState.chainPieceNode != null && !(mode == SixteenGutiMode.VS_AI && gameState.currentPlayer == GutiPlayer.PLAYER_TWO)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Multi-Jump Combo! Tap another target to keep capturing.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (gameState.ruleVariant == SixteenGutiRuleVariant.STANDARD_OPTIONAL_CAPTURE) {
                            TextButton(
                                onClick = {
                                    gameState = SixteenGutiEngine.endCaptureChain(gameState)
                                    selectedNode = null
                                    soundEngine.play("guti_turn")
                                },
                                modifier = Modifier.testTag("guti_end_chain_btn")
                            ) {
                                Icon(Icons.Rounded.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("End Turn")
                            }
                        }
                    }
                }
            }

            // Interactive 37-Point 3D / 2D Sholo Guti Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(gameState, activeSelected, cameraState, mode) {
                        detectTapGestures { tapOffset ->
                            if (gameState.outcome != SixteenGutiOutcome.ONGOING) return@detectTapGestures
                            if (mode == SixteenGutiMode.VS_AI && gameState.currentPlayer == GutiPlayer.PLAYER_TWO) return@detectTapGestures

                            val cam = ProjectiveCamera3D(
                                canvasWidth = size.width.toFloat(),
                                canvasHeight = size.height.toFloat(),
                                cameraState = cameraState,
                                boardFillRatio = 0.88f
                            )
                            val b = cam.unprojectToBoard(tapOffset)
                            // Find closest of the 37 intersections
                            val closest = SixteenGutiBoardGraph.nodes.minByOrNull { node ->
                                val (nx, ny) = nodeToBoardXY(node.gridX, node.gridY)
                                hypot(b.x - nx, b.y - ny)
                            } ?: return@detectTapGestures
                            val (cx, cy) = nodeToBoardXY(closest.gridX, closest.gridY)
                            if (hypot(b.x - cx, b.y - cy) > 0.22f) return@detectTapGestures

                            val chosenMove = legalMovesForSelected.firstOrNull { it.to == closest.id }
                            if (chosenMove != null) {
                                executeMove(chosenMove)
                            } else if (gameState.chainPieceNode == null) {
                                if (gameState.board[closest.id] == gameState.currentPlayer) {
                                    selectedNode = closest.id
                                    soundEngine.play("guti_select")
                                } else {
                                    selectedNode = null
                                }
                            }
                        }
                    }
                    .testTag("guti_board_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cam = ProjectiveCamera3D(
                        canvasWidth = size.width,
                        canvasHeight = size.height,
                        cameraState = cameraState,
                        boardFillRatio = 0.88f
                    )
                    drawSixteenGutiBoard3D(
                        cam = cam,
                        state = gameState,
                        selectedNode = activeSelected,
                        legalMoves = legalMovesForSelected,
                        material = material,
                        prefs = prefs
                    )
                }
            }

            // Move History + Undo Footer
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (gameState.moveHistory.isEmpty()) {
                            Text(
                                text = "${gameState.ruleVariant.label} • Tap your bead to move or capture",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            gameState.moveHistory.takeLast(14).forEachIndexed { idx, moveStr ->
                                Text(
                                    text = moveStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (idx == gameState.moveHistory.takeLast(14).lastIndex) FontWeight.Bold else FontWeight.Normal,
                                    color = if (moveStr.contains("×")) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                val stepsBack = if (mode == SixteenGutiMode.VS_AI && undoStack.size >= 2 && gameState.currentPlayer == GutiPlayer.PLAYER_ONE) 2 else 1
                                val idx = (undoStack.size - stepsBack).coerceAtLeast(0)
                                gameState = undoStack[idx]
                                undoStack = undoStack.take(idx)
                                selectedNode = null
                                soundEngine.play("guti_undo")
                            }
                        },
                        enabled = undoStack.isNotEmpty(),
                        modifier = Modifier.testTag("guti_undo_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo move", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Undo")
                    }
                }
            }
        }
    }

    // Pause & Rule Variant Dialog
    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = {
                showPauseDialog = false
                isPaused = false
            },
            title = { Text("16 Guti Match Setup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SixteenGutiMode.entries.forEach { m ->
                            FilterChip(selected = mode == m, onClick = { startNewMatch(newMode = m) }, label = { Text(m.label) })
                        }
                    }
                    if (mode == SixteenGutiMode.VS_AI) {
                        Text("AI Difficulty", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SixteenGutiDifficulty.entries.forEach { d ->
                                FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d.label) })
                            }
                        }
                    }
                    Text("Rules Variant", style = MaterialTheme.typography.labelLarge)
                    SixteenGutiRuleVariant.entries.forEach { v ->
                        FilterChip(
                            selected = gameState.ruleVariant == v,
                            onClick = { startNewMatch(newVariant = v) },
                            label = { Text(v.label) }
                        )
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
                        onSaveSession(
                            mode.label,
                            difficulty.label,
                            "P1:${gameState.playerOneCount} vs P2:${gameState.playerTwoCount} beads",
                            SixteenGutiEngine.serializeState(gameState)
                        )
                        onBack()
                    }) { Text("Save & Exit") }
                }
            }
        )
    }

    // Documented Rules & Variants Dialog
    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = { Text("16 Guti (Sholo Guti) Rules") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Board & Setup", fontWeight = FontWeight.Bold)
                    Text("Played on the traditional 37-intersection South Asian board (5×5 central diamond grid + two 6-point triangular crowns). Each player starts with 16 beads; the middle row of 5 intersections begins empty.")
                    Text("Movement & Captures", fontWeight = FontWeight.Bold)
                    Text("Move a bead 1 step along any drawn line to an empty adjacent point. Capture an adjacent opponent bead by jumping over it along a straight board line onto the empty point immediately behind it. Multi-jump chain captures in one turn are supported!")
                    Text("Documented Variants", fontWeight = FontWeight.Bold)
                    Text("• Standard Sholo Guti (Default): Captures and follow-up multi-jumps are optional.\n• Tournament Variant: Captures and multi-jump chains are mandatory whenever legal.")
                    Text("Win Condition", fontWeight = FontWeight.Bold)
                    Text("Capture all 16 opponent beads or leave the opponent with no legal moves. 50 consecutive non-capture moves result in a draw.")
                }
            },
            confirmButton = { Button(onClick = { showRulesDialog = false }) { Text("Close") } }
        )
    }

    // Victory / Outcome Dialog
    if (gameState.outcome != SixteenGutiOutcome.ONGOING) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    when (gameState.outcome) {
                        SixteenGutiOutcome.PLAYER_ONE_WINS -> "Player 1 Wins!"
                        SixteenGutiOutcome.PLAYER_TWO_WINS -> if (mode == SixteenGutiMode.VS_AI) "AI Wins!" else "Player 2 Wins!"
                        else -> "Match Drawn"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Beads Captured: P1 ${gameState.playerOneCaptured} – ${gameState.playerTwoCaptured} P2\nMoves Played: ${gameState.moveHistory.size}")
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

private fun nodeToBoardXY(gridX: Int, gridY: Int): Pair<Float, Float> {
    val bx = ((gridX - 2f) / 2f) * 0.68f
    val by = ((gridY - 4f) / 4f) * 0.88f
    return bx to by
}

@Composable
private fun GutiScoreCard(
    title: String,
    remaining: Int,
    captured: Int,
    isActive: Boolean,
    beadColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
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
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(beadColor)
                        .border(1.5.dp, Color(0xFF94A3B8), CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("$remaining left • $captured captured", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                text = "$remaining",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun DrawScope.drawSixteenGutiBoard3D(
    cam: ProjectiveCamera3D,
    state: SixteenGutiState,
    selectedNode: Int?,
    legalMoves: List<GutiMove>,
    material: BoardMaterialPreset,
    prefs: StudioPreferences
) {
    val boardW = 0.84f
    val boardH = 1.00f
    val depth = 0.055f

    // Board shadow
    if (prefs.shadowQuality > 0) {
        drawPath(
            gutiQuad(
                cam.project(-boardW - 0.04f, -boardH + 0.03f, -0.05f),
                cam.project(boardW + 0.04f, -boardH + 0.03f, -0.05f),
                cam.project(boardW + 0.05f, boardH + 0.07f, -0.05f),
                cam.project(-boardW - 0.05f, boardH + 0.07f, -0.05f)
            ),
            Color.Black.copy(alpha = prefs.graphicsQuality.shadowAlpha)
        )
    }

    // 3D wooden slab skirt
    drawPath(
        gutiQuad(
            cam.project(-boardW, boardH, 0f),
            cam.project(boardW, boardH, 0f),
            cam.project(boardW, boardH, -depth),
            cam.project(-boardW, boardH, -depth)
        ),
        Color(material.frameHex)
    )

    // Outer frame
    drawPath(
        gutiQuad(
            cam.project(-boardW, -boardH, 0f),
            cam.project(boardW, -boardH, 0f),
            cam.project(boardW, boardH, 0f),
            cam.project(-boardW, boardH, 0f)
        ),
        Color(material.frameAccentHex)
    )

    // Inner carved playing deck
    val inW = 0.77f
    val inH = 0.94f
    drawPath(
        gutiQuad(
            cam.project(-inW, -inH, 0.005f),
            cam.project(inW, -inH, 0.005f),
            cam.project(inW, inH, 0.005f),
            cam.project(-inW, inH, 0.005f)
        ),
        Brush.radialGradient(
            colors = listOf(Color(material.surfaceHex), Color(material.lightHex)),
            center = cam.project(0f, 0f),
            radius = cam.scaleAt(0f, 0f) * 1.4f
        )
    )

    // Carved board lines for all edges of the 37-point graph
    val lineColor = Color(material.frameHex).copy(alpha = 0.85f)
    for ((a, b) in SixteenGutiBoardGraph.edges) {
        val na = SixteenGutiBoardGraph.nodes[a]
        val nb = SixteenGutiBoardGraph.nodes[b]
        val (ax, ay) = nodeToBoardXY(na.gridX, na.gridY)
        val (bx, by) = nodeToBoardXY(nb.gridX, nb.gridY)
        drawLine(
            color = lineColor,
            start = cam.project(ax, ay, 0.008f),
            end = cam.project(bx, by, 0.008f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
    }

    val legalByDest = legalMoves.associateBy { it.to }
    val capturedPreview = legalMoves.mapNotNull { it.capturedNode }.toSet()

    // Draw carved intersection sockets + last-move markers + legal target indicators
    for (node in SixteenGutiBoardGraph.nodes) {
        val (nx, ny) = nodeToBoardXY(node.gridX, node.gridY)
        val pt = cam.project(nx, ny, 0.008f)
        val s = cam.scaleAt(nx, ny)
        drawCircle(color = lineColor.copy(alpha = 0.55f), radius = 0.022f * s, center = pt)

        val lm = state.lastMove
        if (lm != null && (lm.from == node.id || lm.to == node.id)) {
            drawCircle(color = Color(0xFFF59E0B).copy(alpha = 0.45f), radius = 0.068f * s, center = pt)
        }

        val legalMove = legalByDest[node.id]
        if (legalMove != null) {
            val indicatorColor = if (legalMove.isCapture) Color(0xFFDC2626) else Color(0xFF2563EB)
            drawCircle(color = indicatorColor.copy(alpha = 0.25f), radius = 0.072f * s, center = pt)
            drawCircle(color = indicatorColor, radius = 0.036f * s, center = pt)
        }
    }

    // Draw 3D domed beads sorted back-to-front by gridY
    val sortedNodes = SixteenGutiBoardGraph.nodes.sortedBy { it.gridY }
    for (node in sortedNodes) {
        val owner = state.board[node.id] ?: continue
        val (nx, ny) = nodeToBoardXY(node.gridX, node.gridY)
        val scale = cam.scaleAt(nx, ny)
        val rPx = 0.062f * scale
        val basePt = cam.project(nx, ny, 0.008f)
        val isSel = selectedNode == node.id
        val topPt = cam.project(nx, ny, if (isSel) 0.075f else 0.035f)

        // Contact shadow
        if (prefs.shadowQuality > 0) {
            drawCircle(
                color = Color.Black.copy(alpha = if (prefs.shadowQuality == 2) 0.34f else 0.18f),
                radius = rPx * 1.06f,
                center = Offset(basePt.x + rPx * 0.2f, basePt.y + rPx * 0.24f)
            )
        }

        val (mainCol, rimCol) = when {
            owner == GutiPlayer.PLAYER_ONE && prefs.sixteenGutiPieceStyle == "Jade & Ruby" ->
                Color(0xFF10B981) to Color(0xFF065F46)
            owner == GutiPlayer.PLAYER_TWO && prefs.sixteenGutiPieceStyle == "Jade & Ruby" ->
                Color(0xFFE11D48) to Color(0xFF881337)
            owner == GutiPlayer.PLAYER_ONE && prefs.sixteenGutiPieceStyle == "Royal Blue & Amber" ->
                Color(0xFF3B82F6) to Color(0xFF1D4ED8)
            owner == GutiPlayer.PLAYER_TWO && prefs.sixteenGutiPieceStyle == "Royal Blue & Amber" ->
                Color(0xFFF59E0B) to Color(0xFFB45309)
            owner == GutiPlayer.PLAYER_ONE -> Color(0xFFF7F0E2) to Color(0xFFC2B299)
            else -> Color(0xFF2B2623) to Color(0xFF120F0E)
        }

        drawCircle(color = rimCol, radius = rPx, center = basePt)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.65f), mainCol, rimCol),
                center = Offset(topPt.x - rPx * 0.30f, topPt.y - rPx * 0.30f),
                radius = rPx * 1.35f
            ),
            radius = rPx * 0.94f,
            center = topPt
        )

        if (isSel) {
            drawCircle(color = Color(0xFF2563EB), radius = rPx * 1.12f, center = topPt, style = Stroke(width = 3.2f))
        } else if (node.id in capturedPreview) {
            drawCircle(color = Color(0xFFDC2626), radius = rPx * 1.12f, center = topPt, style = Stroke(width = 3.0f))
        }
    }
}

private fun gutiQuad(a: Offset, b: Offset, c: Offset, d: Offset): Path = Path().apply {
    moveTo(a.x, a.y)
    lineTo(b.x, b.y)
    lineTo(c.x, c.y)
    lineTo(d.x, d.y)
    close()
}

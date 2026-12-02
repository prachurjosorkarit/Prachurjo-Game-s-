package com.example.games.carrom.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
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
import com.example.games.carrom.engine.BASELINE_HALF_LEN
import com.example.games.carrom.engine.BASELINE_OFFSET
import com.example.games.carrom.engine.BOARD_PLAY_LIMIT
import com.example.games.carrom.engine.CarromAi
import com.example.games.carrom.engine.CarromDifficulty
import com.example.games.carrom.engine.CarromDisc
import com.example.games.carrom.engine.CarromGameState
import com.example.games.carrom.engine.CarromMode
import com.example.games.carrom.engine.CarromPhysicsEngine
import com.example.games.carrom.engine.CarromPieceType
import com.example.games.carrom.engine.CarromSoundEvent
import com.example.games.carrom.engine.MAX_SHOT_SPEED
import com.example.games.carrom.engine.POCKET_COORD
import com.example.games.carrom.engine.POCKET_RADIUS
import com.example.games.carrom.engine.QueenStatus
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun CarromScreen(
    initialMode: CarromMode = CarromMode.VS_AI,
    prefs: StudioPreferences,
    soundEngine: SoundEngine,
    playerName: String,
    onMatchFinished: (mode: String, winner: String, scoreSummary: String, shots: Int, durationSec: Int, replay: String) -> Unit,
    onQueenCovered: () -> Unit,
    onSaveSession: (mode: String, difficulty: String, summary: String, payload: String) -> Unit,
    onBack: () -> Unit
) {
    var gameState by remember { mutableStateOf(CarromGameState(mode = initialMode)) }
    var cameraState by remember {
        mutableStateOf(
            Camera3DState(
                mode = if (prefs.defaultCamera3D) CameraViewMode.ANGLED_3D else CameraViewMode.TOP_2D,
                pitchDegrees = 26f
            )
        )
    }
    var showCameraControls by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var resultRecorded by remember { mutableStateOf(false) }

    // Drag-to-aim & fine-aim state
    var isAiming by remember { mutableStateOf(false) }
    var aimVx by remember { mutableFloatStateOf(0f) }
    var aimVy by remember { mutableFloatStateOf(0f) }
    var aimPowerFraction by remember { mutableFloatStateOf(0f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val material = remember(prefs.boardMaterialId) { resolveBoardMaterial(prefs.boardMaterialId) }

    BackHandler {
        if (!showPauseDialog) {
            isPaused = true
            showPauseDialog = true
        } else {
            onBack()
        }
    }

    // Match timer
    LaunchedEffect(isPaused, gameState.winnerTeam) {
        while (!isPaused && gameState.winnerTeam == null) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    // Play procedural sound & haptics on simulation events
    LaunchedEffect(gameState.lastSoundEvents, gameState.shotCount, gameState.queenJustCovered) {
        if (gameState.queenJustCovered) {
            onQueenCovered()
        }
        gameState.lastSoundEvents.forEach { ev ->
            when (ev) {
                CarromSoundEvent.STRIKER_SHOT -> {
                    soundEngine.play("carrom_striker_med")
                    soundEngine.haptic(20L, 120)
                }
                CarromSoundEvent.COIN_HIT -> soundEngine.play("carrom_coin_clack_1")
                CarromSoundEvent.RAIL_HIT -> soundEngine.play("carrom_rail_soft")
                CarromSoundEvent.POCKET_COIN -> {
                    soundEngine.play("carrom_pocket_white")
                    soundEngine.haptic(24L, 140)
                }
                CarromSoundEvent.POCKET_QUEEN -> {
                    soundEngine.play("carrom_pocket_queen")
                    soundEngine.haptic(35L, 180)
                }
                CarromSoundEvent.QUEEN_COVERED -> soundEngine.play("carrom_queen_cover")
                CarromSoundEvent.QUEEN_RETURNED -> soundEngine.play("carrom_queen_return")
                CarromSoundEvent.FOUL -> {
                    soundEngine.play("carrom_foul")
                    soundEngine.haptic(40L, 190)
                }
                CarromSoundEvent.TURN_SWITCH -> soundEngine.play("carrom_turn")
                CarromSoundEvent.WIN -> soundEngine.play("carrom_win")
            }
        }
    }

    // Deterministic physics simulation loop
    LaunchedEffect(gameState.isSimulating, isPaused) {
        if (!gameState.isSimulating || isPaused) return@LaunchedEffect
        var lastFrameNs = 0L
        while (gameState.isSimulating && !isPaused) {
            withFrameNanos { frameNs ->
                val dt = if (lastFrameNs == 0L) 1f / 60f else ((frameNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.004f, 0.028f)
                lastFrameNs = frameNs
                gameState = CarromPhysicsEngine.stepSimulation(gameState, dt)
            }
        }
    }

    // AI turn execution obeying the exact same rules & physics
    LaunchedEffect(gameState.isAiTurn, gameState.isSimulating, isPaused) {
        if (gameState.isAiTurn && !gameState.isSimulating && !isPaused) {
            delay(650L)
            val planned = CarromAi.planBestShot(gameState)
            gameState = CarromPhysicsEngine.positionStriker(gameState, planned.baselineT)
            delay(320L)
            gameState = CarromPhysicsEngine.shoot(gameState, planned.vx, planned.vy)
        }
    }

    // Record match result once upon completion
    LaunchedEffect(gameState.winnerTeam) {
        val winner = gameState.winnerTeam
        if (winner != null && !resultRecorded) {
            resultRecorded = true
            val resultCode = when {
                gameState.mode == CarromMode.VS_AI -> if (winner == "WHITE") "WIN" else "LOSS"
                winner == "WHITE" -> "LOCAL_P1"
                else -> "LOCAL_P2"
            }
            val replay = gameState.shotHistory.joinToString("\n") { it.description }
            onMatchFinished(
                gameState.mode.label,
                resultCode,
                "White ${gameState.whiteScore} – ${gameState.blackScore} Black",
                gameState.shotCount,
                elapsedSeconds,
                replay
            )
        }
    }

    val strikerValid = remember(gameState.discs) {
        val s = gameState.striker
        CarromPhysicsEngine.isStrikerPlacementValid(gameState.discs, s.x, s.y)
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
            // Top HUD bar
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
                            modifier = Modifier.testTag("carrom_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Pause or exit Carrom")
                        }
                        Column {
                            Text(
                                text = "Carrom 3D",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${gameState.mode.label}${if (gameState.mode == CarromMode.VS_AI) " • ${gameState.difficulty.label}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showCameraControls = !showCameraControls },
                            modifier = Modifier.testTag("carrom_camera_toggle")
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Camera controls")
                        }
                        IconButton(
                            onClick = { showRulesDialog = true },
                            modifier = Modifier.testTag("carrom_rules_btn")
                        ) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "Carrom rules")
                        }
                        IconButton(
                            onClick = {
                                isPaused = true
                                showPauseDialog = true
                            },
                            modifier = Modifier.testTag("carrom_pause_btn")
                        ) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Pause game")
                        }
                    }
                }
            }

            // Scoreboard strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CarromTeamScorePill(
                    title = if (gameState.mode == CarromMode.VS_AI) playerName else "White Team",
                    pocketed = gameState.whitePocketedCount,
                    score = gameState.whiteScore,
                    isActive = gameState.activeTeamColor == CarromPieceType.WHITE && gameState.winnerTeam == null,
                    discColor = Color(0xFFF8F4EA),
                    hasQueen = gameState.queenStatus == QueenStatus.COVERED_WHITE,
                    modifier = Modifier.weight(1f)
                )
                CarromTeamScorePill(
                    title = if (gameState.mode == CarromMode.VS_AI) "AI (${gameState.difficulty.label})" else "Black Team",
                    pocketed = gameState.blackPocketedCount,
                    score = gameState.blackScore,
                    isActive = gameState.activeTeamColor == CarromPieceType.BLACK && gameState.winnerTeam == null,
                    discColor = Color(0xFF2B2B30),
                    hasQueen = gameState.queenStatus == QueenStatus.COVERED_BLACK,
                    modifier = Modifier.weight(1f)
                )
            }

            // Live turn/rule status banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = gameState.statusBanner,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (gameState.queenStatus == QueenStatus.PENDING_COVER_WHITE ||
                        gameState.queenStatus == QueenStatus.PENDING_COVER_BLACK
                    ) {
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFDC2626)) {
                            Text(
                                text = "COVER QUEEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (showCameraControls) {
                CameraControlStrip(
                    cameraState = cameraState,
                    onChange = { cameraState = it }
                )
            }

            // Main 3D Carrom Board + Vertical Power Meter (matching screenshot composition!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(gameState.currentPlayer, gameState.isSimulating, gameState.isAiTurn, cameraState) {
                                detectDragGestures(
                                    onDragStart = { startOffset ->
                                        if (gameState.isSimulating || gameState.isAiTurn || gameState.winnerTeam != null) return@detectDragGestures
                                        isAiming = true
                                        val cam = ProjectiveCamera3D(
                                            canvasWidth = size.width.toFloat(),
                                            canvasHeight = size.height.toFloat(),
                                            cameraState = cameraState,
                                            boardFillRatio = 0.88f
                                        )
                                        val boardPt = cam.unprojectToBoard(startOffset)
                                        val s = gameState.striker
                                        val pullX = s.x - boardPt.x
                                        val pullY = s.y - boardPt.y
                                        val pullLen = hypot(pullX, pullY).coerceAtMost(0.68f)
                                        aimPowerFraction = (pullLen / 0.68f).coerceIn(0f, 1f)
                                        if (pullLen > 0.03f) {
                                            val speed = aimPowerFraction * MAX_SHOT_SPEED
                                            aimVx = (pullX / pullLen) * speed
                                            aimVy = (pullY / pullLen) * speed
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        if (!isAiming) return@detectDragGestures
                                        change.consume()
                                        val cam = ProjectiveCamera3D(
                                            canvasWidth = size.width.toFloat(),
                                            canvasHeight = size.height.toFloat(),
                                            cameraState = cameraState,
                                            boardFillRatio = 0.88f
                                        )
                                        val boardPt = cam.unprojectToBoard(change.position)
                                        val s = gameState.striker
                                        val pullX = s.x - boardPt.x
                                        val pullY = s.y - boardPt.y
                                        val pullLen = hypot(pullX, pullY)
                                        aimPowerFraction = (pullLen / 0.68f).coerceIn(0f, 1f)
                                        if (pullLen > 0.03f) {
                                            val speed = aimPowerFraction * MAX_SHOT_SPEED
                                            aimVx = (pullX / pullLen) * speed
                                            aimVy = (pullY / pullLen) * speed
                                        } else {
                                            aimVx = 0f
                                            aimVy = 0f
                                        }
                                    },
                                    onDragEnd = {
                                        if (isAiming && aimPowerFraction > 0.08f) {
                                            gameState = CarromPhysicsEngine.shoot(gameState, aimVx, aimVy)
                                        }
                                        isAiming = false
                                        aimVx = 0f
                                        aimVy = 0f
                                        aimPowerFraction = 0f
                                    },
                                    onDragCancel = {
                                        isAiming = false
                                        aimVx = 0f
                                        aimVy = 0f
                                        aimPowerFraction = 0f
                                    }
                                )
                            }
                            .testTag("carrom_board_canvas")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cam = ProjectiveCamera3D(
                                canvasWidth = size.width,
                                canvasHeight = size.height,
                                cameraState = cameraState,
                                boardFillRatio = 0.88f
                            )
                            drawCarromBoard3D(
                                cam = cam,
                                state = gameState,
                                material = material,
                                prefs = prefs,
                                isAiming = isAiming,
                                aimVx = aimVx,
                                aimVy = aimVy,
                                strikerValid = strikerValid
                            )
                        }
                    }

                    // Right-side tactile Power Meter bar (inspired by attached reference screenshot!)
                    CarromPowerMeterBar(
                        powerFraction = aimPowerFraction,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .width(26.dp)
                            .fillMaxHeight(0.62f)
                    )
                }
            }

            // Bottom Striker Placement Slider + Fine Aim Control Deck
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (strikerValid) "Slide Striker • Pull Back on Board to Shoot" else "Overlap! Slide striker to clear space",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (strikerValid) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFDC2626)
                        )
                        Text(
                            text = "Shots: ${gameState.shotCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                gameState = CarromPhysicsEngine.positionStriker(
                                    gameState,
                                    gameState.strikerPosNormalized - 0.08f
                                )
                                soundEngine.play("carrom_aim_tick")
                            },
                            enabled = !gameState.isSimulating && !gameState.isAiTurn && gameState.winnerTeam == null,
                            modifier = Modifier.height(36.dp).testTag("carrom_nudge_left")
                        ) {
                            Text("◀", style = MaterialTheme.typography.labelMedium)
                        }
                        Slider(
                            value = gameState.strikerPosNormalized,
                            onValueChange = { t ->
                                if (!gameState.isSimulating && !gameState.isAiTurn) {
                                    gameState = CarromPhysicsEngine.positionStriker(gameState, t)
                                }
                            },
                            valueRange = -1f..1f,
                            enabled = !gameState.isSimulating && !gameState.isAiTurn && gameState.winnerTeam == null,
                            modifier = Modifier.weight(1f).testTag("carrom_striker_slider")
                        )
                        OutlinedButton(
                            onClick = {
                                gameState = CarromPhysicsEngine.positionStriker(
                                    gameState,
                                    gameState.strikerPosNormalized + 0.08f
                                )
                                soundEngine.play("carrom_aim_tick")
                            },
                            enabled = !gameState.isSimulating && !gameState.isAiTurn && gameState.winnerTeam == null,
                            modifier = Modifier.height(36.dp).testTag("carrom_nudge_right")
                        ) {
                            Text("▶", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    // Pause / Mode / Difficulty Dialog
    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = {
                showPauseDialog = false
                isPaused = false
            },
            title = { Text("Carrom Match Menu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Game Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(CarromMode.VS_AI, CarromMode.LOCAL_2P).forEach { m ->
                            FilterChip(
                                selected = gameState.mode == m,
                                onClick = {
                                    gameState = CarromGameState(mode = m, difficulty = gameState.difficulty)
                                    elapsedSeconds = 0
                                    resultRecorded = false
                                },
                                label = { Text(m.label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(CarromMode.LOCAL_4P, CarromMode.PRACTICE).forEach { m ->
                            FilterChip(
                                selected = gameState.mode == m,
                                onClick = {
                                    gameState = CarromGameState(mode = m, difficulty = gameState.difficulty)
                                    elapsedSeconds = 0
                                    resultRecorded = false
                                },
                                label = { Text(m.label) }
                            )
                        }
                    }
                    if (gameState.mode == CarromMode.VS_AI) {
                        Text("AI Difficulty", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CarromDifficulty.entries.forEach { d ->
                                FilterChip(
                                    selected = gameState.difficulty == d,
                                    onClick = { gameState = gameState.copy(difficulty = d) },
                                    label = { Text(d.label) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPauseDialog = false
                    isPaused = false
                }) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Resume")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = {
                        gameState = CarromGameState(mode = gameState.mode, difficulty = gameState.difficulty)
                        elapsedSeconds = 0
                        resultRecorded = false
                        showPauseDialog = false
                        isPaused = false
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restart")
                    }
                    TextButton(onClick = {
                        onSaveSession(
                            gameState.mode.label,
                            gameState.difficulty.label,
                            "W:${gameState.whitePocketedCount}/9 • B:${gameState.blackPocketedCount}/9",
                            "carrom:${gameState.mode.name}:${gameState.shotCount}"
                        )
                        onBack()
                    }) {
                        Text("Save & Exit")
                    }
                }
            }
        )
    }

    // Official Carrom Rules Sheet
    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = { Text("Official Carrom Rules") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Objective", fontWeight = FontWeight.Bold)
                    Text("Pocket all 9 coins of your color (White for Player 1/3, Black for Player 2/4) before your opponent.")
                    Text("Controls", fontWeight = FontWeight.Bold)
                    Text("1. Slide the striker along your baseline until it does not overlap any coin.\n2. Pull back anywhere on the board to aim and charge the Power Meter.\n3. Release to strike.")
                    Text("Queen & Cover Rule", fontWeight = FontWeight.Bold)
                    Text("Pocketing the Red Queen awards +3 bonus points ONLY if you cover it by pocketing your own coin on the same shot or the very next shot. Otherwise, the Queen returns to the center.")
                    Text("Fouls", fontWeight = FontWeight.Bold)
                    Text("Pocketing the striker is a foul: your turn ends, one of your pocketed coins returns to the center, and any uncovered Queen returns to the board.")
                }
            },
            confirmButton = {
                Button(onClick = { showRulesDialog = false }) { Text("Got It") }
            }
        )
    }

    // Match Complete Victory Dialog
    if (gameState.winnerTeam != null) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = if (gameState.winnerTeam == "WHITE") "White Team Wins!" else "Black Team Wins!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Final Board Score: White ${gameState.whiteScore} – ${gameState.blackScore} Black\nTotal Shots: ${gameState.shotCount}\nMatch recorded to Profile & History."
                )
            },
            confirmButton = {
                Button(onClick = {
                    gameState = CarromGameState(mode = gameState.mode, difficulty = gameState.difficulty)
                    elapsedSeconds = 0
                    resultRecorded = false
                }) {
                    Text("Rematch")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onBack) { Text("Exit") }
            }
        )
    }
}

@Composable
private fun CarromTeamScorePill(
    title: String,
    pocketed: Int,
    score: Int,
    isActive: Boolean,
    discColor: Color,
    hasQueen: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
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
                        .background(discColor)
                        .border(1.5.dp, Color(0xFF9CA3AF), CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$pocketed/9 coins${if (hasQueen) " + Queen" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CarromPowerMeterBar(
    powerFraction: Float,
    modifier: Modifier = Modifier
) {
    val clamped = powerFraction.coerceIn(0f, 1f)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2B1C14))
                .border(1.5.dp, Color(0xFF8A6543), RoundedCornerShape(8.dp))
                .padding(3.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(clamped.coerceAtLeast(0.03f))
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFEF4444),
                                Color(0xFFF59E0B),
                                Color(0xFF22C55E)
                            )
                        )
                    )
            )
        }
        Text(
            text = "${(clamped * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

private fun DrawScope.drawCarromBoard3D(
    cam: ProjectiveCamera3D,
    state: CarromGameState,
    material: BoardMaterialPreset,
    prefs: StudioPreferences,
    isAiming: Boolean,
    aimVx: Float,
    aimVy: Float,
    strikerValid: Boolean
) {
    val frameOuter = 1.03f
    val frameInner = BOARD_PLAY_LIMIT
    val frameHeight = 0.075f
    val frameBaseColor = Color(material.frameHex)
    val frameTopColor = Color(material.frameAccentHex)
    val surfaceCream = Color(material.surfaceHex)

    // 1. Soft board drop shadow on the table
    if (prefs.shadowQuality > 0) {
        val shadowPath = quadPath(
            cam.project(-frameOuter - 0.04f, -frameOuter + 0.03f, -0.05f),
            cam.project(frameOuter + 0.04f, -frameOuter + 0.03f, -0.05f),
            cam.project(frameOuter + 0.06f, frameOuter + 0.09f, -0.05f),
            cam.project(-frameOuter - 0.06f, frameOuter + 0.09f, -0.05f)
        )
        drawPath(shadowPath, Color.Black.copy(alpha = prefs.graphicsQuality.shadowAlpha))
    }

    // 2. Extruded 3D bottom front lip of the wooden frame
    val frontWall = quadPath(
        cam.project(-frameOuter, frameOuter, frameHeight),
        cam.project(frameOuter, frameOuter, frameHeight),
        cam.project(frameOuter, frameOuter, -0.045f),
        cam.project(-frameOuter, frameOuter, -0.045f)
    )
    drawPath(frontWall, frameBaseColor)

    // Side extruded lips when yaw != 0
    val leftWall = quadPath(
        cam.project(-frameOuter, -frameOuter, frameHeight),
        cam.project(-frameOuter, frameOuter, frameHeight),
        cam.project(-frameOuter, frameOuter, -0.045f),
        cam.project(-frameOuter, -frameOuter, -0.045f)
    )
    drawPath(leftWall, frameBaseColor.copy(alpha = 0.92f))
    val rightWall = quadPath(
        cam.project(frameOuter, -frameOuter, frameHeight),
        cam.project(frameOuter, frameOuter, frameHeight),
        cam.project(frameOuter, frameOuter, -0.045f),
        cam.project(frameOuter, -frameOuter, -0.045f)
    )
    drawPath(rightWall, frameBaseColor.copy(alpha = 0.92f))

    // 3. Top surface of the raised dark wooden border frame
    val outerTop = quadPath(
        cam.project(-frameOuter, -frameOuter, frameHeight),
        cam.project(frameOuter, -frameOuter, frameHeight),
        cam.project(frameOuter, frameOuter, frameHeight),
        cam.project(-frameOuter, frameOuter, frameHeight)
    )
    drawPath(
        outerTop,
        Brush.linearGradient(
            colors = listOf(frameTopColor, frameBaseColor, frameTopColor),
            start = cam.project(-frameOuter, -frameOuter, frameHeight),
            end = cam.project(frameOuter, frameOuter, frameHeight)
        )
    )

    // 4. Inner raised bezel wall around the playing surface (gives realistic sunken deck depth!)
    val topInnerLip = quadPath(
        cam.project(-frameInner, -frameInner, frameHeight),
        cam.project(frameInner, -frameInner, frameHeight),
        cam.project(frameInner, -frameInner, 0f),
        cam.project(-frameInner, -frameInner, 0f)
    )
    drawPath(topInnerLip, Color(0xFF1F120A))

    // 5. Cream Birch Playing Surface
    val surfaceQuad = quadPath(
        cam.project(-frameInner, -frameInner, 0f),
        cam.project(frameInner, -frameInner, 0f),
        cam.project(frameInner, frameInner, 0f),
        cam.project(-frameInner, frameInner, 0f)
    )
    drawPath(
        surfaceQuad,
        Brush.radialGradient(
            colors = listOf(
                surfaceCream,
                Color(
                    red = (surfaceCream.red * 0.93f),
                    green = (surfaceCream.green * 0.91f),
                    blue = (surfaceCream.blue * 0.86f),
                    alpha = 1f
                )
            ),
            center = cam.project(0f, -0.08f, 0f),
            radius = cam.scaleAt(0f, 0f) * 1.45f
        )
    )

    // Subtle woodgrain streaks on surface
    val grainLines = if (prefs.batterySaver) 4 else prefs.graphicsQuality.grainDetail
    for (i in 1..grainLines) {
        val gx = -frameInner + (2f * frameInner * i / (grainLines + 1))
        drawLine(
            color = Color(0xFF8B5A2B).copy(alpha = 0.055f),
            start = cam.project(gx, -frameInner, 0f),
            end = cam.project(gx, frameInner, 0f),
            strokeWidth = 1.2f
        )
    }

    // 6. Recessed 4 corner pockets
    for ((px, py) in CarromPhysicsEngine.pockets) {
        val center = cam.project(px, py, 0f)
        val rPx = POCKET_RADIUS * cam.scaleAt(px, py)
        drawCircle(Color(0xFF0E0B0A), radius = rPx, center = center)
        drawCircle(
            color = Color(0xFF4A301F),
            radius = rPx,
            center = center,
            style = Stroke(width = 2.2f)
        )
    }

    // 7. Authentic Carrom board geometric markings (baselines, red end circles, diagonal arrows, center rose)
    val lineColor = Color(0xFF2B201A)
    val redAccent = Color(0xFFC83E37)

    // 4 double baselines with red circles at both ends
    val bOff = BASELINE_OFFSET
    val bHalf = BASELINE_HALF_LEN
    val bThick = 0.044f
    val baselines = listOf(
        // Bottom
        Pair(Offset(-bHalf, bOff - bThick) to Offset(bHalf, bOff - bThick), Offset(-bHalf, bOff + bThick) to Offset(bHalf, bOff + bThick)),
        // Top
        Pair(Offset(-bHalf, -bOff - bThick) to Offset(bHalf, -bOff - bThick), Offset(-bHalf, -bOff + bThick) to Offset(bHalf, -bOff + bThick)),
        // Left
        Pair(Offset(-bOff - bThick, -bHalf) to Offset(-bOff - bThick, bHalf), Offset(-bOff + bThick, -bHalf) to Offset(-bOff + bThick, bHalf)),
        // Right
        Pair(Offset(bOff - bThick, -bHalf) to Offset(bOff - bThick, bHalf), Offset(bOff + bThick, -bHalf) to Offset(bOff + bThick, bHalf))
    )
    baselines.forEach { (l1, l2) ->
        drawLine(lineColor, cam.project(l1.first.x, l1.first.y), cam.project(l1.second.x, l1.second.y), strokeWidth = 2.2f)
        drawLine(lineColor, cam.project(l2.first.x, l2.first.y), cam.project(l2.second.x, l2.second.y), strokeWidth = 1.6f)
    }
    // Red baseline end circles
    val endCircles = listOf(
        -bHalf to bOff, bHalf to bOff,
        -bHalf to -bOff, bHalf to -bOff,
        -bOff to -bHalf, -bOff to bHalf,
        bOff to -bHalf, bOff to bHalf
    )
    endCircles.forEach { (cx, cy) ->
        val p = cam.project(cx, cy)
        val r = bThick * cam.scaleAt(cx, cy)
        drawCircle(redAccent.copy(alpha = 0.72f), radius = r * 0.78f, center = p)
        drawCircle(lineColor, radius = r, center = p, style = Stroke(width = 1.6f))
    }

    // 4 Diagonal arrows pointing toward pockets
    val signs = listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)
    signs.forEach { (sx, sy) ->
        val pStart = cam.project(sx * 0.25f, sy * 0.25f)
        val pEnd = cam.project(sx * 0.67f, sy * 0.67f)
        drawLine(lineColor.copy(alpha = 0.85f), pStart, pEnd, strokeWidth = 1.8f)
        // Small arc mark near inner arrow base
        drawCircle(lineColor.copy(alpha = 0.4f), radius = 4f, center = pStart, style = Stroke(width = 1.3f))
    }

    // Center circles & crimson Queen rose
    drawProjectedCircle(cam, 0f, 0f, 0.22f, lineColor, strokeWidth = 2.0f)
    drawProjectedCircle(cam, 0f, 0f, 0.185f, lineColor.copy(alpha = 0.6f), strokeWidth = 1.2f)
    val centerPt = cam.project(0f, 0f)
    val qR = 0.056f * cam.scaleAt(0f, 0f)
    drawCircle(redAccent.copy(alpha = 0.78f), radius = qR, center = centerPt)
    drawCircle(lineColor, radius = qR, center = centerPt, style = Stroke(width = 1.5f))

    // 8. Aiming Trajectory Guide (when dragging to shoot)
    if (isAiming && prefs.carromShowAimGuide) {
        val guidePts = CarromPhysicsEngine.computeAimGuide(state, aimVx, aimVy)
        if (guidePts.size >= 2) {
            val sPt = cam.project(guidePts[0].first, guidePts[0].second, 0.015f)
            val hitPt = cam.project(guidePts[1].first, guidePts[1].second, 0.015f)
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = sPt,
                end = hitPt,
                strokeWidth = 4.5f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
            )
            drawCircle(Color(0xFF2563EB).copy(alpha = 0.85f), radius = 7f, center = hitPt, style = Stroke(width = 2.5f))
            if (guidePts.size >= 3) {
                val deflectPt = cam.project(guidePts[2].first, guidePts[2].second, 0.015f)
                drawLine(
                    color = Color(0xFFF59E0B).copy(alpha = 0.9f),
                    start = hitPt,
                    end = deflectPt,
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // 9. Draw 3D extruded coins & striker sorted back-to-front by Y for authentic depth overlap!
    val sortedDiscs = state.discs.filter { !it.pocketed }.sortedBy { it.y }
    for (disc in sortedDiscs) {
        drawCarromDisc3D(
            cam = cam,
            disc = disc,
            prefs = prefs,
            strikerValid = strikerValid
        )
    }
}

private fun DrawScope.drawCarromDisc3D(
    cam: ProjectiveCamera3D,
    disc: CarromDisc,
    prefs: StudioPreferences,
    strikerValid: Boolean
) {
    val scale = cam.scaleAt(disc.x, disc.y)
    val rPx = disc.radius * scale
    val basePos = cam.project(disc.x, disc.y, 0f)
    val topPos = cam.project(disc.x, disc.y, if (disc.type == CarromPieceType.STRIKER) 0.036f else 0.028f)

    // Contact shadow
    if (prefs.shadowQuality > 0) {
        drawCircle(
            color = Color.Black.copy(alpha = if (prefs.shadowQuality == 2) 0.32f else 0.18f),
            radius = rPx * 1.06f,
            center = Offset(basePos.x + rPx * 0.16f, basePos.y + rPx * 0.22f)
        )
    }

    val (topCol, rimCol, ringCol) = when (disc.type) {
        CarromPieceType.WHITE -> when (prefs.carromPieceStyle) {
            "Ivory Pearl" -> Triple(Color(0xFFFFFFFF), Color(0xFFD6CFC2), Color(0xFFB5A996))
            "Royal Gold" -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), Color(0xFFB45309))
            else -> Triple(Color(0xFFF7EEDB), Color(0xFFCBBBA0), Color(0xFFA69072))
        }
        CarromPieceType.BLACK -> when (prefs.carromPieceStyle) {
            "Obsidian Blue" -> Triple(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF475569))
            else -> Triple(Color(0xFF33302E), Color(0xFF1A1817), Color(0xFF5A534E))
        }
        CarromPieceType.QUEEN -> Triple(Color(0xFFE11D48), Color(0xFF9F1239), Color(0xFFFDA4AF))
        CarromPieceType.STRIKER -> when (prefs.carromStrikerStyle) {
            "Sapphire Pro" -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), Color(0xFF2563EB))
            "Golden Crest" -> Triple(Color(0xFFFEF9C3), Color(0xFFB45309), Color(0xFFD97706))
            else -> Triple(Color(0xFFFAFAFA), Color(0xFF94A3B8), Color(0xFF2563EB))
        }
    }

    // 3D cylindrical side wall
    drawCircle(color = rimCol, radius = rPx, center = basePos)
    // Top face with directional highlight gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.55f), topCol, rimCol),
            center = Offset(topPos.x - rPx * 0.28f, topPos.y - rPx * 0.28f),
            radius = rPx * 1.35f
        ),
        radius = rPx * 0.96f,
        center = topPos
    )
    // Turned decorative groove rings
    drawCircle(color = ringCol.copy(alpha = 0.65f), radius = rPx * 0.68f, center = topPos, style = Stroke(width = 1.6f))
    drawCircle(color = ringCol.copy(alpha = 0.45f), radius = rPx * 0.36f, center = topPos, style = Stroke(width = 1.3f))

    if (disc.type == CarromPieceType.STRIKER) {
        val statusRing = if (strikerValid) Color(0xFF2563EB) else Color(0xFFDC2626)
        drawCircle(color = statusRing, radius = rPx * 0.98f, center = topPos, style = Stroke(width = 2.6f))
    }
}

private fun DrawScope.drawProjectedCircle(
    cam: ProjectiveCamera3D,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    val segs = 40
    for (i in 0..segs) {
        val a = (2.0 * PI * i / segs)
        val p = cam.project(cx + (cos(a) * radius).toFloat(), cy + (sin(a) * radius).toFloat())
        if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
    }
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
}

private fun quadPath(a: Offset, b: Offset, c: Offset, d: Offset): Path = Path().apply {
    moveTo(a.x, a.y)
    lineTo(b.x, b.y)
    lineTo(c.x, c.y)
    lineTo(d.x, d.y)
    close()
}

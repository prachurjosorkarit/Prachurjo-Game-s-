package com.example.games.shologuti

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.carrom.ui.components.VictoryConfettiLayer
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubBackground
import com.example.carrom.ui.theme.clubCardSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun SholoGutiProScreen(
    playerName: String,
    isBangla: Boolean,
    onPlaySound: () -> Unit,
    onPlayCapture: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(SholoGutiState()) }
    var history by remember { mutableStateOf(listOf<SholoGutiState>()) }
    var selectedNodeId by remember { mutableStateOf<Int?>(null) }
    var legalMoves by remember { mutableStateOf<List<GutiMove>>(emptyList()) }
    var vsAi by remember { mutableStateOf(true) }
    var difficulty by remember { mutableStateOf(GutiDifficulty.MEDIUM) }
    var themeIdx by remember { mutableIntStateOf(0) }
    var aiThinking by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var rewardSent by remember { mutableStateOf(false) }

    // Smooth animated bead movement & capture burst
    var animMove by remember { mutableStateOf<GutiMove?>(null) }
    val moveProgress = remember { Animatable(1f) }
    var captureBurstNode by remember { mutableStateOf<Int?>(null) }
    val captureBurst = remember { Animatable(1f) }

    val theme = SholoGutiCatalog.themes[themeIdx]

    val pulseInf = rememberInfiniteTransition(label = "guti_pulse")
    val ringPulse by pulseInf.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "guti_ring_pulse",
    )

    fun resetGame() {
        state = SholoGutiState()
        history = emptyList()
        selectedNodeId = null
        legalMoves = emptyList()
        aiThinking = false
        rewardSent = false
        animMove = null
        captureBurstNode = null
    }

    fun performMove(move: GutiMove) {
        history = history + state
        val preMoveState = state
        val next = SholoGutiEngine.applyMove(preMoveState, move)
        animMove = move
        state = next

        if (next.chainLockedNodeId != null) {
            selectedNodeId = next.chainLockedNodeId
            legalMoves = SholoGutiEngine.legalMovesForNode(next, next.chainLockedNodeId)
        } else {
            selectedNodeId = null
            legalMoves = emptyList()
        }

        scope.launch {
            moveProgress.snapTo(0f)
            moveProgress.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
            animMove = null
        }

        if (move.capturedId != null) {
            onPlayCapture()
            captureBurstNode = move.capturedId
            scope.launch {
                captureBurst.snapTo(0f)
                captureBurst.animateTo(1f, tween(420))
                captureBurstNode = null
            }
        } else {
            onPlaySound()
        }

        if (next.winner != null && !rewardSent) {
            rewardSent = true
            val won = next.winner == GutiPlayer.PLAYER_1
            val coins = when {
                won && difficulty == GutiDifficulty.HARD -> 750
                won && difficulty == GutiDifficulty.MEDIUM -> 500
                won -> 320
                else -> 90
            }
            val diamonds = if (won) (if (difficulty == GutiDifficulty.HARD) 6 else 3) else 0
            onGameFinished(won, coins, diamonds, if (won) 150 else 45)
        }
    }

    // AI Turn & Chain Capture Loop
    LaunchedEffect(state, vsAi, difficulty) {
        if (vsAi && state.turn == GutiPlayer.PLAYER_2 && state.winner == null) {
            aiThinking = true
            delay(380L)
            val aiMove = withContext(Dispatchers.Default) {
                SholoGutiEngine.pickAiMove(state, difficulty)
            }
            aiThinking = false
            if (aiMove != null) {
                performMove(aiMove)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clubBackground()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderGold, CircleShape)
                            .testTag("shologuti_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CarromColors.Gold)
                    }
                    Column {
                        Text(
                            text = if (isBangla) "ষোল গুটি (SHOLO GUTI)" else "SHOLO GUTI • 16 BEADS",
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = if (vsAi) "37-Node Classic • vs ${difficulty.label} AI" else "37-Node Classic • 2P Local",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.Gold,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { themeIdx = (themeIdx + 1) % SholoGutiCatalog.themes.size },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderGold, CircleShape),
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Board Theme", tint = CarromColors.Gold, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { showRules = true },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Rules", tint = CarromColors.Sky, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { resetGame() },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = CarromColors.TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // 2. Mode & Score HUD
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (vsAi) CarromColors.Gold else CarromColors.SurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable {
                            vsAi = !vsAi
                            resetGame()
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(if (vsAi) Icons.Default.SmartToy else Icons.Default.People, contentDescription = null, tint = if (vsAi) CarromColors.OnAccent else CarromColors.TextPrimary, modifier = Modifier.size(14.dp))
                            Text(if (vsAi) "vs AI" else "2P Local", style = MaterialTheme.typography.labelSmall, color = if (vsAi) CarromColors.OnAccent else CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (vsAi) {
                        GutiDifficulty.entries.forEach { d ->
                            val sel = difficulty == d
                            Surface(
                                color = if (sel) CarromColors.Sky.copy(alpha = 0.22f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.dp, if (sel) CarromColors.Sky else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                    .clickable { difficulty = d },
                            ) {
                                Text(d.label, style = MaterialTheme.typography.labelSmall, color = if (sel) CarromColors.Sky else CarromColors.TextSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                            }
                        }
                    }
                }

                // Live Bead Counter & Chain Combo Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(14.dp), highlightBorder = state.chainLockedNodeId != null)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(theme.p1Fill).border(1.dp, theme.p1Rim, CircleShape))
                        Text("$playerName: ${state.p1Remaining}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = when {
                            state.chainLockedNodeId != null -> "🔥 CHAIN JUMP x${state.chainCount}!"
                            aiThinking -> "AI Thinking..."
                            state.turn == GutiPlayer.PLAYER_1 -> if (isBangla) "আপনার চাল" else "Your Turn"
                            else -> if (vsAi) "AI Turn" else "Player 2 Turn"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.chainLockedNodeId != null) CarromColors.Amber else CarromColors.GoldBright,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${if (vsAi) "AI" else "P2"}: ${state.p2Remaining}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                        Box(Modifier.size(12.dp).clip(CircleShape).background(theme.p2Fill).border(1.dp, theme.p2Rim, CircleShape))
                    }
                }
            }

            // 3. AUTHENTIC 37-NODE SHOLO GUTI BOARD CANVAS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.frameColor)
                    .border(2.5.dp, CarromColors.Gold, RoundedCornerShape(22.dp))
                    .padding(8.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.boardBg)
                        .pointerInput(state, selectedNodeId, legalMoves, aiThinking) {
                            detectTapGestures { tap ->
                                if (aiThinking || state.winner != null) return@detectTapGestures
                                if (vsAi && state.turn == GutiPlayer.PLAYER_2) return@detectTapGestures

                                val nearest = SholoGutiEngine.nodes.minByOrNull { n ->
                                    hypot(tap.x - n.nx * size.width, tap.y - n.ny * size.height)
                                } ?: return@detectTapGestures
                                val dist = hypot(tap.x - nearest.nx * size.width, tap.y - nearest.ny * size.height)
                                if (dist > size.width * 0.11f) return@detectTapGestures

                                val moveMatch = legalMoves.firstOrNull { it.toId == nearest.id }
                                if (moveMatch != null) {
                                    performMove(moveMatch)
                                } else if (state.board[nearest.id] == state.turn &&
                                    (state.chainLockedNodeId == null || state.chainLockedNodeId == nearest.id)
                                ) {
                                    selectedNodeId = nearest.id
                                    legalMoves = SholoGutiEngine.legalMovesForNode(state, nearest.id)
                                    onPlaySound()
                                } else if (state.chainLockedNodeId == null) {
                                    selectedNodeId = null
                                    legalMoves = emptyList()
                                }
                            }
                        }
                        .testTag("shologuti_37node_board"),
                ) {
                    val w = size.width
                    val h = size.height
                    fun pos(id: Int): Offset {
                        val n = SholoGutiEngine.nodes[id]
                        return Offset(n.nx * w, n.ny * h)
                    }

                    // Draw all authentic board edges
                    for ((a, b) in SholoGutiEngine.edges) {
                        drawLine(
                            color = theme.lineColor,
                            start = pos(a),
                            end = pos(b),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round,
                        )
                    }

                    // Draw last move path highlight
                    state.lastMove?.let { lm ->
                        drawLine(
                            color = Color(0xFFFACC15).copy(alpha = 0.65f),
                            start = pos(lm.fromId),
                            end = pos(lm.toId),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                        )
                    }

                    // Draw 37 intersection sockets
                    val beadR = (w * 0.044f).coerceAtMost(h * 0.036f)
                    for (n in SholoGutiEngine.nodes) {
                        val pt = pos(n.id)
                        drawCircle(color = theme.lineColor.copy(alpha = 0.55f), radius = beadR * 0.36f, center = pt)
                    }

                    // Highlight legal destination nodes
                    for (m in legalMoves) {
                        val pt = pos(m.toId)
                        val ringColor = if (m.isCapture) Color(0xFF10B981) else Color(0xFF38BDF8)
                        drawCircle(color = ringColor.copy(alpha = 0.28f), radius = beadR * 1.15f * ringPulse, center = pt)
                        drawCircle(color = ringColor, radius = beadR * 0.9f, center = pt, style = Stroke(width = 3.2f))
                    }

                    // Draw all beads (with smooth animated transition on active moving bead!)
                    val moving = animMove
                    for (n in SholoGutiEngine.nodes) {
                        val owner = state.board[n.id] ?: continue
                        val pt = if (moving != null && moving.toId == n.id && moveProgress.value < 1f) {
                            val startPt = pos(moving.fromId)
                            val endPt = pos(moving.toId)
                            val t = moveProgress.value
                            val arcLift = if (moving.isCapture) -sin(t * PI).toFloat() * beadR * 1.4f else 0f
                            Offset(
                                x = startPt.x + (endPt.x - startPt.x) * t,
                                y = startPt.y + (endPt.y - startPt.y) * t + arcLift,
                            )
                        } else {
                            pos(n.id)
                        }
                        val isSel = selectedNodeId == n.id
                        val fill = if (owner == GutiPlayer.PLAYER_1) theme.p1Fill else theme.p2Fill
                        val rim = if (owner == GutiPlayer.PLAYER_1) theme.p1Rim else theme.p2Rim

                        if (isSel) {
                            drawCircle(color = Color(0xFFFACC15).copy(alpha = 0.5f), radius = beadR * 1.38f * ringPulse, center = pt, style = Stroke(width = 4f))
                        }
                        drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = beadR, center = pt + Offset(0f, 3.5f))
                        drawCircle(color = fill, radius = beadR, center = pt)
                        drawCircle(color = rim, radius = beadR, center = pt, style = Stroke(width = 2.6f))
                        drawCircle(color = Color.White.copy(alpha = 0.45f), radius = beadR * 0.34f, center = pt - Offset(beadR * 0.28f, beadR * 0.28f))
                    }

                    // Capture Spark Burst
                    val bNode = captureBurstNode
                    if (bNode != null && captureBurst.value < 1f) {
                        val pt = pos(bNode)
                        val p = captureBurst.value
                        val alpha = (1f - p).coerceIn(0f, 1f)
                        drawCircle(color = Color(0xFFFACC15).copy(alpha = alpha), radius = beadR * (1f + p * 2.1f), center = pt, style = Stroke(width = 4f * alpha))
                        for (i in 0 until 8) {
                            val ang = i * (PI / 4.0)
                            drawCircle(
                                color = Color(0xFFFB7185).copy(alpha = alpha),
                                radius = 5f * alpha,
                                center = Offset(pt.x + (cos(ang) * beadR * (0.6f + p * 2.2f)).toFloat(), pt.y + (sin(ang) * beadR * (0.6f + p * 2.2f)).toFloat()),
                            )
                        }
                    }
                }
            }

            // 4. Bottom Action Dock (Undo + End Chain if in Multi-Jump)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (history.isNotEmpty() && !aiThinking) {
                            val steps = if (vsAi && history.size >= 2) 2 else 1
                            val idx = (history.size - steps).coerceAtLeast(0)
                            state = history[idx]
                            history = history.take(idx)
                            selectedNodeId = state.chainLockedNodeId
                            legalMoves = state.chainLockedNodeId?.let { SholoGutiEngine.legalMovesForNode(state, it) } ?: emptyList()
                        }
                    },
                    enabled = history.isNotEmpty() && !aiThinking,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Undo", style = MaterialTheme.typography.labelSmall)
                }

                if (state.chainLockedNodeId != null && (!vsAi || state.turn == GutiPlayer.PLAYER_1)) {
                    Button(
                        onClick = {
                            state = SholoGutiEngine.endChainTurn(state)
                            selectedNodeId = null
                            legalMoves = emptyList()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Amber, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("End Chain Turn", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Victory Overlay
        AnimatedVisibility(
            visible = state.winner != null,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(180)),
        ) {
            val won = state.winner == GutiPlayer.PLAYER_1
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                if (won) VictoryConfettiLayer(isVictory = true, modifier = Modifier.fillMaxSize())
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CarromColors.GoldBright, modifier = Modifier.size(48.dp))
                    Text(
                        text = if (won) (if (isBangla) "অভিনন্দন! আপনি জিতেছেন!" else "$playerName Wins Sholo Guti!") else "AI Wins!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CarromColors.GoldBright,
                        textAlign = TextAlign.Center,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Home", color = CarromColors.TextPrimary) }
                        Button(
                            onClick = { resetGame() },
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            modifier = Modifier.weight(1f),
                        ) { Text("Play Again", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text(if (isBangla) "ষোল গুটি খেলার নিয়ম" else "Official Sholo Guti Rules", color = CarromColors.Gold) },
            text = {
                Text(
                    text = "• Each player starts with 16 beads on the 37-node traditional board with the middle row open.\n" +
                        "• Slide any bead 1 step along a drawn line to an empty adjacent intersection.\n" +
                        "• Capture an opponent's adjacent bead by jumping straight over it along a line onto the empty point behind it.\n" +
                        "• Chain Multi-Jump: If the same bead can capture again immediately, you can chain multiple captures in one turn!\n" +
                        "• Capture all 16 opponent beads (or block all their moves) to win!",
                    style = MaterialTheme.typography.bodySmall,
                    color = CarromColors.TextPrimary,
                )
            },
            confirmButton = {
                Button(onClick = { showRules = false }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

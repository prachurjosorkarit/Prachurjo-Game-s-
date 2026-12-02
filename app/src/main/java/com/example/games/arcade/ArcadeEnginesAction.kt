package com.example.games.arcade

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

// ============================================================================
// ENGINE 7: SNAKE ARCADE ARENA (Classic, Portal Wrap, Maze, Turbo Speed)
// ============================================================================
@Composable
fun SnakeArenaEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    isPaused: Boolean,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val gridN = spec.boardSize.coerceIn(13, 17)
    val wrapWalls = spec.variant == 4 || spec.variant == 9
    val hasMaze = spec.variant == 5
    val tickMs = when (spec.variant) {
        3, 9 -> 115L
        7 -> 130L
        else -> 155L
    }

    val walls = remember(gridN, hasMaze) {
        if (!hasMaze) emptySet()
        else {
            val mid = gridN / 2
            setOf(mid - 2 to mid, mid + 2 to mid, mid to mid - 2, mid to mid + 2)
        }
    }

    var snake by remember(resetKey, gridN) {
        val m = gridN / 2
        mutableStateOf(listOf(m to m, m to m - 1, m to m - 2))
    }
    var dir by remember(resetKey) { mutableStateOf(0 to 1) }
    var food by remember(resetKey, gridN) { mutableStateOf(2 to (gridN - 3)) }
    var score by remember(resetKey) { mutableIntStateOf(0) }
    var gameOver by remember(resetKey) { mutableStateOf(false) }

    LaunchedEffect(resetKey, isPaused, gameOver) {
        while (!gameOver && !isPaused) {
            delay(tickMs)
            val head = snake.first()
            var nr = head.first + dir.first
            var nc = head.second + dir.second
            if (wrapWalls) {
                nr = (nr + gridN) % gridN
                nc = (nc + gridN) % gridN
            }
            val hitWall = !wrapWalls && (nr !in 0 until gridN || nc !in 0 until gridN)
            val nextHead = nr to nc
            if (hitWall || nextHead in walls || nextHead in snake.dropLast(1)) {
                gameOver = true
                if (score >= 120) onWin(score) else onLose(score)
                break
            }
            val ate = nextHead == food
            val nextSnake = if (ate) listOf(nextHead) + snake else listOf(nextHead) + snake.dropLast(1)
            snake = nextSnake
            if (ate) {
                score += 20
                onPlaySound()
                if (score >= 300) {
                    gameOver = true
                    onWin(score)
                    break
                }
                val open = buildList {
                    for (r in 0 until gridN) for (c in 0 until gridN) {
                        val pt = r to c
                        if (pt !in nextSnake && pt !in walls) add(pt)
                    }
                }
                if (open.isNotEmpty()) food = open.random()
            }
        }
    }

    var dx by remember { mutableFloatStateOf(0f) }
    var dy by remember { mutableFloatStateOf(0f) }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("SCORE: $score", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
            Text(if (wrapWalls) "PORTAL WALLS" else "GOAL: 300", style = MaterialTheme.typography.labelMedium, color = CarromColors.GoldBright)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF070C18))
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDragEnd = {
                            if (abs(dx) > abs(dy) && abs(dx) > 20f) {
                                val nd = if (dx > 0) 0 to 1 else 0 to -1
                                if (nd.second != -dir.second) dir = nd
                            } else if (abs(dy) > 20f) {
                                val nd = if (dy > 0) 1 to 0 else -1 to 0
                                if (nd.first != -dir.first) dir = nd
                            }
                        },
                        onDrag = { _, a -> dx += a.x; dy += a.y },
                    )
                },
        ) {
            val cell = size.width / gridN
            // Subtle arena grid
            for (i in 1 until gridN) {
                drawLine(Color.White.copy(alpha = 0.05f), Offset(i * cell, 0f), Offset(i * cell, size.height))
                drawLine(Color.White.copy(alpha = 0.05f), Offset(0f, i * cell), Offset(size.width, i * cell))
            }
            walls.forEach { (wr, wc) ->
                drawRoundRect(Color(0xFFFB923C), Offset(wc * cell + 2f, wr * cell + 2f), Size(cell - 4f, cell - 4f), CornerRadius(6f, 6f))
            }
            // Glowing Food
            drawCircle(Color(0xFFF43F5E), radius = cell * 0.4f, center = Offset((food.second + 0.5f) * cell, (food.first + 0.5f) * cell))
            drawCircle(Color(0xFFFEF08A), radius = cell * 0.16f, center = Offset((food.second + 0.4f) * cell, (food.first + 0.4f) * cell))
            // Snake Body
            snake.forEachIndexed { idx, (sr, sc) ->
                val cColor = if (idx == 0) Color.White else spec.accent.copy(alpha = (1f - idx * 0.025f).coerceAtLeast(0.45f))
                drawRoundRect(cColor, Offset(sc * cell + 2f, sr * cell + 2f), Size(cell - 4f, cell - 4f), CornerRadius(cell * 0.3f, cell * 0.3f))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconButton(onClick = { if (dir.second != 1) dir = 0 to -1 }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Left", tint = spec.accent)
            }
            IconButton(onClick = { if (dir.first != 1) dir = -1 to 0 }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = spec.accent)
            }
            IconButton(onClick = { if (dir.first != -1) dir = 1 to 0 }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = spec.accent)
            }
            IconButton(onClick = { if (dir.second != -1) dir = 0 to 1 }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Right", tint = spec.accent)
            }
        }
    }
}

// ============================================================================
// ENGINE 8: BRICK BREAKER / ARKANOID (60 FPS Ball & Paddle Physics)
// ============================================================================
@Composable
fun BrickBreakerEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    isPaused: Boolean,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val rows = spec.boardSize.coerceIn(4, 7)
    val cols = 6
    val paddleHalf = if (spec.variant == 7) 0.19f else 0.14f
    val speedMul = if (spec.variant == 3) 1.28f else 1f

    var bricks by remember(resetKey, rows) {
        mutableStateOf(
            buildSet {
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (spec.variant == 4 && (c < r / 2 || c >= cols - r / 2)) continue
                    if (spec.variant == 8 && (r + c) % 2 == 1 && r > 1) continue
                    add(r to c)
                }
            }
        )
    }
    var paddleX by remember(resetKey) { mutableFloatStateOf(0.5f) }
    var ballX by remember(resetKey) { mutableFloatStateOf(0.5f) }
    var ballY by remember(resetKey) { mutableFloatStateOf(0.75f) }
    var vx by remember(resetKey) { mutableFloatStateOf(0.011f * speedMul) }
    var vy by remember(resetKey) { mutableFloatStateOf(-0.014f * speedMul) }
    var lives by remember(resetKey) { mutableIntStateOf(3) }
    var score by remember(resetKey) { mutableIntStateOf(0) }
    var ended by remember(resetKey) { mutableStateOf(false) }

    LaunchedEffect(resetKey, isPaused, ended) {
        while (!ended && !isPaused) {
            delay(16L)
            var nx = ballX + vx
            var ny = ballY + vy
            var nvx = vx
            var nvy = vy
            if (nx < 0.03f || nx > 0.97f) { nvx = -nvx; nx = nx.coerceIn(0.03f, 0.97f) }
            if (ny < 0.03f) { nvy = -nvy; ny = 0.03f }

            // Paddle bounce
            if (nvy > 0f && ny in 0.86f..0.91f && abs(nx - paddleX) <= paddleHalf + 0.03f) {
                nvy = -abs(nvy)
                nvx = ((nx - paddleX) / paddleHalf) * 0.016f * speedMul
                onPlaySound()
            }

            // Brick collision
            val brickH = 0.055f
            val brickW = 1f / cols
            val hit = bricks.firstOrNull { (br, bc) ->
                val bx1 = bc * brickW + 0.01f; val bx2 = (bc + 1) * brickW - 0.01f
                val by1 = 0.07f + br * (brickH + 0.012f); val by2 = by1 + brickH
                nx in bx1..bx2 && ny in by1..by2
            }
            if (hit != null) {
                bricks = bricks - hit
                nvy = -nvy
                score += 25
                onPlaySound()
                if (bricks.isEmpty()) {
                    ended = true
                    onWin(score + lives * 50)
                    break
                }
            }

            // Missed paddle
            if (ny > 0.98f) {
                lives--
                if (lives <= 0) {
                    ended = true
                    if (score >= 200) onWin(score) else onLose(score)
                    break
                } else {
                    nx = paddleX; ny = 0.78f; nvy = -0.014f * speedMul
                }
            }
            ballX = nx; ballY = ny; vx = nvx; vy = nvy
        }
    }

    val rowColors = listOf(Color(0xFFFB7185), Color(0xFFF59E0B), Color(0xFFFACC15), Color(0xFF34D399), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFE879F9))

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("SCORE: $score", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
            Text("❤️".repeat(lives.coerceAtLeast(0)), style = MaterialTheme.typography.titleSmall)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.88f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF070C18))
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        paddleX = (change.position.x / size.width).coerceIn(paddleHalf, 1f - paddleHalf)
                    }
                },
        ) {
            val w = size.width; val h = size.height
            val brickH = 0.055f * h; val brickW = w / cols
            bricks.forEach { (br, bc) ->
                drawRoundRect(
                    color = rowColors[br % rowColors.size],
                    topLeft = Offset(bc * brickW + 4f, (0.07f + br * 0.067f) * h),
                    size = Size(brickW - 8f, brickH),
                    cornerRadius = CornerRadius(8f, 8f),
                )
            }
            // Glowing Paddle
            drawRoundRect(
                color = spec.accent,
                topLeft = Offset((paddleX - paddleHalf) * w, 0.88f * h),
                size = Size(paddleHalf * 2f * w, 14f),
                cornerRadius = CornerRadius(10f, 10f),
            )
            // Ball
            drawCircle(Color.White, radius = 11f, center = Offset(ballX * w, ballY * h))
        }
        Text("Drag left / right on screen to move paddle", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

// ============================================================================
// ENGINE 9: TAP REFLEX, WHACK, STROOP, REACTION, 1-16 ORDER & ODD-ONE-OUT
// ============================================================================
@Composable
fun TapReflexEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    when (spec.variant) {
        3 -> { // Pro Reaction Timer (ms)
            var phase by remember(resetKey) { mutableIntStateOf(0) } // 0=Wait, 1=GO, 2=Result
            var startMs by remember(resetKey) { mutableStateOf(0L) }
            var reactionMs by remember(resetKey) { mutableIntStateOf(0) }
            LaunchedEffect(phase, resetKey) {
                if (phase == 0) {
                    delay((1400L..3200L).random())
                    startMs = System.currentTimeMillis()
                    phase = 1
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(when (phase) { 1 -> Color(0xFF10B981); 2 -> spec.accent.copy(alpha = 0.25f); else -> Color(0xFF9F1239) })
                    .border(2.dp, spec.accent, RoundedCornerShape(24.dp))
                    .clickable {
                        if (phase == 1) {
                            reactionMs = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(1)
                            phase = 2
                            onPlaySound()
                            if (reactionMs <= 480) onWin((600 - reactionMs).coerceAtLeast(120)) else onLose(50)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (phase) {
                        0 -> "WAIT FOR GREEN..."
                        1 -> "TAP NOW!!"
                        else -> "${reactionMs} ms!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        2 -> { // Color Stroop Sprint
            val items = listOf("RED" to Color(0xFFEF4444), "BLUE" to Color(0xFF3B82F6), "GREEN" to Color(0xFF22C55E), "GOLD" to Color(0xFFFACC15))
            var wordIdx by remember(resetKey) { mutableIntStateOf((0..3).random()) }
            var inkIdx by remember(resetKey) { mutableIntStateOf((0..3).random()) }
            var score by remember(resetKey) { mutableIntStateOf(0) }
            var left by remember(resetKey) { mutableIntStateOf(12) }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Tap the INK COLOR (Left: $left • Score: $score)", style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright)
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp).clubCardSurface(shape = RoundedCornerShape(20.dp), highlightBorder = true),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(items[wordIdx].first, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = items[inkIdx].second)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.forEachIndexed { i, (name, col) ->
                        Button(
                            onClick = {
                                onPlaySound()
                                if (i == inkIdx) score += 25
                                left--
                                if (left <= 0) {
                                    if (score >= 175) onWin(score) else onLose(score)
                                } else {
                                    wordIdx = (0..3).random(); inkIdx = (0..3).random()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = Color(0xFF0F172A)),
                            modifier = Modifier.weight(1f).height(52.dp),
                        ) { Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) }
                    }
                }
            }
        }
        6 -> { // 1-to-16 Speed Tap in Order
            var nums by remember(resetKey) { mutableStateOf((1..16).shuffled()) }
            var nextNeed by remember(resetKey) { mutableIntStateOf(1) }
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("TAP NEXT NUMBER: $nextNeed / 16", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = spec.accent, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clubCardSurface(shape = RoundedCornerShape(18.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0..3) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (c in 0..3) {
                                val v = nums[r * 4 + c]
                                val done = v < nextNeed
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(10.dp))
                                        .background(if (done) Color(0xFF10B981).copy(alpha = 0.25f) else spec.accent.copy(alpha = 0.25f))
                                        .border(1.2.dp, if (done) Color(0xFF10B981) else spec.accent, RoundedCornerShape(10.dp))
                                        .clickable(enabled = !done) {
                                            if (v == nextNeed) {
                                                onPlaySound()
                                                if (nextNeed == 16) onWin(320)
                                                nextNeed++
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("$v", fontSize = 22.sp, fontFamily = OxaniumNumFont, fontWeight = FontWeight.ExtraBold, color = if (done) Color(0xFF34D399) else Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
        7 -> { // Spot the Odd Tile
            var round by remember(resetKey) { mutableIntStateOf(1) }
            var oddIdx by remember(resetKey) { mutableIntStateOf((0..15).random()) }
            val palette = listOf(Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFF59E0B), Color(0xFFFB7185), Color(0xFFA855F7))
            val baseCol = palette[round % palette.size]
            val oddCol = baseCol.copy(alpha = (0.55f + round * 0.035f).coerceAtMost(0.86f))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ROUND $round / 8 — Find the Different Shade!", style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clubCardSurface(shape = RoundedCornerShape(18.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0..3) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (c in 0..3) {
                                val idx = r * 4 + c
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(10.dp))
                                        .background(if (idx == oddIdx) oddCol else baseCol)
                                        .clickable {
                                            onPlaySound()
                                            if (idx == oddIdx) {
                                                if (round >= 8) onWin(300) else { round++; oddIdx = (0..15).random() }
                                            } else onLose(round * 25)
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
        5 -> { // 15s Rapid Clicker
            var taps by remember(resetKey) { mutableIntStateOf(0) }
            var secLeft by remember(resetKey) { mutableIntStateOf(15) }
            var started by remember(resetKey) { mutableStateOf(false) }
            LaunchedEffect(started, resetKey) {
                if (started) {
                    while (secLeft > 0) { delay(1000L); secLeft-- }
                    if (taps >= 55) onWin(taps * 4) else onLose(taps * 2)
                }
            }
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("TIME: ${secLeft}s • TAPS: $taps (Goal 55)", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = spec.accent)
                Box(
                    modifier = Modifier.size(210.dp).clip(CircleShape).background(spec.accent).border(4.dp, Color.White, CircleShape)
                        .clickable(enabled = secLeft > 0) { if (!started) started = true; taps++; onPlaySound() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (started) "$taps" else "TAP!", fontSize = 44.sp, fontFamily = OxaniumNumFont, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                }
            }
        }
        else -> { // Whack-a-Crown / Gems / Balloon / Sniper Grid
            val n = spec.boardSize.coerceIn(3, 4)
            var activeIdx by remember(resetKey) { mutableIntStateOf((0 until n * n).random()) }
            var isBomb by remember(resetKey) { mutableStateOf(false) }
            var score by remember(resetKey) { mutableIntStateOf(0) }
            var secLeft by remember(resetKey) { mutableIntStateOf(20) }
            val icon = when (spec.variant) { 1 -> "💎"; 4 -> "🎈"; else -> "👑" }

            LaunchedEffect(resetKey) {
                while (secLeft > 0) {
                    delay(720L)
                    activeIdx = (0 until n * n).random()
                    isBomb = spec.variant == 1 && (0..4).random() == 0
                }
            }
            LaunchedEffect(resetKey) {
                while (secLeft > 0) { delay(1000L); secLeft-- }
                if (score >= 120) onWin(score) else onLose(score)
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("SCORE: $score", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
                    Text("⏱ ${secLeft}s", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
                }
                Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clubCardSurface(shape = RoundedCornerShape(18.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until n) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (c in 0 until n) {
                                val idx = r * n + c
                                val lit = idx == activeIdx
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(12.dp))
                                        .background(if (lit) (if (isBomb) Color(0xFFE11D48) else spec.accent).copy(alpha = 0.35f) else CarromColors.SurfaceCard)
                                        .border(1.4.dp, if (lit) spec.accent else CarromColors.BorderSubtle, RoundedCornerShape(12.dp))
                                        .clickable(enabled = secLeft > 0 && lit) {
                                            onPlaySound()
                                            score = if (isBomb) (score - 25).coerceAtLeast(0) else score + 15
                                            activeIdx = (0 until n * n).random()
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (lit) Text(if (isBomb) "💣" else icon, fontSize = 30.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 10: REVERSI / OTHELLO STRATEGY (6x6 & 8x8, Real Multi-Directional Flips + AI)
// ============================================================================
@Composable
fun ReversiOthelloEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val n = spec.boardSize.coerceIn(6, 8)
    val vsAi = spec.variant != 4

    fun initialGrid(): List<Int> {
        val g = MutableList(n * n) { 0 }
        val m = n / 2
        g[(m - 1) * n + (m - 1)] = 2
        g[(m - 1) * n + m] = 1
        g[m * n + (m - 1)] = 1
        g[m * n + m] = 2
        return g
    }

    fun flipsFor(g: List<Int>, idx: Int, player: Int): List<Int> {
        if (g[idx] != 0) return emptyList()
        val opp = if (player == 1) 2 else 1
        val r = idx / n; val c = idx % n
        val all = mutableListOf<Int>()
        for (dr in -1..1) for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val line = mutableListOf<Int>()
            var rr = r + dr; var cc = c + dc
            while (rr in 0 until n && cc in 0 until n && g[rr * n + cc] == opp) {
                line.add(rr * n + cc); rr += dr; cc += dc
            }
            if (line.isNotEmpty() && rr in 0 until n && cc in 0 until n && g[rr * n + cc] == player) {
                all.addAll(line)
            }
        }
        return all
    }

    var board by remember(resetKey, n) { mutableStateOf(initialGrid()) }
    var turn by remember(resetKey) { mutableIntStateOf(1) }
    var ended by remember(resetKey) { mutableStateOf(false) }

    val validMoves = remember(board, turn, ended) {
        if (ended) emptySet() else board.indices.filter { flipsFor(board, it, turn).isNotEmpty() }.toSet()
    }

    fun applyDisc(idx: Int, p: Int) {
        val flips = flipsFor(board, idx, p)
        if (flips.isEmpty()) return
        val next = board.toMutableList()
        next[idx] = p
        flips.forEach { next[it] = p }
        board = next
        onPlaySound()
        val opp = if (p == 1) 2 else 1
        val oppMoves = next.indices.any { flipsFor(next, it, opp).isNotEmpty() }
        val myMoves = next.indices.any { flipsFor(next, it, p).isNotEmpty() }
        if (!oppMoves && !myMoves) {
            ended = true
            val p1 = next.count { it == 1 }; val p2 = next.count { it == 2 }
            if (p1 >= p2 || !vsAi) onWin(p1 * 15) else onLose(p1 * 8)
        } else {
            turn = if (oppMoves) opp else p
        }
    }

    LaunchedEffect(turn, board, ended) {
        if (vsAi && turn == 2 && !ended) {
            delay(360L)
            val best = board.indices.map { it to flipsFor(board, it, 2).size }.filter { it.second > 0 }.maxByOrNull { it.second }?.first
            if (best != null) applyDisc(best, 2)
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("YOU: ${board.count { it == 1 }}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
            Text(if (turn == 1) "YOUR TURN" else if (vsAi) "AI..." else "P2 TURN", style = MaterialTheme.typography.labelMedium, color = CarromColors.GoldBright)
            Text("${if (vsAi) "AI" else "P2"}: ${board.count { it == 2 }}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = Color(0xFFFB7185))
        }
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(Color(0xFF064E3B)).border(2.dp, spec.accent, RoundedCornerShape(16.dp)).padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val v = board[idx]
                        val isLegal = idx in validMoves && (!vsAi || turn == 1)
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(5.dp)).background(Color(0xFF047857))
                                .clickable(enabled = isLegal) { applyDisc(idx, turn) },
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                v == 1 -> Box(Modifier.fillMaxSize(0.76f).clip(CircleShape).background(spec.accent).border(1.5.dp, Color.White, CircleShape))
                                v == 2 -> Box(Modifier.fillMaxSize(0.76f).clip(CircleShape).background(Color(0xFF1E1B18)).border(1.5.dp, Color(0xFFFB7185), CircleShape))
                                isLegal -> Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFACC15).copy(alpha = 0.7f)))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 11: SUDOKU (4x4 & 6x6), MATH SPRINT & MAGIC SQUARE 15
// ============================================================================
@Composable
fun SudokuMathEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    when (spec.variant) {
        2, 3 -> { // Mental Math Sprint (+ / ×)
            var qNum by remember(resetKey) { mutableIntStateOf(1) }
            var score by remember(resetKey) { mutableIntStateOf(0) }
            val isMul = spec.variant == 3
            var a by remember(resetKey) { mutableIntStateOf(if (isMul) (3..12).random() else (11..45).random()) }
            var b by remember(resetKey) { mutableIntStateOf(if (isMul) (2..12).random() else (11..45).random()) }
            val ans = if (isMul) a * b else a + b
            val choices = remember(a, b, qNum) { listOf(ans, ans + 2, (ans - 3).coerceAtLeast(1), ans + 5).shuffled() }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Question $qNum / 10 • Score: $score", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
                Box(modifier = Modifier.fillMaxWidth().height(140.dp).clubCardSurface(shape = RoundedCornerShape(20.dp), highlightBorder = true), contentAlignment = Alignment.Center) {
                    Text("$a ${if (isMul) "×" else "+"} $b = ?", fontSize = 38.sp, fontFamily = OxaniumNumFont, fontWeight = FontWeight.ExtraBold, color = spec.accent)
                }
                choices.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { ch ->
                            Button(
                                onClick = {
                                    onPlaySound()
                                    if (ch == ans) score += 30
                                    if (qNum >= 10) {
                                        if (score >= 180) onWin(score) else onLose(score)
                                    } else {
                                        qNum++
                                        a = if (isMul) (3..12).random() else (11..45).random()
                                        b = if (isMul) (2..12).random() else (11..45).random()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = spec.accent.copy(alpha = 0.25f), contentColor = Color.White),
                                modifier = Modifier.weight(1f).height(56.dp),
                            ) { Text("$ch", fontSize = 20.sp, fontFamily = OxaniumNumFont, fontWeight = FontWeight.ExtraBold) }
                        }
                    }
                }
            }
        }
        else -> { // 4x4 Sudoku / 6x6 Sudoku / 3x3 Magic Square
            val n = spec.boardSize.coerceIn(3, 6)
            val solution = remember(n) {
                when (n) {
                    3 -> listOf(8, 1, 6, 3, 5, 7, 4, 9, 2)
                    6 -> listOf(
                        1, 2, 3, 4, 5, 6,
                        4, 5, 6, 1, 2, 3,
                        2, 3, 1, 5, 6, 4,
                        5, 6, 4, 2, 3, 1,
                        3, 1, 2, 6, 4, 5,
                        6, 4, 5, 3, 1, 2,
                    )
                    else -> listOf(1, 2, 3, 4, 3, 4, 1, 2, 2, 1, 4, 3, 4, 3, 2, 1)
                }
            }
            val fixedMask = remember(resetKey, n) {
                solution.indices.map { idx -> (idx + resetKey) % 2 == 0 }.toList()
            }
            var values by remember(resetKey, n) {
                mutableStateOf(solution.mapIndexed { idx, v -> if (fixedMask[idx]) v else 0 })
            }
            val maxNum = if (n == 3) 9 else n

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (n == 3) "Tap blanks so every row/col sums to 15!" else "Tap blanks to cycle 1–$maxNum!", style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clubCardSurface(shape = RoundedCornerShape(18.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (r in 0 until n) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (c in 0 until n) {
                                val idx = r * n + c
                                val fixed = fixedMask[idx]
                                val v = values[idx]
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(8.dp))
                                        .background(if (fixed) CarromColors.SurfaceElevated else spec.accent.copy(alpha = 0.22f))
                                        .border(1.2.dp, if (fixed) CarromColors.BorderSubtle else spec.accent, RoundedCornerShape(8.dp))
                                        .clickable(enabled = !fixed) {
                                            val next = values.toMutableList()
                                            next[idx] = (v % maxNum) + 1
                                            values = next
                                            onPlaySound()
                                            if (next == solution) onWin(n * 80)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(if (v == 0) "" else "$v", fontSize = (100 / n).sp, fontFamily = OxaniumNumFont, fontWeight = FontWeight.ExtraBold, color = if (fixed) CarromColors.TextPrimary else spec.accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 12: SIMON SAYS, YATZY 5-DICE, HIGH-LOW CARDS & BATTLESHIP 6x6
// ============================================================================
@Composable
fun ClassicDuelEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    when (spec.variant) {
        0 -> { // Simon Says Color Memory
            val cols = listOf(Color(0xFFEF4444), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFFFACC15))
            var sequence by remember(resetKey) { mutableStateOf(listOf((0..3).random())) }
            var inputIdx by remember(resetKey) { mutableIntStateOf(0) }
            var litPad by remember(resetKey) { mutableIntStateOf(-1) }
            var showing by remember(resetKey) { mutableStateOf(true) }

            LaunchedEffect(sequence, resetKey) {
                showing = true
                delay(400L)
                for (pad in sequence) {
                    litPad = pad; onPlaySound(); delay(420L)
                    litPad = -1; delay(180L)
                }
                showing = false
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (showing) "WATCH SEQUENCE (Level ${sequence.size}/6)" else "REPEAT SEQUENCE (${inputIdx}/${sequence.size})", style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright)
                Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (r in 0..1) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (c in 0..1) {
                                val id = r * 2 + c
                                val lit = litPad == id
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(20.dp))
                                        .background(cols[id].copy(alpha = if (lit) 1f else 0.35f))
                                        .border(2.dp, cols[id], RoundedCornerShape(20.dp))
                                        .clickable(enabled = !showing) {
                                            onPlaySound()
                                            scope.launch { litPad = id; delay(160L); litPad = -1 }
                                            if (sequence[inputIdx] == id) {
                                                inputIdx++
                                                if (inputIdx == sequence.size) {
                                                    if (sequence.size >= 6) onWin(320)
                                                    else { inputIdx = 0; sequence = sequence + (0..3).random() }
                                                }
                                            } else onLose(sequence.size * 30)
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
        1 -> { // Royal 5-Dice Yatzy
            var dice by remember(resetKey) { mutableStateOf(List(5) { (1..6).random() }) }
            var held by remember(resetKey) { mutableStateOf<Set<Int>>(emptySet()) }
            var rollsLeft by remember(resetKey) { mutableIntStateOf(3) }
            val counts = dice.groupingBy { it }.eachCount()
            val maxKind = counts.values.maxOrNull() ?: 1
            val comboName = when {
                maxKind == 5 -> "👑 YATZY! (+350)"
                maxKind == 4 -> "4 of a Kind (+240)"
                counts.values.sorted() == listOf(2, 3) -> "Full House (+220)"
                maxKind == 3 -> "3 of a Kind (+160)"
                else -> "Sum: ${dice.sum()}"
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Rolls Left: $rollsLeft • $comboName", style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    dice.forEachIndexed { i, v ->
                        val isHeld = i in held
                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(14.dp))
                                .background(if (isHeld) spec.accent else Color(0xFFFFFBEB))
                                .border(2.dp, if (isHeld) Color.White else spec.accent, RoundedCornerShape(14.dp))
                                .clickable { held = if (isHeld) held - i else held + i },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("$v", fontSize = 26.sp, fontFamily = OxaniumNumFont, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                        }
                    }
                }
                Text("Tap dice to HOLD, then Roll!", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            if (rollsLeft > 0) {
                                onPlaySound()
                                dice = dice.mapIndexed { i, old -> if (i in held) old else (1..6).random() }
                                rollsLeft--
                            }
                        },
                        enabled = rollsLeft > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = spec.accent, contentColor = Color(0xFF0F172A)),
                        modifier = Modifier.weight(1f),
                    ) { Text("ROLL ($rollsLeft)", fontWeight = FontWeight.ExtraBold) }
                    Button(
                        onClick = { onWin(dice.sum() * 10 + maxKind * 45) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                        modifier = Modifier.weight(1f),
                    ) { Text("SCORE NOW", fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
        2 -> { // High-Low Card Duel
            var card by remember(resetKey) { mutableIntStateOf((2..13).random()) }
            var streak by remember(resetKey) { mutableIntStateOf(0) }
            fun cardName(v: Int) = when (v) { 11 -> "J"; 12 -> "Q"; 13 -> "K"; 14 -> "A"; else -> "$v" }
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("WIN STREAK: $streak / 6", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
                Box(modifier = Modifier.size(140.dp, 190.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFFFFFBEB)).border(3.dp, spec.accent, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Text("♠ ${cardName(card)}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            onPlaySound()
                            val nxt = (2..14).random()
                            if (nxt <= card) { streak++; card = nxt; if (streak >= 6) onWin(260) } else onLose(streak * 35)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFB7185), contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) { Text("LOWER ▼", fontWeight = FontWeight.ExtraBold) }
                    Button(
                        onClick = {
                            onPlaySound()
                            val nxt = (2..14).random()
                            if (nxt >= card) { streak++; card = nxt; if (streak >= 6) onWin(260) } else onLose(streak * 35)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) { Text("HIGHER ▲", fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
        else -> { // Naval Battleship 6x6
            val n = 6
            val ships = remember(resetKey) { (0 until n * n).shuffled().take(7).toSet() }
            var fired by remember(resetKey) { mutableStateOf<Set<Int>>(emptySet()) }
            val hits = fired.intersect(ships).size
            val shotsLeft = 18 - fired.size

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("SHIPS HIT: $hits / ${ships.size}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
                    Text("TORPEDOES: $shotsLeft", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
                }
                Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clubCardSurface(shape = RoundedCornerShape(18.dp)).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until n) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (c in 0 until n) {
                                val idx = r * n + c
                                val shot = idx in fired
                                val hit = shot && idx in ships
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(8.dp))
                                        .background(when { hit -> Color(0xFFE11D48); shot -> Color(0xFF1E293B); else -> Color(0xFF0C4A6E) })
                                        .border(1.dp, spec.accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .clickable(enabled = !shot && shotsLeft > 0 && hits < ships.size) {
                                            val nf = fired + idx
                                            fired = nf
                                            onPlaySound()
                                            val nh = nf.intersect(ships).size
                                            if (nh >= ships.size) onWin(360 + (18 - nf.size) * 15)
                                            else if (nf.size >= 18) onLose(nh * 35)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (hit) Text("💥", fontSize = 20.sp) else if (shot) Text("•", color = CarromColors.TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

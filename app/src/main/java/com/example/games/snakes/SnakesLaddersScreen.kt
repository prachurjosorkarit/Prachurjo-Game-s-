package com.example.games.snakes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.carrom.ui.components.VictoryConfettiLayer
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubBackground
import com.example.carrom.ui.theme.clubCardSurface
import com.example.games.ludo.AnimatedPipDice
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

data class SnakesTheme(
    val name: String,
    val tileA: Color,
    val tileB: Color,
    val textCol: Color,
    val frameOuter: Color,
    val frameAccent: Color,
)

object SnakesBoardConfig {
    val themes = listOf(
        SnakesTheme("Royal Gold", Color(0xFFFFF8E7), Color(0xFFEBD4A8), Color(0xFF3E2215), Color(0xFF3A1F14), Color(0xFFD4AF37)),
        SnakesTheme("Jungle Emerald", Color(0xFFECFDF5), Color(0xFFA7F3D0), Color(0xFF064E3B), Color(0xFF064E3B), Color(0xFF34D399)),
        SnakesTheme("Midnight Club", Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFFCBD5E1), Color(0xFF020617), Color(0xFF38BDF8)),
    )

    // 8 Classic Ladders (bottom -> top)
    val ladders: Map<Int, Int> = mapOf(
        4 to 25,
        13 to 46,
        33 to 49,
        42 to 63,
        50 to 69,
        62 to 81,
        74 to 92,
        80 to 99,
    )

    // 8 Classic Snakes (head -> tail)
    val snakes: Map<Int, Int> = mapOf(
        27 to 5,
        40 to 3,
        43 to 18,
        54 to 31,
        66 to 45,
        76 to 58,
        89 to 53,
        97 to 61,
    )

    /** Returns fractional (row 0..9 top->bottom, col 0..9 left->right) for square 1..100 in authentic boustrophedon layout */
    fun squareToGrid(square: Int): Pair<Int, Int> {
        val sq = square.coerceIn(1, 100) - 1
        val rowFromBottom = sq / 10
        val row = 9 - rowFromBottom
        val colInRow = sq % 10
        val col = if (rowFromBottom % 2 == 0) colInRow else 9 - colInRow
        return row to col
    }
}

@Composable
fun SnakesLaddersProScreen(
    playerName: String,
    isBangla: Boolean,
    onPlaySound: () -> Unit,
    onPlayCapture: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var vsAi by remember { mutableStateOf(true) }
    var themeIdx by remember { mutableIntStateOf(0) }
    var p1Square by remember { mutableIntStateOf(1) }
    var p2Square by remember { mutableIntStateOf(1) }
    var isP1Turn by remember { mutableStateOf(true) }
    var diceValue by remember { mutableIntStateOf(6) }
    var isAnimating by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf(if (isBangla) "রোল ডাইস চাপুন! ১০০ তে আগে পৌঁছান!" else "Roll the Dice! First to Square 100 wins!") }
    var winner by remember { mutableStateOf<String?>(null) }
    var showRules by remember { mutableStateOf(false) }
    var rewardSent by remember { mutableStateOf(false) }

    // Smooth interpolated glide override when climbing a ladder or sliding down a snake
    var glidePlayerIsP1 by remember { mutableStateOf<Boolean?>(null) }
    var glideFromSq by remember { mutableIntStateOf(1) }
    var glideToSq by remember { mutableIntStateOf(1) }
    val glideAnim = remember { Animatable(1f) }

    val diceRot = remember { Animatable(0f) }
    val diceScale = remember { Animatable(1f) }
    val theme = SnakesBoardConfig.themes[themeIdx]

    fun resetGame() {
        p1Square = 1
        p2Square = 1
        isP1Turn = true
        diceValue = 6
        isAnimating = false
        winner = null
        rewardSent = false
        glidePlayerIsP1 = null
        statusText = if (isBangla) "রোল ডাইস চাপুন! ১০০ তে আগে পৌঁছান!" else "Roll the Dice! First to Square 100 wins!"
    }

    fun executeRoll() {
        if (isAnimating || winner != null) return
        isAnimating = true
        val actingP1 = isP1Turn
        val actorName = if (actingP1) playerName else if (vsAi) "Snake AI" else "Player 2"

        scope.launch {
            onPlaySound()
            diceRot.snapTo(0f)
            diceScale.snapTo(0.84f)
            for (i in 0 until 4) {
                diceValue = (1..6).random()
                diceRot.animateTo((i + 1) * 90f, tween(60))
            }
            diceScale.animateTo(1.14f, tween(80))
            diceScale.animateTo(1f, tween(80))

            val roll = (1..6).random()
            diceValue = roll

            val curSq = if (actingP1) p1Square else p2Square
            val target = curSq + roll

            // Official Exact-100 Rule
            if (target > 100) {
                statusText = "$actorName rolled $roll — Need exact ${100 - curSq} to finish!"
                delay(650L)
                if (roll != 6) isP1Turn = !actingP1
                isAnimating = false
                return@launch
            }

            // Step-by-step animated hopping
            statusText = "$actorName rolled $roll!"
            for (step in (curSq + 1)..target) {
                if (actingP1) p1Square = step else p2Square = step
                onPlaySound()
                delay(110L)
            }

            // Check Ladder Climb or Snake Bite!
            var finalSq = target
            val ladderTop = SnakesBoardConfig.ladders[target]
            val snakeTail = SnakesBoardConfig.snakes[target]

            if (ladderTop != null) {
                statusText = "🪜 LADDER! $actorName climbs $target → $ladderTop!"
                onPlayCapture()
                glidePlayerIsP1 = actingP1
                glideFromSq = target
                glideToSq = ladderTop
                glideAnim.snapTo(0f)
                glideAnim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
                if (actingP1) p1Square = ladderTop else p2Square = ladderTop
                glidePlayerIsP1 = null
                finalSq = ladderTop
            } else if (snakeTail != null) {
                statusText = "🐍 SNAKE BITE! $actorName slides $target → $snakeTail!"
                onPlayCapture()
                glidePlayerIsP1 = actingP1
                glideFromSq = target
                glideToSq = snakeTail
                glideAnim.snapTo(0f)
                glideAnim.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
                if (actingP1) p1Square = snakeTail else p2Square = snakeTail
                glidePlayerIsP1 = null
                finalSq = snakeTail
            }

            if (finalSq == 100) {
                winner = actorName
                statusText = "👑 $actorName reached 100 and WON!"
                if (!rewardSent) {
                    rewardSent = true
                    val humanWon = actingP1 || !vsAi
                    onGameFinished(humanWon, if (humanWon) 500 else 90, if (humanWon) 4 else 0, if (humanWon) 130 else 40)
                }
                isAnimating = false
                return@launch
            }

            if (roll == 6) {
                statusText = "$actorName rolled 6! Bonus Roll!"
            } else {
                isP1Turn = !actingP1
                val nextName = if (isP1Turn) playerName else if (vsAi) "Snake AI" else "Player 2"
                statusText = "$nextName's Turn — Roll the Dice!"
            }
            isAnimating = false
        }
    }

    LaunchedEffect(isP1Turn, vsAi, winner, isAnimating) {
        if (vsAi && !isP1Turn && winner == null && !isAnimating) {
            delay(480L)
            executeRoll()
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
                            .testTag("snakes_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CarromColors.Gold)
                    }
                    Column {
                        Text(
                            text = if (isBangla) "সাপ-লুডো (SNAKES & LADDERS)" else "SNAKES & LADDERS",
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = if (vsAi) "1–100 Classic • vs AI • ${theme.name}" else "1–100 Classic • 2P Local",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.Gold,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { themeIdx = (themeIdx + 1) % SnakesBoardConfig.themes.size },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderGold, CircleShape),
                    ) { Icon(Icons.Default.Palette, contentDescription = "Theme", tint = CarromColors.Gold, modifier = Modifier.size(18.dp)) }
                    IconButton(
                        onClick = { showRules = true },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) { Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Rules", tint = CarromColors.Sky, modifier = Modifier.size(18.dp)) }
                    IconButton(
                        onClick = { resetGame() },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) { Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = CarromColors.TextPrimary, modifier = Modifier.size(18.dp)) }
                }
            }

            // 2. Mode & Live Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (vsAi) CarromColors.Gold else CarromColors.SurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.clickable {
                        if (!isAnimating) {
                            vsAi = !vsAi
                            resetGame()
                        }
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(if (vsAi) Icons.Default.SmartToy else Icons.Default.People, contentDescription = null, tint = if (vsAi) CarromColors.OnAccent else CarromColors.TextPrimary, modifier = Modifier.size(14.dp))
                        Text(if (vsAi) "vs AI" else "2P Local", style = MaterialTheme.typography.labelSmall, color = if (vsAi) CarromColors.OnAccent else CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = CarromColors.SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).border(1.dp, CarromColors.BorderGold, RoundedCornerShape(12.dp)),
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = CarromColors.GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }

            // 3. AUTHENTIC 10x10 (1..100) SNAKES & LADDERS CANVAS BOARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.frameOuter)
                    .border(2.5.dp, theme.frameAccent, RoundedCornerShape(18.dp))
                    .padding(6.dp),
            ) {
                val numberPaint = remember(theme) {
                    android.graphics.Paint().apply {
                        isAntiAlias = true
                        textSize = 22f
                        isFakeBoldText = true
                        color = android.graphics.Color.argb(
                            185,
                            (theme.textCol.red * 255).toInt(),
                            (theme.textCol.green * 255).toInt(),
                            (theme.textCol.blue * 255).toInt(),
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("snakes_10x10_board"),
                ) {
                    val cell = size.width / 10f
                    fun squareCenter(sq: Int): Offset {
                        val (r, c) = SnakesBoardConfig.squareToGrid(sq)
                        return Offset((c + 0.5f) * cell, (r + 0.5f) * cell)
                    }

                    // Draw 100 checkerboard squares with numbers
                    for (sq in 1..100) {
                        val (r, c) = SnakesBoardConfig.squareToGrid(sq)
                        val isEven = (r + c) % 2 == 0
                        val bg = when {
                            sq == 100 -> Color(0xFFFACC15)
                            sq in SnakesBoardConfig.ladders -> Color(0xFF10B981).copy(alpha = 0.28f)
                            sq in SnakesBoardConfig.snakes -> Color(0xFFE11D48).copy(alpha = 0.24f)
                            isEven -> theme.tileA
                            else -> theme.tileB
                        }
                        drawRect(color = bg, topLeft = Offset(c * cell, r * cell), size = Size(cell, cell))
                        drawRect(color = Color.Black.copy(alpha = 0.14f), topLeft = Offset(c * cell, r * cell), size = Size(cell, cell), style = Stroke(width = 1f))
                        drawContext.canvas.nativeCanvas.drawText(
                            sq.toString(),
                            c * cell + 5f,
                            r * cell + cell * 0.36f,
                            numberPaint,
                        )
                    }

                    // Draw 8 Wooden Ladders with Side Rails & Rungs
                    SnakesBoardConfig.ladders.forEach { (startSq, endSq) ->
                        drawWoodenLadder(squareCenter(startSq), squareCenter(endSq), cell * 0.22f)
                    }

                    // Draw 8 Hand-Crafted Winding Snakes with Eyes & Tongues
                    val snakeColors = listOf(
                        Color(0xFFDC2626), Color(0xFF9333EA), Color(0xFFEA580C), Color(0xFF059669),
                        Color(0xFFDB2777), Color(0xFF0284C7), Color(0xFFB91C1C), Color(0xFF7C3AED),
                    )
                    SnakesBoardConfig.snakes.entries.forEachIndexed { idx, (headSq, tailSq) ->
                        drawCurvedSnake(
                            head = squareCenter(headSq),
                            tail = squareCenter(tailSq),
                            bodyColor = snakeColors[idx % snakeColors.size],
                            widthPx = cell * 0.22f,
                            curveSign = if (idx % 2 == 0) 1f else -1f,
                        )
                    }

                    // Compute smooth positions for P1 & P2 tokens
                    fun tokenPos(isP1: Boolean, sq: Int): Offset {
                        val base = if (glidePlayerIsP1 == isP1) {
                            val a = squareCenter(glideFromSq)
                            val b = squareCenter(glideToSq)
                            val t = glideAnim.value
                            Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                        } else {
                            squareCenter(sq)
                        }
                        val overlap = p1Square == p2Square && glidePlayerIsP1 == null
                        return if (overlap) {
                            if (isP1) base - Offset(cell * 0.18f, 0f) else base + Offset(cell * 0.18f, 0f)
                        } else base
                    }

                    // Draw Player 1 Token (Sapphire/Gold)
                    val p1Pos = tokenPos(true, p1Square)
                    drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = cell * 0.32f, center = p1Pos + Offset(0f, 3f))
                    drawCircle(color = Color.White, radius = cell * 0.32f, center = p1Pos)
                    drawCircle(color = Color(0xFF0284C7), radius = cell * 0.25f, center = p1Pos)
                    drawCircle(color = Color(0xFFBAE6FD), radius = cell * 0.09f, center = p1Pos - Offset(cell * 0.07f, cell * 0.07f))

                    // Draw Player 2 / AI Token (Crimson/Rose)
                    val p2Pos = tokenPos(false, p2Square)
                    drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = cell * 0.32f, center = p2Pos + Offset(0f, 3f))
                    drawCircle(color = Color.White, radius = cell * 0.32f, center = p2Pos)
                    drawCircle(color = Color(0xFFE11D48), radius = cell * 0.25f, center = p2Pos)
                    drawCircle(color = Color(0xFFFECDD3), radius = cell * 0.09f, center = p2Pos - Offset(cell * 0.07f, cell * 0.07f))
                }
            }

            // 4. Bottom Score & 3D Dice Roll Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clubCardSurface(shape = RoundedCornerShape(20.dp), highlightBorder = (isP1Turn || !vsAi) && !isAnimating)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(11.dp).clip(CircleShape).background(Color(0xFF0284C7)).border(1.dp, Color.White, CircleShape))
                        Text("$playerName: #$p1Square", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(11.dp).clip(CircleShape).background(Color(0xFFE11D48)).border(1.dp, Color.White, CircleShape))
                        Text("${if (vsAi) "AI" else "Player 2"}: #$p2Square", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextSecondary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnimatedPipDice(
                        value = diceValue,
                        accentColor = if (isP1Turn) Color(0xFF0284C7) else Color(0xFFE11D48),
                        rotationDeg = diceRot.value,
                        scale = diceScale.value,
                        enabled = (isP1Turn || !vsAi) && !isAnimating && winner == null,
                        onClick = { executeRoll() },
                    )
                    Button(
                        onClick = { executeRoll() },
                        enabled = (isP1Turn || !vsAi) && !isAnimating && winner == null,
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.height(48.dp).testTag("snakes_roll_button"),
                    ) {
                        Text(if (isBangla) "রোল" else "ROLL", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Victory Overlay
        AnimatedVisibility(
            visible = winner != null,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(180)),
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                if (winner == playerName) VictoryConfettiLayer(isVictory = true, modifier = Modifier.fillMaxSize())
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
                        text = "Winner: ${winner.orEmpty()}!",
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
            title = { Text(if (isBangla) "সাপ-লুডো খেলার নিয়ম" else "Snakes & Ladders Rules", color = CarromColors.Gold) },
            text = {
                Text(
                    text = "• Both players start at Square 1 and race to Square 100.\n" +
                        "• Roll the dice and hop forward step-by-step.\n" +
                        "• Land on the base of a Ladder to climb straight up!\n" +
                        "• Land on a Snake's head to slide down to its tail!\n" +
                        "• Rolling a 6 awards an immediate Bonus Roll.\n" +
                        "• Exact Finish Rule: You must roll the exact number needed to land on 100!",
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

private fun DrawScope.drawWoodenLadder(start: Offset, end: Offset, halfWidth: Float) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len * halfWidth
    val ny = dx / len * halfWidth

    val railColor = Color(0xFF92400E)
    val railHighlight = Color(0xFFF59E0B)

    // Left & Right wooden rails
    drawLine(railColor, start + Offset(nx, ny), end + Offset(nx, ny), strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawLine(railColor, start - Offset(nx, ny), end - Offset(nx, ny), strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawLine(railHighlight, start + Offset(nx, ny), end + Offset(nx, ny), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(railHighlight, start - Offset(nx, ny), end - Offset(nx, ny), strokeWidth = 2f, cap = StrokeCap.Round)

    // Rungs
    val rungs = (len / 24f).toInt().coerceIn(3, 10)
    for (i in 1 until rungs) {
        val t = i.toFloat() / rungs
        val cx = start.x + dx * t
        val cy = start.y + dy * t
        drawLine(railColor, Offset(cx + nx, cy + ny), Offset(cx - nx, cy - ny), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(railHighlight, Offset(cx + nx, cy + ny), Offset(cx - nx, cy - ny), strokeWidth = 1.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCurvedSnake(
    head: Offset,
    tail: Offset,
    bodyColor: Color,
    widthPx: Float,
    curveSign: Float,
) {
    val dx = tail.x - head.x
    val dy = tail.y - head.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val perpX = -dy / len * (len * 0.24f) * curveSign
    val perpY = dx / len * (len * 0.24f) * curveSign

    val c1 = Offset(head.x + dx * 0.33f + perpX, head.y + dy * 0.33f + perpY)
    val c2 = Offset(head.x + dx * 0.67f - perpX, head.y + dy * 0.67f - perpY)

    val path = Path().apply {
        moveTo(head.x, head.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tail.x, tail.y)
    }
    // Shadow
    drawPath(path, Color.Black.copy(alpha = 0.22f), style = Stroke(width = widthPx + 3f, cap = StrokeCap.Round))
    // Outer body
    drawPath(path, bodyColor, style = Stroke(width = widthPx, cap = StrokeCap.Round))
    // Inner golden belly stripe
    drawPath(path, Color(0xFFFEF08A).copy(alpha = 0.55f), style = Stroke(width = widthPx * 0.32f, cap = StrokeCap.Round))

    // Snake Head + Eyes + Forked Tongue
    drawCircle(color = bodyColor, radius = widthPx * 0.82f, center = head)
    drawCircle(color = Color.White, radius = widthPx * 0.26f, center = head + Offset(-widthPx * 0.28f, -widthPx * 0.16f))
    drawCircle(color = Color.White, radius = widthPx * 0.26f, center = head + Offset(widthPx * 0.28f, -widthPx * 0.16f))
    drawCircle(color = Color.Black, radius = widthPx * 0.12f, center = head + Offset(-widthPx * 0.28f, -widthPx * 0.16f))
    drawCircle(color = Color.Black, radius = widthPx * 0.12f, center = head + Offset(widthPx * 0.28f, -widthPx * 0.16f))
    // Tiny forked tongue
    drawLine(Color(0xFFFF2E63), head - Offset(0f, widthPx * 0.7f), head - Offset(0f, widthPx * 1.25f), strokeWidth = 2.2f, cap = StrokeCap.Round)
}

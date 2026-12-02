package com.example.games.classic

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carrom.ui.components.VictoryConfettiLayer
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubBackground
import com.example.carrom.ui.theme.clubCardSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

enum class OfflineBonusGame {
    ROYAL_CHESS,
    LUDO_ROYAL,
    SHOLO_GUTI,
    SNAKES_LADDERS,
    CHECKERS_PRO,
    CONNECT_FOUR,
}

private data class CheckersBoardTheme(
    val name: String,
    val frameOuter: Color,
    val frameAccent: Color,
    val lightSq: Color,
    val darkSq: Color,
    val p1Top: Color,
    val p1Edge: Color,
    val p2Top: Color,
    val p2Edge: Color,
)

private val checkersThemes = listOf(
    CheckersBoardTheme("Royal Mahogany", Color(0xFF2B140A), Color(0xFFD4AF37), Color(0xFFF3DEC0), Color(0xFF5D2E18), Color(0xFFFACC15), Color(0xFFB45309), Color(0xFFE11D48), Color(0xFF881337)),
    CheckersBoardTheme("Emerald Club", Color(0xFF042F2E), Color(0xFF34D399), Color(0xFFECFDF5), Color(0xFF0F766E), Color(0xFFFDE047), Color(0xFFCA8A04), Color(0xFFFB7185), Color(0xFF9F1239)),
    CheckersBoardTheme("Obsidian Gold", Color(0xFF020617), Color(0xFF38BDF8), Color(0xFF334155), Color(0xFF0F172A), Color(0xFF38BDF8), Color(0xFF0369A1), Color(0xFFF59E0B), Color(0xFF92400E)),
)

// ============================================================================
// 1. CHECKERS PRO (3 Luxury Themes, Smooth Glide/Jump Arc, Engraved 3D Discs, Undo, Multi-Jump)
// ============================================================================

@Composable
fun CheckersProScreen(
    playerName: String,
    isBangla: Boolean,
    onPlaySound: () -> Unit,
    onPlayCapture: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    fun freshBoard(): List<List<Int>> = List(8) { r ->
        List(8) { c ->
            when {
                (r + c) % 2 == 1 && r < 3 -> -1
                (r + c) % 2 == 1 && r > 4 -> 1
                else -> 0
            }
        }
    }

    val scope = rememberCoroutineScope()
    var board by remember { mutableStateOf(freshBoard()) }
    var history by remember { mutableStateOf(listOf<Pair<List<List<Int>>, Boolean>>()) }
    var isPlayerTurn by remember { mutableStateOf(true) }
    var vsAi by remember { mutableStateOf(true) }
    var themeIdx by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var chainSquare by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var winner by remember { mutableStateOf<String?>(null) }
    var showRules by remember { mutableStateOf(false) }

    val theme = checkersThemes[themeIdx]

    data class CheckerMove(val fr: Int, val fc: Int, val tr: Int, val tc: Int, val capR: Int? = null, val capC: Int? = null)

    var animatingMove by remember { mutableStateOf<Pair<CheckerMove, Int>?>(null) }
    val slideAnim = remember { Animatable(1f) }

    fun resetCheckers() {
        board = freshBoard()
        history = emptyList()
        isPlayerTurn = true
        selected = null
        chainSquare = null
        winner = null
        animatingMove = null
    }

    fun legalMovesFor(b: List<List<Int>>, forPlayer: Boolean, onlyFrom: Pair<Int, Int>? = null): List<CheckerMove> {
        val jumps = mutableListOf<CheckerMove>()
        val steps = mutableListOf<CheckerMove>()
        for (r in 0..7) {
            for (c in 0..7) {
                if (onlyFrom != null && (r != onlyFrom.first || c != onlyFrom.second)) continue
                val v = b[r][c]
                if (forPlayer && v <= 0) continue
                if (!forPlayer && v >= 0) continue
                val dirs = when {
                    abs(v) == 2 -> listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
                    forPlayer -> listOf(-1 to -1, -1 to 1)
                    else -> listOf(1 to -1, 1 to 1)
                }
                for ((dr, dc) in dirs) {
                    val nr = r + dr
                    val nc = c + dc
                    if (onlyFrom == null && nr in 0..7 && nc in 0..7 && b[nr][nc] == 0) {
                        steps.add(CheckerMove(r, c, nr, nc))
                    }
                    val jr = r + dr * 2
                    val jc = c + dc * 2
                    if (jr in 0..7 && jc in 0..7 && b[jr][jc] == 0) {
                        val mid = b[nr][nc]
                        if ((forPlayer && mid < 0) || (!forPlayer && mid > 0)) {
                            jumps.add(CheckerMove(r, c, jr, jc, nr, nc))
                        }
                    }
                }
            }
        }
        return if (jumps.isNotEmpty() || onlyFrom != null) jumps else steps
    }

    fun applyCheckerMove(m: CheckerMove) {
        history = history + (board to isPlayerTurn)
        val grid = board.map { it.toMutableList() }.toMutableList()
        var piece = grid[m.fr][m.fc]
        grid[m.fr][m.fc] = 0
        val wasCapture = m.capR != null && m.capC != null
        if (wasCapture) {
            grid[m.capR!!][m.capC!!] = 0
            onPlayCapture()
        } else {
            onPlaySound()
        }
        val crownedNow = (piece == 1 && m.tr == 0) || (piece == -1 && m.tr == 7)
        if (piece == 1 && m.tr == 0) piece = 2
        if (piece == -1 && m.tr == 7) piece = -2
        grid[m.tr][m.tc] = piece
        val nextBoard = grid.map { it.toList() }
        board = nextBoard

        animatingMove = m to piece
        scope.launch {
            slideAnim.snapTo(0f)
            slideAnim.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
            animatingMove = null
        }

        // Official Multi-Jump Chain Capture Rule!
        if (wasCapture && !crownedNow) {
            val chainJumps = legalMovesFor(nextBoard, isPlayerTurn, onlyFrom = m.tr to m.tc)
            if (chainJumps.isNotEmpty()) {
                chainSquare = m.tr to m.tc
                selected = m.tr to m.tc
                return
            }
        }

        chainSquare = null
        selected = null
        val nextIsPlayer = !isPlayerTurn
        val nextMoves = legalMovesFor(nextBoard, nextIsPlayer)
        if (nextMoves.isEmpty()) {
            val playerWon = isPlayerTurn
            winner = if (playerWon) playerName else if (vsAi) "Checkers AI" else "Player 2"
            onGameFinished(playerWon || !vsAi, if (playerWon) 450 else 80, if (playerWon) 3 else 0, if (playerWon) 120 else 35)
        } else {
            isPlayerTurn = nextIsPlayer
        }
    }

    val allMoves = remember(board, isPlayerTurn, chainSquare, winner) {
        if (winner == null) legalMovesFor(board, isPlayerTurn, chainSquare) else emptyList()
    }
    val selectedMoves = remember(selected, allMoves) {
        val s = selected ?: return@remember emptyList()
        allMoves.filter { it.fr == s.first && it.fc == s.second }
    }
    val p1Count = remember(board) { board.sumOf { row -> row.count { it > 0 } } }
    val p2Count = remember(board) { board.sumOf { row -> row.count { it < 0 } } }

    LaunchedEffect(isPlayerTurn, winner, board, vsAi, chainSquare) {
        if (vsAi && !isPlayerTurn && winner == null) {
            delay(400L)
            val aiMoves = legalMovesFor(board, false, chainSquare)
            if (aiMoves.isNotEmpty()) {
                val chosen = aiMoves.maxByOrNull { (if (it.capR != null) 140 else 0) + it.tr * 6 } ?: aiMoves.random()
                applyCheckerMove(chosen)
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
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            BonusTopBar(
                title = if (isBangla) "চেকার্স প্রো (CHECKERS)" else "CHECKERS PRO",
                subtitle = "${if (vsAi) "vs AI" else "2P Local"} • ${theme.name}",
                vsAi = vsAi,
                onToggleMode = {
                    vsAi = !vsAi
                    resetCheckers()
                },
                onCycleTheme = { themeIdx = (themeIdx + 1) % checkersThemes.size },
                onShowRules = { showRules = true },
                onBack = onBack,
                onRestart = { resetCheckers() },
            )

            // Live Score & Turn Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clubCardSurface(shape = RoundedCornerShape(14.dp), highlightBorder = chainSquare != null)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(13.dp).clip(CircleShape).background(theme.p1Top).border(1.5.dp, Color.White, CircleShape))
                    Text("$p1Count", style = MaterialTheme.typography.labelLarge.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
                }
                Text(
                    text = when {
                        chainSquare != null -> "🔥 MULTI-JUMP! Capture again!"
                        isPlayerTurn -> if (isBangla) "$playerName-এর চাল" else "$playerName's Turn"
                        vsAi -> "AI Thinking..."
                        else -> "Player 2's Turn"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = CarromColors.GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("$p2Count", style = MaterialTheme.typography.labelLarge.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
                    Box(Modifier.size(13.dp).clip(CircleShape).background(theme.p2Top).border(1.5.dp, Color.White, CircleShape))
                }
            }

            // Luxury Framed 8x8 Checkers Board + Smooth Animated Piece Glide Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.frameOuter)
                    .border(2.5.dp, theme.frameAccent, RoundedCornerShape(18.dp))
                    .padding(7.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))) {
                    for (r in 0..7) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            for (c in 0..7) {
                                val v = board[r][c]
                                val dark = (r + c) % 2 == 1
                                val isSel = selected == (r to c)
                                val moveTarget = selectedMoves.firstOrNull { it.tr == r && it.tc == c }
                                val isHiddenAnim = animatingMove?.first?.let { it.tr == r && it.tc == c } == true && slideAnim.value < 1f
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(
                                            when {
                                                isSel -> Color(0xFFF59E0B).copy(alpha = 0.68f)
                                                moveTarget != null -> Color(0xFF10B981).copy(alpha = 0.45f)
                                                dark -> theme.darkSq
                                                else -> theme.lightSq
                                            }
                                        )
                                        .clickable(enabled = winner == null && (!vsAi || isPlayerTurn)) {
                                            if (moveTarget != null) {
                                                applyCheckerMove(moveTarget)
                                            } else if (chainSquare == null && ((isPlayerTurn && v > 0) || (!isPlayerTurn && v < 0))) {
                                                selected = r to c
                                                onPlaySound()
                                            } else if (chainSquare == null) {
                                                selected = null
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (moveTarget != null) {
                                        Box(Modifier.size(14.dp).clip(CircleShape).background(Color(0xFF10B981)).border(2.dp, Color.White, CircleShape))
                                    }
                                    if (v != 0 && !isHiddenAnim) {
                                        val isP1 = v > 0
                                        val isKing = abs(v) == 2
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize(0.8f)
                                                .graphicsLayer {
                                                    scaleX = if (isSel) 1.14f else 1f
                                                    scaleY = if (isSel) 1.14f else 1f
                                                    shadowElevation = if (isSel) 10f else 4f
                                                }
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.radialGradient(
                                                        if (isP1) listOf(Color(0xFFFEF08A), theme.p1Top, theme.p1Edge)
                                                        else listOf(Color(0xFFFDA4AF), theme.p2Top, theme.p2Edge)
                                                    )
                                                )
                                                .border(2.2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            // Concentric carved inner wooden groove ring
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize(0.68f)
                                                    .clip(CircleShape)
                                                    .border(1.4.dp, Color.White.copy(alpha = 0.42f), CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (isKing) Text("♛", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Animated Gliding / Parabolic Jumping Checker Disc Overlay
                val anim = animatingMove
                if (anim != null && slideAnim.value < 1f) {
                    val (mv, pieceVal) = anim
                    val t = slideAnim.value
                    val lift = if (mv.capR != null) sin(t * PI).toFloat() else sin(t * PI).toFloat() * 0.35f
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cell = size.width / 8f
                        val cx = (mv.fc + (mv.tc - mv.fc) * t + 0.5f) * cell
                        val cy = (mv.fr + (mv.tr - mv.fr) * t + 0.5f) * cell - lift * cell * 0.45f
                        val rad = cell * (0.38f + lift * 0.08f)
                        val fill = if (pieceVal > 0) theme.p1Top else theme.p2Top
                        drawCircle(Color.Black.copy(alpha = 0.34f), radius = rad, center = Offset(cx, (mv.fr + (mv.tr - mv.fr) * t + 0.5f) * cell + 4f))
                        drawCircle(fill, radius = rad, center = Offset(cx, cy))
                        drawCircle(Color.White, radius = rad, center = Offset(cx, cy), style = Stroke(width = 3f))
                    }
                }
            }

            // Bottom Undo & Theme Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (history.isNotEmpty() && winner == null) {
                            val steps = if (vsAi && history.size >= 2) 2 else 1
                            val idx = (history.size - steps).coerceAtLeast(0)
                            val (prevBoard, prevTurn) = history[idx]
                            board = prevBoard
                            isPlayerTurn = prevTurn
                            history = history.take(idx)
                            selected = null
                            chainSquare = null
                        }
                    },
                    enabled = history.isNotEmpty() && winner == null,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isBangla) "আনডু" else "Undo", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { themeIdx = (themeIdx + 1) % checkersThemes.size },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(theme.name, color = CarromColors.GoldBright, maxLines = 1)
                }
            }
        }

        winner?.let { w ->
            BonusVictoryOverlay(
                winnerName = w,
                showConfetti = w == playerName,
                onReplay = { resetCheckers() },
                onHome = onBack,
            )
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Official Checkers Rules", color = CarromColors.Gold) },
            text = {
                Text(
                    text = "• Move diagonally forward onto dark squares.\n" +
                        "• Mandatory Capture: If you can jump over an opponent's piece, you MUST jump!\n" +
                        "• Multi-Jump Chain: After capturing, if the same piece can capture again, continue jumping immediately.\n" +
                        "• King Promotion (♛): Reach the far back row to become a King that moves and captures in all 4 diagonal directions.",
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

private data class ConnectFourTheme(
    val name: String,
    val cabinetTop: Color,
    val cabinetBottom: Color,
    val borderColor: Color,
    val holeColor: Color,
    val p1Color: Color,
    val p2Color: Color,
)

private val connectFourThemes = listOf(
    ConnectFourTheme("Royal Cobalt", Color(0xFF1E40AF), Color(0xFF0F2557), Color(0xFFD4AF37), Color(0xFF050B18), Color(0xFFFACC15), Color(0xFFFB7185)),
    ConnectFourTheme("Emerald Casino", Color(0xFF065F46), Color(0xFF022C22), Color(0xFF34D399), Color(0xFF031511), Color(0xFFFDE047), Color(0xFFF97316)),
    ConnectFourTheme("Obsidian Neon", Color(0xFF1E293B), Color(0xFF090D1A), Color(0xFF38BDF8), Color(0xFF020617), Color(0xFF38BDF8), Color(0xFFEC4899)),
)

// ============================================================================
// 2. CONNECT FOUR PRO (True Top-to-Bottom Gravity Drop Physics, 3 Themes, Undo, Win Streak)
// ============================================================================

@Composable
fun ConnectFourProScreen(
    playerName: String,
    isBangla: Boolean,
    onPlaySound: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val rows = 6
    val cols = 7
    val scope = rememberCoroutineScope()
    var grid by remember { mutableStateOf(List(rows) { List(cols) { 0 } }) }
    var history by remember { mutableStateOf(listOf<Pair<List<List<Int>>, Boolean>>()) }
    var isPlayerTurn by remember { mutableStateOf(true) }
    var vsAi by remember { mutableStateOf(true) }
    var themeIdx by remember { mutableIntStateOf(0) }
    var winner by remember { mutableStateOf<String?>(null) }
    var winningCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var winStreak by remember { mutableIntStateOf(0) }
    var showRules by remember { mutableStateOf(false) }

    // True Top-to-Bottom Gravity Drop State (col, targetRow, playerValue)
    var droppingDisc by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    val dropRowAnim = remember { Animatable(0f) }

    val theme = connectFourThemes[themeIdx]

    fun resetBoard() {
        grid = List(rows) { List(cols) { 0 } }
        history = emptyList()
        isPlayerTurn = true
        winner = null
        winningCells = emptySet()
        droppingDisc = null
    }

    fun findWinningCells(g: List<List<Int>>, p: Int): Set<Pair<Int, Int>> {
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (g[r][c] != p) continue
                for ((dr, dc) in dirs) {
                    val line = (0..3).map { k -> (r + dr * k) to (c + dc * k) }
                    if (line.all { (rr, cc) -> rr in 0 until rows && cc in 0 until cols && g[rr][cc] == p }) {
                        return line.toSet()
                    }
                }
            }
        }
        return emptySet()
    }

    fun dropInColumn(col: Int, player: Int): Boolean {
        if (winner != null || droppingDisc != null) return false
        val targetRow = (rows - 1 downTo 0).firstOrNull { grid[it][col] == 0 } ?: return false
        history = history + (grid to isPlayerTurn)
        droppingDisc = Triple(col, targetRow, player)

        scope.launch {
            dropRowAnim.snapTo(-0.8f)
            dropRowAnim.animateTo(
                targetValue = targetRow.toFloat(),
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 240f),
            )
            val next = grid.map { it.toMutableList() }.toMutableList()
            next[targetRow][col] = player
            val finalized = next.map { it.toList() }
            grid = finalized
            droppingDisc = null
            onPlaySound()

            val winSet = findWinningCells(finalized, player)
            if (winSet.isNotEmpty()) {
                winningCells = winSet
                val p1Won = player == 1
                if (p1Won) winStreak++ else winStreak = 0
                winner = if (p1Won) playerName else if (vsAi) "Connect AI" else "Player 2"
                onGameFinished(p1Won || !vsAi, if (p1Won) 420 else 75, if (p1Won) 3 else 0, if (p1Won) 115 else 35)
            } else if (finalized[0].all { it != 0 }) {
                winner = "Draw Match"
                onGameFinished(true, 160, 1, 55)
            } else {
                isPlayerTurn = !isPlayerTurn
            }
        }
        return true
    }

    LaunchedEffect(isPlayerTurn, winner, grid, vsAi, droppingDisc) {
        if (vsAi && !isPlayerTurn && winner == null && droppingDisc == null) {
            delay(360L)
            val validCols = (0 until cols).filter { grid[0][it] == 0 }
            if (validCols.isNotEmpty()) {
                val winCol = validCols.firstOrNull { col ->
                    val r = (rows - 1 downTo 0).first { grid[it][col] == 0 }
                    val copy = grid.map { it.toMutableList() }.toMutableList()
                    copy[r][col] = 2
                    findWinningCells(copy, 2).isNotEmpty()
                }
                val blockCol = validCols.firstOrNull { col ->
                    val r = (rows - 1 downTo 0).first { grid[it][col] == 0 }
                    val copy = grid.map { it.toMutableList() }.toMutableList()
                    copy[r][col] = 1
                    findWinningCells(copy, 1).isNotEmpty()
                }
                val chosen = winCol ?: blockCol ?: validCols.minByOrNull { abs(it - 3) } ?: validCols.random()
                dropInColumn(chosen, 2)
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
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            BonusTopBar(
                title = if (isBangla) "কানেক্ট ফোর প্রো" else "CONNECT FOUR PRO",
                subtitle = "${if (vsAi) "vs AI" else "2P Local"} • ${theme.name}",
                vsAi = vsAi,
                onToggleMode = {
                    vsAi = !vsAi
                    resetBoard()
                },
                onCycleTheme = { themeIdx = (themeIdx + 1) % connectFourThemes.size },
                onShowRules = { showRules = true },
                onBack = onBack,
                onRestart = { resetBoard() },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clubCardSurface(shape = RoundedCornerShape(14.dp), highlightBorder = true)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = when {
                        isPlayerTurn -> if (isBangla) "$playerName-এর চাল • কলাম ট্যাপ করুন" else "$playerName's Turn — Tap Column!"
                        vsAi -> "AI dropping disc..."
                        else -> "Player 2's Turn — Tap Column!"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = CarromColors.GoldBright,
                    fontWeight = FontWeight.Bold,
                )
                if (winStreak > 0) {
                    Surface(color = CarromColors.Amber.copy(alpha = 0.22f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "🔥 $winStreak",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                            color = CarromColors.Amber,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Column Tap Indicator Strip + 6x7 Cabinet Board with Real Falling Disc Overlay
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (c in 0 until cols) {
                        val open = grid[0][c] == 0 && winner == null && droppingDisc == null && (!vsAi || isPlayerTurn)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (open) (if (isPlayerTurn) theme.p1Color else theme.p2Color).copy(alpha = 0.22f) else Color.Transparent)
                                .clickable(enabled = open) { dropInColumn(c, if (isPlayerTurn) 1 else 2) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (open) {
                                Text("▼", fontSize = 11.sp, color = if (isPlayerTurn) theme.p1Color else theme.p2Color, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(7f / 6f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(theme.cabinetTop, theme.cabinetBottom)))
                        .border(2.5.dp, theme.borderColor, RoundedCornerShape(22.dp))
                        .padding(10.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                for (c in 0 until cols) {
                                    val cell = grid[r][c]
                                    val isWinCell = (r to c) in winningCells
                                    val canDrop = winner == null && droppingDisc == null && (!vsAi || isPlayerTurn)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(if (isWinCell) Color(0xFF10B981) else theme.holeColor)
                                            .clickable(enabled = canDrop) { dropInColumn(c, if (isPlayerTurn) 1 else 2) }
                                            .padding(3.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (cell != 0) {
                                            val discColor = if (cell == 1) theme.p1Color else theme.p2Color
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.radialGradient(
                                                            listOf(Color.White.copy(alpha = 0.72f), discColor, discColor.copy(alpha = 0.75f))
                                                        )
                                                    )
                                                    .border(
                                                        width = if (isWinCell) 3.dp else 1.8.dp,
                                                        color = if (isWinCell) Color.White else Color.White.copy(alpha = 0.55f),
                                                        shape = CircleShape,
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live Falling Gravity Disc Canvas Overlay!
                    val drop = droppingDisc
                    if (drop != null) {
                        val (dCol, _, dPlayer) = drop
                        val discColor = if (dPlayer == 1) theme.p1Color else theme.p2Color
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cw = size.width / cols
                            val ch = size.height / rows
                            val cx = (dCol + 0.5f) * cw
                            val cy = (dropRowAnim.value + 0.5f) * ch
                            val rad = minOf(cw, ch) * 0.42f
                            drawCircle(discColor, radius = rad, center = Offset(cx, cy))
                            drawCircle(Color.White.copy(alpha = 0.7f), radius = rad, center = Offset(cx, cy), style = Stroke(width = 2.6f))
                            drawCircle(Color.White.copy(alpha = 0.5f), radius = rad * 0.3f, center = Offset(cx - rad * 0.25f, cy - rad * 0.25f))
                        }
                    }
                }
            }

            // Bottom Undo & Theme Bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        if (history.isNotEmpty() && winner == null && droppingDisc == null) {
                            val steps = if (vsAi && history.size >= 2) 2 else 1
                            val idx = (history.size - steps).coerceAtLeast(0)
                            val (prevGrid, prevTurn) = history[idx]
                            grid = prevGrid
                            isPlayerTurn = prevTurn
                            history = history.take(idx)
                        }
                    },
                    enabled = history.isNotEmpty() && winner == null && droppingDisc == null,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isBangla) "আনডু" else "Undo", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { themeIdx = (themeIdx + 1) % connectFourThemes.size },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(theme.name, color = CarromColors.GoldBright, maxLines = 1)
                }
            }
        }

        winner?.let { w ->
            BonusVictoryOverlay(
                winnerName = w,
                showConfetti = w == playerName,
                onReplay = { resetBoard() },
                onHome = onBack,
            )
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Connect Four Rules", color = CarromColors.Gold) },
            text = {
                Text(
                    text = "• Take turns dropping discs into any of the 7 vertical columns.\n" +
                        "• Discs fall by gravity with bounce physics into the lowest open slot.\n" +
                        "• Connect 4 of your colored discs horizontally, vertically, or diagonally to win!",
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

@Composable
private fun BonusTopBar(
    title: String,
    subtitle: String,
    vsAi: Boolean,
    onToggleMode: () -> Unit,
    onCycleTheme: () -> Unit,
    onShowRules: () -> Unit,
    onBack: () -> Unit,
    onRestart: () -> Unit,
) {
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
                    .border(1.dp, CarromColors.BorderGold, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CarromColors.Gold)
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = CarromColors.TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CarromColors.Gold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = onToggleMode,
                modifier = Modifier.size(36.dp).clip(CircleShape).background(CarromColors.Gold.copy(alpha = 0.2f)).border(1.dp, CarromColors.Gold, CircleShape),
            ) {
                Icon(if (vsAi) Icons.Default.SmartToy else Icons.Default.People, contentDescription = "Switch Mode", tint = CarromColors.GoldBright, modifier = Modifier.size(17.dp))
            }
            IconButton(
                onClick = onCycleTheme,
                modifier = Modifier.size(36.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderGold, CircleShape),
            ) {
                Icon(Icons.Default.Palette, contentDescription = "Board Theme", tint = CarromColors.Gold, modifier = Modifier.size(17.dp))
            }
            IconButton(
                onClick = onShowRules,
                modifier = Modifier.size(36.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Rules", tint = CarromColors.Sky, modifier = Modifier.size(17.dp))
            }
            IconButton(
                onClick = onRestart,
                modifier = Modifier.size(36.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = CarromColors.TextPrimary, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun BonusVictoryOverlay(
    winnerName: String,
    showConfetti: Boolean,
    onReplay: () -> Unit,
    onHome: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center,
    ) {
        if (showConfetti) VictoryConfettiLayer(isVictory = true, modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CarromColors.GoldBright, modifier = Modifier.size(46.dp))
            Text(
                text = "Winner: $winnerName",
                style = MaterialTheme.typography.headlineSmall,
                color = CarromColors.GoldBright,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Coins, Diamonds & XP credited to your offline Carrom Pro profile!",
                style = MaterialTheme.typography.bodySmall,
                color = CarromColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onHome, modifier = Modifier.weight(1f)) { Text("Home", color = CarromColors.TextPrimary) }
                Button(
                    onClick = onReplay,
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                    modifier = Modifier.weight(1f),
                ) { Text("Rematch", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

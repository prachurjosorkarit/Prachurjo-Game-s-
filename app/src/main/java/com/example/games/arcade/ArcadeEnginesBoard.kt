package com.example.games.arcade

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.Flag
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
// ENGINE 1: TIC-TAC-TOE & GOMOKU STRATEGY (3x3 up to 7x7, AI & 2P)
// ============================================================================
@Composable
fun TicTacGomokuEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val n = spec.boardSize.coerceIn(3, 7)
    val winLen = when {
        spec.variant == 3 -> 5
        spec.variant == 2 || n >= 5 -> 4
        else -> 3
    }
    var vsAi by remember(resetKey) { mutableStateOf(true) }
    var board by remember(resetKey, n) { mutableStateOf(List(n * n) { 0 }) }
    var turn by remember(resetKey) { mutableIntStateOf(1) }
    var winCells by remember(resetKey) { mutableStateOf<Set<Int>>(emptySet()) }
    var finished by remember(resetKey) { mutableStateOf(false) }

    fun findLine(b: List<Int>, player: Int): Set<Int> {
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (b[r * n + c] != player) continue
                for ((dr, dc) in dirs) {
                    val cells = (0 until winLen).map { k -> (r + dr * k) to (c + dc * k) }
                    if (cells.all { (rr, cc) -> rr in 0 until n && cc in 0 until n && b[rr * n + cc] == player }) {
                        return cells.map { (rr, cc) -> rr * n + cc }.toSet()
                    }
                }
            }
        }
        return emptySet()
    }

    fun place(idx: Int, p: Int) {
        if (finished || board[idx] != 0) return
        val next = board.toMutableList()
        next[idx] = p
        board = next
        onPlaySound()
        val line = findLine(next, p)
        if (line.isNotEmpty()) {
            winCells = line
            finished = true
            if (p == 1 || !vsAi) onWin(100 + n * 40) else onLose(40)
        } else if (next.none { it == 0 }) {
            finished = true
            onWin(75)
        } else {
            turn = if (p == 1) 2 else 1
        }
    }

    LaunchedEffect(turn, finished, vsAi, board) {
        if (vsAi && turn == 2 && !finished) {
            delay(300L)
            val empty = board.indices.filter { board[it] == 0 }
            if (empty.isNotEmpty()) {
                val winMove = empty.firstOrNull { idx ->
                    val cp = board.toMutableList().apply { this[idx] = 2 }
                    findLine(cp, 2).isNotEmpty()
                }
                val blockMove = empty.firstOrNull { idx ->
                    val cp = board.toMutableList().apply { this[idx] = 1 }
                    findLine(cp, 1).isNotEmpty()
                }
                val center = (n / 2) * n + (n / 2)
                val pick = winMove ?: blockMove ?: (if (center in empty) center else empty.random())
                place(pick, 2)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Connect $winLen • ${if (turn == 1) "X Turn" else if (vsAi) "AI Thinking..." else "O Turn"}", style = MaterialTheme.typography.titleSmall, color = spec.accent)
            Surface(
                color = spec.accent.copy(alpha = 0.22f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.clickable {
                    vsAi = !vsAi
                    board = List(n * n) { 0 }
                    turn = 1
                    winCells = emptySet()
                    finished = false
                },
            ) {
                Text(if (vsAi) "vs AI" else "2P Local", style = MaterialTheme.typography.labelSmall, color = spec.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(CarromColors.SurfaceElevated)
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val v = board[idx]
                        val isWin = idx in winCells
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isWin) Color(0xFF10B981).copy(alpha = 0.35f) else CarromColors.SurfaceCard)
                                .border(1.2.dp, if (isWin) Color(0xFF10B981) else spec.accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable(enabled = !finished && v == 0 && (!vsAi || turn == 1)) { place(idx, turn) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (v != 0) {
                                Text(
                                    text = if (v == 1) "✕" else "◯",
                                    fontSize = (156 / n).coerceIn(18, 42).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (v == 1) spec.accent else Color(0xFFFB7185),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 2: 2048 & NUMBER MERGE (3x3, 4x4, 5x5, Power-of-2 & Power-of-3)
// ============================================================================
@Composable
fun Merge2048Engine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val n = spec.boardSize.coerceIn(3, 5)
    val base = if (spec.variant == 1) 3 else 2
    val targetTile = if (n == 3) base * 256 else if (n == 5) base * 2048 else base * 1024

    fun spawnTile(g: List<Int>): List<Int> {
        val empty = g.indices.filter { g[it] == 0 }
        if (empty.isEmpty()) return g
        val cp = g.toMutableList()
        cp[empty.random()] = if ((0..9).random() == 0) base * 2 else base
        return cp
    }

    var grid by remember(resetKey, n) {
        mutableStateOf(spawnTile(spawnTile(List(n * n) { 0 })))
    }
    var score by remember(resetKey) { mutableIntStateOf(0) }
    var ended by remember(resetKey) { mutableStateOf(false) }

    fun slideLine(line: List<Int>): Pair<List<Int>, Int> {
        val nonZero = line.filter { it != 0 }.toMutableList()
        val out = mutableListOf<Int>()
        var gained = 0
        var i = 0
        while (i < nonZero.size) {
            if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                val merged = nonZero[i] * 2
                out.add(merged)
                gained += merged
                i += 2
            } else {
                out.add(nonZero[i])
                i++
            }
        }
        while (out.size < n) out.add(0)
        return out to gained
    }

    fun hasAnyMove(g: List<Int>): Boolean {
        if (g.any { it == 0 }) return true
        for (r in 0 until n) {
            for (c in 0 until n) {
                val v = g[r * n + c]
                if (c + 1 < n && g[r * n + c + 1] == v) return true
                if (r + 1 < n && g[(r + 1) * n + c] == v) return true
            }
        }
        return false
    }

    fun move(dir: Int) { // 0=L, 1=R, 2=U, 3=D
        if (ended) return
        val next = grid.toMutableList()
        var gained = 0
        for (i in 0 until n) {
            val indices = when (dir) {
                0 -> (0 until n).map { i * n + it }
                1 -> (n - 1 downTo 0).map { i * n + it }
                2 -> (0 until n).map { it * n + i }
                else -> (n - 1 downTo 0).map { it * n + i }
            }
            val (slid, pts) = slideLine(indices.map { grid[it] })
            gained += pts
            indices.forEachIndexed { k, idx -> next[idx] = slid[k] }
        }
        if (next != grid) {
            onPlaySound()
            val spawned = spawnTile(next)
            grid = spawned
            score += gained
            if (spawned.any { it >= targetTile }) {
                ended = true
                onWin(score)
            } else if (!hasAnyMove(spawned)) {
                ended = true
                if (score >= 400) onWin(score) else onLose(score)
            }
        }
    }

    var dragX by remember { mutableStateOf(0f) }
    var dragY by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("SCORE: $score", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent, fontWeight = FontWeight.ExtraBold)
            Text("GOAL: $targetTile", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(CarromColors.SurfaceElevated)
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .pointerInput(grid, ended) {
                    detectDragGestures(
                        onDragStart = { dragX = 0f; dragY = 0f },
                        onDragEnd = {
                            if (abs(dragX) > abs(dragY) && abs(dragX) > 28f) {
                                move(if (dragX > 0) 1 else 0)
                            } else if (abs(dragY) > 28f) {
                                move(if (dragY > 0) 3 else 2)
                            }
                        },
                        onDrag = { _, amt -> dragX += amt.x; dragY += amt.y },
                    )
                }
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until n) {
                        val v = grid[r * n + c]
                        val tileColor = when {
                            v == 0 -> CarromColors.SurfaceCard
                            v <= base * 2 -> spec.accent.copy(alpha = 0.28f)
                            v <= base * 8 -> spec.accent.copy(alpha = 0.52f)
                            v <= base * 32 -> Color(0xFFF59E0B)
                            v <= base * 128 -> Color(0xFFFB7185)
                            else -> Color(0xFF10B981)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(tileColor)
                                .border(1.dp, if (v > 0) Color.White.copy(alpha = 0.3f) else CarromColors.BorderSubtle, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (v > 0) {
                                Text(
                                    text = "$v",
                                    fontSize = (96 / n).coerceIn(14, 28).sp,
                                    fontFamily = OxaniumNumFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tactile D-Pad Controls alongside swipe!
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { move(0) }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Left", tint = spec.accent)
            }
            IconButton(onClick = { move(2) }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = spec.accent)
            }
            IconButton(onClick = { move(3) }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = spec.accent)
            }
            IconButton(onClick = { move(1) }, modifier = Modifier.size(46.dp).clip(CircleShape).background(spec.accent.copy(alpha = 0.22f))) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Right", tint = spec.accent)
            }
        }
    }
}

// ============================================================================
// ENGINE 3: MEMORY CARD MATCH (3x4, 4x4, 4x5 with 9 Themed Decks)
// ============================================================================
@Composable
fun MemoryMatchEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
) {
    val cols = 4
    val rows = spec.boardSize.coerceIn(3, 5)
    val pairs = (rows * cols) / 2
    val scope = rememberCoroutineScope()

    val deckPool = remember(spec.variant) {
        when (spec.variant) {
            1 -> listOf("💎", "💍", "👑", "🔮", "🪙", "🏆", "⭐", "🌟", "✨", "🎖️")
            2 -> listOf("♔", "♕", "♖", "♗", "♘", "♙", "♚", "♛", "♜", "♞")
            3 -> listOf("🍎", "🍊", "🍇", "🍉", "🍓", "🍒", "🍍", "🥭", "🥝", "🍑")
            4 -> listOf("🦁", "🐯", "🐘", "🦊", "🐼", "🦅", "🐬", "🦋", "🐢", "🦄")
            5 -> listOf("🚀", "🪐", "🌙", "☄️", "🛸", "⭐", "🌍", "☀️", "🌌", "🔭")
            6 -> listOf("⚽", "🏏", "🏀", "🎾", "🏐", "🥇", "🏆", "🎯", "🎳", "♟️")
            7 -> listOf("🎵", "🎸", "🎹", "🥁", "🎺", "🎻", "🎷", "🎤", "🎧", "🔔")
            8 -> listOf("🌸", "🌺", "🌻", "🌹", "🌷", "🍀", "🌿", "🌴", "🍁", "🍄")
            else -> listOf("👑", "🎲", "♟️", "🎯", "💎", "🏆", "🔥", "⚡", "🌟", "🃏")
        }
    }

    var cards by remember(resetKey, rows) {
        val symbols = deckPool.take(pairs)
        mutableStateOf((symbols + symbols).shuffled())
    }
    var matched by remember(resetKey) { mutableStateOf<Set<Int>>(emptySet()) }
    var flipped by remember(resetKey) { mutableStateOf<List<Int>>(emptyList()) }
    var moves by remember(resetKey) { mutableIntStateOf(0) }
    var locked by remember(resetKey) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("PAIRS: ${matched.size / 2}/$pairs", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
            Text("MOVES: $moves", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CarromColors.SurfaceElevated)
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val isOpen = idx in matched || idx in flipped
                        val pop = remember(isOpen) { Animatable(if (isOpen) 0.7f else 1f) }
                        LaunchedEffect(isOpen) {
                            if (isOpen) pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        idx in matched -> Color(0xFF10B981).copy(alpha = 0.25f)
                                        idx in flipped -> spec.accent.copy(alpha = 0.30f)
                                        else -> CarromColors.SurfaceCard
                                    }
                                )
                                .border(1.4.dp, if (idx in matched) Color(0xFF10B981) else spec.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable(enabled = !locked && !isOpen) {
                                    onPlaySound()
                                    val nextFlip = flipped + idx
                                    flipped = nextFlip
                                    if (nextFlip.size == 2) {
                                        moves++
                                        val (a, b) = nextFlip
                                        if (cards[a] == cards[b]) {
                                            val newMatched = matched + a + b
                                            matched = newMatched
                                            flipped = emptyList()
                                            if (newMatched.size == cards.size) {
                                                onWin((pairs * 40 - moves * 2).coerceAtLeast(100))
                                            }
                                        } else {
                                            locked = true
                                            scope.launch {
                                                delay(580L)
                                                flipped = emptyList()
                                                locked = false
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isOpen) cards[idx] else "?",
                                fontSize = if (isOpen) 26.sp else 20.sp,
                                color = if (isOpen) Color.White else spec.accent.copy(alpha = 0.7f),
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 4: MINESWEEPER & TREASURE LOGIC (6x6 to 9x9, Flood Fill + Flag Mode)
// ============================================================================
@Composable
fun MinesweeperEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
    onLose: (Int) -> Unit,
) {
    val n = spec.boardSize.coerceIn(6, 9)
    val mineCount = spec.variant.coerceIn(4, (n * n) / 3)

    var mines by remember(resetKey, n) { mutableStateOf<Set<Int>>(emptySet()) }
    var revealed by remember(resetKey, n) { mutableStateOf<Set<Int>>(emptySet()) }
    var flagged by remember(resetKey, n) { mutableStateOf<Set<Int>>(emptySet()) }
    var flagMode by remember(resetKey) { mutableStateOf(false) }
    var ended by remember(resetKey) { mutableStateOf(false) }

    fun neighbors(idx: Int): List<Int> {
        val r = idx / n
        val c = idx % n
        val out = mutableListOf<Int>()
        for (dr in -1..1) for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val nr = r + dr; val nc = c + dc
            if (nr in 0 until n && nc in 0 until n) out.add(nr * n + nc)
        }
        return out
    }

    fun adjacentMines(idx: Int, mineSet: Set<Int>): Int = neighbors(idx).count { it in mineSet }

    fun revealCell(startIdx: Int) {
        if (ended || startIdx in revealed || startIdx in flagged) return
        val activeMines = if (mines.isEmpty()) {
            val pool = (0 until n * n).filter { it != startIdx }.shuffled().take(mineCount).toSet()
            mines = pool
            pool
        } else mines

        onPlaySound()
        if (startIdx in activeMines) {
            revealed = revealed + activeMines
            ended = true
            onLose(revealed.size * 10)
            return
        }

        // BFS Flood Fill for 0-adjacent cells
        val nextRev = revealed.toMutableSet()
        val queue = ArrayDeque<Int>()
        queue.add(startIdx)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (!nextRev.add(cur)) continue
            if (adjacentMines(cur, activeMines) == 0) {
                neighbors(cur).forEach { nb ->
                    if (nb !in nextRev && nb !in activeMines && nb !in flagged) queue.add(nb)
                }
            }
        }
        revealed = nextRev
        if (nextRev.size >= n * n - mineCount) {
            ended = true
            onWin(n * 50 + mineCount * 20)
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("💣 ${mineCount - flagged.size} LEFT", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
            Button(
                onClick = { flagMode = !flagMode },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (flagMode) Color(0xFFF43F5E) else CarromColors.SurfaceCard,
                    contentColor = Color.White,
                ),
            ) {
                Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(if (flagMode) " FLAG ON" else " DIG MODE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(CarromColors.SurfaceElevated)
                .border(2.dp, spec.accent, RoundedCornerShape(16.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val isRev = idx in revealed
                        val isMine = idx in mines
                        val isFlag = idx in flagged
                        val count = if (isRev && !isMine) adjacentMines(idx, mines) else 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isRev && isMine -> Color(0xFFE11D48)
                                        isRev -> CarromColors.BgDeep
                                        isFlag -> Color(0xFFF59E0B).copy(alpha = 0.28f)
                                        else -> CarromColors.SurfaceCard
                                    }
                                )
                                .border(1.dp, if (isRev) CarromColors.BorderSubtle else spec.accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                .clickable(enabled = !ended) {
                                    if (flagMode) {
                                        if (!isRev) flagged = if (isFlag) flagged - idx else flagged + idx
                                    } else {
                                        revealCell(idx)
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                isRev && isMine -> Text("💣", fontSize = (110 / n).sp)
                                isRev && count > 0 -> Text(
                                    "$count",
                                    fontSize = (115 / n).sp,
                                    fontFamily = OxaniumNumFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when (count) {
                                        1 -> Color(0xFF38BDF8)
                                        2 -> Color(0xFF34D399)
                                        3 -> Color(0xFFFACC15)
                                        else -> Color(0xFFFB7185)
                                    },
                                )
                                isFlag -> Text("🚩", fontSize = (105 / n).sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 5: SLIDING TILE PUZZLE (3x3, 4x4, 5x5 — Solvable Shuffle Guaranteed!)
// ============================================================================
@Composable
fun SlidingPuzzleEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
) {
    val n = spec.boardSize.coerceIn(3, 5)
    val total = n * n

    fun createSolvable(): List<Int> {
        val arr = ((1 until total) + 0).toMutableList()
        var emptyIdx = total - 1
        var prevIdx = -1
        repeat(n * n * 8) {
            val r = emptyIdx / n; val c = emptyIdx % n
            val nbs = listOfNotNull(
                if (r > 0) (r - 1) * n + c else null,
                if (r < n - 1) (r + 1) * n + c else null,
                if (c > 0) r * n + (c - 1) else null,
                if (c < n - 1) r * n + (c + 1) else null,
            ).filter { it != prevIdx }
            val pick = nbs.random()
            arr[emptyIdx] = arr[pick]
            arr[pick] = 0
            prevIdx = emptyIdx
            emptyIdx = pick
        }
        return arr
    }

    val romans = remember { listOf("", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII", "XIII", "XIV", "XV", "XVI", "XVII", "XVIII", "XIX", "XX", "XXI", "XXII", "XXIII", "XXIV") }
    fun tileLabel(v: Int): String = when (spec.variant) {
        1 -> ('A' + (v - 1)).toString()
        2 -> romans.getOrElse(v) { "$v" }
        else -> "$v"
    }

    var tiles by remember(resetKey, n) { mutableStateOf(createSolvable()) }
    var moves by remember(resetKey) { mutableIntStateOf(0) }
    var solved by remember(resetKey) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("SLIDE TO ORDER", style = MaterialTheme.typography.titleSmall, color = spec.accent)
            Text("MOVES: $moves", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(CarromColors.SurfaceElevated)
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val v = tiles[idx]
                        val inPlace = v != 0 && v == idx + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        v == 0 -> CarromColors.BgDeep
                                        inPlace -> Color(0xFF10B981).copy(alpha = 0.35f)
                                        else -> spec.accent.copy(alpha = 0.25f)
                                    }
                                )
                                .border(1.2.dp, if (v == 0) Color.Transparent else if (inPlace) Color(0xFF10B981) else spec.accent, RoundedCornerShape(10.dp))
                                .clickable(enabled = !solved && v != 0) {
                                    val emptyIdx = tiles.indexOf(0)
                                    val er = emptyIdx / n; val ec = emptyIdx % n
                                    if (abs(r - er) + abs(c - ec) == 1) {
                                        val next = tiles.toMutableList()
                                        next[emptyIdx] = v
                                        next[idx] = 0
                                        tiles = next
                                        moves++
                                        onPlaySound()
                                        val goal = (1 until total).toList() + 0
                                        if (next == goal) {
                                            solved = true
                                            onWin((n * 100 - moves).coerceAtLeast(120))
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (v != 0) {
                                Text(
                                    text = tileLabel(v),
                                    fontSize = (96 / n).coerceIn(14, 28).sp,
                                    fontFamily = OxaniumNumFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENGINE 6: LIGHTS OUT & CIRCUIT TOGGLE (3x3, 4x4, 5x5 — Always Solvable!)
// ============================================================================
@Composable
fun LightsOutEngine(
    spec: ArcadeGameSpec,
    resetKey: Int,
    onPlaySound: () -> Unit,
    onWin: (Int) -> Unit,
) {
    val n = spec.boardSize.coerceIn(3, 5)

    fun toggleAt(board: List<Boolean>, idx: Int): List<Boolean> {
        val cp = board.toMutableList()
        val r = idx / n; val c = idx % n
        listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).forEach { (rr, cc) ->
            if (rr in 0 until n && cc in 0 until n) cp[rr * n + cc] = !cp[rr * n + cc]
        }
        return cp
    }

    var grid by remember(resetKey, n) {
        var b = List(n * n) { false }
        repeat(n + 2) { b = toggleAt(b, (0 until n * n).random()) }
        if (b.none { it }) b = toggleAt(b, (n * n) / 2)
        mutableStateOf(b)
    }
    var moves by remember(resetKey) { mutableIntStateOf(0) }
    var solved by remember(resetKey) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clubCardSurface(shape = RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("LIGHTS ON: ${grid.count { it }}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = spec.accent)
            Text("MOVES: $moves", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(CarromColors.SurfaceElevated)
                .border(2.dp, spec.accent, RoundedCornerShape(18.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val lit = grid[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (lit) Brush.radialGradient(listOf(Color.White, spec.accent))
                                    else Brush.radialGradient(listOf(CarromColors.SurfaceCard, CarromColors.BgDeep))
                                )
                                .border(1.5.dp, if (lit) Color.White else spec.accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .clickable(enabled = !solved) {
                                    val next = toggleAt(grid, idx)
                                    grid = next
                                    moves++
                                    onPlaySound()
                                    if (next.none { it }) {
                                        solved = true
                                        onWin((n * 90 - moves * 3).coerceAtLeast(110))
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (lit) "✦" else "○", fontSize = (90 / n).sp, color = if (lit) Color(0xFF0F172A) else CarromColors.TextMuted, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

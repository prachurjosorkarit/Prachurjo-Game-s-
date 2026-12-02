package com.example.games.chess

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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlin.math.sin

@Composable
fun RoyalChessScreen(
    playerName: String,
    isBangla: Boolean,
    onPlayMoveSound: () -> Unit,
    onPlayCaptureSound: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var gameState by remember { mutableStateOf(ChessEngine.initialState()) }
    var history by remember { mutableStateOf(listOf<ChessGameState>()) }
    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var legalMoves by remember { mutableStateOf<List<ChessMove>>(emptyList()) }
    var hintMove by remember { mutableStateOf<ChessMove?>(null) }
    var vsAi by remember { mutableStateOf(true) }
    var difficulty by remember { mutableStateOf(ChessDifficulty.MEDIUM) }
    var aiThinking by remember { mutableStateOf(false) }
    var rewardGranted by remember { mutableStateOf(false) }

    // Selectable Royal Chess Items (6 Board Themes + Custom Colors + 6 Piece Sets)
    var boardThemeIdx by remember { mutableIntStateOf(0) }
    var customColorsEnabled by remember { mutableStateOf(false) }
    var customLightSq by remember { mutableStateOf(Color(0xFFFFF8E7)) }
    var customDarkSq by remember { mutableStateOf(Color(0xFF4C1D95)) }
    var pieceStyleIdx by remember { mutableIntStateOf(0) }
    var showItemsModal by remember { mutableStateOf(false) }
    var showRulesModal by remember { mutableStateOf(false) }
    var flippedBoard by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var vibrationOn by remember { mutableStateOf(true) }

    // Pending Pawn Promotion Chooser
    var pendingPromoMove by remember { mutableStateOf<ChessMove?>(null) }

    // Blitz / Rapid Chess Clock (0 = Unlimited, 180 = 3m, 300 = 5m, 600 = 10m)
    val clockOptions = remember { listOf(0, 180, 300, 600) }
    var clockOptionIdx by remember { mutableIntStateOf(2) } // Default 5m Blitz!
    val baseClockSec = clockOptions[clockOptionIdx]
    var whiteTimeSec by remember { mutableIntStateOf(300) }
    var blackTimeSec by remember { mutableIntStateOf(300) }
    var timeOutWinner by remember { mutableStateOf<ChessColor?>(null) }

    // Smooth Animated Piece Glide Overlay
    var slidingMove by remember { mutableStateOf<ChessMove?>(null) }
    var slidingPiece by remember { mutableStateOf<ChessPiece?>(null) }
    val slideAnim = remember { Animatable(1f) }

    // Animated Capture Particle Burst on board
    var burstSquare by remember { mutableStateOf<Square?>(null) }
    val burstAnim = remember { Animatable(0f) }

    val baseBoardTheme = ChessCatalog.boardThemes[boardThemeIdx]
    val boardTheme = if (customColorsEnabled) {
        baseBoardTheme.copy(name = "Custom Colors", lightSquare = customLightSq, darkSquare = customDarkSq)
    } else baseBoardTheme
    val pieceStyle = ChessCatalog.pieceStyles[pieceStyleIdx]

    val infiniteTransition = rememberInfiniteTransition(label = "chess_pulse")
    val checkPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(620, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "check_pulse",
    )

    fun resetChessBoard(newBaseClock: Int = baseClockSec) {
        gameState = ChessEngine.initialState()
        history = emptyList()
        selectedSquare = null
        legalMoves = emptyList()
        hintMove = null
        rewardGranted = false
        slidingMove = null
        slidingPiece = null
        timeOutWinner = null
        whiteTimeSec = newBaseClock
        blackTimeSec = newBaseClock
    }

    fun formatClock(sec: Int): String {
        val m = (sec.coerceAtLeast(0)) / 60
        val s = (sec.coerceAtLeast(0)) % 60
        return "%d:%02d".format(m, s)
    }

    fun commitMove(move: ChessMove) {
        val movedPiece = gameState.board[move.from.row][move.from.col]
        history = history + gameState
        val next = ChessEngine.applyMove(gameState, move)
        gameState = next
        selectedSquare = null
        legalMoves = emptyList()
        hintMove = null

        // Launch smooth 210ms glide animation for the moved piece!
        if (movedPiece != null) {
            slidingMove = move
            slidingPiece = if (move.promotion != null) movedPiece.copy(type = move.promotion) else movedPiece
            scope.launch {
                slideAnim.snapTo(0f)
                slideAnim.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
                slidingMove = null
                slidingPiece = null
            }
        }

        if (move.captured != null) {
            onPlayCaptureSound()
            burstSquare = move.to
            scope.launch {
                burstAnim.snapTo(0f)
                burstAnim.animateTo(1f, tween(480))
                burstSquare = null
            }
        } else {
            onPlayMoveSound()
        }

        if (!rewardGranted && (next.status == ChessStatus.CHECKMATE_WHITE_WINS || next.status == ChessStatus.CHECKMATE_BLACK_WINS || next.status == ChessStatus.STALEMATE)) {
            rewardGranted = true
            val won = next.status == ChessStatus.CHECKMATE_WHITE_WINS
            val coins = when {
                !won && next.status == ChessStatus.STALEMATE -> 180
                won && difficulty == ChessDifficulty.HARD -> 900
                won && difficulty == ChessDifficulty.MEDIUM -> 550
                won -> 320
                else -> 80
            }
            val diamonds = if (won) (if (difficulty == ChessDifficulty.HARD) 8 else 4) else 0
            val xp = if (won) 180 else 50
            onGameFinished(won, coins, diamonds, xp)
        }
    }

    // Live Chess Clock Ticker
    LaunchedEffect(baseClockSec, gameState.turn, gameState.status, gameState.moveCount, timeOutWinner, isPaused) {
        if (baseClockSec <= 0 || timeOutWinner != null || isPaused) return@LaunchedEffect
        if (gameState.moveCount == 0) return@LaunchedEffect
        if (gameState.status != ChessStatus.ACTIVE && gameState.status != ChessStatus.CHECK) return@LaunchedEffect
        while (true) {
            delay(1000L)
            if (gameState.turn == ChessColor.WHITE) {
                whiteTimeSec = (whiteTimeSec - 1).coerceAtLeast(0)
                if (whiteTimeSec == 0) {
                    timeOutWinner = ChessColor.BLACK
                    if (!rewardGranted) {
                        rewardGranted = true
                        onGameFinished(false, 80, 0, 50)
                    }
                    break
                }
            } else {
                blackTimeSec = (blackTimeSec - 1).coerceAtLeast(0)
                if (blackTimeSec == 0) {
                    timeOutWinner = ChessColor.WHITE
                    if (!rewardGranted) {
                        rewardGranted = true
                        onGameFinished(true, 550, 4, 160)
                    }
                    break
                }
            }
        }
    }

    // AI Turn Trigger
    LaunchedEffect(gameState.turn, gameState.status, vsAi, difficulty) {
        if (vsAi && gameState.turn == ChessColor.BLACK &&
            (gameState.status == ChessStatus.ACTIVE || gameState.status == ChessStatus.CHECK)
        ) {
            aiThinking = true
            delay(360L)
            val aiMove = withContext(Dispatchers.Default) {
                ChessEngine.pickBestMove(gameState, difficulty)
            }
            aiThinking = false
            if (aiMove != null) {
                commitMove(aiMove)
            }
        }
    }

    val isGameOver = timeOutWinner != null ||
        gameState.status == ChessStatus.CHECKMATE_WHITE_WINS ||
        gameState.status == ChessStatus.CHECKMATE_BLACK_WINS ||
        gameState.status == ChessStatus.STALEMATE

    val checkedKingSq = if (gameState.status == ChessStatus.CHECK || gameState.status == ChessStatus.CHECKMATE_WHITE_WINS || gameState.status == ChessStatus.CHECKMATE_BLACK_WINS) {
        ChessEngine.findKingSquare(gameState.board, gameState.turn)
    } else null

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
            // 1. Top Royal Chess Bar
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
                            .testTag("chess_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CarromColors.Gold)
                    }
                    Column {
                        Text(
                            text = if (isBangla) "রয়্যাল দাবা (ROYAL CHESS)" else "ROYAL CHESS",
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = if (vsAi) "vs ${difficulty.label} AI • ${boardTheme.name}" else "2P Pass & Play • ${boardTheme.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.Gold,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = "Pause", tint = CarromColors.Sky, modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = { vibrationOn = !vibrationOn },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.Default.Vibration, contentDescription = "Vibration", tint = if (vibrationOn) CarromColors.Amber else CarromColors.TextMuted, modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = { flippedBoard = !flippedBoard },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (flippedBoard) CarromColors.Sky.copy(alpha = 0.25f) else CarromColors.SurfaceElevated)
                            .border(1.dp, if (flippedBoard) CarromColors.Sky else CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.Default.ScreenRotation, contentDescription = "Flip Board", tint = if (flippedBoard) CarromColors.Sky else CarromColors.TextSecondary, modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = { showItemsModal = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CarromColors.Gold.copy(alpha = 0.2f))
                            .border(1.dp, CarromColors.Gold, CircleShape)
                            .testTag("chess_items_btn"),
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Chess Items & Themes", tint = CarromColors.GoldBright, modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = { showRulesModal = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Chess Rules", tint = CarromColors.Sky, modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = { resetChessBoard() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart Chess", tint = CarromColors.TextPrimary, modifier = Modifier.size(17.dp))
                    }
                }
            }

            // 2. Opponent Card + Captured Pieces + Difficulty Switch
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (vsAi) CarromColors.Gold else CarromColors.SurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .clickable {
                                vsAi = !vsAi
                                gameState = ChessEngine.initialState()
                                history = emptyList()
                                rewardGranted = false
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(if (vsAi) Icons.Default.SmartToy else Icons.Default.People, contentDescription = null, tint = if (vsAi) CarromColors.OnAccent else CarromColors.TextPrimary, modifier = Modifier.size(15.dp))
                            Text(if (vsAi) "vs AI" else "2P Local", style = MaterialTheme.typography.labelSmall, color = if (vsAi) CarromColors.OnAccent else CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (vsAi) {
                        ChessDifficulty.entries.forEach { diff ->
                            val sel = difficulty == diff
                            Surface(
                                color = if (sel) CarromColors.Sky.copy(alpha = 0.24f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.dp, if (sel) CarromColors.Sky else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                    .clickable { difficulty = diff },
                            ) {
                                Text(
                                    text = diff.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) CarromColors.Sky else CarromColors.TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Blitz / Rapid Clock Selector Pill
                    Surface(
                        color = if (baseClockSec > 0) CarromColors.Amber.copy(alpha = 0.2f) else CarromColors.SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .border(1.dp, if (baseClockSec > 0) CarromColors.Amber else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                            .clickable {
                                clockOptionIdx = (clockOptionIdx + 1) % clockOptions.size
                                resetChessBoard(clockOptions[clockOptionIdx])
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = "Clock", tint = CarromColors.Amber, modifier = Modifier.size(13.dp))
                            Text(
                                text = if (baseClockSec == 0) "∞" else "${baseClockSec / 60}m",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                color = CarromColors.Amber,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Turn & Live Dual Chess Clocks Status Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(14.dp), highlightBorder = gameState.status == ChessStatus.CHECK)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            timeOutWinner == ChessColor.WHITE -> "⏱ TIME OUT! $playerName Wins!"
                            timeOutWinner == ChessColor.BLACK -> "⏱ TIME OUT! Black Wins!"
                            aiThinking -> if (isBangla) "AI চাল ভাবছে..." else "Grandmaster AI thinking..."
                            gameState.status == ChessStatus.CHECK -> "⚠ CHECK! ${if (gameState.turn == ChessColor.WHITE) playerName else "Black"}"
                            gameState.status == ChessStatus.CHECKMATE_WHITE_WINS -> "👑 CHECKMATE! $playerName Wins!"
                            gameState.status == ChessStatus.CHECKMATE_BLACK_WINS -> "CHECKMATE! Black Wins"
                            gameState.status == ChessStatus.STALEMATE -> "STALEMATE • Draw"
                            gameState.turn == ChessColor.WHITE -> "♔ $playerName's Turn"
                            else -> "♚ ${if (vsAi) "AI" else "Player 2"}'s Turn"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (gameState.status == ChessStatus.CHECK || timeOutWinner != null) CarromColors.QueenRuby else CarromColors.GoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (baseClockSec > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (gameState.turn == ChessColor.WHITE) CarromColors.Gold.copy(alpha = 0.24f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.border(1.dp, if (gameState.turn == ChessColor.WHITE) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(8.dp)),
                            ) {
                                Text(
                                    text = "♔ ${formatClock(whiteTimeSec)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = if (whiteTimeSec <= 30) CarromColors.QueenRuby else CarromColors.TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                )
                            }
                            Surface(
                                color = if (gameState.turn == ChessColor.BLACK) CarromColors.Sky.copy(alpha = 0.24f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.border(1.dp, if (gameState.turn == ChessColor.BLACK) CarromColors.Sky else CarromColors.BorderSubtle, RoundedCornerShape(8.dp)),
                            ) {
                                Text(
                                    text = "♚ ${formatClock(blackTimeSec)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = if (blackTimeSec <= 30) CarromColors.QueenRuby else CarromColors.TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Move #${gameState.moveCount}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                            color = CarromColors.TextSecondary,
                        )
                    }
                }
            }

            // 3. Interactive Luxury 8x8 Chess Board with Glow, Legal Hints & Capture Particles
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(boardTheme.frameOuter)
                    .border(2.5.dp, boardTheme.frameAccent, RoundedCornerShape(18.dp))
                    .padding(7.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp)),
                ) {
                    val rowsOrder = if (flippedBoard) (7 downTo 0).toList() else (0..7).toList()
                    val colsOrder = if (flippedBoard) (7 downTo 0).toList() else (0..7).toList()
                    for (r in rowsOrder) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            for (c in colsOrder) {
                                val sq = Square(r, c)
                                val piece = gameState.board[r][c]
                                val isLight = (r + c) % 2 == 0
                                val isSelected = selectedSquare == sq
                                val matchingMove = legalMoves.firstOrNull { it.to == sq }
                                val isLastFrom = gameState.lastMove?.from == sq
                                val isLastTo = gameState.lastMove?.to == sq
                                val isHint = hintMove?.from == sq || hintMove?.to == sq
                                val isCheckedKing = checkedKingSq == sq

                                val baseColor = if (isLight) boardTheme.lightSquare else boardTheme.darkSquare

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(baseColor)
                                        .then(
                                            when {
                                                isSelected -> Modifier.background(boardTheme.highlightSelected.copy(alpha = 0.52f))
                                                isLastFrom || isLastTo -> Modifier.background(boardTheme.highlightLastMove.copy(alpha = 0.36f))
                                                isHint -> Modifier.background(CarromColors.Emerald.copy(alpha = 0.42f))
                                                else -> Modifier
                                            }
                                        )
                                        .clickable(enabled = !aiThinking && !isGameOver) {
                                            if (matchingMove != null) {
                                                val moving = gameState.board[matchingMove.from.row][matchingMove.from.col]
                                                if (moving?.type == ChessPieceType.PAWN && (matchingMove.to.row == 0 || matchingMove.to.row == 7)) {
                                                    pendingPromoMove = matchingMove
                                                } else {
                                                    commitMove(matchingMove)
                                                }
                                            } else if (piece != null && piece.color == gameState.turn && (!vsAi || piece.color == ChessColor.WHITE)) {
                                                selectedSquare = sq
                                                legalMoves = ChessEngine.legalMovesFrom(gameState, sq)
                                                onPlayMoveSound()
                                            } else {
                                                selectedSquare = null
                                                legalMoves = emptyList()
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    // Red pulsing halo on Checked King
                                    if (isCheckedKing) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize(0.92f)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE11D48).copy(alpha = 0.45f * checkPulse))
                                                .border(2.dp, Color(0xFFFF2E63), CircleShape),
                                        )
                                    }

                                    // Legal move dot or capture ring
                                    if (matchingMove != null) {
                                        if (piece != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize(0.88f)
                                                    .border(3.dp, Color(0xFF10B981), CircleShape),
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF0F172A).copy(alpha = 0.42f)),
                                            )
                                        }
                                    }

                                    // Engraved Rank (1-8) & File (a-h) Board Coordinates on Edge Squares
                                    val coordColor = if (isLight) boardTheme.darkSquare.copy(alpha = 0.78f) else boardTheme.lightSquare.copy(alpha = 0.78f)
                                    if (c == colsOrder.first()) {
                                        Text(
                                            text = "${8 - r}",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = coordColor,
                                            modifier = Modifier.align(Alignment.TopStart).padding(start = 2.dp, top = 1.dp),
                                        )
                                    }
                                    if (r == rowsOrder.last()) {
                                        Text(
                                            text = ('a' + c).toString(),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = coordColor,
                                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 0.dp),
                                        )
                                    }

                                    // Hide destination piece momentarily while Smooth Glide Overlay flies in
                                    val isHiddenDuringGlide = slidingMove?.to == sq && slideAnim.value < 1f

                                    // Chess Piece Glyph inside Sculpted 3D Medallion
                                    if (piece != null && !isHiddenDuringGlide) {
                                        val isW = piece.color == ChessColor.WHITE
                                        val pieceScale = if (isSelected) 1.16f else 1f
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize(0.84f)
                                                .graphicsLayer {
                                                    scaleX = pieceScale
                                                    scaleY = pieceScale
                                                    shadowElevation = if (isSelected) 10f else 4f
                                                }
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.radialGradient(
                                                        if (isW) {
                                                            listOf(Color.White, pieceStyle.badgeBgWhite)
                                                        } else {
                                                            listOf(pieceStyle.badgeBgBlack.copy(alpha = 0.92f), Color(0xFF070A12))
                                                        }
                                                    )
                                                )
                                                .border(
                                                    width = if (isSelected) 2.2.dp else 1.4.dp,
                                                    color = if (isW) pieceStyle.whiteStroke else pieceStyle.blackStroke,
                                                    shape = CircleShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = if (isW) piece.type.whiteGlyph else piece.type.blackGlyph,
                                                fontSize = 24.sp,
                                                color = if (isW) pieceStyle.whiteFill else pieceStyle.blackFill,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Smooth Animated Piece Glide Overlay (glides piece with lift arc from -> to!)
                val sMove = slidingMove
                val sPiece = slidingPiece
                if (sMove != null && sPiece != null && slideAnim.value < 1f) {
                    val t = slideAnim.value
                    val lift = sin(t * PI).toFloat()
                    val fCol = if (flippedBoard) 7 - sMove.from.col else sMove.from.col
                    val fRow = if (flippedBoard) 7 - sMove.from.row else sMove.from.row
                    val tCol = if (flippedBoard) 7 - sMove.to.col else sMove.to.col
                    val tRow = if (flippedBoard) 7 - sMove.to.row else sMove.to.row
                    val curCol = fCol + (tCol - fCol) * t
                    val curRow = fRow + (tRow - fRow) * t
                    val isW = sPiece.color == ChessColor.WHITE

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellW = size.width / 8f
                        val cellH = size.height / 8f
                        val cx = (curCol + 0.5f) * cellW
                        val cy = (curRow + 0.5f) * cellH - lift * cellH * 0.22f
                        val rad = cellW * (0.41f + lift * 0.08f)
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.34f),
                            radius = rad,
                            center = Offset(cx, (curRow + 0.5f) * cellH + 4f),
                        )
                        drawCircle(
                            color = if (isW) pieceStyle.badgeBgWhite else pieceStyle.badgeBgBlack,
                            radius = rad,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = if (isW) pieceStyle.whiteStroke else pieceStyle.blackStroke,
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3f),
                        )
                    }
                }

                // Capture Burst Particle Animation Overlay
                val bSq = burstSquare
                if (bSq != null && burstAnim.value < 1f) {
                    val prog = burstAnim.value
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellW = size.width / 8f
                        val cellH = size.height / 8f
                        val drawCol = if (flippedBoard) 7 - bSq.col else bSq.col
                        val drawRow = if (flippedBoard) 7 - bSq.row else bSq.row
                        val cx = (drawCol + 0.5f) * cellW
                        val cy = (drawRow + 0.5f) * cellH
                        val alpha = (1f - prog).coerceIn(0f, 1f)
                        drawCircle(
                            color = Color(0xFFFACC15).copy(alpha = alpha * 0.7f),
                            radius = cellW * (0.35f + prog * 0.85f),
                            center = Offset(cx, cy),
                            style = Stroke(width = 4f * alpha),
                        )
                        for (i in 0 until 10) {
                            val angle = (i * 36.0) * PI / 180.0
                            val dist = cellW * (0.2f + prog * 1.1f)
                            drawCircle(
                                color = if (i % 2 == 0) Color(0xFFFDE047).copy(alpha = alpha) else Color(0xFFFB7185).copy(alpha = alpha),
                                radius = (5f * alpha).coerceAtLeast(1.5f),
                                center = Offset(cx + (cos(angle) * dist).toFloat(), cy + (sin(angle) * dist).toFloat()),
                            )
                        }
                    }
                }
            }

            // 4. Captured Pieces Tray + Action Dock (Undo, Hint, Items)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Captured Pieces + Material Advantage + Algebraic Move Log Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val bal = gameState.materialBalancePawns
                        val balLabel = when {
                            bal > 0 -> " (+$bal)"
                            bal < 0 -> " ($bal)"
                            else -> ""
                        }
                        Text(
                            text = "Captured$balLabel: " + gameState.capturedByWhite.joinToString("") { it.type.blackGlyph }.ifEmpty { "—" },
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.GoldBright,
                        )
                        Text(
                            text = gameState.capturedByBlack.joinToString("") { it.type.whiteGlyph }.ifEmpty { "—" },
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.TextSecondary,
                        )
                    }
                    if (gameState.moveLog.isNotEmpty()) {
                        Text(
                            text = "Moves: " + gameState.moveLog.takeLast(8).joinToString("  "),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                            color = CarromColors.TextSecondary,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            if (history.isNotEmpty() && !aiThinking) {
                                val steps = if (vsAi && history.size >= 2) 2 else 1
                                val idx = (history.size - steps).coerceAtLeast(0)
                                gameState = history[idx]
                                history = history.take(idx)
                                selectedSquare = null
                                legalMoves = emptyList()
                                hintMove = null
                            }
                        },
                        enabled = history.isNotEmpty() && !aiThinking,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Undo", style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            if (!aiThinking && !isGameOver) {
                                scope.launch {
                                    hintMove = withContext(Dispatchers.Default) {
                                        ChessEngine.pickBestMove(gameState, ChessDifficulty.MEDIUM)
                                    }
                                }
                            }
                        },
                        enabled = !aiThinking && !isGameOver,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hint", style = MaterialTheme.typography.labelSmall, color = CarromColors.Amber)
                    }

                    Button(
                        onClick = { showItemsModal = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Themes", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Checkmate / Victory Celebration Overlay
        AnimatedVisibility(
            visible = isGameOver,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(180)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                if (gameState.status == ChessStatus.CHECKMATE_WHITE_WINS || timeOutWinner == ChessColor.WHITE) {
                    VictoryConfettiLayer(isVictory = true, modifier = Modifier.fillMaxSize())
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CarromColors.GoldBright, modifier = Modifier.size(48.dp))
                    Text(
                        text = when {
                            timeOutWinner == ChessColor.WHITE -> if (isBangla) "সময় শেষ! আপনি জিতেছেন!" else "TIME OUT! VICTORY!"
                            timeOutWinner == ChessColor.BLACK -> "TIME OUT! BLACK WINS"
                            gameState.status == ChessStatus.CHECKMATE_WHITE_WINS -> if (isBangla) "চেকমেট! আপনি জিতেছেন!" else "CHECKMATE! VICTORY!"
                            gameState.status == ChessStatus.CHECKMATE_BLACK_WINS -> "CHECKMATE! AI WINS"
                            else -> "STALEMATE — DRAW"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = CarromColors.GoldBright,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Coins, Diamonds & Career XP have been credited to your Carrom Pro vault!",
                        style = MaterialTheme.typography.bodySmall,
                        color = CarromColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                            Text("Home", color = CarromColors.TextPrimary)
                        }
                        Button(
                            onClick = { resetChessBoard() },
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Play Again", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        // Pause & Resume Overlay
        AnimatedVisibility(visible = isPaused, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.fillMaxWidth(0.82f).clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true).padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(if (isBangla) "দাবা পজ করা হয়েছে" else "CHESS PAUSED", style = MaterialTheme.typography.headlineSmall, color = CarromColors.GoldBright)
                    Button(onClick = { isPaused = false }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent), modifier = Modifier.fillMaxWidth()) {
                        Text(if (isBangla) "আবার শুরু করুন" else "Resume Match", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { isPaused = false; resetChessBoard() }, modifier = Modifier.fillMaxWidth()) { Text("Restart", color = CarromColors.TextPrimary) }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Exit to Home", color = CarromColors.QueenRuby) }
                }
            }
        }
    }

    // Pawn Promotion Chooser
    pendingPromoMove?.let { baseMove ->
        AlertDialog(
            onDismissRequest = { pendingPromoMove = null },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Promote Pawn", color = CarromColors.Gold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    listOf(ChessPieceType.QUEEN, ChessPieceType.ROOK, ChessPieceType.BISHOP, ChessPieceType.KNIGHT).forEach { promo ->
                        Surface(
                            color = CarromColors.SurfaceCard,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(54.dp)
                                .border(1.5.dp, CarromColors.Gold, CircleShape)
                                .clickable {
                                    commitMove(baseMove.copy(promotion = promo))
                                    pendingPromoMove = null
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(promo.whiteGlyph, fontSize = 28.sp, color = CarromColors.GoldBright)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }

    // Chess Items & Themes Drawer Dialog (6 Boards + Custom Board Colors + 6 Piece Styles)
    if (showItemsModal) {
        AlertDialog(
            onDismissRequest = { showItemsModal = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Royal Chess Boards & Pieces", color = CarromColors.Gold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Board Themes (6 + Custom Colors)", style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChessCatalog.boardThemes.forEachIndexed { idx, theme ->
                            val sel = !customColorsEnabled && idx == boardThemeIdx
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard)
                                    .border(1.5.dp, if (sel) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable { customColorsEnabled = false; boardThemeIdx = idx }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row {
                                    Box(Modifier.size(18.dp).background(theme.lightSquare))
                                    Box(Modifier.size(18.dp).background(theme.darkSquare))
                                }
                                Row {
                                    Box(Modifier.size(18.dp).background(theme.darkSquare))
                                    Box(Modifier.size(18.dp).background(theme.lightSquare))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(theme.name, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary)
                            }
                        }
                    }

                    Text("Custom Board Colors", style = MaterialTheme.typography.labelMedium, color = CarromColors.Sky)
                    val customPairs = listOf(
                        "Royal Plum" to (Color(0xFFF3E8FF) to Color(0xFF6B21A8)),
                        "Rose Gold" to (Color(0xFFFFF1F2) to Color(0xFF9F1239)),
                        "Ocean Teal" to (Color(0xFFCCFBF1) to Color(0xFF0F766E)),
                        "Amber Dusk" to (Color(0xFFFEF3C7) to Color(0xFFB45309)),
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        customPairs.forEach { (label, pairCol) ->
                            Surface(
                                color = if (customColorsEnabled && customDarkSq == pairCol.second) CarromColors.Sky.copy(alpha = 0.24f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.dp, pairCol.second, RoundedCornerShape(10.dp))
                                    .clickable {
                                        customColorsEnabled = true
                                        customLightSq = pairCol.first
                                        customDarkSq = pairCol.second
                                    },
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                            }
                        }
                    }

                    Text("Piece Sets (${ChessCatalog.pieceStyles.size})", style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChessCatalog.pieceStyles.forEachIndexed { idx, st ->
                            val sel = idx == pieceStyleIdx
                            Surface(
                                color = if (sel) CarromColors.Sky.copy(alpha = 0.22f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .border(1.5.dp, if (sel) CarromColors.Sky else CarromColors.BorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable { pieceStyleIdx = idx },
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("♔ ♛", fontSize = 20.sp, color = st.whiteFill)
                                    Text(st.name, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showItemsModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                ) { Text("Equip", fontWeight = FontWeight.Bold) }
            },
        )
    }

    if (showRulesModal) {
        AlertDialog(
            onDismissRequest = { showRulesModal = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text(if (isBangla) "দাবা খেলার নিয়ম" else "Official Royal Chess Rules", color = CarromColors.Gold) },
            text = {
                Text(
                    text = "• Full FIDE Chess Rules: Legal move validation prevents exposing your King to Check.\n" +
                        "• Castling (O-O / O-O-O): Move the King 2 squares toward an unmoved Rook when squares are clear and not attacked.\n" +
                        "• En Passant: Capture an enemy pawn that just advanced 2 squares past your pawn.\n" +
                        "• Pawn Promotion: Reach the 8th rank to promote to Queen, Rook, Bishop, or Knight.\n" +
                        "• Checkmate wins the match and awards Coins, Diamonds & Career XP!",
                    style = MaterialTheme.typography.bodySmall,
                    color = CarromColors.TextPrimary,
                )
            },
            confirmButton = {
                Button(onClick = { showRulesModal = false }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

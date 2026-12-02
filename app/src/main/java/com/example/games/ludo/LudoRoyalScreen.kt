package com.example.games.ludo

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun LudoRoyalFullScreen(
    playerName: String,
    isBangla: Boolean,
    onPlaySound: () -> Unit,
    onPlayCapture: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var mode by remember { mutableStateOf(LudoMode.FOUR_PLAYER_AI) }
    var state by remember { mutableStateOf(LudoGameState(mode = LudoMode.FOUR_PLAYER_AI)) }
    var themeIdx by remember { mutableIntStateOf(0) }
    var customColorsEnabled by remember { mutableStateOf(false) }
    var customFrameColor by remember { mutableStateOf(Color(0xFF2D1810)) }
    var customCellColor by remember { mutableStateOf(Color(0xFFFFF8EC)) }
    var diceSkinIdx by remember { mutableIntStateOf(0) }
    var tokenSkinIdx by remember { mutableIntStateOf(0) }

    var soundOn by remember { mutableStateOf(true) }
    var vibrationOn by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var isAnimating by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showCustomize by remember { mutableStateOf(false) }
    var rewardSent by remember { mutableStateOf(false) }
    var showSixBanner by remember { mutableStateOf(false) }

    val diceRotation = remember { Animatable(0f) }
    val diceScale = remember { Animatable(1f) }
    val captureBurst = remember { Animatable(1f) }
    val homeEntryBurst = remember { Animatable(1f) }
    var hoppingToken by remember { mutableStateOf<Pair<LudoColor, Int>?>(null) }
    val hopBounce = remember { Animatable(0f) }

    val baseTheme = LudoCatalog.themes[themeIdx]
    val theme = if (customColorsEnabled) {
        baseTheme.copy(name = "Custom Colors", frameOuter = customFrameColor, cellLight = customCellColor)
    } else baseTheme
    val diceSkin = LudoCatalog.diceSkins[diceSkinIdx]
    val tokenSkin = LudoCatalog.tokenSkins[tokenSkinIdx]

    val pulseAnim = rememberInfiniteTransition(label = "ludo_pulse")
    val highlightPulse by pulseAnim.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "token_ring_pulse",
    )

    fun playFx(isCapture: Boolean = false) {
        if (soundOn) {
            if (isCapture) onPlayCapture() else onPlaySound()
        }
        if (vibrationOn) {
            haptic.performHapticFeedback(if (isCapture) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
        }
    }

    fun seatTitle(color: LudoColor): String {
        return when {
            mode.isDualColorTwoPlayer && (color == LudoColor.RED || color == LudoColor.BLUE) ->
                if (isBangla) "$playerName (লাল+নীল)" else "$playerName (R+B)"
            mode.isDualColorTwoPlayer ->
                if (isBangla) "প্লেয়ার ২ (সবুজ+হলুদ)" else "Player 2 (G+Y)"
            color == LudoColor.RED -> playerName
            color !in mode.humanColors -> "${if (isBangla) color.bnName else color.displayName} AI"
            else -> if (isBangla) "${color.bnName} প্লেয়ার" else "${color.displayName} P${mode.activeColors.indexOf(color) + 1}"
        }
    }

    fun resetMatch(newMode: LudoMode = mode) {
        mode = newMode
        isAnimating = false
        isPaused = false
        rewardSent = false
        hoppingToken = null
        showSixBanner = false
        state = LudoGameState(
            mode = newMode,
            tokens = LudoGameState.defaultTokens(newMode),
            statusText = if (isBangla) "আপনার ডাইস রোল করুন!" else "Tap your active Dice to Roll!",
        )
    }

    fun executeTokenMove(color: LudoColor, tokenIndex: Int) {
        if (isAnimating || isPaused || state.winnerColor != null) return
        val roll = state.diceValue
        val curList = state.tokens[color] ?: return
        val startProg = curList[tokenIndex]
        if (!LudoRulesEngine.canMoveToken(startProg, roll)) return

        isAnimating = true
        hoppingToken = color to tokenIndex
        scope.launch {
            val targetProg = LudoRulesEngine.targetProgress(startProg, roll)
            var stepProg = startProg
            if (startProg == -1) {
                stepProg = 0
                val updated = state.tokens.toMutableMap()
                val ml = curList.toMutableList()
                ml[tokenIndex] = 0
                updated[color] = ml
                state = state.copy(tokens = updated)
                playFx()
                hopBounce.snapTo(1f)
                hopBounce.animateTo(0f, tween(165, easing = FastOutSlowInEasing))
            } else {
                while (stepProg < targetProg) {
                    stepProg++
                    val updated = state.tokens.toMutableMap()
                    val ml = updated[color]!!.toMutableList()
                    ml[tokenIndex] = stepProg
                    updated[color] = ml
                    state = state.copy(tokens = updated)
                    playFx()
                    hopBounce.snapTo(1f)
                    hopBounce.animateTo(0f, tween(110, easing = FastOutSlowInEasing))
                }
            }
            hoppingToken = null

            // Check Capture on unsafe squares (never capture own Dual-Color partner!)
            val friendlyColors = state.activeColorsForTurn.toSet()
            val finalGlobal = LudoBoardGeometry.globalTrackIndex(color, targetProg)
            var capturedAny = false
            var captureSpot: Pair<Float, Float>? = null
            val postTokens = state.tokens.mapValues { it.value.toMutableList() }.toMutableMap()

            if (finalGlobal != null && finalGlobal !in LudoBoardGeometry.safeTrackIndices) {
                for ((otherColor, otherList) in postTokens) {
                    if (otherColor in friendlyColors) continue
                    for (i in otherList.indices) {
                        if (LudoBoardGeometry.globalTrackIndex(otherColor, otherList[i]) == finalGlobal) {
                            otherList[i] = -1
                            capturedAny = true
                            captureSpot = LudoBoardGeometry.tokenBoardCoord(color, tokenIndex, targetProg)
                        }
                    }
                }
            }

            if (capturedAny) {
                playFx(isCapture = true)
                state = state.copy(
                    tokens = postTokens.mapValues { it.value.toList() },
                    lastCaptureCoord = captureSpot,
                )
                captureBurst.snapTo(0f)
                captureBurst.animateTo(1f, tween(450))
            }

            val reachedHome = targetProg == LudoRulesEngine.HOME_GOAL
            if (reachedHome) {
                playFx(isCapture = true)
                homeEntryBurst.snapTo(0f)
                homeEntryBurst.animateTo(1f, tween(580))
            }

            val finalTokens = postTokens.mapValues { it.value.toList() }
            val seatAllHome = state.activeColorsForTurn.all { seatCol ->
                finalTokens[seatCol]?.all { it == LudoRulesEngine.HOME_GOAL } == true
            }

            if (seatAllHome) {
                val winName = seatTitle(color)
                state = state.copy(
                    tokens = finalTokens,
                    winnerLabel = winName,
                    winnerColor = color,
                    finishedSeats = state.finishedSeats + state.currentTurnIndex,
                    hasRolled = false,
                    statusText = "👑 $winName Wins Ludo Royal!",
                )
                if (!rewardSent) {
                    rewardSent = true
                    val humanWon = color in mode.humanColors
                    onGameFinished(humanWon, if (humanWon) 700 else 110, if (humanWon) 6 else 0, if (humanWon) 175 else 50)
                }
                isAnimating = false
                return@launch
            }

            val earnedBonus = roll == 6 || capturedAny || reachedHome
            if (earnedBonus) {
                val reason = when {
                    capturedAny -> if (isBangla) "গুটি কাটা! এক্সট্রা টার্ন!" else "CAPTURED! Extra Turn!"
                    reachedHome -> if (isBangla) "হোমে পৌঁছেছে! এক্সট্রা টার্ন!" else "HOME ENTRY! Extra Turn!"
                    else -> if (isBangla) "৬ উঠেছে! এক্সট্রা টার্ন!" else "Rolled 6! Extra Turn!"
                }
                state = state.copy(
                    tokens = finalTokens,
                    hasRolled = false,
                    statusText = "${seatTitle(color)}: $reason",
                )
            } else {
                val nextIdx = LudoRulesEngine.nextTurnIndex(state)
                val nextCol = mode.turnSeats[nextIdx].first()
                state = state.copy(
                    tokens = finalTokens,
                    currentTurnIndex = nextIdx,
                    hasRolled = false,
                    consecutiveSixes = 0,
                    statusText = "${seatTitle(nextCol)} — ${if (isBangla) "ডাইস রোল করুন" else "Roll Dice!"}",
                )
            }
            isAnimating = false
        }
    }

    fun triggerDiceRoll() {
        if (isAnimating || isPaused || state.hasRolled || state.winnerColor != null) return
        isAnimating = true
        val activeCol = state.activeColor
        scope.launch {
            playFx()
            diceRotation.snapTo(0f)
            diceScale.snapTo(0.78f)
            for (t in 0 until 4) {
                val tmpVal = (1..6).random()
                state = state.copy(
                    diceValue = tmpVal,
                    playerLastDice = state.playerLastDice + (activeCol to tmpVal),
                )
                diceRotation.animateTo((t + 1) * 90f, tween(60))
            }
            diceScale.animateTo(1.18f, tween(85))
            diceScale.animateTo(1f, tween(85))

            val rolled = (1..6).random()
            val nextSixes = if (rolled == 6) state.consecutiveSixes + 1 else 0

            if (rolled == 6) {
                showSixBanner = true
                playFx(isCapture = true)
            }

            // Three consecutive 6s forfeit rule
            if (nextSixes >= 3) {
                showSixBanner = false
                state = state.copy(
                    diceValue = rolled,
                    playerLastDice = state.playerLastDice + (activeCol to rolled),
                    consecutiveSixes = 0,
                    hasRolled = false,
                    statusText = if (isBangla) "টানা ৩টি ৬! চাল বাতিল!" else "${seatTitle(activeCol)} rolled three 6s! Turn forfeited!",
                )
                delay(760L)
                val nextIdx = LudoRulesEngine.nextTurnIndex(state)
                val nextCol = mode.turnSeats[nextIdx].first()
                state = state.copy(
                    currentTurnIndex = nextIdx,
                    statusText = "${seatTitle(nextCol)}'s Turn!",
                )
                isAnimating = false
                return@launch
            }

            val updatedState = state.copy(
                diceValue = rolled,
                playerLastDice = state.playerLastDice + (activeCol to rolled),
                consecutiveSixes = nextSixes,
                hasRolled = true,
            )
            state = updatedState
            val movable = LudoRulesEngine.movableTokens(updatedState, rolled)

            if (rolled == 6) {
                delay(280L)
                showSixBanner = false
            }

            if (movable.isEmpty()) {
                state = updatedState.copy(
                    statusText = "${seatTitle(activeCol)} rolled $rolled — ${if (isBangla) "কোনো চাল নেই" else "No legal move!"}",
                )
                delay(620L)
                val nextIdx = LudoRulesEngine.nextTurnIndex(updatedState)
                val nextCol = mode.turnSeats[nextIdx].first()
                state = state.copy(
                    currentTurnIndex = nextIdx,
                    hasRolled = false,
                    consecutiveSixes = 0,
                    statusText = "${seatTitle(nextCol)}'s Turn!",
                )
                isAnimating = false
            } else if (movable.size == 1 && updatedState.isCurrentHuman) {
                state = updatedState.copy(statusText = "Rolled $rolled — Moving token!")
                isAnimating = false
                delay(160L)
                executeTokenMove(movable.first().first, movable.first().second)
            } else if (!updatedState.isCurrentHuman) {
                state = updatedState.copy(statusText = "${seatTitle(activeCol)} rolled $rolled...")
                isAnimating = false
                delay(260L)
                val pick = LudoRulesEngine.chooseAiMove(updatedState, rolled) ?: movable.first()
                executeTokenMove(pick.first, pick.second)
            } else {
                state = updatedState.copy(
                    statusText = if (isBangla) "$rolled উঠেছে! উজ্জ্বল গুটি ট্যাপ করুন" else "Rolled $rolled — Tap a glowing token!",
                )
                isAnimating = false
            }
        }
    }

    // Automatic AI turn trigger
    LaunchedEffect(state.currentTurnIndex, state.hasRolled, state.winnerColor, isAnimating, isPaused, mode) {
        if (state.winnerColor == null && !isAnimating && !isPaused && !state.hasRolled && !state.isCurrentHuman) {
            delay(440L)
            triggerDiceRoll()
        }
    }

    val movableNow = remember(state, isAnimating, isPaused) {
        if (state.hasRolled && state.isCurrentHuman && !isAnimating && !isPaused) {
            LudoRulesEngine.movableTokens(state)
        } else emptyList()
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
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Top Royal Header + Audio/Vibrate/Pause/Customize Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderGold, CircleShape)
                            .testTag("ludo_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CarromColors.Gold, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(
                            text = if (isBangla) "লুডো রয়্যাল" else "LUDO ROYAL",
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = "${if (isBangla) mode.bnLabel else mode.label} • ${theme.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.Gold,
                            maxLines = 1,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { soundOn = !soundOn },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(if (soundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff, contentDescription = "Sound", tint = if (soundOn) CarromColors.Emerald else CarromColors.TextMuted, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { vibrationOn = !vibrationOn },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.Default.Vibration, contentDescription = "Vibration", tint = if (vibrationOn) CarromColors.Amber else CarromColors.TextMuted, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { showCustomize = true },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(CarromColors.Gold.copy(alpha = 0.22f)).border(1.dp, CarromColors.Gold, CircleShape).testTag("ludo_customize_btn"),
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Customize Ludo", tint = CarromColors.GoldBright, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape).testTag("ludo_pause_btn"),
                    ) {
                        Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = "Pause", tint = CarromColors.Sky, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { showRules = true },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(CarromColors.SurfaceElevated).border(1.dp, CarromColors.BorderSubtle, CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Ludo Rules", tint = CarromColors.TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // 2. Player Mode Selector Strip (1P vs AI, 1P vs 3 AI, 2P, 2P Dual Color, 3P, 4P)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LudoMode.entries.forEach { m ->
                    val sel = mode == m
                    Surface(
                        color = if (sel) CarromColors.Gold else CarromColors.SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .border(1.dp, if (sel) CarromColors.GoldBright else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                            .clickable { if (!isAnimating) resetMatch(m) },
                    ) {
                        Text(
                            text = if (isBangla) m.bnLabel else m.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) CarromColors.OnAccent else CarromColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // 3. TOP 2 DEDICATED PLAYER DICE PODS (RED TOP-LEFT • GREEN TOP-RIGHT)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LudoPlayerDicePod(
                    color = LudoColor.RED,
                    label = seatTitle(LudoColor.RED),
                    isPresent = LudoColor.RED in mode.activeColors,
                    isActiveTurn = LudoColor.RED == state.activeColor,
                    canRoll = LudoColor.RED == state.activeColor && state.isCurrentHuman && !state.hasRolled && !isAnimating && !isPaused && state.winnerColor == null,
                    diceValue = state.playerLastDice[LudoColor.RED] ?: 6,
                    homeCount = state.tokens[LudoColor.RED]?.count { it == LudoRulesEngine.HOME_GOAL } ?: 0,
                    diceSkin = diceSkin,
                    rotationDeg = if (LudoColor.RED == state.activeColor) diceRotation.value else 0f,
                    scale = if (LudoColor.RED == state.activeColor) diceScale.value else 1f,
                    isBangla = isBangla,
                    modifier = Modifier.weight(1f),
                    onRoll = { triggerDiceRoll() },
                )
                LudoPlayerDicePod(
                    color = LudoColor.GREEN,
                    label = if (mode.isDualColorTwoPlayer) seatTitle(LudoColor.GREEN) else seatTitle(LudoColor.GREEN),
                    isPresent = LudoColor.GREEN in mode.activeColors && !mode.isDualColorTwoPlayer || (mode.isDualColorTwoPlayer && true),
                    isActiveTurn = LudoColor.GREEN == state.activeColor,
                    canRoll = LudoColor.GREEN == state.activeColor && state.isCurrentHuman && !state.hasRolled && !isAnimating && !isPaused && state.winnerColor == null,
                    diceValue = state.playerLastDice[LudoColor.GREEN] ?: 6,
                    homeCount = state.tokens[LudoColor.GREEN]?.count { it == LudoRulesEngine.HOME_GOAL } ?: 0,
                    diceSkin = diceSkin,
                    rotationDeg = if (LudoColor.GREEN == state.activeColor) diceRotation.value else 0f,
                    scale = if (LudoColor.GREEN == state.activeColor) diceScale.value else 1f,
                    isBangla = isBangla,
                    modifier = Modifier.weight(1f),
                    onRoll = { triggerDiceRoll() },
                )
            }

            // 4. AUTHENTIC 15x15 INTERACTIVE LUDO BOARD CANVAS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.frameOuter)
                    .border(2.5.dp, theme.frameAccent, RoundedCornerShape(18.dp))
                    .padding(6.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .pointerInput(state, movableNow, isAnimating, isPaused) {
                            detectTapGestures { tap ->
                                if (movableNow.isEmpty() || isAnimating || isPaused) return@detectTapGestures
                                val cell = size.width / 15f
                                val hit = movableNow.minByOrNull { (col, idx) ->
                                    val prog = state.tokens[col]!![idx]
                                    val (r, c) = LudoBoardGeometry.tokenBoardCoord(col, idx, prog)
                                    hypot(tap.x - c * cell, tap.y - r * cell)
                                }
                                if (hit != null) {
                                    val prog = state.tokens[hit.first]!![hit.second]
                                    val (r, c) = LudoBoardGeometry.tokenBoardCoord(hit.first, hit.second, prog)
                                    if (hypot(tap.x - c * cell, tap.y - r * cell) <= cell * 1.75f) {
                                        executeTokenMove(hit.first, hit.second)
                                    }
                                }
                            }
                        }
                        .testTag("ludo_15x15_board"),
                ) {
                    val cell = size.width / 15f
                    drawRect(color = theme.cellLight, size = size)

                    // Draw 15x15 cells
                    for (r in 0..14) {
                        for (c in 0..14) {
                            val inCornerYard = (r < 6 && c < 6) || (r < 6 && c > 8) || (r > 8 && c < 6) || (r > 8 && c > 8)
                            val inCenter = r in 6..8 && c in 6..8
                            if (inCornerYard || inCenter) continue

                            val fill = when {
                                r == 7 && c in 1..5 -> LudoColor.RED.primary.copy(alpha = 0.85f)
                                c == 7 && r in 1..5 -> LudoColor.GREEN.primary.copy(alpha = 0.85f)
                                r == 7 && c in 9..13 -> LudoColor.YELLOW.primary.copy(alpha = 0.85f)
                                c == 7 && r in 9..13 -> LudoColor.BLUE.primary.copy(alpha = 0.85f)
                                r == 6 && c == 1 -> LudoColor.RED.primary
                                r == 1 && c == 8 -> LudoColor.GREEN.primary
                                r == 8 && c == 13 -> LudoColor.YELLOW.primary
                                r == 13 && c == 6 -> LudoColor.BLUE.primary
                                (r == 2 && c == 6) || (r == 6 && c == 12) || (r == 12 && c == 8) || (r == 8 && c == 2) -> theme.starBg
                                else -> theme.cellLight
                            }
                            drawRect(color = fill, topLeft = Offset(c * cell, r * cell), size = Size(cell, cell))
                            drawRect(color = theme.cellBorder, topLeft = Offset(c * cell, r * cell), size = Size(cell, cell), style = Stroke(width = 1f))
                        }
                    }

                    // 8 Safe Zone Stars
                    LudoBoardGeometry.safeTrackIndices.forEach { idx ->
                        val (r, c) = LudoBoardGeometry.mainTrack[idx]
                        drawStarIcon(center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell), outerR = cell * 0.34f, color = Color(0xFFD97706))
                    }

                    // 4 Corner Yards
                    val activeSet = state.activeColorsForTurn.toSet()
                    drawLudoYard(0, 0, LudoColor.RED, cell, theme.cellLight, LudoColor.RED in activeSet)
                    drawLudoYard(0, 9, LudoColor.GREEN, cell, theme.cellLight, LudoColor.GREEN in activeSet)
                    drawLudoYard(9, 9, LudoColor.YELLOW, cell, theme.cellLight, LudoColor.YELLOW in activeSet)
                    drawLudoYard(9, 0, LudoColor.BLUE, cell, theme.cellLight, LudoColor.BLUE in activeSet)

                    // Center Victory Triangles + Golden Crown
                    val cLeft = 6f * cell
                    val cTop = 6f * cell
                    val cRight = 9f * cell
                    val cBottom = 9f * cell
                    val cMid = Offset(7.5f * cell, 7.5f * cell)
                    drawTriangle(Offset(cLeft, cTop), Offset(cLeft, cBottom), cMid, LudoColor.RED.primary)
                    drawTriangle(Offset(cLeft, cTop), Offset(cRight, cTop), cMid, LudoColor.GREEN.primary)
                    drawTriangle(Offset(cRight, cTop), Offset(cRight, cBottom), cMid, LudoColor.YELLOW.primary)
                    drawTriangle(Offset(cLeft, cBottom), Offset(cRight, cBottom), cMid, LudoColor.BLUE.primary)
                    drawRect(color = theme.frameAccent, topLeft = Offset(cLeft, cTop), size = Size(3f * cell, 3f * cell), style = Stroke(width = 2.5f))
                    drawCircle(color = Color(0xFF1E1B18), radius = cell * 0.56f, center = cMid)
                    drawCircle(color = Color(0xFFFACC15), radius = cell * 0.56f, center = cMid, style = Stroke(width = 2.4f))
                    drawStarIcon(center = cMid, outerR = cell * 0.36f, color = Color(0xFFFDE047))

                    // Home Entry Celebration Burst!
                    if (homeEntryBurst.value < 1f) {
                        val p = homeEntryBurst.value
                        val a = (1f - p).coerceIn(0f, 1f)
                        drawCircle(color = Color(0xFFFDE047).copy(alpha = a), radius = cell * (0.6f + p * 2.2f), center = cMid, style = Stroke(width = 5f * a))
                        for (i in 0 until 12) {
                            val ang = i * (PI / 6.0)
                            drawCircle(
                                color = if (i % 2 == 0) Color(0xFFFACC15).copy(alpha = a) else Color(0xFF34D399).copy(alpha = a),
                                radius = 6f * a,
                                center = Offset(cMid.x + (cos(ang) * cell * (0.5f + p * 2.1f)).toFloat(), cMid.y + (sin(ang) * cell * (0.5f + p * 2.1f)).toFloat()),
                            )
                        }
                    }

                    // Directional Home Arrows
                    drawHomeArrow(Offset(0.5f * cell, 7.5f * cell), 0f, cell * 0.28f, LudoColor.RED.primary)
                    drawHomeArrow(Offset(7.5f * cell, 0.5f * cell), 90f, cell * 0.28f, LudoColor.GREEN.primary)
                    drawHomeArrow(Offset(14.5f * cell, 7.5f * cell), 180f, cell * 0.28f, LudoColor.YELLOW.primary)
                    drawHomeArrow(Offset(7.5f * cell, 14.5f * cell), 270f, cell * 0.28f, LudoColor.BLUE.primary)

                    // Draw All Tokens with Custom Token Skin & Parabolic Hop Bounce
                    val coordCounts = mutableMapOf<Pair<Int, Int>, Int>()
                    for (col in mode.activeColors) {
                        val list = state.tokens[col] ?: continue
                        list.forEachIndexed { idx, prog ->
                            val (fr, fc) = LudoBoardGeometry.tokenBoardCoord(col, idx, prog)
                            val key = (fr * 2).toInt() to (fc * 2).toInt()
                            val stackIdx = coordCounts[key] ?: 0
                            coordCounts[key] = stackIdx + 1
                            val offsetX = if (stackIdx == 0) 0f else ((stackIdx % 2) * 2 - 1) * cell * 0.16f
                            val offsetY = if (stackIdx < 2) 0f else cell * 0.14f
                            val isHopping = hoppingToken == (col to idx)
                            val liftPx = if (isHopping) hopBounce.value * cell * 0.52f else 0f
                            val groundCenter = Offset(fc * cell + offsetX, fr * cell + offsetY)
                            val pawnCenter = groundCenter - Offset(0f, liftPx)
                            val isMovable = (col to idx) in movableNow

                            if (isMovable) {
                                drawCircle(
                                    color = tokenSkin.glowColor.copy(alpha = 0.7f),
                                    radius = cell * 0.54f * highlightPulse,
                                    center = groundCenter,
                                    style = Stroke(width = 3.8f),
                                )
                            }
                            drawCustomLudoPawn(
                                ground = groundCenter,
                                head = pawnCenter,
                                cell = cell,
                                color = col,
                                skin = tokenSkin,
                                scale = if (isHopping) 1f + hopBounce.value * 0.15f else 1f,
                            )
                        }
                    }

                    // Capture Shockwave Particles
                    val burstSpot = state.lastCaptureCoord
                    if (burstSpot != null && captureBurst.value < 1f) {
                        val p = captureBurst.value
                        val a = (1f - p).coerceIn(0f, 1f)
                        val cx = burstSpot.second * cell
                        val cy = burstSpot.first * cell
                        drawCircle(color = Color(0xFFFACC15).copy(alpha = a), radius = cell * (0.4f + p * 1.4f), center = Offset(cx, cy), style = Stroke(width = 4f * a))
                        for (i in 0 until 8) {
                            val ang = i * (PI / 4.0)
                            drawCircle(
                                color = Color(0xFFFB7185).copy(alpha = a),
                                radius = 5f * a,
                                center = Offset(cx + (cos(ang) * cell * (0.3f + p * 1.3f)).toFloat(), cy + (sin(ang) * cell * (0.3f + p * 1.3f)).toFloat()),
                            )
                        }
                    }
                }

                // Special "6! EXTRA TURN!" Burst Banner overlay right on board!
                androidx.compose.animation.AnimatedVisibility(
                    visible = showSixBanner,
                    enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.5f),
                    exit = fadeOut(tween(200)),
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    Surface(
                        color = Color(0xEE18120B),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.border(2.dp, Color(0xFFFACC15), RoundedCornerShape(18.dp)),
                    ) {
                        Text(
                            text = if (isBangla) "🎲 ৬! এক্সট্রা টার্ন!" else "🎲 SIX! EXTRA TURN!",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // 5. BOTTOM 2 DEDICATED PLAYER DICE PODS (BLUE BOTTOM-LEFT • YELLOW BOTTOM-RIGHT)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LudoPlayerDicePod(
                    color = LudoColor.BLUE,
                    label = seatTitle(LudoColor.BLUE),
                    isPresent = LudoColor.BLUE in mode.activeColors && !mode.isDualColorTwoPlayer,
                    isActiveTurn = LudoColor.BLUE == state.activeColor && !mode.isDualColorTwoPlayer,
                    canRoll = LudoColor.BLUE == state.activeColor && !mode.isDualColorTwoPlayer && state.isCurrentHuman && !state.hasRolled && !isAnimating && !isPaused && state.winnerColor == null,
                    diceValue = state.playerLastDice[LudoColor.BLUE] ?: 6,
                    homeCount = state.tokens[LudoColor.BLUE]?.count { it == LudoRulesEngine.HOME_GOAL } ?: 0,
                    diceSkin = diceSkin,
                    rotationDeg = if (LudoColor.BLUE == state.activeColor) diceRotation.value else 0f,
                    scale = if (LudoColor.BLUE == state.activeColor) diceScale.value else 1f,
                    isBangla = isBangla,
                    modifier = Modifier.weight(1f),
                    onRoll = { triggerDiceRoll() },
                )
                LudoPlayerDicePod(
                    color = LudoColor.YELLOW,
                    label = seatTitle(LudoColor.YELLOW),
                    isPresent = LudoColor.YELLOW in mode.activeColors && !mode.isDualColorTwoPlayer,
                    isActiveTurn = LudoColor.YELLOW == state.activeColor && !mode.isDualColorTwoPlayer,
                    canRoll = LudoColor.YELLOW == state.activeColor && !mode.isDualColorTwoPlayer && state.isCurrentHuman && !state.hasRolled && !isAnimating && !isPaused && state.winnerColor == null,
                    diceValue = state.playerLastDice[LudoColor.YELLOW] ?: 6,
                    homeCount = state.tokens[LudoColor.YELLOW]?.count { it == LudoRulesEngine.HOME_GOAL } ?: 0,
                    diceSkin = diceSkin,
                    rotationDeg = if (LudoColor.YELLOW == state.activeColor) diceRotation.value else 0f,
                    scale = if (LudoColor.YELLOW == state.activeColor) diceScale.value else 1f,
                    isBangla = isBangla,
                    modifier = Modifier.weight(1f),
                    onRoll = { triggerDiceRoll() },
                )
            }

            // 6. Live Status Strip
            Surface(
                color = CarromColors.SurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, state.activeColor.primary.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(11.dp).clip(CircleShape).background(state.activeColor.primary))
                    Text(
                        text = state.statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = CarromColors.GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { resetMatch() }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = CarromColors.TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Pause & Resume Overlay
        AnimatedVisibility(visible = isPaused, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(0.82f).clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true).padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(if (isBangla) "খেলা পজ করা হয়েছে" else "GAME PAUSED", style = MaterialTheme.typography.headlineSmall, color = CarromColors.GoldBright)
                    Button(
                        onClick = { isPaused = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(if (isBangla) "আবার শুরু করুন" else "Resume Match", fontWeight = FontWeight.Bold) }
                    OutlinedButton(onClick = { resetMatch() }, modifier = Modifier.fillMaxWidth()) { Text(if (isBangla) "রিস্টার্ট করুন" else "Restart Match", color = CarromColors.TextPrimary) }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(if (isBangla) "হোমে ফিরুন" else "Exit to Home", color = CarromColors.QueenRuby) }
                }
            }
        }

        // Victory Celebration Overlay
        AnimatedVisibility(
            visible = state.winnerColor != null,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(180)),
        ) {
            val w = state.winnerColor
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                if (w != null && w in mode.humanColors) {
                    VictoryConfettiLayer(isVictory = true, modifier = Modifier.fillMaxSize())
                }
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
                        text = "👑 ${state.winnerLabel ?: "Winner"} Wins!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CarromColors.GoldBright,
                        textAlign = TextAlign.Center,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Home", color = CarromColors.TextPrimary) }
                        Button(
                            onClick = { resetMatch() },
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            modifier = Modifier.weight(1f),
                        ) { Text("Play Again", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    // Customization Dialog: 6 Board Themes + Custom Colors + 6 Dice Skins + 6 Token Skins
    if (showCustomize) {
        AlertDialog(
            onDismissRequest = { showCustomize = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text(if (isBangla) "লুডো বোর্ড, ডাইস ও গুটি থিম" else "Ludo Studio Customization", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(if (isBangla) "বোর্ড থিম (৬টি + কাস্টম)" else "Board Themes (6 Styles + Custom)", style = MaterialTheme.typography.labelLarge, color = CarromColors.Gold)
                    LudoCatalog.themes.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { t ->
                                val idx = LudoCatalog.themes.indexOf(t)
                                val sel = !customColorsEnabled && themeIdx == idx
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard)
                                        .border(1.dp, if (sel) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                        .clickable {
                                            customColorsEnabled = false
                                            themeIdx = idx
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(t.frameOuter).border(1.5.dp, t.frameAccent, CircleShape))
                                    Text(t.name, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }

                    Text("Custom Board Colors", style = MaterialTheme.typography.labelMedium, color = CarromColors.Sky)
                    val customPresets = listOf(
                        "Gold Noir" to (Color(0xFF14110F) to Color(0xFFFAF0DC)),
                        "Rose Pearl" to (Color(0xFF4C0519) to Color(0xFFFFF1F2)),
                        "Ocean Teal" to (Color(0xFF042F2E) to Color(0xFFE6FFFA)),
                        "Royal Plum" to (Color(0xFF2E1065) to Color(0xFFF5F3FF)),
                    )
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        customPresets.forEach { (label, pairCol) ->
                            Surface(
                                color = if (customColorsEnabled && customFrameColor == pairCol.first) CarromColors.Sky.copy(alpha = 0.25f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.dp, pairCol.first, RoundedCornerShape(10.dp))
                                    .clickable {
                                        customColorsEnabled = true
                                        customFrameColor = pairCol.first
                                        customCellColor = pairCol.second
                                    },
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                            }
                        }
                    }

                    Text(if (isBangla) "কাস্টম ডাইস স্কিন (৬টি)" else "Custom Dice Skins (6)", style = MaterialTheme.typography.labelLarge, color = CarromColors.Gold)
                    LudoCatalog.diceSkins.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { ds ->
                                val idx = LudoCatalog.diceSkins.indexOf(ds)
                                val sel = diceSkinIdx == idx
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard)
                                        .border(1.dp, if (sel) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                        .clickable { diceSkinIdx = idx }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(ds.bodyTop).border(1.5.dp, ds.border, RoundedCornerShape(4.dp)))
                                    Text(ds.name, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }

                    Text(if (isBangla) "কাস্টম টোকেন স্কিন (৬টি)" else "Custom Token Skins (6)", style = MaterialTheme.typography.labelLarge, color = CarromColors.Gold)
                    LudoCatalog.tokenSkins.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { ts ->
                                val idx = LudoCatalog.tokenSkins.indexOf(ts)
                                val sel = tokenSkinIdx == idx
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard)
                                        .border(1.dp, if (sel) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                        .clickable { tokenSkinIdx = idx }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(ts.glowColor).border(1.5.dp, ts.rimColor, CircleShape))
                                    Text(ts.name, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCustomize = false }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                    Text(if (isBangla) "সম্পন্ন" else "Apply", fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text(if (isBangla) "লুডো খেলার অফিশিয়াল নিয়ম" else "Official Ludo Rules", color = CarromColors.Gold) },
            text = {
                Text(
                    text = "• Each active player has their own dedicated Corner Dice.\n" +
                        "• Only the active turn's Dice is enabled; other players' Dice stay locked.\n" +
                        "• Roll a 6 to unlock a token from the Home Yard + earn an Extra Turn!\n" +
                        "• Capturing an opponent token or entering Home also grants an Extra Turn!\n" +
                        "• 2P Dual Color mode lets Player 1 control Red+Blue and Player 2 control Green+Yellow.\n" +
                        "• Star (★) squares are Safe Zones — tokens cannot be captured there.",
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
private fun LudoPlayerDicePod(
    color: LudoColor,
    label: String,
    isPresent: Boolean,
    isActiveTurn: Boolean,
    canRoll: Boolean,
    diceValue: Int,
    homeCount: Int,
    diceSkin: LudoDiceSkin,
    rotationDeg: Float,
    scale: Float,
    isBangla: Boolean,
    modifier: Modifier = Modifier,
    onRoll: () -> Unit,
) {
    if (!isPresent) {
        Spacer(modifier = modifier.height(54.dp))
        return
    }
    Row(
        modifier = modifier
            .alpha(if (isActiveTurn) 1f else 0.44f)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isActiveTurn) color.primary.copy(alpha = 0.22f) else CarromColors.SurfaceCard.copy(alpha = 0.75f))
            .border(
                width = if (isActiveTurn) 2.dp else 1.dp,
                color = if (isActiveTurn) color.primary else CarromColors.BorderSubtle,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(enabled = canRoll) { onRoll() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("ludo_dice_pod_${color.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CarromColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (idx < homeCount) Color(0xFFFACC15) else color.primary.copy(alpha = 0.35f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    )
                }
                Spacer(Modifier.width(3.dp))
                Text(
                    text = if (canRoll) (if (isBangla) "রোল!" else "ROLL!") else if (isActiveTurn) "ACTIVE" else "WAIT",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (canRoll) Color(0xFFFDE047) else CarromColors.TextMuted,
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        AnimatedPipDice(
            value = diceValue,
            accentColor = if (isActiveTurn) color.primary else CarromColors.BorderSubtle,
            rotationDeg = rotationDeg,
            scale = scale,
            enabled = canRoll,
            skin = diceSkin,
            sizeDp = 42,
            onClick = onRoll,
        )
    }
}

@Composable
fun AnimatedPipDice(
    value: Int,
    accentColor: Color,
    rotationDeg: Float,
    scale: Float,
    enabled: Boolean,
    skin: LudoDiceSkin = LudoCatalog.diceSkins.first(),
    sizeDp: Int = 54,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                rotationZ = rotationDeg
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(skin.bodyTop, skin.bodyBottom)))
            .border(2.2.dp, if (enabled) accentColor else skin.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding((sizeDp * 0.14f).dp)) {
            val w = size.width
            val h = size.height
            val r = w * 0.13f
            val pipColor = if (value == 6) skin.pipSix else skin.pipNormal
            val positions = when (value) {
                1 -> listOf(0.5f to 0.5f)
                2 -> listOf(0.22f to 0.22f, 0.78f to 0.78f)
                3 -> listOf(0.22f to 0.22f, 0.5f to 0.5f, 0.78f to 0.78f)
                4 -> listOf(0.22f to 0.22f, 0.78f to 0.22f, 0.22f to 0.78f, 0.78f to 0.78f)
                5 -> listOf(0.22f to 0.22f, 0.78f to 0.22f, 0.5f to 0.5f, 0.22f to 0.78f, 0.78f to 0.78f)
                else -> listOf(0.22f to 0.2f, 0.78f to 0.2f, 0.22f to 0.5f, 0.78f to 0.5f, 0.22f to 0.8f, 0.78f to 0.8f)
            }
            positions.forEach { (px, py) ->
                drawCircle(color = pipColor, radius = r, center = Offset(w * px, h * py))
            }
        }
    }
}

private fun DrawScope.drawLudoYard(
    startRow: Int,
    startCol: Int,
    color: LudoColor,
    cell: Float,
    innerBg: Color,
    isActive: Boolean,
) {
    val left = startCol * cell
    val top = startRow * cell
    val side = 6f * cell
    drawRect(color = color.primary, topLeft = Offset(left, top), size = Size(side, side))
    if (isActive) {
        drawRect(color = Color(0xFFFACC15), topLeft = Offset(left + 2f, top + 2f), size = Size(side - 4f, side - 4f), style = Stroke(width = 4f))
    }
    val pad = cell * 0.85f
    drawRoundRect(
        color = innerBg,
        topLeft = Offset(left + pad, top + pad),
        size = Size(side - pad * 2f, side - pad * 2f),
        cornerRadius = CornerRadius(14f, 14f),
    )
    for (i in 0..3) {
        val (fr, fc) = LudoBoardGeometry.yardSlotCoord(color, i)
        drawCircle(color = color.primary.copy(alpha = 0.22f), radius = cell * 0.52f, center = Offset(fc * cell, fr * cell))
        drawCircle(color = color.primary, radius = cell * 0.52f, center = Offset(fc * cell, fr * cell), style = Stroke(width = 2f))
    }
}

private fun DrawScope.drawTriangle(p1: Offset, p2: Offset, p3: Offset, color: Color) {
    val path = Path().apply {
        moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawStarIcon(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color.copy(alpha = 0.85f))
}

private fun DrawScope.drawHomeArrow(center: Offset, angleDeg: Float, r: Float, color: Color) {
    val rad = angleDeg * PI / 180.0
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()
    fun rot(x: Float, y: Float) = Offset(center.x + x * cosA - y * sinA, center.y + x * sinA + y * cosA)
    val path = Path().apply {
        moveTo(rot(r, 0f).x, rot(r, 0f).y)
        lineTo(rot(-r * 0.7f, -r * 0.65f).x, rot(-r * 0.7f, -r * 0.65f).y)
        lineTo(rot(-r * 0.35f, 0f).x, rot(-r * 0.35f, 0f).y)
        lineTo(rot(-r * 0.7f, r * 0.65f).x, rot(-r * 0.7f, r * 0.65f).y)
        close()
    }
    drawPath(path = path, color = color.copy(alpha = 0.88f))
}

private fun DrawScope.drawCustomLudoPawn(
    ground: Offset,
    head: Offset,
    cell: Float,
    color: LudoColor,
    skin: LudoTokenSkin,
    scale: Float,
) {
    val r = cell * 0.36f * scale
    drawCircle(color = Color.Black.copy(alpha = 0.34f), radius = r * 0.96f, center = ground + Offset(0f, cell * 0.12f))

    when (skin.style) {
        LudoTokenSkinStyle.ROYAL_PIN, LudoTokenSkinStyle.CROWN_JEWEL -> {
            val baseY = head.y + r * 0.42f
            val headTop = Offset(head.x, head.y - r * 0.48f)
            val pinPath = Path().apply {
                moveTo(head.x, baseY + r * 0.32f)
                lineTo(head.x - r * 0.86f, headTop.y + r * 0.2f)
                lineTo(head.x + r * 0.86f, headTop.y + r * 0.2f)
                close()
            }
            drawPath(pinPath, color = color.dark)
            drawCircle(color = skin.rimColor, radius = r * 0.94f, center = headTop)
            drawCircle(color = color.primary, radius = r * 0.76f, center = headTop)
            if (skin.style == LudoTokenSkinStyle.CROWN_JEWEL) {
                drawStarIcon(center = headTop, outerR = r * 0.48f, color = Color(0xFFFEF08A))
            } else {
                drawCircle(color = color.dark, radius = r * 0.42f, center = headTop, style = Stroke(width = 1.6f))
                drawCircle(color = Color.White.copy(alpha = 0.68f), radius = r * 0.26f, center = headTop - Offset(r * 0.24f, r * 0.24f))
            }
        }
        LudoTokenSkinStyle.NEON_ORB -> {
            drawCircle(color = color.primary.copy(alpha = 0.35f), radius = r * 1.18f, center = head)
            drawCircle(color = color.dark, radius = r * 0.92f, center = head)
            drawCircle(color = color.primary, radius = r * 0.76f, center = head)
            drawCircle(color = skin.rimColor, radius = r * 0.92f, center = head, style = Stroke(width = 2.2f))
            drawCircle(color = Color.White, radius = r * 0.25f, center = head - Offset(r * 0.2f, r * 0.2f))
        }
        LudoTokenSkinStyle.STAR_BADGE -> {
            drawCircle(color = skin.rimColor, radius = r * 0.96f, center = head)
            drawCircle(color = color.primary, radius = r * 0.80f, center = head)
            drawStarIcon(center = head, outerR = r * 0.56f, color = Color.White)
        }
        LudoTokenSkinStyle.CLASSIC_WOOD -> {
            drawCircle(color = Color(0xFF3E2215), radius = r * 0.96f, center = head)
            drawCircle(color = color.primary, radius = r * 0.82f, center = head)
            drawCircle(color = skin.rimColor, radius = r * 0.58f, center = head, style = Stroke(width = 2f))
            drawCircle(color = skin.rimColor, radius = r * 0.26f, center = head)
        }
        LudoTokenSkinStyle.DIAMOND_PUCK -> {
            val diamond = Path().apply {
                moveTo(head.x, head.y - r * 1.05f)
                lineTo(head.x + r * 0.98f, head.y)
                lineTo(head.x, head.y + r * 1.05f)
                lineTo(head.x - r * 0.98f, head.y)
                close()
            }
            drawPath(diamond, color = color.primary)
            drawPath(diamond, color = skin.rimColor, style = Stroke(width = 2.2f))
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = r * 0.26f, center = head)
        }
    }
}

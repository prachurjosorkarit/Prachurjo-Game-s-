package com.example.carrom.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carrom.engine.CarromPhysicsEngine
import com.example.carrom.model.BannerTone
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromRuleSet
import com.example.carrom.model.GameMode
import com.example.carrom.model.MatchPhase
import com.example.carrom.model.MatchState
import com.example.carrom.model.PlayerSide
import com.example.carrom.model.QueenState
import com.example.carrom.model.StrikerDesign
import com.example.carrom.ui.components.InGameNotificationFeed
import com.example.carrom.ui.components.InteractiveCarromBoard
import com.example.carrom.ui.components.MatchCalloutOverlay
import com.example.carrom.ui.components.PlayerEmoteBubble
import com.example.carrom.ui.components.StrikerEmblemBadge
import com.example.carrom.ui.components.VictoryConfettiLayer
import com.example.carrom.ui.components.goldShimmerSweep
import com.example.carrom.ui.components.springPressable
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.LocalCarromPalette
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubBackground
import com.example.carrom.ui.theme.clubCardSurface
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val QUICK_EMOJIS = listOf("🔥", "👏", "😎", "😱", "👑", "😂")
private val QUICK_CHATS = listOf("Good Luck!", "Nice Shot!", "Well Played!", "Watch This!", "Oops!", "GG!")

@Composable
fun MatchArenaScreen(
    match: MatchState,
    career: CareerProfile,
    onMoveStriker: (Float) -> Unit,
    onAimDrag: (Float, Float, Float) -> Unit,
    onAimRelease: () -> Unit,
    onAimCancel: () -> Unit,
    onAimTowardPoint: (Float, Float) -> Unit,
    onSetShotPower: (Float) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleTabletopFlip: () -> Unit,
    onReRackPractice: () -> Unit,
    onSendEmote: (String) -> Unit,
    onRematch: () -> Unit,
    onExitToLobby: () -> Unit,
    onTogglePause: () -> Unit = {},
    onReplayShot: (Boolean) -> Unit = {},
    onSaveAndExit: () -> Unit = onExitToLobby,
) {
    var showPauseDialog by remember { mutableStateOf(false) }
    var showFoulPulse by remember { mutableStateOf(false) }
    var showEmoteTray by remember { mutableStateOf(false) }

    // Smooth board spring-in entrance when entering a match
    val boardEntrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        boardEntrance.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        )
    }

    LaunchedEffect(match.foulFlashTick) {
        if (match.foulFlashTick > 0) {
            showFoulPulse = true
            delay(460L)
            showFoulPulse = false
        }
    }

    BackHandler(enabled = true) {
        when {
            showEmoteTray -> showEmoteTray = false
            match.phase == MatchPhase.ROUND_OVER -> onExitToLobby()
            else -> showPauseDialog = !showPauseDialog
        }
    }

    val boardDesign = remember(
        career.equippedBoardId,
        career.customBoardEnabled,
        career.customBoardFrameHex,
        career.customBoardSurfaceHex,
        career.customBoardAccentHex,
    ) { CarromCatalog.effectiveBoard(career) }
    val strikerDesign = remember(career.equippedStrikerId) { CarromCatalog.strikerById(career.equippedStrikerId) }
    val puckSet = remember(career.equippedPuckSetId) { CarromCatalog.puckSetById(career.equippedPuckSetId) }
    val trailFx = remember(career.equippedTrailId) { CarromCatalog.trailById(career.equippedTrailId) }

    val isHumanTurn = match.phase == MatchPhase.POSITIONING || match.phase == MatchPhase.AIMING
    val isPassAndPlay = match.mode == GameMode.PASS_AND_PLAY ||
        match.mode == GameMode.THREE_PLAYER ||
        match.mode == GameMode.FOUR_PLAYER_2V2
    val isPractice = match.mode == GameMode.PRACTICE
    val isSoloArcade = match.mode == GameMode.PRACTICE || match.mode == GameMode.TIME_ATTACK ||
        match.mode == GameMode.SURVIVAL || match.mode == GameMode.TRICK_SHOT ||
        match.mode == GameMode.TARGET_CHALLENGE || match.mode == GameMode.QUEEN_CHALLENGE ||
        match.mode == GameMode.GOLDEN_SHOT
    val isFreestyle = match.ruleSet == CarromRuleSet.FREESTYLE ||
        match.mode == GameMode.POINT_MODE ||
        match.mode == GameMode.FREESTYLE ||
        isSoloArcade

    val canControlBoard = !match.isAiVsAi && !match.isPaused && isHumanTurn && (isPassAndPlay || match.activeTurn == PlayerSide.PLAYER_1)
    val canSlideBottomRail = !match.isAiVsAi && !match.isPaused && isHumanTurn && match.activeTurn == PlayerSide.PLAYER_1
    val canSlideTopRail = !match.isAiVsAi && !match.isPaused && isHumanTurn && isPassAndPlay && match.activeTurn == PlayerSide.PLAYER_2

    val activePowerRatio = match.aimTrajectory?.powerRatio ?: match.manualPowerRatio
    val hasValidAim = match.phase == MatchPhase.AIMING && match.aimTrajectory != null && !match.aimTrajectory.isCancelZone
    val isPocketLock = hasValidAim && match.aimTrajectory?.isPocketLock == true

    val foulEdgeAlpha by animateColorAsState(
        targetValue = if (showFoulPulse) CarromColors.QueenRuby.copy(alpha = 0.48f) else Color.Transparent,
        animationSpec = tween(220),
        label = "foul_edge",
    )

    val modeTag: String = remember(
        match.mode,
        match.ruleSet,
        match.aiDifficulty,
        match.activeTournamentId,
        match.activeTournamentRound,
        match.activeChallengeId,
        match.practiceSubMode,
        match.pointTarget,
        match.careerStageIndex,
    ) {
        when (match.mode) {
            GameMode.CLASSIC -> "CLASSIC • ${match.aiDifficulty.label.uppercase()}"
            GameMode.FREESTYLE -> "FREESTYLE • ${match.aiDifficulty.label.uppercase()}"
            GameMode.VS_AI -> "${match.aiDifficulty.label.uppercase()} • ${match.ruleSet.label.uppercase()}"
            GameMode.DISC_POOL -> "DISC POOL • ${match.aiDifficulty.label.uppercase()}"
            GameMode.POINT_MODE -> "POINT MODE • ${match.pointTarget} PTS"
            GameMode.PASS_AND_PLAY -> "2P PASS & PLAY"
            GameMode.THREE_PLAYER -> "3-PLAYER BATTLE"
            GameMode.FOUR_PLAYER_2V2 -> if (match.isTeam2v2) "2v2 TEAM DOUBLES" else "4-PLAYER BATTLE"
            GameMode.AI_VS_AI -> "AI VS AI EXHIBITION"
            GameMode.GOLDEN_SHOT -> "GOLDEN SHOT"
            GameMode.TIME_ATTACK -> "TIME ATTACK"
            GameMode.TARGET_CHALLENGE -> "TARGET CHALLENGE"
            GameMode.QUEEN_CHALLENGE -> "QUEEN CHALLENGE"
            GameMode.SURVIVAL -> "SURVIVAL"
            GameMode.CAREER -> "CAREER STAGE ${(match.careerStageIndex + 1).coerceAtLeast(1)}"
            GameMode.CUSTOM_MATCH -> "CUSTOM MATCH"
            GameMode.TRICK_SHOT -> {
                val c = match.activeChallengeId?.let { CarromCatalog.challengeById(it) }
                "TRICK-SHOT LVL ${c?.levelNumber ?: 1}"
            }
            GameMode.PRACTICE -> match.practiceSubMode.label.uppercase()
            GameMode.TOURNAMENT -> {
                val cup = match.activeTournamentId?.let { CarromCatalog.tournamentById(it) }
                val roundName = cup?.rounds?.getOrNull(match.activeTournamentRound)?.first ?: "Cup"
                "${cup?.name?.uppercase() ?: "CUP"} • ${roundName.uppercase()}"
            }
        }
    }

    val timerFraction = if (match.isTurnTimerActive && match.turnTimeLimit > 0) {
        (match.turnTimeRemaining.toFloat() / match.turnTimeLimit.toFloat()).coerceIn(0f, 1f)
    } else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clubBackground()
            .border(width = if (showFoulPulse) 4.dp else 0.dp, color = foulEdgeAlpha),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            val isWideLayout = maxWidth >= 640.dp && maxWidth > maxHeight

            val boardSlot: @Composable (Modifier) -> Unit = { mod ->
                Box(
                    modifier = mod.graphicsLayer {
                        val p = boardEntrance.value
                        alpha = p.coerceIn(0f, 1f)
                        val s = (0.92f + p * 0.08f) * match.boardSizeScale.coerceIn(0.84f, 1.04f)
                        scaleX = s
                        scaleY = s
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    InteractiveCarromBoard(
                        board = boardDesign,
                        strikerDesign = strikerDesign,
                        puckSet = puckSet,
                        pieces = match.pieces,
                        activeTurn = match.activeTurn,
                        isInteractive = canControlBoard,
                        isStrikerValid = match.isStrikerPositionValid,
                        aimTrajectory = match.aimTrajectory,
                        trailFx = trailFx,
                        visualEffects = match.visualEffects,
                        strikerTrail = match.strikerTrail,
                        onAimDrag = onAimDrag,
                        onAimRelease = onAimRelease,
                        onAimCancel = onAimCancel,
                        onAimTowardPoint = onAimTowardPoint,
                        onBaselineDrag = onMoveStriker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("carrom_board_canvas"),
                    )

                    // Hero Carrom Pool Callout Pill over upper board
                    MatchCalloutOverlay(
                        title = match.calloutTitle,
                        subtitle = match.calloutSubtitle,
                        tone = match.calloutTone,
                        tick = match.calloutTick,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 14.dp),
                    )

                    // Live Stacked In-Game Event Notifications at bottom-edge inside board frame
                    InGameNotificationFeed(
                        notices = match.inGameNotices,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    )
                }
            }

            // Carrom Pool Top Bar: Pause + Pot/Mode Crest + Sound / Flip / Re-rack
            val topUtilityBar: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (!match.isPaused) onTogglePause()
                                showPauseDialog = true
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CarromColors.SurfaceElevated)
                                .border(1.dp, CarromColors.BorderGold, CircleShape)
                                .testTag("match_pause_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = "Pause Match",
                                tint = CarromColors.Gold,
                                modifier = Modifier.size(19.dp),
                            )
                        }

                        if (match.hasLastShotReplay && !match.isReplayingShot && match.phase != MatchPhase.SIMULATING) {
                            Surface(
                                color = CarromColors.Sky.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .border(1.dp, CarromColors.Sky.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                    .clickable { onReplayShot(true) }
                                    .testTag("match_slowmo_replay_button"),
                            ) {
                                Text(
                                    text = "0.4x ↺",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = CarromColors.Sky,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }
                        }

                        if (isPassAndPlay) {
                            IconButton(
                                onClick = onToggleTabletopFlip,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (match.isTabletopFlipEnabled) CarromColors.Gold.copy(alpha = 0.25f) else CarromColors.SurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (match.isTabletopFlipEnabled) CarromColors.Gold else CarromColors.BorderSubtle,
                                        CircleShape,
                                    )
                                    .testTag("match_tabletop_flip_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ScreenRotation,
                                    contentDescription = "Flip Top Controls 180 Degrees",
                                    tint = if (match.isTabletopFlipEnabled) CarromColors.GoldBright else CarromColors.TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        if (isPractice) {
                            IconButton(
                                onClick = onReRackPractice,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CarromColors.Emerald.copy(alpha = 0.20f))
                                    .border(1.dp, CarromColors.Emerald, CircleShape)
                                    .testTag("practice_rerack_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Re-Rack Practice Board",
                                    tint = CarromColors.Emerald,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }

                    // Center Carrom Pool Pot / Mode / Live Timer Crest
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = CarromColors.SurfaceElevated,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.border(1.dp, CarromColors.BorderGold, RoundedCornerShape(999.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (match.matchPotCoins > 0) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = CarromColors.Amber,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "${match.matchPotCoins}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.Amber,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CarromColors.TextSecondary,
                                    )
                                }
                                Text(
                                    text = modeTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CarromColors.Gold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Mode-specific live pill (Time Attack / Survival / Trick-Shot / Combo / Speed)
                        if (match.mode == GameMode.TIME_ATTACK) {
                            val mins = match.timeRemainingSeconds / 60
                            val secs = match.timeRemainingSeconds % 60
                            val urgent = match.timeRemainingSeconds <= 15
                            val timerCol = if (urgent) CarromColors.QueenRuby else CarromColors.Amber
                            Surface(
                                color = timerCol.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, timerCol, RoundedCornerShape(999.dp)),
                            ) {
                                Text(
                                    text = "%02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                                    color = timerCol,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .testTag("time_attack_timer"),
                                )
                            }
                        } else if (match.mode == GameMode.SURVIVAL) {
                            Surface(
                                color = CarromColors.Amber.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, CarromColors.Amber, RoundedCornerShape(999.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "x${match.survivalStreakCount}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.GoldBright,
                                    )
                                }
                            }
                        } else if (match.mode == GameMode.TRICK_SHOT || match.mode == GameMode.TARGET_CHALLENGE || match.mode == GameMode.QUEEN_CHALLENGE) {
                            Surface(
                                color = CarromColors.Emerald.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, CarromColors.Emerald, RoundedCornerShape(999.dp)),
                            ) {
                                Text(
                                    text = "${match.shotsRemaining} SHOTS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = CarromColors.Emerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        } else if (match.currentCombo >= 2) {
                            Surface(
                                color = CarromColors.Amber.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, CarromColors.Amber, RoundedCornerShape(999.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${match.currentCombo}x",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.GoldBright,
                                    )
                                }
                            }
                        } else if (match.lastShotSpeedKmh > 0) {
                            Surface(
                                color = CarromColors.Sky.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, CarromColors.Sky.copy(alpha = 0.5f), RoundedCornerShape(999.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(Icons.Default.Speed, contentDescription = null, tint = CarromColors.Sky, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${match.lastShotSpeedKmh}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.Sky,
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = { onToggleSound(!career.soundEnabled) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(CarromColors.SurfaceElevated)
                            .border(1.dp, CarromColors.BorderSubtle, CircleShape)
                            .testTag("match_sound_toggle"),
                    ) {
                        Icon(
                            imageVector = if (career.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (career.soundEnabled) "Mute Sound" else "Enable Sound",
                            tint = if (career.soundEnabled) CarromColors.TextPrimary else CarromColors.TextSecondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            // Authentic Carrom Pool Side-by-Side VS Header with Circular Turn Timer Rings & Speech Bubbles!
            val vsPlayersHeader: @Composable () -> Unit = {
                if (!isSoloArcade) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CarromPoolPlayerBadge(
                                name = match.player1Name,
                                statText = if (isFreestyle) "${match.scoreP1} pts" else "${match.whitePocketed}/9",
                                isActiveTurn = match.activeTurn == PlayerSide.PLAYER_1 && match.phase != MatchPhase.ROUND_OVER,
                                turnTimerFraction = if (match.activeTurn == PlayerSide.PLAYER_1) timerFraction else 0f,
                                turnSeconds = match.turnTimeRemaining,
                                showTimer = match.isTurnTimerActive && match.activeTurn == PlayerSide.PLAYER_1 && isHumanTurn,
                                queenStatus = when (match.queenState) {
                                    QueenState.PENDING_COVER_P1 -> "COVER!"
                                    QueenState.COVERED_P1 -> "QUEEN"
                                    else -> null
                                },
                                coinFill = puckSet.whiteFill,
                                coinRim = puckSet.whiteRim,
                                isAi = false,
                                alignEnd = false,
                                modifier = Modifier.weight(1f),
                            )

                            CarromPoolPlayerBadge(
                                name = match.player2Name,
                                statText = if (isFreestyle) "${match.scoreP2} pts" else "${match.blackPocketed}/9",
                                isActiveTurn = match.activeTurn == PlayerSide.PLAYER_2 && match.phase != MatchPhase.ROUND_OVER,
                                turnTimerFraction = if (match.activeTurn == PlayerSide.PLAYER_2) timerFraction else 0f,
                                turnSeconds = match.turnTimeRemaining,
                                showTimer = match.isTurnTimerActive && match.activeTurn == PlayerSide.PLAYER_2 && isHumanTurn,
                                queenStatus = when (match.queenState) {
                                    QueenState.PENDING_COVER_P2 -> "COVER!"
                                    QueenState.COVERED_P2 -> "QUEEN"
                                    else -> null
                                },
                                coinFill = puckSet.blackFill,
                                coinRim = puckSet.blackRim,
                                isAi = !isPassAndPlay,
                                alignEnd = true,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Floating Quick-Chat / Emote Speech Bubbles!
                        PlayerEmoteBubble(
                            emote = match.activeEmoteP1,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = 8.dp, y = 18.dp),
                        )
                        PlayerEmoteBubble(
                            emote = match.activeEmoteP2,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-8).dp, y = 18.dp),
                        )
                    }
                } else {
                    // Solo Arcade Header (Time Attack, Survival, Trick-Shot, Practice)
                    CarromPoolPlayerBadge(
                        name = match.player1Name,
                        statText = when (match.mode) {
                            GameMode.TIME_ATTACK -> "${match.scoreP1} pts • Best ${career.bestTimeAttackScore}"
                            GameMode.SURVIVAL -> "Streak x${match.survivalStreakCount} • ${match.shotsRemaining} shots • ${match.scoreP1} pts"
                            GameMode.TRICK_SHOT -> "${match.shotsRemaining} shots remaining"
                            GameMode.TARGET_CHALLENGE -> {
                                val goal = match.targetCoinIds.size.coerceAtLeast(1)
                                val done = match.pieces.count { it.id in match.targetCoinIds && it.isPocketed }
                                "$done/$goal Targets • ${match.shotsRemaining} shots"
                            }
                            GameMode.QUEEN_CHALLENGE -> "Pocket & Cover Queen • ${match.shotsRemaining} shots"
                            GameMode.GOLDEN_SHOT -> "Stop Red Queen in Bullseye • ${match.shotsRemaining} shot"
                            else -> "${match.scoreP1} pts • ${match.practiceSubMode.label}"
                        },
                        isActiveTurn = true,
                        turnTimerFraction = 1f,
                        turnSeconds = 0,
                        showTimer = false,
                        queenStatus = when (match.queenState) {
                            QueenState.PENDING_COVER_P1 -> "COVER!"
                            QueenState.COVERED_P1 -> "QUEEN"
                            else -> null
                        },
                        coinFill = puckSet.whiteFill,
                        coinRim = puckSet.whiteRim,
                        isAi = false,
                        alignEnd = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            val topRotationMod = if (isPassAndPlay && match.isTabletopFlipEnabled) {
                Modifier.graphicsLayer { rotationZ = 180f }
            } else {
                Modifier
            }

            // TOP CARROM POOL STRIKER SLIDER — Dedicated Player 2 slide rail on TOP in 2P Pass & Play!
            val topStrikerRail: @Composable () -> Unit = {
                if (isPassAndPlay) {
                    val invertValue = match.isTabletopFlipEnabled
                    val sliderVal = if (invertValue) {
                        (CarromPhysicsEngine.BASELINE_MIN_X + CarromPhysicsEngine.BASELINE_MAX_X) - match.strikerX
                    } else {
                        match.strikerX
                    }
                    CarromPoolStrikerSlider(
                        strikerX = sliderVal,
                        strikerDesign = strikerDesign,
                        enabled = canSlideTopRail,
                        isValidSpot = if (canSlideTopRail) match.isStrikerPositionValid else true,
                        onMoveStriker = { newVal ->
                            val mapped = if (invertValue) {
                                (CarromPhysicsEngine.BASELINE_MIN_X + CarromPhysicsEngine.BASELINE_MAX_X) - newVal
                            } else {
                                newVal
                            }
                            onMoveStriker(mapped)
                        },
                        sliderTag = "striker_top_slider",
                        modifier = topRotationMod,
                    )
                }
            }

            // BOTTOM CARROM POOL STRIKER SLIDER — Signature Glowing Grooved Track + Striker Puck Handle!
            val bottomStrikerRail: @Composable () -> Unit = {
                CarromPoolStrikerSlider(
                    strikerX = match.strikerX,
                    strikerDesign = strikerDesign,
                    enabled = canSlideBottomRail,
                    isValidSpot = if (canSlideBottomRail) match.isStrikerPositionValid else true,
                    onMoveStriker = onMoveStriker,
                    sliderTag = "striker_position_slider",
                )
            }

            // Compact Bottom Action Dock: Emote Chat Button + Live Power / Pocket-Lock Bar + Strike Button
            val bottomActionDock: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    // Expandable Carrom Pool Emote & Quick-Chat Drawer
                    AnimatedVisibility(
                        visible = showEmoteTray,
                        enter = expandVertically() + fadeIn(tween(150)),
                        exit = shrinkVertically() + fadeOut(tween(140)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clubCardSurface(shape = RoundedCornerShape(16.dp), highlightBorder = true)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                QUICK_EMOJIS.forEach { emoji ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(CarromColors.SurfaceElevated)
                                            .border(1.dp, CarromColors.BorderSubtle, CircleShape)
                                            .springPressable {
                                                onSendEmote(emoji)
                                                showEmoteTray = false
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(text = emoji, fontSize = 19.sp)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                QUICK_CHATS.forEach { phrase ->
                                    Surface(
                                        color = CarromColors.SurfaceElevated,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .border(1.dp, CarromColors.BorderGold, RoundedCornerShape(999.dp))
                                            .springPressable {
                                                onSendEmote(phrase)
                                                showEmoteTray = false
                                            },
                                    ) {
                                        Text(
                                            text = phrase,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CarromColors.TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    PowerAndStrikeBar(
                        powerRatio = activePowerRatio,
                        enabled = canControlBoard && match.isStrikerPositionValid,
                        hasLockedAim = hasValidAim,
                        isPocketLock = isPocketLock,
                        isCancelZone = match.aimTrajectory?.isCancelZone == true,
                        showEmoteButton = !isSoloArcade,
                        isEmoteOpen = showEmoteTray,
                        onToggleEmote = { showEmoteTray = !showEmoteTray },
                        onPowerChange = onSetShotPower,
                        onStrike = onAimRelease,
                        onCancelAim = onAimCancel,
                    )
                }
            }

            if (isWideLayout) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.18f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        boardSlot(
                            Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.82f)
                            .fillMaxHeight()
                            .widthIn(max = 420.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            topUtilityBar()
                            vsPlayersHeader()
                            topStrikerRail()
                            TurnStatusBanner(
                                message = match.bannerMessage,
                                tone = match.bannerAccent,
                                isInvalidSpot = !match.isStrikerPositionValid && canControlBoard,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            bottomStrikerRail()
                            bottomActionDock()
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        topUtilityBar()
                        vsPlayersHeader()
                        topStrikerRail()
                        TurnStatusBanner(
                            message = match.bannerMessage,
                            tone = match.bannerAccent,
                            isInvalidSpot = !match.isStrikerPositionValid && canControlBoard,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        boardSlot(Modifier.fillMaxWidth())
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        bottomStrikerRail()
                        bottomActionDock()
                    }
                }
            }
        }

        // Victory Celebration Overlay with Animated Confetti!
        AnimatedVisibility(
            visible = match.phase == MatchPhase.ROUND_OVER && match.winner != null,
            enter = fadeIn(tween(240)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
            exit = fadeOut(tween(180)),
        ) {
            VictoryOverlay(
                match = match,
                onRematchOrNext = onRematch,
                onExitToLobby = onExitToLobby,
            )
        }

        // Pause & Quick Controls Modal
        if (showPauseDialog) {
            AlertDialog(
                onDismissRequest = {
                    showPauseDialog = false
                    if (match.isPaused) onTogglePause()
                },
                containerColor = CarromColors.SurfaceElevated,
                titleContentColor = CarromColors.TextPrimary,
                textContentColor = CarromColors.TextSecondary,
                title = {
                    Text(
                        text = "Match Paused",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CarromColors.Gold,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Carrom Controls & Replay:",
                            style = MaterialTheme.typography.titleSmall,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = "• Slide Striker: Drag the glowing Striker Slider below the board (or drag directly along the baseline).\n" +
                                "• Pull Back & Shoot: Drag back on the striker ring — OR anywhere on the board — and release to FIRE!\n" +
                                "• Cancel Shot: Pull back to the center red × ring and release.\n" +
                                "• Tap-to-Aim: Quick-tap any coin to lock aim, tune power, and tap STRIKE.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (match.hasLastShotReplay) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        showPauseDialog = false
                                        if (match.isPaused) onTogglePause()
                                        onReplayShot(false)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Shot Replay", style = MaterialTheme.typography.labelSmall, color = CarromColors.Gold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        showPauseDialog = false
                                        if (match.isPaused) onTogglePause()
                                        onReplayShot(true)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Slow-Mo 0.4x", style = MaterialTheme.typography.labelSmall, color = CarromColors.Sky)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showPauseDialog = false
                            if (match.isPaused) onTogglePause()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.testTag("pause_resume_button"),
                    ) {
                        Text("Resume", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                showPauseDialog = false
                                onRematch()
                            },
                            modifier = Modifier.testTag("pause_restart_button"),
                        ) {
                            Text("Restart", color = CarromColors.Sky)
                        }
                        TextButton(
                            onClick = {
                                showPauseDialog = false
                                onSaveAndExit()
                            },
                            modifier = Modifier.testTag("pause_save_exit_button"),
                        ) {
                            Text("Save & Exit", color = CarromColors.Emerald)
                        }
                        TextButton(
                            onClick = {
                                showPauseDialog = false
                                onExitToLobby()
                            },
                            modifier = Modifier.testTag("pause_exit_button"),
                        ) {
                            Text("Exit", color = CarromColors.QueenRuby)
                        }
                    }
                },
            )
        }
    }
}

/**
 * Authentic Carrom Pool Side-by-Side Player Card with Circular 25s Countdown Timer Ring!
 */
@Composable
private fun CarromPoolPlayerBadge(
    name: String,
    statText: String,
    isActiveTurn: Boolean,
    turnTimerFraction: Float,
    turnSeconds: Int,
    showTimer: Boolean,
    queenStatus: String?,
    coinFill: Color,
    coinRim: Color,
    isAi: Boolean,
    alignEnd: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    val animatedFrac by animateFloatAsState(
        targetValue = if (showTimer) turnTimerFraction else if (isActiveTurn) 1f else 0f,
        animationSpec = tween(320),
        label = "turn_timer_arc",
    )
    val timerColor = when {
        showTimer && turnSeconds <= 5 -> Color(0xFFEF4444)
        showTimer && turnSeconds <= 11 -> palette.amber
        else -> palette.emerald
    }

    Row(
        modifier = modifier
            .clubCardSurface(shape = RoundedCornerShape(16.dp), highlightBorder = isActiveTurn)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
    ) {
        val avatarSlot: @Composable () -> Unit = {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 3.2.dp.toPx()
                    val r = (minOf(size.width, size.height) - strokeW) / 2f
                    val topLeft = Offset((size.width - r * 2f) / 2f, (size.height - r * 2f) / 2f)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = r,
                        style = Stroke(width = strokeW),
                    )
                    if (isActiveTurn) {
                        drawArc(
                            color = timerColor,
                            startAngle = -90f,
                            sweepAngle = (360f * animatedFrac).coerceIn(6f, 360f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (isActiveTurn) palette.surfaceElevated else palette.bgMid),
                    contentAlignment = Alignment.Center,
                ) {
                    if (showTimer && turnSeconds <= 9) {
                        Text(
                            text = "$turnSeconds",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                            color = timerColor,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    } else {
                        Icon(
                            imageVector = if (isAi) Icons.Default.SmartToy else Icons.Default.Person,
                            contentDescription = name,
                            tint = if (isActiveTurn) palette.goldBright else palette.textSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }

        val infoSlot: @Composable () -> Unit = {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!alignEnd) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActiveTurn) palette.goldBright else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    if (queenStatus != null) {
                        Surface(
                            color = palette.queenRuby.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.border(1.dp, palette.queenRuby, RoundedCornerShape(6.dp)),
                        ) {
                            Text(
                                text = queenStatus,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color(0xFFFFB3C1),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                    if (alignEnd) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActiveTurn) palette.goldBright else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (!alignEnd) {
                        MiniCoinDot(fill = coinFill, rim = coinRim)
                    }
                    Text(
                        text = statText,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                    if (alignEnd) {
                        MiniCoinDot(fill = coinFill, rim = coinRim)
                    }
                }
            }
        }

        if (!alignEnd) {
            avatarSlot()
            Spacer(modifier = Modifier.width(7.dp))
            infoSlot()
        } else {
            infoSlot()
            Spacer(modifier = Modifier.width(7.dp))
            avatarSlot()
        }
    }
}

@Composable
private fun MiniCoinDot(fill: Color, rim: Color) {
    Canvas(modifier = Modifier.size(13.dp)) {
        val r = minOf(size.width, size.height) * 0.48f
        drawCircle(color = rim, radius = r)
        drawCircle(color = fill, radius = r * 0.76f)
    }
}

/**
 * Authentic Carrom Pool Signature Striker Slider Bar:
 * Glowing recessed metallic/glass rail with directional arrows and a live draggable
 * circular Striker Puck Handle rendering the player's actual equipped Striker design!
 */
@Composable
private fun CarromPoolStrikerSlider(
    strikerX: Float,
    strikerDesign: StrikerDesign,
    enabled: Boolean,
    isValidSpot: Boolean,
    onMoveStriker: (Float) -> Unit,
    sliderTag: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    val minX = CarromPhysicsEngine.BASELINE_MIN_X
    val maxX = CarromPhysicsEngine.BASELINE_MAX_X
    val fraction = ((strikerX - minX) / (maxX - minX)).coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    val latestEnabled by rememberUpdatedState(enabled)
    val latestOnMove by rememberUpdatedState(onMoveStriker)

    val handleScale by animateFloatAsState(
        targetValue = if (isDragging) 1.18f else if (enabled) 1.0f else 0.88f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "striker_slider_handle_scale",
    )

    val ringColor = when {
        !isValidSpot -> Color(0xFFEF4444)
        isDragging -> palette.emerald
        enabled -> palette.gold
        else -> palette.textSecondary.copy(alpha = 0.35f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(999.dp), highlightBorder = enabled && isValidSpot)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Slide Striker Left",
            tint = if (enabled) palette.gold else palette.textSecondary.copy(alpha = 0.30f),
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled) { onMoveStriker(strikerX - 0.04f) }
                .padding(4.dp),
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (!latestEnabled) return@awaitEachGesture
                        down.consume()
                        isDragging = true
                        val padPx = 20.dp.toPx()
                        val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                        val startFrac = ((down.position.x - padPx) / usable).coerceIn(0f, 1f)
                        latestOnMove(minX + startFrac * (maxX - minX))

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                change.consume()
                                isDragging = false
                                break
                            }
                            val f = ((change.position.x - padPx) / usable).coerceIn(0f, 1f)
                            latestOnMove(minX + f * (maxX - minX))
                            change.consume()
                        }
                    }
                }
                .testTag(sliderTag),
            contentAlignment = Alignment.CenterStart,
        ) {
            val density = LocalDensity.current
            val handleSizeDp = 36.dp
            val handleSizePx = with(density) { handleSizeDp.toPx() }
            val trackWidthPx = with(density) { maxWidth.toPx() }
            val travelPx = (trackWidthPx - handleSizePx).coerceAtLeast(1f)
            val handleOffsetPx = (fraction * travelPx).roundToInt()

            // Recessed Carrom Pool Metallic Groove Track
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val grooveH = 12.dp.toPx()
                val topY = (h - grooveH) / 2f
                val corner = CornerRadius(grooveH / 2f, grooveH / 2f)

                drawRoundRect(
                    color = palette.bgDeep.copy(alpha = 0.88f),
                    topLeft = Offset(8.dp.toPx(), topY),
                    size = Size((w - 16.dp.toPx()).coerceAtLeast(1f), grooveH),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = if (enabled) ringColor.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f),
                    topLeft = Offset(8.dp.toPx(), topY),
                    size = Size((w - 16.dp.toPx()).coerceAtLeast(1f), grooveH),
                    cornerRadius = corner,
                    style = Stroke(width = 1.2.dp.toPx()),
                )

                // Center & Quarter Calibration Dots
                for (mark in listOf(0.25f, 0.50f, 0.75f)) {
                    val mx = 18.dp.toPx() + (w - 36.dp.toPx()) * mark
                    drawCircle(
                        color = if (mark == 0.50f) palette.gold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.25f),
                        radius = if (mark == 0.50f) 3.dp.toPx() else 2.dp.toPx(),
                        center = Offset(mx, h / 2f),
                    )
                }
            }

            // Draggable Equipped Striker Puck Handle!
            Box(
                modifier = Modifier
                    .offset { IntOffset(handleOffsetPx, 0) }
                    .size(handleSizeDp)
                    .graphicsLayer {
                        scaleX = handleScale
                        scaleY = handleScale
                        alpha = if (enabled) 1f else 0.45f
                    }
                    .shadow(if (isDragging) 12.dp else 6.dp, CircleShape, spotColor = ringColor)
                    .clip(CircleShape)
                    .background(palette.surfaceElevated)
                    .border(2.2.dp, ringColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                StrikerEmblemBadge(
                    design = strikerDesign,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Slide Striker Right",
            tint = if (enabled) palette.gold else palette.textSecondary.copy(alpha = 0.30f),
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled) { onMoveStriker(strikerX + 0.04f) }
                .padding(4.dp),
        )
    }
}

@Composable
private fun PowerAndStrikeBar(
    powerRatio: Float,
    enabled: Boolean,
    hasLockedAim: Boolean,
    isPocketLock: Boolean,
    isCancelZone: Boolean,
    showEmoteButton: Boolean,
    isEmoteOpen: Boolean,
    onToggleEmote: () -> Unit,
    onPowerChange: (Float) -> Unit,
    onStrike: () -> Unit,
    onCancelAim: () -> Unit,
) {
    val clamped = powerRatio.coerceIn(0f, 1f)
    val pct = (clamped * 100).toInt()
    val powerColor = when {
        isCancelZone -> CarromColors.QueenRuby
        isPocketLock -> CarromColors.Emerald
        clamped < 0.40f -> CarromColors.Emerald
        clamped < 0.74f -> CarromColors.Amber
        else -> CarromColors.QueenRuby
    }
    val zoneLabel = when {
        isCancelZone -> "RELEASE TO CANCEL"
        isPocketLock -> "POCKET LOCK! FIRE!"
        clamped < 0.32f -> "SOFT TOUCH"
        clamped < 0.64f -> "MEDIUM"
        clamped < 0.85f -> "POWER"
        else -> "MEGA BREAK!"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(15.dp), highlightBorder = hasLockedAim || isPocketLock)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (showEmoteButton) {
            IconButton(
                onClick = onToggleEmote,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isEmoteOpen) CarromColors.Gold.copy(alpha = 0.25f) else CarromColors.SurfaceCard)
                    .border(
                        1.dp,
                        if (isEmoteOpen) CarromColors.Gold else CarromColors.BorderSubtle,
                        CircleShape,
                    )
                    .testTag("match_emote_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Quick Chat & Emotes",
                    tint = if (isEmoteOpen) CarromColors.GoldBright else CarromColors.Gold,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (hasLockedAim || isCancelZone) zoneLabel else "Pull striker or drag board to shoot",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasLockedAim || isCancelZone) powerColor else CarromColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                    color = powerColor,
                    modifier = Modifier.testTag("power_percent_label"),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .pointerInput(enabled) {
                        if (!enabled) return@pointerInput
                        detectTapGestures { offset ->
                            if (size.width > 0) {
                                val ratio = (offset.x / size.width.toFloat()).coerceIn(0.12f, 1f)
                                onPowerChange(ratio)
                            }
                        }
                    }
                    .pointerInput(enabled) {
                        if (!enabled) return@pointerInput
                        detectHorizontalDragGestures { change, _ ->
                            if (size.width > 0) {
                                val ratio = (change.position.x / size.width.toFloat()).coerceIn(0.12f, 1f)
                                onPowerChange(ratio)
                                change.consume()
                            }
                        }
                    }
                    .testTag("shot_power_bar"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    if (w <= 1f || h <= 1f) return@Canvas
                    val trackH = h * 0.48f
                    val topY = (h - trackH) / 2f
                    val corner = CornerRadius(trackH / 2f, trackH / 2f)

                    drawRoundRect(
                        color = Color(0xFF0A1122),
                        topLeft = Offset(0f, topY),
                        size = Size(w, trackH),
                        cornerRadius = corner,
                    )

                    val fillW = (w * clamped).coerceIn(trackH, w)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF22C55E), Color(0xFFF59E0B), Color(0xFFEF4444)),
                            startX = 0f,
                            endX = w,
                        ),
                        topLeft = Offset(0f, topY),
                        size = Size(fillW, trackH),
                        cornerRadius = corner,
                    )

                    val thumbX = (w * clamped).coerceIn(h * 0.42f, w - h * 0.42f)
                    drawCircle(color = Color.White, radius = h * 0.36f, center = Offset(thumbX, h / 2f))
                    drawCircle(color = powerColor, radius = h * 0.22f, center = Offset(thumbX, h / 2f))
                }
            }
        }

        if (hasLockedAim) {
            IconButton(
                onClick = onCancelAim,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CarromColors.SurfaceCard)
                    .border(1.dp, CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                    .testTag("cancel_aim_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancel Aim",
                    tint = CarromColors.TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Button(
            onClick = onStrike,
            enabled = enabled && hasLockedAim,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = powerColor,
                contentColor = Color.White,
                disabledContainerColor = CarromColors.SurfaceCard,
                disabledContentColor = CarromColors.TextSecondary.copy(alpha = 0.5f),
            ),
            modifier = Modifier
                .height(42.dp)
                .testTag("strike_action_button"),
        ) {
            Icon(imageVector = Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = "STRIKE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TurnStatusBanner(
    message: String,
    tone: BannerTone,
    isInvalidSpot: Boolean,
) {
    val accent = when {
        isInvalidSpot -> CarromColors.QueenRuby
        tone == BannerTone.GOLD -> CarromColors.Amber
        tone == BannerTone.SUCCESS -> CarromColors.Emerald
        tone == BannerTone.QUEEN -> CarromColors.QueenRuby
        tone == BannerTone.FOUL -> CarromColors.QueenRuby
        else -> CarromColors.Gold
    }
    val displayText = if (isInvalidSpot) "Striker overlaps a coin — slide to a clear baseline spot!" else message

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (isInvalidSpot || tone == BannerTone.FOUL) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = displayText,
            style = MaterialTheme.typography.labelSmall,
            color = CarromColors.TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VictoryOverlay(
    match: MatchState,
    onRematchOrNext: () -> Unit,
    onExitToLobby: () -> Unit,
) {
    val p1Won = match.winner == PlayerSide.PLAYER_1
    val winnerName = if (p1Won) match.player1Name else match.player2Name
    val isTournamentAdvancing = match.mode == GameMode.TOURNAMENT && p1Won && match.tournamentWonCupName == null
    val celebrate = p1Won || match.mode == GameMode.PASS_AND_PLAY || match.mode == GameMode.TIME_ATTACK

    val accuracyP1 = if (match.totalShotsP1 > 0) {
        ((match.totalPottedP1 * 100f) / match.totalShotsP1).toInt().coerceAtMost(100)
    } else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Real-Time Animated Confetti Celebration Behind Victory Card!
        VictoryConfettiLayer(isVictory = celebrate)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = celebrate)
                .then(if (celebrate) Modifier.goldShimmerSweep() else Modifier)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                if (celebrate) CarromColors.Amber.copy(alpha = 0.35f) else CarromColors.QueenRuby.copy(alpha = 0.30f),
                                Color.Transparent,
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = if (celebrate) CarromColors.Amber else CarromColors.QueenRuby,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (celebrate) Icons.Default.EmojiEvents else Icons.Default.Shield,
                    contentDescription = "Match Result",
                    tint = if (celebrate) CarromColors.Amber else CarromColors.QueenRuby,
                    modifier = Modifier.size(38.dp),
                )
            }

            Text(
                text = when {
                    match.tournamentWonCupName != null -> "CHAMPION!"
                    match.mode == GameMode.TIME_ATTACK -> "TIME UP!"
                    match.mode == GameMode.SURVIVAL -> "STREAK x${match.survivalStreakCount}!"
                    match.mode == GameMode.TRICK_SHOT -> if (p1Won) "PUZZLE CLEARED!" else "TRY AGAIN!"
                    p1Won -> "VICTORY!"
                    match.mode == GameMode.PASS_AND_PLAY -> "$winnerName WINS!"
                    else -> "DEFEAT"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = if (celebrate) CarromColors.GoldBright else CarromColors.QueenRuby,
                textAlign = TextAlign.Center,
            )

            Text(
                text = when {
                    match.tournamentWonCupName != null -> "Trophy Unlocked: ${match.tournamentWonCupName}"
                    isTournamentAdvancing -> "You advanced to the next knockout round!"
                    match.mode == GameMode.TIME_ATTACK -> "Blitz Score: ${match.scoreP1} pts • ${match.totalPottedP1} coins potted!"
                    match.mode == GameMode.SURVIVAL -> "Survived ${match.survivalStreakCount} consecutive shots (${match.scoreP1} pts)!"
                    match.mode == GameMode.TRICK_SHOT -> if (p1Won) "Master trick-shot cleared! Ready for the next puzzle?" else match.bannerMessage
                    match.ruleSet == CarromRuleSet.FREESTYLE -> "$winnerName won Freestyle (${match.scoreP1} - ${match.scoreP2})!"
                    match.mode == GameMode.PASS_AND_PLAY -> "$winnerName cleared the board in style!"
                    p1Won -> "$winnerName dominated the table!"
                    else -> "${match.player2Name} cleared the board. Rematch to claim the win!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = CarromColors.TextSecondary,
                textAlign = TextAlign.Center,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CarromColors.BgMid.copy(alpha = 0.8f))
                    .border(1.dp, CarromColors.BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                RewardStatPill(
                    icon = Icons.Default.MonetizationOn,
                    iconTint = CarromColors.Amber,
                    value = "+${match.coinsEarnedLastMatch}",
                    label = "Coins",
                )
                RewardStatPill(
                    icon = Icons.Default.Star,
                    iconTint = CarromColors.Gold,
                    value = "+${match.xpEarnedLastMatch}",
                    label = "XP",
                )
                RewardStatPill(
                    icon = Icons.Default.EmojiEvents,
                    iconTint = CarromColors.Emerald,
                    value = "$accuracyP1%",
                    label = "Shot Eff.",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onExitToLobby,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("victory_lobby_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Lobby", color = CarromColors.TextPrimary)
                }

                Button(
                    onClick = onRematchOrNext,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(50.dp)
                        .testTag("victory_primary_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CarromColors.Gold,
                        contentColor = CarromColors.OnAccent,
                    ),
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isTournamentAdvancing -> "Next Round"
                            match.mode == GameMode.TRICK_SHOT && p1Won -> "Next Level"
                            match.mode == GameMode.TRICK_SHOT -> "Retry Level"
                            else -> "Rematch"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont),
            color = CarromColors.TextPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CarromColors.TextSecondary,
        )
    }
}

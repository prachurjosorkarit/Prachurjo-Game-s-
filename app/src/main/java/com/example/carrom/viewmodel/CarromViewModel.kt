package com.example.carrom.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrom.data.CarromCareerRepository
import com.example.carrom.engine.CarromAiEngine
import com.example.carrom.engine.CarromPhysicsEngine
import com.example.carrom.engine.CarromSoundEngine
import com.example.carrom.model.AiDifficulty
import com.example.carrom.model.AimTrajectory
import com.example.carrom.model.AppNotification
import com.example.carrom.model.BannerTone
import com.example.carrom.model.BoardEffectKind
import com.example.carrom.model.BoardVisualEffect
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromPiece
import com.example.carrom.model.CarromProgressionCatalog
import com.example.carrom.model.CarromRedeemCatalog
import com.example.carrom.model.CarromRuleSet
import com.example.carrom.model.CurrencyTransaction
import com.example.carrom.model.CurrencyType
import com.example.carrom.model.CustomMatchConfig
import com.example.carrom.model.GameMode
import com.example.carrom.model.InGameNotice
import com.example.carrom.model.MatchHistoryEntry
import com.example.carrom.model.MatchPhase
import com.example.carrom.model.MatchState
import com.example.carrom.model.MultiplayerType
import com.example.carrom.model.PieceType
import com.example.carrom.model.PlayerEmote
import com.example.carrom.model.PlayerSide
import com.example.carrom.model.PracticeSubMode
import com.example.carrom.model.QueenState
import com.example.carrom.model.ShotReplayFrame
import com.example.carrom.model.SpinSlice
import com.example.carrom.model.StrikerTrailPoint
import com.example.carrom.ui.theme.CarromThemeCatalog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.hypot
import kotlin.random.Random

class CarromViewModel(
    private val repository: CarromCareerRepository,
    private val soundEngine: CarromSoundEngine,
) : ViewModel() {

    val career: StateFlow<CareerProfile> = repository.careerFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CareerProfile(),
    )

    private val _match = MutableStateFlow(MatchState())
    val match: StateFlow<MatchState> = _match.asStateFlow()

    private val _notification = MutableStateFlow<AppNotification?>(null)
    val notification: StateFlow<AppNotification?> = _notification.asStateFlow()

    private var simJob: Job? = null
    private var aiJob: Job? = null
    private var timerJob: Job? = null
    private var turnTimerJob: Job? = null
    private var replayJob: Job? = null
    private var lastShotFrames: List<ShotReplayFrame> = emptyList()
    private var preReplayPieces: List<CarromPiece>? = null
    private var goldenShotCounter = 0
    private var targetChallengeStage = 1
    private var nextEffectId = 1L
    private var nextNotifId = 1L
    private var nextNoticeId = 1L
    private var emoteTick = 1
    private var aiVsAiDiffP1: AiDifficulty = AiDifficulty.HARD
    private var aiVsAiDiffP2: AiDifficulty = AiDifficulty.MASTER

    init {
        viewModelScope.launch {
            career.collectLatest { prof ->
                soundEngine.masterVolume = (prof.soundVolume * prof.sfxVolume).coerceIn(0f, 1f)
            }
        }
    }

    private fun hapticsOn(): Boolean {
        val p = career.value
        return p.hapticsEnabled && p.vibrationEnabled
    }

    private fun appendTransaction(
        prof: CareerProfile,
        currency: CurrencyType,
        delta: Int,
        reason: String,
    ): List<CurrencyTransaction> {
        if (delta == 0) return prof.currencyHistory
        val tx = CurrencyTransaction(
            id = "${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
            currency = currency,
            delta = delta,
            reason = reason,
            timestampMs = System.currentTimeMillis(),
        )
        return (listOf(tx) + prof.currencyHistory).take(30)
    }

    fun notify(title: String, message: String, tone: BannerTone = BannerTone.GOLD) {
        _notification.value = AppNotification(
            id = nextNotifId++,
            title = title,
            message = message,
            tone = tone,
        )
    }

    fun dismissNotification() {
        _notification.value = null
    }

    fun showToast(msg: String) {
        notify("Carrom Pro", msg, BannerTone.NEUTRAL)
    }

    fun pushInGameNotice(title: String, detail: String = "", tone: BannerTone = BannerTone.NEUTRAL) {
        val id = nextNoticeId++
        val notice = InGameNotice(id = id, title = title, detail = detail, tone = tone)
        _match.update { state ->
            if (!state.isActive) state
            else state.copy(inGameNotices = (state.inGameNotices + notice).takeLast(2))
        }
        viewModelScope.launch {
            delay(2500L)
            _match.update { state ->
                state.copy(inGameNotices = state.inGameNotices.filterNot { it.id == id })
            }
        }
    }

    fun sendQuickEmote(text: String) {
        val m = _match.value
        if (!m.isActive) return
        soundEngine.playUiTick(hapticsOn())
        val sender = if (isLocalMultiplayer(m)) m.activeTurn else PlayerSide.PLAYER_1
        val emote = PlayerEmote(side = sender, text = text, tick = emoteTick++)
        _match.update { state ->
            if (sender == PlayerSide.PLAYER_1) state.copy(activeEmoteP1 = emote)
            else state.copy(activeEmoteP2 = emote)
        }
        if (isVsAiOpponent(m)) {
            viewModelScope.launch {
                delay(900L)
                if (!_match.value.isActive) return@launch
                val reply = when {
                    text.contains("Luck", ignoreCase = true) -> "Good Luck! 🤝"
                    text.contains("Nice", ignoreCase = true) -> "Thanks! 😎"
                    text.contains("Watch", ignoreCase = true) -> "Bring it on! 🔥"
                    text.contains("GG", ignoreCase = true) -> "GG! Well Played!"
                    text.contains("Oops", ignoreCase = true) -> "Close one! 😅"
                    else -> listOf("Nice! 👏", "Game on! 🔥", "Let's go! 😎").random()
                }
                triggerAiEmote(reply)
            }
        }
    }

    private fun triggerAiEmote(text: String) {
        val m = _match.value
        if (!m.isActive || isLocalMultiplayer(m) || isSoloMode(m.mode)) return
        val emote = PlayerEmote(side = PlayerSide.PLAYER_2, text = text, tick = emoteTick++)
        _match.update { it.copy(activeEmoteP2 = emote) }
    }

    // =========================================================================
    // ALL 12 GAME MODES + 7 OFFLINE MULTIPLAYER MODES
    // =========================================================================

    fun startVsAiMatch(
        difficulty: AiDifficulty,
        ruleSet: CarromRuleSet = CarromRuleSet.CLASSIC,
    ): Boolean {
        val current = career.value
        if (!current.canAfford(difficulty.entryFee)) {
            notify("Insufficient Coins", "Need ${difficulty.entryFee} coins for ${difficulty.label} table!", BannerTone.FOUL)
            return false
        }
        if (difficulty.entryFee > 0 && !current.unlimitedCoins) {
            viewModelScope.launch {
                repository.updateProfile {
                    it.copy(
                        coins = (it.coins - difficulty.entryFee).coerceAtLeast(0),
                        currencyHistory = appendTransaction(it, CurrencyType.COINS, -difficulty.entryFee, "${difficulty.label} Table Entry"),
                    )
                }
            }
        }
        val mode = when (ruleSet) {
            CarromRuleSet.DISC_POOL -> GameMode.DISC_POOL
            CarromRuleSet.FREESTYLE -> GameMode.FREESTYLE
            CarromRuleSet.CLASSIC -> GameMode.CLASSIC
        }
        launchFreshBoard(
            mode = mode,
            multiplayerType = MultiplayerType.VS_AI,
            ruleSet = ruleSet,
            difficulty = difficulty,
            p1Name = current.playerName,
            p2Name = "${difficulty.label} AI",
        )
        return true
    }

    fun startClassicMatch(difficulty: AiDifficulty = AiDifficulty.MEDIUM): Boolean =
        startVsAiMatch(difficulty = difficulty, ruleSet = CarromRuleSet.CLASSIC)

    fun startFreestyleMatch(difficulty: AiDifficulty = AiDifficulty.MEDIUM): Boolean =
        startVsAiMatch(difficulty = difficulty, ruleSet = CarromRuleSet.FREESTYLE)

    fun startDiscPoolMatch(difficulty: AiDifficulty = AiDifficulty.MEDIUM): Boolean =
        startVsAiMatch(difficulty = difficulty, ruleSet = CarromRuleSet.DISC_POOL)

    fun startPointModeMatch(
        targetPoints: Int = 100,
        difficulty: AiDifficulty = AiDifficulty.MEDIUM,
    ): Boolean {
        val current = career.value
        launchFreshBoard(
            mode = GameMode.POINT_MODE,
            multiplayerType = MultiplayerType.VS_AI,
            ruleSet = CarromRuleSet.FREESTYLE,
            difficulty = difficulty,
            p1Name = current.playerName,
            p2Name = "${difficulty.label} AI",
            pointTarget = targetPoints.coerceIn(50, 500),
        )
        return true
    }

    fun startTimeAttackMatch(durationSeconds: Int = 90) {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val pieces = CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.TIME_ATTACK,
            multiplayerType = MultiplayerType.VS_AI,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.MEDIUM,
            player1Name = current.playerName,
            player2Name = "${durationSeconds}s Blitz",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            timeRemainingSeconds = durationSeconds,
            bannerMessage = "${durationSeconds}s Blitz! Pocket coins (+2s) & Queen (+5s)!",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "TIME ATTACK!",
            calloutSubtitle = "+2s per Coin • +5s per Queen",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
        startCountdownTimer()
    }

    fun startTargetChallenge(stage: Int = targetChallengeStage) {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        targetChallengeStage = stage.coerceAtLeast(1)
        val (pieces, targets) = CarromPhysicsEngine.createTargetChallengeRack(targetChallengeStage)
        val sx = pieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        val maxShots = 5
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.TARGET_CHALLENGE,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.HARD,
            targetCoinIds = targets,
            shotsRemaining = maxShots,
            player1Name = current.playerName,
            player2Name = "Target #$targetChallengeStage",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = sx,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            bannerMessage = "Target Stage $targetChallengeStage: Pocket all ${targets.size} White targets in $maxShots shots!",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "TARGET CHALLENGE",
            calloutSubtitle = "Clear ${targets.size} Target Coins • $maxShots Shots",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
    }

    fun startTrickShotChallenge(challengeId: String) {
        val challenge = CarromCatalog.challengeById(challengeId)
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val pieces = CarromPhysicsEngine.createTrickShotRack(challenge)
        val sx = pieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.TRICK_SHOT,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.EXPERT,
            activeChallengeId = challenge.id,
            shotsRemaining = challenge.maxShots,
            player1Name = current.playerName,
            player2Name = "Lvl ${challenge.levelNumber}",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = sx,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            bannerMessage = "Lvl ${challenge.levelNumber}: ${challenge.objective} (${challenge.maxShots} shots)",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "LEVEL ${challenge.levelNumber}: ${challenge.title.uppercase()}",
            calloutSubtitle = "${challenge.maxShots} Shots • +${challenge.rewardCoins} Coins & +${challenge.rewardDiamonds}💎",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
    }

    fun startPracticeMatch(subMode: PracticeSubMode = PracticeSubMode.FREE) {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val pieces = CarromPhysicsEngine.createPracticeDrillRack(subMode)
        val sx = pieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.PRACTICE,
            practiceSubMode = subMode,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.BEGINNER,
            player1Name = current.playerName,
            player2Name = subMode.label,
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = sx,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            bannerMessage = "${subMode.label}: ${subMode.objective}",
            bannerAccent = BannerTone.SUCCESS,
            calloutTitle = subMode.label.uppercase(),
            calloutSubtitle = subMode.objective,
            calloutTone = BannerTone.SUCCESS,
            calloutTick = 1,
        )
    }

    fun reRackPracticeBoard() {
        val m = _match.value
        if (m.mode != GameMode.PRACTICE) return
        soundEngine.playUiTick(hapticsOn())
        startPracticeMatch(m.practiceSubMode)
    }

    fun startQueenChallenge() {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val pieces = CarromPhysicsEngine.createQueenChallengeRack()
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.QUEEN_CHALLENGE,
            ruleSet = CarromRuleSet.CLASSIC,
            aiDifficulty = AiDifficulty.HARD,
            shotsRemaining = 4,
            player1Name = current.playerName,
            player2Name = "Queen Trial",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            bannerMessage = "Queen Challenge! Pocket & Cover the Red Queen within 4 shots!",
            bannerAccent = BannerTone.QUEEN,
            calloutTitle = "QUEEN CHALLENGE!",
            calloutSubtitle = "Pocket & Cover Red Queen • +600 Coins & +15💎",
            calloutTone = BannerTone.QUEEN,
            calloutTick = 1,
        )
    }

    fun startSurvivalMatch() {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val pieces = CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.SURVIVAL,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.EXPERT,
            shotsRemaining = 12,
            player1Name = current.playerName,
            player2Name = "Survival",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            survivalStreakCount = 0,
            bannerMessage = "Survival Mode! 12-Shot High-Score Run — Sink coins to build multiplier!",
            bannerAccent = BannerTone.QUEEN,
            calloutTitle = "SURVIVAL MODE!",
            calloutSubtitle = "12 Shots • Streak Multiplier Active",
            calloutTone = BannerTone.QUEEN,
            calloutTick = 1,
        )
    }

    fun startCareerStage(stageIndex: Int) {
        val stages = CarromCatalog.careerStages
        val idx = stageIndex.coerceIn(0, stages.lastIndex)
        val stage = stages[idx]
        val current = career.value
        launchFreshBoard(
            mode = GameMode.CAREER,
            multiplayerType = MultiplayerType.VS_AI,
            ruleSet = stage.ruleSet,
            difficulty = stage.difficulty,
            p1Name = current.playerName,
            p2Name = "Stage ${stage.stageNumber}: ${stage.title}",
            careerStageIndex = idx,
            customPotCoins = stage.rewardCoins,
        )
    }

    fun startCustomMatch(config: CustomMatchConfig) {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val pieces = CarromPhysicsEngine.createCustomRack(
            coinCount = config.coinCount,
            includeQueen = config.queenRuleEnabled && config.ruleSet != CarromRuleSet.DISC_POOL,
            startingTurn = PlayerSide.PLAYER_1,
        )
        val isAiVsAi = config.multiplayerType == MultiplayerType.AI_VS_AI
        val isMultiSeat = config.playerCount >= 3 || config.multiplayerType == MultiplayerType.THREE_PLAYER ||
            config.multiplayerType == MultiplayerType.FOUR_PLAYER || config.multiplayerType == MultiplayerType.TEAM_2V2
        val actualCount = when (config.multiplayerType) {
            MultiplayerType.THREE_PLAYER -> 3
            MultiplayerType.FOUR_PLAYER, MultiplayerType.TEAM_2V2 -> 4
            else -> config.playerCount.coerceIn(2, 4)
        }
        val isTeam = config.multiplayerType == MultiplayerType.TEAM_2V2
        val names = listOf(current.playerName, "Player 2", "Player 3", "Player 4")
        val p1 = if (isAiVsAi) "${config.aiDifficulty.label} AI-1" else current.playerName
        val p2 = when (config.multiplayerType) {
            MultiplayerType.VS_AI -> "${config.aiDifficulty.label} AI"
            MultiplayerType.AI_VS_AI -> "${AiDifficulty.MASTER.label} AI-2"
            else -> "Player 2"
        }
        aiVsAiDiffP1 = config.aiDifficulty
        aiVsAiDiffP2 = AiDifficulty.entries.getOrElse((config.aiDifficulty.ordinal + 1).coerceAtMost(AiDifficulty.entries.lastIndex)) { AiDifficulty.MASTER }

        _match.value = MatchState(
            isActive = true,
            mode = GameMode.CUSTOM_MATCH,
            multiplayerType = config.multiplayerType,
            ruleSet = config.ruleSet,
            aiDifficulty = config.aiDifficulty,
            customConfig = config,
            pointTarget = config.scoreLimit.coerceIn(40, 500),
            queenRuleEnabled = config.queenRuleEnabled,
            foulRuleEnabled = config.foulRuleEnabled,
            boardSizeScale = config.boardSizeScale.coerceIn(0.84f, 1.0f),
            timeRemainingSeconds = config.timeLimitSeconds,
            turnTimeLimit = config.turnTimeLimitSeconds.coerceIn(10, 60),
            turnTimeRemaining = config.turnTimeLimitSeconds.coerceIn(10, 60),
            isTurnTimerActive = career.value.shotTimerEnabled && config.turnTimeLimitSeconds > 0,
            playerCount = if (isMultiSeat) actualCount else 2,
            isTeam2v2 = isTeam,
            isAiVsAi = isAiVsAi,
            player1Name = p1,
            player2Name = p2,
            fourPlayerNames = names,
            seatScores = listOf(0, 0, 0, 0),
            activeSeatIndex = 0,
            activeTurn = PlayerSide.PLAYER_1,
            phase = if (isAiVsAi) MatchPhase.AI_THINKING else MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            isTabletopFlipEnabled = config.multiplayerType == MultiplayerType.PASS_AND_PLAY,
            bannerMessage = "Custom Match • ${config.ruleSet.label} • ${config.coinCount} Coins",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "CUSTOM MATCH!",
            calloutSubtitle = "${config.ruleSet.label} • Target ${config.scoreLimit} pts",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
        if (config.timeLimitSeconds > 0) startCountdownTimer()
        if (isAiVsAi) scheduleAiTurn() else startTurnTimerIfCompetitive()
    }

    fun startTwoPlayerMatch(
        player1Name: String,
        player2Name: String,
        ruleSet: CarromRuleSet = CarromRuleSet.CLASSIC,
    ) {
        launchFreshBoard(
            mode = GameMode.PASS_AND_PLAY,
            multiplayerType = MultiplayerType.TWO_PLAYER,
            ruleSet = ruleSet,
            difficulty = AiDifficulty.MEDIUM,
            p1Name = player1Name.trim().ifBlank { "Player 1" },
            p2Name = player2Name.trim().ifBlank { "Player 2" },
            tabletopFlip = false,
        )
    }

    fun startPassAndPlayMatch(
        player1Name: String,
        player2Name: String,
        ruleSet: CarromRuleSet = CarromRuleSet.CLASSIC,
        tabletopFlip: Boolean = true,
    ) {
        launchFreshBoard(
            mode = GameMode.PASS_AND_PLAY,
            multiplayerType = MultiplayerType.PASS_AND_PLAY,
            ruleSet = ruleSet,
            difficulty = AiDifficulty.MEDIUM,
            p1Name = player1Name.trim().ifBlank { "Player 1" },
            p2Name = player2Name.trim().ifBlank { "Player 2" },
            tabletopFlip = tabletopFlip,
        )
    }

    fun startThreePlayerMatch(
        p1: String = career.value.playerName,
        p2: String = "Player 2",
        p3: String = "Player 3",
    ) {
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val names = listOf(
            p1.trim().ifBlank { "Player 1" },
            p2.trim().ifBlank { "Player 2" },
            p3.trim().ifBlank { "Player 3" },
            "Seat 4",
        )
        val initialPieces = CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.THREE_PLAYER,
            multiplayerType = MultiplayerType.THREE_PLAYER,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.MEDIUM,
            pointTarget = 120,
            playerCount = 3,
            isTeam2v2 = false,
            player1Name = names[0],
            player2Name = "${names[1]} / ${names[2]}",
            fourPlayerNames = names,
            seatScores = listOf(0, 0, 0, 0),
            activeSeatIndex = 0,
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = initialPieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            turnTimeRemaining = 25,
            turnTimeLimit = 25,
            isTurnTimerActive = career.value.shotTimerEnabled,
            bannerMessage = "${names[0]}'s Break (3-Player Points Battle)",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "3-PLAYER OFFLINE!",
            calloutSubtitle = "${names[0]} vs ${names[1]} vs ${names[2]}",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
        startTurnTimerIfCompetitive()
    }

    fun startFourPlayerMatch(
        southName: String,
        westName: String,
        northName: String,
        eastName: String,
        ruleSet: CarromRuleSet = CarromRuleSet.CLASSIC,
        isTeam2v2: Boolean = true,
    ) {
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val names = listOf(
            southName.trim().ifBlank { "South" },
            westName.trim().ifBlank { "West" },
            northName.trim().ifBlank { "North" },
            eastName.trim().ifBlank { "East" },
        )
        val effectiveRule = if (!isTeam2v2) CarromRuleSet.FREESTYLE else ruleSet
        val initialPieces = if (effectiveRule == CarromRuleSet.DISC_POOL) {
            CarromPhysicsEngine.createDiscPoolRack(PlayerSide.PLAYER_1)
        } else {
            CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        }
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.FOUR_PLAYER_2V2,
            multiplayerType = if (isTeam2v2) MultiplayerType.TEAM_2V2 else MultiplayerType.FOUR_PLAYER,
            ruleSet = effectiveRule,
            aiDifficulty = AiDifficulty.MEDIUM,
            pointTarget = 120,
            playerCount = 4,
            isTeam2v2 = isTeam2v2,
            player1Name = if (isTeam2v2) "${names[0]} & ${names[2]}" else names[0],
            player2Name = if (isTeam2v2) "${names[1]} & ${names[3]}" else "${names[1]} / ${names[2]} / ${names[3]}",
            fourPlayerNames = names,
            seatScores = listOf(0, 0, 0, 0),
            activeSeatIndex = 0,
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = initialPieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            turnTimeRemaining = 25,
            turnTimeLimit = 25,
            isTurnTimerActive = career.value.shotTimerEnabled,
            bannerMessage = if (isTeam2v2) "${names[0]}'s Break (Team White • South)" else "${names[0]}'s Break (4P Free-For-All)",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = if (isTeam2v2) "4P 2v2 DOUBLES!" else "4-PLAYER BATTLE!",
            calloutSubtitle = if (isTeam2v2) "${names[0]} & ${names[2]} vs ${names[1]} & ${names[3]}" else "Clockwise S → W → N → E",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
        startTurnTimerIfCompetitive()
    }

    fun startAiVsAiMatch(
        ai1: AiDifficulty = AiDifficulty.EXPERT,
        ai2: AiDifficulty = AiDifficulty.MASTER,
    ) {
        cancelRunningJobs()
        lastShotFrames = emptyList()
        aiVsAiDiffP1 = ai1
        aiVsAiDiffP2 = ai2
        val pieces = CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.AI_VS_AI,
            multiplayerType = MultiplayerType.AI_VS_AI,
            ruleSet = CarromRuleSet.CLASSIC,
            aiDifficulty = ai2,
            isAiVsAi = true,
            player1Name = "${ai1.label} AI (W)",
            player2Name = "${ai2.label} AI (B)",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.AI_THINKING,
            pieces = pieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            bannerMessage = "AI vs AI Live Exhibition • ${ai1.label} vs ${ai2.label}",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "AI VS AI SHOWDOWN!",
            calloutSubtitle = "${ai1.label} AI vs ${ai2.label} AI",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
        scheduleAiTurn()
    }

    fun startGoldenShotMatch() {
        val current = career.value
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val (pieces, target) = CarromPhysicsEngine.createGoldenShotRack(goldenShotCounter++)
        _match.value = MatchState(
            isActive = true,
            mode = GameMode.GOLDEN_SHOT,
            ruleSet = CarromRuleSet.FREESTYLE,
            aiDifficulty = AiDifficulty.EXPERT,
            goldenShotTarget = target,
            shotsRemaining = 1,
            player1Name = current.playerName,
            player2Name = "Golden Shot",
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = pieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            bannerMessage = "GOLDEN SHOT! Stop the Red Queen inside the Bullseye for +15,000 + 30💎!",
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "GOLDEN SHOT!",
            calloutSubtitle = "1 Shot • Center Bullseye = +15,000 Coins & 30💎",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
    }

    fun startOrContinueTournament(cupId: String): Boolean {
        val cup = CarromCatalog.tournamentById(cupId)
        val current = career.value
        val existingRound = current.tournamentProgress[cupId]

        val roundToPlay: Int
        if (existingRound != null && existingRound in cup.rounds.indices) {
            roundToPlay = existingRound
        } else {
            if (!current.canAfford(cup.entryFee)) {
                notify("Insufficient Coins", "Need ${cup.entryFee} coins to enter ${cup.name}!", BannerTone.FOUL)
                return false
            }
            roundToPlay = 0
            viewModelScope.launch {
                repository.updateProfile {
                    it.copy(
                        coins = if (it.unlimitedCoins) it.coins else (it.coins - cup.entryFee).coerceAtLeast(0),
                        tournamentProgress = it.tournamentProgress + (cupId to 0),
                        currencyHistory = if (it.unlimitedCoins) it.currencyHistory else appendTransaction(it, CurrencyType.COINS, -cup.entryFee, "${cup.name} Entry"),
                    )
                }
            }
        }

        val (roundLabel, roundDifficulty) = cup.rounds[roundToPlay]
        launchFreshBoard(
            mode = GameMode.TOURNAMENT,
            multiplayerType = MultiplayerType.VS_AI,
            ruleSet = CarromRuleSet.CLASSIC,
            difficulty = roundDifficulty,
            p1Name = current.playerName,
            p2Name = "$roundLabel AI",
            tournamentId = cup.id,
            tournamentRound = roundToPlay,
        )
        return true
    }

    fun toggleTabletopFlip() {
        soundEngine.playUiTick(hapticsOn())
        _match.update { it.copy(isTabletopFlipEnabled = !it.isTabletopFlipEnabled) }
    }

    fun togglePause() {
        val m = _match.value
        if (!m.isActive || m.phase == MatchPhase.ROUND_OVER) return
        soundEngine.playUiTick(hapticsOn())
        val nextPaused = !m.isPaused
        _match.update { it.copy(isPaused = nextPaused) }
        if (!nextPaused && m.phase == MatchPhase.AI_THINKING && aiJob?.isActive != true) {
            scheduleAiTurn()
        }
    }

    fun rematchCurrentMode() {
        val m = _match.value
        when (m.mode) {
            GameMode.VS_AI, GameMode.CLASSIC -> startClassicMatch(m.aiDifficulty)
            GameMode.FREESTYLE -> startFreestyleMatch(m.aiDifficulty)
            GameMode.DISC_POOL -> startDiscPoolMatch(m.aiDifficulty)
            GameMode.POINT_MODE -> startPointModeMatch(m.pointTarget, m.aiDifficulty)
            GameMode.PASS_AND_PLAY -> startPassAndPlayMatch(m.player1Name, m.player2Name, m.ruleSet, m.isTabletopFlipEnabled)
            GameMode.THREE_PLAYER -> startThreePlayerMatch(
                m.fourPlayerNames.getOrElse(0) { "Player 1" },
                m.fourPlayerNames.getOrElse(1) { "Player 2" },
                m.fourPlayerNames.getOrElse(2) { "Player 3" },
            )
            GameMode.FOUR_PLAYER_2V2 -> startFourPlayerMatch(
                southName = m.fourPlayerNames.getOrElse(0) { "South" },
                westName = m.fourPlayerNames.getOrElse(1) { "West" },
                northName = m.fourPlayerNames.getOrElse(2) { "North" },
                eastName = m.fourPlayerNames.getOrElse(3) { "East" },
                ruleSet = m.ruleSet,
                isTeam2v2 = m.isTeam2v2,
            )
            GameMode.AI_VS_AI -> startAiVsAiMatch(aiVsAiDiffP1, aiVsAiDiffP2)
            GameMode.GOLDEN_SHOT -> startGoldenShotMatch()
            GameMode.TIME_ATTACK -> startTimeAttackMatch()
            GameMode.TARGET_CHALLENGE -> {
                val nextStage = if (m.winner == PlayerSide.PLAYER_1) targetChallengeStage + 1 else targetChallengeStage
                startTargetChallenge(nextStage)
            }
            GameMode.QUEEN_CHALLENGE -> startQueenChallenge()
            GameMode.SURVIVAL -> startSurvivalMatch()
            GameMode.CAREER -> {
                val nextIdx = if (m.winner == PlayerSide.PLAYER_1) {
                    (m.careerStageIndex + 1).coerceAtMost(CarromCatalog.careerStages.lastIndex)
                } else {
                    m.careerStageIndex.coerceAtLeast(0)
                }
                startCareerStage(nextIdx)
            }
            GameMode.CUSTOM_MATCH -> startCustomMatch(m.customConfig)
            GameMode.TRICK_SHOT -> {
                val curId = m.activeChallengeId ?: CarromCatalog.trickShotChallenges.first().id
                if (m.winner == PlayerSide.PLAYER_1) {
                    val idx = CarromCatalog.trickShotChallenges.indexOfFirst { it.id == curId }
                    val next = CarromCatalog.trickShotChallenges.getOrNull(idx + 1)
                    startTrickShotChallenge(next?.id ?: curId)
                } else {
                    startTrickShotChallenge(curId)
                }
            }
            GameMode.PRACTICE -> startPracticeMatch(m.practiceSubMode)
            GameMode.TOURNAMENT -> {
                val cupId = m.activeTournamentId ?: return
                startOrContinueTournament(cupId)
            }
        }
    }

    fun saveAndExitMatch() {
        val m = _match.value
        if (m.isActive && m.phase != MatchPhase.ROUND_OVER && career.value.autoSaveEnabled && !m.isAiVsAi) {
            saveMatchSnapshot(m)
        }
        cancelRunningJobs()
        _match.update { it.copy(isActive = false, isPaused = false) }
    }

    fun exitMatchToLobby() {
        val m = _match.value
        if (m.isActive && m.phase != MatchPhase.ROUND_OVER && career.value.autoSaveEnabled && !m.isAiVsAi) {
            saveMatchSnapshot(m)
        }
        cancelRunningJobs()
        _match.update { it.copy(isActive = false, isPaused = false) }
    }

    private fun saveMatchSnapshot(m: MatchState) {
        val json = runCatching {
            val piecesArr = JSONArray()
            m.pieces.forEach { p ->
                piecesArr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("t", p.type.name)
                        put("x", p.x.toDouble())
                        put("y", p.y.toDouble())
                        put("r", p.radius.toDouble())
                        put("m", p.mass.toDouble())
                        put("pk", p.isPocketed)
                    }
                )
            }
            JSONObject().apply {
                put("mode", m.mode.name)
                put("mp", m.multiplayerType.name)
                put("rule", m.ruleSet.name)
                put("diff", m.aiDifficulty.id)
                put("p1", m.player1Name)
                put("p2", m.player2Name)
                put("turn", m.activeTurn.name)
                put("queen", m.queenState.name)
                put("s1", m.scoreP1)
                put("s2", m.scoreP2)
                put("pt", m.pointTarget)
                put("shots", m.shotsRemaining)
                put("time", m.timeRemainingSeconds)
                put("qRule", m.queenRuleEnabled)
                put("fRule", m.foulRuleEnabled)
                put("pieces", piecesArr)
            }.toString()
        }.getOrDefault("")
        if (json.isNotBlank()) {
            viewModelScope.launch { repository.updateProfile { it.copy(savedMatchJson = json) } }
        }
    }

    fun resumeSavedMatch(): Boolean {
        val raw = career.value.savedMatchJson
        if (raw.isBlank()) return false
        return runCatching {
            val obj = JSONObject(raw)
            val mode = GameMode.valueOf(obj.optString("mode", GameMode.CLASSIC.name))
            val mp = MultiplayerType.valueOf(obj.optString("mp", MultiplayerType.VS_AI.name))
            val rule = CarromRuleSet.valueOf(obj.optString("rule", CarromRuleSet.CLASSIC.name))
            val diff = AiDifficulty.fromId(obj.optString("diff", "medium"))
            val turn = PlayerSide.valueOf(obj.optString("turn", PlayerSide.PLAYER_1.name))
            val queen = QueenState.valueOf(obj.optString("queen", QueenState.ON_BOARD.name))
            val pArr = obj.getJSONArray("pieces")
            val pieces = List(pArr.length()) { i ->
                val o = pArr.getJSONObject(i)
                CarromPiece(
                    id = o.getInt("id"),
                    type = PieceType.valueOf(o.getString("t")),
                    x = o.getDouble("x").toFloat(),
                    y = o.getDouble("y").toFloat(),
                    radius = o.getDouble("r").toFloat(),
                    mass = o.getDouble("m").toFloat(),
                    isPocketed = o.optBoolean("pk", false),
                )
            }
            cancelRunningJobs()
            val sx = pieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
            val isAiTurn = (mp == MultiplayerType.VS_AI && turn == PlayerSide.PLAYER_2)
            _match.value = MatchState(
                isActive = true,
                mode = mode,
                multiplayerType = mp,
                ruleSet = rule,
                aiDifficulty = diff,
                player1Name = obj.optString("p1", career.value.playerName),
                player2Name = obj.optString("p2", "${diff.label} AI"),
                activeTurn = turn,
                phase = if (isAiTurn) MatchPhase.AI_THINKING else MatchPhase.POSITIONING,
                pieces = pieces,
                strikerX = sx,
                isStrikerPositionValid = true,
                queenState = queen,
                scoreP1 = obj.optInt("s1", 0),
                scoreP2 = obj.optInt("s2", 0),
                pointTarget = obj.optInt("pt", 120),
                shotsRemaining = obj.optInt("shots", 0),
                timeRemainingSeconds = obj.optInt("time", 0),
                queenRuleEnabled = obj.optBoolean("qRule", true),
                foulRuleEnabled = obj.optBoolean("fRule", true),
                isTurnTimerActive = career.value.shotTimerEnabled && !isSoloMode(mode),
                bannerMessage = "Saved Match Resumed!",
                bannerAccent = BannerTone.SUCCESS,
            )
            viewModelScope.launch { repository.updateProfile { it.copy(savedMatchJson = "") } }
            if (obj.optInt("time", 0) > 0) startCountdownTimer()
            if (isAiTurn) scheduleAiTurn() else startTurnTimerIfCompetitive()
            true
        }.getOrDefault(false)
    }

    private fun launchFreshBoard(
        mode: GameMode,
        multiplayerType: MultiplayerType = MultiplayerType.VS_AI,
        ruleSet: CarromRuleSet,
        difficulty: AiDifficulty,
        p1Name: String,
        p2Name: String,
        tournamentId: String? = null,
        tournamentRound: Int = 0,
        careerStageIndex: Int = -1,
        pointTarget: Int = 120,
        customPotCoins: Int? = null,
        tabletopFlip: Boolean = false,
    ) {
        cancelRunningJobs()
        lastShotFrames = emptyList()
        val initialPieces = if (ruleSet == CarromRuleSet.DISC_POOL) {
            CarromPhysicsEngine.createDiscPoolRack(PlayerSide.PLAYER_1)
        } else {
            CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        }
        val isCompetitive = !isSoloMode(mode) && mode != GameMode.AI_VS_AI
        val potCoins = customPotCoins ?: when (mode) {
            GameMode.VS_AI, GameMode.CLASSIC, GameMode.FREESTYLE, GameMode.DISC_POOL, GameMode.POINT_MODE -> difficulty.winReward
            GameMode.TOURNAMENT -> tournamentId?.let { CarromCatalog.tournamentById(it).prizeCoins } ?: 500
            else -> 0
        }
        val welcomeMsg = when (mode) {
            GameMode.PRACTICE -> "Practice Table — Pull back anywhere to shoot!"
            GameMode.PASS_AND_PLAY -> "$p1Name's Break — Pull back & release!"
            GameMode.DISC_POOL -> "Disc Pool! Clear all 9 White discs first!"
            GameMode.POINT_MODE -> "Point Mode! First to $pointTarget points wins!"
            GameMode.FREESTYLE -> "Freestyle! Any coin scores • Reach $pointTarget pts!"
            GameMode.CAREER -> "Career Stage ${careerStageIndex + 1} • Beat $p2Name!"
            else -> "$p1Name's Break — Pull back & release to fire!"
        }
        _match.value = MatchState(
            isActive = true,
            mode = mode,
            multiplayerType = multiplayerType,
            ruleSet = ruleSet,
            aiDifficulty = difficulty,
            careerStageIndex = careerStageIndex,
            activeTournamentId = tournamentId,
            activeTournamentRound = tournamentRound,
            pointTarget = pointTarget,
            matchPotCoins = potCoins,
            turnTimeRemaining = 25,
            turnTimeLimit = 25,
            isTurnTimerActive = isCompetitive && career.value.shotTimerEnabled,
            player1Name = p1Name,
            player2Name = p2Name,
            activeTurn = PlayerSide.PLAYER_1,
            phase = MatchPhase.POSITIONING,
            pieces = initialPieces,
            strikerX = 0.5f,
            isStrikerPositionValid = true,
            queenState = QueenState.ON_BOARD,
            isTabletopFlipEnabled = tabletopFlip,
            bannerMessage = welcomeMsg,
            bannerAccent = BannerTone.GOLD,
            calloutTitle = "${mode.displayName.uppercase()}!",
            calloutSubtitle = "$p1Name breaks first • Good Luck!",
            calloutTone = BannerTone.GOLD,
            calloutTick = 1,
        )
        if (potCoins > 0) {
            pushInGameNotice("MATCH STARTED", "Prize Pot: $potCoins Coins", BannerTone.GOLD)
        }
        if (isCompetitive && career.value.shotTimerEnabled) {
            startTurnTimerIfCompetitive()
        }
    }

    // =========================================================================
    // Timers (Countdown & Shot Clock)
    // =========================================================================

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _match.value
                if (!cur.isActive || cur.phase == MatchPhase.ROUND_OVER) break
                if (cur.isPaused) continue
                if (cur.timeRemainingSeconds <= 0) break

                val nextSec = (cur.timeRemainingSeconds - 1).coerceAtLeast(0)
                if (nextSec <= 0) {
                    _match.update { it.copy(timeRemainingSeconds = 0) }
                    if (cur.mode == GameMode.TIME_ATTACK) {
                        finishTimeAttackRun()
                    } else {
                        val winSide = if (cur.scoreP1 >= cur.scoreP2) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2
                        handleMatchCompleted(cur.pieces, winSide, cur.queenState, cur.queenState == QueenState.COVERED_P1, 0, 0, cur.scoreP1, cur.scoreP2)
                    }
                    break
                } else {
                    _match.update { it.copy(timeRemainingSeconds = nextSec) }
                }
            }
        }
    }

    private fun finishTimeAttackRun() {
        cancelRunningJobs()
        val m = _match.value
        val finalScore = m.scoreP1
        val coinsEarned = 100 + (finalScore * 3)
        val diamondsEarned = (finalScore / 40).coerceIn(2, 25)
        val xpEarned = 60 + (finalScore / 2)
        val prof = career.value
        soundEngine.playVictory(prof.soundEnabled, hapticsOn())

        _match.update { state ->
            state.copy(
                phase = MatchPhase.ROUND_OVER,
                winner = PlayerSide.PLAYER_1,
                timeRemainingSeconds = 0,
                visualEffects = emptyList(),
                strikerTrail = emptyList(),
                coinsEarnedLastMatch = coinsEarned,
                diamondsEarnedLastMatch = diamondsEarned,
                xpEarnedLastMatch = xpEarned,
                bannerMessage = "TIME UP! Final Blitz Score: $finalScore pts",
                bannerAccent = BannerTone.GOLD,
            )
        }
        recordModeStatsAndRewards(m, p1Won = true, coinsEarned = coinsEarned, diamondsEarned = diamondsEarned, xpEarned = xpEarned, scoreP1 = finalScore, pottedP1 = m.totalPottedP1, queenCoveredByP1 = false)
    }

    private fun startTurnTimerIfCompetitive() {
        turnTimerJob?.cancel()
        val initial = _match.value
        if (!initial.isActive || !initial.isTurnTimerActive || initial.phase == MatchPhase.ROUND_OVER || !career.value.shotTimerEnabled) return
        _match.update { it.copy(turnTimeRemaining = it.turnTimeLimit) }

        turnTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _match.value
                if (!cur.isActive || !cur.isTurnTimerActive || cur.phase == MatchPhase.ROUND_OVER) break
                if (cur.isPaused || cur.phase == MatchPhase.SIMULATING || cur.phase == MatchPhase.AI_THINKING) continue

                val nextSec = (cur.turnTimeRemaining - 1).coerceAtLeast(0)
                _match.update { it.copy(turnTimeRemaining = nextSec) }

                if (nextSec == 5) {
                    soundEngine.playUiTick(hapticsOn())
                    pushInGameNotice("HURRY UP!", "Only 5 seconds left to shoot!", BannerTone.FOUL)
                } else if (nextSec <= 0) {
                    handleTurnTimeExpired()
                    break
                }
            }
        }
    }

    private fun handleTurnTimeExpired() {
        val m = _match.value
        if (!m.isActive || m.phase == MatchPhase.ROUND_OVER || m.phase == MatchPhase.SIMULATING) return

        soundEngine.playFoul(career.value.soundEnabled, hapticsOn())
        val isMultiSeat = m.playerCount >= 3
        val nextSeat = if (isMultiSeat) (m.activeSeatIndex + 1) % m.playerCount else if (m.activeTurn == PlayerSide.PLAYER_1) 2 else 0
        val nextSide = if (isMultiSeat) {
            if (nextSeat % 2 == 0) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2
        } else {
            m.activeTurn.opponent()
        }
        val nextName = if (isMultiSeat) {
            m.fourPlayerNames.getOrElse(nextSeat) { "Player ${nextSeat + 1}" }
        } else {
            if (nextSide == PlayerSide.PLAYER_1) m.player1Name else m.player2Name
        }
        val validPos = CarromPhysicsEngine.findNearestValidStrikerPosForSeat(m.pieces, 0.5f, nextSeat)
        val (sx, sy) = CarromPhysicsEngine.baselineCoordsForSeat(nextSeat, validPos)
        val updatedPieces = m.pieces.map { p ->
            if (p.type == PieceType.STRIKER) {
                p.copy(x = sx, y = sy, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f)
            } else p
        }
        val isAiNext = isVsAiOpponent(m) && nextSide == PlayerSide.PLAYER_2

        pushInGameNotice("TIME OUT!", "Turn passed to $nextName", BannerTone.FOUL)
        _match.update { state ->
            state.copy(
                pieces = updatedPieces,
                activeSeatIndex = nextSeat,
                activeTurn = nextSide,
                phase = if (isAiNext) MatchPhase.AI_THINKING else MatchPhase.POSITIONING,
                aimTrajectory = null,
                strikerX = validPos,
                isStrikerPositionValid = true,
                turnTimeRemaining = state.turnTimeLimit,
                currentCombo = 0,
                bannerMessage = "Time Out! $nextName's Turn",
                bannerAccent = BannerTone.FOUL,
                calloutTitle = "TIME OUT!",
                calloutSubtitle = "$nextName's Turn",
                calloutTone = BannerTone.FOUL,
                calloutTick = state.calloutTick + 1,
            )
        }
        if (isAiNext) scheduleAiTurn() else startTurnTimerIfCompetitive()
    }

    // =========================================================================
    // Striker Positioning, Pro Aiming, Sensitivities & Shot Replay (Normal / Slow-Mo)
    // =========================================================================

    private fun isSoloMode(mode: GameMode): Boolean =
        mode == GameMode.PRACTICE || mode == GameMode.TIME_ATTACK ||
            mode == GameMode.SURVIVAL || mode == GameMode.TRICK_SHOT ||
            mode == GameMode.GOLDEN_SHOT || mode == GameMode.TARGET_CHALLENGE ||
            mode == GameMode.QUEEN_CHALLENGE

    private fun isLocalMultiplayer(m: MatchState): Boolean =
        m.mode == GameMode.PASS_AND_PLAY || m.mode == GameMode.THREE_PLAYER ||
            m.mode == GameMode.FOUR_PLAYER_2V2 ||
            (m.mode == GameMode.CUSTOM_MATCH && m.multiplayerType != MultiplayerType.VS_AI && m.multiplayerType != MultiplayerType.AI_VS_AI)

    private fun isVsAiOpponent(m: MatchState): Boolean =
        m.mode == GameMode.VS_AI || m.mode == GameMode.CLASSIC || m.mode == GameMode.FREESTYLE ||
            m.mode == GameMode.DISC_POOL || m.mode == GameMode.POINT_MODE ||
            m.mode == GameMode.TOURNAMENT || m.mode == GameMode.CAREER ||
            (m.mode == GameMode.CUSTOM_MATCH && m.multiplayerType == MultiplayerType.VS_AI)

    private fun computeUserAimLength(): Float {
        val prof = career.value
        val equippedStriker = CarromCatalog.strikerById(prof.equippedStrikerId)
        val lvlBonus = CarromProgressionCatalog.levelBonus(prof.strikerLevel(equippedStriker.id))
        val effectiveAim = (equippedStriker.aim + lvlBonus).coerceAtMost(14)
        return when {
            !prof.aimGuideEnabled -> 0.22f
            !prof.trajectoryPredictionEnabled -> 0.48f
            else -> (0.76f + effectiveAim * 0.046f).coerceAtMost(1.38f)
        }
    }

    fun moveStrikerOnBaseline(normalizedPos: Float) {
        val m = _match.value
        if (m.isReplayingShot || m.isPaused || m.isAiVsAi) return
        if (m.phase != MatchPhase.POSITIONING && m.phase != MatchPhase.AIMING) return
        if (!isLocalMultiplayer(m) && m.activeTurn == PlayerSide.PLAYER_2) return

        val seat = m.effectiveSeatIndex
        val clampedPos = normalizedPos.coerceIn(CarromPhysicsEngine.BASELINE_MIN_X, CarromPhysicsEngine.BASELINE_MAX_X)
        val valid = CarromPhysicsEngine.isStrikerSpotValidForSeat(m.pieces, clampedPos, seat)
        val (sx, sy) = CarromPhysicsEngine.baselineCoordsForSeat(seat, clampedPos)

        _match.update { state ->
            val updatedPieces = state.pieces.map { p ->
                if (p.type == PieceType.STRIKER) p.copy(x = sx, y = sy, vx = 0f, vy = 0f) else p
            }
            val updatedTrajectory = if (valid && state.phase == MatchPhase.AIMING && state.aimTrajectory != null && !state.aimTrajectory.isCancelZone) {
                val old = state.aimTrajectory
                CarromPhysicsEngine.computeAimTrajectory(
                    pieces = updatedPieces,
                    strikerX = sx,
                    strikerY = sy,
                    dirX = old.endX - old.startX,
                    dirY = old.endY - old.startY,
                    powerRatio = state.manualPowerRatio,
                    maxAimLength = computeUserAimLength(),
                )
            } else null

            state.copy(
                strikerX = clampedPos,
                isStrikerPositionValid = valid,
                phase = if (updatedTrajectory != null) MatchPhase.AIMING else MatchPhase.POSITIONING,
                aimTrajectory = updatedTrajectory,
                pieces = updatedPieces,
            )
        }
    }

    fun updateAimDrag(pullVectorX: Float, pullVectorY: Float, maxPullRadius: Float) {
        val m = _match.value
        if (m.isReplayingShot || m.isPaused || m.isAiVsAi) return
        if (m.phase != MatchPhase.POSITIONING && m.phase != MatchPhase.AIMING) return
        if (!isLocalMultiplayer(m) && m.activeTurn == PlayerSide.PLAYER_2) return
        if (!m.isStrikerPositionValid) return

        val striker = m.striker ?: return
        val prof = career.value
        val scaledX = pullVectorX * prof.aimSensitivity.coerceIn(0.6f, 1.6f)
        val scaledY = pullVectorY * prof.aimSensitivity.coerceIn(0.6f, 1.6f)
        val dist = hypot(scaledX, scaledY)
        val safeMax = (maxPullRadius / prof.powerSensitivity.coerceIn(0.6f, 1.6f)).coerceAtLeast(1f)
        val powerRatio = (dist / safeMax).coerceIn(0f, 1f)

        if (powerRatio < 0.08f) {
            _match.update {
                it.copy(
                    phase = MatchPhase.AIMING,
                    aimTrajectory = AimTrajectory(
                        startX = striker.x,
                        startY = striker.y,
                        endX = striker.x,
                        endY = striker.y,
                        powerRatio = powerRatio,
                        isCancelZone = true,
                    ),
                )
            }
            return
        }

        val trajectory = CarromPhysicsEngine.computeAimTrajectory(
            pieces = m.pieces,
            strikerX = striker.x,
            strikerY = striker.y,
            dirX = -scaledX,
            dirY = -scaledY,
            powerRatio = powerRatio,
            maxAimLength = computeUserAimLength(),
        )
        _match.update {
            it.copy(phase = MatchPhase.AIMING, aimTrajectory = trajectory, manualPowerRatio = powerRatio)
        }
    }

    fun aimTowardBoardPoint(normX: Float, normY: Float) {
        val m = _match.value
        if (m.isReplayingShot || m.isPaused || m.isAiVsAi) return
        if (m.phase != MatchPhase.POSITIONING && m.phase != MatchPhase.AIMING) return
        if (!isLocalMultiplayer(m) && m.activeTurn == PlayerSide.PLAYER_2) return
        if (!m.isStrikerPositionValid) return

        val striker = m.striker ?: return
        val dirX = normX - striker.x
        val dirY = normY - striker.y
        if (hypot(dirX, dirY) < 0.025f) return

        val power = m.manualPowerRatio.coerceIn(0.18f, 1f)
        val trajectory = CarromPhysicsEngine.computeAimTrajectory(
            pieces = m.pieces,
            strikerX = striker.x,
            strikerY = striker.y,
            dirX = dirX,
            dirY = dirY,
            powerRatio = power,
            maxAimLength = computeUserAimLength(),
        )
        _match.update { it.copy(phase = MatchPhase.AIMING, aimTrajectory = trajectory, manualPowerRatio = power) }
    }

    fun setShotPower(powerRatio: Float) {
        val m = _match.value
        if (m.isReplayingShot || m.isPaused || m.isAiVsAi) return
        if (m.phase != MatchPhase.POSITIONING && m.phase != MatchPhase.AIMING) return
        if (!isLocalMultiplayer(m) && m.activeTurn == PlayerSide.PLAYER_2) return
        if (!m.isStrikerPositionValid) return

        val clampedPower = powerRatio.coerceIn(0.12f, 1f)
        val striker = m.striker ?: return
        val existing = m.aimTrajectory
        val dirX: Float
        val dirY: Float
        if (existing != null && !existing.isCancelZone && hypot(existing.endX - existing.startX, existing.endY - existing.startY) > 1e-4f) {
            dirX = existing.endX - existing.startX
            dirY = existing.endY - existing.startY
        } else {
            val seat = m.effectiveSeatIndex
            dirX = when (seat) { 1 -> 1f; 3 -> -1f; else -> 0f }
            dirY = when (seat) { 0 -> -1f; 2 -> 1f; else -> 0f }
        }
        val trajectory = CarromPhysicsEngine.computeAimTrajectory(
            pieces = m.pieces,
            strikerX = striker.x,
            strikerY = striker.y,
            dirX = dirX,
            dirY = dirY,
            powerRatio = clampedPower,
            maxAimLength = computeUserAimLength(),
        )
        _match.update { it.copy(phase = MatchPhase.AIMING, aimTrajectory = trajectory, manualPowerRatio = clampedPower) }
    }

    fun cancelAim() {
        val m = _match.value
        if (m.phase == MatchPhase.AIMING) {
            _match.update { it.copy(phase = MatchPhase.POSITIONING, aimTrajectory = null) }
        }
    }

    fun releaseAimAndShoot() {
        val m = _match.value
        if (m.phase != MatchPhase.AIMING || m.isPaused) return
        val traj = m.aimTrajectory
        if (traj == null || traj.isCancelZone || traj.powerRatio < 0.08f) {
            cancelAim()
            return
        }
        val equippedStriker = CarromCatalog.strikerById(career.value.equippedStrikerId)
        val lvlBonus = CarromProgressionCatalog.levelBonus(career.value.strikerLevel(equippedStriker.id))
        fireShot(
            dirX = traj.endX - traj.startX,
            dirY = traj.endY - traj.startY,
            powerRatio = traj.powerRatio,
            speedMultiplier = (equippedStriker.maxSpeedMultiplier + lvlBonus * 0.045f).coerceAtMost(1.36f),
            frictionBonus = (equippedStriker.frictionBonus + lvlBonus * 0.014f).coerceAtMost(0.18f),
        )
    }

    fun replayLastShot(slowMo: Boolean = false) {
        val m = _match.value
        if (!m.isActive || m.phase == MatchPhase.SIMULATING || lastShotFrames.isEmpty()) return
        if (m.isReplayingShot) {
            stopShotReplay()
            return
        }
        replayJob?.cancel()
        preReplayPieces = m.pieces
        soundEngine.playSlowMoWhoosh(career.value.soundEnabled)
        _match.update { it.copy(isReplayingShot = true, isSlowMoReplay = slowMo, aimTrajectory = null) }
        val frames = lastShotFrames
        val frameDelayMs = if (slowMo) 54L else 24L
        replayJob = viewModelScope.launch {
            for (frame in frames) {
                if (!_match.value.isActive || !_match.value.isReplayingShot) break
                _match.update { state ->
                    state.copy(pieces = frame.pieces, strikerTrail = frame.trail)
                }
                delay(frameDelayMs)
            }
            delay(320L)
            stopShotReplay()
        }
    }

    fun stopShotReplay() {
        replayJob?.cancel()
        replayJob = null
        val restore = preReplayPieces
        preReplayPieces = null
        _match.update { state ->
            state.copy(
                isReplayingShot = false,
                isSlowMoReplay = false,
                pieces = restore ?: state.pieces,
                strikerTrail = emptyList(),
            )
        }
    }

    // =========================================================================
    // 2D Physics Simulation Loop (FPS & Battery Saver Aware)
    // =========================================================================

    private fun fireShot(
        dirX: Float,
        dirY: Float,
        powerRatio: Float,
        speedMultiplier: Float,
        frictionBonus: Float,
    ) {
        turnTimerJob?.cancel()
        replayJob?.cancel()
        preReplayPieces = null
        val m = _match.value
        val (vx, vy) = CarromPhysicsEngine.launchVelocity(dirX, dirY, powerRatio, speedMultiplier)
        val shooter = m.activeTurn
        val prof = career.value
        val speedKmh = (hypot(vx, vy) * 52f).toInt().coerceIn(18, 175)
        val isPowerShot = speedKmh >= 105

        if (isPowerShot) {
            pushInGameNotice("POWER SHOT!", "$speedKmh km/h rocket strike!", BannerTone.GOLD)
            soundEngine.playPowerBreak(prof.soundEnabled, hapticsOn())
        } else {
            soundEngine.playPieceCollision(
                intensity = (0.35f + powerRatio * 0.65f),
                soundEnabled = prof.soundEnabled,
                hapticsEnabled = hapticsOn(),
            )
        }

        _match.update { state ->
            state.copy(
                phase = MatchPhase.SIMULATING,
                aimTrajectory = null,
                shotPocketedIds = emptyList(),
                shotStrikerPocketed = false,
                lastShotSpeedKmh = speedKmh,
                strikerTrail = emptyList(),
                isSlowMoActive = false,
                isReplayingShot = false,
                boardShakeTick = if (isPowerShot) state.boardShakeTick + 1 else state.boardShakeTick,
                boardShakeIntensity = if (isPowerShot) 0.72f else state.boardShakeIntensity,
                totalShotsP1 = state.totalShotsP1 + if (shooter == PlayerSide.PLAYER_1) 1 else 0,
                totalShotsP2 = state.totalShotsP2 + if (shooter == PlayerSide.PLAYER_2) 1 else 0,
                pieces = state.pieces.map { p ->
                    if (p.type == PieceType.STRIKER) p.copy(vx = vx, vy = vy) else p
                },
            )
        }

        val recordedFrames = mutableListOf<ShotReplayFrame>()
        var frameCounter = 0

        simJob?.cancel()
        simJob = viewModelScope.launch {
            var lastNano = System.nanoTime()
            val accumulatedPocketed = mutableListOf<Int>()
            var strikerFoul = false
            var slowMoRemainingSec = 0f
            var slowMoTriggeredThisShot = false

            val effectiveFps = when {
                career.value.batterySaverEnabled -> 30
                else -> career.value.targetFps.coerceIn(30, 120)
            }
            val frameMs = (1000L / effectiveFps).coerceIn(8L, 33L)

            while (true) {
                delay(frameMs)
                val curState = _match.value
                if (!curState.isActive || curState.phase == MatchPhase.ROUND_OVER) break
                if (curState.isPaused) {
                    lastNano = System.nanoTime()
                    continue
                }

                val now = System.nanoTime()
                val rawDt = ((now - lastNano) / 1_000_000_000f).coerceIn(0.008f, 0.032f)
                lastNano = now

                if (!slowMoTriggeredThisShot && !career.value.batterySaverEnabled) {
                    val whiteLeft = curState.pieces.count { it.type == PieceType.WHITE && !it.isPocketed }
                    val blackLeft = curState.pieces.count { it.type == PieceType.BLACK && !it.isPocketed }
                    val dramaticNearPocket = curState.pieces.any { p ->
                        if (p.isPocketed || p.type == PieceType.STRIKER) return@any false
                        if (hypot(p.vx, p.vy) < 0.14f) return@any false
                        val isDramatic = p.type == PieceType.QUEEN ||
                            (p.type == PieceType.WHITE && whiteLeft == 1) ||
                            (p.type == PieceType.BLACK && blackLeft == 1)
                        isDramatic && CarromPhysicsEngine.pockets.any { pk ->
                            hypot(p.x - pk.x, p.y - pk.y) < CarromPhysicsEngine.POCKET_PULL_RADIUS * 1.45f
                        }
                    }
                    if (dramaticNearPocket) {
                        slowMoTriggeredThisShot = true
                        slowMoRemainingSec = 0.78f
                        soundEngine.playSlowMoWhoosh(career.value.soundEnabled)
                    }
                }

                val isSlowMoNow = slowMoRemainingSec > 0f
                val dt = if (isSlowMoNow) {
                    slowMoRemainingSec = (slowMoRemainingSec - rawDt).coerceAtLeast(0f)
                    rawDt * 0.34f
                } else rawDt

                val step = CarromPhysicsEngine.stepSimulation(
                    pieces = curState.pieces,
                    dtSeconds = dt,
                    strikerFrictionBonus = frictionBonus,
                )

                val pSettings = career.value
                var triggerShake = 0f
                if (step.maxPieceImpactSpeed > 0.14f) {
                    soundEngine.playPieceCollision(
                        intensity = (step.maxPieceImpactSpeed / 2.0f).coerceIn(0.15f, 1f),
                        soundEnabled = pSettings.soundEnabled,
                        hapticsEnabled = hapticsOn(),
                    )
                    if (step.maxPieceImpactSpeed > 1.35f) {
                        triggerShake = (step.maxPieceImpactSpeed / 2.1f).coerceIn(0.45f, 1f)
                    }
                }
                if (step.maxWallImpactSpeed > 0.22f) {
                    soundEngine.playWallBounce(
                        intensity = (step.maxWallImpactSpeed / 2.2f).coerceIn(0.15f, 1f),
                        soundEnabled = pSettings.soundEnabled,
                    )
                }

                val allowParticles = pSettings.particleEffectsEnabled && !pSettings.lowRamModeEnabled
                val nextEffects = if (allowParticles) {
                    curState.visualEffects.mapNotNull { fx ->
                        val stepRate = if (fx.kind == BoardEffectKind.IMPACT_SPARK) 3.4f else 1.55f
                        val nextP = fx.progress + dt * stepRate
                        if (nextP >= 1f) null else fx.copy(progress = nextP)
                    }.toMutableList()
                } else mutableListOf()

                if (allowParticles) {
                    for (imp in step.impactPoints) {
                        if (nextEffects.size < 14) {
                            nextEffects += BoardVisualEffect(nextEffectId++, imp.x, imp.y, BoardEffectKind.IMPACT_SPARK)
                        }
                    }
                }

                if (step.newlyPocketedIds.isNotEmpty()) {
                    accumulatedPocketed += step.newlyPocketedIds
                    val pocketedQueen = step.newlyPocketedIds.any { id ->
                        step.pieces.firstOrNull { it.id == id }?.type == PieceType.QUEEN
                    }
                    soundEngine.playPocketDrop(pocketedQueen, pSettings.soundEnabled, hapticsOn())
                    for (pid in step.newlyPocketedIds) {
                        val piece = step.pieces.firstOrNull { it.id == pid } ?: continue
                        val pk = CarromPhysicsEngine.pockets.getOrNull(piece.pocketIndex)
                        if (allowParticles) {
                            nextEffects += BoardVisualEffect(
                                id = nextEffectId++,
                                x = pk?.x ?: piece.x,
                                y = pk?.y ?: piece.y,
                                kind = if (piece.type == PieceType.QUEEN) BoardEffectKind.QUEEN_BURST else BoardEffectKind.POCKET_BURST,
                            )
                        }
                        when (piece.type) {
                            PieceType.QUEEN -> pushInGameNotice("RED QUEEN POTTED!", "Cover on next shot!", BannerTone.QUEEN)
                            PieceType.WHITE -> pushInGameNotice("+1 WHITE POTTED!", "Great precision!", BannerTone.SUCCESS)
                            PieceType.BLACK -> pushInGameNotice("+1 BLACK POTTED!", "Clean pocket!", BannerTone.GOLD)
                            else -> Unit
                        }
                    }
                }

                if (step.strikerPocketed) {
                    strikerFoul = true
                    soundEngine.playFoul(pSettings.soundEnabled, hapticsOn())
                    pushInGameNotice("STRIKER FOUL!", if (curState.foulRuleEnabled) "Due coin returned" else "Fouls OFF", BannerTone.FOUL)
                    if (allowParticles) {
                        val s = step.pieces.firstOrNull { it.type == PieceType.STRIKER }
                        val pk = s?.let { CarromPhysicsEngine.pockets.getOrNull(it.pocketIndex) }
                        nextEffects += BoardVisualEffect(nextEffectId++, pk?.x ?: 0.5f, pk?.y ?: 0.5f, BoardEffectKind.FOUL_BURST)
                    }
                }

                val strikerNow = step.pieces.firstOrNull { it.type == PieceType.STRIKER }
                val strikerSpeed = strikerNow?.let { hypot(it.vx, it.vy) } ?: 0f
                val nextTrail = if (!pSettings.lowRamModeEnabled) {
                    curState.strikerTrail.mapNotNull { pt ->
                        val a = pt.alpha - dt * 5.0f
                        if (a <= 0.04f) null else pt.copy(alpha = a)
                    }.toMutableList().apply {
                        if (strikerNow != null && !strikerNow.isPocketed && strikerSpeed > 0.36f) {
                            add(StrikerTrailPoint(strikerNow.x, strikerNow.y, (strikerSpeed / 2.0f).coerceIn(0.28f, 0.80f)))
                            if (size > 15) removeAt(0)
                        }
                    }
                } else emptyList()

                if (!pSettings.lowRamModeEnabled && frameCounter++ % 2 == 0 && recordedFrames.size < 100) {
                    recordedFrames += ShotReplayFrame(pieces = step.pieces, trail = nextTrail.toList())
                }

                val queenHitShake = if (step.newlyPocketedIds.any { id ->
                        step.pieces.firstOrNull { it.id == id }?.type == PieceType.QUEEN
                    }
                ) 0.85f else triggerShake

                _match.update {
                    it.copy(
                        pieces = step.pieces,
                        visualEffects = nextEffects,
                        strikerTrail = nextTrail,
                        isSlowMoActive = isSlowMoNow,
                        boardShakeTick = if (queenHitShake > 0f) it.boardShakeTick + 1 else it.boardShakeTick,
                        boardShakeIntensity = if (queenHitShake > 0f) queenHitShake else it.boardShakeIntensity,
                    )
                }

                if (step.allSettled) {
                    lastShotFrames = recordedFrames.toList()
                    _match.update {
                        it.copy(isSlowMoActive = false, hasLastShotReplay = lastShotFrames.size >= 4)
                    }
                    finishShotAndResolveTurn(accumulatedPocketed, strikerFoul)
                    break
                }
            }
        }
    }

    // =========================================================================
    // Turn Resolution for All 12 Game Modes & 7 Multiplayer Modes
    // =========================================================================

    private fun finishShotAndResolveTurn(pocketedIds: List<Int>, strikerPocketed: Boolean) {
        val m = _match.value
        if (!m.isActive || m.phase == MatchPhase.ROUND_OVER) return

        when (m.mode) {
            GameMode.TIME_ATTACK -> { resolveTimeAttackShot(m, pocketedIds, strikerPocketed); return }
            GameMode.SURVIVAL -> { resolveSurvivalShot(m, pocketedIds, strikerPocketed); return }
            GameMode.TRICK_SHOT -> { resolveTrickShotTurn(m, pocketedIds, strikerPocketed); return }
            GameMode.TARGET_CHALLENGE -> { resolveTargetChallengeTurn(m, pocketedIds, strikerPocketed); return }
            GameMode.QUEEN_CHALLENGE -> { resolveQueenChallengeTurn(m, pocketedIds, strikerPocketed); return }
            GameMode.GOLDEN_SHOT -> { resolveGoldenShotTurn(m, strikerPocketed); return }
            else -> Unit
        }

        val shooter = m.activeTurn
        val isFreestyle = m.ruleSet == CarromRuleSet.FREESTYLE || m.mode == GameMode.PRACTICE ||
            m.mode == GameMode.POINT_MODE || m.mode == GameMode.THREE_PLAYER ||
            (m.mode == GameMode.FOUR_PLAYER_2V2 && !m.isTeam2v2)

        val (resolvedPieces, result) = if (isFreestyle) {
            CarromPhysicsEngine.resolveFreestyleShot(
                pieces = m.pieces,
                shooter = shooter,
                queenState = m.queenState,
                shotPocketedIds = pocketedIds,
                strikerPocketed = strikerPocketed,
                currentScoreP1 = m.scoreP1,
                currentScoreP2 = m.scoreP2,
                isPractice = m.mode == GameMode.PRACTICE,
                pointTarget = m.pointTarget,
                whitePoints = m.customConfig.whiteCoinPoints,
                blackPoints = m.customConfig.blackCoinPoints,
                queenPoints = m.customConfig.queenPoints,
                foulRuleEnabled = m.foulRuleEnabled,
                queenRuleEnabled = m.queenRuleEnabled,
            )
        } else {
            CarromPhysicsEngine.resolveShot(
                pieces = m.pieces,
                shooter = shooter,
                queenState = m.queenState,
                shotPocketedIds = pocketedIds,
                strikerPocketed = strikerPocketed,
                foulRuleEnabled = m.foulRuleEnabled,
                queenRuleEnabled = m.queenRuleEnabled,
            )
        }

        val ownType = shooter.assignedPieceType()
        val pottedCount = if (isFreestyle) {
            pocketedIds.count { id -> m.pieces.firstOrNull { it.id == id }?.type != PieceType.STRIKER }
        } else {
            pocketedIds.count { id -> m.pieces.firstOrNull { it.id == id }?.type == ownType }
        }
        val isPerfectShot = !result.isFoul && (pottedCount >= 2 || result.queenCoveredNow)
        if (isPerfectShot && shooter == PlayerSide.PLAYER_1 && !m.isAiVsAi) {
            viewModelScope.launch { repository.updateProfile { it.copy(perfectShots = it.perfectShots + 1) } }
        }

        val nextCombo = when {
            result.isFoul -> 0
            pottedCount > 0 && result.nextTurn == shooter -> m.currentCombo + pottedCount
            else -> 0
        }

        // Track individual seat scores for 3-Player & 4-Player Free-For-All!
        val isMultiSeat = m.playerCount >= 3
        val updatedSeatScores = m.seatScores.toMutableList()
        if (isMultiSeat && m.activeSeatIndex in updatedSeatScores.indices) {
            val ptsGain = if (shooter == PlayerSide.PLAYER_1) result.pointsDeltaP1 else result.pointsDeltaP2
            updatedSeatScores[m.activeSeatIndex] = (updatedSeatScores[m.activeSeatIndex] + ptsGain).coerceAtLeast(0)
        }

        val newScoreP1 = (m.scoreP1 + result.pointsDeltaP1).coerceAtLeast(0)
        val newScoreP2 = (m.scoreP2 + result.pointsDeltaP2).coerceAtLeast(0)

        // Check multi-seat FFA win condition (3P or 4P non-team)
        if (isMultiSeat && !m.isTeam2v2) {
            val coinsRemaining = resolvedPieces.count { (it.type == PieceType.WHITE || it.type == PieceType.BLACK) && !it.isPocketed }
            val seatHitTarget = updatedSeatScores.indexOfFirst { it >= m.pointTarget }
            if (seatHitTarget >= 0 || coinsRemaining == 0) {
                val winIdx = if (seatHitTarget >= 0) seatHitTarget else updatedSeatScores.take(m.playerCount).indices.maxByOrNull { updatedSeatScores[it] } ?: 0
                val winName = m.fourPlayerNames.getOrElse(winIdx) { "Player ${winIdx + 1}" }
                _match.update { it.copy(seatScores = updatedSeatScores, winnerSeatLabel = winName) }
                handleMatchCompleted(
                    resolvedPieces = resolvedPieces,
                    winner = if (winIdx == 0) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2,
                    queenState = result.nextQueenState,
                    queenCoveredByP1 = winIdx == 0 && result.nextQueenState == QueenState.COVERED_P1,
                    p1ExtraPotted = if (shooter == PlayerSide.PLAYER_1) pottedCount else 0,
                    p2ExtraPotted = if (shooter == PlayerSide.PLAYER_2) pottedCount else 0,
                    finalScoreP1 = updatedSeatScores[0],
                    finalScoreP2 = updatedSeatScores.drop(1).maxOrNull() ?: 0,
                )
                return
            }
        }

        if (result.winner != null) {
            handleMatchCompleted(
                resolvedPieces = resolvedPieces,
                winner = result.winner,
                queenState = result.nextQueenState,
                queenCoveredByP1 = result.nextQueenState == QueenState.COVERED_P1,
                p1ExtraPotted = if (shooter == PlayerSide.PLAYER_1) pottedCount else 0,
                p2ExtraPotted = if (shooter == PlayerSide.PLAYER_2) pottedCount else 0,
                finalScoreP1 = newScoreP1,
                finalScoreP2 = newScoreP2,
            )
            return
        }

        val nextSeatIndex = if (isMultiSeat) {
            if (result.nextTurn == shooter) m.activeSeatIndex else (m.activeSeatIndex + 1) % m.playerCount
        } else {
            if (result.nextTurn == PlayerSide.PLAYER_1) 0 else 2
        }
        val nextSideActual = if (isMultiSeat) {
            if (nextSeatIndex % 2 == 0) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2
        } else result.nextTurn

        val isAiNext = m.isAiVsAi || (isVsAiOpponent(m) && nextSideActual == PlayerSide.PLAYER_2)
        val nextPhase = if (isAiNext) MatchPhase.AI_THINKING else MatchPhase.POSITIONING

        val practiceCleared = m.mode == GameMode.PRACTICE && resolvedPieces.none { it.type != PieceType.STRIKER && !it.isPocketed }
        val positionedPieces = if (practiceCleared) {
            CarromPhysicsEngine.createPracticeDrillRack(m.practiceSubMode)
        } else if (isMultiSeat) {
            val validPos = CarromPhysicsEngine.findNearestValidStrikerPosForSeat(resolvedPieces, 0.5f, nextSeatIndex)
            val (sx, sy) = CarromPhysicsEngine.baselineCoordsForSeat(nextSeatIndex, validPos)
            resolvedPieces.map { p ->
                if (p.type == PieceType.STRIKER) p.copy(x = sx, y = sy, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f) else p
            }
        } else resolvedPieces

        val finalStrikerX = if (practiceCleared) {
            positionedPieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        } else if (isMultiSeat) {
            CarromPhysicsEngine.findNearestValidStrikerPosForSeat(resolvedPieces, 0.5f, nextSeatIndex)
        } else {
            resolvedPieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        }

        val nextName = if (isMultiSeat) {
            m.fourPlayerNames.getOrElse(nextSeatIndex) { "Player ${nextSeatIndex + 1}" }
        } else {
            if (nextSideActual == PlayerSide.PLAYER_1) m.player1Name else m.player2Name
        }

        val bannerTone = when {
            result.isFoul -> BannerTone.FOUL
            result.queenCoveredNow || result.nextQueenState == QueenState.PENDING_COVER_P1 || result.nextQueenState == QueenState.PENDING_COVER_P2 -> BannerTone.QUEEN
            result.nextTurn == shooter && pottedCount > 0 -> BannerTone.SUCCESS
            else -> BannerTone.NEUTRAL
        }

        val callout: Triple<String, String, BannerTone>? = when {
            result.isFoul -> Triple("STRIKER FOUL!", result.bannerSubtitle, BannerTone.FOUL)
            result.queenCoveredNow -> Triple("QUEEN COVERED!", "Bonus + Extra Turn!", BannerTone.QUEEN)
            result.nextQueenState == QueenState.PENDING_COVER_P1 || result.nextQueenState == QueenState.PENDING_COVER_P2 ->
                Triple("RED QUEEN POTTED!", "Cover on next shot!", BannerTone.QUEEN)
            pottedCount >= 2 -> Triple("MULTI-POCKET!", "$pottedCount coins in one strike!", BannerTone.GOLD)
            nextCombo >= 3 && result.nextTurn == shooter -> Triple("${nextCombo}x COMBO!", "Unstoppable aim!", BannerTone.SUCCESS)
            result.nextTurn != shooter && m.mode != GameMode.PRACTICE -> Triple("${nextName.uppercase()}'S TURN", "Ready to strike", BannerTone.NEUTRAL)
            else -> null
        }

        if (shooter == PlayerSide.PLAYER_1 && !m.isAiVsAi && (pottedCount > 0 || result.queenCoveredNow)) {
            viewModelScope.launch {
                repository.updateProfile { prof ->
                    val today = System.currentTimeMillis() / 86_400_000L
                    prof.copy(
                        missionEpochDay = today,
                        dailyCoinsPotted = prof.dailyCoinsPotted + pottedCount,
                        dailyQueensCovered = prof.dailyQueensCovered + if (result.queenCoveredNow) 1 else 0,
                    )
                }
            }
        }

        _match.update { state ->
            state.copy(
                pieces = positionedPieces,
                activeSeatIndex = nextSeatIndex,
                activeTurn = nextSideActual,
                phase = nextPhase,
                strikerX = finalStrikerX,
                isStrikerPositionValid = true,
                turnTimeRemaining = state.turnTimeLimit,
                queenState = if (practiceCleared) QueenState.ON_BOARD else result.nextQueenState,
                bannerMessage = if (practiceCleared) "${state.practiceSubMode.label} Cleared! Fresh rack ready!" else "${result.bannerTitle} • $nextName",
                bannerAccent = if (practiceCleared) BannerTone.GOLD else bannerTone,
                calloutTitle = callout?.first ?: state.calloutTitle,
                calloutSubtitle = callout?.second ?: state.calloutSubtitle,
                calloutTone = callout?.third ?: state.calloutTone,
                calloutTick = if (callout != null) state.calloutTick + 1 else state.calloutTick,
                scoreP1 = newScoreP1,
                scoreP2 = newScoreP2,
                seatScores = updatedSeatScores,
                currentCombo = nextCombo,
                visualEffects = emptyList(),
                strikerTrail = emptyList(),
                totalPottedP1 = state.totalPottedP1 + if (shooter == PlayerSide.PLAYER_1) pottedCount else 0,
                totalPottedP2 = state.totalPottedP2 + if (shooter == PlayerSide.PLAYER_2) pottedCount else 0,
                foulFlashTick = if (result.isFoul) state.foulFlashTick + 1 else state.foulFlashTick,
            )
        }

        if (career.value.autoReplayEnabled && isPerfectShot && !isAiNext) {
            replayLastShot(slowMo = true)
        }

        if (isAiNext) scheduleAiTurn()
        else if (m.isTurnTimerActive) startTurnTimerIfCompetitive()
    }

    private fun resolveTargetChallengeTurn(m: MatchState, pocketedIds: List<Int>, strikerPocketed: Boolean) {
        val working = m.pieces.toMutableList()
        val nextShots = (m.shotsRemaining - 1).coerceAtLeast(0)
        val targetsRemaining = working.count { it.id in m.targetCoinIds && !it.isPocketed }
        val pottedCount = pocketedIds.count { it in m.targetCoinIds }

        if (targetsRemaining == 0 && !strikerPocketed) {
            val coinsEarned = 350 + targetChallengeStage * 120
            val diamondsEarned = 8 + (targetChallengeStage * 2).coerceAtMost(20)
            val xpEarned = 140
            soundEngine.playVictory(career.value.soundEnabled, hapticsOn())
            _match.update {
                it.copy(
                    pieces = working,
                    shotsRemaining = nextShots,
                    phase = MatchPhase.ROUND_OVER,
                    winner = PlayerSide.PLAYER_1,
                    coinsEarnedLastMatch = coinsEarned,
                    diamondsEarnedLastMatch = diamondsEarned,
                    xpEarnedLastMatch = xpEarned,
                    bannerMessage = "TARGET STAGE $targetChallengeStage CLEARED! +$coinsEarned Coins & +$diamondsEarned💎",
                    bannerAccent = BannerTone.GOLD,
                )
            }
            recordModeStatsAndRewards(m, true, coinsEarned, diamondsEarned, xpEarned, m.scoreP1 + 100, m.totalPottedP1 + pottedCount, false)
            return
        }

        if (strikerPocketed || nextShots == 0) {
            soundEngine.playFoul(career.value.soundEnabled, hapticsOn())
            _match.update {
                it.copy(
                    pieces = working,
                    shotsRemaining = nextShots,
                    phase = MatchPhase.ROUND_OVER,
                    winner = PlayerSide.PLAYER_2,
                    coinsEarnedLastMatch = 30,
                    xpEarnedLastMatch = 20,
                    bannerMessage = if (strikerPocketed) "Striker Foul! Retry Target Challenge" else "Out of Shots ($targetsRemaining target(s) left)",
                    bannerAccent = BannerTone.FOUL,
                )
            }
            return
        }

        val sIdx = working.indexOfFirst { it.type == PieceType.STRIKER }
        val sx = CarromPhysicsEngine.findNearestValidStrikerX(working, 0.5f, PlayerSide.PLAYER_1)
        if (sIdx >= 0) {
            working[sIdx] = working[sIdx].copy(x = sx, y = CarromPhysicsEngine.BASELINE_Y_P1, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f)
        }
        _match.update {
            it.copy(
                pieces = working,
                phase = MatchPhase.POSITIONING,
                strikerX = sx,
                isStrikerPositionValid = true,
                shotsRemaining = nextShots,
                scoreP1 = it.scoreP1 + pottedCount * 25,
                totalPottedP1 = it.totalPottedP1 + pottedCount,
                bannerMessage = "$targetsRemaining Target(s) left • $nextShots shot(s) remaining",
                bannerAccent = if (pottedCount > 0) BannerTone.SUCCESS else BannerTone.NEUTRAL,
            )
        }
    }

    private fun resolveQueenChallengeTurn(m: MatchState, pocketedIds: List<Int>, strikerPocketed: Boolean) {
        val (resolvedPieces, res) = CarromPhysicsEngine.resolveShot(
            pieces = m.pieces,
            shooter = PlayerSide.PLAYER_1,
            queenState = m.queenState,
            shotPocketedIds = pocketedIds,
            strikerPocketed = strikerPocketed,
        )
        val nextShots = (m.shotsRemaining - 1).coerceAtLeast(0)
        if (res.queenCoveredNow || res.nextQueenState == QueenState.COVERED_P1) {
            val coinsEarned = 600
            val diamondsEarned = 15
            val xpEarned = 180
            soundEngine.playVictory(career.value.soundEnabled, hapticsOn())
            _match.update {
                it.copy(
                    pieces = resolvedPieces,
                    queenState = QueenState.COVERED_P1,
                    shotsRemaining = nextShots,
                    phase = MatchPhase.ROUND_OVER,
                    winner = PlayerSide.PLAYER_1,
                    coinsEarnedLastMatch = coinsEarned,
                    diamondsEarnedLastMatch = diamondsEarned,
                    xpEarnedLastMatch = xpEarned,
                    bannerMessage = "RED QUEEN COVERED! +$coinsEarned Coins & +$diamondsEarned💎",
                    bannerAccent = BannerTone.QUEEN,
                )
            }
            recordModeStatsAndRewards(m, true, coinsEarned, diamondsEarned, xpEarned, 150, m.totalPottedP1 + 2, true)
            return
        }
        if (nextShots == 0) {
            soundEngine.playFoul(career.value.soundEnabled, hapticsOn())
            _match.update {
                it.copy(
                    pieces = resolvedPieces,
                    queenState = res.nextQueenState,
                    shotsRemaining = 0,
                    phase = MatchPhase.ROUND_OVER,
                    winner = PlayerSide.PLAYER_2,
                    coinsEarnedLastMatch = 35,
                    xpEarnedLastMatch = 25,
                    bannerMessage = "Out of Shots! Queen was not covered in time.",
                    bannerAccent = BannerTone.FOUL,
                )
            }
            return
        }
        val fixedPieces = resolvedPieces.map { p ->
            if (p.type == PieceType.STRIKER) {
                val sx = CarromPhysicsEngine.findNearestValidStrikerX(resolvedPieces, 0.5f, PlayerSide.PLAYER_1)
                p.copy(x = sx, y = CarromPhysicsEngine.BASELINE_Y_P1, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f)
            } else p
        }
        val sx = fixedPieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        _match.update {
            it.copy(
                pieces = fixedPieces,
                activeTurn = PlayerSide.PLAYER_1,
                phase = MatchPhase.POSITIONING,
                strikerX = sx,
                isStrikerPositionValid = true,
                queenState = res.nextQueenState,
                shotsRemaining = nextShots,
                bannerMessage = "${res.bannerTitle} • $nextShots shot(s) left to Cover Queen!",
                bannerAccent = if (res.nextQueenState == QueenState.PENDING_COVER_P1) BannerTone.QUEEN else BannerTone.NEUTRAL,
            )
        }
    }

    private fun resolveGoldenShotTurn(m: MatchState, strikerPocketed: Boolean) {
        val target = m.goldenShotTarget ?: return
        val queen = m.pieces.firstOrNull { it.type == PieceType.QUEEN }
        val dist = if (queen != null && !queen.isPocketed) hypot(queen.x - target.x, queen.y - target.y) else 99f

        val (title, subtitle, coinsEarned, diamondsEarned, xpEarned, isBullseye, won) = when {
            strikerPocketed -> GoldenResult("STRIKER FOUL!", "Striker fell in pocket", 0, 0, 100, false, false)
            queen == null || queen.isPocketed -> GoldenResult("OVERSHOT!", "Queen fell in pocket", 500, 2, 150, false, false)
            dist <= target.bullseyeRadius -> GoldenResult("PERFECT BULLSEYE!", "+15,000 Coins & +30💎!", 15_000, 30, 450, true, true)
            dist <= target.innerRadius -> GoldenResult("GOLD RING HIT!", "+6,000 Coins & +14💎!", 6_000, 14, 280, false, true)
            dist <= target.outerRadius -> GoldenResult("OUTER RING HIT!", "+2,500 Coins & +6💎!", 2_500, 6, 180, false, true)
            else -> GoldenResult("CLOSE TRY!", "Stop the Red Queen inside the ring!", 300, 1, 100, false, false)
        }

        if (won) soundEngine.playUpgradeOrJackpot(career.value.soundEnabled, hapticsOn())
        else soundEngine.playFoul(career.value.soundEnabled, hapticsOn())

        _match.update {
            it.copy(
                phase = MatchPhase.ROUND_OVER,
                winner = if (won) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2,
                shotsRemaining = 0,
                coinsEarnedLastMatch = coinsEarned,
                diamondsEarnedLastMatch = diamondsEarned,
                xpEarnedLastMatch = xpEarned,
                bannerMessage = "$title • $subtitle",
                bannerAccent = if (won) BannerTone.GOLD else BannerTone.FOUL,
            )
        }
        val today = System.currentTimeMillis() / 86_400_000L
        viewModelScope.launch {
            repository.updateProfile { cur ->
                cur.copy(
                    coins = cur.coins + coinsEarned,
                    diamonds = cur.diamonds + diamondsEarned,
                    xp = cur.xp + xpEarned,
                    goldenShotEpochDay = today,
                    goldenShotBullseyes = cur.goldenShotBullseyes + if (isBullseye) 1 else 0,
                    currencyHistory = appendTransaction(cur, CurrencyType.COINS, coinsEarned, "Golden Shot"),
                )
            }
        }
    }

    private data class GoldenResult(
        val title: String, val subtitle: String, val coins: Int, val diamonds: Int,
        val xp: Int, val isBullseye: Boolean, val won: Boolean,
    )

    private fun resolveTimeAttackShot(m: MatchState, pocketedIds: List<Int>, strikerPocketed: Boolean) {
        val working = m.pieces.toMutableList()
        val pottedPieces = pocketedIds.mapNotNull { id -> working.firstOrNull { it.id == id } }
        val nonQueen = pottedPieces.count { it.type == PieceType.WHITE || it.type == PieceType.BLACK }
        val gotQueen = pottedPieces.any { it.type == PieceType.QUEEN }

        var deltaPts = if (strikerPocketed) -10 else nonQueen * 10 + if (gotQueen) 50 else 0
        var timeBonus = if (strikerPocketed) -3 else nonQueen * 2 + if (gotQueen) 5 else 0
        val boardCleared = working.none { it.type != PieceType.STRIKER && !it.isPocketed }
        val nextPieces = if (boardCleared) {
            timeBonus += 10; deltaPts += 50
            CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        } else {
            val sIdx = working.indexOfFirst { it.type == PieceType.STRIKER }
            val sx = CarromPhysicsEngine.findNearestValidStrikerX(working, 0.5f, PlayerSide.PLAYER_1)
            if (sIdx >= 0) working[sIdx] = working[sIdx].copy(x = sx, y = CarromPhysicsEngine.BASELINE_Y_P1, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f)
            working
        }
        val nextStrikerX = nextPieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        _match.update { state ->
            state.copy(
                pieces = nextPieces,
                phase = MatchPhase.POSITIONING,
                strikerX = nextStrikerX,
                isStrikerPositionValid = true,
                scoreP1 = (state.scoreP1 + deltaPts).coerceAtLeast(0),
                timeRemainingSeconds = (state.timeRemainingSeconds + timeBonus).coerceIn(1, 180),
                totalPottedP1 = state.totalPottedP1 + nonQueen + if (gotQueen) 1 else 0,
                currentCombo = if (!strikerPocketed && (nonQueen > 0 || gotQueen)) state.currentCombo + 1 else 0,
                bannerMessage = if (strikerPocketed) "Striker Foul (-3s)" else if (deltaPts > 0) "+$deltaPts pts • +${timeBonus}s!" else "Keep potting fast!",
                bannerAccent = if (strikerPocketed) BannerTone.FOUL else if (deltaPts > 0) BannerTone.SUCCESS else BannerTone.NEUTRAL,
                visualEffects = emptyList(),
                strikerTrail = emptyList(),
            )
        }
    }

    private fun resolveSurvivalShot(m: MatchState, pocketedIds: List<Int>, strikerPocketed: Boolean) {
        val working = m.pieces.toMutableList()
        val pottedCount = pocketedIds.count { id -> working.firstOrNull { it.id == id }?.type != PieceType.STRIKER }
        val nextShots = (m.shotsRemaining - 1).coerceAtLeast(0)
        val nextStreak = if (!strikerPocketed && pottedCount > 0) m.survivalStreakCount + 1 else 0
        val pts = if (strikerPocketed) -10 else (20 * nextStreak.coerceAtLeast(1) * pottedCount)
        val nextScore = (m.scoreP1 + pts).coerceAtLeast(0)

        if (nextShots == 0) {
            val coinsEarned = 80 + nextScore * 2
            val diamondsEarned = (nextScore / 80).coerceIn(2, 20)
            val xpEarned = 50 + nextScore / 3
            val won = nextScore >= 80
            if (won) soundEngine.playVictory(career.value.soundEnabled, hapticsOn())
            else soundEngine.playFoul(career.value.soundEnabled, hapticsOn())

            _match.update {
                it.copy(
                    pieces = working,
                    shotsRemaining = 0,
                    scoreP1 = nextScore,
                    phase = MatchPhase.ROUND_OVER,
                    winner = if (won) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2,
                    coinsEarnedLastMatch = coinsEarned,
                    diamondsEarnedLastMatch = diamondsEarned,
                    xpEarnedLastMatch = xpEarned,
                    bannerMessage = "SURVIVAL COMPLETE! Final Score: $nextScore pts",
                    bannerAccent = if (won) BannerTone.GOLD else BannerTone.NEUTRAL,
                )
            }
            recordModeStatsAndRewards(m, won, coinsEarned, diamondsEarned, xpEarned, nextScore, m.totalPottedP1 + pottedCount, false)
            return
        }

        val boardCleared = working.none { it.type != PieceType.STRIKER && !it.isPocketed }
        val nextPieces = if (boardCleared) {
            CarromPhysicsEngine.createInitialRack(PlayerSide.PLAYER_1)
        } else {
            val sIdx = working.indexOfFirst { it.type == PieceType.STRIKER }
            val sx = CarromPhysicsEngine.findNearestValidStrikerX(working, 0.5f, PlayerSide.PLAYER_1)
            if (sIdx >= 0) working[sIdx] = working[sIdx].copy(x = sx, y = CarromPhysicsEngine.BASELINE_Y_P1, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f)
            working
        }
        val nextStrikerX = nextPieces.firstOrNull { it.type == PieceType.STRIKER }?.x ?: 0.5f
        _match.update {
            it.copy(
                pieces = nextPieces,
                phase = MatchPhase.POSITIONING,
                strikerX = nextStrikerX,
                isStrikerPositionValid = true,
                shotsRemaining = nextShots,
                survivalStreakCount = nextStreak,
                scoreP1 = nextScore,
                currentCombo = nextStreak,
                totalPottedP1 = it.totalPottedP1 + pottedCount,
                bannerMessage = "Score: $nextScore • $nextShots shots left • Streak x$nextStreak",
                bannerAccent = if (pottedCount > 0) BannerTone.SUCCESS else BannerTone.NEUTRAL,
            )
        }
    }

    private fun resolveTrickShotTurn(m: MatchState, pocketedIds: List<Int>, strikerPocketed: Boolean) {
        val challenge = CarromCatalog.challengeById(m.activeChallengeId ?: CarromCatalog.trickShotChallenges.first().id)
        val working = m.pieces.toMutableList()
        val nextShots = (m.shotsRemaining - 1).coerceAtLeast(0)
        val targetsLeft = working.count { (it.type == PieceType.WHITE || it.type == PieceType.QUEEN) && !it.isPocketed }
        val pottedCount = pocketedIds.count { id -> working.firstOrNull { it.id == id }?.type != PieceType.STRIKER }

        if (targetsLeft == 0 && !strikerPocketed) {
            val coinsEarned = challenge.rewardCoins
            val diamondsEarned = challenge.rewardDiamonds
            val xpEarned = 120 + challenge.levelNumber * 20
            soundEngine.playVictory(career.value.soundEnabled, hapticsOn())
            _match.update {
                it.copy(
                    pieces = working,
                    shotsRemaining = nextShots,
                    phase = MatchPhase.ROUND_OVER,
                    winner = PlayerSide.PLAYER_1,
                    coinsEarnedLastMatch = coinsEarned,
                    diamondsEarnedLastMatch = diamondsEarned,
                    xpEarnedLastMatch = xpEarned,
                    totalPottedP1 = it.totalPottedP1 + pottedCount,
                    bannerMessage = "LEVEL ${challenge.levelNumber} CLEARED! +$coinsEarned Coins & +$diamondsEarned💎",
                    bannerAccent = BannerTone.GOLD,
                )
            }
            viewModelScope.launch {
                repository.updateProfile { cur -> cur.copy(completedChallenges = cur.completedChallenges + challenge.id) }
            }
            recordModeStatsAndRewards(m, true, coinsEarned, diamondsEarned, xpEarned, 100, m.totalPottedP1 + pottedCount, false)
            return
        }

        if (strikerPocketed || nextShots == 0) {
            soundEngine.playFoul(career.value.soundEnabled, hapticsOn())
            _match.update {
                it.copy(
                    pieces = working,
                    shotsRemaining = nextShots,
                    phase = MatchPhase.ROUND_OVER,
                    winner = PlayerSide.PLAYER_2,
                    coinsEarnedLastMatch = 25,
                    xpEarnedLastMatch = 15,
                    bannerMessage = if (strikerPocketed) "Striker Foul! Tap Retry" else "Out of Shots ($targetsLeft left)",
                    bannerAccent = BannerTone.FOUL,
                )
            }
            return
        }

        val sIdx = working.indexOfFirst { it.type == PieceType.STRIKER }
        val sx = CarromPhysicsEngine.findNearestValidStrikerX(working, 0.5f, PlayerSide.PLAYER_1)
        if (sIdx >= 0) working[sIdx] = working[sIdx].copy(x = sx, y = CarromPhysicsEngine.BASELINE_Y_P1, vx = 0f, vy = 0f, isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f)
        _match.update {
            it.copy(
                pieces = working,
                phase = MatchPhase.POSITIONING,
                strikerX = sx,
                isStrikerPositionValid = true,
                shotsRemaining = nextShots,
                totalPottedP1 = it.totalPottedP1 + pottedCount,
                bannerMessage = "$targetsLeft target(s) left • $nextShots shot(s) left",
                bannerAccent = if (pottedCount > 0) BannerTone.SUCCESS else BannerTone.NEUTRAL,
            )
        }
    }

    // =========================================================================
    // 6-Tier Intelligent AI Turn Execution (Supports Both 1P vs AI & AI vs AI)
    // =========================================================================

    private fun scheduleAiTurn() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            delay(440L)
            while (_match.value.isPaused && _match.value.isActive) {
                delay(180L)
            }
            val m = _match.value
            if (!m.isActive || m.phase != MatchPhase.AI_THINKING) return@launch

            val shooter = m.activeTurn
            val activeDiff = if (m.isAiVsAi) {
                if (shooter == PlayerSide.PLAYER_1) aiVsAiDiffP1 else aiVsAiDiffP2
            } else m.aiDifficulty

            val plan = CarromAiEngine.chooseShot(
                pieces = m.pieces,
                difficulty = activeDiff,
                queenState = m.queenState,
                allowAnyColor = m.ruleSet == CarromRuleSet.FREESTYLE || m.mode == GameMode.POINT_MODE,
                shooter = shooter,
            )

            val startX = m.strikerX
            val baseY = CarromPhysicsEngine.baselineYFor(shooter)
            val slideSteps = 10
            for (s in 1..slideSteps) {
                val t = s / slideSteps.toFloat()
                val curX = startX + (plan.strikerX - startX) * t
                _match.update { state ->
                    state.copy(
                        strikerX = curX,
                        pieces = state.pieces.map { p ->
                            if (p.type == PieceType.STRIKER) p.copy(x = curX, y = baseY) else p
                        },
                    )
                }
                delay(18L)
            }

            val preview = CarromPhysicsEngine.computeAimTrajectory(
                pieces = _match.value.pieces,
                strikerX = plan.strikerX,
                strikerY = baseY,
                dirX = plan.dirX,
                dirY = plan.dirY,
                powerRatio = plan.powerRatio,
                maxAimLength = 0.50f,
            )
            _match.update { it.copy(aimTrajectory = preview) }
            delay(280L)

            if (!_match.value.isActive || _match.value.isPaused) return@launch
            val aiSpeedMult = when (activeDiff) {
                AiDifficulty.BEGINNER -> 0.90f
                AiDifficulty.EASY -> 0.95f
                AiDifficulty.MEDIUM -> 1.00f
                AiDifficulty.HARD -> 1.05f
                AiDifficulty.EXPERT -> 1.10f
                AiDifficulty.MASTER -> 1.15f
            }
            fireShot(plan.dirX, plan.dirY, plan.powerRatio, aiSpeedMult, 0.94f)
        }
    }

    // =========================================================================
    // Match Completion, Rewards & Mode/AI Statistics
    // =========================================================================

    private fun handleMatchCompleted(
        resolvedPieces: List<CarromPiece>,
        winner: PlayerSide,
        queenState: QueenState,
        queenCoveredByP1: Boolean,
        p1ExtraPotted: Int,
        p2ExtraPotted: Int,
        finalScoreP1: Int,
        finalScoreP2: Int,
    ) {
        val m = _match.value
        val p1Won = winner == PlayerSide.PLAYER_1
        val totalP1Potted = m.totalPottedP1 + p1ExtraPotted
        val totalP2Potted = m.totalPottedP2 + p2ExtraPotted

        var coinsEarned = 0
        var diamondsEarned = 0
        var xpEarned = 0
        var wonCupTitle: String? = null

        when (m.mode) {
            GameMode.VS_AI, GameMode.CLASSIC, GameMode.FREESTYLE, GameMode.DISC_POOL, GameMode.POINT_MODE, GameMode.CUSTOM_MATCH -> {
                if (m.isAiVsAi) {
                    coinsEarned = 50; diamondsEarned = 1; xpEarned = 25
                } else if (p1Won) {
                    coinsEarned = m.aiDifficulty.winReward + if (queenCoveredByP1) 120 else 0
                    diamondsEarned = m.aiDifficulty.diamondReward + if (queenCoveredByP1) 3 else 0
                    xpEarned = 85 + (m.aiDifficulty.ordinal * 35) + if (queenCoveredByP1) 30 else 0
                } else {
                    coinsEarned = 30; diamondsEarned = 1; xpEarned = 25
                }
            }
            GameMode.CAREER -> {
                val stage = CarromCatalog.careerStages.getOrNull(m.careerStageIndex)
                if (p1Won && stage != null) {
                    coinsEarned = stage.rewardCoins
                    diamondsEarned = stage.rewardDiamonds
                    xpEarned = 140 + stage.stageNumber * 25
                } else {
                    coinsEarned = 40; diamondsEarned = 1; xpEarned = 30
                }
            }
            GameMode.PASS_AND_PLAY, GameMode.THREE_PLAYER, GameMode.FOUR_PLAYER_2V2 -> {
                coinsEarned = 100; diamondsEarned = 3; xpEarned = 60
            }
            GameMode.TOURNAMENT -> {
                val cup = m.activeTournamentId?.let { CarromCatalog.tournamentById(it) }
                if (p1Won && cup != null) {
                    val isFinal = m.activeTournamentRound >= cup.rounds.lastIndex
                    if (isFinal) {
                        coinsEarned = cup.prizeCoins + if (queenCoveredByP1) 200 else 0
                        diamondsEarned = cup.prizeDiamonds
                        xpEarned = 280
                        wonCupTitle = cup.trophyTitle
                    } else {
                        coinsEarned = 180 + if (queenCoveredByP1) 80 else 0
                        diamondsEarned = 8
                        xpEarned = 120
                    }
                } else {
                    coinsEarned = 45; diamondsEarned = 1; xpEarned = 30
                }
            }
            else -> {
                coinsEarned = 60; diamondsEarned = 2; xpEarned = 40
            }
        }

        val prof = career.value
        if (p1Won || isLocalMultiplayer(m) || m.isAiVsAi) {
            soundEngine.playVictory(prof.soundEnabled, hapticsOn())
        } else {
            soundEngine.playFoul(prof.soundEnabled, hapticsOn())
        }

        val winLabel = m.winnerSeatLabel ?: if (p1Won) m.player1Name else m.player2Name
        _match.update { state ->
            state.copy(
                pieces = resolvedPieces,
                phase = MatchPhase.ROUND_OVER,
                queenState = queenState,
                winner = winner,
                scoreP1 = finalScoreP1,
                scoreP2 = finalScoreP2,
                visualEffects = emptyList(),
                strikerTrail = emptyList(),
                totalPottedP1 = totalP1Potted,
                totalPottedP2 = totalP2Potted,
                coinsEarnedLastMatch = coinsEarned,
                diamondsEarnedLastMatch = diamondsEarned,
                xpEarnedLastMatch = xpEarned,
                tournamentWonCupName = wonCupTitle,
                bannerMessage = "$winLabel Wins!",
                bannerAccent = if (p1Won) BannerTone.GOLD else BannerTone.FOUL,
            )
        }

        val scoreForRecord = if (finalScoreP1 > 0) finalScoreP1 else (totalP1Potted * 10 + if (queenCoveredByP1) 50 else 0)
        recordModeStatsAndRewards(
            m = m,
            p1Won = p1Won,
            coinsEarned = coinsEarned,
            diamondsEarned = diamondsEarned,
            xpEarned = xpEarned,
            scoreP1 = scoreForRecord,
            pottedP1 = totalP1Potted,
            queenCoveredByP1 = queenCoveredByP1,
        )
    }

    private fun recordModeStatsAndRewards(
        m: MatchState,
        p1Won: Boolean,
        coinsEarned: Int,
        diamondsEarned: Int,
        xpEarned: Int,
        scoreP1: Int,
        pottedP1: Int,
        queenCoveredByP1: Boolean,
    ) {
        val today = System.currentTimeMillis() / 86_400_000L
        val scoreSummary = if (m.ruleSet == CarromRuleSet.FREESTYLE || m.mode == GameMode.TIME_ATTACK || m.mode == GameMode.SURVIVAL) {
            "$scoreP1 pts"
        } else {
            "${m.whitePocketed} - ${m.blackPocketed} coins"
        }
        val historyEntry = MatchHistoryEntry(
            modeLabel = m.mode.displayName,
            opponentLabel = m.player2Name,
            won = p1Won,
            scoreSummary = scoreSummary,
            coinsEarned = coinsEarned,
            timestampMs = System.currentTimeMillis(),
        )

        viewModelScope.launch {
            repository.updateProfile { current ->
                val newStreak = when {
                    isLocalMultiplayer(m) || m.isAiVsAi -> current.currentWinStreak
                    p1Won -> current.currentWinStreak + 1
                    else -> 0
                }
                val updatedTourneyProgress = current.tournamentProgress.toMutableMap()
                val updatedTrophies = current.wonTrophies.toMutableSet()
                if (m.mode == GameMode.TOURNAMENT && m.activeTournamentId != null) {
                    val cup = CarromCatalog.tournamentById(m.activeTournamentId)
                    if (p1Won) {
                        if (m.activeTournamentRound >= cup.rounds.lastIndex) {
                            updatedTourneyProgress.remove(cup.id)
                            updatedTrophies += cup.id
                        } else {
                            updatedTourneyProgress[cup.id] = m.activeTournamentRound + 1
                        }
                    } else {
                        updatedTourneyProgress.remove(cup.id)
                    }
                }

                val nextCareerStage = if (m.mode == GameMode.CAREER && p1Won && m.careerStageIndex >= current.careerStageIndex) {
                    (m.careerStageIndex + 1).coerceAtMost(CarromCatalog.careerStages.size)
                } else current.careerStageIndex

                val modeKey = m.mode.name
                val updatedModeMatches = current.modeMatchesMap + (modeKey to ((current.modeMatchesMap[modeKey] ?: 0) + 1))
                val updatedModeWins = if (p1Won) current.modeWinsMap + (modeKey to ((current.modeWinsMap[modeKey] ?: 0) + 1)) else current.modeWinsMap
                val updatedAiWins = if (p1Won && isVsAiOpponent(m)) {
                    val dk = m.aiDifficulty.id
                    current.aiWinsMap + (dk to ((current.aiWinsMap[dk] ?: 0) + 1))
                } else current.aiWinsMap

                var hist = appendTransaction(current, CurrencyType.COINS, coinsEarned, "${m.mode.displayName} Reward")
                if (diamondsEarned > 0) {
                    val tmp = current.copy(currencyHistory = hist)
                    hist = appendTransaction(tmp, CurrencyType.DIAMONDS, diamondsEarned, "${m.mode.displayName} Reward")
                }

                current.copy(
                    coins = current.coins + coinsEarned,
                    diamonds = current.diamonds + diamondsEarned,
                    xp = current.xp + xpEarned,
                    matchesPlayed = current.matchesPlayed + 1,
                    matchesWon = current.matchesWon + if (p1Won) 1 else 0,
                    matchesLost = current.matchesLost + if (!p1Won) 1 else 0,
                    highestScore = maxOf(current.highestScore, scoreP1),
                    totalScoreSum = current.totalScoreSum + scoreP1,
                    currentWinStreak = newStreak,
                    bestWinStreak = maxOf(current.bestWinStreak, newStreak),
                    totalPucksPotted = current.totalPucksPotted + pottedP1,
                    queensCovered = current.queensCovered + if (queenCoveredByP1) 1 else 0,
                    bestTimeAttackScore = if (m.mode == GameMode.TIME_ATTACK) maxOf(current.bestTimeAttackScore, scoreP1) else current.bestTimeAttackScore,
                    bestSurvivalStreak = if (m.mode == GameMode.SURVIVAL) maxOf(current.bestSurvivalStreak, m.survivalStreakCount) else current.bestSurvivalStreak,
                    careerStageIndex = nextCareerStage,
                    modeMatchesMap = updatedModeMatches,
                    modeWinsMap = updatedModeWins,
                    aiWinsMap = updatedAiWins,
                    tournamentProgress = updatedTourneyProgress,
                    wonTrophies = updatedTrophies,
                    missionEpochDay = today,
                    dailyMatchesPlayed = current.dailyMatchesPlayed + 1,
                    dailyMatchesWon = current.dailyMatchesWon + if (p1Won) 1 else 0,
                    recentMatches = (listOf(historyEntry) + current.recentMatches).take(20),
                    currencyHistory = hist,
                    savedMatchJson = "",
                )
            }
        }
    }

    // =========================================================================
    // Dual Currency Shop (Coins & Diamonds), Daily Login Bonus & 125+ Codes
    // =========================================================================

    fun purchaseShopBundle(bundleId: String): Boolean {
        val bundle = CarromCatalog.shopBundles.firstOrNull { it.id == bundleId } ?: return false
        val cur = career.value
        val canPay = when (bundle.currencyCost) {
            CurrencyType.COINS -> cur.canAfford(bundle.price)
            CurrencyType.DIAMONDS -> cur.canAffordDiamonds(bundle.price)
        }
        if (!canPay) {
            val needLabel = if (bundle.currencyCost == CurrencyType.COINS) "Coins" else "Diamonds"
            notify("Insufficient $needLabel", "Need ${bundle.price} $needLabel for ${bundle.title}!", BannerTone.FOUL)
            return false
        }
        soundEngine.playUpgradeOrJackpot(cur.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { prof ->
                val newCoins = when {
                    bundle.currencyCost == CurrencyType.COINS && !prof.unlimitedCoins -> (prof.coins - bundle.price).coerceAtLeast(0)
                    bundle.rewardCurrency == CurrencyType.COINS -> prof.coins + bundle.rewardAmount
                    else -> prof.coins
                }
                val newDiamonds = when {
                    bundle.currencyCost == CurrencyType.DIAMONDS && !prof.unlimitedCoins -> (prof.diamonds - bundle.price).coerceAtLeast(0)
                    bundle.rewardCurrency == CurrencyType.DIAMONDS -> prof.diamonds + bundle.rewardAmount
                    else -> prof.diamonds
                }
                var h = appendTransaction(prof, bundle.currencyCost, -bundle.price, "Shop: ${bundle.title}")
                h = appendTransaction(prof.copy(currencyHistory = h), bundle.rewardCurrency, bundle.rewardAmount, "Shop: ${bundle.title}")
                prof.copy(
                    coins = newCoins,
                    diamonds = newDiamonds,
                    xp = prof.xp + bundle.bonusXp,
                    currencyHistory = h,
                )
            }
        }
        notify("Purchase Complete!", "${bundle.title} added to your offline wallet!", BannerTone.GOLD)
        return true
    }

    fun redeemCode(rawCode: String): Boolean {
        val spec = CarromRedeemCatalog.find(rawCode)
        if (spec == null) {
            soundEngine.playFoul(career.value.soundEnabled, hapticsOn())
            notify("Invalid Code", "Code not found! Browse all 125+ offline codes.", BannerTone.FOUL)
            return false
        }
        val current = career.value
        val alreadyClaimed = spec.code in current.redeemedCodes
        if (alreadyClaimed && !(spec.grantsUnlimitedCoins && !current.unlimitedCoins)) {
            notify("Already Claimed", "${spec.code} was already redeemed.", BannerTone.NEUTRAL)
            return false
        }
        val bonusDiamonds = if (spec.grantsUnlimitedCoins) 250 else if (spec.unlockAllVault) 500 else 15
        soundEngine.playVictory(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { prof ->
                var boards = prof.ownedBoards
                var strikers = prof.ownedStrikers
                var pucks = prof.ownedPuckSets
                var trails = prof.ownedTrails
                var backgrounds = prof.ownedBackgrounds

                if (spec.unlockAllVault) {
                    boards = CarromCatalog.boards.map { it.id }.toSet()
                    strikers = CarromCatalog.strikers.map { it.id }.toSet()
                    pucks = CarromCatalog.puckSets.map { it.id }.toSet()
                    trails = CarromCatalog.trailEffects.map { it.id }.toSet()
                    backgrounds = CarromCatalog.backgrounds.map { it.id }.toSet()
                } else {
                    spec.unlockBoardId?.let { boards = boards + it }
                    spec.unlockStrikerId?.let { strikers = strikers + it }
                    spec.unlockPuckSetId?.let { pucks = pucks + it }
                    spec.unlockTrailId?.let { trails = trails + it }
                }
                val hist = appendTransaction(prof, CurrencyType.COINS, spec.coinsReward, "Redeem ${spec.code}")
                prof.copy(
                    coins = (prof.coins + spec.coinsReward).coerceAtMost(99_999_999),
                    diamonds = (prof.diamonds + bonusDiamonds).coerceAtMost(999_999),
                    xp = prof.xp + spec.xpReward,
                    unlimitedCoins = prof.unlimitedCoins || spec.grantsUnlimitedCoins,
                    ownedBoards = boards,
                    ownedStrikers = strikers,
                    ownedPuckSets = pucks,
                    ownedTrails = trails,
                    ownedBackgrounds = backgrounds,
                    equippedBoardId = spec.unlockBoardId ?: prof.equippedBoardId,
                    equippedStrikerId = spec.unlockStrikerId ?: prof.equippedStrikerId,
                    equippedPuckSetId = spec.unlockPuckSetId ?: prof.equippedPuckSetId,
                    equippedTrailId = spec.unlockTrailId ?: prof.equippedTrailId,
                    redeemedCodes = prof.redeemedCodes + spec.code,
                    currencyHistory = hist,
                )
            }
        }
        notify(
            if (spec.grantsUnlimitedCoins) "UNLIMITED COINS (∞) + ${bonusDiamonds}💎!" else "Code Redeemed!",
            "${spec.title} • ${spec.description}",
            BannerTone.GOLD,
        )
        return true
    }

    fun canClaimDailyBonus(): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        return career.value.lastDailyBonusEpochDay < today
    }

    fun claimDailyBonus() {
        val today = System.currentTimeMillis() / 86_400_000L
        val cur = career.value
        if (cur.lastDailyBonusEpochDay >= today) {
            notify("Daily Login Bonus", "Already claimed today! Come back tomorrow.", BannerTone.NEUTRAL)
            return
        }
        val nextStreak = if (cur.lastDailyBonusEpochDay == today - 1) (cur.dailyLoginStreak % 7) + 1 else 1
        val coinBonus = 500 + nextStreak * 150
        val diamondBonus = 5 + nextStreak * 3
        soundEngine.playVictory(cur.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                var h = appendTransaction(it, CurrencyType.COINS, coinBonus, "Day $nextStreak Login Bonus")
                h = appendTransaction(it.copy(currencyHistory = h), CurrencyType.DIAMONDS, diamondBonus, "Day $nextStreak Login Bonus")
                it.copy(
                    coins = it.coins + coinBonus,
                    diamonds = it.diamonds + diamondBonus,
                    lastDailyBonusEpochDay = today,
                    dailyLoginStreak = nextStreak,
                    currencyHistory = h,
                )
            }
        }
        notify("Day $nextStreak Daily Bonus!", "+$coinBonus Coins & +$diamondBonus 💎 added!", BannerTone.SUCCESS)
    }

    // =========================================================================
    // Carrom Customization Vault (32 Boards, 52 Strikers, 204 Coins, 12 Trails, 22 Backgrounds, Custom Colors)
    // =========================================================================

    fun buyOrEquipBoard(boardId: String) {
        val item = CarromCatalog.boardById(boardId)
        val current = career.value
        if (boardId in current.ownedBoards) {
            soundEngine.playUiTick(hapticsOn())
            viewModelScope.launch { repository.updateProfile { it.copy(equippedBoardId = boardId, customBoardEnabled = false) } }
            notify("Board Equipped", "${item.name} is now live!", BannerTone.SUCCESS)
            return
        }
        val useDiamonds = item.diamondPrice > 0
        if (useDiamonds) {
            if (!current.canAffordDiamonds(item.diamondPrice)) {
                notify("Locked Diamond Board", "Need ${item.diamondPrice} 💎 for ${item.name}!", BannerTone.FOUL)
                return
            }
        } else if (!current.canAfford(item.price)) {
            notify("Locked Board", "Need ${item.price - current.coins} more coins for ${item.name}!", BannerTone.FOUL)
            return
        }
        soundEngine.playVictory(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                val txCur = if (useDiamonds) CurrencyType.DIAMONDS else CurrencyType.COINS
                val cost = if (useDiamonds) item.diamondPrice else item.price
                it.copy(
                    coins = if (!useDiamonds && !it.unlimitedCoins) (it.coins - item.price).coerceAtLeast(0) else it.coins,
                    diamonds = if (useDiamonds && !it.unlimitedCoins) (it.diamonds - item.diamondPrice).coerceAtLeast(0) else it.diamonds,
                    ownedBoards = it.ownedBoards + boardId,
                    equippedBoardId = boardId,
                    customBoardEnabled = false,
                    currencyHistory = appendTransaction(it, txCur, -cost, "Unlocked ${item.name}"),
                )
            }
        }
        notify("Board Unlocked!", "${item.name} unlocked & equipped!", BannerTone.GOLD)
    }

    fun buyOrEquipStriker(strikerId: String) {
        val item = CarromCatalog.strikerById(strikerId)
        val current = career.value
        if (strikerId in current.ownedStrikers) {
            soundEngine.playUiTick(hapticsOn())
            viewModelScope.launch { repository.updateProfile { it.copy(equippedStrikerId = strikerId) } }
            notify("Striker Equipped", "${item.name} ready on the baseline!", BannerTone.SUCCESS)
            return
        }
        val useDiamonds = item.diamondPrice > 0
        if (useDiamonds) {
            if (!current.canAffordDiamonds(item.diamondPrice)) {
                notify("Locked Diamond Striker", "Need ${item.diamondPrice} 💎 for ${item.name}!", BannerTone.FOUL)
                return
            }
        } else if (!current.canAfford(item.price)) {
            notify("Locked Striker", "Need ${item.price - current.coins} more coins for ${item.name}!", BannerTone.FOUL)
            return
        }
        soundEngine.playVictory(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                val txCur = if (useDiamonds) CurrencyType.DIAMONDS else CurrencyType.COINS
                val cost = if (useDiamonds) item.diamondPrice else item.price
                it.copy(
                    coins = if (!useDiamonds && !it.unlimitedCoins) (it.coins - item.price).coerceAtLeast(0) else it.coins,
                    diamonds = if (useDiamonds && !it.unlimitedCoins) (it.diamonds - item.diamondPrice).coerceAtLeast(0) else it.diamonds,
                    ownedStrikers = it.ownedStrikers + strikerId,
                    equippedStrikerId = strikerId,
                    currencyHistory = appendTransaction(it, txCur, -cost, "Unlocked ${item.name}"),
                )
            }
        }
        notify("Striker Unlocked!", "${item.name} (${item.tier}) unlocked & equipped!", BannerTone.GOLD)
    }

    fun buyOrEquipPuckSet(puckSetId: String) {
        val item = CarromCatalog.puckSetById(puckSetId)
        val current = career.value
        if (puckSetId in current.ownedPuckSets) {
            soundEngine.playUiTick(hapticsOn())
            viewModelScope.launch { repository.updateProfile { it.copy(equippedPuckSetId = puckSetId) } }
            notify("Coin Skin Equipped", "${item.name} active!", BannerTone.SUCCESS)
            return
        }
        val useDiamonds = item.diamondPrice > 0
        if (useDiamonds) {
            if (!current.canAffordDiamonds(item.diamondPrice)) {
                notify("Diamond Collection", "Need ${item.diamondPrice} 💎 for ${item.name}!", BannerTone.FOUL)
                return
            }
        } else if (!current.canAfford(item.price)) {
            notify("Locked Coin Skin", "Need ${item.price - current.coins} more coins for ${item.name}!", BannerTone.FOUL)
            return
        }
        soundEngine.playVictory(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                val txCur = if (useDiamonds) CurrencyType.DIAMONDS else CurrencyType.COINS
                val cost = if (useDiamonds) item.diamondPrice else item.price
                it.copy(
                    coins = if (!useDiamonds && !it.unlimitedCoins) (it.coins - item.price).coerceAtLeast(0) else it.coins,
                    diamonds = if (useDiamonds && !it.unlimitedCoins) (it.diamonds - item.diamondPrice).coerceAtLeast(0) else it.diamonds,
                    ownedPuckSets = it.ownedPuckSets + puckSetId,
                    equippedPuckSetId = puckSetId,
                    currencyHistory = appendTransaction(it, txCur, -cost, "Unlocked ${item.name}"),
                )
            }
        }
        notify("Coin Skin Unlocked!", "${item.name} unlocked & equipped!", BannerTone.GOLD)
    }

    fun buyOrEquipTrail(trailId: String) {
        val item = CarromCatalog.trailById(trailId)
        val current = career.value
        if (trailId in current.ownedTrails) {
            soundEngine.playUiTick(hapticsOn())
            viewModelScope.launch { repository.updateProfile { it.copy(equippedTrailId = trailId) } }
            notify("Trail FX Equipped", "${item.name} active!", BannerTone.SUCCESS)
            return
        }
        if (!current.canAfford(item.price)) {
            notify("Locked Trail FX", "Need ${item.price - current.coins} more coins!", BannerTone.FOUL)
            return
        }
        soundEngine.playVictory(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                it.copy(
                    coins = if (it.unlimitedCoins) it.coins else (it.coins - item.price).coerceAtLeast(0),
                    ownedTrails = it.ownedTrails + trailId,
                    equippedTrailId = trailId,
                    currencyHistory = appendTransaction(it, CurrencyType.COINS, -item.price, "Unlocked ${item.name}"),
                )
            }
        }
        notify("Trail FX Unlocked!", "${item.name} unlocked & equipped!", BannerTone.GOLD)
    }

    fun buyOrEquipBackground(bgId: String) {
        val item = CarromCatalog.backgroundById(bgId)
        val current = career.value
        if (bgId in current.ownedBackgrounds) {
            soundEngine.playUiTick(hapticsOn())
            viewModelScope.launch { repository.updateProfile { it.copy(equippedBackgroundId = bgId) } }
            notify("Background Equipped", "${item.name} applied!", BannerTone.SUCCESS)
            return
        }
        val useDiamonds = item.diamondPrice > 0
        if (useDiamonds) {
            if (!current.canAffordDiamonds(item.diamondPrice)) {
                notify("Locked Background", "Need ${item.diamondPrice} 💎 for ${item.name}!", BannerTone.FOUL)
                return
            }
        } else if (!current.canAfford(item.price)) {
            notify("Locked Background", "Need ${item.price - current.coins} more coins!", BannerTone.FOUL)
            return
        }
        soundEngine.playVictory(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                val txCur = if (useDiamonds) CurrencyType.DIAMONDS else CurrencyType.COINS
                val cost = if (useDiamonds) item.diamondPrice else item.price
                it.copy(
                    coins = if (!useDiamonds && !it.unlimitedCoins) (it.coins - item.price).coerceAtLeast(0) else it.coins,
                    diamonds = if (useDiamonds && !it.unlimitedCoins) (it.diamonds - item.diamondPrice).coerceAtLeast(0) else it.diamonds,
                    ownedBackgrounds = it.ownedBackgrounds + bgId,
                    equippedBackgroundId = bgId,
                    currencyHistory = appendTransaction(it, txCur, -cost, "Unlocked ${item.name}"),
                )
            }
        }
        notify("Background Unlocked!", "${item.name} unlocked & equipped!", BannerTone.GOLD)
    }

    fun updateCustomBoardColors(enabled: Boolean, surfaceHex: Long, frameHex: Long, accentHex: Long) {
        soundEngine.playUiTick(hapticsOn())
        viewModelScope.launch {
            repository.updateProfile {
                it.copy(
                    customBoardEnabled = enabled,
                    customBoardSurfaceHex = surfaceHex,
                    customBoardFrameHex = frameHex,
                    customBoardAccentHex = accentHex,
                )
            }
        }
        notify("Custom Board Colors", if (enabled) "Custom board palette enabled!" else "Using equipped board theme", BannerTone.SUCCESS)
    }

    // =========================================================================
    // Striker Upgrades, Lucky Spin, Daily Missions & Achievements
    // =========================================================================

    fun upgradeStriker(strikerId: String): Boolean {
        val current = career.value
        val item = CarromCatalog.strikerById(strikerId)
        if (strikerId !in current.ownedStrikers) {
            notify("Unlock First", "Unlock ${item.name} before upgrading!", BannerTone.FOUL)
            return false
        }
        val level = current.strikerLevel(strikerId)
        if (level >= CarromProgressionCatalog.MAX_STRIKER_LEVEL) {
            notify("MAX LEVEL", "${item.name} is already maxed at Lv.${CarromProgressionCatalog.MAX_STRIKER_LEVEL}!", BannerTone.GOLD)
            return false
        }
        val cost = CarromProgressionCatalog.strikerUpgradeCost(level)
        if (!current.canAfford(cost)) {
            notify("Need Coins", "Need $cost coins to upgrade ${item.name}!", BannerTone.FOUL)
            return false
        }
        val nextLevel = level + 1
        soundEngine.playUpgradeOrJackpot(current.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { prof ->
                prof.copy(
                    coins = if (prof.unlimitedCoins) prof.coins else (prof.coins - cost).coerceAtLeast(0),
                    strikerLevels = prof.strikerLevels + (strikerId to nextLevel),
                    xp = prof.xp + 75,
                    currencyHistory = appendTransaction(prof, CurrencyType.COINS, -cost, "Upgrade ${item.name} Lv.$nextLevel"),
                )
            }
        }
        notify("STRIKER UPGRADED!", "${item.name} reached Level $nextLevel!", BannerTone.GOLD)
        return true
    }

    fun remainingFreeSpinsToday(): Int {
        val prof = career.value
        val today = System.currentTimeMillis() / 86_400_000L
        val used = if (prof.spinEpochDay == today) prof.spinsUsedToday else 0
        return (CarromProgressionCatalog.FREE_SPINS_PER_DAY - used).coerceAtLeast(0)
    }

    fun playSpinWheelTick() {
        soundEngine.playSpinTick(career.value.soundEnabled, hapticsOn())
    }

    fun reserveSpinAndPickSlice(): Pair<Int, SpinSlice>? {
        val prof = career.value
        val freeLeft = remainingFreeSpinsToday()
        val needsPay = freeLeft <= 0 && !prof.unlimitedCoins
        if (needsPay && !prof.canAfford(CarromProgressionCatalog.EXTRA_SPIN_COST)) {
            notify("No Spins Left", "Need ${CarromProgressionCatalog.EXTRA_SPIN_COST} coins for an extra spin!", BannerTone.FOUL)
            return null
        }
        val slices = CarromProgressionCatalog.spinSlices
        val weights = listOf(18, 17, 14, 15, 13, 10, 8, 5)
        var roll = Random.nextInt(weights.sum())
        var pickedIdx = 0
        for (i in weights.indices) {
            roll -= weights[i]
            if (roll < 0) { pickedIdx = i; break }
        }
        return pickedIdx to slices[pickedIdx]
    }

    fun finalizeSpinReward(slice: SpinSlice) {
        val prof = career.value
        val today = System.currentTimeMillis() / 86_400_000L
        val freeLeft = remainingFreeSpinsToday()
        val spinCost = if (freeLeft > 0 || prof.unlimitedCoins) 0 else CarromProgressionCatalog.EXTRA_SPIN_COST
        soundEngine.playUpgradeOrJackpot(prof.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { cur ->
                val usedToday = if (cur.spinEpochDay == today) cur.spinsUsedToday else 0
                var h = appendTransaction(cur, CurrencyType.COINS, slice.coins - spinCost, "Lucky Spin")
                if (slice.diamonds > 0) {
                    h = appendTransaction(cur.copy(currencyHistory = h), CurrencyType.DIAMONDS, slice.diamonds, "Lucky Spin")
                }
                cur.copy(
                    coins = (cur.coins - spinCost + slice.coins).coerceAtLeast(0),
                    diamonds = cur.diamonds + slice.diamonds,
                    xp = cur.xp + slice.xp,
                    spinEpochDay = today,
                    spinsUsedToday = usedToday + 1,
                    totalSpins = cur.totalSpins + 1,
                    currencyHistory = h,
                )
            }
        }
        val msg = buildList {
            if (slice.coins > 0) add("+${slice.coins} Coins")
            if (slice.diamonds > 0) add("+${slice.diamonds} 💎")
            if (slice.xp > 0) add("+${slice.xp} XP")
        }.joinToString(" • ")
        notify(if (slice.isJackpot) "MEGA JACKPOT!" else "Lucky Spin Won!", msg, BannerTone.GOLD)
    }

    fun claimDailyMission(missionId: String) {
        val spec = CarromProgressionCatalog.dailyMissions.firstOrNull { it.id == missionId } ?: return
        val prof = career.value
        if (spec.progressSelector(prof) < spec.target || missionId in prof.claimedDailyMissions) return
        val today = System.currentTimeMillis() / 86_400_000L
        soundEngine.playUpgradeOrJackpot(prof.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { cur ->
                var h = appendTransaction(cur, CurrencyType.COINS, spec.rewardCoins, "Mission: ${spec.title}")
                h = appendTransaction(cur.copy(currencyHistory = h), CurrencyType.DIAMONDS, spec.rewardDiamonds, "Mission: ${spec.title}")
                cur.copy(
                    coins = cur.coins + spec.rewardCoins,
                    diamonds = cur.diamonds + spec.rewardDiamonds,
                    xp = cur.xp + spec.rewardXp,
                    missionEpochDay = today,
                    claimedDailyMissions = cur.claimedDailyMissions + missionId,
                    currencyHistory = h,
                )
            }
        }
        notify("Mission Complete!", "${spec.title}: +${spec.rewardCoins} Coins & +${spec.rewardDiamonds}💎!", BannerTone.SUCCESS)
    }

    fun claimAchievement(achievementId: String) {
        val spec = CarromProgressionCatalog.achievements.firstOrNull { it.id == achievementId } ?: return
        val prof = career.value
        if (spec.progressSelector(prof) < spec.target || achievementId in prof.claimedAchievements) return
        soundEngine.playUpgradeOrJackpot(prof.soundEnabled, hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { cur ->
                var h = appendTransaction(cur, CurrencyType.COINS, spec.rewardCoins, "Achievement: ${spec.title}")
                h = appendTransaction(cur.copy(currencyHistory = h), CurrencyType.DIAMONDS, spec.rewardDiamonds, "Achievement: ${spec.title}")
                cur.copy(
                    coins = cur.coins + spec.rewardCoins,
                    diamonds = cur.diamonds + spec.rewardDiamonds,
                    xp = cur.xp + spec.rewardXp,
                    claimedAchievements = cur.claimedAchievements + achievementId,
                    currencyHistory = h,
                )
            }
        }
        notify("Achievement Unlocked!", "${spec.title}: +${spec.rewardCoins} Coins & +${spec.rewardDiamonds}💎!", BannerTone.GOLD)
    }

    // =========================================================================
    // Profile, Gallery Avatar Upload & Comprehensive Settings
    // =========================================================================

    fun setPlayerName(name: String) {
        val clean = name.trim().take(18).ifBlank { "Player" }
        viewModelScope.launch { repository.updateProfile { it.copy(playerName = clean) } }
        notify("Profile Updated", "Welcome, $clean!", BannerTone.SUCCESS)
    }

    fun setAvatarPreset(avatarId: String) {
        soundEngine.playUiTick(hapticsOn())
        viewModelScope.launch { repository.updateProfile { it.copy(avatarId = avatarId, customAvatarPath = null) } }
        notify("Avatar Updated", "Player avatar updated!", BannerTone.SUCCESS)
    }

    fun saveGalleryAvatar(uri: Uri) {
        viewModelScope.launch {
            val savedPath = repository.saveAvatarFromUri(uri)
            if (savedPath != null) {
                repository.updateProfile { it.copy(customAvatarPath = savedPath) }
                notify("Avatar Uploaded!", "Your gallery photo is now your offline avatar!", BannerTone.SUCCESS)
            } else {
                notify("Upload Failed", "Could not read selected image.", BannerTone.FOUL)
            }
        }
    }

    fun clearCustomAvatar() {
        viewModelScope.launch { repository.updateProfile { it.copy(customAvatarPath = null) } }
        notify("Avatar Reset", "Switched back to preset avatar.", BannerTone.NEUTRAL)
    }

    fun setAppTheme(themeId: String) {
        val palette = CarromThemeCatalog.byId(themeId)
        soundEngine.playUiTick(hapticsOn())
        viewModelScope.launch { repository.updateProfile { it.copy(appThemeId = palette.id) } }
        notify("Theme Applied", "${palette.name} • ${palette.subtitle}", BannerTone.NEUTRAL)
    }

    fun cycleAppTheme() {
        val themes = CarromThemeCatalog.allThemes
        val curIdx = themes.indexOfFirst { it.id == career.value.appThemeId }.coerceAtLeast(0)
        setAppTheme(themes[(curIdx + 1) % themes.size].id)
    }

    // General Settings
    fun setLanguageCode(code: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(languageCode = code) } }
    }
    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(themeMode = mode) } }
    }
    fun setOrientationMode(mode: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(orientationMode = mode) } }
    }

    // Audio Settings
    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(soundEnabled = enabled) } }
    }
    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(musicEnabled = enabled) } }
    }
    fun setSoundVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        soundEngine.masterVolume = v * career.value.sfxVolume
        viewModelScope.launch { repository.updateProfile { it.copy(soundVolume = v) } }
    }
    fun setMusicVolume(volume: Float) {
        viewModelScope.launch { repository.updateProfile { it.copy(musicVolume = volume.coerceIn(0f, 1f)) } }
    }
    fun setSfxVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        soundEngine.masterVolume = career.value.soundVolume * v
        viewModelScope.launch { repository.updateProfile { it.copy(sfxVolume = v) } }
    }
    fun playSoundTest() {
        val prof = career.value
        soundEngine.playPowerBreak(prof.soundEnabled, hapticsOn(), (prof.soundVolume * prof.sfxVolume).coerceIn(0f, 1f))
    }

    // Gameplay Settings
    fun setAimGuideEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(aimGuideEnabled = enabled) } }
    }
    fun setTrajectoryPredictionEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(trajectoryPredictionEnabled = enabled) } }
    }
    fun setShotTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(shotTimerEnabled = enabled) } }
    }
    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(vibrationEnabled = enabled) } }
    }
    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(hapticsEnabled = enabled) } }
    }
    fun setAutoReplayEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(autoReplayEnabled = enabled) } }
    }

    // Graphics Settings
    fun setGraphicsQuality(quality: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(graphicsQuality = quality) } }
    }
    fun setTargetFps(fps: Int) {
        viewModelScope.launch { repository.updateProfile { it.copy(targetFps = fps) } }
    }
    fun setShadowQuality(quality: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(shadowQuality = quality) } }
    }
    fun setAnimationQuality(quality: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(animationQuality = quality) } }
    }
    fun setParticleEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(particleEffectsEnabled = enabled) } }
    }

    // Controls Settings
    fun setLeftHandedMode(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(leftHandedMode = enabled) } }
    }
    fun setStrikerSensitivity(v: Float) {
        viewModelScope.launch { repository.updateProfile { it.copy(strikerSensitivity = v.coerceIn(0.6f, 1.6f)) } }
    }
    fun setAimSensitivity(v: Float) {
        viewModelScope.launch { repository.updateProfile { it.copy(aimSensitivity = v.coerceIn(0.6f, 1.6f)) } }
    }
    fun setPowerSensitivity(v: Float) {
        viewModelScope.launch { repository.updateProfile { it.copy(powerSensitivity = v.coerceIn(0.6f, 1.6f)) } }
    }
    fun setTouchControlStyle(style: String) {
        viewModelScope.launch { repository.updateProfile { it.copy(touchControlStyle = style) } }
    }

    // Performance Settings
    fun setBatterySaverEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(batterySaverEnabled = enabled) } }
    }
    fun setLowRamModeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(lowRamModeEnabled = enabled) } }
    }
    fun setAutoSaveEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateProfile { it.copy(autoSaveEnabled = enabled) } }
    }

    // Data Backup, Restore & Resets
    fun exportBackupJson(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val raw = repository.exportBackupJson()
            onResult(raw)
        }
    }

    fun importBackupJson(raw: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(raw)
            if (ok) notify("Backup Restored!", "Your offline progress has been restored!", BannerTone.SUCCESS)
            else notify("Invalid Backup", "Please paste a valid Carrom Pro backup JSON.", BannerTone.FOUL)
        }
    }

    fun resetStatistics() {
        viewModelScope.launch {
            repository.resetStatistics()
            notify("Statistics Reset", "All match stats and history cleared.", BannerTone.NEUTRAL)
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            repository.resetSettings()
            notify("Settings Reset", "All settings restored to defaults.", BannerTone.NEUTRAL)
        }
    }

    fun resetCareer() {
        cancelRunningJobs()
        _match.value = MatchState()
        viewModelScope.launch {
            repository.resetCareer()
            notify("All Data Reset", "Fresh offline Carrom profile restored!", BannerTone.NEUTRAL)
        }
    }

    fun playBoardClickSound() {
        soundEngine.playUiTick(hapticsOn())
    }

    fun playBoardCaptureSound() {
        val prof = career.value
        soundEngine.playPocketDrop(isQueen = true, soundEnabled = prof.soundEnabled, hapticsEnabled = hapticsOn())
    }

    fun recordBonusGameReward(
        gameTitle: String,
        won: Boolean,
        coinsEarned: Int,
        diamondsEarned: Int,
        xpEarned: Int,
    ) {
        val prof = career.value
        if (won) soundEngine.playVictory(prof.soundEnabled, hapticsOn())
        else soundEngine.playUiTick(hapticsOn())
        viewModelScope.launch {
            repository.updateProfile { current ->
                val nextCoins = if (current.unlimitedCoins) current.coins else current.coins + coinsEarned
                val nextDiamonds = current.diamonds + diamondsEarned
                var history = current.currencyHistory
                if (coinsEarned > 0 && !current.unlimitedCoins) {
                    history = appendTransaction(current.copy(currencyHistory = history), CurrencyType.COINS, coinsEarned, "$gameTitle ${if (won) "Victory" else "Played"}")
                }
                if (diamondsEarned > 0) {
                    history = appendTransaction(current.copy(currencyHistory = history), CurrencyType.DIAMONDS, diamondsEarned, "$gameTitle Bonus")
                }
                val matchRecord = MatchHistoryEntry(
                    modeLabel = gameTitle,
                    opponentLabel = "Offline AI",
                    won = won,
                    scoreSummary = if (won) "Victory (+$coinsEarned)" else "Completed (+$coinsEarned)",
                    coinsEarned = coinsEarned,
                    timestampMs = System.currentTimeMillis(),
                )
                current.copy(
                    coins = nextCoins,
                    diamonds = nextDiamonds,
                    xp = current.xp + xpEarned,
                    currencyHistory = history,
                    recentMatches = (listOf(matchRecord) + current.recentMatches).take(30),
                )
            }
            if (won) {
                notify("$gameTitle Victory!", "+$coinsEarned Coins${if (diamondsEarned > 0) " • +$diamondsEarned💎" else ""} • +$xpEarned XP", BannerTone.SUCCESS)
            }
        }
    }

    private fun cancelRunningJobs() {
        simJob?.cancel()
        aiJob?.cancel()
        timerJob?.cancel()
        turnTimerJob?.cancel()
        replayJob?.cancel()
        simJob = null
        aiJob = null
        timerJob = null
        turnTimerJob = null
        replayJob = null
        preReplayPieces = null
    }

    override fun onCleared() {
        cancelRunningJobs()
        soundEngine.release()
        super.onCleared()
    }
}

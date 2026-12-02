package com.example.carrom.model

enum class PieceType {
    WHITE,
    BLACK,
    QUEEN,
    STRIKER,
}

enum class PlayerSide {
    PLAYER_1,
    PLAYER_2;

    fun opponent(): PlayerSide = if (this == PLAYER_1) PLAYER_2 else PLAYER_1
    fun assignedPieceType(): PieceType = if (this == PLAYER_1) PieceType.WHITE else PieceType.BLACK
}

enum class QueenState {
    ON_BOARD,
    PENDING_COVER_P1,
    PENDING_COVER_P2,
    COVERED_P1,
    COVERED_P2,
}

enum class GameMode(val displayName: String, val bnName: String) {
    VS_AI("Classic Carrom", "ক্লাসিক ক্যারম"),
    CLASSIC("Classic Carrom", "ক্লাসিক ক্যারম"),
    FREESTYLE("Freestyle", "ফ্রিস্টাইল"),
    DISC_POOL("Disc Pool", "ডিস্ক পুল"),
    POINT_MODE("Point Mode", "পয়েন্ট মোড"),
    TIME_ATTACK("Time Attack", "টাইম অ্যাটাক"),
    TARGET_CHALLENGE("Target Challenge", "টার্গেট চ্যালেঞ্জ"),
    TRICK_SHOT("Trick Shot", "ট্রিক শট"),
    PRACTICE("Practice Mode", "প্র্যাকটিস মোড"),
    QUEEN_CHALLENGE("Queen Challenge", "কুইন চ্যালেঞ্জ"),
    SURVIVAL("Survival Mode", "সার্ভাইভাল মোড"),
    CAREER("Career Mode", "ক্যারিয়ার মোড"),
    CUSTOM_MATCH("Custom Match", "কাস্টম ম্যাচ"),
    PASS_AND_PLAY("2P Pass & Play", "২ প্লেয়ার পাস ও প্লে"),
    THREE_PLAYER("3 Players Offline", "৩ প্লেয়ার অফলাইন"),
    FOUR_PLAYER_2V2("4P 2v2 Doubles", "৪ প্লেয়ার ২ বনাম ২"),
    AI_VS_AI("AI vs AI Showdown", "এআই বনাম এআই"),
    TOURNAMENT("Offline Tournament", "অফলাইন টুর্নামেন্ট"),
    GOLDEN_SHOT("Golden Shot", "গোল্ডেন শট"),
}

enum class MultiplayerType(val label: String, val bnLabel: String, val subtitle: String) {
    VS_AI("1P vs AI", "১ প্লেয়ার বনাম এআই", "Challenge 6-tier Smart AI"),
    TWO_PLAYER("2 Players", "২ প্লেয়ার", "Head-to-head on same device"),
    THREE_PLAYER("3 Players", "৩ প্লেয়ার", "3-seat rotating points battle"),
    FOUR_PLAYER("4 Players", "৪ প্লেয়ার", "4-seat free-for-all showdown"),
    TEAM_2V2("2 vs 2 Team", "২ বনাম ২ টিম", "South+North vs West+East"),
    PASS_AND_PLAY("Pass & Play", "পাস ও প্লে", "Dual baselines with 180° flip"),
    AI_VS_AI("AI vs AI", "এআই বনাম এআই", "Watch two smart AIs battle live"),
}

enum class PracticeSubMode(val id: String, val label: String, val bnLabel: String, val objective: String) {
    FREE("free", "Free Practice", "ফ্রি প্র্যাকটিস", "Unlimited shots & instant re-rack"),
    AIM("aim", "Aim Practice", "এইম প্র্যাকটিস", "3 aligned pocket snipes — master straight aim"),
    POWER("power", "Power Practice", "পাওয়ার প্র্যাকটিস", "Cluster break & controlled soft-touch drills"),
    ANGLE("angle", "Angle Practice", "অ্যাঙ্গেল প্র্যাকটিস", "Sharp 35°–60° cut shots into corner pockets"),
    REBOUND("rebound", "Rebound Practice", "রিবাউন্ড প্র্যাকটিস", "Bank off side cushions to pocket behind blockers"),
    QUEEN("queen", "Queen Practice", "কুইন প্র্যাকটিস", "Pocket the Red Queen and immediately cover it"),
}

enum class CarromRuleSet(val label: String, val subtitle: String) {
    CLASSIC("Classic", "White vs Black + Queen Cover"),
    FREESTYLE("Freestyle", "Any coin scores • Target points"),
    DISC_POOL("Disc Pool", "No Queen • Clear all assigned coins"),
}

enum class CurrencyType {
    COINS,
    DIAMONDS,
}

data class CurrencyTransaction(
    val id: String,
    val currency: CurrencyType,
    val delta: Int,
    val reason: String,
    val timestampMs: Long,
)

data class CustomMatchConfig(
    val playerCount: Int = 2,
    val coinCount: Int = 18,
    val scoreLimit: Int = 100,
    val timeLimitSeconds: Int = 0,
    val queenRuleEnabled: Boolean = true,
    val foulRuleEnabled: Boolean = true,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val ruleSet: CarromRuleSet = CarromRuleSet.CLASSIC,
    val turnTimeLimitSeconds: Int = 25,
    val whiteCoinPoints: Int = 10,
    val blackCoinPoints: Int = 10,
    val queenPoints: Int = 50,
    val boardSizeScale: Float = 1.0f,
    val multiplayerType: MultiplayerType = MultiplayerType.VS_AI,
)

enum class MatchPhase {
    POSITIONING,
    AIMING,
    SIMULATING,
    AI_THINKING,
    ROUND_OVER,
}

data class CarromPiece(
    val id: Int,
    val type: PieceType,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val radius: Float,
    val mass: Float,
    val isPocketed: Boolean = false,
    val pocketIndex: Int = -1,
    val pocketAnimProgress: Float = 0f,
)

data class AimTrajectory(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val powerRatio: Float,
    val hitTargetX: Float? = null,
    val hitTargetY: Float? = null,
    val targetDeflectEndX: Float? = null,
    val targetDeflectEndY: Float? = null,
    val ghostStrikerX: Float? = null,
    val ghostStrikerY: Float? = null,
    val bounceEndX: Float? = null,
    val bounceEndY: Float? = null,
    val isPocketLock: Boolean = false,
    val pocketLockX: Float? = null,
    val pocketLockY: Float? = null,
    val isCancelZone: Boolean = false,
)

data class BoardVisualEffect(
    val id: Long,
    val x: Float,
    val y: Float,
    val kind: BoardEffectKind,
    val label: String = "",
    val progress: Float = 0f,
)

enum class BoardEffectKind {
    IMPACT_SPARK,
    POCKET_BURST,
    QUEEN_BURST,
    FOUL_BURST,
}

data class StrikerTrailPoint(
    val x: Float,
    val y: Float,
    val alpha: Float,
)

data class GoldenShotTarget(
    val x: Float,
    val y: Float,
    val bullseyeRadius: Float = 0.055f,
    val innerRadius: Float = 0.105f,
    val outerRadius: Float = 0.165f,
)

data class ShotReplayFrame(
    val pieces: List<CarromPiece>,
    val trail: List<StrikerTrailPoint>,
)

data class AppNotification(
    val id: Long,
    val title: String,
    val message: String,
    val tone: BannerTone = BannerTone.GOLD,
)

data class InGameNotice(
    val id: Long,
    val title: String,
    val detail: String = "",
    val tone: BannerTone = BannerTone.NEUTRAL,
)

data class PlayerEmote(
    val side: PlayerSide,
    val text: String,
    val tick: Int,
)

data class ShotTurnResult(
    val nextTurn: PlayerSide,
    val nextQueenState: QueenState,
    val bannerTitle: String,
    val bannerSubtitle: String,
    val isFoul: Boolean = false,
    val queenCoveredNow: Boolean = false,
    val winner: PlayerSide? = null,
    val pointsDeltaP1: Int = 0,
    val pointsDeltaP2: Int = 0,
)

data class MatchState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val mode: GameMode = GameMode.CLASSIC,
    val multiplayerType: MultiplayerType = MultiplayerType.VS_AI,
    val ruleSet: CarromRuleSet = CarromRuleSet.CLASSIC,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val practiceSubMode: PracticeSubMode = PracticeSubMode.FREE,
    val customConfig: CustomMatchConfig = CustomMatchConfig(),
    val careerStageIndex: Int = -1,
    val activeTournamentId: String? = null,
    val activeTournamentRound: Int = 0,
    val activeChallengeId: String? = null,
    val targetCoinIds: Set<Int> = emptySet(),
    val pointTarget: Int = 120,
    val queenRuleEnabled: Boolean = true,
    val foulRuleEnabled: Boolean = true,
    val boardSizeScale: Float = 1.0f,
    val shotsRemaining: Int = 0,
    val timeRemainingSeconds: Int = 0,
    val turnTimeRemaining: Int = 25,
    val turnTimeLimit: Int = 25,
    val isTurnTimerActive: Boolean = false,
    val matchPotCoins: Int = 0,
    val survivalStreakCount: Int = 0,
    val playerCount: Int = 2,
    val isTeam2v2: Boolean = false,
    val isAiVsAi: Boolean = false,
    val player1Name: String = "You",
    val player2Name: String = "Medium AI",
    val activeTurn: PlayerSide = PlayerSide.PLAYER_1,
    val phase: MatchPhase = MatchPhase.POSITIONING,
    val pieces: List<CarromPiece> = emptyList(),
    val strikerX: Float = 0.5f,
    val isStrikerPositionValid: Boolean = true,
    val queenState: QueenState = QueenState.ON_BOARD,
    val aimTrajectory: AimTrajectory? = null,
    val manualPowerRatio: Float = 0.65f,
    val shotPocketedIds: List<Int> = emptyList(),
    val shotStrikerPocketed: Boolean = false,
    val bannerMessage: String = "Your Turn — Pull back & shoot!",
    val bannerAccent: BannerTone = BannerTone.NEUTRAL,
    val calloutTitle: String? = null,
    val calloutSubtitle: String? = null,
    val calloutTone: BannerTone = BannerTone.GOLD,
    val calloutTick: Int = 0,
    val inGameNotices: List<InGameNotice> = emptyList(),
    val activeEmoteP1: PlayerEmote? = null,
    val activeEmoteP2: PlayerEmote? = null,
    val totalShotsP1: Int = 0,
    val totalPottedP1: Int = 0,
    val totalShotsP2: Int = 0,
    val totalPottedP2: Int = 0,
    val scoreP1: Int = 0,
    val scoreP2: Int = 0,
    val currentCombo: Int = 0,
    val lastShotSpeedKmh: Int = 0,
    val isTabletopFlipEnabled: Boolean = false,
    val fourPlayerNames: List<String> = listOf("South", "West", "North", "East"),
    val seatScores: List<Int> = listOf(0, 0, 0, 0),
    val activeSeatIndex: Int = 0,
    val goldenShotTarget: GoldenShotTarget? = null,
    val isSlowMoActive: Boolean = false,
    val isReplayingShot: Boolean = false,
    val isSlowMoReplay: Boolean = false,
    val hasLastShotReplay: Boolean = false,
    val boardShakeTick: Int = 0,
    val boardShakeIntensity: Float = 0f,
    val visualEffects: List<BoardVisualEffect> = emptyList(),
    val strikerTrail: List<StrikerTrailPoint> = emptyList(),
    val winner: PlayerSide? = null,
    val winnerSeatLabel: String? = null,
    val coinsEarnedLastMatch: Int = 0,
    val diamondsEarnedLastMatch: Int = 0,
    val xpEarnedLastMatch: Int = 0,
    val tournamentWonCupName: String? = null,
    val foulFlashTick: Int = 0,
) {
    val effectiveSeatIndex: Int
        get() = when {
            playerCount >= 3 -> activeSeatIndex.coerceIn(0, playerCount - 1)
            activeTurn == PlayerSide.PLAYER_1 -> 0
            else -> 2
        }

    val whiteRemaining: Int
        get() = pieces.count { it.type == PieceType.WHITE && !it.isPocketed }

    val blackRemaining: Int
        get() = pieces.count { it.type == PieceType.BLACK && !it.isPocketed }

    val totalWhiteCount: Int
        get() = pieces.count { it.type == PieceType.WHITE }.coerceAtLeast(1)

    val totalBlackCount: Int
        get() = pieces.count { it.type == PieceType.BLACK }.coerceAtLeast(1)

    val whitePocketed: Int
        get() = (totalWhiteCount - whiteRemaining).coerceAtLeast(0)

    val blackPocketed: Int
        get() = (totalBlackCount - blackRemaining).coerceAtLeast(0)

    val striker: CarromPiece?
        get() = pieces.firstOrNull { it.type == PieceType.STRIKER }
}

enum class BannerTone {
    NEUTRAL,
    GOLD,
    SUCCESS,
    QUEEN,
    FOUL,
}

data class CareerProfile(
    val playerName: String = "Player",
    val avatarId: String = "crown_gold",
    val customAvatarPath: String? = null,
    val coins: Int = 1000,
    val diamonds: Int = 50,
    val unlimitedCoins: Boolean = false,
    val xp: Int = 0,
    val appThemeId: String = "midnight_sapphire",
    val equippedBoardId: String = "classic_rosewood",
    val equippedStrikerId: String = "classic_ivory",
    val equippedPuckSetId: String = "tournament_wood",
    val equippedTrailId: String = "classic_gold",
    val equippedBackgroundId: String = "bg_parlor_navy",
    val ownedBoards: Set<String> = setOf("classic_rosewood"),
    val ownedStrikers: Set<String> = setOf("classic_ivory"),
    val ownedPuckSets: Set<String> = setOf("tournament_wood"),
    val ownedTrails: Set<String> = setOf("classic_gold"),
    val ownedBackgrounds: Set<String> = setOf("bg_parlor_navy"),
    val customBoardEnabled: Boolean = false,
    val customBoardSurfaceHex: Long = 0xFFF3DEC0L,
    val customBoardFrameHex: Long = 0xFF3A1F14L,
    val customBoardAccentHex: Long = 0xFFD4AF37L,
    val redeemedCodes: Set<String> = emptySet(),
    val tournamentProgress: Map<String, Int> = emptyMap(),
    val wonTrophies: Set<String> = emptySet(),
    val completedChallenges: Set<String> = emptySet(),
    val careerStageIndex: Int = 0,
    val bestTimeAttackScore: Int = 0,
    val bestSurvivalStreak: Int = 0,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val matchesLost: Int = 0,
    val matchesDrawn: Int = 0,
    val highestScore: Int = 0,
    val totalScoreSum: Int = 0,
    val perfectShots: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val totalPucksPotted: Int = 0,
    val queensCovered: Int = 0,
    val modeMatchesMap: Map<String, Int> = emptyMap(),
    val modeWinsMap: Map<String, Int> = emptyMap(),
    val aiWinsMap: Map<String, Int> = emptyMap(),
    val dailyCoinsPotted: Int = 0,
    val dailyMatchesWon: Int = 0,
    val dailyQueensCovered: Int = 0,
    val dailyMatchesPlayed: Int = 0,
    val missionEpochDay: Long = -1L,
    val claimedDailyMissions: Set<String> = emptySet(),
    val claimedAchievements: Set<String> = emptySet(),
    val strikerLevels: Map<String, Int> = emptyMap(),
    val goldenShotBullseyes: Int = 0,
    val goldenShotEpochDay: Long = -1L,
    val spinEpochDay: Long = -1L,
    val spinsUsedToday: Int = 0,
    val totalSpins: Int = 0,
    val recentMatches: List<MatchHistoryEntry> = emptyList(),
    val currencyHistory: List<CurrencyTransaction> = emptyList(),
    val lastDailyBonusEpochDay: Long = -1L,
    val dailyLoginStreak: Int = 0,
    // Saved match auto-resume metadata
    val savedMatchJson: String = "",
    // Settings — General
    val languageCode: String = "en",
    val themeMode: String = "dark",
    val orientationMode: String = "auto",
    // Settings — Audio
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val soundVolume: Float = 0.85f,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.90f,
    // Settings — Gameplay
    val aimGuideEnabled: Boolean = true,
    val trajectoryPredictionEnabled: Boolean = true,
    val shotTimerEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoReplayEnabled: Boolean = false,
    // Settings — Graphics
    val graphicsQuality: String = "high",
    val targetFps: Int = 60,
    val shadowQuality: String = "high",
    val animationQuality: String = "high",
    val particleEffectsEnabled: Boolean = true,
    // Settings — Controls
    val leftHandedMode: Boolean = false,
    val strikerSensitivity: Float = 1.0f,
    val aimSensitivity: Float = 1.0f,
    val powerSensitivity: Float = 1.0f,
    val touchControlStyle: String = "pull_and_tap",
    // Settings — Performance
    val batterySaverEnabled: Boolean = false,
    val lowRamModeEnabled: Boolean = false,
    val autoSaveEnabled: Boolean = true,
) {
    val playerLevel: Int
        get() = (1 + (xp / 250)).coerceAtLeast(1)

    val xpInCurrentLevel: Int
        get() = xp % 250

    val winRatePercent: Int
        get() = if (matchesPlayed <= 0) 0 else ((matchesWon * 100f) / matchesPlayed).toInt()

    val averageScore: Int
        get() = if (matchesPlayed <= 0) 0 else (totalScoreSum / matchesPlayed)

    val formattedCoins: String
        get() = if (unlimitedCoins) "∞" else coins.toString()

    val formattedDiamonds: String
        get() = if (unlimitedCoins) "∞" else diamonds.toString()

    val isBangla: Boolean
        get() = languageCode == "bn"

    fun canAfford(price: Int): Boolean = unlimitedCoins || coins >= price

    fun canAffordDiamonds(price: Int): Boolean = unlimitedCoins || diamonds >= price

    fun strikerLevel(strikerId: String): Int = (strikerLevels[strikerId] ?: 1).coerceIn(1, 5)
}

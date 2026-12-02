package com.example.carrom.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CurrencyTransaction
import com.example.carrom.model.CurrencyType
import com.example.carrom.model.MatchHistoryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.carromDataStore: DataStore<Preferences> by preferencesDataStore(name = "carrom_pro_career")

class CarromCareerRepository(private val context: Context) {

    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val AVATAR_ID = stringPreferencesKey("avatar_id")
        val CUSTOM_AVATAR_PATH = stringPreferencesKey("custom_avatar_path")
        val COINS = intPreferencesKey("coins")
        val DIAMONDS = intPreferencesKey("diamonds")
        val UNLIMITED_COINS = booleanPreferencesKey("unlimited_coins")
        val XP = intPreferencesKey("xp")
        val APP_THEME_ID = stringPreferencesKey("app_theme_id")
        val EQUIPPED_BOARD = stringPreferencesKey("equipped_board")
        val EQUIPPED_STRIKER = stringPreferencesKey("equipped_striker")
        val EQUIPPED_PUCK_SET = stringPreferencesKey("equipped_puck_set")
        val EQUIPPED_TRAIL = stringPreferencesKey("equipped_trail")
        val EQUIPPED_BACKGROUND = stringPreferencesKey("equipped_background")
        val OWNED_BOARDS = stringSetPreferencesKey("owned_boards")
        val OWNED_STRIKERS = stringSetPreferencesKey("owned_strikers")
        val OWNED_PUCK_SETS = stringSetPreferencesKey("owned_puck_sets")
        val OWNED_TRAILS = stringSetPreferencesKey("owned_trails")
        val OWNED_BACKGROUNDS = stringSetPreferencesKey("owned_backgrounds")
        val CUSTOM_BOARD_ENABLED = booleanPreferencesKey("custom_board_enabled")
        val CUSTOM_BOARD_SURFACE = longPreferencesKey("custom_board_surface")
        val CUSTOM_BOARD_FRAME = longPreferencesKey("custom_board_frame")
        val CUSTOM_BOARD_ACCENT = longPreferencesKey("custom_board_accent")
        val REDEEMED_CODES = stringSetPreferencesKey("redeemed_codes")
        val TOURNAMENT_PROGRESS = stringPreferencesKey("tournament_progress")
        val WON_TROPHIES = stringSetPreferencesKey("won_trophies")
        val COMPLETED_CHALLENGES = stringSetPreferencesKey("completed_challenges")
        val CAREER_STAGE_IDX = intPreferencesKey("career_stage_idx")
        val BEST_TIME_ATTACK = intPreferencesKey("best_time_attack")
        val BEST_SURVIVAL = intPreferencesKey("best_survival")
        val MATCHES_PLAYED = intPreferencesKey("matches_played")
        val MATCHES_WON = intPreferencesKey("matches_won")
        val MATCHES_LOST = intPreferencesKey("matches_lost")
        val MATCHES_DRAWN = intPreferencesKey("matches_drawn")
        val HIGHEST_SCORE = intPreferencesKey("highest_score")
        val TOTAL_SCORE_SUM = intPreferencesKey("total_score_sum")
        val PERFECT_SHOTS = intPreferencesKey("perfect_shots")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_PUCKS = intPreferencesKey("total_pucks")
        val QUEENS_COVERED = intPreferencesKey("queens_covered")
        val MODE_MATCHES = stringPreferencesKey("mode_matches")
        val MODE_WINS = stringPreferencesKey("mode_wins")
        val AI_WINS = stringPreferencesKey("ai_wins")
        val DAILY_COINS_POTTED = intPreferencesKey("daily_coins_potted")
        val DAILY_MATCHES_WON = intPreferencesKey("daily_matches_won")
        val DAILY_QUEENS_COVERED = intPreferencesKey("daily_queens_covered")
        val DAILY_MATCHES_PLAYED = intPreferencesKey("daily_matches_played")
        val MISSION_EPOCH_DAY = longPreferencesKey("mission_epoch_day")
        val CLAIMED_DAILY_MISSIONS = stringSetPreferencesKey("claimed_daily_missions")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val STRIKER_LEVELS = stringPreferencesKey("striker_levels")
        val GOLDEN_SHOT_BULLSEYES = intPreferencesKey("golden_shot_bullseyes")
        val GOLDEN_SHOT_EPOCH_DAY = longPreferencesKey("golden_shot_epoch_day")
        val SPIN_EPOCH_DAY = longPreferencesKey("spin_epoch_day")
        val SPINS_USED_TODAY = intPreferencesKey("spins_used_today")
        val TOTAL_SPINS = intPreferencesKey("total_spins")
        val RECENT_MATCHES = stringPreferencesKey("recent_matches_json")
        val CURRENCY_HISTORY = stringPreferencesKey("currency_history_json")
        val LAST_DAILY_DAY = longPreferencesKey("last_daily_day")
        val DAILY_LOGIN_STREAK = intPreferencesKey("daily_login_streak")
        val SAVED_MATCH_JSON = stringPreferencesKey("saved_match_json")
        // Settings
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ORIENTATION_MODE = stringPreferencesKey("orientation_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val AIM_GUIDE_ENABLED = booleanPreferencesKey("aim_guide_enabled")
        val TRAJECTORY_ENABLED = booleanPreferencesKey("trajectory_enabled")
        val SHOT_TIMER_ENABLED = booleanPreferencesKey("shot_timer_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AUTO_REPLAY_ENABLED = booleanPreferencesKey("auto_replay_enabled")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val SHADOW_QUALITY = stringPreferencesKey("shadow_quality")
        val ANIMATION_QUALITY = stringPreferencesKey("animation_quality")
        val PARTICLES_ENABLED = booleanPreferencesKey("particles_enabled")
        val LEFT_HANDED_MODE = booleanPreferencesKey("left_handed_mode")
        val STRIKER_SENSITIVITY = floatPreferencesKey("striker_sensitivity")
        val AIM_SENSITIVITY = floatPreferencesKey("aim_sensitivity")
        val POWER_SENSITIVITY = floatPreferencesKey("power_sensitivity")
        val TOUCH_CONTROL_STYLE = stringPreferencesKey("touch_control_style")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val LOW_RAM_MODE = booleanPreferencesKey("low_ram_mode")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
    }

    private fun readProfile(prefs: Preferences): CareerProfile = CareerProfile(
        playerName = prefs[Keys.PLAYER_NAME] ?: "Player",
        avatarId = prefs[Keys.AVATAR_ID] ?: "crown_gold",
        customAvatarPath = prefs[Keys.CUSTOM_AVATAR_PATH]?.takeIf { it.isNotBlank() },
        coins = prefs[Keys.COINS] ?: 1000,
        diamonds = prefs[Keys.DIAMONDS] ?: 50,
        unlimitedCoins = prefs[Keys.UNLIMITED_COINS] ?: false,
        xp = prefs[Keys.XP] ?: 0,
        appThemeId = prefs[Keys.APP_THEME_ID] ?: "midnight_sapphire",
        equippedBoardId = prefs[Keys.EQUIPPED_BOARD] ?: "classic_rosewood",
        equippedStrikerId = prefs[Keys.EQUIPPED_STRIKER] ?: "classic_ivory",
        equippedPuckSetId = prefs[Keys.EQUIPPED_PUCK_SET] ?: "tournament_wood",
        equippedTrailId = prefs[Keys.EQUIPPED_TRAIL] ?: "classic_gold",
        equippedBackgroundId = prefs[Keys.EQUIPPED_BACKGROUND] ?: "bg_parlor_navy",
        ownedBoards = prefs[Keys.OWNED_BOARDS] ?: setOf("classic_rosewood"),
        ownedStrikers = prefs[Keys.OWNED_STRIKERS] ?: setOf("classic_ivory"),
        ownedPuckSets = prefs[Keys.OWNED_PUCK_SETS] ?: setOf("tournament_wood"),
        ownedTrails = prefs[Keys.OWNED_TRAILS] ?: setOf("classic_gold"),
        ownedBackgrounds = prefs[Keys.OWNED_BACKGROUNDS] ?: setOf("bg_parlor_navy"),
        customBoardEnabled = prefs[Keys.CUSTOM_BOARD_ENABLED] ?: false,
        customBoardSurfaceHex = prefs[Keys.CUSTOM_BOARD_SURFACE] ?: 0xFFF3DEC0L,
        customBoardFrameHex = prefs[Keys.CUSTOM_BOARD_FRAME] ?: 0xFF3A1F14L,
        customBoardAccentHex = prefs[Keys.CUSTOM_BOARD_ACCENT] ?: 0xFFD4AF37L,
        redeemedCodes = prefs[Keys.REDEEMED_CODES] ?: emptySet(),
        tournamentProgress = decodeProgressMap(prefs[Keys.TOURNAMENT_PROGRESS] ?: ""),
        wonTrophies = prefs[Keys.WON_TROPHIES] ?: emptySet(),
        completedChallenges = prefs[Keys.COMPLETED_CHALLENGES] ?: emptySet(),
        careerStageIndex = prefs[Keys.CAREER_STAGE_IDX] ?: 0,
        bestTimeAttackScore = prefs[Keys.BEST_TIME_ATTACK] ?: 0,
        bestSurvivalStreak = prefs[Keys.BEST_SURVIVAL] ?: 0,
        matchesPlayed = prefs[Keys.MATCHES_PLAYED] ?: 0,
        matchesWon = prefs[Keys.MATCHES_WON] ?: 0,
        matchesLost = prefs[Keys.MATCHES_LOST] ?: 0,
        matchesDrawn = prefs[Keys.MATCHES_DRAWN] ?: 0,
        highestScore = prefs[Keys.HIGHEST_SCORE] ?: 0,
        totalScoreSum = prefs[Keys.TOTAL_SCORE_SUM] ?: 0,
        perfectShots = prefs[Keys.PERFECT_SHOTS] ?: 0,
        currentWinStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
        bestWinStreak = prefs[Keys.BEST_STREAK] ?: 0,
        totalPucksPotted = prefs[Keys.TOTAL_PUCKS] ?: 0,
        queensCovered = prefs[Keys.QUEENS_COVERED] ?: 0,
        modeMatchesMap = decodeProgressMap(prefs[Keys.MODE_MATCHES] ?: ""),
        modeWinsMap = decodeProgressMap(prefs[Keys.MODE_WINS] ?: ""),
        aiWinsMap = decodeProgressMap(prefs[Keys.AI_WINS] ?: ""),
        dailyCoinsPotted = prefs[Keys.DAILY_COINS_POTTED] ?: 0,
        dailyMatchesWon = prefs[Keys.DAILY_MATCHES_WON] ?: 0,
        dailyQueensCovered = prefs[Keys.DAILY_QUEENS_COVERED] ?: 0,
        dailyMatchesPlayed = prefs[Keys.DAILY_MATCHES_PLAYED] ?: 0,
        missionEpochDay = prefs[Keys.MISSION_EPOCH_DAY] ?: -1L,
        claimedDailyMissions = prefs[Keys.CLAIMED_DAILY_MISSIONS] ?: emptySet(),
        claimedAchievements = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
        strikerLevels = decodeProgressMap(prefs[Keys.STRIKER_LEVELS] ?: ""),
        goldenShotBullseyes = prefs[Keys.GOLDEN_SHOT_BULLSEYES] ?: 0,
        goldenShotEpochDay = prefs[Keys.GOLDEN_SHOT_EPOCH_DAY] ?: -1L,
        spinEpochDay = prefs[Keys.SPIN_EPOCH_DAY] ?: -1L,
        spinsUsedToday = prefs[Keys.SPINS_USED_TODAY] ?: 0,
        totalSpins = prefs[Keys.TOTAL_SPINS] ?: 0,
        recentMatches = decodeMatches(prefs[Keys.RECENT_MATCHES] ?: ""),
        currencyHistory = decodeTransactions(prefs[Keys.CURRENCY_HISTORY] ?: ""),
        lastDailyBonusEpochDay = prefs[Keys.LAST_DAILY_DAY] ?: -1L,
        dailyLoginStreak = prefs[Keys.DAILY_LOGIN_STREAK] ?: 0,
        savedMatchJson = prefs[Keys.SAVED_MATCH_JSON] ?: "",
        languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
        themeMode = prefs[Keys.THEME_MODE] ?: "dark",
        orientationMode = prefs[Keys.ORIENTATION_MODE] ?: "auto",
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
        soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.85f,
        musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.55f,
        sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.90f,
        aimGuideEnabled = prefs[Keys.AIM_GUIDE_ENABLED] ?: true,
        trajectoryPredictionEnabled = prefs[Keys.TRAJECTORY_ENABLED] ?: true,
        shotTimerEnabled = prefs[Keys.SHOT_TIMER_ENABLED] ?: true,
        vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        autoReplayEnabled = prefs[Keys.AUTO_REPLAY_ENABLED] ?: false,
        graphicsQuality = prefs[Keys.GRAPHICS_QUALITY] ?: "high",
        targetFps = prefs[Keys.TARGET_FPS] ?: 60,
        shadowQuality = prefs[Keys.SHADOW_QUALITY] ?: "high",
        animationQuality = prefs[Keys.ANIMATION_QUALITY] ?: "high",
        particleEffectsEnabled = prefs[Keys.PARTICLES_ENABLED] ?: true,
        leftHandedMode = prefs[Keys.LEFT_HANDED_MODE] ?: false,
        strikerSensitivity = prefs[Keys.STRIKER_SENSITIVITY] ?: 1.0f,
        aimSensitivity = prefs[Keys.AIM_SENSITIVITY] ?: 1.0f,
        powerSensitivity = prefs[Keys.POWER_SENSITIVITY] ?: 1.0f,
        touchControlStyle = prefs[Keys.TOUCH_CONTROL_STYLE] ?: "pull_and_tap",
        batterySaverEnabled = prefs[Keys.BATTERY_SAVER] ?: false,
        lowRamModeEnabled = prefs[Keys.LOW_RAM_MODE] ?: false,
        autoSaveEnabled = prefs[Keys.AUTO_SAVE] ?: true,
    )

    val careerFlow: Flow<CareerProfile> = context.carromDataStore.data.map { readProfile(it) }

    suspend fun updateProfile(transform: (CareerProfile) -> CareerProfile) {
        context.carromDataStore.edit { prefs ->
            val next = transform(readProfile(prefs))
            writeProfile(prefs, next)
        }
    }

    private fun writeProfile(prefs: androidx.datastore.preferences.core.MutablePreferences, next: CareerProfile) {
        prefs[Keys.PLAYER_NAME] = next.playerName
        prefs[Keys.AVATAR_ID] = next.avatarId
        prefs[Keys.CUSTOM_AVATAR_PATH] = next.customAvatarPath ?: ""
        prefs[Keys.COINS] = next.coins
        prefs[Keys.DIAMONDS] = next.diamonds
        prefs[Keys.UNLIMITED_COINS] = next.unlimitedCoins
        prefs[Keys.XP] = next.xp
        prefs[Keys.APP_THEME_ID] = next.appThemeId
        prefs[Keys.EQUIPPED_BOARD] = next.equippedBoardId
        prefs[Keys.EQUIPPED_STRIKER] = next.equippedStrikerId
        prefs[Keys.EQUIPPED_PUCK_SET] = next.equippedPuckSetId
        prefs[Keys.EQUIPPED_TRAIL] = next.equippedTrailId
        prefs[Keys.EQUIPPED_BACKGROUND] = next.equippedBackgroundId
        prefs[Keys.OWNED_BOARDS] = next.ownedBoards
        prefs[Keys.OWNED_STRIKERS] = next.ownedStrikers
        prefs[Keys.OWNED_PUCK_SETS] = next.ownedPuckSets
        prefs[Keys.OWNED_TRAILS] = next.ownedTrails
        prefs[Keys.OWNED_BACKGROUNDS] = next.ownedBackgrounds
        prefs[Keys.CUSTOM_BOARD_ENABLED] = next.customBoardEnabled
        prefs[Keys.CUSTOM_BOARD_SURFACE] = next.customBoardSurfaceHex
        prefs[Keys.CUSTOM_BOARD_FRAME] = next.customBoardFrameHex
        prefs[Keys.CUSTOM_BOARD_ACCENT] = next.customBoardAccentHex
        prefs[Keys.REDEEMED_CODES] = next.redeemedCodes
        prefs[Keys.TOURNAMENT_PROGRESS] = encodeProgressMap(next.tournamentProgress)
        prefs[Keys.WON_TROPHIES] = next.wonTrophies
        prefs[Keys.COMPLETED_CHALLENGES] = next.completedChallenges
        prefs[Keys.CAREER_STAGE_IDX] = next.careerStageIndex
        prefs[Keys.BEST_TIME_ATTACK] = next.bestTimeAttackScore
        prefs[Keys.BEST_SURVIVAL] = next.bestSurvivalStreak
        prefs[Keys.MATCHES_PLAYED] = next.matchesPlayed
        prefs[Keys.MATCHES_WON] = next.matchesWon
        prefs[Keys.MATCHES_LOST] = next.matchesLost
        prefs[Keys.MATCHES_DRAWN] = next.matchesDrawn
        prefs[Keys.HIGHEST_SCORE] = next.highestScore
        prefs[Keys.TOTAL_SCORE_SUM] = next.totalScoreSum
        prefs[Keys.PERFECT_SHOTS] = next.perfectShots
        prefs[Keys.CURRENT_STREAK] = next.currentWinStreak
        prefs[Keys.BEST_STREAK] = next.bestWinStreak
        prefs[Keys.TOTAL_PUCKS] = next.totalPucksPotted
        prefs[Keys.QUEENS_COVERED] = next.queensCovered
        prefs[Keys.MODE_MATCHES] = encodeProgressMap(next.modeMatchesMap)
        prefs[Keys.MODE_WINS] = encodeProgressMap(next.modeWinsMap)
        prefs[Keys.AI_WINS] = encodeProgressMap(next.aiWinsMap)
        prefs[Keys.DAILY_COINS_POTTED] = next.dailyCoinsPotted
        prefs[Keys.DAILY_MATCHES_WON] = next.dailyMatchesWon
        prefs[Keys.DAILY_QUEENS_COVERED] = next.dailyQueensCovered
        prefs[Keys.DAILY_MATCHES_PLAYED] = next.dailyMatchesPlayed
        prefs[Keys.MISSION_EPOCH_DAY] = next.missionEpochDay
        prefs[Keys.CLAIMED_DAILY_MISSIONS] = next.claimedDailyMissions
        prefs[Keys.CLAIMED_ACHIEVEMENTS] = next.claimedAchievements
        prefs[Keys.STRIKER_LEVELS] = encodeProgressMap(next.strikerLevels)
        prefs[Keys.GOLDEN_SHOT_BULLSEYES] = next.goldenShotBullseyes
        prefs[Keys.GOLDEN_SHOT_EPOCH_DAY] = next.goldenShotEpochDay
        prefs[Keys.SPIN_EPOCH_DAY] = next.spinEpochDay
        prefs[Keys.SPINS_USED_TODAY] = next.spinsUsedToday
        prefs[Keys.TOTAL_SPINS] = next.totalSpins
        prefs[Keys.RECENT_MATCHES] = encodeMatches(next.recentMatches)
        prefs[Keys.CURRENCY_HISTORY] = encodeTransactions(next.currencyHistory)
        prefs[Keys.LAST_DAILY_DAY] = next.lastDailyBonusEpochDay
        prefs[Keys.DAILY_LOGIN_STREAK] = next.dailyLoginStreak
        prefs[Keys.SAVED_MATCH_JSON] = next.savedMatchJson
        prefs[Keys.LANGUAGE_CODE] = next.languageCode
        prefs[Keys.THEME_MODE] = next.themeMode
        prefs[Keys.ORIENTATION_MODE] = next.orientationMode
        prefs[Keys.SOUND_ENABLED] = next.soundEnabled
        prefs[Keys.MUSIC_ENABLED] = next.musicEnabled
        prefs[Keys.SOUND_VOLUME] = next.soundVolume
        prefs[Keys.MUSIC_VOLUME] = next.musicVolume
        prefs[Keys.SFX_VOLUME] = next.sfxVolume
        prefs[Keys.AIM_GUIDE_ENABLED] = next.aimGuideEnabled
        prefs[Keys.TRAJECTORY_ENABLED] = next.trajectoryPredictionEnabled
        prefs[Keys.SHOT_TIMER_ENABLED] = next.shotTimerEnabled
        prefs[Keys.VIBRATION_ENABLED] = next.vibrationEnabled
        prefs[Keys.HAPTICS_ENABLED] = next.hapticsEnabled
        prefs[Keys.AUTO_REPLAY_ENABLED] = next.autoReplayEnabled
        prefs[Keys.GRAPHICS_QUALITY] = next.graphicsQuality
        prefs[Keys.TARGET_FPS] = next.targetFps
        prefs[Keys.SHADOW_QUALITY] = next.shadowQuality
        prefs[Keys.ANIMATION_QUALITY] = next.animationQuality
        prefs[Keys.PARTICLES_ENABLED] = next.particleEffectsEnabled
        prefs[Keys.LEFT_HANDED_MODE] = next.leftHandedMode
        prefs[Keys.STRIKER_SENSITIVITY] = next.strikerSensitivity
        prefs[Keys.AIM_SENSITIVITY] = next.aimSensitivity
        prefs[Keys.POWER_SENSITIVITY] = next.powerSensitivity
        prefs[Keys.TOUCH_CONTROL_STYLE] = next.touchControlStyle
        prefs[Keys.BATTERY_SAVER] = next.batterySaverEnabled
        prefs[Keys.LOW_RAM_MODE] = next.lowRamModeEnabled
        prefs[Keys.AUTO_SAVE] = next.autoSaveEnabled
    }

    /**
     * Copies a photo picked from Android Photo Picker (zero storage permission) into internal app storage
     * so it persists cleanly across restarts and works 100% offline.
     */
    suspend fun saveAvatarFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = File(context.filesDir, "player_avatar_${System.currentTimeMillis()}.jpg")
            // Delete older avatar files to keep storage clean
            context.filesDir.listFiles { f -> f.name.startsWith("player_avatar_") }?.forEach { it.delete() }
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun exportBackupJson(): String {
        val prof = careerFlow.first()
        val obj = JSONObject().apply {
            put("v", 2)
            put("playerName", prof.playerName)
            put("avatarId", prof.avatarId)
            put("coins", prof.coins)
            put("diamonds", prof.diamonds)
            put("unlimitedCoins", prof.unlimitedCoins)
            put("xp", prof.xp)
            put("appThemeId", prof.appThemeId)
            put("equippedBoardId", prof.equippedBoardId)
            put("equippedStrikerId", prof.equippedStrikerId)
            put("equippedPuckSetId", prof.equippedPuckSetId)
            put("equippedTrailId", prof.equippedTrailId)
            put("equippedBackgroundId", prof.equippedBackgroundId)
            put("ownedBoards", JSONArray(prof.ownedBoards.toList()))
            put("ownedStrikers", JSONArray(prof.ownedStrikers.toList()))
            put("ownedPuckSets", JSONArray(prof.ownedPuckSets.toList()))
            put("ownedTrails", JSONArray(prof.ownedTrails.toList()))
            put("ownedBackgrounds", JSONArray(prof.ownedBackgrounds.toList()))
            put("wonTrophies", JSONArray(prof.wonTrophies.toList()))
            put("completedChallenges", JSONArray(prof.completedChallenges.toList()))
            put("careerStageIndex", prof.careerStageIndex)
            put("matchesPlayed", prof.matchesPlayed)
            put("matchesWon", prof.matchesWon)
            put("matchesLost", prof.matchesLost)
            put("matchesDrawn", prof.matchesDrawn)
            put("highestScore", prof.highestScore)
            put("bestWinStreak", prof.bestWinStreak)
            put("totalPucksPotted", prof.totalPucksPotted)
            put("queensCovered", prof.queensCovered)
            put("languageCode", prof.languageCode)
        }
        return obj.toString()
    }

    suspend fun importBackupJson(raw: String): Boolean {
        return runCatching {
            val obj = JSONObject(raw.trim())
            fun jsonSet(key: String, fallback: Set<String>): Set<String> {
                val arr = obj.optJSONArray(key) ?: return fallback
                return buildSet {
                    for (i in 0 until arr.length()) add(arr.optString(i))
                }.ifEmpty { fallback }
            }
            updateProfile { cur ->
                cur.copy(
                    playerName = obj.optString("playerName", cur.playerName).ifBlank { "Player" },
                    avatarId = obj.optString("avatarId", cur.avatarId),
                    coins = obj.optInt("coins", cur.coins).coerceAtLeast(0),
                    diamonds = obj.optInt("diamonds", cur.diamonds).coerceAtLeast(0),
                    unlimitedCoins = obj.optBoolean("unlimitedCoins", cur.unlimitedCoins),
                    xp = obj.optInt("xp", cur.xp).coerceAtLeast(0),
                    appThemeId = obj.optString("appThemeId", cur.appThemeId),
                    equippedBoardId = obj.optString("equippedBoardId", cur.equippedBoardId),
                    equippedStrikerId = obj.optString("equippedStrikerId", cur.equippedStrikerId),
                    equippedPuckSetId = obj.optString("equippedPuckSetId", cur.equippedPuckSetId),
                    equippedTrailId = obj.optString("equippedTrailId", cur.equippedTrailId),
                    equippedBackgroundId = obj.optString("equippedBackgroundId", cur.equippedBackgroundId),
                    ownedBoards = jsonSet("ownedBoards", cur.ownedBoards),
                    ownedStrikers = jsonSet("ownedStrikers", cur.ownedStrikers),
                    ownedPuckSets = jsonSet("ownedPuckSets", cur.ownedPuckSets),
                    ownedTrails = jsonSet("ownedTrails", cur.ownedTrails),
                    ownedBackgrounds = jsonSet("ownedBackgrounds", cur.ownedBackgrounds),
                    wonTrophies = jsonSet("wonTrophies", cur.wonTrophies),
                    completedChallenges = jsonSet("completedChallenges", cur.completedChallenges),
                    careerStageIndex = obj.optInt("careerStageIndex", cur.careerStageIndex),
                    matchesPlayed = obj.optInt("matchesPlayed", cur.matchesPlayed),
                    matchesWon = obj.optInt("matchesWon", cur.matchesWon),
                    matchesLost = obj.optInt("matchesLost", cur.matchesLost),
                    matchesDrawn = obj.optInt("matchesDrawn", cur.matchesDrawn),
                    highestScore = obj.optInt("highestScore", cur.highestScore),
                    bestWinStreak = obj.optInt("bestWinStreak", cur.bestWinStreak),
                    totalPucksPotted = obj.optInt("totalPucksPotted", cur.totalPucksPotted),
                    queensCovered = obj.optInt("queensCovered", cur.queensCovered),
                    languageCode = obj.optString("languageCode", cur.languageCode),
                )
            }
            true
        }.getOrDefault(false)
    }

    suspend fun resetStatistics() {
        updateProfile { cur ->
            cur.copy(
                matchesPlayed = 0,
                matchesWon = 0,
                matchesLost = 0,
                matchesDrawn = 0,
                highestScore = 0,
                totalScoreSum = 0,
                perfectShots = 0,
                currentWinStreak = 0,
                bestWinStreak = 0,
                totalPucksPotted = 0,
                queensCovered = 0,
                bestTimeAttackScore = 0,
                bestSurvivalStreak = 0,
                modeMatchesMap = emptyMap(),
                modeWinsMap = emptyMap(),
                aiWinsMap = emptyMap(),
                recentMatches = emptyList(),
            )
        }
    }

    suspend fun resetSettings() {
        updateProfile { cur ->
            cur.copy(
                languageCode = "en",
                themeMode = "dark",
                orientationMode = "auto",
                soundEnabled = true,
                musicEnabled = true,
                soundVolume = 0.85f,
                musicVolume = 0.55f,
                sfxVolume = 0.90f,
                aimGuideEnabled = true,
                trajectoryPredictionEnabled = true,
                shotTimerEnabled = true,
                vibrationEnabled = true,
                hapticsEnabled = true,
                autoReplayEnabled = false,
                graphicsQuality = "high",
                targetFps = 60,
                shadowQuality = "high",
                animationQuality = "high",
                particleEffectsEnabled = true,
                leftHandedMode = false,
                strikerSensitivity = 1.0f,
                aimSensitivity = 1.0f,
                powerSensitivity = 1.0f,
                touchControlStyle = "pull_and_tap",
                batterySaverEnabled = false,
                lowRamModeEnabled = false,
                autoSaveEnabled = true,
            )
        }
    }

    suspend fun resetCareer() {
        context.carromDataStore.edit { it.clear() }
    }

    private fun encodeProgressMap(map: Map<String, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeProgressMap(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val v = parts[1].toIntOrNull()
                if (v != null) parts[0] to v else null
            } else null
        }.toMap()
    }

    private fun encodeMatches(list: List<MatchHistoryEntry>): String {
        val arr = JSONArray()
        list.take(20).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("m", e.modeLabel)
                    put("o", e.opponentLabel)
                    put("w", e.won)
                    put("s", e.scoreSummary)
                    put("c", e.coinsEarned)
                    put("t", e.timestampMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeMatches(raw: String): List<MatchHistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                MatchHistoryEntry(
                    modeLabel = o.optString("m", "Carrom"),
                    opponentLabel = o.optString("o", "AI"),
                    won = o.optBoolean("w", false),
                    scoreSummary = o.optString("s", ""),
                    coinsEarned = o.optInt("c", 0),
                    timestampMs = o.optLong("t", 0L),
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeTransactions(list: List<CurrencyTransaction>): String {
        val arr = JSONArray()
        list.take(30).forEach { tx ->
            arr.put(
                JSONObject().apply {
                    put("id", tx.id)
                    put("cur", tx.currency.name)
                    put("d", tx.delta)
                    put("r", tx.reason)
                    put("t", tx.timestampMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeTransactions(raw: String): List<CurrencyTransaction> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val cur = runCatching { CurrencyType.valueOf(o.optString("cur", "COINS")) }.getOrDefault(CurrencyType.COINS)
                CurrencyTransaction(
                    id = o.optString("id", "$i"),
                    currency = cur,
                    delta = o.optInt("d", 0),
                    reason = o.optString("r", "Reward"),
                    timestampMs = o.optLong("t", 0L),
                )
            }
        }.getOrDefault(emptyList())
    }
}

package com.example.core.database

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

data class GameStatsSummary(
    val totalPlayed: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val winRatePercent: Int = 0,
    val carromPlayed: Int = 0,
    val carromWins: Int = 0,
    val chessPlayed: Int = 0,
    val chessWins: Int = 0,
    val sixteenGutiPlayed: Int = 0,
    val sixteenGutiWins: Int = 0
)

class PrachurjoRepository(private val db: PrachurjoDatabase) {

    val profiles: Flow<List<PlayerProfileEntity>> = db.playerProfileDao().observeAll()
    val matchHistory: Flow<List<MatchHistoryEntity>> = db.matchHistoryDao().observeAll()
    val achievements: Flow<List<AchievementEntity>> = db.achievementDao().observeAll()
    val favorites: Flow<List<FavoriteGameEntity>> = db.favoriteGameDao().observeAll()
    val customPresets: Flow<List<CustomPresetEntity>> = db.customPresetDao().observeAll()
    val savedSessions: Flow<List<SavedGameSessionEntity>> = db.savedGameSessionDao().observeAll()
    val tournaments: Flow<List<TournamentEntity>> = db.tournamentDao().observeAll()

    suspend fun ensureSeeded() {
        val existingProfiles = db.playerProfileDao().getAllOnce()
        if (existingProfiles.isEmpty()) {
            db.playerProfileDao().insert(
                PlayerProfileEntity(
                    name = "Prachurjo Player",
                    avatarKey = "knight_crest",
                    frameStyle = "Royal Blue",
                    profileBannerColor = 0xFF2563EB,
                    title = "Tabletop Pioneer"
                )
            )
        }
        val baseAchievements = listOf(
            AchievementEntity("first_match", "First Steps", "Complete your very first match in any game.", "all"),
            AchievementEntity("triple_threat", "All-Rounder", "Play Carrom, Chess, and 16 Guti at least once.", "all"),
            AchievementEntity("five_wins", "Momentum", "Win 5 verified matches across any games.", "all"),
            AchievementEntity("carrom_first_win", "Striker's Touch", "Win your first Carrom board.", "carrom"),
            AchievementEntity("carrom_queen_cover", "Crown Claimed", "Pocket and successfully cover the Red Queen in Carrom.", "carrom"),
            AchievementEntity("chess_first_win", "Checkmate!", "Win your first Chess match.", "chess"),
            AchievementEntity("chess_castler", "Fortress Builder", "Perform a legal Castle during a Chess game.", "chess"),
            AchievementEntity("chess_puzzle_solver", "Tactical Eye", "Solve a validated Chess puzzle.", "chess"),
            AchievementEntity("guti_first_win", "Sholo Master", "Win your first 16 Guti match.", "sixteen_guti"),
            AchievementEntity("guti_chain", "Chain Striker", "Execute a multi-jump capture chain in 16 Guti.", "sixteen_guti"),
            AchievementEntity("studio_creator", "Studio Designer", "Save a custom design preset in Studio.", "all"),
            AchievementEntity("tournament_champ", "Champion's Cup", "Complete a local tournament and crown a champion.", "all")
        )
        db.achievementDao().insertAll(baseAchievements)
    }

    suspend fun addProfile(name: String, avatarKey: String, frameStyle: String): Long {
        val trimmed = name.trim().ifEmpty { "Player" }
        return db.playerProfileDao().insert(
            PlayerProfileEntity(
                name = trimmed,
                avatarKey = avatarKey,
                frameStyle = frameStyle
            )
        )
    }

    suspend fun updateProfile(profile: PlayerProfileEntity) {
        db.playerProfileDao().update(profile)
    }

    suspend fun deleteProfile(profile: PlayerProfileEntity) {
        val all = db.playerProfileDao().getAllOnce()
        if (all.size > 1) {
            db.playerProfileDao().delete(profile)
        }
    }

    suspend fun toggleFavorite(gameId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            db.favoriteGameDao().remove(gameId)
        } else {
            db.favoriteGameDao().insert(FavoriteGameEntity(gameId = gameId))
        }
    }

    suspend fun recordMatch(
        profileId: Long,
        gameId: String,
        mode: String,
        playerOneName: String,
        playerTwoName: String,
        result: String,
        scoreSummary: String,
        movesCount: Int,
        durationSeconds: Int,
        replayData: String = ""
    ) {
        db.matchHistoryDao().insert(
            MatchHistoryEntity(
                profileId = profileId,
                gameId = gameId,
                mode = mode,
                playerOneName = playerOneName,
                playerTwoName = playerTwoName,
                result = result,
                scoreSummary = scoreSummary,
                movesCount = movesCount,
                durationSeconds = durationSeconds,
                replayData = replayData
            )
        )
        // Strictly verify achievements from real recorded match history
        db.achievementDao().unlock("first_match")
        val all = db.matchHistoryDao().getAllOnce()
        val gamesPlayedSet = all.map { it.gameId }.toSet()
        if (gamesPlayedSet.containsAll(setOf("carrom", "chess", "sixteen_guti"))) {
            db.achievementDao().unlock("triple_threat")
        }
        val totalWins = all.count { it.result == "WIN" || it.result == "LOCAL_P1" }
        if (totalWins >= 5) {
            db.achievementDao().unlock("five_wins")
        }
        if (result == "WIN" || result == "LOCAL_P1") {
            when (gameId) {
                "carrom" -> db.achievementDao().unlock("carrom_first_win")
                "chess" -> db.achievementDao().unlock("chess_first_win")
                "sixteen_guti" -> db.achievementDao().unlock("guti_first_win")
            }
        }
    }

    suspend fun unlockVerifiedAchievement(code: String) {
        db.achievementDao().unlock(code)
    }

    suspend fun clearHistory() = db.matchHistoryDao().clearAll()

    suspend fun deleteHistoryItem(id: Long) = db.matchHistoryDao().deleteById(id)

    suspend fun saveSession(session: SavedGameSessionEntity) = db.savedGameSessionDao().save(session)

    suspend fun getSavedSession(gameId: String): SavedGameSessionEntity? =
        db.savedGameSessionDao().getByGameId(gameId)

    suspend fun deleteSession(gameId: String) = db.savedGameSessionDao().delete(gameId)

    suspend fun saveCustomPreset(preset: CustomPresetEntity): Long {
        val id = db.customPresetDao().insert(preset)
        db.achievementDao().unlock("studio_creator")
        return id
    }

    suspend fun updateCustomPreset(preset: CustomPresetEntity) = db.customPresetDao().update(preset)

    suspend fun deleteCustomPreset(preset: CustomPresetEntity) = db.customPresetDao().delete(preset)

    suspend fun saveTournament(tournament: TournamentEntity): Long = db.tournamentDao().insert(tournament)

    suspend fun updateTournament(tournament: TournamentEntity) {
        db.tournamentDao().update(tournament)
        if (tournament.championName.isNotBlank()) {
            db.achievementDao().unlock("tournament_champ")
        }
    }

    suspend fun deleteTournament(tournament: TournamentEntity) = db.tournamentDao().delete(tournament)

    fun computeStats(history: List<MatchHistoryEntity>): GameStatsSummary {
        val total = history.size
        val wins = history.count { it.result == "WIN" || it.result == "LOCAL_P1" }
        val losses = history.count { it.result == "LOSS" || it.result == "LOCAL_P2" }
        val draws = history.count { it.result == "DRAW" }
        val rate = if (total > 0) (wins * 100) / total else 0
        return GameStatsSummary(
            totalPlayed = total,
            wins = wins,
            losses = losses,
            draws = draws,
            winRatePercent = rate,
            carromPlayed = history.count { it.gameId == "carrom" },
            carromWins = history.count { it.gameId == "carrom" && (it.result == "WIN" || it.result == "LOCAL_P1") },
            chessPlayed = history.count { it.gameId == "chess" },
            chessWins = history.count { it.gameId == "chess" && (it.result == "WIN" || it.result == "LOCAL_P1") },
            sixteenGutiPlayed = history.count { it.gameId == "sixteen_guti" },
            sixteenGutiWins = history.count { it.gameId == "sixteen_guti" && (it.result == "WIN" || it.result == "LOCAL_P1") }
        )
    }

    /** Export local profiles, history, and achievements as validated JSON string. */
    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("schema", "prachurjo_games_backup_v1")
        root.put("exportedAt", System.currentTimeMillis())

        val profilesArr = JSONArray()
        db.playerProfileDao().getAllOnce().forEach { p ->
            profilesArr.put(JSONObject().apply {
                put("name", p.name)
                put("avatarKey", p.avatarKey)
                put("frameStyle", p.frameStyle)
                put("profileBannerColor", p.profileBannerColor)
                put("title", p.title)
            })
        }
        root.put("profiles", profilesArr)

        val historyArr = JSONArray()
        db.matchHistoryDao().getAllOnce().forEach { h ->
            historyArr.put(JSONObject().apply {
                put("profileId", h.profileId)
                put("gameId", h.gameId)
                put("mode", h.mode)
                put("playerOneName", h.playerOneName)
                put("playerTwoName", h.playerTwoName)
                put("result", h.result)
                put("scoreSummary", h.scoreSummary)
                put("movesCount", h.movesCount)
                put("durationSeconds", h.durationSeconds)
                put("replayData", h.replayData)
                put("timestamp", h.timestamp)
            })
        }
        root.put("history", historyArr)

        val achArr = JSONArray()
        db.achievementDao().getAllOnce().filter { it.unlocked }.forEach { a ->
            achArr.put(JSONObject().apply {
                put("code", a.code)
                put("unlockedAt", a.unlockedAt)
            })
        }
        root.put("achievements", achArr)
        return root.toString(2)
    }

    /** Validate and import a local JSON backup safely. */
    suspend fun importBackupJson(rawJson: String): Result<String> {
        return runCatching {
            val root = JSONObject(rawJson)
            require(root.optString("schema") == "prachurjo_games_backup_v1") {
                "Unsupported or invalid Prachurjo Games backup file."
            }
            var importedHistory = 0
            val historyArr = root.optJSONArray("history") ?: JSONArray()
            for (i in 0 until historyArr.length()) {
                val obj = historyArr.getJSONObject(i)
                val gameId = obj.optString("gameId")
                if (gameId in setOf("carrom", "chess", "sixteen_guti")) {
                    db.matchHistoryDao().insert(
                        MatchHistoryEntity(
                            profileId = obj.optLong("profileId", 1L),
                            gameId = gameId,
                            mode = obj.optString("mode", "Local"),
                            playerOneName = obj.optString("playerOneName", "Player 1"),
                            playerTwoName = obj.optString("playerTwoName", "Player 2"),
                            result = obj.optString("result", "DRAW"),
                            scoreSummary = obj.optString("scoreSummary", ""),
                            movesCount = obj.optInt("movesCount", 0),
                            durationSeconds = obj.optInt("durationSeconds", 0),
                            replayData = obj.optString("replayData", ""),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                    importedHistory++
                }
            }
            val achArr = root.optJSONArray("achievements") ?: JSONArray()
            for (i in 0 until achArr.length()) {
                val obj = achArr.getJSONObject(i)
                val code = obj.optString("code")
                if (code.isNotBlank()) {
                    db.achievementDao().unlock(code, obj.optLong("unlockedAt", System.currentTimeMillis()))
                }
            }
            "Restored $importedHistory match records successfully."
        }
    }
}

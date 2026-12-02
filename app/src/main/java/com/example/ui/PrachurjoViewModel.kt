package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.SoundEngine
import com.example.core.database.AchievementEntity
import com.example.core.database.CustomPresetEntity
import com.example.core.database.FavoriteGameEntity
import com.example.core.database.GameStatsSummary
import com.example.core.database.MatchHistoryEntity
import com.example.core.database.PlayerProfileEntity
import com.example.core.database.PrachurjoDatabase
import com.example.core.database.PrachurjoRepository
import com.example.core.database.SavedGameSessionEntity
import com.example.core.database.TournamentEntity
import com.example.core.datastore.PreferencesManager
import com.example.core.datastore.StudioPreferences
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.ThemeCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PrachurjoAppState(
    val prefs: StudioPreferences = StudioPreferences(),
    val activeTheme: AppThemePreset = ThemeCatalog.defaultTheme,
    val profiles: List<PlayerProfileEntity> = emptyList(),
    val activeProfile: PlayerProfileEntity? = null,
    val matchHistory: List<MatchHistoryEntity> = emptyList(),
    val stats: GameStatsSummary = GameStatsSummary(),
    val achievements: List<AchievementEntity> = emptyList(),
    val favoriteGameIds: Set<String> = emptySet(),
    val customPresets: List<CustomPresetEntity> = emptyList(),
    val savedSessions: List<SavedGameSessionEntity> = emptyList(),
    val tournaments: List<TournamentEntity> = emptyList()
)

class PrachurjoViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PrachurjoDatabase.getInstance(application)
    val repository = PrachurjoRepository(database)
    val prefsManager = PreferencesManager(application)
    val soundEngine = SoundEngine(application)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val appState: StateFlow<PrachurjoAppState> = combine(
        prefsManager.preferencesFlow,
        repository.profiles,
        repository.matchHistory,
        repository.achievements,
        combine(
            repository.favorites,
            repository.customPresets,
            repository.savedSessions,
            repository.tournaments
        ) { favs, presets, sessions, tours ->
            Quadruple(favs, presets, sessions, tours)
        }
    ) { prefs, profiles, history, achievements, extra ->
        soundEngine.updatePreferences(prefs)
        val activeProfile = profiles.firstOrNull { it.id == prefs.activeProfileId } ?: profiles.firstOrNull()
        val profileHistory = if (activeProfile != null) history.filter { it.profileId == activeProfile.id } else history
        PrachurjoAppState(
            prefs = prefs,
            activeTheme = ThemeCatalog.findById(prefs.activeThemeId),
            profiles = profiles,
            activeProfile = activeProfile,
            matchHistory = history,
            stats = repository.computeStats(profileHistory),
            achievements = achievements,
            favoriteGameIds = extra.first.map { it.gameId }.toSet(),
            customPresets = extra.second,
            savedSessions = extra.third,
            tournaments = extra.fourth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrachurjoAppState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun updatePrefs(transform: (StudioPreferences) -> StudioPreferences) {
        viewModelScope.launch {
            prefsManager.update(transform)
        }
    }

    fun resetCustomization() {
        viewModelScope.launch {
            prefsManager.resetAllCustomization()
            soundEngine.play("ui_reset")
            showMessage("Customization restored to Premium White defaults.")
        }
    }

    fun toggleFavoriteGame(gameId: String) {
        viewModelScope.launch {
            val isFav = gameId in appState.value.favoriteGameIds
            repository.toggleFavorite(gameId, isFav)
            soundEngine.play("ui_favorite")
        }
    }

    fun recordMatchResult(
        gameId: String,
        mode: String,
        result: String,
        scoreSummary: String,
        movesCount: Int,
        durationSec: Int,
        replayData: String
    ) {
        viewModelScope.launch {
            val active = appState.value.activeProfile
            val profileId = active?.id ?: 1L
            val p1Name = active?.name ?: "Player 1"
            val p2Name = if (mode.contains("AI")) "Prachurjo AI" else "Player 2"
            repository.recordMatch(
                profileId = profileId,
                gameId = gameId,
                mode = mode,
                playerOneName = p1Name,
                playerTwoName = p2Name,
                result = result,
                scoreSummary = scoreSummary,
                movesCount = movesCount,
                durationSeconds = durationSec,
                replayData = replayData
            )
            repository.deleteSession(gameId)
        }
    }

    fun unlockAchievement(code: String) {
        viewModelScope.launch {
            repository.unlockVerifiedAchievement(code)
            soundEngine.play("ui_achievement")
        }
    }

    fun saveSession(gameId: String, mode: String, difficulty: String, summary: String, payload: String) {
        viewModelScope.launch {
            repository.saveSession(
                SavedGameSessionEntity(
                    gameId = gameId,
                    mode = mode,
                    difficulty = difficulty,
                    summary = summary,
                    statePayload = payload
                )
            )
            showMessage("Match progress saved locally.")
        }
    }

    fun createProfile(name: String, avatarKey: String = "knight_crest", frameStyle: String = "Royal Blue") {
        viewModelScope.launch {
            val id = repository.addProfile(name, avatarKey, frameStyle)
            prefsManager.update { it.copy(activeProfileId = id) }
            soundEngine.play("ui_save")
            showMessage("Profile '$name' created and activated.")
        }
    }

    fun updateProfile(profile: PlayerProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            soundEngine.play("ui_save")
        }
    }

    fun selectProfile(profileId: Long) {
        viewModelScope.launch {
            prefsManager.update { it.copy(activeProfileId = profileId) }
            soundEngine.play("ui_tap")
        }
    }

    fun deleteProfile(profile: PlayerProfileEntity) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            showMessage("Profile removed.")
        }
    }

    fun saveCurrentAsCustomPreset(name: String) {
        viewModelScope.launch {
            val p = appState.value.prefs
            repository.saveCustomPreset(
                CustomPresetEntity(
                    name = name.trim().ifEmpty { "My Studio Design" },
                    themeId = p.activeThemeId,
                    boardMaterialId = p.boardMaterialId,
                    lightingPresetId = p.lightingPresetId,
                    virtualRoomId = p.virtualRoomId,
                    soundPackId = p.soundPackId
                )
            )
            soundEngine.play("ui_save")
            showMessage("Saved custom design '$name'.")
        }
    }

    fun applyCustomPreset(preset: CustomPresetEntity) {
        viewModelScope.launch {
            prefsManager.update {
                it.copy(
                    activeThemeId = preset.themeId,
                    boardMaterialId = preset.boardMaterialId,
                    lightingPresetId = preset.lightingPresetId,
                    virtualRoomId = preset.virtualRoomId,
                    soundPackId = preset.soundPackId
                )
            }
            soundEngine.play("ui_favorite")
            showMessage("Applied '${preset.name}'.")
        }
    }

    fun duplicateCustomPreset(preset: CustomPresetEntity) {
        viewModelScope.launch {
            repository.saveCustomPreset(preset.copy(id = 0, name = "${preset.name} Copy", updatedAt = System.currentTimeMillis()))
            soundEngine.play("ui_save")
        }
    }

    fun toggleFavoritePreset(preset: CustomPresetEntity) {
        viewModelScope.launch {
            repository.updateCustomPreset(preset.copy(isFavorite = !preset.isFavorite))
            soundEngine.play("ui_favorite")
        }
    }

    fun renameCustomPreset(preset: CustomPresetEntity, newName: String) {
        viewModelScope.launch {
            if (newName.isNotBlank()) {
                repository.updateCustomPreset(preset.copy(name = newName.trim(), updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun deleteCustomPreset(preset: CustomPresetEntity) {
        viewModelScope.launch {
            repository.deleteCustomPreset(preset)
            soundEngine.play("ui_reset")
        }
    }

    fun markDailyChallengeComplete(key: String) {
        viewModelScope.launch {
            prefsManager.update { it.copy(completedDailyChallenges = it.completedDailyChallenges + key) }
            soundEngine.play("ui_achievement")
        }
    }

    fun createLocalTournament(name: String, gameId: String, players: List<String>) {
        viewModelScope.launch {
            val clean = players.mapIndexed { idx, p -> p.trim().ifEmpty { "Player ${idx + 1}" } }
            val p1 = clean.getOrElse(0) { "Player 1" }
            val p2 = clean.getOrElse(1) { "Player 2" }
            val p3 = clean.getOrElse(2) { "Player 3" }
            val p4 = clean.getOrElse(3) { "Player 4" }
            // Semifinal 1 | Semifinal 2 | Final (stored cleanly as pipe-separated records)
            val bracketState = "$p1,$p2,|$p3,$p4,|,,"
            repository.saveTournament(
                TournamentEntity(
                    name = name.trim().ifEmpty { "Local Cup" },
                    gameId = gameId,
                    playersCsv = clean.joinToString(","),
                    currentRound = 1,
                    matchesJson = bracketState
                )
            )
            soundEngine.play("ui_tournament")
            showMessage("Tournament created!")
        }
    }

    fun recordTournamentMatchWinner(tournament: TournamentEntity, matchIndex: Int, winnerName: String) {
        viewModelScope.launch {
            val slots = tournament.matchesJson.split("|").toMutableList()
            while (slots.size < 3) slots.add(",,")
            val cur = slots[matchIndex].split(",").toMutableList()
            while (cur.size < 3) cur.add("")
            cur[2] = winnerName
            slots[matchIndex] = cur.joinToString(",")

            // Propagate semifinal winners into Final slot (index 2)
            val finalParts = slots[2].split(",").toMutableList()
            while (finalParts.size < 3) finalParts.add("")
            if (matchIndex == 0) finalParts[0] = winnerName
            if (matchIndex == 1) finalParts[1] = winnerName
            slots[2] = finalParts.joinToString(",")

            val champion = if (matchIndex == 2) winnerName else tournament.championName
            val nextRound = if (champion.isNotBlank()) 3 else if (finalParts[0].isNotBlank() && finalParts[1].isNotBlank()) 2 else 1

            repository.updateTournament(
                tournament.copy(
                    currentRound = nextRound,
                    matchesJson = slots.joinToString("|"),
                    championName = champion
                )
            )
            soundEngine.play("ui_tournament")
        }
    }

    fun deleteTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            soundEngine.play("ui_reset")
            showMessage("Match history cleared.")
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(json)
            result.onSuccess { showMessage(it) }
                .onFailure { showMessage("Backup error: ${it.message}") }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

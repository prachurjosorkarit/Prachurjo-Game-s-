package com.example.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarKey: String = "knight_crest",
    val avatarPhotoUri: String = "",
    val frameStyle: String = "Royal Blue",
    val profileBannerColor: Long = 0xFF2563EB,
    val title: String = "Rising Strategist",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val gameId: String,
    val mode: String,
    val playerOneName: String,
    val playerTwoName: String,
    val result: String, // "WIN", "LOSS", "DRAW", "LOCAL_P1", "LOCAL_P2"
    val scoreSummary: String,
    val movesCount: Int,
    val durationSeconds: Int,
    val replayData: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val code: String,
    val title: String,
    val description: String,
    val gameId: String, // "all", "carrom", "chess", "sixteen_guti"
    val unlocked: Boolean = false,
    val unlockedAt: Long = 0L
)

@Entity(tableName = "favorite_games")
data class FavoriteGameEntity(
    @PrimaryKey val gameId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_presets")
data class CustomPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val themeId: String,
    val boardMaterialId: String,
    val lightingPresetId: String,
    val virtualRoomId: String,
    val soundPackId: String,
    val isFavorite: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_game_sessions")
data class SavedGameSessionEntity(
    @PrimaryKey val gameId: String,
    val mode: String,
    val difficulty: String,
    val summary: String,
    val statePayload: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gameId: String,
    val playersCsv: String,
    val currentRound: Int,
    val matchesJson: String,
    val championName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM player_profiles ORDER BY id ASC")
    suspend fun getAllOnce(): List<PlayerProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: PlayerProfileEntity): Long

    @Update
    suspend fun update(profile: PlayerProfileEntity)

    @Delete
    suspend fun delete(profile: PlayerProfileEntity)
}

@Dao
interface MatchHistoryDao {
    @Query("SELECT * FROM match_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MatchHistoryEntity>>

    @Query("SELECT * FROM match_history WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun observeForProfile(profileId: Long): Flow<List<MatchHistoryEntity>>

    @Query("SELECT * FROM match_history ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<MatchHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: MatchHistoryEntity): Long

    @Query("DELETE FROM match_history")
    suspend fun clearAll()

    @Query("DELETE FROM match_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY unlocked DESC, code ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<AchievementEntity>)

    @Query("UPDATE achievements SET unlocked = 1, unlockedAt = :timestamp WHERE code = :code AND unlocked = 0")
    suspend fun unlock(code: String, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface FavoriteGameDao {
    @Query("SELECT * FROM favorite_games ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<FavoriteGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteGameEntity)

    @Query("DELETE FROM favorite_games WHERE gameId = :gameId")
    suspend fun remove(gameId: String)
}

@Dao
interface CustomPresetDao {
    @Query("SELECT * FROM custom_presets ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeAll(): Flow<List<CustomPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preset: CustomPresetEntity): Long

    @Update
    suspend fun update(preset: CustomPresetEntity)

    @Delete
    suspend fun delete(preset: CustomPresetEntity)
}

@Dao
interface SavedGameSessionDao {
    @Query("SELECT * FROM saved_game_sessions ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SavedGameSessionEntity>>

    @Query("SELECT * FROM saved_game_sessions WHERE gameId = :gameId LIMIT 1")
    suspend fun getByGameId(gameId: String): SavedGameSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(session: SavedGameSessionEntity)

    @Query("DELETE FROM saved_game_sessions WHERE gameId = :gameId")
    suspend fun delete(gameId: String)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TournamentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tournament: TournamentEntity): Long

    @Update
    suspend fun update(tournament: TournamentEntity)

    @Delete
    suspend fun delete(tournament: TournamentEntity)
}

@Database(
    entities = [
        PlayerProfileEntity::class,
        MatchHistoryEntity::class,
        AchievementEntity::class,
        FavoriteGameEntity::class,
        CustomPresetEntity::class,
        SavedGameSessionEntity::class,
        TournamentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PrachurjoDatabase : RoomDatabase() {
    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun matchHistoryDao(): MatchHistoryDao
    abstract fun achievementDao(): AchievementDao
    abstract fun favoriteGameDao(): FavoriteGameDao
    abstract fun customPresetDao(): CustomPresetDao
    abstract fun savedGameSessionDao(): SavedGameSessionDao
    abstract fun tournamentDao(): TournamentDao

    companion object {
        @Volatile
        private var INSTANCE: PrachurjoDatabase? = null

        fun getInstance(context: Context): PrachurjoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PrachurjoDatabase::class.java,
                    "prachurjo_games.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

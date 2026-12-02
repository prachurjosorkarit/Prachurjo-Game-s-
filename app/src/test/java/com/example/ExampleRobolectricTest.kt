package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.database.PrachurjoDatabase
import com.example.core.database.PrachurjoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appBrandingStringsMatchPrachurjoGames() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Prachurjo Games", context.getString(R.string.app_name))
        assertEquals("Play Beyond Imagination.", context.getString(R.string.app_tagline))
        assertEquals("Prachurjo Sorkar Porosh", context.getString(R.string.developer_name))
    }

    @Test
    fun offlineRoomDatabasePersistsProfilesHistoryAchievementsAndBackupJson() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PrachurjoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = PrachurjoRepository(db)
            repo.ensureSeeded()

            val profiles = repo.profiles.first()
            assertTrue("Default local profile should be seeded", profiles.isNotEmpty())

            repo.recordMatch(
                profileId = profiles.first().id,
                gameId = "chess",
                mode = "Player vs AI",
                playerOneName = "Prachurjo",
                playerTwoName = "AI",
                result = "WIN",
                scoreSummary = "Checkmate — White Wins!",
                movesCount = 14,
                durationSeconds = 95,
                replayData = "e4 e5 Qh5 Nc6 Bc4 Nf6 Qxf7#"
            )

            val history = repo.matchHistory.first()
            assertEquals(1, history.size)
            val stats = repo.computeStats(history)
            assertEquals(1, stats.totalPlayed)
            assertEquals(1, stats.chessWins)
            assertEquals(100, stats.winRatePercent)

            val achievements = repo.achievements.first()
            assertTrue(achievements.first { it.code == "first_match" }.unlocked)
            assertTrue(achievements.first { it.code == "chess_first_win" }.unlocked)

            // Verify Backup JSON export & validated import
            val exported = repo.exportBackupJson()
            assertTrue(exported.contains("prachurjo_games_backup_v1"))
            val badImport = repo.importBackupJson("""{"schema":"invalid"}""")
            assertTrue(badImport.isFailure)
        } finally {
            db.close()
        }
    }
}

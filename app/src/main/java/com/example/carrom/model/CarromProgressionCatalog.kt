package com.example.carrom.model

import androidx.compose.ui.graphics.Color

data class SpinSlice(
    val id: String,
    val label: String,
    val subLabel: String,
    val coins: Int = 0,
    val diamonds: Int = 0,
    val xp: Int = 0,
    val accentColor: Color,
    val isJackpot: Boolean = false,
)

data class DailyMissionSpec(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int,
    val rewardDiamonds: Int = 5,
    val rewardXp: Int,
    val progressSelector: (CareerProfile) -> Int,
)

data class AchievementSpec(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int,
    val rewardDiamonds: Int = 10,
    val rewardXp: Int,
    val progressSelector: (CareerProfile) -> Int,
)

data class MatchHistoryEntry(
    val modeLabel: String,
    val opponentLabel: String,
    val won: Boolean,
    val scoreSummary: String,
    val coinsEarned: Int,
    val timestampMs: Long,
)

object CarromProgressionCatalog {

    const val MAX_STRIKER_LEVEL = 5
    const val FREE_SPINS_PER_DAY = 3
    const val EXTRA_SPIN_COST = 200

    fun strikerUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 800
        2 -> 1_800
        3 -> 3_500
        4 -> 6_000
        else -> 0
    }

    fun levelBonus(level: Int): Int = (level.coerceIn(1, MAX_STRIKER_LEVEL) - 1)

    val spinSlices: List<SpinSlice> = listOf(
        SpinSlice("spin_500", "500", "COINS", coins = 500, accentColor = Color(0xFF0EA5E9)),
        SpinSlice("spin_15d", "15 💎", "DIAMONDS", diamonds = 15, accentColor = Color(0xFF10B981)),
        SpinSlice("spin_xp500", "500 XP", "RANK UP", coins = 400, xp = 500, accentColor = Color(0xFF8B5CF6)),
        SpinSlice("spin_3000", "3,000", "COINS", coins = 3_000, accentColor = Color(0xFFF59E0B)),
        SpinSlice("spin_30d", "30 💎", "DIAMONDS", diamonds = 30, accentColor = Color(0xFF06B6D4)),
        SpinSlice("spin_7500", "7,500", "GOLD", coins = 7_500, accentColor = Color(0xFFEC4899)),
        SpinSlice("spin_xp1000", "1K XP", "BONUS", coins = 1_200, diamonds = 10, xp = 1_000, accentColor = Color(0xFF6366F1)),
        SpinSlice("spin_jackpot", "25K+50💎", "JACKPOT", coins = 25_000, diamonds = 50, xp = 400, accentColor = Color(0xFFE11D48), isJackpot = true),
    )

    val dailyMissions: List<DailyMissionSpec> = listOf(
        DailyMissionSpec("dm_pot_8", "Sharp Shooter", "Pocket 8 coins today across any mode", 8, 1_200, 6, 120) { it.dailyCoinsPotted },
        DailyMissionSpec("dm_win_2", "Club Victor", "Win 2 matches today", 2, 2_500, 12, 250) { it.dailyMatchesWon },
        DailyMissionSpec("dm_queen_1", "Queen Collector", "Cover the Red Queen once today", 1, 2_000, 10, 200) { it.dailyQueensCovered },
        DailyMissionSpec("dm_play_3", "Table Regular", "Complete 3 matches today", 3, 1_500, 8, 150) { it.dailyMatchesPlayed },
    )

    // Includes all 10 mandated Achievements + Club Milestones with Coin & Diamond rewards!
    val achievements: List<AchievementSpec> = listOf(
        AchievementSpec("ach_first_victory", "First Victory", "Win your very first Carrom match", 1, 500, 10, 100) { it.matchesWon },
        AchievementSpec("ach_perfect_shot", "Perfect Shot", "Pocket multiple coins or Queen cover in one shot", 1, 750, 12, 120) { it.perfectShots },
        AchievementSpec("ach_queen_master", "Queen Master", "Cover the Red Queen 10 times", 10, 4_500, 35, 450) { it.queensCovered },
        AchievementSpec("ach_10_wins", "10 Wins", "Win 10 total matches", 10, 2_500, 20, 300) { it.matchesWon },
        AchievementSpec("ach_50_wins", "50 Wins", "Win 50 total matches", 50, 8_000, 60, 750) { it.matchesWon },
        AchievementSpec("ach_100_wins", "100 Wins", "Win 100 total matches", 100, 20_000, 150, 1500) { it.matchesWon },
        AchievementSpec("ach_tournament_champ", "Tournament Champion", "Win any Offline Tournament Cup", 1, 2_500, 30, 300) { it.wonTrophies.size },
        AchievementSpec("ach_trick_shot_master", "Trick Shot Master", "Clear 5 Trick-Shot precision puzzles", 5, 3_000, 30, 350) { it.completedChallenges.size },
        AchievementSpec("ach_expert_player", "Expert Player", "Defeat the Expert AI in a match", 1, 3_500, 35, 400) { it.aiWinsMap["expert"] ?: 0 },
        AchievementSpec("ach_master_player", "Master Player", "Defeat the Master AI in a match", 1, 6_000, 65, 650) { it.aiWinsMap["master"] ?: 0 },
        AchievementSpec("ach_50_coins", "Coin Striker", "Pocket 50 career coins", 50, 1_200, 10, 150) { it.totalPucksPotted },
        AchievementSpec("ach_streak_5", "Hot Hand", "Reach a 5-match winning streak", 5, 3_000, 25, 300) { it.bestWinStreak },
        AchievementSpec("ach_cup_all", "Grand Champion", "Win all 6 Championship Cups", 6, 15_000, 120, 1_200) { it.wonTrophies.size },
        AchievementSpec("ach_vault_15", "Luxury Collector", "Own 15 total Carrom Vault items", 15, 3_000, 25, 350) {
            it.ownedBoards.size + it.ownedStrikers.size + it.ownedPuckSets.size + it.ownedTrails.size + it.ownedBackgrounds.size
        },
        AchievementSpec("ach_striker_max", "Master Craftsman", "Upgrade any striker to Level 5", 5, 4_000, 40, 400) {
            it.strikerLevels.values.maxOrNull() ?: 1
        },
    )
}

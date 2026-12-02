package com.example.carrom.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.carrom.model.AiDifficulty
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromProgressionCatalog
import com.example.carrom.model.CarromRuleSet
import com.example.carrom.model.CarromStrings
import com.example.carrom.model.CustomMatchConfig
import com.example.carrom.model.MultiplayerType
import com.example.carrom.model.PracticeSubMode
import com.example.carrom.ui.components.AchievementsDialog
import com.example.carrom.ui.components.CareerModeDialog
import com.example.carrom.ui.components.CarromMiniPreviewBoard
import com.example.carrom.ui.components.CustomMatchDialog
import com.example.carrom.ui.components.FourPlayerSetupDialog
import com.example.carrom.ui.components.PlayerAvatarBadge
import com.example.carrom.ui.components.ShopAndWalletDialog
import com.example.carrom.ui.components.StatisticsAndLeaderboardDialog
import com.example.carrom.ui.components.TutorialAndRulesDialog
import com.example.carrom.ui.components.goldShimmerSweep
import com.example.carrom.ui.components.springPressable
import com.example.carrom.ui.components.staggeredEntrance
import androidx.compose.material.icons.filled.Apps
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface
import com.example.games.arcade.ArcadeCatalog
import com.example.games.arcade.ArcadeGameSpec
import com.example.games.classic.MiniGamePreviewCanvas
import com.example.games.classic.OfflineBonusGame

@Composable
fun LobbyScreen(
    career: CareerProfile,
    canClaimDailyBonus: Boolean,
    freeSpinsLeft: Int,
    claimableMissionsCount: Int,
    onClaimDailyBonus: () -> Unit,
    onOpenLuckySpin: () -> Unit,
    onOpenDailyMissions: () -> Unit,
    onOpenRedeemCodes: () -> Unit,
    onOpenAvatarPicker: () -> Unit,
    onCycleTheme: () -> Unit,
    onResumeSavedMatch: () -> Boolean,
    onStartClassic: (AiDifficulty) -> Boolean,
    onStartFreestyle: (AiDifficulty) -> Boolean,
    onStartDiscPool: (AiDifficulty) -> Boolean,
    onStartPointMode: (Int, AiDifficulty) -> Boolean,
    onStartTimeAttack: () -> Unit,
    onStartTargetChallenge: () -> Unit,
    onStartTrickShot: (String) -> Unit,
    onStartPractice: (PracticeSubMode) -> Unit,
    onStartQueenChallenge: () -> Unit,
    onStartSurvival: () -> Unit,
    onStartCareerStage: (Int) -> Unit,
    onStartCustomMatch: (CustomMatchConfig) -> Unit,
    onStartGoldenShot: () -> Unit,
    onStartTwoPlayer: (String, String, CarromRuleSet) -> Unit,
    onStartPassAndPlay: (String, String, CarromRuleSet, Boolean) -> Unit,
    onStartThreePlayer: (String, String, String) -> Unit,
    onStartFourPlayer: (String, String, String, String, CarromRuleSet, Boolean) -> Unit,
    onStartAiVsAi: (AiDifficulty, AiDifficulty) -> Unit,
    onStartTournamentCup: (String) -> Boolean,
    onPurchaseShopBundle: (String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onOpenBonusGame: (OfflineBonusGame) -> Unit = {},
    onOpenArcadeHub: () -> Unit = {},
    onOpenArcadeGame: (ArcadeGameSpec) -> Unit = {},
) {
    val isBn = career.isBangla
    val equippedBoard = remember(career.equippedBoardId, career.customBoardEnabled, career.customBoardSurfaceHex, career.customBoardFrameHex, career.customBoardAccentHex) {
        CarromCatalog.effectiveBoard(career)
    }
    val equippedStriker = remember(career.equippedStrikerId) { CarromCatalog.strikerById(career.equippedStrikerId) }
    val equippedPucks = remember(career.equippedPuckSetId) { CarromCatalog.puckSetById(career.equippedPuckSetId) }
    val (rankTitle, nextXp) = remember(career.xp) { CarromCatalog.rankTitleForXp(career.xp) }

    val claimableAchievementsCount = remember(career) {
        CarromProgressionCatalog.achievements.count { a ->
            a.id !in career.claimedAchievements && a.progressSelector(career) >= a.target
        }
    }

    // Mode dialogs
    var aiRuleSelection by remember { mutableStateOf<CarromRuleSet?>(null) }
    var showPointModeDialog by remember { mutableStateOf(false) }
    var showTrickShotDialog by remember { mutableStateOf(false) }
    var showCareerDialog by remember { mutableStateOf(false) }
    var showCustomMatchDialog by remember { mutableStateOf(false) }
    var showPassPlayDialog by remember { mutableStateOf<Boolean?>(null) } // true=Pass&Play flip, false=2P standard
    var showThreePlayerDialog by remember { mutableStateOf(false) }
    var showFourPlayerTeam by remember { mutableStateOf<Boolean?>(null) } // true=2v2 team, false=4P FFA
    var showAiVsAiDialog by remember { mutableStateOf(false) }
    var showShopDialog by remember { mutableStateOf(false) }
    var showStatsTab by remember { mutableStateOf<Int?>(null) } // 0=Stats, 1=Leaderboard
    var showAchievementsDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // =================================================================
            // SECTION 1: PLAYER PROFILE
            // =================================================================
            item(key = "sec_1_profile") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(0)
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .goldShimmerSweep()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secProfile(isBn))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PlayerAvatarBadge(
                            career = career,
                            size = 56.dp,
                            onClick = onOpenAvatarPicker,
                            modifier = Modifier.testTag("home_player_avatar"),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = career.playerName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CarromColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(color = CarromColors.Gold.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "LV.${career.playerLevel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.GoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(14.dp))
                                Text(rankTitle, style = MaterialTheme.typography.labelMedium, color = CarromColors.Gold)
                                if (career.currentWinStreak > 0) {
                                    Text("•", color = CarromColors.TextMuted)
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(14.dp))
                                    Text("${career.currentWinStreak}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Amber)
                                }
                            }
                            // Compact XP Progress Bar
                            val xpFrac = (career.xp.toFloat() / nextXp.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(999.dp)).background(CarromColors.BgMid)) {
                                    Box(modifier = Modifier.fillMaxWidth(xpFrac).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(CarromColors.Gold))
                                }
                                Text("${career.xp} XP", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextMuted)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CarromColors.SurfaceElevated)
                                .border(1.dp, CarromColors.BorderGold, CircleShape)
                                .springPressable(onClick = onCycleTheme)
                                .testTag("lobby_theme_cycle_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.ColorLens, contentDescription = "Switch Theme", tint = CarromColors.GoldBright, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 2: COINS & DIAMONDS (DUAL CURRENCY + DAILY REWARDS)
            // =================================================================
            item(key = "sec_2_wallet") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(1)
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secWallet(isBn))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Coins Pill
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CarromColors.SurfaceCard)
                                .border(1.dp, CarromColors.Amber.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .clickable { showShopDialog = true }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                if (career.unlimitedCoins) Icons.Default.AllInclusive else Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = CarromColors.Amber,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(if (isBn) "কয়েন" else "COINS", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                                Text(career.formattedCoins, style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.Amber, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        // Diamonds Pill
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CarromColors.SurfaceCard)
                                .border(1.dp, CarromColors.Sky.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .clickable { showShopDialog = true }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.Diamond, contentDescription = "Diamonds", tint = CarromColors.Sky, modifier = Modifier.size(22.dp))
                            Column {
                                Text(if (isBn) "ডায়মন্ড" else "DIAMONDS", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                                Text(career.formattedDiamonds, style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.Sky, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    // Daily Login Bonus + Lucky Spin + Daily Missions strip
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickRewardPill(
                            icon = Icons.Default.CardGiftcard,
                            label = if (canClaimDailyBonus) (if (isBn) "ডেইলি বোনাস" else "Daily Bonus") else "Day ${career.dailyLoginStreak.coerceAtLeast(1)} ✓",
                            accent = if (canClaimDailyBonus) CarromColors.Emerald else CarromColors.TextMuted,
                            modifier = Modifier.weight(1f).testTag("lobby_daily_bonus_button"),
                            onClick = onClaimDailyBonus,
                        )
                        QuickRewardPill(
                            icon = Icons.Default.Casino,
                            label = if (freeSpinsLeft > 0) "Spin ($freeSpinsLeft)" else "Lucky Spin",
                            accent = CarromColors.Amber,
                            modifier = Modifier.weight(1f).testTag("lobby_lucky_spin_button"),
                            onClick = onOpenLuckySpin,
                        )
                        QuickRewardPill(
                            icon = Icons.Default.TaskAlt,
                            label = if (claimableMissionsCount > 0) "Quests ($claimableMissionsCount)" else "Missions",
                            accent = CarromColors.Sky,
                            modifier = Modifier.weight(1f).testTag("lobby_missions_button"),
                            onClick = onOpenDailyMissions,
                        )
                    }
                }
            }

            // =================================================================
            // SECTION 3: QUICK PLAY (HERO CARD + RESUME SAVED MATCH)
            // =================================================================
            item(key = "sec_3_quickplay") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(2)
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secQuickPlay(isBn))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, CarromColors.BorderGold, RoundedCornerShape(16.dp)),
                        ) {
                            CarromMiniPreviewBoard(
                                board = equippedBoard,
                                striker = equippedStriker,
                                puckSet = equippedPucks,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isBn) "ক্যারম প্রো অফলাইন" else "Instant Carrom Match",
                                style = MaterialTheme.typography.titleMedium,
                                color = CarromColors.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "${equippedBoard.name} • ${equippedStriker.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onStartClassic(AiDifficulty.MEDIUM) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                                    modifier = Modifier.weight(1f).height(44.dp).testTag("quick_play_button"),
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isBn) "খেলুন" else "PLAY NOW", fontWeight = FontWeight.ExtraBold)
                                }
                                OutlinedButton(
                                    onClick = onStartGoldenShot,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(44.dp).testTag("quick_golden_shot"),
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = "Golden Shot", tint = CarromColors.Amber, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (career.savedMatchJson.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarromColors.Emerald.copy(alpha = 0.18f))
                                .border(1.dp, CarromColors.Emerald, RoundedCornerShape(12.dp))
                                .clickable { onResumeSavedMatch() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Restore, contentDescription = null, tint = CarromColors.Emerald)
                                Text(if (isBn) "আগের ম্যাচ আবার শুরু করুন" else "Resume Saved Match", style = MaterialTheme.typography.titleSmall, color = CarromColors.Emerald, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // =================================================================
            // FLAGSHIP SPOTLIGHT: LUDO ROYAL (4-DICE) & ROYAL CHESS (CLOCK+AI)
            // =================================================================
            item(key = "sec_flagship_ludo_chess") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(2)
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .goldShimmerSweep()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SectionTag(if (isBn) "লুডো ও দাবা স্পটলাইট (অফলাইন)" else "LUDO & CHESS SPOTLIGHT")
                            Text(
                                text = if (isBn) "৪-প্লেয়ার আলাদা ডাইস • চেস ক্লক • ৬ থিম ও কাস্টম কালার" else "Per-Player 4-Corner Dice • Live Chess Clock • 6 Board Themes",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                            )
                        }
                        Surface(
                            color = CarromColors.Emerald.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "100% OFFLINE",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                color = CarromColors.Emerald,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // LUDO ROYAL HERO TILE
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(CarromColors.Emerald.copy(alpha = 0.24f), CarromColors.SurfaceCard)
                                    )
                                )
                                .border(1.3.dp, CarromColors.Emerald.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .springPressable(onClick = { onOpenBonusGame(OfflineBonusGame.LUDO_ROYAL) })
                                .padding(12.dp)
                                .testTag("hero_ludo_royal"),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, CarromColors.Emerald.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                            ) {
                                MiniGamePreviewCanvas(
                                    game = OfflineBonusGame.LUDO_ROYAL,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Text(
                                text = if (isBn) "🎲 লুডো রয়্যাল" else "🎲 Ludo Royal",
                                style = MaterialTheme.typography.titleMedium,
                                color = CarromColors.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                            Text(
                                text = if (isBn) "১P-৪P • ডুয়াল কালার • ৪ ডাইস • ৬ স্কিন" else "1P-4P • Dual Color • 4 Dice • 6 Skins",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                color = CarromColors.Emerald,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (isBn) "লুডো খেলুন ▶" else "PLAY LUDO ▶",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF071B14),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(vertical = 7.dp).fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }

                        // ROYAL CHESS HERO TILE
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(CarromColors.Gold.copy(alpha = 0.24f), CarromColors.SurfaceCard)
                                    )
                                )
                                .border(1.3.dp, CarromColors.Gold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .springPressable(onClick = { onOpenBonusGame(OfflineBonusGame.ROYAL_CHESS) })
                                .padding(12.dp)
                                .testTag("hero_royal_chess"),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, CarromColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                            ) {
                                MiniGamePreviewCanvas(
                                    game = OfflineBonusGame.ROYAL_CHESS,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Text(
                                text = if (isBn) "♔ রয়্যাল দাবা" else "♔ Royal Chess",
                                style = MaterialTheme.typography.titleMedium,
                                color = CarromColors.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                            Text(
                                text = if (isBn) "AI/2P • চেস ক্লক • ৬ বোর্ড ও ৬ পিস" else "AI/2P • Chess Clock • 6 Boards & Sets",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                color = CarromColors.Gold,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (isBn) "দাবা খেলুন ▶" else "PLAY CHESS ▶",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CarromColors.OnAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(vertical = 7.dp).fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // 112+ OFFLINE ARCADE GAMES SHOWCASE
            // =================================================================
            item(key = "sec_arcade_100_plus") {
                val featuredArcade = remember {
                    listOf("m2048_classic", "snake_classic", "brick_neon", "sudoku_4x4", "rev_classic", "mines_classic", "duel_dice_royal", "ref_stroop")
                        .mapNotNull { id -> ArcadeCatalog.games.firstOrNull { it.id == id } }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(3)
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                            SectionTag(if (isBn) "১১২+ অফলাইন গেমস আর্কেড" else "112 OFFLINE GAMES ARCADE")
                            Text(
                                text = if (isBn) "২০৪৮, স্নেক, ব্রেকার, সুডোকু, মাইনসুইপার, ওথেলো ও আরও ১০০+ গেম!" else "2048, Snake, Brick Breaker, Sudoku, Mines, Othello, Reflex & more!",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                            )
                        }
                        Surface(
                            color = Color(0xFFA855F7).copy(alpha = 0.22f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.border(1.dp, Color(0xFFA855F7).copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                        ) {
                            Text(
                                text = "${ArcadeCatalog.games.size + 7} GAMES",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                color = Color(0xFFD8B4FE),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        featuredArcade.forEach { game ->
                            Column(
                                modifier = Modifier
                                    .width(126.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(game.accent.copy(alpha = 0.22f), CarromColors.SurfaceCard)
                                        )
                                    )
                                    .border(1.dp, game.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .springPressable(onClick = { onOpenArcadeGame(game) })
                                    .padding(10.dp)
                                    .testTag("home_arcade_${game.id}"),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "#${game.number}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = game.accent,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Surface(color = game.accent.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = game.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = game.accent,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = if (isBn) game.bnTitle else game.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CarromColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "+${game.rewardCoins}C • +${game.rewardDiamonds}💎",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = CarromColors.Amber,
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onOpenArcadeHub,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("home_open_112_arcade"),
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isBn) "সব ১১২+ অফলাইন গেমস দেখুন" else "EXPLORE ALL 112 OFFLINE GAMES",
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // =================================================================
            // BONUS SECTION: ALL 6 OFFLINE BOARD GAMES ARCADE (CHESS, LUDO, 16 BEADS, SNAKES, CHECKERS, CONNECT 4)
            // =================================================================
            item(key = "sec_bonus_chess_classics") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(3)
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SectionTag(if (isBn) "সব অফলাইন বোর্ড গেমস" else "ROYAL OFFLINE BOARD GAMES")
                            Text(
                                text = if (isBn) "অফিশিয়াল নিয়ম, স্মার্ট AI ও ২-৪ প্লেয়ার" else "Official rules • Animated boards • AI & Pass-Play",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextMuted,
                            )
                        }
                        Surface(
                            color = CarromColors.Gold.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = if (isBn) "৬টি বোর্ড গেম" else "6 CLASSICS",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                color = CarromColors.GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    val arcadeGames = listOf(
                        BonusGameSpec(
                            game = OfflineBonusGame.LUDO_ROYAL,
                            emoji = "🎲",
                            title = if (isBn) "লুডো রয়্যাল" else "Ludo Royal",
                            subtitle = if (isBn) "৪ ডাইস • ডুয়াল কালার • ৬ থিম" else "4-Corner Dice • 6 Themes",
                            badge = "1P-4P",
                            accent = CarromColors.Emerald,
                            tag = "bonus_game_ludo",
                        ),
                        BonusGameSpec(
                            game = OfflineBonusGame.ROYAL_CHESS,
                            emoji = "♔",
                            title = if (isBn) "রয়্যাল দাবা" else "Royal Chess",
                            subtitle = if (isBn) "চেস ক্লক • ৬ বোর্ড • ৬ পিস" else "Chess Clock • 6 Boards",
                            badge = "AI / 2P",
                            accent = CarromColors.Gold,
                            tag = "bonus_game_chess",
                        ),
                        BonusGameSpec(
                            game = OfflineBonusGame.SHOLO_GUTI,
                            emoji = "🎯",
                            title = if (isBn) "ষোল গুটি" else "Sholo Guti",
                            subtitle = if (isBn) "৩৭ পয়েন্ট • চেইন ক্যাপচার" else "16 Beads • Chain Jump",
                            badge = "AI / 2P",
                            accent = Color(0xFFFB923C),
                            tag = "bonus_game_shologuti",
                        ),
                        BonusGameSpec(
                            game = OfflineBonusGame.SNAKES_LADDERS,
                            emoji = "🐍",
                            title = if (isBn) "সাপ-লুডো" else "Snakes & Ladders",
                            subtitle = if (isBn) "১-১০০ বোর্ড • ৮ সাপ ও মই" else "1-100 Board • 8 Snakes",
                            badge = "AI / 2P",
                            accent = Color(0xFF2DD4BF),
                            tag = "bonus_game_snakes",
                        ),
                        BonusGameSpec(
                            game = OfflineBonusGame.CHECKERS_PRO,
                            emoji = "👑",
                            title = if (isBn) "চেকার্স প্রো" else "Checkers Pro",
                            subtitle = if (isBn) "ডাবল জাম্প • কিং প্রমোশন" else "Multi-Jump • Kings",
                            badge = "AI / 2P",
                            accent = CarromColors.QueenRuby,
                            tag = "bonus_game_checkers",
                        ),
                        BonusGameSpec(
                            game = OfflineBonusGame.CONNECT_FOUR,
                            emoji = "🔵",
                            title = if (isBn) "কানেক্ট ৪" else "Connect Four",
                            subtitle = if (isBn) "গ্র্যাভিটি ড্রপ • ৪-ইন-রো" else "Bounce Drop • 4-in-Row",
                            badge = "AI / 2P",
                            accent = CarromColors.Sky,
                            tag = "bonus_game_connect4",
                        ),
                    )

                    arcadeGames.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { spec ->
                                BonusGameCard(
                                    spec = spec,
                                    playLabel = if (isBn) "খেলুন" else "PLAY",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenBonusGame(spec.game) },
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 4: ALL 12 GAME MODES
            // =================================================================
            item(key = "sec_4_gamemodes") {
                Column(
                    modifier = Modifier.fillMaxWidth().staggeredEntrance(3),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SectionTag(CarromStrings.secGameModes(isBn))
                    val modeTiles = listOf(
                        ModeTileSpec("Classic Carrom", "White/Black + Queen", Icons.Default.WorkspacePremium, CarromColors.Gold, "mode_classic") { aiRuleSelection = CarromRuleSet.CLASSIC },
                        ModeTileSpec("Freestyle", "Any Coin Point Race", Icons.Default.Bolt, CarromColors.Emerald, "mode_freestyle") { aiRuleSelection = CarromRuleSet.FREESTYLE },
                        ModeTileSpec("Disc Pool", "Fast Clear • No Queen", Icons.Default.GpsFixed, CarromColors.Sky, "mode_disc_pool") { aiRuleSelection = CarromRuleSet.DISC_POOL },
                        ModeTileSpec("Point Mode", "Custom Point Target", Icons.Default.Star, CarromColors.Amber, "mode_point") { showPointModeDialog = true },
                        ModeTileSpec("Time Attack", "90s Blitz + Bonus Time", Icons.Default.Timer, Color(0xFFFB923C), "mode_time_attack") { onStartTimeAttack() },
                        ModeTileSpec("Target Challenge", "Pocket Target Coins", Icons.Default.GpsFixed, Color(0xFF2DD4BF), "mode_target") { onStartTargetChallenge() },
                        ModeTileSpec("Trick Shot", "${career.completedChallenges.size}/10 Precision Puzzles", Icons.Default.Extension, Color(0xFFA855F7), "mode_trick_shot") { showTrickShotDialog = true },
                        ModeTileSpec("Practice Mode", "6 Training Drills", Icons.Default.School, Color(0xFF34D399), "mode_practice") { onStartPractice(PracticeSubMode.FREE) },
                        ModeTileSpec("Queen Challenge", "Pocket & Cover Queen", Icons.Default.Diamond, CarromColors.QueenRuby, "mode_queen") { onStartQueenChallenge() },
                        ModeTileSpec("Survival Mode", "12-Shot High Score", Icons.Default.LocalFireDepartment, Color(0xFFF43F5E), "mode_survival") { onStartSurvival() },
                        ModeTileSpec("Career Mode", "Stage ${career.careerStageIndex + 1}/12 Pro Path", Icons.Default.MilitaryTech, Color(0xFFFACC15), "mode_career") { showCareerDialog = true },
                        ModeTileSpec("Custom Match", "Full Rule Configurator", Icons.Default.Tune, Color(0xFF818CF8), "mode_custom") { showCustomMatchDialog = true },
                    )
                    modeTiles.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { spec ->
                                ModeTileCard(spec = spec, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 5: OFFLINE MULTIPLAYER (ALL 7 MODES)
            // =================================================================
            item(key = "sec_5_multiplayer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(4)
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secMultiplayer(isBn))
                    val mpItems = listOf(
                        Triple(MultiplayerType.VS_AI, Icons.Default.SmartToy, CarromColors.Gold),
                        Triple(MultiplayerType.TWO_PLAYER, Icons.Default.Groups, CarromColors.Emerald),
                        Triple(MultiplayerType.THREE_PLAYER, Icons.Default.Groups, CarromColors.Sky),
                        Triple(MultiplayerType.FOUR_PLAYER, Icons.Default.Groups, Color(0xFFA855F7)),
                        Triple(MultiplayerType.TEAM_2V2, Icons.Default.Groups, CarromColors.Amber),
                        Triple(MultiplayerType.PASS_AND_PLAY, Icons.Default.PlayArrow, Color(0xFF2DD4BF)),
                        Triple(MultiplayerType.AI_VS_AI, Icons.Default.SmartToy, CarromColors.QueenRuby),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        mpItems.forEach { (mp, icon, accent) ->
                            Column(
                                modifier = Modifier
                                    .width(122.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CarromColors.SurfaceCard)
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .springPressable(onClick = {
                                        when (mp) {
                                            MultiplayerType.VS_AI -> aiRuleSelection = CarromRuleSet.CLASSIC
                                            MultiplayerType.TWO_PLAYER -> showPassPlayDialog = false
                                            MultiplayerType.PASS_AND_PLAY -> showPassPlayDialog = true
                                            MultiplayerType.THREE_PLAYER -> showThreePlayerDialog = true
                                            MultiplayerType.FOUR_PLAYER -> showFourPlayerTeam = false
                                            MultiplayerType.TEAM_2V2 -> showFourPlayerTeam = true
                                            MultiplayerType.AI_VS_AI -> showAiVsAiDialog = true
                                        }
                                    })
                                    .padding(10.dp)
                                    .testTag("mp_${mp.name.lowercase()}"),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                Text(if (isBn) mp.bnLabel else mp.label, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(mp.subtitle, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 6: TOURNAMENT MODES (6 FORMATS)
            // =================================================================
            item(key = "sec_6_tournament") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(5)
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SectionTag(CarromStrings.secTournament(isBn))
                        Text(
                            text = "${career.wonTrophies.size}/6 Trophies →",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.GoldBright,
                            modifier = Modifier.clickable(onClick = onOpenTournaments),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CarromCatalog.tournaments.forEach { cup ->
                            Column(
                                modifier = Modifier
                                    .width(146.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CarromColors.SurfaceCard)
                                    .border(1.dp, cup.accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .springPressable(onClick = { onStartTournamentCup(cup.id) })
                                    .padding(10.dp)
                                    .testTag("home_cup_${cup.id}"),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = cup.accentColor, modifier = Modifier.size(16.dp))
                                    Text(cup.format.label, style = MaterialTheme.typography.labelSmall, color = cup.accentColor, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Text(cup.name, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("+${cup.prizeCoins}C • +${cup.prizeDiamonds}💎", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Amber)
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 7: PRACTICE MODES (6 DRILLS)
            // =================================================================
            item(key = "sec_7_practice") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(6)
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secPractice(isBn))
                    PracticeSubMode.entries.chunked(3).forEach { rowModes ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowModes.forEach { drill ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CarromColors.SurfaceCard)
                                        .border(1.dp, CarromColors.Emerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .springPressable(onClick = { onStartPractice(drill) })
                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                        .testTag("practice_${drill.id}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (isBn) drill.bnLabel else drill.label.replace(" Practice", ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CarromColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 8: CUSTOMIZATION VAULT
            // =================================================================
            item(key = "sec_8_customization") {
                SectionActionCard(
                    tag = CarromStrings.secCustomization(isBn),
                    title = if (isBn) "বোর্ড, স্ট্রাইকার, কয়েন ও ব্যাকগ্রাউন্ড" else "Carrom Equipment Vault",
                    subtitle = "${CarromCatalog.boards.size} Boards • ${CarromCatalog.strikers.size} Strikers • ${CarromCatalog.puckSets.size} Coins (💎) • ${CarromCatalog.backgrounds.size} BGs • Custom Colors",
                    icon = Icons.Default.Palette,
                    accent = CarromColors.GoldBright,
                    cta = if (isBn) "ভল্ট" else "OPEN VAULT",
                    testTag = "home_open_vault",
                    onClick = onOpenVault,
                )
            }

            // =================================================================
            // SECTION 9: COIN & DIAMOND SHOP + REDEEM CODES
            // =================================================================
            item(key = "sec_9_shop") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secShop(isBn))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showShopDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            modifier = Modifier.weight(1f).height(46.dp).testTag("home_open_shop"),
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBn) "শপ ও হিস্ট্রি" else "Shop & Wallet", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onOpenRedeemCodes,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp).testTag("home_open_redeem"),
                        ) {
                            Icon(Icons.Default.Redeem, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBn) "রিডিম কোড" else "Redeem Codes", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 10: STATISTICS & OFFLINE LEADERBOARD
            // =================================================================
            item(key = "sec_10_stats") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secStatistics(isBn))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatBox("Matches", "${career.matchesPlayed}", CarromColors.TextPrimary, Modifier.weight(1f))
                        MiniStatBox("Wins", "${career.matchesWon}", CarromColors.Emerald, Modifier.weight(1f))
                        MiniStatBox("Win %", "${career.winRatePercent}%", CarromColors.GoldBright, Modifier.weight(1f))
                        MiniStatBox("Best Streak", "${career.bestWinStreak}", CarromColors.Amber, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showStatsTab = 0 },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp).testTag("home_open_stats"),
                        ) {
                            Icon(Icons.Default.Leaderboard, contentDescription = null, tint = CarromColors.Sky, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Full Stats", color = CarromColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showStatsTab = 1 },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp).testTag("home_open_leaderboard"),
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Leaderboard", color = CarromColors.GoldBright, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 11: ACHIEVEMENTS
            // =================================================================
            item(key = "sec_11_achievements") {
                SectionActionCard(
                    tag = CarromStrings.secAchievements(isBn),
                    title = if (claimableAchievementsCount > 0) "$claimableAchievementsCount Reward(s) Ready to Claim!" else "Offline Achievements (${career.claimedAchievements.size}/${CarromProgressionCatalog.achievements.size})",
                    subtitle = "First Victory, Queen Master, 100 Wins, Tournament Champion & more",
                    icon = Icons.Default.EmojiEvents,
                    accent = CarromColors.Amber,
                    cta = if (claimableAchievementsCount > 0) "CLAIM" else "VIEW",
                    testTag = "home_open_achievements",
                    onClick = { showAchievementsDialog = true },
                )
            }

            // =================================================================
            // SECTION 12: SETTINGS, TUTORIAL & ABOUT
            // =================================================================
            item(key = "sec_12_settings") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionTag(CarromStrings.secSettings(isBn))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenProfileSettings,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.SurfaceElevated, contentColor = CarromColors.TextPrimary),
                            modifier = Modifier.weight(1f).height(46.dp).border(1.dp, CarromColors.BorderGold, RoundedCornerShape(14.dp)).testTag("home_open_settings"),
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBn) "সেটিংস ও অ্যাবাউট" else "Settings & About", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showRulesDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp).testTag("home_open_rules"),
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBn) "খেলার নিয়ম" else "Rules & Guide", color = CarromColors.Emerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // INTERACTIVE DIALOGS FOR EVERY MODE & SECTION
    // =========================================================================

    aiRuleSelection?.let { selectedRule ->
        AiDifficultyPickerDialog(
            title = "${selectedRule.label} vs Smart AI",
            career = career,
            onDismiss = { aiRuleSelection = null },
            onSelect = { diff ->
                aiRuleSelection = null
                when (selectedRule) {
                    CarromRuleSet.CLASSIC -> onStartClassic(diff)
                    CarromRuleSet.FREESTYLE -> onStartFreestyle(diff)
                    CarromRuleSet.DISC_POOL -> onStartDiscPool(diff)
                }
            },
        )
    }

    if (showPointModeDialog) {
        PointModePickerDialog(
            onDismiss = { showPointModeDialog = false },
            onLaunch = { target, diff ->
                showPointModeDialog = false
                onStartPointMode(target, diff)
            },
        )
    }

    if (showTrickShotDialog) {
        TrickShotPickerDialog(
            career = career,
            onDismiss = { showTrickShotDialog = false },
            onLaunch = { id ->
                showTrickShotDialog = false
                onStartTrickShot(id)
            },
        )
    }

    if (showCareerDialog) {
        CareerModeDialog(
            career = career,
            onLaunchStage = onStartCareerStage,
            onDismiss = { showCareerDialog = false },
        )
    }

    if (showCustomMatchDialog) {
        CustomMatchDialog(
            onDismiss = { showCustomMatchDialog = false },
            onStartCustom = { cfg ->
                showCustomMatchDialog = false
                onStartCustomMatch(cfg)
            },
        )
    }

    showPassPlayDialog?.let { flipDefault ->
        TwoPlayerSetupDialog(
            defaultP1 = career.playerName,
            defaultFlip = flipDefault,
            onDismiss = { showPassPlayDialog = null },
            onStart = { p1, p2, rule, flip ->
                showPassPlayDialog = null
                if (flip) onStartPassAndPlay(p1, p2, rule, true)
                else onStartTwoPlayer(p1, p2, rule)
            },
        )
    }

    if (showThreePlayerDialog) {
        ThreePlayerSetupDialog(
            defaultP1 = career.playerName,
            onDismiss = { showThreePlayerDialog = false },
            onStart = { p1, p2, p3 ->
                showThreePlayerDialog = false
                onStartThreePlayer(p1, p2, p3)
            },
        )
    }

    showFourPlayerTeam?.let { isTeam ->
        FourPlayerSetupDialog(
            defaultSouth = career.playerName,
            onDismiss = { showFourPlayerTeam = null },
            onStart = { s, w, n, e, rule ->
                showFourPlayerTeam = null
                onStartFourPlayer(s, w, n, e, rule, isTeam)
            },
        )
    }

    if (showAiVsAiDialog) {
        AiVsAiSetupDialog(
            onDismiss = { showAiVsAiDialog = false },
            onStart = { d1, d2 ->
                showAiVsAiDialog = false
                onStartAiVsAi(d1, d2)
            },
        )
    }

    if (showShopDialog) {
        ShopAndWalletDialog(
            career = career,
            onPurchaseBundle = onPurchaseShopBundle,
            onOpenRedeem = onOpenRedeemCodes,
            onDismiss = { showShopDialog = false },
        )
    }

    showStatsTab?.let { tab ->
        StatisticsAndLeaderboardDialog(
            career = career,
            initialTab = tab,
            onDismiss = { showStatsTab = null },
        )
    }

    if (showAchievementsDialog) {
        AchievementsDialog(
            career = career,
            onClaimAchievement = onClaimAchievement,
            onDismiss = { showAchievementsDialog = false },
        )
    }

    if (showRulesDialog) {
        TutorialAndRulesDialog(onDismiss = { showRulesDialog = false })
    }
}

private data class ModeTileSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit,
)

@Composable
private fun SectionTag(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = CarromColors.GoldBright,
        fontWeight = FontWeight.ExtraBold,
    )
}

@Composable
private fun QuickRewardPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .springPressable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ModeTileCard(spec: ModeTileSpec, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clubCardSurface(shape = RoundedCornerShape(16.dp))
            .border(1.dp, spec.accent.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
            .springPressable(onClick = spec.onClick)
            .padding(horizontal = 11.dp, vertical = 11.dp)
            .testTag(spec.testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(spec.accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(spec.icon, contentDescription = null, tint = spec.accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(spec.title, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(spec.subtitle, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SectionActionCard(
    tag: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    cta: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(20.dp))
            .springPressable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionTag(tag)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Surface(color = accent.copy(alpha = 0.22f), shape = RoundedCornerShape(10.dp)) {
                Text(cta, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun MiniStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CarromColors.SurfaceCard)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = color, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted, maxLines = 1)
    }
}

@Composable
private fun AiDifficultyPickerDialog(
    title: String,
    career: CareerProfile,
    onDismiss: () -> Unit,
    onSelect: (AiDifficulty) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = { Text(title, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AiDifficulty.entries.forEach { diff ->
                    val canAfford = career.canAfford(diff.entryFee)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CarromColors.SurfaceCard)
                            .border(1.dp, diff.badgeColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable(enabled = canAfford) { onSelect(diff) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(diff.label, style = MaterialTheme.typography.titleSmall, color = diff.badgeColor, fontWeight = FontWeight.ExtraBold)
                            Text(diff.subtitle, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (diff.entryFee == 0) "FREE" else "Fee: ${diff.entryFee}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = if (canAfford) CarromColors.TextPrimary else CarromColors.Crimson)
                            Text("+${diff.winReward}C / +${diff.diamondReward}💎", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Emerald)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = CarromColors.TextSecondary) } },
    )
}

@Composable
private fun PointModePickerDialog(onDismiss: () -> Unit, onLaunch: (Int, AiDifficulty) -> Unit) {
    var target by remember { mutableIntStateOf(100) }
    var diff by remember { mutableStateOf(AiDifficulty.MEDIUM) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = { Text("Point Mode Target", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select Winning Score Target:", style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(80, 100, 150, 200).forEach { pts ->
                        val active = target == pts
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (active) CarromColors.Gold.copy(alpha = 0.24f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (active) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { target = pts }.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text("$pts", color = if (active) CarromColors.GoldBright else CarromColors.TextPrimary, fontWeight = FontWeight.Bold) }
                    }
                }
                Text("AI Difficulty:", style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(AiDifficulty.EASY, AiDifficulty.MEDIUM, AiDifficulty.HARD, AiDifficulty.EXPERT).forEach { d ->
                        val active = diff == d
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (active) d.badgeColor.copy(alpha = 0.24f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (active) d.badgeColor else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { diff = d }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(d.label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, maxLines = 1) }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onLaunch(target, diff) }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                Text("Start Match", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = CarromColors.TextSecondary) } },
    )
}

@Composable
private fun TrickShotPickerDialog(career: CareerProfile, onDismiss: () -> Unit, onLaunch: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = { Text("Trick Shot Puzzles (10)", color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(modifier = Modifier.height(340.dp).horizontalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Vertical scroll list of all 10 challenges
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CarromCatalog.trickShotChallenges.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { ch ->
                                val done = ch.id in career.completedChallenges
                                Row(
                                    modifier = Modifier
                                        .width(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CarromColors.SurfaceCard)
                                        .border(1.dp, if (done) CarromColors.Emerald else ch.accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .clickable { onLaunch(ch.id) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (done) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text("L${ch.levelNumber}: ${ch.title}", style = MaterialTheme.typography.labelMedium, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${ch.maxShots} shots • +${ch.rewardCoins}C", style = MaterialTheme.typography.labelSmall, color = CarromColors.Amber)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = CarromColors.TextSecondary) } },
    )
}

@Composable
private fun TwoPlayerSetupDialog(
    defaultP1: String,
    defaultFlip: Boolean,
    onDismiss: () -> Unit,
    onStart: (String, String, CarromRuleSet, Boolean) -> Unit,
) {
    var p1 by remember { mutableStateOf(defaultP1.ifBlank { "Player 1" }) }
    var p2 by remember { mutableStateOf("Player 2") }
    var rule by remember { mutableStateOf(CarromRuleSet.CLASSIC) }
    var flip by remember { mutableStateOf(defaultFlip) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = { Text(if (defaultFlip) "Pass & Play Setup" else "2 Players Offline", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = p1, onValueChange = { p1 = it.take(14) }, label = { Text("Player 1 (White)") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CarromColors.Gold))
                OutlinedTextField(value = p2, onValueChange = { p2 = it.take(14) }, label = { Text("Player 2 (Black)") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CarromColors.Gold))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CarromRuleSet.entries.forEach { r ->
                        val active = r == rule
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (active) CarromColors.Gold.copy(alpha = 0.24f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (active) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { rule = r }.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(r.label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("180° Tabletop Flip", style = MaterialTheme.typography.bodySmall, color = CarromColors.TextPrimary)
                    Switch(checked = flip, onCheckedChange = { flip = it }, colors = SwitchDefaults.colors(checkedTrackColor = CarromColors.Gold))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(p1, p2, rule, flip) }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                Text("Start Match", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = CarromColors.TextSecondary) } },
    )
}

@Composable
private fun ThreePlayerSetupDialog(defaultP1: String, onDismiss: () -> Unit, onStart: (String, String, String) -> Unit) {
    var p1 by remember { mutableStateOf(defaultP1.ifBlank { "Player 1" }) }
    var p2 by remember { mutableStateOf("Player 2") }
    var p3 by remember { mutableStateOf("Player 3") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = { Text("3 Players Offline", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = p1, onValueChange = { p1 = it.take(14) }, label = { Text("Seat 1 (South)") }, singleLine = true)
                OutlinedTextField(value = p2, onValueChange = { p2 = it.take(14) }, label = { Text("Seat 2 (West)") }, singleLine = true)
                OutlinedTextField(value = p3, onValueChange = { p3 = it.take(14) }, label = { Text("Seat 3 (North)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onStart(p1, p2, p3) }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                Text("Start 3P Match", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = CarromColors.TextSecondary) } },
    )
}

@Composable
private fun AiVsAiSetupDialog(onDismiss: () -> Unit, onStart: (AiDifficulty, AiDifficulty) -> Unit) {
    var d1 by remember { mutableStateOf(AiDifficulty.EXPERT) }
    var d2 by remember { mutableStateOf(AiDifficulty.MASTER) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = { Text("AI vs AI Showdown", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("White AI (Bottom):", style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(AiDifficulty.MEDIUM, AiDifficulty.HARD, AiDifficulty.EXPERT, AiDifficulty.MASTER).forEach { d ->
                        val active = d1 == d
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                .background(if (active) d.badgeColor.copy(alpha = 0.25f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (active) d.badgeColor else CarromColors.BorderSubtle, RoundedCornerShape(8.dp))
                                .clickable { d1 = d }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(d.label.take(6), style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary) }
                    }
                }
                Text("Black AI (Top):", style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(AiDifficulty.MEDIUM, AiDifficulty.HARD, AiDifficulty.EXPERT, AiDifficulty.MASTER).forEach { d ->
                        val active = d2 == d
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                .background(if (active) d.badgeColor.copy(alpha = 0.25f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (active) d.badgeColor else CarromColors.BorderSubtle, RoundedCornerShape(8.dp))
                                .clickable { d2 = d }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(d.label.take(6), style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary) }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(d1, d2) }, colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent)) {
                Text("Watch AI Battle", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = CarromColors.TextSecondary) } },
    )
}

private data class BonusGameSpec(
    val game: OfflineBonusGame,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val accent: Color,
    val tag: String,
)

@Composable
private fun BonusGameCard(
    spec: BonusGameSpec,
    playLabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        spec.accent.copy(alpha = 0.16f),
                        CarromColors.SurfaceElevated.copy(alpha = 0.95f),
                    )
                )
            )
            .border(1.2.dp, spec.accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .springPressable { onClick() }
            .padding(12.dp)
            .testTag(spec.tag),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(1.5.dp, spec.accent.copy(alpha = 0.78f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                MiniGamePreviewCanvas(game = spec.game)
            }
            Surface(
                color = CarromColors.SurfaceCard.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = spec.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                    color = spec.accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleSmall,
                color = CarromColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = spec.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = CarromColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(spec.accent.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = spec.accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = playLabel,
                style = MaterialTheme.typography.labelSmall,
                color = spec.accent,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}


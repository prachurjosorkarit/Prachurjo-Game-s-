package com.example.games.arcade

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carrom.ui.components.goldShimmerSweep
import com.example.carrom.ui.components.springPressable
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubBackground
import com.example.carrom.ui.theme.clubCardSurface
import com.example.games.classic.OfflineBonusGame
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class FlagshipQuickEntry(
    val id: String,
    val emoji: String,
    val title: String,
    val bnTitle: String,
    val badge: String,
    val accent: Color,
    val bonusGame: OfflineBonusGame?, // null = Carrom Pro
)

private fun engineIcon(engine: ArcadeEngineType): ImageVector = when (engine) {
    ArcadeEngineType.TIC_TAC_GOMOKU -> Icons.Default.GridOn
    ArcadeEngineType.MERGE_2048 -> Icons.Default.Grid4x4
    ArcadeEngineType.MEMORY_MATCH -> Icons.Default.Memory
    ArcadeEngineType.MINESWEEPER -> Icons.Default.Warning
    ArcadeEngineType.SLIDING_PUZZLE -> Icons.Default.Extension
    ArcadeEngineType.LIGHTS_OUT -> Icons.Default.Lightbulb
    ArcadeEngineType.SNAKE_ARENA -> Icons.Default.SportsEsports
    ArcadeEngineType.BRICK_BREAKER -> Icons.Default.ViewModule
    ArcadeEngineType.TAP_REFLEX -> Icons.Default.Bolt
    ArcadeEngineType.REVERSI_OTHELLO -> Icons.Default.Apps
    ArcadeEngineType.SUDOKU_MATH -> Icons.Default.Calculate
    ArcadeEngineType.CLASSIC_DUEL -> Icons.Default.Casino
}

@Composable
fun ArcadeHubScreen(
    isBangla: Boolean,
    onLaunchCarrom: () -> Unit,
    onLaunchBonusGame: (OfflineBonusGame) -> Unit,
    onLaunchArcadeGame: (ArcadeGameSpec) -> Unit,
) {
    var selectedCategoryName by rememberSaveable { mutableStateOf(ArcadeCategory.ALL.name) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val selectedCategory = remember(selectedCategoryName) {
        ArcadeCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: ArcadeCategory.ALL
    }

    val emerald = CarromColors.Emerald
    val gold = CarromColors.Gold
    val amber = CarromColors.Amber
    val ruby = CarromColors.QueenRuby
    val sky = CarromColors.Sky
    val flagships = remember(emerald, gold, amber, ruby, sky) {
        listOf(
            FlagshipQuickEntry("ludo", "🎲", "Ludo Royal", "লুডো রয়্যাল", "4-DICE", emerald, OfflineBonusGame.LUDO_ROYAL),
            FlagshipQuickEntry("chess", "♔", "Royal Chess", "রয়্যাল দাবা", "CLOCK+AI", gold, OfflineBonusGame.ROYAL_CHESS),
            FlagshipQuickEntry("carrom", "🎯", "Carrom Pro", "ক্যারম প্রো", "12 MODES", amber, null),
            FlagshipQuickEntry("sholo", "⚫", "Sholo Guti", "ষোল গুটি", "37 NODES", Color(0xFFFB923C), OfflineBonusGame.SHOLO_GUTI),
            FlagshipQuickEntry("snakes", "🐍", "Snakes & Ladders", "সাপ-লুডো", "1-100", Color(0xFF2DD4BF), OfflineBonusGame.SNAKES_LADDERS),
            FlagshipQuickEntry("checkers", "👑", "Checkers Pro", "চেকার্স প্রো", "MULTI-JUMP", ruby, OfflineBonusGame.CHECKERS_PRO),
            FlagshipQuickEntry("connect4", "🔵", "Connect Four", "কানেক্ট ৪", "GRAVITY", sky, OfflineBonusGame.CONNECT_FOUR),
        )
    }

    val filteredGames = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        ArcadeCatalog.games.filter { g ->
            val catOk = selectedCategory == ArcadeCategory.ALL || g.category == selectedCategory
            val qOk = q.isEmpty() ||
                g.title.lowercase().contains(q) ||
                g.bnTitle.lowercase().contains(q) ||
                g.subtitle.lowercase().contains(q) ||
                g.badge.lowercase().contains(q) ||
                g.category.label.lowercase().contains(q)
            catOk && qOk
        }
    }

    val filteredRows = remember(filteredGames) { filteredGames.chunked(2) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // HERO BANNER
            item(key = "arcade_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .goldShimmerSweep()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) "১১২+ অফলাইন আর্কেড গেমস" else "112 OFFLINE GAMES HUB",
                                style = MaterialTheme.typography.titleLarge,
                                color = CarromColors.GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (isBangla) "১০০% অফলাইন • লগইন ছাড়াই খেলুন ও কয়েন-ডায়মন্ড জিতুন" else "100% Offline • Instant Play • Win Coins & Diamonds",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                            )
                        }
                        Surface(
                            color = CarromColors.Emerald.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.border(1.dp, CarromColors.Emerald.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        ) {
                            Text(
                                text = "${ArcadeCatalog.games.size + 7}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont),
                                color = CarromColors.Emerald,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = if (isBangla) "গেম খুঁজুন (লুডো, দাবা, ২০৪৮, স্নেক, সুডোকু...)" else "Search 112 games (2048, Snake, Sudoku, Mines...)",
                                style = MaterialTheme.typography.bodySmall,
                                color = CarromColors.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = CarromColors.GoldBright)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = CarromColors.TextSecondary)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CarromColors.Gold,
                            unfocusedBorderColor = CarromColors.BorderSubtle,
                            focusedTextColor = CarromColors.TextPrimary,
                            unfocusedTextColor = CarromColors.TextPrimary,
                            focusedContainerColor = CarromColors.BgMid.copy(alpha = 0.72f),
                            unfocusedContainerColor = CarromColors.BgMid.copy(alpha = 0.56f),
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("arcade_search_input"),
                    )

                    // Category chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ArcadeCategory.entries.forEach { cat ->
                            val active = cat == selectedCategory
                            val count = if (cat == ArcadeCategory.ALL) ArcadeCatalog.games.size else ArcadeCatalog.games.count { it.category == cat }
                            Surface(
                                color = if (active) cat.accent.copy(alpha = 0.25f) else CarromColors.SurfaceCard,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .border(
                                        width = if (active) 1.3.dp else 1.dp,
                                        color = if (active) cat.accent else CarromColors.BorderSubtle,
                                        shape = RoundedCornerShape(999.dp),
                                    )
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { selectedCategoryName = cat.name }
                                    .testTag("arcade_cat_${cat.name.lowercase()}"),
                            ) {
                                Text(
                                    text = "${if (isBangla) cat.bnLabel else cat.label} ${if (cat != ArcadeCategory.ALL) "($count)" else ""}".trim(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) cat.accent else CarromColors.TextSecondary,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 7 FLAGSHIP GAMES STRIP (shown on ALL category & empty search)
            if (selectedCategory == ArcadeCategory.ALL && searchQuery.isBlank()) {
                item(key = "flagship_rail") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clubCardSurface(shape = RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isBangla) "৭টি প্রিমিয়াম বোর্ড গেমস" else "7 FLAGSHIP BOARD GAMES",
                                style = MaterialTheme.typography.labelLarge,
                                color = CarromColors.GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "LUDO • CHESS • CARROM",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextMuted,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            flagships.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .width(124.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    item.accent.copy(alpha = 0.22f),
                                                    CarromColors.SurfaceCard,
                                                )
                                            )
                                        )
                                        .border(1.2.dp, item.accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                        .springPressable(onClick = {
                                            if (item.bonusGame == null) onLaunchCarrom()
                                            else onLaunchBonusGame(item.bonusGame)
                                        })
                                        .padding(10.dp)
                                        .testTag("arcade_flagship_${item.id}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(item.emoji, fontSize = 26.sp)
                                    Text(
                                        text = if (isBangla) item.bnTitle else item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CarromColors.TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Surface(
                                        color = item.accent.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = item.badge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = OxaniumNumFont),
                                            color = item.accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION COUNT HEADER
            item(key = "arcade_count_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isBangla) "আর্কেড কালেকশন (${filteredGames.size} গেম)" else "ARCADE COLLECTION (${filteredGames.size} GAMES)",
                        style = MaterialTheme.typography.labelLarge,
                        color = CarromColors.GoldBright,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (isBangla) "ট্যাপ করে খেলুন" else "Tap any game to play",
                        style = MaterialTheme.typography.labelSmall,
                        color = CarromColors.TextMuted,
                    )
                }
            }

            // EMPTY STATE
            if (filteredGames.isEmpty()) {
                item(key = "arcade_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clubCardSurface(shape = RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CarromColors.TextMuted, modifier = Modifier.size(36.dp))
                        Text(
                            text = if (isBangla) "কোনো গেম পাওয়া যায়নি" else "No matching games found",
                            style = MaterialTheme.typography.titleSmall,
                            color = CarromColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedButton(onClick = { searchQuery = ""; selectedCategoryName = ArcadeCategory.ALL.name }) {
                            Text(if (isBangla) "সব গেম দেখুন" else "Show All 112 Games")
                        }
                    }
                }
            } else {
                // 2-COLUMN GRID OF ALL 105 ARCADE GAMES
                items(
                    items = filteredRows,
                    key = { pair -> pair.joinToString("_") { it.id } },
                ) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { spec ->
                            ArcadeGameTileCard(
                                spec = spec,
                                isBangla = isBangla,
                                modifier = Modifier.weight(1f),
                                onClick = { onLaunchArcadeGame(spec) },
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeGameTileCard(
    spec: ArcadeGameSpec,
    isBangla: Boolean,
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
                        CarromColors.SurfaceCard,
                    )
                )
            )
            .border(1.dp, spec.accent.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
            .springPressable(onClick = onClick)
            .padding(11.dp)
            .testTag("arcade_game_${spec.id}"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(spec.accent.copy(alpha = 0.22f))
                    .border(1.dp, spec.accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = engineIcon(spec.engine),
                    contentDescription = null,
                    tint = spec.accent,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "#${spec.number.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont, fontSize = 10.sp),
                    color = CarromColors.TextMuted,
                )
                Surface(
                    color = spec.accent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = spec.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = OxaniumNumFont),
                        color = spec.accent,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }

        Text(
            text = if (isBangla) spec.bnTitle else spec.title,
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(13.dp))
                Text(
                    text = "+${spec.rewardCoins}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                    color = CarromColors.Amber,
                    fontWeight = FontWeight.Bold,
                )
                Icon(Icons.Default.Diamond, contentDescription = null, tint = CarromColors.Sky, modifier = Modifier.size(12.dp))
                Text(
                    text = "${spec.rewardDiamonds}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                    color = CarromColors.Sky,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(spec.accent.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color(0xFF0A111A), modifier = Modifier.size(16.dp))
            }
        }
    }
}

// ============================================================================
// UNIFIED ARCADE GAME HOST SCREEN (HOSTS ALL 105 GAMES + PAUSE + CELEBRATION)
// ============================================================================
@Composable
fun ArcadeGameHostScreen(
    spec: ArcadeGameSpec,
    playerName: String,
    isBangla: Boolean,
    onPlaySound: () -> Unit,
    onGameFinished: (won: Boolean, coins: Int, diamonds: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var resetKey by remember(spec.id) { mutableIntStateOf(0) }
    var isPaused by remember(spec.id) { mutableStateOf(false) }
    var soundEnabled by remember { mutableStateOf(true) }
    var resultState by remember(spec.id, resetKey) { mutableStateOf<Pair<Boolean, Int>?>(null) }
    var rewardGiven by remember(spec.id, resetKey) { mutableStateOf(false) }

    BackHandler {
        if (isPaused) {
            isPaused = false
        } else {
            onBack()
        }
    }

    fun triggerSound() {
        if (soundEnabled) onPlaySound()
    }

    fun finishMatch(won: Boolean, score: Int) {
        if (resultState != null) return
        resultState = won to score
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (!rewardGiven) {
            rewardGiven = true
            val coins = if (won) spec.rewardCoins else (spec.rewardCoins / 4).coerceAtLeast(35)
            val diamonds = if (won) spec.rewardDiamonds else 0
            val xp = if (won) 55 else 20
            onGameFinished(won, coins, diamonds, xp)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clubBackground()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clubCardSurface(shape = RoundedCornerShape(18.dp), highlightBorder = true)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("arcade_host_back"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CarromColors.TextPrimary)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isBangla) spec.bnTitle else spec.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            color = spec.accent.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "#${spec.number}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont, fontSize = 10.sp),
                                color = spec.accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                    Text(
                        text = "$playerName • ${spec.subtitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CarromColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(onClick = { soundEnabled = !soundEnabled }) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Sound",
                        tint = if (soundEnabled) CarromColors.GoldBright else CarromColors.TextMuted,
                    )
                }
                IconButton(
                    onClick = { isPaused = !isPaused },
                    modifier = Modifier.testTag("arcade_host_pause"),
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = "Pause",
                        tint = CarromColors.Sky,
                    )
                }
                IconButton(
                    onClick = {
                        isPaused = false
                        resetKey++
                    },
                    modifier = Modifier.testTag("arcade_host_restart"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = CarromColors.Emerald)
                }
            }

            // Active Game Engine Container
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                when (spec.engine) {
                    ArcadeEngineType.TIC_TAC_GOMOKU -> TicTacGomokuEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.MERGE_2048 -> Merge2048Engine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.MEMORY_MATCH -> MemoryMatchEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                    )

                    ArcadeEngineType.MINESWEEPER -> MinesweeperEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.SLIDING_PUZZLE -> SlidingPuzzleEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                    )

                    ArcadeEngineType.LIGHTS_OUT -> LightsOutEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                    )

                    ArcadeEngineType.SNAKE_ARENA -> SnakeArenaEngine(
                        spec = spec,
                        resetKey = resetKey,
                        isPaused = isPaused || resultState != null,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.BRICK_BREAKER -> BrickBreakerEngine(
                        spec = spec,
                        resetKey = resetKey,
                        isPaused = isPaused || resultState != null,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.TAP_REFLEX -> TapReflexEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.REVERSI_OTHELLO -> ReversiOthelloEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.SUDOKU_MATH -> SudokuMathEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )

                    ArcadeEngineType.CLASSIC_DUEL -> ClassicDuelEngine(
                        spec = spec,
                        resetKey = resetKey,
                        onPlaySound = ::triggerSound,
                        onWin = { score -> finishMatch(true, score) },
                        onLose = { score -> finishMatch(false, score) },
                    )
                }
            }
        }

        // Pause Overlay
        AnimatedVisibility(
            visible = isPaused && resultState == null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth(0.86f)
                        .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Default.Pause, contentDescription = null, tint = CarromColors.GoldBright, modifier = Modifier.size(40.dp))
                    Text(
                        text = if (isBangla) "গেম পজ করা হয়েছে" else "GAME PAUSED",
                        style = MaterialTheme.typography.titleLarge,
                        color = CarromColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (isBangla) spec.bnTitle else spec.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = CarromColors.TextSecondary,
                    )
                    Button(
                        onClick = { isPaused = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isBangla) "আবার শুরু করুন" else "RESUME GAME", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = {
                            isPaused = false
                            resetKey++
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                    ) {
                        Text(if (isBangla) "নতুন করে শুরু" else "Restart Match")
                    }
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                    ) {
                        Text(if (isBangla) "আর্কেডে ফিরে যান" else "Back to 112 Games")
                    }
                }
            }
        }

        // Victory / Game Over Celebration Overlay
        val result = resultState
        AnimatedVisibility(
            visible = result != null,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.90f),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (result != null) {
                val (won, score) = result
                val earnedCoins = if (won) spec.rewardCoins else (spec.rewardCoins / 4).coerceAtLeast(35)
                val earnedDiamonds = if (won) spec.rewardDiamonds else 0
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (won) {
                        ArcadeConfettiBurst(modifier = Modifier.fillMaxSize())
                    }
                    Column(
                        modifier = Modifier
                            .widthIn(max = 340.dp)
                            .fillMaxWidth(0.88f)
                            .clubCardSurface(shape = RoundedCornerShape(26.dp), highlightBorder = true)
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (won) Icons.Default.EmojiEvents else Icons.Default.Star,
                            contentDescription = null,
                            tint = if (won) CarromColors.GoldBright else CarromColors.Amber,
                            modifier = Modifier.size(50.dp),
                        )
                        Text(
                            text = if (won) {
                                if (isBangla) "অভিনন্দন! আপনি জিতেছেন!" else "VICTORY!"
                            } else {
                                if (isBangla) "ম্যাচ শেষ হয়েছে!" else "ROUND COMPLETE"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (won) CarromColors.GoldBright else CarromColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${if (isBangla) spec.bnTitle else spec.title} • Score: $score",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont),
                            color = CarromColors.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(color = CarromColors.Amber.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "+$earnedCoins Coins",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = OxaniumNumFont),
                                    color = CarromColors.Amber,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            if (earnedDiamonds > 0) {
                                Surface(color = CarromColors.Sky.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "+$earnedDiamonds 💎",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.Sky,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { resetKey++ },
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBangla) "আবার খেলুন" else "PLAY AGAIN", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                        ) {
                            Text(if (isBangla) "১১২ গেমস হাবে যান" else "Back to 112 Games")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeConfettiBurst(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "arcade_confetti")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_phase",
    )
    val colors = remember {
        listOf(
            Color(0xFFF5C451),
            Color(0xFF34D399),
            Color(0xFF38BDF8),
            Color(0xFFF43F5E),
            Color(0xFFA855F7),
            Color(0xFFFB923C),
        )
    }
    Canvas(modifier = modifier) {
        for (i in 0 until 34) {
            val angle = (i * 37.0) * PI / 180.0
            val speed = 0.25f + (i % 5) * 0.14f
            val progress = (phase + (i % 7) * 0.13f) % 1f
            val x = (size.width * ((i * 29 % 100) / 100f)) + cos(angle).toFloat() * 32f * progress
            val y = size.height * progress * speed + (i % 4) * 40f
            drawCircle(
                color = colors[i % colors.size].copy(alpha = (1f - progress).coerceIn(0.15f, 0.9f)),
                radius = 4f + (i % 4) * 2.2f,
                center = Offset(x.coerceIn(0f, size.width), y % size.height),
            )
        }
    }
}

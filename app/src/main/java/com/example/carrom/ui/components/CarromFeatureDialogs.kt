package com.example.carrom.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.carrom.model.AiDifficulty
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromProgressionCatalog
import com.example.carrom.model.CarromRuleSet
import com.example.carrom.model.CurrencyType
import com.example.carrom.model.CustomMatchConfig
import com.example.carrom.model.GameMode
import com.example.carrom.model.MultiplayerType
import com.example.carrom.model.ShopBundle
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface
import java.io.File

/**
 * Reusable Player Avatar displaying either the offline gallery photo (Coil AsyncImage)
 * or the equipped preset emblem avatar.
 */
@Composable
fun PlayerAvatarBadge(
    career: CareerProfile,
    size: Dp = 52.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val preset = remember(career.avatarId) { CarromCatalog.avatarById(career.avatarId) }
    val customFile = remember(career.customAvatarPath) {
        career.customAvatarPath?.let { File(it) }?.takeIf { it.exists() }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(preset.bgTop, preset.bgBottom)))
            .border(2.dp, CarromColors.Gold, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (customFile != null) {
            AsyncImage(
                model = customFile,
                contentDescription = "Player Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize().clip(CircleShape),
            )
        } else {
            Text(
                text = preset.symbol,
                fontSize = (size.value * 0.44f).sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Gallery Photo Upload + 12 Preset Avatars Picker Dialog.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarPickerDialog(
    career: CareerProfile,
    onPickFromGallery: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onClearCustomPhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("PLAYER AVATAR", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PlayerAvatarBadge(career = career, size = 68.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onPickFromGallery,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("upload_gallery_avatar_button"),
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Upload from Gallery", fontWeight = FontWeight.Bold)
                    }
                    if (!career.customAvatarPath.isNullOrBlank()) {
                        TextButton(onClick = onClearCustomPhoto, modifier = Modifier.height(34.dp)) {
                            Text("Remove Custom Photo", style = MaterialTheme.typography.labelSmall, color = CarromColors.Crimson)
                        }
                    }
                }
            }

            Text("OR CHOOSE PRESET AVATAR", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CarromCatalog.avatarPresets.forEach { preset ->
                    val selected = career.customAvatarPath.isNullOrBlank() && career.avatarId == preset.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(66.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CarromColors.Gold.copy(alpha = 0.2f) else CarromColors.SurfaceCard)
                            .border(1.2.dp, if (selected) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(12.dp))
                            .clickable { onSelectPreset(preset.id) }
                            .padding(vertical = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(preset.bgTop, preset.bgBottom))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(preset.symbol, fontSize = 19.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(preset.name, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/**
 * Full Custom Match Configurator Dialog.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomMatchDialog(
    onDismiss: () -> Unit,
    onStartCustom: (CustomMatchConfig) -> Unit,
) {
    var mpType by remember { mutableStateOf(MultiplayerType.VS_AI) }
    var ruleSet by remember { mutableStateOf(CarromRuleSet.CLASSIC) }
    var aiDiff by remember { mutableStateOf(AiDifficulty.MEDIUM) }
    var coinCount by remember { mutableIntStateOf(18) }
    var scoreLimit by remember { mutableIntStateOf(120) }
    var timeLimit by remember { mutableIntStateOf(0) }
    var turnTimer by remember { mutableIntStateOf(25) }
    var queenRule by remember { mutableStateOf(true) }
    var foulRule by remember { mutableStateOf(true) }
    var whitePts by remember { mutableIntStateOf(10) }
    var queenPts by remember { mutableIntStateOf(50) }
    var boardScale by remember { mutableFloatStateOf(1.0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 500.dp)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = CarromColors.GoldBright)
                    Text("CUSTOM MATCH RULES", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Match Type / Players
                Text("MATCH FORMAT", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MultiplayerType.entries.forEach { t ->
                        SelectableChip(t.label, mpType == t) { mpType = t }
                    }
                }

                // Rule Set
                Text("RULE SET", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CarromRuleSet.entries.forEach { r ->
                        SelectableChip(r.label, ruleSet == r, Modifier.weight(1f)) { ruleSet = r }
                    }
                }

                // AI Difficulty
                if (mpType == MultiplayerType.VS_AI || mpType == MultiplayerType.AI_VS_AI) {
                    Text("AI DIFFICULTY", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AiDifficulty.entries.forEach { d ->
                            SelectableChip(d.label, aiDiff == d) { aiDiff = d }
                        }
                    }
                }

                // Coin Count Slider
                SliderSettingRow("Coin Count: $coinCount", coinCount.toFloat(), 6f..18f, steps = 5) {
                    coinCount = (it.toInt() / 2) * 2
                }

                // Score Limit
                Text("SCORE TARGET", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 100, 120, 200, 300).forEach { s ->
                        SelectableChip("$s pts", scoreLimit == s, Modifier.weight(1f)) { scoreLimit = s }
                    }
                }

                // Match Time Limit
                Text("MATCH TIME LIMIT", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Off", 60 to "1m", 120 to "2m", 180 to "3m", 300 to "5m").forEach { (sec, lbl) ->
                        SelectableChip(lbl, timeLimit == sec, Modifier.weight(1f)) { timeLimit = sec }
                    }
                }

                // Turn Time Limit
                Text("TURN SHOT CLOCK", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Off", 15 to "15s", 25 to "25s", 40 to "40s").forEach { (sec, lbl) ->
                        SelectableChip(lbl, turnTimer == sec, Modifier.weight(1f)) { turnTimer = sec }
                    }
                }

                // Custom Scoring
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Coin Points: $whitePts", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(10, 20, 25).forEach { p ->
                                SelectableChip("+$p", whitePts == p, Modifier.weight(1f)) { whitePts = p }
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Queen Bonus: $queenPts", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(30, 50, 75).forEach { p ->
                                SelectableChip("+$p", queenPts == p, Modifier.weight(1f)) { queenPts = p }
                            }
                        }
                    }
                }

                // Board Size
                Text("BOARD SIZE", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.86f to "Compact", 0.93f to "Club", 1.0f to "Tournament").forEach { (sc, lbl) ->
                        SelectableChip(lbl, kotlin.math.abs(boardScale - sc) < 0.02f, Modifier.weight(1f)) { boardScale = sc }
                    }
                }

                // Switches: Queen Rule & Foul Rule
                ToggleRow("Queen Cover Rule", "Require covering Red Queen", queenRule) { queenRule = it }
                ToggleRow("Foul Rules Enabled", "Striker pocket returns due coin", foulRule) { foulRule = it }
            }

            Button(
                onClick = {
                    val pCount = when (mpType) {
                        MultiplayerType.THREE_PLAYER -> 3
                        MultiplayerType.FOUR_PLAYER, MultiplayerType.TEAM_2V2 -> 4
                        else -> 2
                    }
                    onStartCustom(
                        CustomMatchConfig(
                            playerCount = pCount,
                            coinCount = coinCount,
                            scoreLimit = scoreLimit,
                            timeLimitSeconds = timeLimit,
                            queenRuleEnabled = queenRule,
                            foulRuleEnabled = foulRule,
                            aiDifficulty = aiDiff,
                            ruleSet = ruleSet,
                            turnTimeLimitSeconds = turnTimer,
                            whiteCoinPoints = whitePts,
                            blackCoinPoints = whitePts,
                            queenPoints = queenPts,
                            boardSizeScale = boardScale,
                            multiplayerType = mpType,
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("launch_custom_match_button"),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("START CUSTOM MATCH", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/**
 * Coin & Diamond Shop + Purchase Confirmation + Local Currency History Dialog.
 */
@Composable
fun ShopAndWalletDialog(
    career: CareerProfile,
    onPurchaseBundle: (String) -> Unit,
    onOpenRedeem: () -> Unit,
    onDismiss: () -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Shop, 1 = History
    var confirmBundle by remember { mutableStateOf<ShopBundle?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 500.dp)
                .heightIn(max = 660.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = CarromColors.GoldBright)
                    Column {
                        Text("OFFLINE SHOP & WALLET", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                        Text("Coins: ${career.formattedCoins}  •  Diamonds: ${career.formattedDiamonds} 💎", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextSecondary)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectableChip("Coin & Diamond Shop", activeTab == 0, Modifier.weight(1f)) { activeTab = 0 }
                SelectableChip("History (${career.currencyHistory.size})", activeTab == 1, Modifier.weight(1f)) { activeTab = 1 }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (activeTab == 0) {
                    // Redeem Codes quick card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CarromColors.Gold.copy(alpha = 0.16f))
                            .border(1.dp, CarromColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .clickable { onDismiss(); onOpenRedeem() }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("125+ Offline Redeem Codes", style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright, fontWeight = FontWeight.Bold)
                            Text("Claim free Coins, Diamonds & Unlimited VIP", style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary)
                        }
                        Text("OPEN →", style = MaterialTheme.typography.labelMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                    }

                    CarromCatalog.shopBundles.forEach { bundle ->
                        val costText = if (bundle.currencyCost == CurrencyType.COINS) "${bundle.price} Coins" else "${bundle.price} 💎"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CarromColors.SurfaceCard)
                                .border(1.dp, bundle.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bundle.title, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text(bundle.subtitle, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary)
                                if (bundle.bonusXp > 0) {
                                    Text("+${bundle.bonusXp} Bonus XP", style = MaterialTheme.typography.labelSmall, color = CarromColors.Emerald)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { confirmBundle = bundle },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = bundle.accentColor, contentColor = Color(0xFF0A0F1A)),
                                modifier = Modifier.height(40.dp),
                            ) {
                                Text(costText, style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                } else {
                    if (career.currencyHistory.isEmpty()) {
                        Text(
                            "No transactions yet. Play matches, spin the wheel, or claim daily rewards to see local wallet history!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.TextMuted,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        career.currencyHistory.forEach { tx ->
                            val isPos = tx.delta >= 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CarromColors.SurfaceCard)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    Icon(
                                        if (tx.currency == CurrencyType.DIAMONDS) Icons.Default.Diamond else Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = if (tx.currency == CurrencyType.DIAMONDS) CarromColors.Sky else CarromColors.Amber,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(tx.reason, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    text = "${if (isPos) "+" else ""}${tx.delta} ${if (tx.currency == CurrencyType.DIAMONDS) "💎" else "C"}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                                    color = if (isPos) CarromColors.Emerald else CarromColors.Crimson,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    confirmBundle?.let { b ->
        val costLabel = if (b.currencyCost == CurrencyType.COINS) "${b.price} Coins" else "${b.price} Diamonds"
        AlertDialog(
            onDismissRequest = { confirmBundle = null },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Confirm Exchange", color = CarromColors.GoldBright, fontWeight = FontWeight.Bold) },
            text = { Text("Exchange $costLabel for ${b.title}?\n(${b.subtitle})", color = CarromColors.TextPrimary) },
            confirmButton = {
                Button(
                    onClick = { onPurchaseBundle(b.id); confirmBundle = null },
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                ) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmBundle = null }) { Text("Cancel", color = CarromColors.TextSecondary) }
            },
        )
    }
}

/**
 * Full Statistics + Mode/AI Breakdown + Match History + Offline Leaderboard Dialog.
 */
@Composable
fun StatisticsAndLeaderboardDialog(
    career: CareerProfile,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(initialTab) } // 0 = Stats, 1 = Leaderboard

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 500.dp)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Leaderboard, contentDescription = null, tint = CarromColors.Sky)
                    Text("STATISTICS & RANKINGS", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectableChip("Career Stats", tab == 0, Modifier.weight(1f)) { tab = 0 }
                SelectableChip("Offline Leaderboard", tab == 1, Modifier.weight(1f)) { tab = 1 }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (tab == 0) {
                    val metrics = listOf(
                        "Total Games" to "${career.matchesPlayed}",
                        "Total Wins" to "${career.matchesWon}",
                        "Total Losses" to "${career.matchesLost}",
                        "Draw Matches" to "${career.matchesDrawn}",
                        "Win Rate" to "${career.winRatePercent}%",
                        "Highest Score" to "${career.highestScore}",
                        "Average Score" to "${career.averageScore}",
                        "Best Win Streak" to "${career.bestWinStreak}",
                        "Coins Potted" to "${career.totalPucksPotted}",
                        "Queens Covered" to "${career.queensCovered}",
                    )
                    metrics.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (k, v) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CarromColors.SurfaceCard)
                                        .border(1.dp, CarromColors.BorderSubtle, RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                ) {
                                    Text(k, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                                    Text(v, style = MaterialTheme.typography.titleMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    Text("AI DIFFICULTY WINS", style = MaterialTheme.typography.labelSmall, color = CarromColors.GoldBright)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        AiDifficulty.entries.forEach { diff ->
                            val w = career.aiWinsMap[diff.id] ?: 0
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CarromColors.SurfaceCard)
                                    .padding(vertical = 8.dp),
                            ) {
                                Text("$w", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = diff.badgeColor, fontWeight = FontWeight.Bold)
                                Text(diff.label.take(4), style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted, maxLines = 1)
                            }
                        }
                    }

                    Text("MODE-WISE STATISTICS", style = MaterialTheme.typography.labelSmall, color = CarromColors.GoldBright)
                    val modeList = listOf(
                        GameMode.CLASSIC, GameMode.FREESTYLE, GameMode.DISC_POOL, GameMode.POINT_MODE,
                        GameMode.TIME_ATTACK, GameMode.TARGET_CHALLENGE, GameMode.TRICK_SHOT, GameMode.QUEEN_CHALLENGE,
                        GameMode.SURVIVAL, GameMode.CAREER, GameMode.TOURNAMENT, GameMode.CUSTOM_MATCH,
                    )
                    modeList.forEach { gm ->
                        val played = career.modeMatchesMap[gm.name] ?: 0
                        val won = career.modeWinsMap[gm.name] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CarromColors.SurfaceCard)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(gm.displayName, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextPrimary)
                            Text("W $won / P $played", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.GoldBright)
                        }
                    }

                    if (career.recentMatches.isNotEmpty()) {
                        Text("RECENT MATCH HISTORY", style = MaterialTheme.typography.labelSmall, color = CarromColors.GoldBright)
                        career.recentMatches.take(8).forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CarromColors.SurfaceCard)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${entry.modeLabel} vs ${entry.opponentLabel}", style = MaterialTheme.typography.bodySmall, color = CarromColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(entry.scoreSummary, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                                }
                                Text(
                                    if (entry.won) "WIN +${entry.coinsEarned}" else "LOSS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = if (entry.won) CarromColors.Emerald else CarromColors.Crimson,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                } else {
                    val board = remember(career.xp, career.matchesWon, career.playerName) { CarromCatalog.offlineLeaderboard(career) }
                    board.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (row.isPlayer) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (row.isPlayer) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                "#${idx + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont),
                                color = if (idx < 3) CarromColors.Amber else CarromColors.TextSecondary,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(30.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (row.isPlayer) "${row.name} (YOU)" else row.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (row.isPlayer) CarromColors.GoldBright else CarromColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text("${row.rankTitle} • ${row.wins} Wins • ${row.winRate}% WR", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
                            }
                            Text("${row.xp} XP", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.Sky, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Achievements Modal (all 15 achievements with Coin & Diamond claimable rewards).
 */
@Composable
fun AchievementsDialog(
    career: CareerProfile,
    onClaimAchievement: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 500.dp)
                .heightIn(max = 660.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CarromColors.Amber)
                    Column {
                        Text("ACHIEVEMENTS", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                        Text("${career.claimedAchievements.size} / ${CarromProgressionCatalog.achievements.size} Claimed", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CarromProgressionCatalog.achievements.forEach { ach ->
                    val prog = ach.progressSelector(career).coerceAtMost(ach.target)
                    val done = prog >= ach.target
                    val claimed = ach.id in career.claimedAchievements
                    val frac = (prog.toFloat() / ach.target.coerceAtLeast(1)).coerceIn(0f, 1f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CarromColors.SurfaceCard)
                            .border(
                                1.dp,
                                when {
                                    claimed -> CarromColors.Emerald.copy(alpha = 0.5f)
                                    done -> CarromColors.Gold
                                    else -> CarromColors.BorderSubtle
                                },
                                RoundedCornerShape(14.dp),
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            when {
                                claimed -> Icon(Icons.Default.CheckCircle, contentDescription = "Claimed", tint = CarromColors.Emerald, modifier = Modifier.size(22.dp))
                                done -> Button(
                                    onClick = { onClaimAchievement(ach.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                                    modifier = Modifier.height(36.dp),
                                ) { Text("CLAIM", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold) }
                                else -> Text("+${ach.rewardCoins}C / +${ach.rewardDiamonds}💎", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Amber)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(999.dp)).background(CarromColors.BgMid),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(999.dp))
                                        .background(if (done) CarromColors.Emerald else CarromColors.Gold),
                                )
                            }
                            Text("$prog/${ach.target}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.TextMuted)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Career Mode Progression Dialog (12 stages from Beginner -> Master).
 */
@Composable
fun CareerModeDialog(
    career: CareerProfile,
    onLaunchStage: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 500.dp)
                .heightIn(max = 660.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("CAREER MODE (12 STAGES)", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                    Text("Rise from Beginner to World Sovereign", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CarromCatalog.careerStages.forEachIndexed { idx, st ->
                    val unlocked = idx <= career.careerStageIndex
                    val cleared = idx < career.careerStageIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CarromColors.SurfaceCard)
                            .border(1.dp, if (cleared) CarromColors.Emerald else if (unlocked) st.accentColor else CarromColors.BorderSubtle, RoundedCornerShape(14.dp))
                            .clickable(enabled = unlocked) { onLaunchStage(idx); onDismiss() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) st.accentColor.copy(alpha = 0.22f) else CarromColors.BgMid),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = CarromColors.TextMuted, modifier = Modifier.size(18.dp))
                            } else if (cleared) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Cleared", tint = CarromColors.Emerald, modifier = Modifier.size(20.dp))
                            } else {
                                Text("${st.stageNumber}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont), color = st.accentColor, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${st.title} • ${st.tierName}", style = MaterialTheme.typography.titleSmall, color = if (unlocked) CarromColors.TextPrimary else CarromColors.TextMuted, fontWeight = FontWeight.Bold)
                            Text("${st.ruleSet.label} • ${st.difficulty.label} AI • +${st.rewardCoins}C & +${st.rewardDiamonds}💎", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                        }
                        if (unlocked) {
                            Text(if (cleared) "REPLAY" else "PLAY", style = MaterialTheme.typography.labelMedium, color = st.accentColor, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Tutorial & Carrom Rules Guide Dialog.
 */
@Composable
fun TutorialAndRulesDialog(onDismiss: () -> Unit) {
    val sections = listOf(
        "1. Controls & Aiming" to "Slide the bottom bar to position your Striker along the baseline. Pull back anywhere on the board like a slingshot to aim and set shot power, then release to fire! You can also tap any coin to lock aim and adjust power.",
        "2. Classic Carrom Rules" to "Player 1 pockets White coins; Player 2 / AI pockets Black coins. Pocketing your own coin grants an extra turn. Clear all 9 of your assigned coins to win!",
        "3. Red Queen & Cover Rule" to "When you pocket the Red Queen, you MUST pocket one of your own coins on the same shot or the very next shot to 'Cover' it for bonus points. Failing to cover returns the Queen to center.",
        "4. Striker Fouls" to "Pocketing the Striker is a Foul! One of your pocketed coins returns to the center (plus the Queen if uncovered) and your turn passes.",
        "5. Freestyle & Point Mode" to "Pocket any coin for points (White/Black = +10 pts, Covered Queen = +50 pts). First player to reach the Point Target wins!",
        "6. Disc Pool" to "Fast modern Carrom without the Red Queen — clear all 9 of your assigned color discs first to claim victory.",
        "7. Rebound & Bank Shots" to "Use the dotted trajectory preview to bounce off the wooden cushions and reach coins hidden behind blockers. Practice in Rebound Practice mode!",
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 500.dp)
                .heightIn(max = 640.dp)
                .clip(RoundedCornerShape(24.dp))
                .clubCardSurface(shape = RoundedCornerShape(24.dp), highlightBorder = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = CarromColors.GoldBright)
                    Text("TUTORIAL & RULES GUIDE", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CarromColors.TextSecondary)
                }
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                sections.forEach { (title, body) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CarromColors.SurfaceCard)
                            .border(1.dp, CarromColors.BorderSubtle, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = CarromColors.GoldBright, fontWeight = FontWeight.Bold)
                        Text(body, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextPrimary)
                    }
                }
            }
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                modifier = Modifier.fillMaxWidth().height(46.dp),
            ) { Text("GOT IT", fontWeight = FontWeight.ExtraBold) }
        }
    }
}

@Composable
private fun SelectableChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CarromColors.Gold.copy(alpha = 0.24f) else CarromColors.SurfaceCard)
            .border(1.dp, if (selected) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) CarromColors.GoldBright else CarromColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(thumbColor = CarromColors.Gold, activeTrackColor = CarromColors.Gold),
        )
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CarromColors.SurfaceCard)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = CarromColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = CarromColors.OnAccent, checkedTrackColor = CarromColors.Gold),
        )
    }
}

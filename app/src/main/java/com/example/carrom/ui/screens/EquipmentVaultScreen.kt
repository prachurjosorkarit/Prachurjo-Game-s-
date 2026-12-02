package com.example.carrom.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.carrom.model.BackgroundThemeDesign
import com.example.carrom.model.BoardDesign
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromProgressionCatalog
import com.example.carrom.model.PuckSetDesign
import com.example.carrom.model.StrikerDesign
import com.example.carrom.model.TrailFxDesign
import com.example.carrom.ui.components.StrikerEmblemBadge
import com.example.carrom.ui.components.springPressable
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface

private data class PendingVaultPurchase(
    val title: String,
    val priceLabel: String,
    val canAfford: Boolean,
    val onConfirm: () -> Unit,
)

@Composable
fun EquipmentVaultScreen(
    career: CareerProfile,
    onBuyOrEquipBoard: (String) -> Unit,
    onBuyOrEquipStriker: (String) -> Unit,
    onUpgradeStriker: (String) -> Boolean,
    onBuyOrEquipPuckSet: (String) -> Unit,
    onBuyOrEquipTrail: (String) -> Unit,
    onBuyOrEquipBackground: (String) -> Unit,
    onUpdateCustomBoardColors: (Boolean, Long, Long, Long) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var coinFilter by remember { mutableStateOf("All") }
    var strikerFilter by remember { mutableStateOf("All") }
    var pendingPurchase by remember { mutableStateOf<PendingVaultPurchase?>(null) }

    val tabs = listOf(
        "Boards (${CarromCatalog.boards.size})",
        "Strikers (${CarromCatalog.strikers.size})",
        "Coins (${CarromCatalog.puckSets.size})",
        "Trails (${CarromCatalog.trailEffects.size})",
        "Backgrounds (${CarromCatalog.backgrounds.size})",
        "Custom Board",
    )

    val coinCategories = listOf("All", "Diamond", "Classic", "Royal", "Neon", "Luxury", "Elemental")
    val strikerTiers = listOf("All", "Diamond", "Cosmic", "Mythic", "Legend", "Master", "Pro", "Club")

    val filteredPuckSets = remember(coinFilter) {
        if (coinFilter == "All") CarromCatalog.puckSets
        else if (coinFilter == "Diamond") CarromCatalog.puckSets.filter { it.isDiamondCollection }
        else CarromCatalog.puckSets.filter { it.category.equals(coinFilter, ignoreCase = true) }
    }

    val filteredStrikers = remember(strikerFilter) {
        if (strikerFilter == "All") CarromCatalog.strikers
        else CarromCatalog.strikers.filter { it.tier.equals(strikerFilter, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Header with Dual Currency (Coins & Diamonds)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CARROM CUSTOMIZATION VAULT",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.Gold,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Boards, Strikers, Coins & FX",
                                style = MaterialTheme.typography.titleLarge,
                                color = CarromColors.TextPrimary,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = CarromColors.Amber.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, CarromColors.Amber.copy(alpha = 0.5f), RoundedCornerShape(999.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (career.unlimitedCoins) Icons.Default.AllInclusive else Icons.Default.MonetizationOn,
                                        contentDescription = "Coins",
                                        tint = CarromColors.Amber,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = career.formattedCoins,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.Amber,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Surface(
                                color = CarromColors.Sky.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(1.dp, CarromColors.Sky.copy(alpha = 0.55f), RoundedCornerShape(999.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Diamond,
                                        contentDescription = "Diamonds",
                                        tint = CarromColors.Sky,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = career.formattedDiamonds,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                                        color = CarromColors.Sky,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    // Vault Category Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tabs.forEachIndexed { index, label ->
                            val selected = selectedTab == index
                            Surface(
                                color = if (selected) CarromColors.Gold else CarromColors.SurfaceElevated,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (selected) CarromColors.GoldBright else CarromColors.BorderSubtle,
                                        RoundedCornerShape(999.dp),
                                    )
                                    .clickable { selectedTab = index }
                                    .testTag("vault_tab_$index"),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) CarromColors.OnAccent else CarromColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Tab Contents
            when (selectedTab) {
                // BOARDS (32+)
                0 -> {
                    items(CarromCatalog.boards, key = { it.id }) { board ->
                        val owned = board.id in career.ownedBoards
                        val equipped = career.equippedBoardId == board.id && !career.customBoardEnabled
                        BoardVaultCard(
                            board = board,
                            owned = owned,
                            equipped = equipped,
                            onAction = {
                                if (owned) {
                                    onBuyOrEquipBoard(board.id)
                                } else {
                                    val useDiamonds = board.diamondPrice > 0
                                    val canAfford = if (useDiamonds) career.canAffordDiamonds(board.diamondPrice) else career.canAfford(board.price)
                                    pendingPurchase = PendingVaultPurchase(
                                        title = board.name,
                                        priceLabel = if (useDiamonds) "${board.diamondPrice} 💎 Diamonds" else "${board.price} Coins",
                                        canAfford = canAfford,
                                        onConfirm = { onBuyOrEquipBoard(board.id) },
                                    )
                                }
                            },
                        )
                    }
                }

                // STRIKERS (52+)
                1 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            strikerTiers.forEach { tier ->
                                val selected = strikerFilter == tier
                                Surface(
                                    color = if (selected) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .border(1.dp, if (selected) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(999.dp))
                                        .clickable { strikerFilter = tier },
                                ) {
                                    Text(
                                        text = if (tier == "Diamond") "💎 Diamond" else tier,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) CarromColors.GoldBright else CarromColors.TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    items(filteredStrikers, key = { it.id }) { striker ->
                        val owned = striker.id in career.ownedStrikers
                        val equipped = career.equippedStrikerId == striker.id
                        val level = career.strikerLevel(striker.id)
                        StrikerVaultCard(
                            striker = striker,
                            owned = owned,
                            equipped = equipped,
                            level = level,
                            onBuyOrEquip = {
                                if (owned) {
                                    onBuyOrEquipStriker(striker.id)
                                } else {
                                    val useDiamonds = striker.diamondPrice > 0
                                    val canAfford = if (useDiamonds) career.canAffordDiamonds(striker.diamondPrice) else career.canAfford(striker.price)
                                    pendingPurchase = PendingVaultPurchase(
                                        title = striker.name,
                                        priceLabel = if (useDiamonds) "${striker.diamondPrice} 💎 Diamonds" else "${striker.price} Coins",
                                        canAfford = canAfford,
                                        onConfirm = { onBuyOrEquipStriker(striker.id) },
                                    )
                                }
                            },
                            onUpgrade = {
                                val cost = CarromProgressionCatalog.strikerUpgradeCost(level)
                                pendingPurchase = PendingVaultPurchase(
                                    title = "Upgrade ${striker.name} → Lv.${level + 1}",
                                    priceLabel = "$cost Coins",
                                    canAfford = career.canAfford(cost),
                                    onConfirm = { onUpgradeStriker(striker.id) },
                                )
                            },
                        )
                    }
                }

                // COIN SKINS (204 incl. 24 Diamond Collection)
                2 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            coinCategories.forEach { cat ->
                                val selected = coinFilter == cat
                                Surface(
                                    color = if (selected) CarromColors.Sky.copy(alpha = 0.22f) else CarromColors.SurfaceCard,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .border(1.dp, if (selected) CarromColors.Sky else CarromColors.BorderSubtle, RoundedCornerShape(999.dp))
                                        .clickable { coinFilter = cat },
                                ) {
                                    Text(
                                        text = if (cat == "Diamond") "💎 Diamond (${CarromCatalog.puckSets.count { it.isDiamondCollection }})" else cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) CarromColors.Sky else CarromColors.TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    items(filteredPuckSets, key = { it.id }) { puck ->
                        val owned = puck.id in career.ownedPuckSets
                        val equipped = career.equippedPuckSetId == puck.id
                        PuckSetVaultCard(
                            puck = puck,
                            owned = owned,
                            equipped = equipped,
                            onAction = {
                                if (owned) {
                                    onBuyOrEquipPuckSet(puck.id)
                                } else {
                                    val useDiamonds = puck.diamondPrice > 0
                                    val canAfford = if (useDiamonds) career.canAffordDiamonds(puck.diamondPrice) else career.canAfford(puck.price)
                                    pendingPurchase = PendingVaultPurchase(
                                        title = puck.name,
                                        priceLabel = if (useDiamonds) "${puck.diamondPrice} 💎 Diamonds" else "${puck.price} Coins",
                                        canAfford = canAfford,
                                        onConfirm = { onBuyOrEquipPuckSet(puck.id) },
                                    )
                                }
                            },
                        )
                    }
                }

                // TRAILS (12)
                3 -> {
                    items(CarromCatalog.trailEffects, key = { it.id }) { trail ->
                        val owned = trail.id in career.ownedTrails
                        val equipped = career.equippedTrailId == trail.id
                        TrailVaultCard(
                            trail = trail,
                            owned = owned,
                            equipped = equipped,
                            onAction = {
                                if (owned) {
                                    onBuyOrEquipTrail(trail.id)
                                } else {
                                    pendingPurchase = PendingVaultPurchase(
                                        title = trail.name,
                                        priceLabel = "${trail.price} Coins",
                                        canAfford = career.canAfford(trail.price),
                                        onConfirm = { onBuyOrEquipTrail(trail.id) },
                                    )
                                }
                            },
                        )
                    }
                }

                // BACKGROUNDS (22)
                4 -> {
                    items(CarromCatalog.backgrounds, key = { it.id }) { bg ->
                        val owned = bg.id in career.ownedBackgrounds
                        val equipped = career.equippedBackgroundId == bg.id
                        BackgroundVaultCard(
                            bg = bg,
                            owned = owned,
                            equipped = equipped,
                            onAction = {
                                if (owned) {
                                    onBuyOrEquipBackground(bg.id)
                                } else {
                                    val useDiamonds = bg.diamondPrice > 0
                                    val canAfford = if (useDiamonds) career.canAffordDiamonds(bg.diamondPrice) else career.canAfford(bg.price)
                                    pendingPurchase = PendingVaultPurchase(
                                        title = bg.name,
                                        priceLabel = if (useDiamonds) "${bg.diamondPrice} 💎 Diamonds" else "${bg.price} Coins",
                                        canAfford = canAfford,
                                        onConfirm = { onBuyOrEquipBackground(bg.id) },
                                    )
                                }
                            },
                        )
                    }
                }

                // CUSTOM BOARD COLORS
                5 -> {
                    item {
                        CustomBoardColorStudio(
                            career = career,
                            onApply = onUpdateCustomBoardColors,
                        )
                    }
                }
            }
        }
    }

    pendingPurchase?.let { purchase ->
        AlertDialog(
            onDismissRequest = { pendingPurchase = null },
            containerColor = CarromColors.SurfaceElevated,
            title = {
                Text(
                    text = "Confirm Purchase",
                    style = MaterialTheme.typography.titleLarge,
                    color = CarromColors.Gold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Unlock \"${purchase.title}\" for ${purchase.priceLabel}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CarromColors.TextPrimary,
                    )
                    if (!purchase.canAfford) {
                        Text(
                            text = "You don't have enough balance yet. Win matches, complete missions, or visit the Currency Shop!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.QueenRuby,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        purchase.onConfirm()
                        pendingPurchase = null
                    },
                    enabled = purchase.canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CarromColors.Gold,
                        contentColor = CarromColors.OnAccent,
                    ),
                ) {
                    Text("Unlock & Equip", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPurchase = null }) {
                    Text("Cancel", color = CarromColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun BoardVaultCard(
    board: BoardDesign,
    owned: Boolean,
    equipped: Boolean,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(18.dp), highlightBorder = equipped)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Mini Live Carrom Board Preview
        Canvas(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp)),
        ) {
            drawRoundRect(
                color = board.frameOuter,
                cornerRadius = CornerRadius(14f, 14f),
                size = size,
            )
            val pad = size.width * 0.14f
            drawRoundRect(
                brush = Brush.radialGradient(listOf(board.surfaceLight, board.surfaceDark)),
                topLeft = Offset(pad, pad),
                size = Size(size.width - pad * 2, size.height - pad * 2),
                cornerRadius = CornerRadius(8f, 8f),
            )
            drawCircle(
                color = board.accentRed,
                radius = size.width * 0.12f,
                center = center,
                style = Stroke(width = 2.5f),
            )
            val pOff = pad + size.width * 0.08f
            val pRad = size.width * 0.06f
            listOf(
                Offset(pOff, pOff),
                Offset(size.width - pOff, pOff),
                Offset(pOff, size.height - pOff),
                Offset(size.width - pOff, size.height - pOff),
            ).forEach { pt ->
                drawCircle(color = Color(0xFF0A0A0D), radius = pRad, center = pt)
                drawCircle(color = board.pocketRing, radius = pRad, center = pt, style = Stroke(width = 1.5f))
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = board.name,
                style = MaterialTheme.typography.titleSmall,
                color = CarromColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = board.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CarromColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (board.diamondPrice > 0) {
                Text(
                    text = "💎 Exclusive Collection",
                    style = MaterialTheme.typography.labelSmall,
                    color = CarromColors.Sky,
                )
            }
        }

        VaultActionButton(
            owned = owned,
            equipped = equipped,
            coinPrice = board.price,
            diamondPrice = board.diamondPrice,
            onClick = onAction,
        )
    }
}

@Composable
private fun StrikerVaultCard(
    striker: StrikerDesign,
    owned: Boolean,
    equipped: Boolean,
    level: Int,
    onBuyOrEquip: () -> Unit,
    onUpgrade: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(18.dp), highlightBorder = equipped)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StrikerEmblemBadge(design = striker, modifier = Modifier.size(56.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = striker.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = CarromColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        color = if (striker.diamondPrice > 0) CarromColors.Sky.copy(alpha = 0.2f) else CarromColors.Gold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = striker.tier.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (striker.diamondPrice > 0) CarromColors.Sky else CarromColors.Gold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "Force ${striker.force} • Aim ${striker.aim} • Glide ${striker.glide}" + if (owned) " • Lv.$level" else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                    color = CarromColors.TextSecondary,
                )
            }
            VaultActionButton(
                owned = owned,
                equipped = equipped,
                coinPrice = striker.price,
                diamondPrice = striker.diamondPrice,
                onClick = onBuyOrEquip,
            )
        }

        if (owned && level < CarromProgressionCatalog.MAX_STRIKER_LEVEL) {
            val cost = CarromProgressionCatalog.strikerUpgradeCost(level)
            OutlinedButton(
                onClick = onUpgrade,
                modifier = Modifier.fillMaxWidth().height(36.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Icon(Icons.Default.Upgrade, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Upgrade to Lv.${level + 1} ($cost Coins)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CarromColors.Emerald,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun PuckSetVaultCard(
    puck: PuckSetDesign,
    owned: Boolean,
    equipped: Boolean,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(18.dp), highlightBorder = equipped || puck.isDiamondCollection)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Mini 3-Coin Preview (White, Queen, Black)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            MiniCoinPreview(fill = puck.whiteFill, rim = puck.whiteRim)
            MiniCoinPreview(fill = puck.queenFill, rim = puck.queenRim)
            MiniCoinPreview(fill = puck.blackFill, rim = puck.blackRim)
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = puck.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = CarromColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (puck.isDiamondCollection) {
                    Text(
                        text = "💎",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Text(
                text = "${puck.category} • ${puck.subtitle}",
                style = MaterialTheme.typography.bodySmall,
                color = CarromColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        VaultActionButton(
            owned = owned,
            equipped = equipped,
            coinPrice = puck.price,
            diamondPrice = puck.diamondPrice,
            onClick = onAction,
        )
    }
}

@Composable
private fun MiniCoinPreview(fill: Color, rim: Color) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, rim, CircleShape),
    )
}

@Composable
private fun TrailVaultCard(
    trail: TrailFxDesign,
    owned: Boolean,
    equipped: Boolean,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(18.dp), highlightBorder = equipped)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(trail.primaryColor, trail.secondaryColor, trail.sparkColor))
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(trail.name, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary)
            Text(trail.subtitle, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        VaultActionButton(owned = owned, equipped = equipped, coinPrice = trail.price, diamondPrice = 0, onClick = onAction)
    }
}

@Composable
private fun BackgroundVaultCard(
    bg: BackgroundThemeDesign,
    owned: Boolean,
    equipped: Boolean,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(18.dp), highlightBorder = equipped)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(bg.topColor, bg.midColor, bg.bottomColor)))
                .border(1.dp, CarromColors.BorderGold, RoundedCornerShape(14.dp)),
        ) {
            if (bg.drawableRes != null) {
                Image(
                    painter = painterResource(id = bg.drawableRes),
                    contentDescription = bg.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(bg.name, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary)
            Text(bg.subtitle, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        VaultActionButton(owned = owned, equipped = equipped, coinPrice = bg.price, diamondPrice = bg.diamondPrice, onClick = onAction)
    }
}

@Composable
private fun CustomBoardColorStudio(
    career: CareerProfile,
    onApply: (Boolean, Long, Long, Long) -> Unit,
) {
    var enabled by remember(career.customBoardEnabled) { mutableStateOf(career.customBoardEnabled) }
    var surfaceHex by remember(career.customBoardSurfaceHex) { mutableStateOf(career.customBoardSurfaceHex) }
    var frameHex by remember(career.customBoardFrameHex) { mutableStateOf(career.customBoardFrameHex) }
    var accentHex by remember(career.customBoardAccentHex) { mutableStateOf(career.customBoardAccentHex) }

    val surfacePresets = listOf(0xFFF3DEC0L, 0xFFE8F5E9L, 0xFFE0F2FEL, 0xFFFCE7F3L, 0xFF1E293BL, 0xFFFEF3C7L)
    val framePresets = listOf(0xFF3A1F14L, 0xFF0F172AL, 0xFF064E3BL, 0xFF4C0519L, 0xFF2E1065L, 0xFF78350FL)
    val accentPresets = listOf(0xFFD4AF37L, 0xFF38BDF8L, 0xFFEC4899L, 0xFF10B981L, 0xFFEF4444L, 0xFFA855F7L)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(20.dp), highlightBorder = enabled)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = CarromColors.Gold)
                Column {
                    Text("Custom Board Colors", style = MaterialTheme.typography.titleMedium, color = CarromColors.TextPrimary)
                    Text("Design your own offline board palette", style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary)
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    onApply(it, surfaceHex, frameHex, accentHex)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = CarromColors.OnAccent, checkedTrackColor = CarromColors.Gold),
            )
        }

        // Live Board Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(frameHex))
                .padding(14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(surfaceHex))
                    .border(2.dp, Color(accentHex), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, Color(accentHex), CircleShape),
                )
            }
        }

        ColorSwatchRow("Board Surface", surfacePresets, surfaceHex) { surfaceHex = it; onApply(enabled, surfaceHex, frameHex, accentHex) }
        ColorSwatchRow("Outer Wood Frame", framePresets, frameHex) { frameHex = it; onApply(enabled, surfaceHex, frameHex, accentHex) }
        ColorSwatchRow("Lines & Accent", accentPresets, accentHex) { accentHex = it; onApply(enabled, surfaceHex, frameHex, accentHex) }

        Button(
            onClick = {
                enabled = true
                onApply(true, surfaceHex, frameHex, accentHex)
            },
            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Apply Custom Board Palette", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    swatches: List<Long>,
    selectedHex: Long,
    onSelect: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            swatches.forEach { hex ->
                val selected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) CarromColors.GoldBright else CarromColors.BorderSubtle,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultActionButton(
    owned: Boolean,
    equipped: Boolean,
    coinPrice: Int,
    diamondPrice: Int,
    onClick: () -> Unit,
) {
    val bg = when {
        equipped -> CarromColors.Emerald.copy(alpha = 0.22f)
        owned -> CarromColors.Gold.copy(alpha = 0.20f)
        diamondPrice > 0 -> CarromColors.Sky.copy(alpha = 0.22f)
        else -> CarromColors.Amber.copy(alpha = 0.20f)
    }
    val border = when {
        equipped -> CarromColors.Emerald
        owned -> CarromColors.Gold
        diamondPrice > 0 -> CarromColors.Sky
        else -> CarromColors.Amber
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .springPressable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when {
                equipped -> {
                    Icon(Icons.Default.Check, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(14.dp))
                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = CarromColors.Emerald, fontWeight = FontWeight.Bold)
                }
                owned -> {
                    Text("EQUIP", style = MaterialTheme.typography.labelSmall, color = CarromColors.GoldBright, fontWeight = FontWeight.Bold)
                }
                diamondPrice > 0 -> {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = CarromColors.Sky, modifier = Modifier.size(13.dp))
                    Text("$diamondPrice 💎", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Sky, fontWeight = FontWeight.Bold)
                }
                else -> {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(13.dp))
                    Text("$coinPrice", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Amber, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

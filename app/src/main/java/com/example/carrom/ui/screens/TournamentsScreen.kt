package com.example.carrom.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.TournamentCup
import com.example.carrom.ui.components.goldShimmerSweep
import com.example.carrom.ui.components.staggeredEntrance
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.LocalCarromPalette
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface

@Composable
fun TournamentsScreen(
    career: CareerProfile,
    onStartOrContinueCup: (String) -> Boolean,
) {
    val palette = LocalCarromPalette.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Trophy Championship Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .staggeredEntrance(0)
                        .clip(RoundedCornerShape(22.dp))
                        .goldShimmerSweep()
                        .border(1.2.dp, CarromColors.BorderGold, RoundedCornerShape(22.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_carrom_trophy_banner_1795206114645),
                        contentDescription = "Championship Cups",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        palette.bgDeep.copy(alpha = 0.38f),
                                        palette.bgDeep.copy(alpha = 0.94f),
                                    )
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                color = CarromColors.Gold.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "${career.wonTrophies.size} / ${CarromCatalog.tournaments.size} TROPHIES",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                    color = CarromColors.GoldBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Surface(
                                color = CarromColors.SurfaceElevated.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (career.unlimitedCoins) Icons.Default.AllInclusive else Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = if (career.unlimitedCoins) CarromColors.Emerald else CarromColors.Amber,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = career.formattedCoins,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                        color = if (career.unlimitedCoins) CarromColors.Emerald else CarromColors.TextPrimary,
                                    )
                                }
                            }
                        }
                        Text(
                            text = "OFFLINE CHAMPIONSHIPS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = "Win 3 knockout rounds (QF → SF → Final) across 6 cups to claim Trophies & Jackpots!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.TextSecondary,
                        )
                    }
                }
            }

            itemsIndexed(CarromCatalog.tournaments, key = { _, cup -> cup.id }) { idx, cup ->
                val activeRound = career.tournamentProgress[cup.id]
                val isWon = cup.id in career.wonTrophies
                TournamentCupCard(
                    cup = cup,
                    activeRoundIndex = activeRound,
                    isTrophyWon = isWon,
                    career = career,
                    onClickAction = { onStartOrContinueCup(cup.id) },
                    modifier = Modifier.staggeredEntrance(idx + 1),
                )
            }
        }
    }
}

@Composable
private fun TournamentCupCard(
    cup: TournamentCup,
    activeRoundIndex: Int?,
    isTrophyWon: Boolean,
    career: CareerProfile,
    onClickAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInProgress = activeRoundIndex != null && activeRoundIndex in cup.rounds.indices
    val canAfford = isInProgress || career.canAfford(cup.entryFee)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(20.dp), highlightBorder = isInProgress || isTrophyWon)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(cup.accentColor.copy(alpha = 0.18f))
                        .border(1.dp, cup.accentColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = cup.trophyTitle,
                        tint = cup.accentColor,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = cup.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isTrophyWon) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Trophy Won",
                                tint = CarromColors.GoldBright,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = cup.accentColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = cup.format.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = cup.accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = cup.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "PRIZE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CarromColors.TextSecondary,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = CarromColors.Amber,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "${cup.prizeCoins}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont),
                        color = CarromColors.Amber,
                    )
                }
                if (cup.prizeDiamonds > 0) {
                    Text(
                        text = "+${cup.prizeDiamonds} 💎",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                        color = CarromColors.Sky,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // 3-Stage Knockout Bracket Strip (QF -> SF -> FINAL)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            cup.rounds.forEachIndexed { idx, (_, diff) ->
                val isCompleted = activeRoundIndex != null && idx < activeRoundIndex
                val isCurrent = activeRoundIndex == idx
                val stageBg = when {
                    isCompleted -> CarromColors.Emerald.copy(alpha = 0.22f)
                    isCurrent -> cup.accentColor.copy(alpha = 0.22f)
                    else -> CarromColors.BgMid.copy(alpha = 0.7f)
                }
                val stageBorder = when {
                    isCompleted -> CarromColors.Emerald
                    isCurrent -> cup.accentColor
                    else -> CarromColors.BorderSubtle
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(stageBg)
                        .border(1.dp, stageBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = when (idx) {
                            0 -> "QF"
                            1 -> "SF"
                            else -> "FINAL"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent || isCompleted) CarromColors.TextPrimary else CarromColors.TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = diff.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) CarromColors.Emerald else diff.badgeColor,
                        maxLines = 1,
                    )
                }
            }
        }

        Button(
            onClick = onClickAction,
            enabled = canAfford,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isInProgress) CarromColors.Emerald else CarromColors.Gold,
                contentColor = CarromColors.OnAccent,
                disabledContainerColor = CarromColors.SurfaceElevated,
                disabledContentColor = CarromColors.TextSecondary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("tournament_play_${cup.id}"),
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when {
                    isInProgress -> {
                        val roundTitle = cup.rounds[activeRoundIndex!!].first
                        "Continue • Play $roundTitle"
                    }
                    career.unlimitedCoins -> "Enter Cup (∞ Free)"
                    canAfford -> "Enter Cup (${cup.entryFee} Coins)"
                    else -> "Need ${cup.entryFee} Coins"
                },
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

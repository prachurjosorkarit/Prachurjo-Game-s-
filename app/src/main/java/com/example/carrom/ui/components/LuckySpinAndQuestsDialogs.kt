package com.example.carrom.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromProgressionCatalog
import com.example.carrom.model.CarromRuleSet
import com.example.carrom.model.SpinSlice
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Interactive Animated 8-Slice Lucky Spin Wheel Modal (100% Offline).
 */
@Composable
fun LuckySpinWheelDialog(
    career: CareerProfile,
    freeSpinsLeft: Int,
    onReserveSpin: () -> Pair<Int, SpinSlice>?,
    onPlayTick: () -> Unit,
    onFinalizeReward: (SpinSlice) -> Unit,
    onDismiss: () -> Unit,
) {
    val slices = CarromProgressionCatalog.spinSlices
    val sliceSweep = 360f / slices.size
    val rotationAnim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var isSpinning by remember { mutableStateOf(false) }
    var lastWonSlice by remember { mutableStateOf<SpinSlice?>(null) }

    val bulbPulse by rememberInfiniteTransition(label = "wheel_bulbs").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "bulb_phase",
    )

    Dialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(26.dp))
                .clubCardSurface(shape = RoundedCornerShape(26.dp), highlightBorder = true)
                .padding(18.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(24.dp))
                        Column {
                            Text(
                                text = "LUCKY SPIN WHEEL",
                                style = MaterialTheme.typography.titleMedium,
                                color = CarromColors.GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (freeSpinsLeft > 0) "$freeSpinsLeft Free Spins Left Today" else if (career.unlimitedCoins) "Unlimited Free VIP Spins (∞)" else "Extra Spin: ${CarromProgressionCatalog.EXTRA_SPIN_COST} Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = CarromColors.TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (!isSpinning) onDismiss() },
                        modifier = Modifier.size(44.dp).testTag("spin_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Spin Wheel", tint = CarromColors.TextSecondary)
                    }
                }

                // Animated Canvas Wheel + Top Pointer Needle
                Box(
                    modifier = Modifier
                        .size(268.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = (size.minDimension / 2f) - 10f
                        val wheelR = outerR - 14f
                        val deg = rotationAnim.value

                        // Outer golden marquee bezel
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFFDE68A), Color(0xFFB45309), Color(0xFF451A03)),
                                center = Offset(cx, cy),
                                radius = outerR,
                            ),
                            radius = outerR,
                            center = Offset(cx, cy),
                        )

                        // Twinkling marquee LED bulbs around rim
                        for (b in 0 until 16) {
                            val angleRad = Math.toRadians(b * 22.5)
                            val bx = cx + (cos(angleRad) * (outerR - 7f)).toFloat()
                            val by = cy + (sin(angleRad) * (outerR - 7f)).toFloat()
                            val lit = if (b % 2 == 0) bulbPulse else 1f - bulbPulse
                            drawCircle(
                                color = Color(0xFFFFFBEB).copy(alpha = 0.35f + lit * 0.65f),
                                radius = 3.5f,
                                center = Offset(bx, by),
                            )
                        }

                        // Rotating pie wedges
                        rotate(degrees = deg, pivot = Offset(cx, cy)) {
                            slices.forEachIndexed { idx, slice ->
                                val startAngle = -90f - (sliceSweep / 2f) + idx * sliceSweep
                                drawArc(
                                    color = slice.accentColor,
                                    startAngle = startAngle,
                                    sweepAngle = sliceSweep,
                                    useCenter = true,
                                    topLeft = Offset(cx - wheelR, cy - wheelR),
                                    size = Size(wheelR * 2f, wheelR * 2f),
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.25f),
                                    startAngle = startAngle,
                                    sweepAngle = sliceSweep,
                                    useCenter = true,
                                    topLeft = Offset(cx - wheelR, cy - wheelR),
                                    size = Size(wheelR * 2f, wheelR * 2f),
                                    style = Stroke(width = 2.2f),
                                )

                                // Prize text rotated along slice bisector
                                val midAngleDeg = startAngle + sliceSweep / 2f
                                val midRad = midAngleDeg * PI / 180.0
                                val textR = wheelR * 0.63f
                                val tx = cx + (cos(midRad) * textR).toFloat()
                                val ty = cy + (sin(midRad) * textR).toFloat()

                                drawContext.canvas.nativeCanvas.save()
                                drawContext.canvas.nativeCanvas.rotate(midAngleDeg + 90f, tx, ty)
                                val titlePaint = Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textSize = wheelR * 0.145f
                                    textAlign = Paint.Align.CENTER
                                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                    isAntiAlias = true
                                    setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(180, 0, 0, 0))
                                }
                                val subPaint = Paint().apply {
                                    color = android.graphics.Color.argb(235, 255, 248, 220)
                                    textSize = wheelR * 0.085f
                                    textAlign = Paint.Align.CENTER
                                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                    isAntiAlias = true
                                }
                                drawContext.canvas.nativeCanvas.drawText(slice.label, tx, ty, titlePaint)
                                drawContext.canvas.nativeCanvas.drawText(slice.subLabel, tx, ty + wheelR * 0.115f, subPaint)
                                drawContext.canvas.nativeCanvas.restore()
                            }
                        }

                        // Center jewel hub
                        drawCircle(color = Color(0xFF0F172A), radius = wheelR * 0.22f, center = Offset(cx, cy))
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))),
                            radius = wheelR * 0.18f,
                            center = Offset(cx, cy),
                        )

                        // Top fixed gold pointer needle
                        val pointer = Path().apply {
                            moveTo(cx, cy - wheelR + 14f)
                            lineTo(cx - 14f, cy - outerR - 4f)
                            lineTo(cx + 14f, cy - outerR - 4f)
                            close()
                        }
                        drawPath(pointer, color = Color(0xFFFDE047))
                        drawPath(pointer, color = Color(0xFF78350F), style = Stroke(width = 2.5f))
                    }
                }

                AnimatedVisibility(
                    visible = lastWonSlice != null && !isSpinning,
                    enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.85f),
                ) {
                    val won = lastWonSlice
                    if (won != null) {
                        Surface(
                            color = won.accentColor.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, won.accentColor, RoundedCornerShape(14.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "WON: ${won.label} ${won.subLabel}" + if (won.xp > 0 && won.coins > 0) " + ${won.xp} XP" else "",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = OxaniumNumFont),
                                    color = CarromColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isSpinning) return@Button
                        val pick = onReserveSpin() ?: return@Button
                        val (targetIdx, slice) = pick
                        isSpinning = true
                        lastWonSlice = null
                        scope.launch {
                            val currentMod = rotationAnim.value.mod(360f)
                            // Slice center is at angle (-90 + idx * sliceSweep); rotating wheel by -(idx * sliceSweep) aligns it at top (-90)
                            val desiredMod = (360f - (targetIdx * sliceSweep)).mod(360f)
                            val deltaMod = (desiredMod - currentMod + 360f).mod(360f)
                            val extraTurns = 360f * 6f
                            val targetAngle = rotationAnim.value + extraTurns + deltaMod
                            var lastTickBucket = floor(rotationAnim.value / sliceSweep).toInt()

                            rotationAnim.animateTo(
                                targetValue = targetAngle,
                                animationSpec = tween(
                                    durationMillis = 3900,
                                    easing = CubicBezierEasing(0.14f, 0.86f, 0.22f, 1.0f),
                                ),
                            ) {
                                val bucket = floor(value / sliceSweep).toInt()
                                if (bucket != lastTickBucket) {
                                    lastTickBucket = bucket
                                    onPlayTick()
                                }
                            }
                            lastWonSlice = slice
                            isSpinning = false
                            onFinalizeReward(slice)
                        }
                    },
                    enabled = !isSpinning,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CarromColors.Amber,
                        contentColor = CarromColors.OnAccent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("lucky_spin_fire_button"),
                ) {
                    Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            isSpinning -> "SPINNING..."
                            freeSpinsLeft > 0 -> "FREE SPIN ($freeSpinsLeft LEFT)"
                            career.unlimitedCoins -> "VIP FREE SPIN (∞)"
                            else -> "SPIN FOR ${CarromProgressionCatalog.EXTRA_SPIN_COST} COINS"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

/**
 * Daily Missions & Quest Rewards Modal (4 offline daily objectives).
 */
@Composable
fun DailyMissionsDialog(
    career: CareerProfile,
    onClaimMission: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 480.dp)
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
                    Icon(Icons.Default.TaskAlt, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(24.dp))
                    Column {
                        Text("DAILY MISSIONS", style = MaterialTheme.typography.titleMedium, color = CarromColors.GoldBright, fontWeight = FontWeight.ExtraBold)
                        Text("Resets every day • Claim bonus Coins & XP", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp).testTag("missions_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close Daily Missions", tint = CarromColors.TextSecondary)
                }
            }

            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CarromProgressionCatalog.dailyMissions.forEach { mission ->
                    val progress = mission.progressSelector(career).coerceAtMost(mission.target)
                    val completed = progress >= mission.target
                    val claimed = mission.id in career.claimedDailyMissions
                    val frac = (progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CarromColors.SurfaceCard)
                            .border(
                                1.dp,
                                when {
                                    claimed -> CarromColors.Emerald.copy(alpha = 0.45f)
                                    completed -> CarromColors.Amber
                                    else -> CarromColors.BorderSubtle
                                },
                                RoundedCornerShape(16.dp),
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mission.title, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text(mission.description, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            when {
                                claimed -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Claimed", tint = CarromColors.Emerald, modifier = Modifier.size(18.dp))
                                        Text("CLAIMED", style = MaterialTheme.typography.labelSmall, color = CarromColors.Emerald, fontWeight = FontWeight.Bold)
                                    }
                                }
                                completed -> {
                                    Button(
                                        onClick = { onClaimMission(mission.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Amber, contentColor = CarromColors.OnAccent),
                                        modifier = Modifier.height(38.dp).testTag("claim_mission_${mission.id}"),
                                    ) {
                                        Text("CLAIM", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                else -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CarromColors.Amber, modifier = Modifier.size(15.dp))
                                        Text("+${mission.rewardCoins}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont), color = CarromColors.Amber)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(CarromColors.BgMid),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (completed) CarromColors.Emerald else CarromColors.Gold),
                                )
                            }
                            Text(
                                text = "$progress / ${mission.target}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                color = CarromColors.TextPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4-Player 2v2 Doubles Setup Dialog (South & North = Team White, West & East = Team Black).
 */
@Composable
fun FourPlayerSetupDialog(
    defaultSouth: String,
    onDismiss: () -> Unit,
    onStart: (String, String, String, String, CarromRuleSet) -> Unit,
) {
    var south by remember { mutableStateOf(defaultSouth.ifBlank { "South" }) }
    var north by remember { mutableStateOf("North") }
    var west by remember { mutableStateOf("West") }
    var east by remember { mutableStateOf("East") }
    var ruleSet by remember { mutableStateOf(CarromRuleSet.CLASSIC) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarromColors.SurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = CarromColors.GoldBright)
                Column {
                    Text("4-Player 2v2 Doubles", style = MaterialTheme.typography.headlineSmall, color = CarromColors.Gold)
                    Text("All 4 board baselines active clockwise!", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("TEAM WHITE (South & North)", style = MaterialTheme.typography.labelMedium, color = CarromColors.GoldBright)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = south,
                        onValueChange = { south = it.take(12) },
                        label = { Text("South (P1)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CarromColors.Gold, unfocusedBorderColor = CarromColors.BorderSubtle),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = north,
                        onValueChange = { north = it.take(12) },
                        label = { Text("North (P3)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CarromColors.Gold, unfocusedBorderColor = CarromColors.BorderSubtle),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text("TEAM BLACK (West & East)", style = MaterialTheme.typography.labelMedium, color = CarromColors.Sky)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = west,
                        onValueChange = { west = it.take(12) },
                        label = { Text("West (P2)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CarromColors.Sky, unfocusedBorderColor = CarromColors.BorderSubtle),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = east,
                        onValueChange = { east = it.take(12) },
                        label = { Text("East (P4)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CarromColors.Sky, unfocusedBorderColor = CarromColors.BorderSubtle),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CarromRuleSet.entries.forEach { r ->
                        val active = r == ruleSet
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) CarromColors.Gold.copy(alpha = 0.22f) else CarromColors.SurfaceCard)
                                .border(1.dp, if (active) CarromColors.Gold else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { ruleSet = r }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = r.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) CarromColors.GoldBright else CarromColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(south, west, north, east, ruleSet) },
                colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                modifier = Modifier.testTag("start_four_player_button"),
            ) {
                Text("Start 2v2 Match", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CarromColors.TextSecondary)
            }
        },
    )
}

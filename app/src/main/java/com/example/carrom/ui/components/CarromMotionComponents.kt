package com.example.carrom.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.carrom.model.AppNotification
import com.example.carrom.model.BannerTone
import com.example.carrom.model.InGameNotice
import com.example.carrom.model.PlayerEmote
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.LocalCarromPalette
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Liquid-Glass spring press & long-press tactile modifier.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.springPressable(
    enabled: Boolean = true,
    onLongPress: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    var longPressBoost by remember { mutableStateOf(false) }

    LaunchedEffect(longPressBoost) {
        if (longPressBoost) {
            delay(220L)
            longPressBoost = false
        }
    }

    val scale by animateFloatAsState(
        targetValue = when {
            longPressBoost -> 1.045f
            isPressed -> 0.945f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "spring_press_scale",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .combinedClickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            onLongClick = if (onLongPress != null) {
                {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    longPressBoost = true
                    onLongPress()
                }
            } else {
                null
            },
        )
}

data class FloatingNavItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val longPressHint: String,
)

/**
 * Signature Floating Liquid-Glass Pill Navigation Bar
 * with TRUE Long-Press & Drag-to-Move Liquid Scrubbing Animation:
 * - Tap any tab -> snappy spring bounce & magnetic pill glide
 * - Long-press & drag horizontally across the dock -> the glowing liquid pill lifts,
 *   magnifies, follows your finger smoothly in real time with haptic detents,
 *   displays a floating frosted preview tooltip above your thumb, and snaps cleanly on release!
 * - Long-press without dragging -> haptic pop-lift + quick status notification!
 */
@Composable
fun FloatingGlassNavBar(
    items: List<FloatingNavItem>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onLongPressItem: (FloatingNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val pillShape = RoundedCornerShape(999.dp)

    val latestItems by rememberUpdatedState(items)
    val latestSelected by rememberUpdatedState(selectedIndex)
    val latestOnSelect by rememberUpdatedState(onSelectIndex)
    val latestOnLongPress by rememberUpdatedState(onLongPressItem)

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    var hoveredIndex by remember { mutableIntStateOf(selectedIndex) }
    var longPopIdx by remember { mutableIntStateOf(-1) }

    LaunchedEffect(longPopIdx) {
        if (longPopIdx >= 0) {
            delay(260L)
            longPopIdx = -1
        }
    }

    val activeVisualIndex = if (isScrubbing) hoveredIndex else selectedIndex
    val count = items.size.coerceAtLeast(1)

    // Smooth liquid pill fractional slot position (0 .. count-1)
    val animatedSlot by animateFloatAsState(
        targetValue = if (isScrubbing) scrubFraction.coerceIn(0f, (count - 1).toFloat()) else selectedIndex.coerceIn(0, count - 1).toFloat(),
        animationSpec = if (isScrubbing) {
            spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "liquid_nav_slot",
    )

    val pillLiftScaleX by animateFloatAsState(
        targetValue = if (isScrubbing) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pill_scale_x",
    )
    val pillLiftScaleY by animateFloatAsState(
        targetValue = if (isScrubbing) 1.13f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pill_scale_y",
    )
    val dockLiftScale by animateFloatAsState(
        targetValue = if (isScrubbing) 1.025f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "dock_scale",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Floating Magnifier Tooltip Pill while Long-Press Dragging!
        AnimatedVisibility(
            visible = isScrubbing && hoveredIndex in items.indices,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = 0.65f)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.85f),
        ) {
            val previewItem = items.getOrNull(hoveredIndex) ?: items.first()
            Row(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .shadow(12.dp, pillShape, spotColor = palette.gold.copy(alpha = 0.45f))
                    .clip(pillShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.navGlassTop, palette.surfaceElevated)
                        )
                    )
                    .border(1.2.dp, palette.gold.copy(alpha = 0.78f), pillShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    imageVector = previewItem.selectedIcon,
                    contentDescription = null,
                    tint = palette.goldBright,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = previewItem.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .height(68.dp)
                .graphicsLayer {
                    scaleX = dockLiftScale
                    scaleY = dockLiftScale
                }
                .shadow(
                    elevation = if (isScrubbing) 24.dp else 18.dp,
                    shape = pillShape,
                    ambientColor = Color.Black.copy(alpha = 0.72f),
                    spotColor = palette.gold.copy(alpha = if (isScrubbing) 0.48f else 0.28f),
                )
                .clip(pillShape)
                .background(
                    Brush.verticalGradient(
                        listOf(palette.navGlassTop, palette.navGlassBottom)
                    )
                )
                .border(
                    width = if (isScrubbing) 1.5.dp else 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            palette.gold.copy(alpha = if (isScrubbing) 0.85f else 0.52f),
                            Color.White.copy(alpha = 0.10f),
                        )
                    ),
                    shape = pillShape,
                )
                .padding(5.dp)
                .pointerInput(count) {
                    val innerPadPx = with(density) { 5.dp.toPx() }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val totalW = (size.width - innerPadPx * 2f).coerceAtLeast(1f)
                        val tabW = totalW / count

                        fun indexAtX(px: Float): Int {
                            val rel = (px - innerPadPx).coerceIn(0f, totalW - 1f)
                            return (rel / tabW).toInt().coerceIn(0, count - 1)
                        }

                        fun fractionAtX(px: Float): Float {
                            val rel = (px - innerPadPx - tabW * 0.5f) / tabW
                            return rel.coerceIn(0f, (count - 1).toFloat())
                        }

                        val startX = down.position.x
                        val startIdx = indexAtX(startX)
                        val downTime = System.currentTimeMillis()
                        var hasDragged = false
                        var longHoldTriggered = false
                        var lastHover = startIdx

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                            val elapsed = System.currentTimeMillis() - downTime
                            val movedX = abs(change.position.x - startX)

                            if (!change.pressed) {
                                change.consume()
                                val releaseIdx = indexAtX(change.position.x)
                                if (hasDragged) {
                                    isScrubbing = false
                                    if (releaseIdx != latestSelected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    latestOnSelect(releaseIdx)
                                } else if (elapsed >= 340L || longHoldTriggered) {
                                    isScrubbing = false
                                    longPopIdx = releaseIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    latestOnSelect(releaseIdx)
                                    latestItems.getOrNull(releaseIdx)?.let(latestOnLongPress)
                                } else {
                                    isScrubbing = false
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnSelect(releaseIdx)
                                }
                                break
                            }

                            // Activate live liquid-scrub drag when moving > 12px OR holding > 200ms
                            if (!isScrubbing && (movedX > 12f || elapsed >= 200L)) {
                                isScrubbing = true
                                longHoldTriggered = elapsed >= 200L
                                hoveredIndex = indexAtX(change.position.x)
                                scrubFraction = fractionAtX(change.position.x)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }

                            if (movedX > 12f) {
                                hasDragged = true
                            }

                            if (isScrubbing) {
                                scrubFraction = fractionAtX(change.position.x)
                                val curIdx = indexAtX(change.position.x)
                                if (curIdx != lastHover) {
                                    lastHover = curIdx
                                    hoveredIndex = curIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnSelect(curIdx)
                                }
                                change.consume()
                            }
                        }
                    }
                },
        ) {
            val tabWidth = maxWidth / count
            val tabWidthPx = with(density) { tabWidth.toPx() }

            // Liquid Glowing Active Pill Indicator (follows finger smoothly during drag/scrub!)
            Box(
                modifier = Modifier
                    .offset { IntOffset((animatedSlot * tabWidthPx).roundToInt(), 0) }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = pillLiftScaleX
                        scaleY = pillLiftScaleY
                    }
                    .clip(pillShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.goldBright.copy(alpha = 0.96f),
                                palette.gold.copy(alpha = 0.94f),
                            )
                        )
                    )
                    .border(
                        width = if (isScrubbing) 1.5.dp else 1.dp,
                        color = Color.White.copy(alpha = if (isScrubbing) 0.72f else 0.45f),
                        shape = pillShape,
                    ),
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { idx, item ->
                    val selected = idx == activeVisualIndex
                    val isLongPopped = idx == longPopIdx

                    val itemScale by animateFloatAsState(
                        targetValue = when {
                            isLongPopped -> 1.18f
                            isScrubbing && selected -> 1.12f
                            selected -> 1.04f
                            else -> 0.94f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "nav_item_scale_$idx",
                    )

                    val contentColor by animateColorAsState(
                        targetValue = if (selected) palette.onAccent else palette.textSecondary,
                        animationSpec = tween(160),
                        label = "nav_item_color_$idx",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp),
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                            ),
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Upgraded Floating Liquid-Glass Top Notification Banner:
 * - Spring slide-down + scale entrance at the top of the screen
 * - Categorized glowing icon badge (GOLD, SUCCESS, QUEEN, FOUL, NEUTRAL)
 * - Auto-dismissing progress bar (3.2s) + tap anywhere to dismiss early
 */
@Composable
fun CarromTopNotificationBanner(
    notification: AppNotification?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    val progress = remember { Animatable(1f) }

    LaunchedEffect(notification?.id) {
        if (notification != null) {
            progress.snapTo(1f)
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 3200, easing = LinearEasing),
            )
            onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = notification != null,
            enter = slideInVertically(
                initialOffsetY = { -it - 40 },
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            ) + fadeIn(tween(180)) + scaleIn(initialScale = 0.92f),
            exit = slideOutVertically(
                targetOffsetY = { -it - 40 },
                animationSpec = tween(200),
            ) + fadeOut(tween(160)),
        ) {
            val n = notification ?: return@AnimatedVisibility
            val (accent, icon) = when (n.tone) {
                BannerTone.GOLD -> palette.amber to Icons.Default.EmojiEvents
                BannerTone.SUCCESS -> palette.emerald to Icons.Default.CheckCircle
                BannerTone.QUEEN -> palette.queenRuby to Icons.Default.AutoAwesome
                BannerTone.FOUL -> Color(0xFFEF4444) to Icons.Default.Warning
                BannerTone.NEUTRAL -> palette.gold to Icons.Default.NotificationsActive
            }
            val bannerShape = RoundedCornerShape(18.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .shadow(18.dp, bannerShape, spotColor = accent.copy(alpha = 0.45f))
                    .clip(bannerShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                palette.navGlassTop.copy(alpha = 0.97f),
                                palette.surfaceCard.copy(alpha = 0.97f),
                            )
                        )
                    )
                    .border(1.2.dp, accent.copy(alpha = 0.68f), bannerShape)
                    .clickable { onDismiss() }
                    .testTag("top_notification_banner"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = n.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = n.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                // Shrinking liquid progress timer bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.06f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(accent),
                    )
                }
            }
        }
    }
}

/**
 * Floating In-Match Callout Banner over the upper board area for thrilling moments
 * (YOUR TURN!, NICE SHOT!, DOUBLE POCKET!, QUEEN COVERED!, MATCH POINT!, HURRY UP!, STRIKER FOUL!).
 */
@Composable
fun MatchCalloutOverlay(
    title: String?,
    subtitle: String?,
    tone: BannerTone,
    tick: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(tick) {
        if (tick > 0 && !title.isNullOrBlank()) {
            visible = true
            delay(1650L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && !title.isNullOrBlank(),
        enter = fadeIn(tween(140)) + scaleIn(
            initialScale = 0.68f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        ) + slideInVertically(initialOffsetY = { -it / 2 }),
        exit = fadeOut(tween(240)) + scaleOut(targetScale = 0.90f),
        modifier = modifier,
    ) {
        val (accent, icon) = when (tone) {
            BannerTone.GOLD -> palette.amber to Icons.Default.EmojiEvents
            BannerTone.SUCCESS -> palette.emerald to Icons.Default.CheckCircle
            BannerTone.QUEEN -> palette.queenRuby to Icons.Default.AutoAwesome
            BannerTone.FOUL -> Color(0xFFEF4444) to Icons.Default.Warning
            BannerTone.NEUTRAL -> palette.gold to Icons.Default.NotificationsActive
        }
        val pillShape = RoundedCornerShape(18.dp)
        Row(
            modifier = Modifier
                .shadow(16.dp, pillShape, spotColor = accent.copy(alpha = 0.60f))
                .clip(pillShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            palette.navGlassTop.copy(alpha = 0.95f),
                            palette.navGlassBottom.copy(alpha = 0.95f),
                        )
                    )
                )
                .border(1.5.dp, accent, pillShape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f))
                    .border(1.dp, accent.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = title.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Live In-Game Notification Feed Stack (just like Carrom Pool / Carrom King):
 * Sleek translucent liquid-glass mini toasts that slide in smoothly for every pocket,
 * due-coin return, shot speed milestone, match point, timer alert, and AI action.
 */
@Composable
fun InGameNotificationFeed(
    notices: List<InGameNotice>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        notices.takeLast(2).forEach { notice ->
            val accent = when (notice.tone) {
                BannerTone.GOLD -> palette.amber
                BannerTone.SUCCESS -> palette.emerald
                BannerTone.QUEEN -> palette.queenRuby
                BannerTone.FOUL -> Color(0xFFEF4444)
                BannerTone.NEUTRAL -> palette.gold
            }
            val icon = when (notice.tone) {
                BannerTone.GOLD -> Icons.Default.EmojiEvents
                BannerTone.SUCCESS -> Icons.Default.CheckCircle
                BannerTone.QUEEN -> Icons.Default.AutoAwesome
                BannerTone.FOUL -> Icons.Default.Warning
                BannerTone.NEUTRAL -> Icons.Default.NotificationsActive
            }
            var entered by remember(notice.id) { mutableStateOf(false) }
            LaunchedEffect(notice.id) { entered = true }

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(160)) + slideInVertically(initialOffsetY = { -it }) + scaleIn(initialScale = 0.88f),
                exit = fadeOut(tween(180)),
            ) {
                val shape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier
                        .shadow(10.dp, shape, spotColor = accent.copy(alpha = 0.40f))
                        .clip(shape)
                        .background(palette.navGlassBottom.copy(alpha = 0.90f))
                        .border(1.dp, accent.copy(alpha = 0.72f), shape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                        .testTag("ingame_notice_${notice.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    if (notice.detail.isNotBlank()) {
                        Text(
                            text = "• ${notice.detail}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animated Carrom Pool Quick-Chat / Emoji Speech Bubble next to a player's HUD card.
 */
@Composable
fun PlayerEmoteBubble(
    emote: PlayerEmote?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCarromPalette.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(emote?.tick) {
        if (emote != null && emote.tick > 0) {
            visible = true
            delay(2500L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && emote != null,
        enter = fadeIn(tween(140)) + scaleIn(
            initialScale = 0.5f,
            animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        ),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.75f),
        modifier = modifier,
    ) {
        val shape = RoundedCornerShape(14.dp)
        Box(
            modifier = Modifier
                .shadow(10.dp, shape, spotColor = palette.gold.copy(alpha = 0.45f))
                .clip(shape)
                .background(palette.surfaceElevated.copy(alpha = 0.96f))
                .border(1.2.dp, palette.gold, shape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = emote?.text.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Full-App Staggered Spring Entrance Modifier:
 * Gives every card, list item, and section a smooth fade + upward spring glide + subtle zoom-in.
 */
fun Modifier.staggeredEntrance(
    index: Int,
    initialOffsetYDp: Float = 24f,
): Modifier = composed {
    val progress = remember { Animatable(0f) }
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { initialOffsetYDp.dp.toPx() }

    LaunchedEffect(Unit) {
        val staggerMs = (index.coerceIn(0, 8) * 42L)
        if (staggerMs > 0L) delay(staggerMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.76f,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    val p = progress.value
    this.graphicsLayer {
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * maxOffsetPx
        val s = 0.955f + p * 0.045f
        scaleX = s
        scaleY = s
    }
}

/**
 * Subtle Periodic Specular Glass Shimmer Sweep for Hero Cards, VIP Badges & Primary CTAs.
 */
fun Modifier.goldShimmerSweep(
    highlightColor: Color? = null,
    durationMs: Int = 3400,
): Modifier = composed {
    val palette = LocalCarromPalette.current
    val tint = highlightColor ?: palette.goldBright
    val transition = rememberInfiniteTransition(label = "shimmer_sweep")
    val phase by transition.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_phase",
    )

    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w > 1f && h > 1f) {
            val bandW = w * 0.32f
            val startX = phase * w
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        tint.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.16f),
                        tint.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    start = Offset(startX - bandW, 0f),
                    end = Offset(startX + bandW, h),
                ),
            )
        }
    }
}

/**
 * Celebratory Floating Confetti & Golden Sparkles Layer for Victory Overlays.
 */
@Composable
fun VictoryConfettiLayer(
    isVictory: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!isVictory) return
    val palette = LocalCarromPalette.current
    val transition = rememberInfiniteTransition(label = "victory_confetti")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_tick",
    )
    val colors = remember(palette) {
        listOf(palette.amber, palette.goldBright, palette.emerald, palette.queenRuby, Color.White)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val count = 34
        for (i in 0 until count) {
            val seed = (i * 0.6180339f) % 1f
            val speed = 0.72f + (i % 5) * 0.14f
            val yFrac = (seed + tick * speed) % 1f
            val xBase = ((i * 37) % 100) / 100f
            val sway = sin((tick * 6.2831f) + i) * 0.032f
            val cx = ((xBase + sway).coerceIn(0.02f, 0.98f)) * w
            val cy = yFrac * h
            val col = colors[i % colors.size].copy(alpha = (1f - yFrac * 0.55f).coerceIn(0.25f, 0.92f))
            val deg = (tick * 360f * if (i % 2 == 0) 1f else -1f) + i * 29f
            val pw = 6f + (i % 4) * 2.5f
            val ph = 4f + (i % 3) * 2f
            rotate(degrees = deg, pivot = Offset(cx, cy)) {
                drawRect(
                    color = col,
                    topLeft = Offset(cx - pw / 2f, cy - ph / 2f),
                    size = Size(pw, ph),
                )
            }
        }
    }
}

/**
 * Dynamic ambient breathing light aura synced to the active App Color Theme!
 */
@Composable
fun AnimatedParlorBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalCarromPalette.current
    val transition = rememberInfiniteTransition(label = "parlor_ambient")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "parlor_drift",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    palette.gold.copy(alpha = 0.11f + drift * 0.05f),
                    Color.Transparent,
                ),
                center = Offset(w * (0.24f + drift * 0.18f), h * 0.11f),
                radius = w * 0.88f,
            ),
            radius = w * 0.88f,
            center = Offset(w * (0.24f + drift * 0.18f), h * 0.11f),
        )

        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    palette.emerald.copy(alpha = 0.08f + (1f - drift) * 0.04f),
                    Color.Transparent,
                ),
                center = Offset(w * (0.80f - drift * 0.14f), h * 0.88f),
                radius = w * 0.76f,
            ),
            radius = w * 0.76f,
            center = Offset(w * (0.80f - drift * 0.14f), h * 0.88f),
        )
    }
}

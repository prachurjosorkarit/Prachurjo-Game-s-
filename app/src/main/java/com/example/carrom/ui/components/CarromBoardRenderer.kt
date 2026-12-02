package com.example.carrom.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.carrom.engine.CarromPhysicsEngine
import com.example.carrom.model.AimTrajectory
import com.example.carrom.model.BoardDesign
import com.example.carrom.model.BoardEffectKind
import com.example.carrom.model.BoardFinishPattern
import com.example.carrom.model.BoardVisualEffect
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromPiece
import com.example.carrom.model.PieceType
import com.example.carrom.model.PlayerSide
import com.example.carrom.model.PuckSetDesign
import com.example.carrom.model.StrikerDesign
import com.example.carrom.model.StrikerEmblem
import com.example.carrom.model.StrikerTrailPoint
import com.example.carrom.model.TrailFxDesign
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Interactive 60 FPS Carrom Board Canvas with:
 * - 24 Custom Board Finishes & 26 Stat-Driven Strikers & 20 Puck Sets & 12 Trail FX
 * - Precision Jitter-Free Slingshot Pull-Back Aim + Pocket-Lock Target Reticle + Bank-Shot Predictor
 * - Smooth Direct Baseline Slide & Touch-Anywhere Aim Lock
 */
@Composable
fun InteractiveCarromBoard(
    board: BoardDesign,
    strikerDesign: StrikerDesign,
    puckSet: PuckSetDesign,
    pieces: List<CarromPiece>,
    activeTurn: PlayerSide,
    isInteractive: Boolean,
    isStrikerValid: Boolean,
    aimTrajectory: AimTrajectory?,
    trailFx: TrailFxDesign = CarromCatalog.trailEffects.first(),
    visualEffects: List<BoardVisualEffect> = emptyList(),
    strikerTrail: List<StrikerTrailPoint> = emptyList(),
    onAimDrag: (pullX: Float, pullY: Float, maxPullPx: Float) -> Unit,
    onAimRelease: () -> Unit,
    onAimCancel: () -> Unit,
    onAimTowardPoint: (normX: Float, normY: Float) -> Unit = { _, _ -> },
    onBaselineDrag: (normX: Float) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val latestInteractive by rememberUpdatedState(isInteractive)
    val latestPieces by rememberUpdatedState(pieces)
    val latestActiveTurn by rememberUpdatedState(activeTurn)
    val latestOnDrag by rememberUpdatedState(onAimDrag)
    val latestOnRelease by rememberUpdatedState(onAimRelease)
    val latestOnCancel by rememberUpdatedState(onAimCancel)
    val latestOnAimPoint by rememberUpdatedState(onAimTowardPoint)
    val latestOnBaselineDrag by rememberUpdatedState(onBaselineDrag)

    val pulseTransition = rememberInfiniteTransition(label = "striker_pulse")
    val haloPulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "striker_halo_pulse",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!latestInteractive) return@awaitEachGesture

                    val boardSize = minOf(size.width, size.height).toFloat()
                    if (boardSize <= 1f) return@awaitEachGesture
                    val originX = (size.width - boardSize) / 2f
                    val originY = (size.height - boardSize) / 2f
                    val framePad = boardSize * 0.068f
                    val playOriginX = originX + framePad
                    val playOriginY = originY + framePad
                    val playSize = boardSize - framePad * 2f

                    val striker = latestPieces.firstOrNull { it.type == PieceType.STRIKER && !it.isPocketed }
                        ?: return@awaitEachGesture
                    val sx = playOriginX + striker.x * playSize
                    val sy = playOriginY + striker.y * playSize

                    val downNormX = ((down.position.x - playOriginX) / playSize).coerceIn(0f, 1f)
                    val downNormY = ((down.position.y - playOriginY) / playSize).coerceIn(0f, 1f)

                    // Mode 1: Giant Carrom Pool Striker Control Ring -> Classic Pull-Back & Release Slingshot
                    val grabRadius = (playSize * 0.23f).coerceAtLeast(106f)
                    if (hypot(down.position.x - sx, down.position.y - sy) <= grabRadius) {
                        down.consume()
                        val maxPull = playSize * 0.22f
                        var dragged = false
                        var smoothPullX = 0f
                        var smoothPullY = 0f

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                change.consume()
                                if (dragged) latestOnRelease() else latestOnCancel()
                                break
                            }
                            val rawPullX = change.position.x - sx
                            val rawPullY = change.position.y - sy
                            if (!dragged) {
                                smoothPullX = rawPullX
                                smoothPullY = rawPullY
                                dragged = true
                            } else {
                                // Smooth EMA filter eliminates finger micro-jitter right before release
                                smoothPullX += (rawPullX - smoothPullX) * 0.60f
                                smoothPullY += (rawPullY - smoothPullY) * 0.60f
                            }
                            latestOnDrag(smoothPullX, smoothPullY, maxPull)
                            change.consume()
                        }
                        return@awaitEachGesture
                    }

                    // Mode 2: Touching along the active baseline -> Smooth direct striker positioning
                    val baseY = CarromPhysicsEngine.baselineYFor(latestActiveTurn)
                    if (kotlin.math.abs(downNormY - baseY) <= 0.068f &&
                        downNormX in (CarromPhysicsEngine.BASELINE_MIN_X - 0.06f)..(CarromPhysicsEngine.BASELINE_MAX_X + 0.06f)
                    ) {
                        down.consume()
                        latestOnBaselineDrag(downNormX)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            val curNormX = ((change.position.x - playOriginX) / playSize).coerceIn(0f, 1f)
                            latestOnBaselineDrag(curNormX)
                            change.consume()
                        }
                        return@awaitEachGesture
                    }

                    // Mode 3: Carrom Pool Open-Board Smart Gesture:
                    // • Drag > 22px anywhere on board -> Pull-back Slingshot from touch anchor (release to FIRE!)
                    //   so your thumb NEVER blocks your view of the striker or coins!
                    // • Quick Tap (< 22px) -> Lock precision aim toward that target coin/point!
                    down.consume()
                    val anchorX = down.position.x
                    val anchorY = down.position.y
                    val maxPull = playSize * 0.22f
                    var isSlingshotDragging = false
                    var smoothPullX = 0f
                    var smoothPullY = 0f

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                        if (!change.pressed) {
                            change.consume()
                            if (isSlingshotDragging) {
                                latestOnRelease()
                            } else {
                                latestOnAimPoint(downNormX, downNormY)
                            }
                            break
                        }
                        val dxAnchor = change.position.x - anchorX
                        val dyAnchor = change.position.y - anchorY
                        if (!isSlingshotDragging && hypot(dxAnchor, dyAnchor) >= 22f) {
                            isSlingshotDragging = true
                            smoothPullX = dxAnchor
                            smoothPullY = dyAnchor
                        }
                        if (isSlingshotDragging) {
                            smoothPullX += (dxAnchor - smoothPullX) * 0.60f
                            smoothPullY += (dyAnchor - smoothPullY) * 0.60f
                            latestOnDrag(smoothPullX, smoothPullY, maxPull)
                        }
                        change.consume()
                    }
                }
            },
    ) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val side = minOf(w, h)
        val originX = (w - side) / 2f
        val originY = (h - side) / 2f
        val framePad = side * 0.068f
        val playOriginX = originX + framePad
        val playOriginY = originY + framePad
        val playSize = side - framePad * 2f

        // 1. Frame & Playing Surface Artwork
        drawCarromBoardBase(
            board = board,
            originX = originX,
            originY = originY,
            side = side,
            framePad = framePad,
            playOriginX = playOriginX,
            playOriginY = playOriginY,
            playSize = playSize,
            activeTurn = activeTurn,
        )

        // 2. Pro Precision Aim Guide + Pocket-Lock Reticle + Bank-Shot Predictor
        if (aimTrajectory != null && (aimTrajectory.isCancelZone || aimTrajectory.powerRatio > 0.02f)) {
            drawAimGuideOverlay(
                traj = aimTrajectory,
                playOriginX = playOriginX,
                playOriginY = playOriginY,
                playSize = playSize,
                accentColor = board.frameAccent,
                pulse = haloPulse,
            )
        }

        // 2.5 Custom Vault Trail FX Ribbon behind Striker
        if (strikerTrail.isNotEmpty()) {
            val trailR = playSize * CarromPhysicsEngine.STRIKER_RADIUS
            val rainbowPalette = listOf(
                Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
                Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899),
            )
            strikerTrail.forEachIndexed { idx, pt ->
                val frac = (idx + 1).toFloat() / strikerTrail.size.toFloat()
                val cx = playOriginX + pt.x * playSize
                val cy = playOriginY + pt.y * playSize
                val trailColor = when {
                    trailFx.isRainbow -> rainbowPalette[idx % rainbowPalette.size]
                    idx % 2 == 0 -> trailFx.primaryColor
                    else -> trailFx.secondaryColor
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            trailColor.copy(alpha = pt.alpha * 0.52f * frac),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = trailR * (0.55f + frac * 0.62f),
                    ),
                    radius = trailR * (0.55f + frac * 0.62f),
                    center = Offset(cx, cy),
                )
            }
        }

        // 3. Draw All Coins First, Then Striker On Top
        for (p in pieces) {
            if (p.type == PieceType.STRIKER) continue
            if (p.isPocketed && p.pocketAnimProgress >= 0.99f) continue
            val scale = if (p.isPocketed) (1f - p.pocketAnimProgress).coerceIn(0.15f, 1f) else 1f
            val alpha = if (p.isPocketed) (1f - p.pocketAnimProgress).coerceIn(0f, 1f) else 1f
            val cx = playOriginX + p.x * playSize
            val cy = playOriginY + p.y * playSize
            val r = p.radius * playSize * scale
            drawCarromCoin(
                type = p.type,
                puckSet = puckSet,
                center = Offset(cx, cy),
                radius = r,
                alpha = alpha,
            )
        }

        // 4. Striker with Breathing Turn Pulse Halo / Invalid Red Warning
        val striker = pieces.firstOrNull { it.type == PieceType.STRIKER }
        if (striker != null && (!striker.isPocketed || striker.pocketAnimProgress < 0.99f)) {
            val scale = if (striker.isPocketed) (1f - striker.pocketAnimProgress).coerceIn(0.15f, 1f) else 1f
            val alpha = if (striker.isPocketed) (1f - striker.pocketAnimProgress).coerceIn(0f, 1f) else 1f
            val cx = playOriginX + striker.x * playSize
            val cy = playOriginY + striker.y * playSize
            val r = striker.radius * playSize * scale

            // Iconic Carrom Pool Circular Control Ring with 4 Animated Directional Chevrons
            if (isInteractive && !striker.isPocketed && aimTrajectory == null) {
                val haloColor = if (isStrikerValid) Color(0xFF38BDF8) else Color(0xFFEF4444)
                val ringR = r * (2.05f + haloPulse * 0.16f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            haloColor.copy(alpha = 0.24f),
                            haloColor.copy(alpha = 0.09f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = ringR * 1.15f,
                    ),
                    radius = ringR * 1.15f,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = Color.White.copy(alpha = if (isStrikerValid) 0.72f - haloPulse * 0.18f else 0.85f),
                    radius = ringR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))),
                )
                drawCircle(
                    color = haloColor.copy(alpha = 0.90f),
                    radius = r * 1.24f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.2f),
                )

                // 4 Directional Pull/Aim Chevrons around the Carrom Pool Control Ring
                if (isStrikerValid) {
                    val chevronDist = ringR + r * (0.28f + haloPulse * 0.14f)
                    val chevronSize = r * 0.34f
                    val angles = listOf(0.0, PI / 2.0, PI, -PI / 2.0)
                    for (ang in angles) {
                        val tipX = cx + (cos(ang) * (chevronDist + chevronSize)).toFloat()
                        val tipY = cy + (sin(ang) * (chevronDist + chevronSize)).toFloat()
                        val leftX = cx + (cos(ang - 0.16) * chevronDist).toFloat()
                        val leftY = cy + (sin(ang - 0.16) * chevronDist).toFloat()
                        val rightX = cx + (cos(ang + 0.16) * chevronDist).toFloat()
                        val rightY = cy + (sin(ang + 0.16) * chevronDist).toFloat()
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f),
                            start = Offset(leftX, leftY),
                            end = Offset(tipX, tipY),
                            strokeWidth = 2.4f,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f),
                            start = Offset(rightX, rightY),
                            end = Offset(tipX, tipY),
                            strokeWidth = 2.4f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            drawStrikerPiece(
                design = strikerDesign,
                center = Offset(cx, cy),
                radius = r,
                alpha = alpha,
            )
        }

        // 5. Real-Time Impact Shockwaves, Trail-Colored Sparks & Pocket Celebration Bursts
        for (fx in visualEffects) {
            drawBoardVisualEffect(
                fx = fx,
                playOriginX = playOriginX,
                playOriginY = playOriginY,
                playSize = playSize,
                sparkColor = trailFx.sparkColor,
            )
        }
    }
}

/**
 * Reusable Live Mini-Board Preview used in Equipment Vault & Home Lobby.
 */
@Composable
fun CarromMiniPreviewBoard(
    board: BoardDesign,
    striker: StrikerDesign,
    puckSet: PuckSetDesign,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val side = minOf(w, h)
        val ox = (w - side) / 2f
        val oy = (h - side) / 2f
        val pad = side * 0.07f
        val playSize = side - pad * 2f
        val px = ox + pad
        val py = oy + pad

        drawCarromBoardBase(
            board = board,
            originX = ox,
            originY = oy,
            side = side,
            framePad = pad,
            playOriginX = px,
            playOriginY = py,
            playSize = playSize,
            activeTurn = PlayerSide.PLAYER_1,
        )

        // Compact 7-coin showcase cluster in center + striker on baseline
        val cx = px + playSize * 0.5f
        val cy = py + playSize * 0.5f
        val coinR = playSize * 0.036f
        val ringDist = coinR * 2.15f
        drawCarromCoin(PieceType.QUEEN, puckSet, Offset(cx, cy), coinR, 1f)
        for (i in 0 until 6) {
            val a = Math.toRadians((i * 60.0) - 90.0)
            val tx = cx + (cos(a) * ringDist).toFloat()
            val ty = cy + (sin(a) * ringDist).toFloat()
            drawCarromCoin(
                type = if (i % 2 == 0) PieceType.WHITE else PieceType.BLACK,
                puckSet = puckSet,
                center = Offset(tx, ty),
                radius = coinR,
                alpha = 1f,
            )
        }

        drawStrikerPiece(
            design = striker,
            center = Offset(px + playSize * 0.5f, py + playSize * CarromPhysicsEngine.BASELINE_Y_P1),
            radius = playSize * 0.052f,
            alpha = 1f,
        )
    }
}

/**
 * Standalone Striker Badge Canvas for Shop Cards.
 */
@Composable
fun StrikerEmblemBadge(
    design: StrikerDesign,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val r = minOf(w, h) * 0.44f
        drawStrikerPiece(design, Offset(w / 2f, h / 2f), r, 1f)
    }
}

/**
 * Standalone 3-Puck Trio Badge Canvas (White + Red Queen + Black) for Puck Set Cards.
 */
@Composable
fun PuckSetTrioBadge(
    puckSet: PuckSetDesign,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val r = minOf(w * 0.22f, h * 0.38f)
        val cy = h * 0.52f
        drawCarromCoin(PieceType.WHITE, puckSet, Offset(w * 0.26f, cy), r, 1f)
        drawCarromCoin(PieceType.BLACK, puckSet, Offset(w * 0.74f, cy), r, 1f)
        drawCarromCoin(PieceType.QUEEN, puckSet, Offset(w * 0.50f, cy - r * 0.16f), r * 1.06f, 1f)
    }
}

/**
 * Standalone Glowing Trail FX Ribbon Preview Badge for Vault Trails Tab.
 */
@Composable
fun TrailFxPreviewBadge(
    trail: TrailFxDesign,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val rainbow = listOf(
            Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
            Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899),
        )
        val steps = 10
        for (i in 0 until steps) {
            val frac = (i + 1).toFloat() / steps.toFloat()
            val cx = w * (0.14f + frac * 0.68f)
            val cy = h * (0.64f - sin(frac * PI).toFloat() * 0.24f)
            val r = minOf(w, h) * (0.10f + frac * 0.16f)
            val col = when {
                trail.isRainbow -> rainbow[i % rainbow.size]
                i % 2 == 0 -> trail.primaryColor
                else -> trail.secondaryColor
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(col.copy(alpha = 0.85f * frac), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.45f,
                ),
                radius = r * 1.45f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = col.copy(alpha = 0.72f * frac),
                radius = r * 0.55f,
                center = Offset(cx, cy),
            )
        }
        // Spark head burst at tip
        val tip = Offset(w * 0.84f, h * 0.60f)
        drawCircle(color = trail.sparkColor, radius = minOf(w, h) * 0.14f, center = tip)
        drawCircle(color = Color.White, radius = minOf(w, h) * 0.07f, center = tip)
    }
}

private fun DrawScope.drawCarromBoardBase(
    board: BoardDesign,
    originX: Float,
    originY: Float,
    side: Float,
    framePad: Float,
    playOriginX: Float,
    playOriginY: Float,
    playSize: Float,
    activeTurn: PlayerSide,
) {
    val outerCorner = CornerRadius(side * 0.055f, side * 0.055f)
    val innerCorner = CornerRadius(side * 0.028f, side * 0.028f)

    // Outer Wooden / Luxury Frame with 3D bevel gradient
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(board.frameInner, board.frameOuter, board.frameInner),
            start = Offset(originX, originY),
            end = Offset(originX + side, originY + side),
        ),
        topLeft = Offset(originX, originY),
        size = Size(side, side),
        cornerRadius = outerCorner,
    )

    // Outer metallic inlay rim
    drawRoundRect(
        color = board.frameAccent.copy(alpha = 0.65f),
        topLeft = Offset(originX + 2f, originY + 2f),
        size = Size(side - 4f, side - 4f),
        cornerRadius = outerCorner,
        style = Stroke(width = 2.4f),
    )

    // Subtle inner recess lip around playing surface
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(playOriginX - 3f, playOriginY - 3f),
        size = Size(playSize + 6f, playSize + 6f),
        cornerRadius = innerCorner,
    )

    // Playing Surface Base Gradient (Overhead Parlor Spotlight!)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(board.surfaceLight, board.surfaceDark),
            center = Offset(playOriginX + playSize * 0.5f, playOriginY + playSize * 0.48f),
            radius = playSize * 0.78f,
        ),
        topLeft = Offset(playOriginX, playOriginY),
        size = Size(playSize, playSize),
        cornerRadius = innerCorner,
    )

    // Subtle Surface Finish Texture
    drawBoardTexturePattern(board, playOriginX, playOriginY, playSize)

    val lineCol = board.lineColor.copy(alpha = 0.72f)
    val redCol = board.accentRed
    val thinStroke = (playSize * 0.0032f).coerceAtLeast(1.2f)
    val thickStroke = (playSize * 0.0052f).coerceAtLeast(2f)
    val cx = playOriginX + playSize * 0.5f
    val cy = playOriginY + playSize * 0.5f

    // 4 Corner Pockets (Deep dark well + gold/accent rim + woven net hint)
    val pocketVisualR = playSize * CarromPhysicsEngine.POCKET_VISUAL_RADIUS
    for (pk in CarromPhysicsEngine.pockets) {
        val pc = Offset(playOriginX + pk.x * playSize, playOriginY + pk.y * playSize)
        drawCircle(color = board.pocketRing.copy(alpha = 0.72f), radius = pocketVisualR * 1.12f, center = pc)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF040303), Color(0xFF15100E)),
                center = pc,
                radius = pocketVisualR,
            ),
            radius = pocketVisualR,
            center = pc,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.12f),
            radius = pocketVisualR * 0.75f,
            center = pc,
            style = Stroke(width = 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))),
        )
    }

    // Center Ornate Carrom Compass Rose Medallion
    val outerCircleR = playSize * 0.152f
    val innerCircleR = playSize * 0.036f
    drawCircle(color = lineCol, radius = outerCircleR, center = Offset(cx, cy), style = Stroke(width = thickStroke))
    drawCircle(color = lineCol.copy(alpha = 0.45f), radius = outerCircleR * 0.90f, center = Offset(cx, cy), style = Stroke(width = thinStroke))

    // 8-Point Star Petals inside Center Circle
    for (i in 0 until 8) {
        val a = Math.toRadians(i * 45.0)
        val aPrev = Math.toRadians(i * 45.0 - 15.0)
        val aNext = Math.toRadians(i * 45.0 + 15.0)
        val tipR = if (i % 2 == 0) outerCircleR * 0.88f else outerCircleR * 0.64f
        val midR = outerCircleR * 0.30f
        val petal = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + (cos(aPrev) * midR).toFloat(), cy + (sin(aPrev) * midR).toFloat())
            lineTo(cx + (cos(a) * tipR).toFloat(), cy + (sin(a) * tipR).toFloat())
            lineTo(cx + (cos(aNext) * midR).toFloat(), cy + (sin(aNext) * midR).toFloat())
            close()
        }
        drawPath(
            path = petal,
            color = if (i % 2 == 0) redCol.copy(alpha = 0.24f) else lineCol.copy(alpha = 0.18f),
        )
        drawPath(path = petal, color = lineCol.copy(alpha = 0.52f), style = Stroke(width = thinStroke * 0.8f))
    }

    // Center Queen Circle
    drawCircle(color = redCol.copy(alpha = 0.85f), radius = innerCircleR, center = Offset(cx, cy))
    drawCircle(color = board.surfaceLight.copy(alpha = 0.65f), radius = innerCircleR * 0.52f, center = Offset(cx, cy), style = Stroke(width = thinStroke))

    // 4 Official Baselines (Bottom, Top, Left, Right) with End Circles
    val bMin = CarromPhysicsEngine.BASELINE_MIN_X
    val bMax = CarromPhysicsEngine.BASELINE_MAX_X
    val bTop = CarromPhysicsEngine.BASELINE_Y_P2
    val bBot = CarromPhysicsEngine.BASELINE_Y_P1
    val bandHalf = playSize * 0.022f
    val endCircleR = bandHalf * 0.92f

    // Highlight active player's baseline softly
    val activeY = playOriginY + (if (activeTurn == PlayerSide.PLAYER_1) bBot else bTop) * playSize
    drawRoundRect(
        color = board.frameAccent.copy(alpha = 0.14f),
        topLeft = Offset(playOriginX + bMin * playSize, activeY - bandHalf),
        size = Size((bMax - bMin) * playSize, bandHalf * 2f),
        cornerRadius = CornerRadius(bandHalf, bandHalf),
    )

    // Helper for horizontal baselines (Top & Bottom)
    for (byFrac in listOf(bTop, bBot)) {
        val y = playOriginY + byFrac * playSize
        val x1 = playOriginX + bMin * playSize
        val x2 = playOriginX + bMax * playSize
        drawLine(lineCol, Offset(x1, y - bandHalf), Offset(x2, y - bandHalf), strokeWidth = thickStroke)
        drawLine(lineCol, Offset(x1, y + bandHalf), Offset(x2, y + bandHalf), strokeWidth = thinStroke)
        for (ex in listOf(x1, x2)) {
            drawCircle(color = redCol, radius = endCircleR, center = Offset(ex, y))
            drawCircle(color = lineCol, radius = endCircleR, center = Offset(ex, y), style = Stroke(width = thinStroke))
        }
    }

    // Vertical baselines (Left & Right — authentic full Carrom board symmetry)
    for (bxFrac in listOf(bTop, bBot)) {
        val x = playOriginX + bxFrac * playSize
        val y1 = playOriginY + bMin * playSize
        val y2 = playOriginY + bMax * playSize
        drawLine(lineCol, Offset(x - bandHalf, y1), Offset(x - bandHalf, y2), strokeWidth = thinStroke)
        drawLine(lineCol, Offset(x + bandHalf, y1), Offset(x + bandHalf, y2), strokeWidth = thinStroke)
        for (ey in listOf(y1, y2)) {
            drawCircle(color = redCol, radius = endCircleR, center = Offset(x, ey))
            drawCircle(color = lineCol, radius = endCircleR, center = Offset(x, ey), style = Stroke(width = thinStroke))
        }
    }

    // 4 Diagonal Foul Arrows pointing toward each corner pocket
    for (pk in CarromPhysicsEngine.pockets) {
        val cornerX = playOriginX + pk.x * playSize
        val cornerY = playOriginY + pk.y * playSize
        val vx = cx - cornerX
        val vy = cy - cornerY
        val d = hypot(vx, vy).coerceAtLeast(1f)
        val ux = vx / d
        val uy = vy / d

        val start = Offset(cornerX + ux * playSize * 0.125f, cornerY + uy * playSize * 0.125f)
        val end = Offset(cornerX + ux * playSize * 0.34f, cornerY + uy * playSize * 0.34f)
        drawLine(lineCol.copy(alpha = 0.65f), start, end, strokeWidth = thinStroke)

        // Arrowhead toward pocket
        val angle = atan2(start.y - end.y, start.x - end.x)
        val headLen = playSize * 0.022f
        val leftWing = Offset(
            start.x - cos(angle - 0.55f) * headLen,
            start.y - sin(angle - 0.55f) * headLen,
        )
        val rightWing = Offset(
            start.x - cos(angle + 0.55f) * headLen,
            start.y - sin(angle + 0.55f) * headLen,
        )
        drawLine(lineCol, start, leftWing, strokeWidth = thinStroke)
        drawLine(lineCol, start, rightWing, strokeWidth = thinStroke)

        // Decorative arc near center end of diagonal arrow
        val arcR = playSize * 0.036f
        val arcDeg = Math.toDegrees(atan2(uy.toDouble(), ux.toDouble())).toFloat()
        drawArc(
            color = lineCol.copy(alpha = 0.55f),
            startAngle = arcDeg - 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(end.x - arcR, end.y - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = thinStroke),
        )
    }
}

private fun DrawScope.drawBoardTexturePattern(
    board: BoardDesign,
    px: Float,
    py: Float,
    playSize: Float,
) {
    when (board.pattern) {
        BoardFinishPattern.WOOD_GRAIN, BoardFinishPattern.SANDALWOOD, BoardFinishPattern.ROYAL_INLAY -> {
            val stripeCol = board.lineColor.copy(alpha = 0.045f)
            for (i in 1..14) {
                val y = py + (playSize * i / 15f)
                drawLine(stripeCol, Offset(px + 8f, y), Offset(px + playSize - 8f, y), strokeWidth = 1.4f)
            }
        }
        BoardFinishPattern.BAMBOO_SLATS -> {
            val slatCol = board.lineColor.copy(alpha = 0.08f)
            for (i in 1..10) {
                val x = px + (playSize * i / 11f)
                drawLine(slatCol, Offset(x, py + 6f), Offset(x, py + playSize - 6f), strokeWidth = 1.5f)
            }
        }
        BoardFinishPattern.CYBER_GRID -> {
            val gridCol = board.frameAccent.copy(alpha = 0.07f)
            for (i in 1..9) {
                val off = playSize * i / 10f
                drawLine(gridCol, Offset(px + off, py + 6f), Offset(px + off, py + playSize - 6f), strokeWidth = 1f)
                drawLine(gridCol, Offset(px + 6f, py + off), Offset(px + playSize - 6f, py + off), strokeWidth = 1f)
            }
        }
        BoardFinishPattern.EMERALD_FELT, BoardFinishPattern.SAPPHIRE_SILK, BoardFinishPattern.VELVET_ROYAL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(px + playSize * 0.5f, py + playSize * 0.5f),
                    radius = playSize * 0.48f,
                ),
                radius = playSize * 0.48f,
                center = Offset(px + playSize * 0.5f, py + playSize * 0.5f),
            )
        }
        BoardFinishPattern.MARBLE_VEINS -> {
            val vein = board.frameAccent.copy(alpha = 0.16f)
            for (i in 0..4) {
                val y0 = py + playSize * (0.14f + i * 0.18f)
                drawLine(vein, Offset(px + 10f, y0), Offset(px + playSize - 10f, y0 + playSize * 0.09f), strokeWidth = 1.8f)
            }
        }
        BoardFinishPattern.SAKURA_PETALS -> {
            val petalCol = board.accentRed.copy(alpha = 0.12f)
            val spots = listOf(0.22f to 0.28f, 0.78f to 0.26f, 0.25f to 0.74f, 0.76f to 0.72f)
            for ((fx, fy) in spots) {
                drawCircle(petalCol, radius = playSize * 0.045f, center = Offset(px + playSize * fx, py + playSize * fy))
            }
        }
        BoardFinishPattern.ARCTIC_CRYSTAL -> {
            val facet = board.lineColor.copy(alpha = 0.07f)
            drawLine(facet, Offset(px + playSize * 0.5f, py + 8f), Offset(px + playSize - 8f, py + playSize * 0.5f), strokeWidth = 1.6f)
            drawLine(facet, Offset(px + playSize - 8f, py + playSize * 0.5f), Offset(px + playSize * 0.5f, py + playSize - 8f), strokeWidth = 1.6f)
            drawLine(facet, Offset(px + playSize * 0.5f, py + playSize - 8f), Offset(px + 8f, py + playSize * 0.5f), strokeWidth = 1.6f)
            drawLine(facet, Offset(px + 8f, py + playSize * 0.5f), Offset(px + playSize * 0.5f, py + 8f), strokeWidth = 1.6f)
        }
        BoardFinishPattern.LAVA_FORGE -> {
            val ember = board.frameAccent.copy(alpha = 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(ember, Color.Transparent),
                    center = Offset(px + playSize * 0.5f, py + playSize * 0.5f),
                    radius = playSize * 0.42f,
                ),
                radius = playSize * 0.42f,
                center = Offset(px + playSize * 0.5f, py + playSize * 0.5f),
            )
        }
    }
}

private fun DrawScope.drawBoardVisualEffect(
    fx: BoardVisualEffect,
    playOriginX: Float,
    playOriginY: Float,
    playSize: Float,
    sparkColor: Color = Color(0xFFFDE047),
) {
    val cx = playOriginX + fx.x * playSize
    val cy = playOriginY + fx.y * playSize
    val p = fx.progress.coerceIn(0f, 1f)
    val inv = 1f - p

    when (fx.kind) {
        BoardEffectKind.IMPACT_SPARK -> {
            val ringR = playSize * (0.018f + p * 0.055f)
            drawCircle(
                color = sparkColor.copy(alpha = inv * 0.88f),
                radius = ringR,
                center = Offset(cx, cy),
                style = Stroke(width = (3f * inv).coerceAtLeast(0.8f)),
            )
            for (k in 0 until 6) {
                val a = Math.toRadians(k * 60.0 + p * 25.0)
                val r1 = ringR * 0.55f
                val r2 = ringR * 1.38f
                drawLine(
                    color = if (k % 2 == 0) sparkColor.copy(alpha = inv * 0.95f) else Color.White.copy(alpha = inv * 0.9f),
                    start = Offset(cx + (cos(a) * r1).toFloat(), cy + (sin(a) * r1).toFloat()),
                    end = Offset(cx + (cos(a) * r2).toFloat(), cy + (sin(a) * r2).toFloat()),
                    strokeWidth = (2.4f * inv).coerceAtLeast(1f),
                    cap = StrokeCap.Round,
                )
            }
        }
        BoardEffectKind.POCKET_BURST, BoardEffectKind.QUEEN_BURST, BoardEffectKind.FOUL_BURST -> {
            val col = when (fx.kind) {
                BoardEffectKind.QUEEN_BURST -> Color(0xFFFF2E63)
                BoardEffectKind.FOUL_BURST -> Color(0xFFEF4444)
                else -> sparkColor
            }
            val outerR = playSize * (0.045f + p * 0.115f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(col.copy(alpha = inv * 0.42f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = outerR,
                ),
                radius = outerR,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = col.copy(alpha = inv * 0.92f),
                radius = outerR,
                center = Offset(cx, cy),
                style = Stroke(width = (3.8f * inv).coerceAtLeast(1f)),
            )
            val rays = if (fx.kind == BoardEffectKind.QUEEN_BURST) 12 else 8
            for (k in 0 until rays) {
                val a = Math.toRadians((360.0 / rays) * k + p * 30.0)
                val dotR = outerR * (0.85f + 0.25f * p)
                drawCircle(
                    color = if (k % 2 == 0) col.copy(alpha = inv) else Color.White.copy(alpha = inv),
                    radius = (4.2f * inv).coerceAtLeast(1.2f),
                    center = Offset(cx + (cos(a) * dotR).toFloat(), cy + (sin(a) * dotR).toFloat()),
                )
            }
        }
    }
}

private fun DrawScope.drawAimGuideOverlay(
    traj: AimTrajectory,
    playOriginX: Float,
    playOriginY: Float,
    playSize: Float,
    accentColor: Color,
    pulse: Float = 0.5f,
) {
    val start = Offset(playOriginX + traj.startX * playSize, playOriginY + traj.startY * playSize)

    // Safe Cancel Zone cue when finger returns to center of striker (Red X inside circle)
    if (traj.isCancelZone) {
        val cancelR = playSize * 0.072f
        drawCircle(
            color = Color(0xFFEF4444).copy(alpha = 0.26f),
            radius = cancelR,
            center = start,
        )
        drawCircle(
            color = Color(0xFFEF4444).copy(alpha = 0.92f),
            radius = cancelR,
            center = start,
            style = Stroke(width = 3.0f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
        )
        val cross = cancelR * 0.36f
        drawLine(Color.White, Offset(start.x - cross, start.y - cross), Offset(start.x + cross, start.y + cross), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(start.x + cross, start.y - cross), Offset(start.x - cross, start.y + cross), strokeWidth = 3.2f, cap = StrokeCap.Round)
        return
    }

    val end = Offset(playOriginX + traj.endX * playSize, playOriginY + traj.endY * playSize)

    // Authentic Carrom Pool Expanding Power Disc: Emerald -> Gold -> Blazing Crimson
    val powerColor = when {
        traj.powerRatio < 0.38f -> Color(0xFF22C55E)
        traj.powerRatio < 0.72f -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    val powerRadius = playSize * (0.062f + traj.powerRatio * 0.135f)

    // 1. Translucent Carrom Pool Radial Power Disc
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                powerColor.copy(alpha = 0.34f),
                powerColor.copy(alpha = 0.14f),
                powerColor.copy(alpha = 0.03f),
            ),
            center = start,
            radius = powerRadius,
        ),
        radius = powerRadius,
        center = start,
    )

    // 2. Crisp Outer Power Ring + 12 Pro Calibration Ticks
    drawCircle(
        color = Color.White.copy(alpha = 0.42f),
        radius = powerRadius,
        center = start,
        style = Stroke(width = 2.2f),
    )
    drawArc(
        color = powerColor.copy(alpha = 0.96f),
        startAngle = -90f,
        sweepAngle = (360f * traj.powerRatio).coerceIn(14f, 360f),
        useCenter = false,
        topLeft = Offset(start.x - powerRadius, start.y - powerRadius),
        size = Size(powerRadius * 2f, powerRadius * 2f),
        style = Stroke(width = 4.6f, cap = StrokeCap.Round),
    )
    for (t in 0 until 12) {
        val ang = Math.toRadians(t * 30.0)
        val rIn = powerRadius * 0.88f
        val rOut = powerRadius * 0.98f
        drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(start.x + (cos(ang) * rIn).toFloat(), start.y + (sin(ang) * rIn).toFloat()),
            end = Offset(start.x + (cos(ang) * rOut).toFloat(), start.y + (sin(ang) * rOut).toFloat()),
            strokeWidth = 1.6f,
        )
    }

    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val angleRad = atan2(uy.toDouble(), ux.toDouble())

    // 3. Iconic Carrom Pool Back-Pull Power Arrow behind Striker
    val pullBackEnd = Offset(
        start.x - ux * powerRadius,
        start.y - uy * powerRadius,
    )
    drawLine(
        color = Color.White.copy(alpha = 0.95f),
        start = start,
        end = pullBackEnd,
        strokeWidth = 5.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = powerColor,
        start = start,
        end = pullBackEnd,
        strokeWidth = 3.0f,
        cap = StrokeCap.Round,
    )
    drawCircle(color = Color.White, radius = 9.5f, center = pullBackEnd)
    drawCircle(color = powerColor, radius = 5.8f, center = pullBackEnd)

    // 4. Bold Forward Aim Arrowhead right outside Power Ring (signature Carrom Pool sight!)
    val arrowTipDist = powerRadius + playSize * 0.030f
    val arrowBaseDist = powerRadius - playSize * 0.008f
    val tip = Offset(start.x + ux * arrowTipDist, start.y + uy * arrowTipDist)
    val perpX = -uy
    val perpY = ux
    val wingW = playSize * 0.022f
    val arrowPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(start.x + ux * arrowBaseDist + perpX * wingW, start.y + uy * arrowBaseDist + perpY * wingW)
        lineTo(start.x + ux * arrowBaseDist - perpX * wingW, start.y + uy * arrowBaseDist - perpY * wingW)
        close()
    }
    drawPath(path = arrowPath, color = if (traj.isPocketLock) Color(0xFF2DD4BF) else Color.White)
    drawPath(path = arrowPath, color = powerColor, style = Stroke(width = 1.8f))

    // 5. Crisp Forward Precision Dotted Ray (Carrom Pool Laser Sight)
    val laserGlowColor = if (traj.isPocketLock) Color(0xFF2DD4BF) else Color(0xFF38BDF8)
    drawLine(
        color = laserGlowColor.copy(alpha = 0.34f),
        start = start,
        end = end,
        strokeWidth = 8.0f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = Color.White.copy(alpha = 0.98f),
        start = start,
        end = end,
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f)),
    )

    // 6. Cushion Bank-Shot Reflection Preview
    if (traj.bounceEndX != null && traj.bounceEndY != null) {
        val bounceEnd = Offset(
            playOriginX + traj.bounceEndX * playSize,
            playOriginY + traj.bounceEndY * playSize,
        )
        drawCircle(color = Color.White, radius = 6.2f, center = end)
        drawCircle(color = Color(0xFF38BDF8), radius = 3.8f, center = end)
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.90f),
            start = end,
            end = bounceEnd,
            strokeWidth = 2.8f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 7f)),
        )
    }

    // 7. Carrom Pool Ghost Striker Circle at exact impact + Target Coin Deflection Arrow
    if (traj.ghostStrikerX != null && traj.ghostStrikerY != null) {
        val ghostCenter = Offset(
            playOriginX + traj.ghostStrikerX * playSize,
            playOriginY + traj.ghostStrikerY * playSize,
        )
        val ghostColor = if (traj.isPocketLock) Color(0xFF2DD4BF) else Color.White
        drawCircle(
            color = ghostColor.copy(alpha = 0.22f),
            radius = playSize * CarromPhysicsEngine.STRIKER_RADIUS,
            center = ghostCenter,
        )
        drawCircle(
            color = ghostColor.copy(alpha = 0.96f),
            radius = playSize * CarromPhysicsEngine.STRIKER_RADIUS,
            center = ghostCenter,
            style = Stroke(width = 2.6f),
        )
    }
    if (traj.hitTargetX != null && traj.hitTargetY != null && traj.targetDeflectEndX != null && traj.targetDeflectEndY != null) {
        val tStart = Offset(playOriginX + traj.hitTargetX * playSize, playOriginY + traj.hitTargetY * playSize)
        val tEnd = Offset(playOriginX + traj.targetDeflectEndX * playSize, playOriginY + traj.targetDeflectEndY * playSize)
        val deflectColor = if (traj.isPocketLock) Color(0xFF2DD4BF) else Color(0xFFFDE047)
        val tdx = tEnd.x - tStart.x
        val tdy = tEnd.y - tStart.y
        val tLen = hypot(tdx, tdy).coerceAtLeast(1f)
        val tux = tdx / tLen
        val tuy = tdy / tLen

        if (traj.isPocketLock) {
            drawLine(
                color = deflectColor.copy(alpha = 0.42f),
                start = tStart,
                end = tEnd,
                strokeWidth = 10f,
                cap = StrokeCap.Round,
            )
        }
        drawLine(
            color = deflectColor.copy(alpha = 0.98f),
            start = tStart,
            end = tEnd,
            strokeWidth = if (traj.isPocketLock) 4.4f else 3.6f,
            cap = StrokeCap.Round,
        )

        // Crisp arrowhead at end of target deflection vector
        val headSize = playSize * 0.022f
        val dPerpX = -tuy
        val dPerpY = tux
        val dArrow = Path().apply {
            moveTo(tEnd.x + tux * headSize * 0.4f, tEnd.y + tuy * headSize * 0.4f)
            lineTo(tEnd.x - tux * headSize * 0.8f + dPerpX * headSize * 0.65f, tEnd.y - tuy * headSize * 0.8f + dPerpY * headSize * 0.65f)
            lineTo(tEnd.x - tux * headSize * 0.8f - dPerpX * headSize * 0.65f, tEnd.y - tuy * headSize * 0.8f - dPerpY * headSize * 0.65f)
            close()
        }
        drawPath(path = dArrow, color = deflectColor)

        // Pulsing Target Pocket-Lock Ring when the cut goes cleanly into a corner pocket!
        if (traj.isPocketLock && traj.pocketLockX != null && traj.pocketLockY != null) {
            val pkCenter = Offset(playOriginX + traj.pocketLockX * playSize, playOriginY + traj.pocketLockY * playSize)
            val lockR = playSize * CarromPhysicsEngine.POCKET_VISUAL_RADIUS * (1.26f + pulse * 0.24f)
            drawCircle(
                color = Color(0xFF2DD4BF).copy(alpha = 0.34f),
                radius = lockR,
                center = pkCenter,
            )
            drawCircle(
                color = Color(0xFF2DD4BF),
                radius = lockR,
                center = pkCenter,
                style = Stroke(width = 3.5f),
            )
        }
    }
    // Keep unused angleRad suppressed cleanly by using it for subtle aim notch
    val notchX = start.x + (cos(angleRad) * (powerRadius * 0.72f)).toFloat()
    val notchY = start.y + (sin(angleRad) * (powerRadius * 0.72f)).toFloat()
    drawCircle(color = Color.White.copy(alpha = 0.75f), radius = 3.2f, center = Offset(notchX, notchY))
}

private fun DrawScope.drawCarromCoin(
    type: PieceType,
    puckSet: PuckSetDesign,
    center: Offset,
    radius: Float,
    alpha: Float,
) {
    if (radius <= 0.5f) return
    val (fill, rim, groove) = when (type) {
        PieceType.WHITE -> Triple(puckSet.whiteFill, puckSet.whiteRim, puckSet.whiteGroove)
        PieceType.BLACK -> Triple(puckSet.blackFill, puckSet.blackRim, puckSet.blackGroove)
        PieceType.QUEEN -> Triple(puckSet.queenFill, puckSet.queenRim, puckSet.queenAccent)
        PieceType.STRIKER -> Triple(puckSet.whiteFill, puckSet.whiteRim, puckSet.whiteGroove)
    }

    // Soft 3D tabletop shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.34f * alpha),
        radius = radius * 1.04f,
        center = Offset(center.x + radius * 0.14f, center.y + radius * 0.18f),
    )

    // Outer beveled rim
    drawCircle(
        brush = Brush.radialGradient(
            listOf(fill.copy(alpha = alpha), rim.copy(alpha = alpha)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.3f,
        ),
        radius = radius,
        center = center,
    )

    // Outer edge outline
    drawCircle(
        color = Color.Black.copy(alpha = 0.32f * alpha),
        radius = radius,
        center = center,
        style = Stroke(width = 1.2f),
    )

    // Classic turned-wood concentric grooves
    drawCircle(
        color = groove.copy(alpha = 0.65f * alpha),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = (radius * 0.11f).coerceAtLeast(1f)),
    )
    drawCircle(
        color = groove.copy(alpha = 0.45f * alpha),
        radius = radius * 0.42f,
        center = center,
        style = Stroke(width = (radius * 0.08f).coerceAtLeast(0.8f)),
    )

    // Red Queen Crown / Star emblem
    if (type == PieceType.QUEEN) {
        drawCircle(
            color = puckSet.queenAccent.copy(alpha = 0.92f * alpha),
            radius = radius * 0.22f,
            center = center,
        )
    }

    // Top-left specular highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.28f * alpha),
        radius = radius * 0.26f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
    )
}

private fun DrawScope.drawStrikerPiece(
    design: StrikerDesign,
    center: Offset,
    radius: Float,
    alpha: Float,
) {
    if (radius <= 0.5f) return

    // Deep tabletop shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.42f * alpha),
        radius = radius * 1.06f,
        center = Offset(center.x + radius * 0.14f, center.y + radius * 0.18f),
    )

    // Striker acrylic body
    drawCircle(
        brush = Brush.radialGradient(
            listOf(design.baseColor.copy(alpha = alpha), design.rimColor.copy(alpha = 0.45f * alpha)),
            center = Offset(center.x - radius * 0.22f, center.y - radius * 0.22f),
            radius = radius * 1.35f,
        ),
        radius = radius,
        center = center,
    )

    // Metallic rim band
    drawCircle(
        color = design.rimColor.copy(alpha = alpha),
        radius = radius * 0.94f,
        center = center,
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(2f)),
    )

    // Unique Procedural Striker Emblem Artwork
    val accent = design.accentColor.copy(alpha = alpha)
    val rim = design.rimColor.copy(alpha = alpha)
    val strokeW = (radius * 0.09f).coerceAtLeast(1.4f)

    when (design.emblem) {
        StrikerEmblem.CLASSIC_RINGS -> {
            drawCircle(accent, radius * 0.62f, center, style = Stroke(width = strokeW))
            drawCircle(rim, radius * 0.36f, center, style = Stroke(width = strokeW))
            drawCircle(accent, radius * 0.14f, center)
        }
        StrikerEmblem.DRAGON_SWIRL, StrikerEmblem.PHOENIX_SUN -> {
            for (i in 0 until 8) {
                val a = i * 45f
                drawArc(
                    color = if (i % 2 == 0) accent else rim,
                    startAngle = a,
                    sweepAngle = 28f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.62f, center.y - radius * 0.62f),
                    size = Size(radius * 1.24f, radius * 1.24f),
                    style = Stroke(width = strokeW * 1.4f, cap = StrokeCap.Round),
                )
            }
            drawCircle(accent, radius * 0.26f, center)
        }
        StrikerEmblem.ROYAL_CROWN -> {
            val crown = Path().apply {
                moveTo(center.x - radius * 0.46f, center.y + radius * 0.26f)
                lineTo(center.x - radius * 0.52f, center.y - radius * 0.22f)
                lineTo(center.x - radius * 0.18f, center.y + radius * 0.02f)
                lineTo(center.x, center.y - radius * 0.40f)
                lineTo(center.x + radius * 0.18f, center.y + radius * 0.02f)
                lineTo(center.x + radius * 0.52f, center.y - radius * 0.22f)
                lineTo(center.x + radius * 0.46f, center.y + radius * 0.26f)
                close()
            }
            drawPath(crown, color = accent)
            drawCircle(Color.White.copy(alpha = 0.85f * alpha), radius * 0.10f, Offset(center.x, center.y - radius * 0.42f))
        }
        StrikerEmblem.CYBER_RING -> {
            drawCircle(accent, radius * 0.66f, center, style = Stroke(width = strokeW * 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f))))
            drawCircle(rim, radius * 0.38f, center, style = Stroke(width = strokeW))
            drawCircle(accent, radius * 0.16f, center)
        }
        StrikerEmblem.LOTUS_BLOOM, StrikerEmblem.JADE_MANDALA -> {
            for (i in 0 until 6) {
                val rad = (i * 60.0) * PI / 180.0
                val px = center.x + (cos(rad) * radius * 0.34f).toFloat()
                val py = center.y + (sin(rad) * radius * 0.34f).toFloat()
                drawCircle(accent.copy(alpha = 0.72f * alpha), radius * 0.24f, Offset(px, py), style = Stroke(width = strokeW))
            }
            drawCircle(rim, radius * 0.18f, center)
        }
        StrikerEmblem.TITANIUM_HEX -> {
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val rad = (i * 60.0 - 30.0) * PI / 180.0
                    val x = center.x + (cos(rad) * radius * 0.58f).toFloat()
                    val y = center.y + (sin(rad) * radius * 0.58f).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(hex, color = accent.copy(alpha = 0.28f * alpha))
            drawPath(hex, color = accent, style = Stroke(width = strokeW * 1.2f))
            drawCircle(rim, radius * 0.18f, center)
        }
        StrikerEmblem.OBSIDIAN_STAR, StrikerEmblem.GRANDMASTER_DIAMOND -> {
            val star = Path().apply {
                val points = if (design.emblem == StrikerEmblem.GRANDMASTER_DIAMOND) 8 else 6
                for (i in 0 until points * 2) {
                    val r = if (i % 2 == 0) radius * 0.64f else radius * 0.28f
                    val rad = (i * 180.0 / points - 90.0) * PI / 180.0
                    val x = center.x + (cos(rad) * r).toFloat()
                    val y = center.y + (sin(rad) * r).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, color = accent.copy(alpha = 0.85f * alpha))
            drawCircle(Color.White.copy(alpha = 0.75f * alpha), radius * 0.14f, center)
        }
        StrikerEmblem.CELESTIAL_SUN -> {
            val star = Path().apply {
                for (i in 0 until 20) {
                    val r = if (i % 2 == 0) radius * 0.68f else radius * 0.30f
                    val rad = (i * 18.0 - 90.0) * PI / 180.0
                    val x = center.x + (cos(rad) * r).toFloat()
                    val y = center.y + (sin(rad) * r).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, color = accent.copy(alpha = 0.90f * alpha))
            drawCircle(Color.White.copy(alpha = 0.80f * alpha), radius * 0.16f, center)
        }
        StrikerEmblem.AURORA_NOVA -> {
            drawCircle(
                brush = Brush.sweepGradient(listOf(rim, accent, Color.White, rim), center = center),
                radius = radius * 0.62f,
                center = center,
                style = Stroke(width = strokeW * 1.4f),
            )
            drawCircle(accent, radius * 0.24f, center)
        }
        StrikerEmblem.SAMURAI_BLADE -> {
            drawLine(
                color = accent,
                start = Offset(center.x - radius * 0.52f, center.y + radius * 0.52f),
                end = Offset(center.x + radius * 0.52f, center.y - radius * 0.52f),
                strokeWidth = strokeW * 1.6f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = rim,
                start = Offset(center.x - radius * 0.45f, center.y - radius * 0.45f),
                end = Offset(center.x + radius * 0.45f, center.y + radius * 0.45f),
                strokeWidth = strokeW * 1.3f,
                cap = StrokeCap.Round,
            )
            drawCircle(accent, radius * 0.16f, center)
        }
        StrikerEmblem.EMERALD_VIPER -> {
            val diamond = Path().apply {
                moveTo(center.x, center.y - radius * 0.64f)
                lineTo(center.x + radius * 0.44f, center.y)
                lineTo(center.x, center.y + radius * 0.64f)
                lineTo(center.x - radius * 0.44f, center.y)
                close()
            }
            drawPath(diamond, color = accent.copy(alpha = 0.35f * alpha))
            drawPath(diamond, color = accent, style = Stroke(width = strokeW * 1.3f))
            drawCircle(rim, radius * 0.16f, center)
        }
    }

    // Crisp specular shine
    drawCircle(
        color = Color.White.copy(alpha = 0.30f * alpha),
        radius = radius * 0.24f,
        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
    )
}

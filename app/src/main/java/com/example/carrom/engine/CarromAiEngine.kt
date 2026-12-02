package com.example.carrom.engine

import com.example.carrom.model.AiDifficulty
import com.example.carrom.model.CarromPiece
import com.example.carrom.model.PieceType
import com.example.carrom.model.PlayerSide
import com.example.carrom.model.QueenState
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class AiShotPlan(
    val strikerX: Float,
    val dirX: Float,
    val dirY: Float,
    val powerRatio: Float,
)

/**
 * 6-Tier Intelligent Offline Carrom AI:
 * - Shot Angle Calculation (direct cut shots & ghost-ball contact geometry)
 * - Cushion Rebound / Bank Shot Calculation (left & right cushion reflections)
 * - Queen Strategy (opportunistic Queen hunting & mandatory Cover priority)
 * - Defensive / Safety Shots when no clean pocket exists
 * - Works for BOTH PLAYER_1 and PLAYER_2 (enabling AI vs AI live matches!)
 */
object CarromAiEngine {

    private data class CandidateShot(
        val strikerX: Float,
        val dirX: Float,
        val dirY: Float,
        val powerRatio: Float,
        val score: Float,
    )

    fun chooseShot(
        pieces: List<CarromPiece>,
        difficulty: AiDifficulty,
        queenState: QueenState,
        allowAnyColor: Boolean = false,
        shooter: PlayerSide = PlayerSide.PLAYER_2,
        random: Random = Random.Default,
    ): AiShotPlan {
        val baselineY = CarromPhysicsEngine.baselineYFor(shooter)
        val ownType = shooter.assignedPieceType()
        val oppType = shooter.opponent().assignedPieceType()
        val isPendingMyQueen = (shooter == PlayerSide.PLAYER_2 && queenState == QueenState.PENDING_COVER_P2) ||
            (shooter == PlayerSide.PLAYER_1 && queenState == QueenState.PENDING_COVER_P1)

        val ownCoins = pieces.filter {
            !it.isPocketed && if (allowAnyColor) (it.type == PieceType.WHITE || it.type == PieceType.BLACK) else it.type == ownType
        }
        val queen = pieces.firstOrNull { it.type == PieceType.QUEEN && !it.isPocketed }

        val targetCoins = buildList {
            if (isPendingMyQueen) {
                addAll(ownCoins)
            } else {
                addAll(ownCoins)
                if (queen != null && (allowAnyColor || ownCoins.size <= 7)) {
                    add(queen)
                }
            }
        }

        val candidates = mutableListOf<CandidateShot>()
        val sampleCount = when (difficulty) {
            AiDifficulty.BEGINNER -> 7
            AiDifficulty.EASY -> 10
            AiDifficulty.MEDIUM -> 13
            AiDifficulty.HARD -> 16
            AiDifficulty.EXPERT -> 20
            AiDifficulty.MASTER -> 24
        }

        val strikerSpots = (0..sampleCount).map { idx ->
            val t = idx.toFloat() / sampleCount.toFloat()
            CarromPhysicsEngine.BASELINE_MIN_X +
                (CarromPhysicsEngine.BASELINE_MAX_X - CarromPhysicsEngine.BASELINE_MIN_X) * t
        }.filter { x -> CarromPhysicsEngine.isStrikerSpotValid(pieces, x, shooter) }
            .ifEmpty { listOf(CarromPhysicsEngine.findNearestValidStrikerX(pieces, 0.5f, shooter)) }

        val contactDist = CarromPhysicsEngine.STRIKER_RADIUS + CarromPhysicsEngine.COIN_RADIUS

        // 1. Direct Cut-Shot Evaluation
        for (coin in targetCoins) {
            for (pocket in CarromPhysicsEngine.pockets) {
                val c2pX = pocket.x - coin.x
                val c2pY = pocket.y - coin.y
                val c2pDist = hypot(c2pX, c2pY)
                if (c2pDist < 0.01f) continue

                val ux = c2pX / c2pDist
                val uy = c2pY / c2pDist
                val ghostX = coin.x - ux * contactDist
                val ghostY = coin.y - uy * contactDist

                if (ghostX < CarromPhysicsEngine.STRIKER_RADIUS || ghostX > 1f - CarromPhysicsEngine.STRIKER_RADIUS ||
                    ghostY < CarromPhysicsEngine.STRIKER_RADIUS || ghostY > 1f - CarromPhysicsEngine.STRIKER_RADIUS
                ) continue

                val coinPathBlockers = countBlockersAlongSegment(
                    pieces = pieces,
                    x1 = coin.x, y1 = coin.y,
                    x2 = pocket.x, y2 = pocket.y,
                    corridorRadius = CarromPhysicsEngine.COIN_RADIUS * 1.85f,
                    ignoreId = coin.id,
                )

                for (sx in strikerSpots) {
                    val s2gX = ghostX - sx
                    val s2gY = ghostY - baselineY
                    val s2gDist = hypot(s2gX, s2gY)
                    if (s2gDist < 0.03f) continue

                    val dirX = s2gX / s2gDist
                    val dirY = s2gY / s2gDist

                    val alignment = dirX * ux + dirY * uy
                    if (alignment < 0.22f) continue

                    val strikerPathBlockers = countBlockersAlongSegment(
                        pieces = pieces,
                        x1 = sx, y1 = baselineY,
                        x2 = ghostX, y2 = ghostY,
                        corridorRadius = CarromPhysicsEngine.STRIKER_RADIUS + CarromPhysicsEngine.COIN_RADIUS * 0.85f,
                        ignoreId = coin.id,
                    )

                    val isQueenTarget = coin.type == PieceType.QUEEN
                    var shotScore = alignment * 125f
                    shotScore -= s2gDist * 28f
                    shotScore -= c2pDist * 40f
                    shotScore -= strikerPathBlockers * 60f
                    shotScore -= coinPathBlockers * 72f

                    // Penalize shooting straight into own baseline corner pocket (reduces striker fouls)
                    val foulRisk = isDirectionTowardsPocket(sx, baselineY, dirX, dirY)
                    if (foulRisk) shotScore -= 48f

                    if (isQueenTarget && !isPendingMyQueen) {
                        shotScore += if (difficulty.ordinal >= AiDifficulty.HARD.ordinal) 30f else 14f
                    }
                    if (isPendingMyQueen) {
                        shotScore += 32f
                    }

                    val neededPower = (0.36f + (s2gDist + c2pDist) * 0.44f + (1f - alignment) * 0.26f)
                        .coerceIn(0.32f, 0.96f)

                    candidates += CandidateShot(
                        strikerX = sx,
                        dirX = dirX,
                        dirY = dirY,
                        powerRatio = neededPower,
                        score = shotScore,
                    )
                }
            }
        }

        // 2. Cushion Rebound / Bank Shot Calculation (unlocked for Medium+ AI when direct cuts are blocked!)
        if (difficulty.ordinal >= AiDifficulty.MEDIUM.ordinal) {
            val minWall = CarromPhysicsEngine.STRIKER_RADIUS
            val maxWall = 1f - CarromPhysicsEngine.STRIKER_RADIUS
            val reboundCoins = targetCoins.take(5)
            for (coin in reboundCoins) {
                // Mirror target coin across left wall (x = minWall) and right wall (x = maxWall)
                val mirroredXs = listOf(2f * minWall - coin.x, 2f * maxWall - coin.x)
                for (mx in mirroredXs) {
                    val sx = strikerSpots[strikerSpots.size / 2]
                    val dx = mx - sx
                    val dy = coin.y - baselineY
                    val dist = hypot(dx, dy)
                    if (dist < 0.08f) continue
                    val dirX = dx / dist
                    val dirY = dy / dist
                    // Only accept forward bank shots away from baseline
                    val forwardOk = if (shooter == PlayerSide.PLAYER_2) dirY > 0.15f else dirY < -0.15f
                    if (!forwardOk) continue
                    val bankScore = 58f + difficulty.skillWeight * 24f - dist * 20f
                    candidates += CandidateShot(
                        strikerX = sx,
                        dirX = dirX,
                        dirY = dirY,
                        powerRatio = (0.58f + dist * 0.24f).coerceIn(0.50f, 0.94f),
                        score = bankScore,
                    )
                }
            }
        }

        // 3. Pick optimal shot based on difficulty tier
        val chosen = if (candidates.isNotEmpty()) {
            val sorted = candidates.sortedByDescending { it.score }
            val best = sorted.first()
            if (best.score < 25f && difficulty.ordinal >= AiDifficulty.HARD.ordinal && ownCoins.isNotEmpty()) {
                // Defensive Safety Shot: gently nudge an own coin closer to a pocket without risking a foul!
                buildDefensiveShot(pieces, ownCoins, strikerSpots, baselineY)
            } else {
                val poolSize = when (difficulty) {
                    AiDifficulty.BEGINNER -> sorted.size.coerceAtMost(7)
                    AiDifficulty.EASY -> sorted.size.coerceAtMost(5)
                    AiDifficulty.MEDIUM -> sorted.size.coerceAtMost(3)
                    AiDifficulty.HARD -> sorted.size.coerceAtMost(2)
                    AiDifficulty.EXPERT, AiDifficulty.MASTER -> 1
                }
                sorted[random.nextInt(poolSize)]
            }
        } else {
            val fallbackTarget = targetCoins.firstOrNull()
                ?: pieces.firstOrNull { !it.isPocketed && it.type != PieceType.STRIKER && it.type != oppType }
                ?: pieces.firstOrNull { !it.isPocketed && it.type != PieceType.STRIKER }
            val sx = strikerSpots.first()
            val tx = fallbackTarget?.x ?: 0.5f
            val ty = fallbackTarget?.y ?: 0.5f
            val d = hypot(tx - sx, ty - baselineY).coerceAtLeast(0.01f)
            CandidateShot(sx, (tx - sx) / d, (ty - baselineY) / d, 0.78f, 0f)
        }

        // Apply calibrated human-like angular & power variance for this AI difficulty
        val baseAngle = atan2(chosen.dirY, chosen.dirX)
        val jitterRad = ((random.nextFloat() * 2f - 1f) * difficulty.aimErrorDeg) * (PI.toFloat() / 180f)
        val finalAngle = baseAngle + jitterRad
        val powerJitter = (random.nextFloat() * 2f - 1f) * difficulty.powerVariance
        val finalPower = (chosen.powerRatio + powerJitter).coerceIn(0.28f, 0.98f)

        return AiShotPlan(
            strikerX = chosen.strikerX,
            dirX = cos(finalAngle),
            dirY = sin(finalAngle),
            powerRatio = finalPower,
        )
    }

    private fun buildDefensiveShot(
        pieces: List<CarromPiece>,
        ownCoins: List<CarromPiece>,
        strikerSpots: List<Float>,
        baselineY: Float,
    ): CandidateShot {
        val target = ownCoins.minByOrNull { c ->
            CarromPhysicsEngine.pockets.minOf { pk -> hypot(c.x - pk.x, c.y - pk.y) }
        } ?: ownCoins.first()
        val sx = strikerSpots.minByOrNull { kotlin.math.abs(it - target.x) } ?: strikerSpots.first()
        val dx = target.x - sx
        val dy = target.y - baselineY
        val d = hypot(dx, dy).coerceAtLeast(0.01f)
        return CandidateShot(
            strikerX = sx,
            dirX = dx / d,
            dirY = dy / d,
            powerRatio = 0.44f,
            score = 40f,
        )
    }

    private fun isDirectionTowardsPocket(sx: Float, sy: Float, dirX: Float, dirY: Float): Boolean {
        for (pk in CarromPhysicsEngine.pockets) {
            val vx = pk.x - sx
            val vy = pk.y - sy
            val proj = vx * dirX + vy * dirY
            if (proj <= 0.05f) continue
            val perpSq = (vx * vx + vy * vy) - proj * proj
            if (perpSq < (CarromPhysicsEngine.POCKET_CAPTURE_RADIUS * 1.05f).let { it * it }) {
                return true
            }
        }
        return false
    }

    private fun countBlockersAlongSegment(
        pieces: List<CarromPiece>,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        corridorRadius: Float,
        ignoreId: Int,
    ): Int {
        val segX = x2 - x1
        val segY = y2 - y1
        val segLenSq = segX * segX + segY * segY
        if (segLenSq < 1e-6f) return 0

        var blockers = 0
        for (p in pieces) {
            if (p.isPocketed || p.type == PieceType.STRIKER || p.id == ignoreId) continue
            val t = (((p.x - x1) * segX + (p.y - y1) * segY) / segLenSq).coerceIn(0f, 1f)
            if (t <= 0.04f || t >= 0.96f) continue
            val closestX = x1 + segX * t
            val closestY = y1 + segY * t
            if (hypot(p.x - closestX, p.y - closestY) < corridorRadius) {
                blockers++
            }
        }
        return blockers
    }
}

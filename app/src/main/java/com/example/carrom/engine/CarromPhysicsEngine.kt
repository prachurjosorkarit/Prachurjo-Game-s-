package com.example.carrom.engine

import com.example.carrom.model.AimTrajectory
import com.example.carrom.model.CarromPiece
import com.example.carrom.model.PieceType
import com.example.carrom.model.PlayerSide
import com.example.carrom.model.QueenState
import com.example.carrom.model.ShotTurnResult
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class PocketCoord(val x: Float, val y: Float)

data class ImpactPoint(val x: Float, val y: Float, val speed: Float)

data class PhysicsStepEvents(
    val pieces: List<CarromPiece>,
    val newlyPocketedIds: List<Int>,
    val strikerPocketed: Boolean,
    val maxPieceImpactSpeed: Float,
    val maxWallImpactSpeed: Float,
    val allSettled: Boolean,
    val impactPoints: List<ImpactPoint> = emptyList(),
)

object CarromPhysicsEngine {

    const val COIN_RADIUS = 0.0292f
    const val STRIKER_RADIUS = 0.0392f
    const val COIN_MASS = 1.0f
    const val STRIKER_MASS = 2.45f

    const val POCKET_INSET = 0.055f
    const val POCKET_VISUAL_RADIUS = 0.052f
    const val POCKET_CAPTURE_RADIUS = 0.049f
    const val POCKET_PULL_RADIUS = 0.068f

    const val BASELINE_MIN_X = 0.195f
    const val BASELINE_MAX_X = 0.805f
    const val BASELINE_Y_P1 = 0.818f
    const val BASELINE_Y_P2 = 0.182f

    const val MAX_LAUNCH_SPEED = 2.65f
    const val MIN_LAUNCH_SPEED = 0.22f
    private const val STOP_SPEED_THRESHOLD = 0.016f
    private const val SUB_STEPS = 8

    val pockets: List<PocketCoord> = listOf(
        PocketCoord(POCKET_INSET, POCKET_INSET),
        PocketCoord(1f - POCKET_INSET, POCKET_INSET),
        PocketCoord(POCKET_INSET, 1f - POCKET_INSET),
        PocketCoord(1f - POCKET_INSET, 1f - POCKET_INSET),
    )

    fun baselineYFor(side: PlayerSide): Float =
        if (side == PlayerSide.PLAYER_1) BASELINE_Y_P1 else BASELINE_Y_P2

    /**
     * Converts a 1D baseline slider coordinate [sliderPos] in [BASELINE_MIN_X..BASELINE_MAX_X]
     * into board (x, y) for any of the 4 carrom seats:
     * 0 = South (bottom horizontal), 1 = West (left vertical), 2 = North (top horizontal), 3 = East (right vertical).
     */
    fun baselineCoordsForSeat(seatIndex: Int, sliderPos: Float): Pair<Float, Float> {
        val clamped = sliderPos.coerceIn(BASELINE_MIN_X, BASELINE_MAX_X)
        return when (seatIndex.mod(4)) {
            0 -> clamped to BASELINE_Y_P1
            1 -> BASELINE_Y_P2 to clamped
            2 -> clamped to BASELINE_Y_P2
            else -> BASELINE_Y_P1 to clamped
        }
    }

    fun isStrikerSpotValidForSeat(pieces: List<CarromPiece>, sliderPos: Float, seatIndex: Int): Boolean {
        val (sx, sy) = baselineCoordsForSeat(seatIndex, sliderPos)
        for (p in pieces) {
            if (p.type == PieceType.STRIKER || p.isPocketed) continue
            val minDist = STRIKER_RADIUS + p.radius + 0.004f
            if (hypot(p.x - sx, p.y - sy) < minDist) return false
        }
        return true
    }

    fun findNearestValidStrikerPosForSeat(pieces: List<CarromPiece>, preferredPos: Float, seatIndex: Int): Float {
        val clamped = preferredPos.coerceIn(BASELINE_MIN_X, BASELINE_MAX_X)
        if (isStrikerSpotValidForSeat(pieces, clamped, seatIndex)) return clamped
        val step = 0.015f
        for (i in 1..45) {
            val plus = clamped + i * step
            if (plus <= BASELINE_MAX_X && isStrikerSpotValidForSeat(pieces, plus, seatIndex)) return plus
            val minus = clamped - i * step
            if (minus >= BASELINE_MIN_X && isStrikerSpotValidForSeat(pieces, minus, seatIndex)) return minus
        }
        return clamped
    }

    /**
     * Official 19-coin hexagonal Carrom center rack (Red Queen at center,
     * alternating 6-piece inner ring + 12-piece outer ring forming the classic Y-pattern)
     * plus the active player's striker on the bottom baseline.
     */
    fun createInitialRack(startingTurn: PlayerSide = PlayerSide.PLAYER_1): List<CarromPiece> {
        val list = mutableListOf<CarromPiece>()
        var nextId = 1
        val cx = 0.5f
        val cy = 0.5f
        val spacing = COIN_RADIUS * 2.04f

        // 1. Red Queen at exact center
        list += CarromPiece(
            id = nextId++,
            type = PieceType.QUEEN,
            x = cx,
            y = cy,
            radius = COIN_RADIUS,
            mass = COIN_MASS,
        )

        // 2. Inner ring of 6 coins alternating White and Black
        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60.0) - 90.0)
            val px = cx + (cos(angle) * spacing).toFloat()
            val py = cy + (sin(angle) * spacing).toFloat()
            val type = if (i % 2 == 0) PieceType.WHITE else PieceType.BLACK
            list += CarromPiece(
                id = nextId++,
                type = type,
                x = px,
                y = py,
                radius = COIN_RADIUS,
                mass = COIN_MASS,
            )
        }

        // 3. Outer ring of 12 coins (6 corners + 6 midpoints) preserving 9 White & 9 Black total
        // Inner already has 3 White (i=0,2,4) and 3 Black (i=1,3,5).
        // Outer needs 6 White and 6 Black: put White on all 6 corners (k=0,2,4,6,8,10 -> 6 White)
        // and Black on all 6 edge midpoints (k=1,3,5,7,9,11 -> 6 Black) for the iconic Carrom Y-star!
        val cornerDist = spacing * 2.0f
        val midDist = spacing * sqrt(3.0).toFloat()
        for (k in 0 until 12) {
            val isCorner = k % 2 == 0
            val angle = Math.toRadians((k * 30.0) - 90.0)
            val dist = if (isCorner) cornerDist else midDist
            val px = cx + (cos(angle) * dist).toFloat()
            val py = cy + (sin(angle) * dist).toFloat()
            val type = if (isCorner) PieceType.WHITE else PieceType.BLACK
            list += CarromPiece(
                id = nextId++,
                type = type,
                x = px,
                y = py,
                radius = COIN_RADIUS,
                mass = COIN_MASS,
            )
        }

        // 4. Striker at starting player's baseline
        list += CarromPiece(
            id = 0,
            type = PieceType.STRIKER,
            x = 0.5f,
            y = baselineYFor(startingTurn),
            radius = STRIKER_RADIUS,
            mass = STRIKER_MASS,
        )

        return list
    }

    /**
     * Disc Pool 18-coin rack (9 White + 9 Black + 1 Striker = 19 pieces, no Red Queen).
     */
    fun createDiscPoolRack(startingTurn: PlayerSide = PlayerSide.PLAYER_1): List<CarromPiece> {
        val list = mutableListOf<CarromPiece>()
        var nextId = 1
        val cx = 0.5f
        val cy = 0.5f
        val spacing = COIN_RADIUS * 2.04f

        // Center piece: White coin (1 White)
        list += CarromPiece(id = nextId++, type = PieceType.WHITE, x = cx, y = cy, radius = COIN_RADIUS, mass = COIN_MASS)

        // Inner ring of 6 coins (3 Black, 3 White -> total 4 White, 3 Black)
        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60.0) - 90.0)
            val px = cx + (cos(angle) * spacing).toFloat()
            val py = cy + (sin(angle) * spacing).toFloat()
            val type = if (i % 2 == 0) PieceType.BLACK else PieceType.WHITE
            list += CarromPiece(id = nextId++, type = type, x = px, y = py, radius = COIN_RADIUS, mass = COIN_MASS)
        }

        // Outer ring of 11 coins (5 White + 6 Black -> exact 9 White & 9 Black total)
        val outerR = spacing * 1.94f
        for (k in 0 until 11) {
            val angle = Math.toRadians((k * (360.0 / 11.0)) - 90.0)
            val px = cx + (cos(angle) * outerR).toFloat()
            val py = cy + (sin(angle) * outerR).toFloat()
            val type = if (k % 2 == 0) PieceType.BLACK else PieceType.WHITE
            list += CarromPiece(id = nextId++, type = type, x = px, y = py, radius = COIN_RADIUS, mass = COIN_MASS)
        }

        // Striker
        list += CarromPiece(
            id = 0,
            type = PieceType.STRIKER,
            x = 0.5f,
            y = baselineYFor(startingTurn),
            radius = STRIKER_RADIUS,
            mass = STRIKER_MASS,
        )
        return list
    }

    /**
     * Custom handcrafted puzzle layout for Trick-Shot Challenges.
     */
    fun createTrickShotRack(challenge: com.example.carrom.model.TrickShotChallenge): List<CarromPiece> {
        val list = mutableListOf<CarromPiece>()
        var nextId = 1
        for (spec in challenge.coins) {
            list += CarromPiece(
                id = nextId++,
                type = spec.type,
                x = spec.x,
                y = spec.y,
                radius = COIN_RADIUS,
                mass = COIN_MASS,
            )
        }
        val strikerX = findNearestValidStrikerX(list, 0.5f, PlayerSide.PLAYER_1)
        list += CarromPiece(
            id = 0,
            type = PieceType.STRIKER,
            x = strikerX,
            y = BASELINE_Y_P1,
            radius = STRIKER_RADIUS,
            mass = STRIKER_MASS,
        )
        return list
    }

    /**
     * Golden Shot Bullseye layout: 1 Golden Queen Puck positioned for a precision bank or soft-touch
     * stop inside the glowing bullseye target, guarded by 2 tactical blocker coins!
     */
    fun createGoldenShotRack(variantIndex: Int = 0): Pair<List<CarromPiece>, com.example.carrom.model.GoldenShotTarget> {
        val v = variantIndex.mod(3)
        val target = when (v) {
            0 -> com.example.carrom.model.GoldenShotTarget(x = 0.50f, y = 0.28f)
            1 -> com.example.carrom.model.GoldenShotTarget(x = 0.72f, y = 0.30f)
            else -> com.example.carrom.model.GoldenShotTarget(x = 0.28f, y = 0.30f)
        }
        val queenPos = when (v) {
            0 -> 0.50f to 0.58f
            1 -> 0.55f to 0.56f
            else -> 0.45f to 0.56f
        }
        val blockers = when (v) {
            0 -> listOf(0.36f to 0.44f, 0.64f to 0.44f)
            1 -> listOf(0.44f to 0.40f, 0.70f to 0.52f)
            else -> listOf(0.56f to 0.40f, 0.30f to 0.52f)
        }
        val list = mutableListOf<CarromPiece>()
        list += CarromPiece(
            id = 1,
            type = PieceType.QUEEN,
            x = queenPos.first,
            y = queenPos.second,
            radius = COIN_RADIUS,
            mass = COIN_MASS,
        )
        blockers.forEachIndexed { i, (bx, by) ->
            list += CarromPiece(
                id = i + 2,
                type = if (i % 2 == 0) PieceType.BLACK else PieceType.WHITE,
                x = bx,
                y = by,
                radius = COIN_RADIUS,
                mass = COIN_MASS,
            )
        }
        list += CarromPiece(
            id = 0,
            type = PieceType.STRIKER,
            x = 0.5f,
            y = BASELINE_Y_P1,
            radius = STRIKER_RADIUS,
            mass = STRIKER_MASS,
        )
        return list to target
    }

    /**
     * Custom Match rack supporting configurable coin count (6..18) and optional Queen.
     */
    fun createCustomRack(
        coinCount: Int = 18,
        includeQueen: Boolean = true,
        startingTurn: PlayerSide = PlayerSide.PLAYER_1,
    ): List<CarromPiece> {
        val full = if (includeQueen) createInitialRack(startingTurn) else createDiscPoolRack(startingTurn)
        val clamped = coinCount.coerceIn(6, 18)
        if (clamped >= 18) return full
        val perSide = (clamped / 2).coerceAtLeast(3)
        val whites = full.filter { it.type == PieceType.WHITE }.take(perSide)
        val blacks = full.filter { it.type == PieceType.BLACK }.take(perSide)
        val queen = full.filter { it.type == PieceType.QUEEN }
        val striker = full.filter { it.type == PieceType.STRIKER }
        return queen + whites + blacks + striker
    }

    /**
     * 6 Dedicated Practice Drill Racks (Free, Aim, Power, Angle, Rebound, Queen).
     */
    fun createPracticeDrillRack(subMode: com.example.carrom.model.PracticeSubMode): List<CarromPiece> {
        if (subMode == com.example.carrom.model.PracticeSubMode.FREE) {
            return createInitialRack(PlayerSide.PLAYER_1)
        }
        val list = mutableListOf<CarromPiece>()
        var id = 1
        fun addCoin(type: PieceType, x: Float, y: Float) {
            list += CarromPiece(id = id++, type = type, x = x, y = y, radius = COIN_RADIUS, mass = COIN_MASS)
        }
        when (subMode) {
            com.example.carrom.model.PracticeSubMode.AIM -> {
                addCoin(PieceType.WHITE, 0.24f, 0.24f)
                addCoin(PieceType.WHITE, 0.76f, 0.24f)
                addCoin(PieceType.WHITE, 0.50f, 0.34f)
                addCoin(PieceType.QUEEN, 0.50f, 0.50f)
            }
            com.example.carrom.model.PracticeSubMode.POWER -> {
                // Tight center cluster to drill break power & soft follow-up touches
                addCoin(PieceType.QUEEN, 0.50f, 0.50f)
                for (i in 0 until 6) {
                    val a = Math.toRadians(i * 60.0)
                    addCoin(
                        if (i % 2 == 0) PieceType.WHITE else PieceType.BLACK,
                        0.50f + (cos(a) * COIN_RADIUS * 2.08f).toFloat(),
                        0.50f + (sin(a) * COIN_RADIUS * 2.08f).toFloat(),
                    )
                }
            }
            com.example.carrom.model.PracticeSubMode.ANGLE -> {
                // Sharp cut-angle drills toward top pockets
                addCoin(PieceType.WHITE, 0.32f, 0.24f)
                addCoin(PieceType.WHITE, 0.68f, 0.24f)
                addCoin(PieceType.WHITE, 0.22f, 0.42f)
                addCoin(PieceType.WHITE, 0.78f, 0.42f)
            }
            com.example.carrom.model.PracticeSubMode.REBOUND -> {
                // Coins tucked behind blocker coins requiring left/right cushion rebound shots
                addCoin(PieceType.WHITE, 0.22f, 0.62f)
                addCoin(PieceType.WHITE, 0.78f, 0.62f)
                addCoin(PieceType.BLACK, 0.34f, 0.68f)
                addCoin(PieceType.BLACK, 0.66f, 0.68f)
                addCoin(PieceType.QUEEN, 0.50f, 0.22f)
            }
            com.example.carrom.model.PracticeSubMode.QUEEN -> {
                // Queen + 3 cover coins positioned cleanly for cover combos
                addCoin(PieceType.QUEEN, 0.50f, 0.42f)
                addCoin(PieceType.WHITE, 0.26f, 0.26f)
                addCoin(PieceType.WHITE, 0.74f, 0.26f)
                addCoin(PieceType.WHITE, 0.50f, 0.58f)
            }
            else -> Unit
        }
        val sx = findNearestValidStrikerX(list, 0.5f, PlayerSide.PLAYER_1)
        list += CarromPiece(0, PieceType.STRIKER, sx, BASELINE_Y_P1, radius = STRIKER_RADIUS, mass = STRIKER_MASS)
        return list
    }

    /**
     * Target Challenge rack: 4 Target White Coins + 3 Blocker Black Coins (returns pieces + target IDs).
     */
    fun createTargetChallengeRack(stage: Int = 1): Pair<List<CarromPiece>, Set<Int>> {
        val list = mutableListOf<CarromPiece>()
        val targets = mutableSetOf<Int>()
        var id = 1
        val shift = ((stage % 3) - 1) * 0.04f
        val targetCoords = listOf(
            (0.22f + shift) to 0.24f,
            (0.78f - shift) to 0.24f,
            0.40f to 0.44f,
            0.60f to 0.44f,
        )
        for ((tx, ty) in targetCoords) {
            targets += id
            list += CarromPiece(id++, PieceType.WHITE, tx, ty, radius = COIN_RADIUS, mass = COIN_MASS)
        }
        val blockerCoords = listOf(0.50f to 0.34f, 0.32f to 0.56f, 0.68f to 0.56f)
        for ((bx, by) in blockerCoords) {
            list += CarromPiece(id++, PieceType.BLACK, bx, by, radius = COIN_RADIUS, mass = COIN_MASS)
        }
        val sx = findNearestValidStrikerX(list, 0.5f, PlayerSide.PLAYER_1)
        list += CarromPiece(0, PieceType.STRIKER, sx, BASELINE_Y_P1, radius = STRIKER_RADIUS, mass = STRIKER_MASS)
        return list to targets
    }

    /**
     * Queen Challenge rack: Red Queen guarded by blockers + 4 White cover coins.
     */
    fun createQueenChallengeRack(): List<CarromPiece> {
        val list = mutableListOf<CarromPiece>()
        var id = 1
        list += CarromPiece(id++, PieceType.QUEEN, 0.50f, 0.46f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(id++, PieceType.WHITE, 0.24f, 0.24f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(id++, PieceType.WHITE, 0.76f, 0.24f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(id++, PieceType.WHITE, 0.36f, 0.56f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(id++, PieceType.WHITE, 0.64f, 0.56f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(id++, PieceType.BLACK, 0.44f, 0.38f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(id++, PieceType.BLACK, 0.56f, 0.38f, radius = COIN_RADIUS, mass = COIN_MASS)
        list += CarromPiece(0, PieceType.STRIKER, 0.50f, BASELINE_Y_P1, radius = STRIKER_RADIUS, mass = STRIKER_MASS)
        return list
    }

    /**
     * Checks if placing the striker at (x, baselineY) overlaps any unpocketed coin.
     */
    fun isStrikerSpotValid(pieces: List<CarromPiece>, x: Float, side: PlayerSide): Boolean {
        val clampedX = x.coerceIn(BASELINE_MIN_X, BASELINE_MAX_X)
        val y = baselineYFor(side)
        for (p in pieces) {
            if (p.type == PieceType.STRIKER || p.isPocketed) continue
            val minDist = STRIKER_RADIUS + p.radius + 0.004f
            if (hypot(p.x - clampedX, p.y - y) < minDist) return false
        }
        return true
    }

    /**
     * Finds the nearest valid baseline x coordinate to [preferredX] without overlapping coins.
     */
    fun findNearestValidStrikerX(pieces: List<CarromPiece>, preferredX: Float, side: PlayerSide): Float {
        val clamped = preferredX.coerceIn(BASELINE_MIN_X, BASELINE_MAX_X)
        if (isStrikerSpotValid(pieces, clamped, side)) return clamped
        val step = 0.015f
        for (i in 1..45) {
            val right = clamped + i * step
            if (right <= BASELINE_MAX_X && isStrikerSpotValid(pieces, right, side)) return right
            val left = clamped - i * step
            if (left >= BASELINE_MIN_X && isStrikerSpotValid(pieces, left, side)) return left
        }
        return clamped
    }

    /**
     * Finds a free spot near the board center (0.5, 0.5) to return a penalty coin or uncovered Queen.
     */
    fun findNearestFreeCenterSpot(pieces: List<CarromPiece>, ignoreId: Int = -1): Pair<Float, Float> {
        fun isFree(cx: Float, cy: Float): Boolean {
            if (cx < COIN_RADIUS + 0.08f || cx > 1f - COIN_RADIUS - 0.08f) return false
            if (cy < COIN_RADIUS + 0.08f || cy > 1f - COIN_RADIUS - 0.08f) return false
            return pieces.none { p ->
                !p.isPocketed && p.id != ignoreId && p.type != PieceType.STRIKER &&
                    hypot(p.x - cx, p.y - cy) < (COIN_RADIUS * 2.06f)
            }
        }
        if (isFree(0.5f, 0.5f)) return 0.5f to 0.5f
        for (ring in 1..8) {
            val r = ring * COIN_RADIUS * 2.15f
            val steps = 12 * ring
            for (s in 0 until steps) {
                val a = (2.0 * PI * s) / steps
                val tx = 0.5f + (cos(a) * r).toFloat()
                val ty = 0.5f + (sin(a) * r).toFloat()
                if (isFree(tx, ty)) return tx to ty
            }
        }
        return 0.5f to 0.5f
    }

    /**
     * Precision Pro Aim Raycast:
     * - Swept circle-circle collision against all coins across the board
     * - Exact ghost striker contact point & target coin deflection vector
     * - Live Pocket-Lock detection when the target coin's path points straight into a corner pocket!
     * - Crisp cushion wall bank-shot reflection when no coin is hit first
     */
    fun computeAimTrajectory(
        pieces: List<CarromPiece>,
        strikerX: Float,
        strikerY: Float,
        dirX: Float,
        dirY: Float,
        powerRatio: Float,
        maxAimLength: Float,
    ): AimTrajectory {
        val len = hypot(dirX, dirY)
        if (len < 1e-4f || powerRatio <= 0.01f) {
            return AimTrajectory(strikerX, strikerY, strikerX, strikerY, 0f)
        }
        val nx = dirX / len
        val ny = dirY / len
        val effectiveLen = maxAimLength.coerceAtLeast(0.75f)

        // Distance to nearest board cushion wall for striker center
        val minBound = STRIKER_RADIUS
        val maxBound = 1f - STRIKER_RADIUS
        var wallT = Float.POSITIVE_INFINITY
        var hitVerticalWall = false
        var hitHorizontalWall = false

        if (nx > 1e-5f) {
            val t = (maxBound - strikerX) / nx
            if (t < wallT) {
                wallT = t
                hitVerticalWall = true
                hitHorizontalWall = false
            }
        } else if (nx < -1e-5f) {
            val t = (minBound - strikerX) / nx
            if (t < wallT) {
                wallT = t
                hitVerticalWall = true
                hitHorizontalWall = false
            }
        }
        if (ny > 1e-5f) {
            val t = (maxBound - strikerY) / ny
            if (t < wallT) {
                wallT = t
                hitVerticalWall = false
                hitHorizontalWall = true
            }
        } else if (ny < -1e-5f) {
            val t = (minBound - strikerY) / ny
            if (t < wallT) {
                wallT = t
                hitVerticalWall = false
                hitHorizontalWall = true
            }
        }
        val bestT = max(0f, min(effectiveLen, wallT))

        // Swept circle-circle ray intersection against all active coins
        var hitCoin: CarromPiece? = null
        var hitT = bestT
        for (p in pieces) {
            if (p.type == PieceType.STRIKER || p.isPocketed) continue
            val ocX = p.x - strikerX
            val ocY = p.y - strikerY
            val proj = ocX * nx + ocY * ny
            if (proj <= 0f) continue
            val combinedR = STRIKER_RADIUS + p.radius
            val perpSq = (ocX * ocX + ocY * ocY) - proj * proj
            val radSq = combinedR * combinedR
            if (perpSq >= radSq) continue
            val thc = sqrt(radSq - perpSq)
            val t = proj - thc
            if (t > 0.001f && t < hitT) {
                hitT = t
                hitCoin = p
            }
        }

        val endX = strikerX + nx * hitT
        val endY = strikerY + ny * hitT

        if (hitCoin != null) {
            val dx = hitCoin.x - endX
            val dy = hitCoin.y - endY
            val d = hypot(dx, dy).coerceAtLeast(1e-4f)
            val tx = dx / d
            val ty = dy / d

            // Check if the target coin's deflection ray locks cleanly into a corner pocket!
            var pocketLock: PocketCoord? = null
            var lockDist = Float.POSITIVE_INFINITY
            for (pk in pockets) {
                val px = pk.x - hitCoin.x
                val py = pk.y - hitCoin.y
                val pProj = px * tx + py * ty
                if (pProj <= 0.01f) continue
                val perpSq = (px * px + py * py) - pProj * pProj
                val pocketTol = POCKET_CAPTURE_RADIUS * 1.12f
                if (perpSq <= pocketTol * pocketTol && pProj < lockDist) {
                    // Ensure no other coin blocks the path to the pocket
                    val blocked = pieces.any { other ->
                        other.id != hitCoin.id && other.type != PieceType.STRIKER && !other.isPocketed && run {
                            val ox = other.x - hitCoin.x
                            val oy = other.y - hitCoin.y
                            val op = ox * tx + oy * ty
                            if (op <= 0f || op >= pProj) false
                            else {
                                val oPerpSq = (ox * ox + oy * oy) - op * op
                                oPerpSq < (COIN_RADIUS * 1.92f) * (COIN_RADIUS * 1.92f)
                            }
                        }
                    }
                    if (!blocked) {
                        pocketLock = pk
                        lockDist = pProj
                    }
                }
            }

            val deflectLen = if (pocketLock != null) {
                lockDist
            } else {
                (0.18f + powerRatio * 0.28f).coerceAtMost(0.48f)
            }

            return AimTrajectory(
                startX = strikerX,
                startY = strikerY,
                endX = endX,
                endY = endY,
                powerRatio = powerRatio,
                hitTargetX = hitCoin.x,
                hitTargetY = hitCoin.y,
                targetDeflectEndX = if (pocketLock != null) pocketLock.x else (hitCoin.x + tx * deflectLen).coerceIn(COIN_RADIUS, 1f - COIN_RADIUS),
                targetDeflectEndY = if (pocketLock != null) pocketLock.y else (hitCoin.y + ty * deflectLen).coerceIn(COIN_RADIUS, 1f - COIN_RADIUS),
                ghostStrikerX = endX,
                ghostStrikerY = endY,
                isPocketLock = pocketLock != null,
                pocketLockX = pocketLock?.x,
                pocketLockY = pocketLock?.y,
            )
        }

        // Bank-shot reflection preview off cushion wall
        var bounceEndX: Float? = null
        var bounceEndY: Float? = null
        val hitWall = wallT <= effectiveLen && (hitVerticalWall || hitHorizontalWall)
        if (hitWall) {
            val rx = if (hitVerticalWall) -nx else nx
            val ry = if (hitHorizontalWall) -ny else ny
            val remainLen = (0.18f + powerRatio * 0.16f).coerceIn(0.14f, 0.34f)
            bounceEndX = (endX + rx * remainLen).coerceIn(minBound, maxBound)
            bounceEndY = (endY + ry * remainLen).coerceIn(minBound, maxBound)
        }

        return AimTrajectory(
            startX = strikerX,
            startY = strikerY,
            endX = endX,
            endY = endY,
            powerRatio = powerRatio,
            bounceEndX = bounceEndX,
            bounceEndY = bounceEndY,
        )
    }

    /**
     * Advances the entire Carrom board physics by [dtSeconds] using 8 sub-steps
     * to guarantee accurate elastic collisions and zero tunneling on high-speed breaks.
     */
    fun stepSimulation(
        pieces: List<CarromPiece>,
        dtSeconds: Float,
        strikerFrictionBonus: Float = 1.0f,
    ): PhysicsStepEvents {
        val safeDt = dtSeconds.coerceIn(0.001f, 0.034f)
        val subDt = safeDt / SUB_STEPS

        // Mutable working arrays for zero-allocation hot loop
        val count = pieces.size
        val xs = FloatArray(count) { pieces[it].x }
        val ys = FloatArray(count) { pieces[it].y }
        val vxs = FloatArray(count) { pieces[it].vx }
        val vys = FloatArray(count) { pieces[it].vy }
        val rs = FloatArray(count) { pieces[it].radius }
        val invMass = FloatArray(count) { 1f / pieces[it].mass }
        val types = Array(count) { pieces[it].type }
        val ids = IntArray(count) { pieces[it].id }
        val pocketed = BooleanArray(count) { pieces[it].isPocketed }
        val pocketIdx = IntArray(count) { pieces[it].pocketIndex }
        val pocketAnim = FloatArray(count) { pieces[it].pocketAnimProgress }

        val newlyPocketed = mutableListOf<Int>()
        val impacts = mutableListOf<ImpactPoint>()
        var strikerPocketedNow = false
        var maxPieceImpact = 0f
        var maxWallImpact = 0f

        for (step in 0 until SUB_STEPS) {
            // 1. Integrate positions, apply pocket gravity well & powder glide friction
            for (i in 0 until count) {
                if (pocketed[i]) {
                    if (pocketAnim[i] < 1f) {
                        pocketAnim[i] = (pocketAnim[i] + subDt * 5.2f).coerceAtMost(1f)
                        val pk = pockets.getOrNull(pocketIdx[i])
                        if (pk != null) {
                            xs[i] += (pk.x - xs[i]) * (subDt * 14f).coerceAtMost(1f)
                            ys[i] += (pk.y - ys[i]) * (subDt * 14f).coerceAtMost(1f)
                        }
                    }
                    continue
                }

                xs[i] += vxs[i] * subDt
                ys[i] += vys[i] * subDt

                // Pocket capture & gentle lip pull
                var fellIn = false
                for (pIdx in pockets.indices) {
                    val pk = pockets[pIdx]
                    val dx = pk.x - xs[i]
                    val dy = pk.y - ys[i]
                    val dist = hypot(dx, dy)
                    val captureR = if (types[i] == PieceType.STRIKER) POCKET_CAPTURE_RADIUS * 0.94f else POCKET_CAPTURE_RADIUS
                    if (dist < captureR) {
                        pocketed[i] = true
                        pocketIdx[i] = pIdx
                        pocketAnim[i] = 0.05f
                        vxs[i] = 0f
                        vys[i] = 0f
                        if (types[i] == PieceType.STRIKER) {
                            strikerPocketedNow = true
                        } else {
                            newlyPocketed += ids[i]
                        }
                        fellIn = true
                        break
                    } else if (dist < POCKET_PULL_RADIUS && dist > 1e-4f) {
                        // Subtle realistic rim gravity towards pocket hole
                        val pull = (1f - dist / POCKET_PULL_RADIUS) * 0.65f * subDt
                        vxs[i] += (dx / dist) * pull
                        vys[i] += (dy / dist) * pull
                    }
                }
                if (fellIn) continue

                // Wall cushion collisions (restitution 0.82)
                val r = rs[i]
                if (xs[i] < r) {
                    xs[i] = r
                    val impact = kotlin.math.abs(vxs[i])
                    if (impact > maxWallImpact) maxWallImpact = impact
                    vxs[i] = kotlin.math.abs(vxs[i]) * 0.82f
                } else if (xs[i] > 1f - r) {
                    xs[i] = 1f - r
                    val impact = kotlin.math.abs(vxs[i])
                    if (impact > maxWallImpact) maxWallImpact = impact
                    vxs[i] = -kotlin.math.abs(vxs[i]) * 0.82f
                }
                if (ys[i] < r) {
                    ys[i] = r
                    val impact = kotlin.math.abs(vys[i])
                    if (impact > maxWallImpact) maxWallImpact = impact
                    vys[i] = kotlin.math.abs(vys[i]) * 0.82f
                } else if (ys[i] > 1f - r) {
                    ys[i] = 1f - r
                    val impact = kotlin.math.abs(vys[i])
                    if (impact > maxWallImpact) maxWallImpact = impact
                    vys[i] = -kotlin.math.abs(vys[i]) * 0.82f
                }

                // Authentic Carrom powder-board glide friction (viscous + Coulomb rolling drag)
                val speed = hypot(vxs[i], vys[i])
                if (speed > 0f) {
                    val baseDrag = if (types[i] == PieceType.STRIKER) 1.55f * strikerFrictionBonus else 1.72f
                    val expFactor = exp((-baseDrag * subDt).toDouble()).toFloat()
                    var newSpeed = speed * expFactor - (0.145f * subDt)
                    if (newSpeed <= STOP_SPEED_THRESHOLD && speed < 0.055f) {
                        newSpeed = 0f
                    }
                    val ratio = if (speed > 1e-6f) max(0f, newSpeed) / speed else 0f
                    vxs[i] *= ratio
                    vys[i] *= ratio
                }
            }

            // 2. Pairwise elastic circle-circle collisions
            for (i in 0 until count) {
                if (pocketed[i]) continue
                for (j in i + 1 until count) {
                    if (pocketed[j]) continue
                    val dx = xs[j] - xs[i]
                    val dy = ys[j] - ys[i]
                    val minDist = rs[i] + rs[j]
                    val distSq = dx * dx + dy * dy
                    if (distSq >= minDist * minDist) continue

                    val dist = sqrt(distSq)
                    val nx: Float
                    val ny: Float
                    if (dist > 1e-5f) {
                        nx = dx / dist
                        ny = dy / dist
                    } else {
                        nx = 1f
                        ny = 0f
                    }

                    // Positional overlap resolution weighted by inverse mass
                    val overlap = minDist - dist
                    val invSum = invMass[i] + invMass[j]
                    if (overlap > 0f && invSum > 0f) {
                        val corr = (overlap / invSum) * 1.005f
                        xs[i] -= nx * corr * invMass[i]
                        ys[i] -= ny * corr * invMass[i]
                        xs[j] += nx * corr * invMass[j]
                        ys[j] += ny * corr * invMass[j]
                    }

                    // Relative velocity along collision normal
                    val rvx = vxs[j] - vxs[i]
                    val rvy = vys[j] - vys[i]
                    val velAlongNormal = rvx * nx + rvy * ny
                    if (velAlongNormal > 0f) continue

                    val impactSpeed = -velAlongNormal
                    if (impactSpeed > maxPieceImpact) maxPieceImpact = impactSpeed
                    if (impactSpeed > 0.35f && impacts.size < 4) {
                        val hitX = xs[i] + nx * rs[i]
                        val hitY = ys[i] + ny * rs[i]
                        impacts += ImpactPoint(hitX, hitY, impactSpeed)
                    }

                    val involvesStriker = types[i] == PieceType.STRIKER || types[j] == PieceType.STRIKER
                    val restitution = if (involvesStriker) 0.92f else 0.89f
                    val impulse = -(1f + restitution) * velAlongNormal / invSum
                    vxs[i] -= impulse * invMass[i] * nx
                    vys[i] -= impulse * invMass[i] * ny
                    vxs[j] += impulse * invMass[j] * nx
                    vys[j] += impulse * invMass[j] * ny
                }
            }
        }

        // Check whether every active piece has come to rest AND pocket drop animations finished
        var anyMoving = false
        val updated = List(count) { i ->
            if (!pocketed[i] && (vxs[i] != 0f || vys[i] != 0f)) {
                anyMoving = true
            }
            if (pocketed[i] && pocketAnim[i] < 1f) {
                anyMoving = true
            }
            pieces[i].copy(
                x = xs[i],
                y = ys[i],
                vx = vxs[i],
                vy = vys[i],
                isPocketed = pocketed[i],
                pocketIndex = pocketIdx[i],
                pocketAnimProgress = pocketAnim[i],
            )
        }

        return PhysicsStepEvents(
            pieces = updated,
            newlyPocketedIds = newlyPocketed,
            strikerPocketed = strikerPocketedNow,
            maxPieceImpactSpeed = maxPieceImpact,
            maxWallImpactSpeed = maxWallImpact,
            allSettled = !anyMoving,
            impactPoints = impacts,
        )
    }

    /**
     * Resolves official Classic Carrom rules after all pieces settle from a shot:
     * - Striker foul returns 1 pocketed coin of the shooter (and forfeits uncovered Queen)
     * - Red Queen requires a valid cover coin (either in the same shot or next bonus shot)
     * - Pocketing own color grants an extra turn
     * - Clearing all 9 assigned coins wins the round!
     */
    fun resolveShot(
        pieces: List<CarromPiece>,
        shooter: PlayerSide,
        queenState: QueenState,
        shotPocketedIds: List<Int>,
        strikerPocketed: Boolean,
        foulRuleEnabled: Boolean = true,
        queenRuleEnabled: Boolean = true,
    ): Pair<List<CarromPiece>, ShotTurnResult> {
        val working = pieces.toMutableList()
        val ownType = shooter.assignedPieceType()
        val oppType = shooter.opponent().assignedPieceType()

        val pocketedThisShot = shotPocketedIds.mapNotNull { id -> working.firstOrNull { it.id == id } }
        val pocketedOwn = pocketedThisShot.count { it.type == ownType }
        val pocketedOpp = pocketedThisShot.count { it.type == oppType }
        val pocketedQueen = pocketedThisShot.any { it.type == PieceType.QUEEN }

        fun returnPieceToCenter(type: PieceType): Boolean {
            val idx = working.indexOfFirst { it.type == type && it.isPocketed }
            if (idx < 0) return false
            val (fx, fy) = findNearestFreeCenterSpot(working, ignoreId = working[idx].id)
            working[idx] = working[idx].copy(
                x = fx,
                y = fy,
                vx = 0f,
                vy = 0f,
                isPocketed = false,
                pocketIndex = -1,
                pocketAnimProgress = 0f,
            )
            return true
        }

        var nextQueenState = queenState
        var queenCoveredNow = false
        var nextTurn = shooter.opponent()
        var title = if (shooter == PlayerSide.PLAYER_1) "Opponent's Turn" else "Your Turn"
        var subtitle = "Line up your next strike"
        var isFoul = false

        val wasPendingMine = queenRuleEnabled && ((shooter == PlayerSide.PLAYER_1 && queenState == QueenState.PENDING_COVER_P1) ||
            (shooter == PlayerSide.PLAYER_2 && queenState == QueenState.PENDING_COVER_P2))

        if (strikerPocketed && foulRuleEnabled) {
            isFoul = true
            if (pocketedQueen || wasPendingMine) {
                returnPieceToCenter(PieceType.QUEEN)
                nextQueenState = QueenState.ON_BOARD
            }
            val returnedOwn = returnPieceToCenter(ownType)
            nextTurn = shooter.opponent()
            title = "Striker Foul!"
            subtitle = if (returnedOwn) "1 coin returned to center • Turn passes" else "Turn passes to opponent"
        } else {
            if (pocketedQueen && queenRuleEnabled) {
                if (pocketedOwn > 0) {
                    nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                    queenCoveredNow = true
                    nextTurn = shooter
                    title = "Queen Covered!"
                    subtitle = "+3 Bonus • Extra turn!"
                } else {
                    val ownStillOnBoard = working.any { it.type == ownType && !it.isPocketed }
                    if (ownStillOnBoard) {
                        nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.PENDING_COVER_P1 else QueenState.PENDING_COVER_P2
                        nextTurn = shooter
                        title = "Queen Pocketed!"
                        subtitle = "Sink your coin now to cover the Queen"
                    } else {
                        nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                        queenCoveredNow = true
                    }
                }
            } else if (wasPendingMine) {
                if (pocketedOwn > 0) {
                    nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                    queenCoveredNow = true
                    nextTurn = shooter
                    title = "Queen Covered!"
                    subtitle = "Brilliant cover • Extra turn!"
                } else {
                    returnPieceToCenter(PieceType.QUEEN)
                    nextQueenState = QueenState.ON_BOARD
                    nextTurn = shooter.opponent()
                    title = "Queen Uncovered"
                    subtitle = "Red Queen returns to center"
                }
            } else if (pocketedOwn > 0 || (pocketedQueen && !queenRuleEnabled)) {
                nextTurn = shooter
                title = if (pocketedOwn > 1) "Double Pocket! 🔥" else "Nice Shot!"
                subtitle = "Extra turn — keep your streak going"
            } else if (pocketedOpp > 0) {
                nextTurn = shooter.opponent()
                title = "Opponent Coin Potted"
                subtitle = "Turn switches"
            } else {
                nextTurn = shooter.opponent()
                title = if (nextTurn == PlayerSide.PLAYER_1) "Your Turn" else "Turn Switch"
                subtitle = "Slide striker & aim carefully"
            }
        }

        val whiteLeft = working.count { it.type == PieceType.WHITE && !it.isPocketed }
        val blackLeft = working.count { it.type == PieceType.BLACK && !it.isPocketed }

        var winner: PlayerSide? = null
        if (whiteLeft == 0 && nextQueenState != QueenState.PENDING_COVER_P1) {
            winner = PlayerSide.PLAYER_1
        } else if (blackLeft == 0 && nextQueenState != QueenState.PENDING_COVER_P2) {
            winner = PlayerSide.PLAYER_2
        }

        val strikerIdx = working.indexOfFirst { it.type == PieceType.STRIKER }
        val nextStrikerX = findNearestValidStrikerX(working, 0.5f, nextTurn)
        if (strikerIdx >= 0) {
            working[strikerIdx] = working[strikerIdx].copy(
                x = nextStrikerX,
                y = baselineYFor(nextTurn),
                vx = 0f,
                vy = 0f,
                isPocketed = false,
                pocketIndex = -1,
                pocketAnimProgress = 0f,
            )
        }

        return working to ShotTurnResult(
            nextTurn = nextTurn,
            nextQueenState = nextQueenState,
            bannerTitle = title,
            bannerSubtitle = subtitle,
            isFoul = isFoul,
            queenCoveredNow = queenCoveredNow,
            winner = winner,
        )
    }

    fun resolveFreestyleShot(
        pieces: List<CarromPiece>,
        shooter: PlayerSide,
        queenState: QueenState,
        shotPocketedIds: List<Int>,
        strikerPocketed: Boolean,
        currentScoreP1: Int,
        currentScoreP2: Int,
        isPractice: Boolean = false,
        pointTarget: Int = 120,
        whitePoints: Int = 10,
        blackPoints: Int = 10,
        queenPoints: Int = 50,
        foulRuleEnabled: Boolean = true,
        queenRuleEnabled: Boolean = true,
    ): Pair<List<CarromPiece>, ShotTurnResult> {
        val working = pieces.toMutableList()
        val pocketedThisShot = shotPocketedIds.mapNotNull { id -> working.firstOrNull { it.id == id } }
        val whitePotted = pocketedThisShot.count { it.type == PieceType.WHITE }
        val blackPotted = pocketedThisShot.count { it.type == PieceType.BLACK }
        val nonQueenPotted = whitePotted + blackPotted
        val pocketedQueen = pocketedThisShot.any { it.type == PieceType.QUEEN }

        fun returnAnyCoin(preferQueen: Boolean = false): Boolean {
            val idx = if (preferQueen) {
                working.indexOfFirst { it.type == PieceType.QUEEN && it.isPocketed }
            } else {
                working.indexOfFirst { (it.type == PieceType.WHITE || it.type == PieceType.BLACK) && it.isPocketed }
            }
            if (idx < 0) return false
            val (fx, fy) = findNearestFreeCenterSpot(working, ignoreId = working[idx].id)
            working[idx] = working[idx].copy(
                x = fx, y = fy, vx = 0f, vy = 0f,
                isPocketed = false, pocketIndex = -1, pocketAnimProgress = 0f,
            )
            return true
        }

        val wasPendingMine = queenRuleEnabled && ((shooter == PlayerSide.PLAYER_1 && queenState == QueenState.PENDING_COVER_P1) ||
            (shooter == PlayerSide.PLAYER_2 && queenState == QueenState.PENDING_COVER_P2))

        var nextQueenState = queenState
        var queenCoveredNow = false
        var pointsEarned = 0
        var isFoul = false
        var nextTurn = if (isPractice) PlayerSide.PLAYER_1 else shooter.opponent()
        var title = if (isPractice) "Practice Shot" else "Turn Switch"
        var subtitle = "Line up your next strike"

        if (strikerPocketed && foulRuleEnabled) {
            isFoul = true
            pointsEarned = -10
            if (pocketedQueen || wasPendingMine) {
                returnAnyCoin(preferQueen = true)
                nextQueenState = QueenState.ON_BOARD
            }
            returnAnyCoin(preferQueen = false)
            title = "Striker Foul (-10)"
            subtitle = if (isPractice) "Striker reset to baseline" else "1 coin returned • Turn passes"
        } else {
            pointsEarned += (whitePotted * whitePoints) + (blackPotted * blackPoints)
            if (pocketedQueen) {
                if (!queenRuleEnabled) {
                    pointsEarned += queenPoints
                    nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                    queenCoveredNow = true
                    nextTurn = shooter
                    title = "Queen Scored! (+${pointsEarned})"
                    subtitle = "Instant Queen points • Extra turn!"
                } else if (nonQueenPotted > 0) {
                    nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                    queenCoveredNow = true
                    pointsEarned += queenPoints
                    nextTurn = shooter
                    title = "Queen Covered! (+${pointsEarned})"
                    subtitle = "Massive bonus • Extra turn!"
                } else {
                    val anyCoinsLeft = working.any { (it.type == PieceType.WHITE || it.type == PieceType.BLACK) && !it.isPocketed }
                    if (anyCoinsLeft) {
                        nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.PENDING_COVER_P1 else QueenState.PENDING_COVER_P2
                        nextTurn = shooter
                        title = "Queen Pocketed!"
                        subtitle = "Sink ANY coin now for +$queenPoints Bonus!"
                    } else {
                        nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                        queenCoveredNow = true
                        pointsEarned += queenPoints
                    }
                }
            } else if (wasPendingMine) {
                if (nonQueenPotted > 0) {
                    nextQueenState = if (shooter == PlayerSide.PLAYER_1) QueenState.COVERED_P1 else QueenState.COVERED_P2
                    queenCoveredNow = true
                    pointsEarned += queenPoints
                    nextTurn = shooter
                    title = "Queen Covered! (+${pointsEarned})"
                    subtitle = "Superb cover • Extra turn!"
                } else {
                    returnAnyCoin(preferQueen = true)
                    nextQueenState = QueenState.ON_BOARD
                    title = "Queen Uncovered"
                    subtitle = "Red Queen returns to center"
                }
            } else if (nonQueenPotted > 0) {
                nextTurn = shooter
                title = if (nonQueenPotted > 1) "Multi-Pocket! (+${pointsEarned})" else "Scored +${pointsEarned}!"
                subtitle = "Keep your streak rolling"
            }
        }

        val deltaP1 = if (shooter == PlayerSide.PLAYER_1) pointsEarned else 0
        val deltaP2 = if (shooter == PlayerSide.PLAYER_2) pointsEarned else 0
        val newScoreP1 = (currentScoreP1 + deltaP1).coerceAtLeast(0)
        val newScoreP2 = (currentScoreP2 + deltaP2).coerceAtLeast(0)

        var winner: PlayerSide? = null
        if (!isPractice) {
            val coinsRemaining = working.count { (it.type == PieceType.WHITE || it.type == PieceType.BLACK) && !it.isPocketed }
            if (newScoreP1 >= pointTarget && nextQueenState != QueenState.PENDING_COVER_P1) {
                winner = PlayerSide.PLAYER_1
            } else if (newScoreP2 >= pointTarget && nextQueenState != QueenState.PENDING_COVER_P2) {
                winner = PlayerSide.PLAYER_2
            } else if (coinsRemaining == 0) {
                winner = if (newScoreP1 >= newScoreP2) PlayerSide.PLAYER_1 else PlayerSide.PLAYER_2
            }
        }

        val strikerIdx = working.indexOfFirst { it.type == PieceType.STRIKER }
        val nextStrikerX = findNearestValidStrikerX(working, 0.5f, nextTurn)
        if (strikerIdx >= 0) {
            working[strikerIdx] = working[strikerIdx].copy(
                x = nextStrikerX,
                y = baselineYFor(nextTurn),
                vx = 0f,
                vy = 0f,
                isPocketed = false,
                pocketIndex = -1,
                pocketAnimProgress = 0f,
            )
        }

        return working to ShotTurnResult(
            nextTurn = nextTurn,
            nextQueenState = nextQueenState,
            bannerTitle = title,
            bannerSubtitle = subtitle,
            isFoul = isFoul,
            queenCoveredNow = queenCoveredNow,
            winner = winner,
            pointsDeltaP1 = deltaP1,
            pointsDeltaP2 = deltaP2,
        )
    }

    fun launchVelocity(dirX: Float, dirY: Float, powerRatio: Float, strikerSpeedMultiplier: Float): Pair<Float, Float> {
        val len = hypot(dirX, dirY)
        if (len < 1e-4f) return 0f to 0f
        val clampedPower = powerRatio.coerceIn(0.08f, 1f)
        val speed = (MIN_LAUNCH_SPEED + (MAX_LAUNCH_SPEED - MIN_LAUNCH_SPEED) * clampedPower) * strikerSpeedMultiplier
        return (dirX / len) * speed to (dirY / len) * speed
    }

    fun angleBetween(x1: Float, y1: Float, x2: Float, y2: Float): Float =
        atan2(y2 - y1, x2 - x1)
}

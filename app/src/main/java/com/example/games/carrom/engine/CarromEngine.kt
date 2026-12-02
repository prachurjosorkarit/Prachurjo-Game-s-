package com.example.games.carrom.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class CarromPieceType { WHITE, BLACK, QUEEN, STRIKER }

enum class CarromMode(val label: String) {
    VS_AI("Player vs AI"),
    LOCAL_2P("Local 2P"),
    LOCAL_4P("Local 4P (2v2)"),
    PRACTICE("Practice")
}

enum class CarromDifficulty(val label: String, val angleNoiseRad: Float, val powerNoise: Float) {
    BEGINNER("Beginner", 0.085f, 0.14f),
    NORMAL("Normal", 0.036f, 0.07f),
    EXPERT("Expert", 0.012f, 0.025f)
}

enum class CarromSoundEvent {
    STRIKER_SHOT,
    COIN_HIT,
    RAIL_HIT,
    POCKET_COIN,
    POCKET_QUEEN,
    QUEEN_COVERED,
    QUEEN_RETURNED,
    FOUL,
    TURN_SWITCH,
    WIN
}

data class CarromDisc(
    val id: Int,
    val type: CarromPieceType,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val radius: Float = if (type == CarromPieceType.STRIKER) STRIKER_RADIUS else COIN_RADIUS,
    val mass: Float = if (type == CarromPieceType.STRIKER) STRIKER_MASS else COIN_MASS,
    val pocketed: Boolean = false
) {
    val speed: Float get() = hypot(vx, vy)
}

data class CarromShotRecord(
    val playerIndex: Int,
    val strikerX: Float,
    val strikerY: Float,
    val vx: Float,
    val vy: Float,
    val description: String
)

enum class QueenStatus {
    ON_BOARD,
    PENDING_COVER_WHITE,
    PENDING_COVER_BLACK,
    COVERED_WHITE,
    COVERED_BLACK
}

data class CarromGameState(
    val mode: CarromMode = CarromMode.VS_AI,
    val difficulty: CarromDifficulty = CarromDifficulty.NORMAL,
    val discs: List<CarromDisc> = CarromPhysicsEngine.createInitialRack(),
    val currentPlayer: Int = 0, // 0=P1(White,Bottom), 1=P2/AI(Black,Top or Right in 4P), 2=P3(White,Top in 4P), 3=P4(Black,Left in 4P)
    val strikerPosNormalized: Float = 0f, // -1..1 along active baseline
    val isSimulating: Boolean = false,
    val queenStatus: QueenStatus = QueenStatus.ON_BOARD,
    val whiteScore: Int = 0,
    val blackScore: Int = 0,
    val whitePocketedCount: Int = 0,
    val blackPocketedCount: Int = 0,
    val shotCount: Int = 0,
    val turnPocketedTypes: List<CarromPieceType> = emptyList(),
    val statusBanner: String = "Your turn — position striker and drag to shoot",
    val winnerTeam: String? = null, // "WHITE", "BLACK", or null
    val queenJustCovered: Boolean = false,
    val shotHistory: List<CarromShotRecord> = emptyList(),
    val lastSoundEvents: List<CarromSoundEvent> = emptyList()
) {
    val activeTeamColor: CarromPieceType
        get() = if (currentPlayer % 2 == 0) CarromPieceType.WHITE else CarromPieceType.BLACK

    val isAiTurn: Boolean
        get() = mode == CarromMode.VS_AI && currentPlayer == 1 && winnerTeam == null

    val striker: CarromDisc
        get() = discs.first { it.type == CarromPieceType.STRIKER }

    val activeCoins: List<CarromDisc>
        get() = discs.filter { it.type != CarromPieceType.STRIKER && !it.pocketed }
}

const val BOARD_PLAY_LIMIT = 0.875f
const val POCKET_COORD = 0.798f
const val POCKET_RADIUS = 0.072f
const val COIN_RADIUS = 0.043f
const val STRIKER_RADIUS = 0.055f
const val COIN_MASS = 1.0f
const val STRIKER_MASS = 2.45f
const val BASELINE_OFFSET = 0.615f
const val BASELINE_HALF_LEN = 0.50f
const val MAX_SHOT_SPEED = 3.55f

object CarromPhysicsEngine {

    val pockets: List<Pair<Float, Float>> = listOf(
        -POCKET_COORD to -POCKET_COORD,
        POCKET_COORD to -POCKET_COORD,
        -POCKET_COORD to POCKET_COORD,
        POCKET_COORD to POCKET_COORD
    )

    /** Authentic 19-coin hexagonal Carrom rack + striker placed on Player 1 baseline. */
    fun createInitialRack(): List<CarromDisc> {
        val list = mutableListOf<CarromDisc>()
        var nextId = 1
        // Center Queen
        list.add(CarromDisc(id = nextId++, type = CarromPieceType.QUEEN, x = 0f, y = 0f))

        // Inner ring: 6 alternating White/Black coins
        val innerDist = COIN_RADIUS * 2.06f
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0) - PI / 2.0
            val type = if (i % 2 == 0) CarromPieceType.WHITE else CarromPieceType.BLACK
            list.add(
                CarromDisc(
                    id = nextId++,
                    type = type,
                    x = (cos(angle) * innerDist).toFloat(),
                    y = (sin(angle) * innerDist).toFloat()
                )
            )
        }

        // Outer ring: 12 coins forming the traditional White Y-pattern (6 White, 6 Black)
        val outerRingDist = COIN_RADIUS * 4.08f
        val midOuterDist = COIN_RADIUS * 3.55f
        for (i in 0 until 12) {
            val angle = i * (PI / 6.0) - PI / 2.0
            val dist = if (i % 2 == 0) outerRingDist else midOuterDist
            val type = if (i % 2 == 0) CarromPieceType.WHITE else CarromPieceType.BLACK
            list.add(
                CarromDisc(
                    id = nextId++,
                    type = type,
                    x = (cos(angle) * dist).toFloat(),
                    y = (sin(angle) * dist).toFloat()
                )
            )
        }

        // Striker on Bottom baseline (Player 0)
        list.add(
            CarromDisc(
                id = 0,
                type = CarromPieceType.STRIKER,
                x = 0f,
                y = BASELINE_OFFSET
            )
        )
        return list
    }

    /** Compute world (x, y) on the active player's baseline for slider value t in -1..1. */
    fun baselineCoordinates(playerIndex: Int, mode: CarromMode, t: Float): Pair<Float, Float> {
        val clamped = t.coerceIn(-1f, 1f) * BASELINE_HALF_LEN
        return when {
            mode == CarromMode.LOCAL_4P -> when (playerIndex % 4) {
                0 -> clamped to BASELINE_OFFSET       // Bottom (White P1)
                1 -> BASELINE_OFFSET to -clamped      // Right (Black P2)
                2 -> -clamped to -BASELINE_OFFSET     // Top (White P3)
                else -> -BASELINE_OFFSET to clamped   // Left (Black P4)
            }
            else -> when (playerIndex % 2) {
                0 -> clamped to BASELINE_OFFSET       // Bottom (White / P1)
                else -> -clamped to -BASELINE_OFFSET  // Top (Black / P2 / AI)
            }
        }
    }

    /** True if striker at (sx, sy) does not overlap any active coin on the board. */
    fun isStrikerPlacementValid(discs: List<CarromDisc>, sx: Float, sy: Float): Boolean {
        return discs.none { d ->
            !d.pocketed && d.type != CarromPieceType.STRIKER &&
                hypot(d.x - sx, d.y - sy) < (d.radius + STRIKER_RADIUS + 0.004f)
        }
    }

    /** Find the nearest non-overlapping baseline t value for automatic placement after a turn. */
    fun findValidBaselineT(discs: List<CarromDisc>, playerIndex: Int, mode: CarromMode, preferredT: Float = 0f): Float {
        val candidates = listOf(preferredT, 0f, 0.25f, -0.25f, 0.5f, -0.5f, 0.75f, -0.75f, 0.95f, -0.95f)
        for (t in candidates) {
            val (sx, sy) = baselineCoordinates(playerIndex, mode, t)
            if (isStrikerPlacementValid(discs, sx, sy)) return t
        }
        return preferredT.coerceIn(-1f, 1f)
    }

    fun positionStriker(state: CarromGameState, normalizedT: Float): CarromGameState {
        if (state.isSimulating || state.winnerTeam != null) return state
        val clamped = normalizedT.coerceIn(-1f, 1f)
        val (sx, sy) = baselineCoordinates(state.currentPlayer, state.mode, clamped)
        val updated = state.discs.map { d ->
            if (d.type == CarromPieceType.STRIKER) d.copy(x = sx, y = sy, vx = 0f, vy = 0f, pocketed = false) else d
        }
        return state.copy(discs = updated, strikerPosNormalized = clamped)
    }

    /** Launch striker with velocity (vx, vy) after validating striker placement. */
    fun shoot(state: CarromGameState, vx: Float, vy: Float): CarromGameState {
        if (state.isSimulating || state.winnerTeam != null) return state
        val striker = state.striker
        if (!isStrikerPlacementValid(state.discs, striker.x, striker.y)) {
            return state.copy(
                statusBanner = "Move striker clear of overlapping coins before shooting",
                lastSoundEvents = listOf(CarromSoundEvent.FOUL)
            )
        }
        val rawSpeed = hypot(vx, vy)
        if (rawSpeed < 0.08f) return state
        val scale = if (rawSpeed > MAX_SHOT_SPEED) MAX_SHOT_SPEED / rawSpeed else 1f
        val svx = vx * scale
        val svy = vy * scale
        val updated = state.discs.map { d ->
            if (d.type == CarromPieceType.STRIKER) d.copy(vx = svx, vy = svy, pocketed = false) else d
        }
        val shotRec = CarromShotRecord(
            playerIndex = state.currentPlayer,
            strikerX = striker.x,
            strikerY = striker.y,
            vx = svx,
            vy = svy,
            description = "Shot #${state.shotCount + 1} (${if (state.activeTeamColor == CarromPieceType.WHITE) "White" else "Black"})"
        )
        return state.copy(
            discs = updated,
            isSimulating = true,
            shotCount = state.shotCount + 1,
            turnPocketedTypes = emptyList(),
            queenJustCovered = false,
            shotHistory = state.shotHistory + shotRec,
            lastSoundEvents = listOf(CarromSoundEvent.STRIKER_SHOT)
        )
    }

    /**
     * Advance physics by dt seconds using 8 substeps to prevent tunneling and preserve momentum.
     * Automatically resolves turn rules when all pieces settle to rest.
     */
    fun stepSimulation(state: CarromGameState, dt: Float = 1f / 60f): CarromGameState {
        if (!state.isSimulating) return state

        val subSteps = 8
        val subDt = dt.coerceIn(0.004f, 0.035f) / subSteps
        val mutable = state.discs.toMutableList()
        val events = mutableListOf<CarromSoundEvent>()
        val newlyPocketed = state.turnPocketedTypes.toMutableList()

        val restitutionDisc = 0.90f
        val restitutionRail = 0.78f
        val dryFrictionDecel = 1.05f
        val viscousDrag = 0.55f

        repeat(subSteps) {
            // 1. Integrate positions & apply realistic board powder friction
            for (i in mutable.indices) {
                val d = mutable[i]
                if (d.pocketed) continue
                val spd = hypot(d.vx, d.vy)
                if (spd > 0.0001f) {
                    var nx = d.x + d.vx * subDt
                    var ny = d.y + d.vy * subDt
                    val decel = (dryFrictionDecel + viscousDrag * spd) * subDt
                    val newSpd = (spd - decel).coerceAtLeast(0f)
                    val ratio = newSpd / spd
                    var nvx = d.vx * ratio
                    var nvy = d.vy * ratio

                    // 2. Pocket detection
                    var inPocket = false
                    for ((px, py) in pockets) {
                        val distToPocket = hypot(nx - px, ny - py)
                        // Subtle pocket rim pull when edge enters lip
                        if (distToPocket < POCKET_RADIUS * 1.15f && distToPocket > 0.001f) {
                            val pull = 0.65f * subDt
                            nvx += ((px - nx) / distToPocket) * pull
                            nvy += ((py - ny) / distToPocket) * pull
                        }
                        if (distToPocket < POCKET_RADIUS - d.radius * 0.16f) {
                            inPocket = true
                            break
                        }
                    }

                    if (inPocket) {
                        mutable[i] = d.copy(x = nx, y = ny, vx = 0f, vy = 0f, pocketed = true)
                        newlyPocketed.add(d.type)
                        events.add(
                            when (d.type) {
                                CarromPieceType.QUEEN -> CarromSoundEvent.POCKET_QUEEN
                                CarromPieceType.STRIKER -> CarromSoundEvent.FOUL
                                else -> CarromSoundEvent.POCKET_COIN
                            }
                        )
                        continue
                    }

                    // 3. Board frame cushion collision (strict boundary clamping)
                    val maxCoord = BOARD_PLAY_LIMIT - d.radius
                    var hitRail = false
                    if (nx < -maxCoord) {
                        nx = -maxCoord
                        nvx = abs(nvx) * restitutionRail
                        hitRail = true
                    } else if (nx > maxCoord) {
                        nx = maxCoord
                        nvx = -abs(nvx) * restitutionRail
                        hitRail = true
                    }
                    if (ny < -maxCoord) {
                        ny = -maxCoord
                        nvy = abs(nvy) * restitutionRail
                        hitRail = true
                    } else if (ny > maxCoord) {
                        ny = maxCoord
                        nvy = -abs(nvy) * restitutionRail
                        hitRail = true
                    }
                    if (hitRail && spd > 0.25f) {
                        events.add(CarromSoundEvent.RAIL_HIT)
                    }

                    mutable[i] = d.copy(x = nx, y = ny, vx = nvx, vy = nvy)
                }
            }

            // 4. Pairwise elastic circle-circle collision resolution
            for (i in 0 until mutable.size) {
                val a = mutable[i]
                if (a.pocketed) continue
                for (j in i + 1 until mutable.size) {
                    val b = mutable[j]
                    if (b.pocketed) continue
                    val dx = b.x - a.x
                    val dy = b.y - a.y
                    val minDist = a.radius + b.radius
                    val distSq = dx * dx + dy * dy
                    if (distSq < minDist * minDist) {
                        val dist = sqrt(distSq).coerceAtLeast(0.0001f)
                        val nx = dx / dist
                        val ny = dy / dist
                        val overlap = minDist - dist

                        val invMassA = 1f / a.mass
                        val invMassB = 1f / b.mass
                        val invMassSum = invMassA + invMassB

                        // Positional correction prevents sticking / overlap
                        val corr = overlap / invMassSum
                        val ax = (a.x - nx * corr * invMassA).coerceIn(-(BOARD_PLAY_LIMIT - a.radius), BOARD_PLAY_LIMIT - a.radius)
                        val ay = (a.y - ny * corr * invMassA).coerceIn(-(BOARD_PLAY_LIMIT - a.radius), BOARD_PLAY_LIMIT - a.radius)
                        val bx = (b.x + nx * corr * invMassB).coerceIn(-(BOARD_PLAY_LIMIT - b.radius), BOARD_PLAY_LIMIT - b.radius)
                        val by = (b.y + ny * corr * invMassB).coerceIn(-(BOARD_PLAY_LIMIT - b.radius), BOARD_PLAY_LIMIT - b.radius)

                        val rvx = b.vx - a.vx
                        val rvy = b.vy - a.vy
                        val velAlongNormal = rvx * nx + rvy * ny

                        if (velAlongNormal < 0f) {
                            val jImpulse = -(1f + restitutionDisc) * velAlongNormal / invMassSum
                            val impX = jImpulse * nx
                            val impY = jImpulse * ny
                            mutable[i] = a.copy(
                                x = ax, y = ay,
                                vx = a.vx - impX * invMassA,
                                vy = a.vy - impY * invMassA
                            )
                            mutable[j] = b.copy(
                                x = bx, y = by,
                                vx = b.vx + impX * invMassB,
                                vy = b.vy + impY * invMassB
                            )
                            if (abs(velAlongNormal) > 0.16f) {
                                events.add(CarromSoundEvent.COIN_HIT)
                            }
                        } else {
                            mutable[i] = a.copy(x = ax, y = ay)
                            mutable[j] = b.copy(x = bx, y = by)
                        }
                    }
                }
            }
        }

        // Check if all active discs have settled
        val anyMoving = mutable.any { !it.pocketed && it.speed > 0.018f }
        if (anyMoving) {
            return state.copy(
                discs = mutable,
                turnPocketedTypes = newlyPocketed,
                lastSoundEvents = events.distinct()
            )
        }

        // Stop negligible residual velocities & evaluate turn rules
        val resting = mutable.map { if (!it.pocketed) it.copy(vx = 0f, vy = 0f) else it }
        return resolveTurnRules(
            state.copy(
                discs = resting,
                isSimulating = false,
                turnPocketedTypes = newlyPocketed
            ),
            events
        )
    }

    /**
     * Evaluate official Carrom turn rules:
     * - Striker pocket = Foul (return 1 own coin to center if pocketed, lose turn)
     * - Queen pocket = Must be covered with own coin on same shot or next shot; else Queen returns to center
     * - Pocketing own coin grants extra turn
     * - Clearing all 9 White or all 9 Black coins ends the board and calculates points
     */
    fun resolveTurnRules(state: CarromGameState, priorEvents: List<CarromSoundEvent> = emptyList()): CarromGameState {
        val discs = state.discs.toMutableList()
        val events = priorEvents.toMutableList()
        val pocketed = state.turnPocketedTypes
        val activeColor = state.activeTeamColor

        val foulStriker = pocketed.contains(CarromPieceType.STRIKER)
        val pocketedOwn = pocketed.count { it == activeColor }
        val pocketedQueen = pocketed.contains(CarromPieceType.QUEEN)
        var queenStatus = state.queenStatus
        var queenCoveredNow = false
        var keepTurn = false
        var banner = ""

        // Practice mode keeps Player 0 active cleanly
        if (state.mode == CarromMode.PRACTICE) {
            if (foulStriker) {
                banner = "Striker pocketed — reset on baseline to continue practice"
            } else if (pocketedQueen) {
                queenStatus = QueenStatus.COVERED_WHITE
                banner = "Red Queen pocketed! Great precision."
            } else if (pocketed.isNotEmpty()) {
                banner = "Nice shot! Pocketed ${pocketed.size} coin(s)."
            } else {
                banner = "Practice mode — align striker and try another angle"
            }
            val nextT = findValidBaselineT(discs, 0, state.mode, state.strikerPosNormalized)
            val (sx, sy) = baselineCoordinates(0, state.mode, nextT)
            val placed = discs.map { d ->
                if (d.type == CarromPieceType.STRIKER) d.copy(x = sx, y = sy, vx = 0f, vy = 0f, pocketed = false) else d
            }
            val whiteLeft = placed.count { it.type == CarromPieceType.WHITE && !it.pocketed }
            val blackLeft = placed.count { it.type == CarromPieceType.BLACK && !it.pocketed }
            return state.copy(
                discs = placed,
                strikerPosNormalized = nextT,
                queenStatus = queenStatus,
                whitePocketedCount = 9 - whiteLeft,
                blackPocketedCount = 9 - blackLeft,
                whiteScore = (9 - whiteLeft) + (9 - blackLeft) + if (queenStatus == QueenStatus.COVERED_WHITE) 3 else 0,
                statusBanner = banner,
                winnerTeam = if (whiteLeft == 0 && blackLeft == 0) "WHITE" else null,
                lastSoundEvents = events.distinct()
            )
        }

        // Standard 2P / 4P / vs AI rules
        if (foulStriker) {
            events.add(CarromSoundEvent.FOUL)
            // Return Queen if it was pocketed on foul or pending cover
            if (pocketedQueen ||
                (queenStatus == QueenStatus.PENDING_COVER_WHITE && activeColor == CarromPieceType.WHITE) ||
                (queenStatus == QueenStatus.PENDING_COVER_BLACK && activeColor == CarromPieceType.BLACK)
            ) {
                returnDiscToCenter(discs, CarromPieceType.QUEEN)
                queenStatus = QueenStatus.ON_BOARD
                events.add(CarromSoundEvent.QUEEN_RETURNED)
            }
            // Penalty: return 1 pocketed own coin to center
            val returned = returnDiscToCenter(discs, activeColor)
            banner = if (returned) {
                "Foul! Striker pocketed — 1 ${activeColor.name.lowercase()} coin returned to center."
            } else {
                "Foul! Striker pocketed — turn passes."
            }
            keepTurn = false
        } else {
            // Handle Queen state transitions
            val wasPendingForShooter =
                (queenStatus == QueenStatus.PENDING_COVER_WHITE && activeColor == CarromPieceType.WHITE) ||
                (queenStatus == QueenStatus.PENDING_COVER_BLACK && activeColor == CarromPieceType.BLACK)

            if (wasPendingForShooter) {
                if (pocketedOwn > 0) {
                    queenStatus = if (activeColor == CarromPieceType.WHITE) QueenStatus.COVERED_WHITE else QueenStatus.COVERED_BLACK
                    queenCoveredNow = true
                    events.add(CarromSoundEvent.QUEEN_COVERED)
                    banner = "Queen covered! +3 bonus points secured."
                    keepTurn = true
                } else {
                    returnDiscToCenter(discs, CarromPieceType.QUEEN)
                    queenStatus = QueenStatus.ON_BOARD
                    events.add(CarromSoundEvent.QUEEN_RETURNED)
                    banner = "Queen uncovered — returned to center."
                    keepTurn = false
                }
            } else if (pocketedQueen) {
                if (pocketedOwn > 0) {
                    queenStatus = if (activeColor == CarromPieceType.WHITE) QueenStatus.COVERED_WHITE else QueenStatus.COVERED_BLACK
                    queenCoveredNow = true
                    events.add(CarromSoundEvent.QUEEN_COVERED)
                    banner = "Queen pocketed and covered in one shot! +3 bonus."
                    keepTurn = true
                } else {
                    queenStatus = if (activeColor == CarromPieceType.WHITE) QueenStatus.PENDING_COVER_WHITE else QueenStatus.PENDING_COVER_BLACK
                    banner = "Queen pocketed! Sink your own coin next shot to cover it."
                    keepTurn = true
                }
            } else if (pocketedOwn > 0) {
                banner = "${if (activeColor == CarromPieceType.WHITE) "White" else "Black"} pocketed $pocketedOwn coin(s) — shoot again!"
                keepTurn = true
            } else {
                banner = "Turn switches."
                keepTurn = false
            }
        }

        val playerCount = if (state.mode == CarromMode.LOCAL_4P) 4 else 2
        val nextPlayer = if (keepTurn) state.currentPlayer else (state.currentPlayer + 1) % playerCount
        if (!keepTurn) events.add(CarromSoundEvent.TURN_SWITCH)

        val whiteRemaining = discs.count { it.type == CarromPieceType.WHITE && !it.pocketed }
        val blackRemaining = discs.count { it.type == CarromPieceType.BLACK && !it.pocketed }
        val queenOnBoard = discs.any { it.type == CarromPieceType.QUEEN && !it.pocketed }

        // Check board completion
        var winner: String? = null
        var whiteScore = (9 - whiteRemaining) + if (queenStatus == QueenStatus.COVERED_WHITE) 3 else 0
        var blackScore = (9 - blackRemaining) + if (queenStatus == QueenStatus.COVERED_BLACK) 3 else 0

        if (whiteRemaining == 0 && !queenOnBoard && queenStatus != QueenStatus.PENDING_COVER_WHITE) {
            winner = "WHITE"
            whiteScore = blackRemaining + if (queenStatus == QueenStatus.COVERED_WHITE) 3 else 0
            events.add(CarromSoundEvent.WIN)
            banner = "White team wins the board ($whiteScore pts)!"
        } else if (blackRemaining == 0 && !queenOnBoard && queenStatus != QueenStatus.PENDING_COVER_BLACK) {
            winner = "BLACK"
            blackScore = whiteRemaining + if (queenStatus == QueenStatus.COVERED_BLACK) 3 else 0
            events.add(CarromSoundEvent.WIN)
            banner = "Black team wins the board ($blackScore pts)!"
        }

        val nextT = findValidBaselineT(discs, nextPlayer, state.mode, 0f)
        val (sx, sy) = baselineCoordinates(nextPlayer, state.mode, nextT)
        val finalDiscs = discs.map { d ->
            if (d.type == CarromPieceType.STRIKER) d.copy(x = sx, y = sy, vx = 0f, vy = 0f, pocketed = false) else d
        }

        val turnLabel = when {
            winner != null -> banner
            banner.contains("Foul") || banner.contains("Queen") -> banner
            state.mode == CarromMode.VS_AI && nextPlayer == 1 -> "AI (Black) is planning a shot…"
            state.mode == CarromMode.LOCAL_4P -> "Player ${nextPlayer + 1} (${if (nextPlayer % 2 == 0) "White" else "Black"}) to shoot"
            nextPlayer == 0 -> "Player 1 (White) to shoot"
            else -> "Player 2 (Black) to shoot"
        }

        return state.copy(
            discs = finalDiscs,
            currentPlayer = nextPlayer,
            strikerPosNormalized = nextT,
            queenStatus = queenStatus,
            whiteScore = whiteScore,
            blackScore = blackScore,
            whitePocketedCount = 9 - whiteRemaining,
            blackPocketedCount = 9 - blackRemaining,
            statusBanner = turnLabel,
            winnerTeam = winner,
            queenJustCovered = queenCoveredNow,
            lastSoundEvents = events.distinct()
        )
    }

    private fun returnDiscToCenter(discs: MutableList<CarromDisc>, type: CarromPieceType): Boolean {
        val idx = discs.indexOfFirst { it.type == type && it.pocketed }
        if (idx < 0) return false
        val spot = findFreeCenterSpot(discs)
        discs[idx] = discs[idx].copy(x = spot.first, y = spot.second, vx = 0f, vy = 0f, pocketed = false)
        return true
    }

    private fun findFreeCenterSpot(discs: List<CarromDisc>): Pair<Float, Float> {
        val active = discs.filter { !it.pocketed && it.type != CarromPieceType.STRIKER }
        fun clear(cx: Float, cy: Float): Boolean =
            active.none { hypot(it.x - cx, it.y - cy) < COIN_RADIUS * 2.08f }

        if (clear(0f, 0f)) return 0f to 0f
        for (ring in 1..6) {
            val r = ring * COIN_RADIUS * 2.15f
            for (k in 0 until 12) {
                val a = k * (PI / 6.0)
                val cx = (cos(a) * r).toFloat()
                val cy = (sin(a) * r).toFloat()
                if (clear(cx, cy)) return cx to cy
            }
        }
        return 0f to 0f
    }

    /** Compute short dotted aiming preview trajectory including first target/rail bounce. */
    fun computeAimGuide(state: CarromGameState, aimVx: Float, aimVy: Float): List<Pair<Float, Float>> {
        val speed = hypot(aimVx, aimVy)
        if (speed < 0.05f) return emptyList()
        val s = state.striker
        val dirX = aimVx / speed
        val dirY = aimVy / speed
        val points = mutableListOf(s.x to s.y)

        // Ray-march up to distance 1.1 to find first coin or rail collision
        var bestT = 1.05f
        var hitCoin: CarromDisc? = null
        val active = state.activeCoins
        for (c in active) {
            val ocx = s.x - c.x
            val ocy = s.y - c.y
            val rSum = s.radius + c.radius
            val b = 2f * (ocx * dirX + ocy * dirY)
            val cVal = ocx * ocx + ocy * ocy - rSum * rSum
            val disc = b * b - 4f * cVal
            if (disc >= 0f) {
                val t = (-b - sqrt(disc)) * 0.5f
                if (t > 0.01f && t < bestT) {
                    bestT = t
                    hitCoin = c
                }
            }
        }

        // Check rail limits
        val lim = BOARD_PLAY_LIMIT - s.radius
        if (abs(dirX) > 1e-4f) {
            val tx = ((if (dirX > 0f) lim else -lim) - s.x) / dirX
            if (tx > 0.01f && tx < bestT) {
                bestT = tx
                hitCoin = null
            }
        }
        if (abs(dirY) > 1e-4f) {
            val ty = ((if (dirY > 0f) lim else -lim) - s.y) / dirY
            if (ty > 0.01f && ty < bestT) {
                bestT = ty
                hitCoin = null
            }
        }

        val hx = s.x + dirX * bestT
        val hy = s.y + dirY * bestT
        points.add(hx to hy)

        // If hitting a coin, show short predicted coin travel line!
        if (hitCoin != null) {
            val nx = hitCoin.x - hx
            val ny = hitCoin.y - hy
            val nLen = hypot(nx, ny).coerceAtLeast(0.001f)
            points.add((hitCoin.x + (nx / nLen) * 0.28f) to (hitCoin.y + (ny / nLen) * 0.28f))
        }
        return points
    }
}

/**
 * Real shot-evaluating Carrom AI:
 * Computes ghost-ball cut angles across all 4 corner pockets and candidate baseline spots,
 * checks obstructions, prefers covering pending Queen or clear direct pots, and fires actual physics shots.
 */
object CarromAi {

    data class PlannedShot(
        val baselineT: Float,
        val vx: Float,
        val vy: Float
    )

    fun planBestShot(state: CarromGameState, rng: Random = Random.Default): PlannedShot {
        val aiColor = state.activeTeamColor
        val activeCoins = state.activeCoins
        val ownCoins = activeCoins.filter { it.type == aiColor }
        val queen = activeCoins.firstOrNull { it.type == CarromPieceType.QUEEN }

        val targets = buildList {
            if (state.queenStatus == QueenStatus.PENDING_COVER_BLACK && aiColor == CarromPieceType.BLACK) {
                addAll(ownCoins)
            } else {
                addAll(ownCoins)
                if (queen != null && ownCoins.size <= 7) add(queen)
            }
            if (isEmpty()) addAll(activeCoins)
        }

        var bestScore = Float.NEGATIVE_INFINITY
        var bestT = 0f
        var bestAngle = (PI / 2.0).toFloat()
        var bestSpeed = 2.1f

        val baselineSamples = List(13) { i -> -0.92f + i * (1.84f / 12f) }

        for (t in baselineSamples) {
            val (sx, sy) = CarromPhysicsEngine.baselineCoordinates(state.currentPlayer, state.mode, t)
            if (!CarromPhysicsEngine.isStrikerPlacementValid(state.discs, sx, sy)) continue

            for (coin in targets) {
                for ((px, py) in CarromPhysicsEngine.pockets) {
                    val toPocketX = px - coin.x
                    val toPocketY = py - coin.y
                    val distCoinPocket = hypot(toPocketX, toPocketY).coerceAtLeast(0.001f)
                    val pDirX = toPocketX / distCoinPocket
                    val pDirY = toPocketY / distCoinPocket

                    // Ghost-ball impact center for striker
                    val impactDist = STRIKER_RADIUS + COIN_RADIUS
                    val gx = coin.x - pDirX * impactDist
                    val gy = coin.y - pDirY * impactDist

                    val toGhostX = gx - sx
                    val toGhostY = gy - sy
                    val distStrikerGhost = hypot(toGhostX, toGhostY).coerceAtLeast(0.001f)
                    val sDirX = toGhostX / distStrikerGhost
                    val sDirY = toGhostY / distStrikerGhost

                    val cutCos = sDirX * pDirX + sDirY * pDirY
                    if (cutCos < 0.28f) continue // Too steep for direct cut

                    // Check line-of-sight obstructions
                    val blockedStriker = isPathBlocked(sx, sy, gx, gy, STRIKER_RADIUS + COIN_RADIUS * 0.92f, activeCoins, coin.id)
                    val blockedCoin = isPathBlocked(coin.x, coin.y, px, py, COIN_RADIUS * 1.95f, activeCoins, coin.id)

                    var score = cutCos * 120f - distCoinPocket * 35f - distStrikerGhost * 22f
                    if (coin.type == CarromPieceType.QUEEN) score += 26f
                    if (blockedStriker) score -= 95f
                    if (blockedCoin) score -= 80f

                    if (score > bestScore) {
                        bestScore = score
                        bestT = t
                        bestAngle = atan2(sDirY, sDirX)
                        // Calibrated speed: harder for longer distance & sharper cut
                        val needed = (1.15f + distStrikerGhost * 0.85f + distCoinPocket * 0.95f) / cutCos.coerceAtLeast(0.45f)
                        bestSpeed = needed.coerceIn(1.25f, MAX_SHOT_SPEED * 0.92f)
                    }
                }
            }
        }

        // Fallback: hit closest target coin crisply to open cluster
        if (bestScore < -40f && targets.isNotEmpty()) {
            val validT = CarromPhysicsEngine.findValidBaselineT(state.discs, state.currentPlayer, state.mode, 0f)
            val (sx, sy) = CarromPhysicsEngine.baselineCoordinates(state.currentPlayer, state.mode, validT)
            val target = targets.minByOrNull { hypot(it.x - sx, it.y - sy) } ?: targets.first()
            bestT = validT
            bestAngle = atan2(target.y - sy, target.x - sx)
            bestSpeed = 2.45f
        }

        val angleError = (rng.nextFloat() * 2f - 1f) * state.difficulty.angleNoiseRad
        val powerScale = 1f + (rng.nextFloat() * 2f - 1f) * state.difficulty.powerNoise
        val finalAngle = bestAngle + angleError
        val finalSpeed = (bestSpeed * powerScale).coerceIn(0.95f, MAX_SHOT_SPEED)

        return PlannedShot(
            baselineT = bestT,
            vx = cos(finalAngle) * finalSpeed,
            vy = sin(finalAngle) * finalSpeed
        )
    }

    private fun isPathBlocked(
        x1: Float, y1: Float, x2: Float, y2: Float,
        clearance: Float,
        coins: List<CarromDisc>,
        ignoreId: Int
    ): Boolean {
        val dx = x2 - x1
        val dy = y2 - y1
        val lenSq = dx * dx + dy * dy
        if (lenSq < 1e-5f) return false
        for (c in coins) {
            if (c.id == ignoreId || c.pocketed) continue
            val t = (((c.x - x1) * dx + (c.y - y1) * dy) / lenSq).coerceIn(0f, 1f)
            if (t <= 0.04f || t >= 0.96f) continue
            val projX = x1 + t * dx
            val projY = y1 + t * dy
            if (hypot(c.x - projX, c.y - projY) < clearance) return true
        }
        return false
    }
}

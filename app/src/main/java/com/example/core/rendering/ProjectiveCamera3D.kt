package com.example.core.rendering

import androidx.compose.ui.geometry.Offset
import kotlin.math.cos
import kotlin.math.sin

enum class CameraViewMode(val label: String) {
    ANGLED_3D("3D Angled"),
    TOP_2D("Top 2D"),
    FREE_3D("Free 3D")
}

data class Camera3DState(
    val mode: CameraViewMode = CameraViewMode.ANGLED_3D,
    val pitchDegrees: Float = 28f, // 0 = pure top-down, 28 = realistic angled perspective
    val yawDegrees: Float = 0f,    // -35..35 rotation around Z
    val zoom: Float = 1.0f         // 0.78..1.45
) {
    val effectivePitch: Float
        get() = when (mode) {
            CameraViewMode.TOP_2D -> 0f
            CameraViewMode.ANGLED_3D -> 26f
            CameraViewMode.FREE_3D -> pitchDegrees.coerceIn(0f, 44f)
        }

    val effectiveYaw: Float
        get() = when (mode) {
            CameraViewMode.TOP_2D -> 0f
            CameraViewMode.ANGLED_3D -> 0f
            CameraViewMode.FREE_3D -> yawDegrees.coerceIn(-45f, 45f)
        }
}

/**
 * Deterministic 3D perspective camera projection with exact inverse ray-plane intersection.
 * Maps normalized board space (x in -1..1, y in -1..1, z >= 0 upward) to Canvas screen pixels,
 * and maps any screen touch pixel back to exact (x, y) on the z=0 playing plane!
 */
class ProjectiveCamera3D(
    val canvasWidth: Float,
    val canvasHeight: Float,
    val cameraState: Camera3DState,
    val boardFillRatio: Float = 0.84f
) {
    private val cx = canvasWidth * 0.5f
    private val cy = canvasHeight * 0.5f
    private val pitchRad = Math.toRadians(cameraState.effectivePitch.toDouble())
    private val yawRad = Math.toRadians(cameraState.effectiveYaw.toDouble())
    private val cosP = cos(pitchRad)
    private val sinP = sin(pitchRad)
    private val cosY = cos(yawRad)
    private val sinY = sin(yawRad)

    // Camera distance in board-half-widths; produces realistic perspective foreshortening
    private val cameraDist = 4.6
    private val focalScale = (minOf(canvasWidth, canvasHeight) * 0.5f * boardFillRatio) *
        cameraState.zoom * (cameraDist / (1.0 + 0.14 * sinP))

    /** Project board coordinates (bx, by in -1..1, bz = height above surface) to screen Offset. */
    fun project(bx: Float, by: Float, bz: Float = 0f): Offset {
        // Rotate around board Z axis (yaw)
        val rx = bx * cosY - by * sinY
        val ry = bx * sinY + by * cosY
        val rz = bz.toDouble()

        // Tilt board toward camera (pitch around X axis)
        // Positive by = bottom of board (closer to viewer when tilted)
        val camY = ry * cosP - rz * sinP
        val camZ = cameraDist - (ry * sinP + rz * cosP)
        val safeZ = camZ.coerceAtLeast(0.8)

        val sx = cx + (rx * focalScale / safeZ).toFloat()
        val sy = cy + (camY * focalScale / safeZ).toFloat()
        return Offset(sx, sy)
    }

    /** Perspective scale factor at a given board point (for sizing coins/beads/shadows accurately). */
    fun scaleAt(bx: Float, by: Float, bz: Float = 0f): Float {
        val ry = bx * sinY + by * cosY
        val rz = bz.toDouble()
        val camZ = (cameraDist - (ry * sinP + rz * cosP)).coerceAtLeast(0.8)
        return (focalScale / camZ).toFloat()
    }

    /**
     * Exact analytical inverse projection from screen touch (sx, sy) back to board plane (z = 0).
     * Guarantees pixel-accurate aiming and piece selection at EVERY camera tilt, yaw, and zoom!
     */
    fun unprojectToBoard(screen: Offset): Offset {
        val nx = (screen.x - cx) / focalScale
        val ny = (screen.y - cy) / focalScale

        // Solve:
        // camY / camZ = ny  with rz = 0 => (ry * cosP) / (cameraDist - ry * sinP) = ny
        // => ry * (cosP + ny * sinP) = ny * cameraDist
        val denom = (cosP + ny * sinP).let { if (kotlin.math.abs(it) < 1e-4) 1e-4 else it }
        val ry = (ny * cameraDist) / denom
        val camZ = (cameraDist - ry * sinP).coerceAtLeast(0.8)
        val rx = nx * camZ

        // Inverse yaw rotation
        val bx = rx * cosY + ry * sinY
        val by = -rx * sinY + ry * cosY
        return Offset(bx.toFloat(), by.toFloat())
    }
}

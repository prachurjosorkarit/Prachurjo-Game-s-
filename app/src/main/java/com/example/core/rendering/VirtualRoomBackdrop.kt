package com.example.core.rendering

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.datastore.BackgroundMode
import com.example.core.datastore.BoardMaterialPreset
import com.example.core.datastore.LightingPreset
import com.example.core.datastore.StudioPreferences
import com.example.core.datastore.VirtualRoomPreset

/**
 * Renders the optional Virtual Gaming Room backdrop or custom Studio background
 * behind 3D tabletop game boards, adapting to Battery Saver and Graphics Quality.
 */
@Composable
fun VirtualRoomBackdrop(
    prefs: StudioPreferences,
    modifier: Modifier = Modifier
) {
    val lighting = LightingPreset.entries.firstOrNull { it.id == prefs.lightingPresetId }
        ?: LightingPreset.WARM_PARLOR
    val room = VirtualRoomPreset.entries.firstOrNull { it.id == prefs.virtualRoomId }
        ?: VirtualRoomPreset.CLASSIC_WOOD
    val blurModifier = if (prefs.backgroundBlur && !prefs.batterySaver) Modifier.blur(12.dp) else Modifier

    Box(modifier = modifier.fillMaxSize()) {
        // Priority 1: User-selected Studio Background override (Photo Picker / Solid / Gradient)
        when (prefs.backgroundModeId) {
            BackgroundMode.GALLERY_PHOTO.id if prefs.backgroundGalleryUri.isNotBlank() -> {
                AsyncImage(
                    model = Uri.parse(prefs.backgroundGalleryUri),
                    contentDescription = "Custom gallery room backdrop",
                    contentScale = if (prefs.backgroundFitMode == "Fit") ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurModifier)
                )
            }
            BackgroundMode.SOLID_COLOR.id -> {
                Box(modifier = Modifier.fillMaxSize().background(Color(prefs.backgroundSolidHex)))
            }
            BackgroundMode.GRADIENT.id -> {
                val colors = gradientColorsForId(prefs.backgroundGradientId)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(colors))
                )
            }
            else -> {
                if (prefs.virtualRoomEnabled && !prefs.batterySaver) {
                    when (room) {
                        VirtualRoomPreset.CLASSIC_WOOD -> {
                            Image(
                                painter = painterResource(id = R.drawable.img_room_classic),
                                contentDescription = "Classic wooden gaming room table",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().then(blurModifier)
                            )
                        }
                        VirtualRoomPreset.MODERN_GAMING -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF070B14))
                                        )
                                    )
                            )
                        }
                        VirtualRoomPreset.LUXURY_HALL -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color(0xFF3E2216), Color(0xFF24120C), Color(0xFF140906))
                                        )
                                    )
                            )
                        }
                        VirtualRoomPreset.NATURE_RETREAT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFFE7F2E8), Color(0xFFD5E6D6), Color(0xFFC2D9C5))
                                        )
                                    )
                            )
                        }
                        VirtualRoomPreset.MINIMAL_WHITE -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFFF9FAFD), Color(0xFFEDF1F8))
                                        )
                                    )
                            )
                        }
                    }
                } else {
                    // Clean lightweight surface when Virtual Room is disabled or Battery Saver is ON
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                }
            }
        }

        // Subtle overhead tabletop lamp glow according to LightingPreset
        if (!prefs.batterySaver) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(lighting.warmthTint).copy(alpha = lighting.highlightAlpha * 0.45f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.24f)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.36f),
                        radius = size.maxDimension * 0.8f
                    )
                )
            }
        }
    }
}

fun gradientColorsForId(id: String): List<Color> = when (id) {
    "royal_dusk" -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
    "warm_walnut" -> listOf(Color(0xFF6B4226), Color(0xFF2C1810))
    "emerald_mist" -> listOf(Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFFECFDF5))
    "sunset_amber" -> listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA), Color(0xFFFFF7ED))
    else -> listOf(Color(0xFFF8FAFC), Color(0xFFE0ECFF), Color(0xFFF1F5F9))
}

fun resolveBoardMaterial(id: String): BoardMaterialPreset =
    BoardMaterialPreset.entries.firstOrNull { it.id == id } ?: BoardMaterialPreset.CLASSIC_BIRCH

@Composable
fun CameraControlStrip(
    cameraState: Camera3DState,
    onChange: (Camera3DState) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        tonalElevation = 2.dp
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CameraViewMode.entries.forEach { mode ->
                        val selected = cameraState.mode == mode
                        val icon = when (mode) {
                            CameraViewMode.ANGLED_3D -> Icons.Rounded.ViewInAr
                            CameraViewMode.TOP_2D -> Icons.Rounded.CenterFocusStrong
                            CameraViewMode.FREE_3D -> Icons.Rounded.RotateRight
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    onChange(cameraState.copy(mode = mode))
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("camera_mode_${mode.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                modifier = Modifier.size(14.dp),
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onChange(cameraState.copy(zoom = (cameraState.zoom - 0.1f).coerceAtLeast(0.78f))) },
                        modifier = Modifier.size(34.dp).testTag("camera_zoom_out")
                    ) {
                        Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { onChange(cameraState.copy(zoom = (cameraState.zoom + 0.1f).coerceAtMost(1.38f))) },
                        modifier = Modifier.size(34.dp).testTag("camera_zoom_in")
                    ) {
                        Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            onChange(Camera3DState(mode = CameraViewMode.ANGLED_3D, pitchDegrees = 26f, yawDegrees = 0f, zoom = 1.0f))
                        },
                        modifier = Modifier.size(34.dp).testTag("camera_reset")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset camera", modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (cameraState.mode == CameraViewMode.FREE_3D) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Tilt", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = cameraState.pitchDegrees,
                        onValueChange = { onChange(cameraState.copy(pitchDegrees = it)) },
                        valueRange = 0f..42f,
                        modifier = Modifier.weight(1f).height(26.dp)
                    )
                    Text("Angle", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = cameraState.yawDegrees,
                        onValueChange = { onChange(cameraState.copy(yawDegrees = it)) },
                        valueRange = -40f..40f,
                        modifier = Modifier.weight(1f).height(26.dp)
                    )
                }
            }
        }
    }
}

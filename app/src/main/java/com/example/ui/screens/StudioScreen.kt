package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.SoundEngine
import com.example.core.audio.SoundGroup
import com.example.core.database.CustomPresetEntity
import com.example.core.datastore.BackgroundMode
import com.example.core.datastore.BoardMaterialPreset
import com.example.core.datastore.GraphicsQuality
import com.example.core.datastore.LightingPreset
import com.example.core.datastore.SoundPackPreset
import com.example.core.datastore.StudioPreferences
import com.example.core.datastore.VirtualRoomPreset
import com.example.core.rendering.resolveBoardMaterial
import com.example.ui.PrachurjoAppState
import com.example.ui.PrachurjoViewModel
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.ThemeCatalog
import com.example.ui.theme.ThemeCategory

enum class StudioSection(val label: String) {
    THEME("1. Theme"),
    BOARD("2. Board"),
    BACKGROUND("3. Background"),
    PLAYER("4. Player"),
    AVATAR("5. Avatar"),
    SOUND("6. Sound"),
    ANIMATION("7. Animation"),
    DESIGN_3D("8. 3D & Room"),
    GAME_SETTINGS("9. Pieces & Rules"),
    MY_DESIGNS("10. My Designs")
}

@Composable
fun StudioScreen(
    state: PrachurjoAppState,
    viewModel: PrachurjoViewModel
) {
    var activeSection by remember { mutableStateOf(StudioSection.THEME) }
    var selectedThemeCategory by remember { mutableStateOf(ThemeCategory.WHITE) }
    var previewTheme by remember { mutableStateOf<AppThemePreset?>(null) }
    var selectedSoundGroup by remember { mutableStateOf(SoundGroup.CARROM) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker for Background Studio & Avatar Studio
    val bgPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.updatePrefs {
                it.copy(
                    backgroundModeId = BackgroundMode.GALLERY_PHOTO.id,
                    backgroundGalleryUri = uri.toString()
                )
            }
            viewModel.showMessage("Gallery background applied!")
        }
    }

    val avatarPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val active = state.activeProfile
        if (uri != null && active != null) {
            viewModel.updateProfile(active.copy(avatarPhotoUri = uri.toString()))
            viewModel.showMessage("Profile portrait updated!")
        }
    }

    val displayedTheme = previewTheme ?: state.activeTheme
    val boardMaterial = remember(state.prefs.boardMaterialId) { resolveBoardMaterial(state.prefs.boardMaterialId) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("studio_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Customization Studio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "105 Themes • 108 Sounds • All Free & Unlocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.testTag("studio_save_preset_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save custom preset")
                    }
                    IconButton(
                        onClick = {
                            previewTheme = null
                            viewModel.resetCustomization()
                        },
                        modifier = Modifier.testTag("studio_reset_all_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Restore defaults")
                    }
                }
            }
        }

        // Live Interactive Preview Card
        item {
            StudioLivePreviewCard(
                theme = displayedTheme,
                boardMaterial = boardMaterial,
                prefs = state.prefs,
                hasPendingThemePreview = previewTheme != null && previewTheme?.id != state.activeTheme.id,
                onApplyPreview = {
                    previewTheme?.let { chosen ->
                        viewModel.updatePrefs { it.copy(activeThemeId = chosen.id) }
                        viewModel.soundEngine.play("ui_save")
                        previewTheme = null
                    }
                }
            )
        }

        // 10 Studio Sections Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StudioSection.entries) { section ->
                    FilterChip(
                        selected = activeSection == section,
                        onClick = {
                            activeSection = section
                            viewModel.soundEngine.play("ui_tap")
                        },
                        label = { Text(section.label) },
                        modifier = Modifier.testTag("studio_tab_${section.name.lowercase()}")
                    )
                }
            }
        }

        // Active Section Content
        when (activeSection) {
            StudioSection.THEME -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeCategory.entries.forEach { cat ->
                                val count = ThemeCatalog.allThemes.count { it.category == cat }
                                FilterChip(
                                    selected = selectedThemeCategory == cat,
                                    onClick = { selectedThemeCategory = cat },
                                    label = { Text("${cat.label} ($count)") }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tap to preview, or Apply to update the whole app.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = {
                                previewTheme = null
                                viewModel.updatePrefs { it.copy(activeThemeId = ThemeCatalog.defaultTheme.id) }
                            }) { Text("Premium White") }
                        }
                    }
                }

                val categoryThemes = ThemeCatalog.allThemes.filter { it.category == selectedThemeCategory }
                items(categoryThemes.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { preset ->
                            ThemePresetTile(
                                preset = preset,
                                isActive = state.activeTheme.id == preset.id,
                                isPreviewing = previewTheme?.id == preset.id,
                                isFavorite = preset.id in state.prefs.favoriteThemeIds,
                                onPreview = {
                                    previewTheme = preset
                                    viewModel.soundEngine.play("ui_tap")
                                },
                                onApply = {
                                    previewTheme = null
                                    viewModel.updatePrefs { it.copy(activeThemeId = preset.id) }
                                    viewModel.soundEngine.play("ui_save")
                                },
                                onToggleFav = {
                                    viewModel.updatePrefs { p ->
                                        val nextFavs = if (preset.id in p.favoriteThemeIds) {
                                            p.favoriteThemeIds - preset.id
                                        } else {
                                            p.favoriteThemeIds + preset.id
                                        }
                                        p.copy(favoriteThemeIds = nextFavs)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            StudioSection.BOARD -> {
                item {
                    StudioCard("Board Material & Frame") {
                        BoardMaterialPreset.entries.forEach { mat ->
                            val selected = state.prefs.boardMaterialId == mat.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .clickable {
                                        viewModel.updatePrefs { it.copy(boardMaterialId = mat.id) }
                                        viewModel.soundEngine.play("ui_tap")
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(Modifier.size(22.dp).clip(CircleShape).background(Color(mat.frameHex)))
                                    Box(Modifier.size(22.dp).clip(CircleShape).background(Color(mat.surfaceHex)).border(1.dp, Color.Gray, CircleShape))
                                    Text(mat.label, style = MaterialTheme.typography.titleSmall)
                                }
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item {
                    StudioCard("Lighting & Shadow Quality") {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LightingPreset.entries.forEach { light ->
                                FilterChip(
                                    selected = state.prefs.lightingPresetId == light.id,
                                    onClick = { viewModel.updatePrefs { it.copy(lightingPresetId = light.id) } },
                                    label = { Text(light.label) }
                                )
                            }
                        }
                        Text("Contact Shadow Quality", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "Off", 1 to "Soft", 2 to "Realistic").forEach { (q, lbl) ->
                                FilterChip(
                                    selected = state.prefs.shadowQuality == q,
                                    onClick = { viewModel.updatePrefs { it.copy(shadowQuality = q) } },
                                    label = { Text(lbl) }
                                )
                            }
                        }
                        TextButton(onClick = {
                            viewModel.updatePrefs {
                                it.copy(
                                    boardMaterialId = BoardMaterialPreset.CLASSIC_BIRCH.id,
                                    lightingPresetId = LightingPreset.WARM_PARLOR.id,
                                    shadowQuality = 2
                                )
                            }
                        }) { Text("Restore Board Defaults") }
                    }
                }
            }

            StudioSection.BACKGROUND -> {
                item {
                    StudioCard("Background Mode") {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BackgroundMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.prefs.backgroundModeId == mode.id,
                                    onClick = { viewModel.updatePrefs { it.copy(backgroundModeId = mode.id) } },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                bgPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth().testTag("studio_pick_bg_photo")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Choose Gallery Image (Photo Picker)")
                        }
                        Text("Solid Backdrops", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(0xFFF7F8FC, 0xFF111827, 0xFF2B1D14, 0xFF0F2B21, 0xFF1E293B).forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(2.dp, if (state.prefs.backgroundSolidHex == hex) MaterialTheme.colorScheme.primary else Color.Gray, CircleShape)
                                        .clickable {
                                            viewModel.updatePrefs {
                                                it.copy(backgroundModeId = BackgroundMode.SOLID_COLOR.id, backgroundSolidHex = hex)
                                            }
                                        }
                                )
                            }
                        }
                        Text("Gradients", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("sky_pearl" to "Sky Pearl", "royal_dusk" to "Royal Dusk", "warm_walnut" to "Warm Walnut", "emerald_mist" to "Emerald Mist", "sunset_amber" to "Sunset Amber").forEach { (id, lbl) ->
                                FilterChip(
                                    selected = state.prefs.backgroundGradientId == id && state.prefs.backgroundModeId == BackgroundMode.GRADIENT.id,
                                    onClick = {
                                        viewModel.updatePrefs {
                                            it.copy(backgroundModeId = BackgroundMode.GRADIENT.id, backgroundGradientId = id)
                                        }
                                    },
                                    label = { Text(lbl) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Subtle Background Blur", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = state.prefs.backgroundBlur,
                                onCheckedChange = { checked -> viewModel.updatePrefs { it.copy(backgroundBlur = checked) } }
                            )
                        }
                    }
                }
            }

            StudioSection.PLAYER -> {
                item {
                    val active = state.activeProfile
                    var editName by remember(active?.id) { mutableStateOf(active?.name ?: "") }
                    StudioCard("Player Identity & Frame") {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (active != null && editName.isNotBlank()) {
                                    viewModel.updateProfile(active.copy(name = editName.trim()))
                                    viewModel.showMessage("Player profile updated.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save Name") }

                        Text("Profile Frame (Cosmetic Only)", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Royal Blue", "Gold Laurel", "Emerald Crest", "Obsidian Rim", "Rosewood").forEach { frame ->
                                FilterChip(
                                    selected = active?.frameStyle == frame,
                                    onClick = {
                                        if (active != null) viewModel.updateProfile(active.copy(frameStyle = frame))
                                    },
                                    label = { Text(frame) }
                                )
                            }
                        }
                    }
                }
            }

            StudioSection.AVATAR -> {
                item {
                    val active = state.activeProfile
                    StudioCard("Avatar Emblem & Portrait") {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(
                                "knight_crest" to "Knight",
                                "carrom_ring" to "Striker",
                                "guti_crown" to "Sholo Crown",
                                "royal_shield" to "Shield",
                                "star_emblem" to "Champion"
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = active?.avatarKey == key && active.avatarPhotoUri.isBlank(),
                                    onClick = {
                                        if (active != null) {
                                            viewModel.updateProfile(active.copy(avatarKey = key, avatarPhotoUri = ""))
                                        }
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                avatarPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Pick Portrait Photo")
                        }
                    }
                }
            }

            StudioSection.SOUND -> {
                item {
                    StudioCard("Sound Packs & Mixer (108 Offline Cues)") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Master Audio", style = MaterialTheme.typography.titleSmall)
                            Switch(
                                checked = state.prefs.masterSoundEnabled,
                                onCheckedChange = { on -> viewModel.updatePrefs { it.copy(masterSoundEnabled = on) } }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SoundPackPreset.entries.forEach { pack ->
                                FilterChip(
                                    selected = state.prefs.soundPackId == pack.id,
                                    onClick = {
                                        viewModel.updatePrefs { it.copy(soundPackId = pack.id) }
                                        viewModel.soundEngine.play("carrom_coin_clack_1", forcePreview = true)
                                    },
                                    label = { Text(pack.label) }
                                )
                            }
                        }
                        VolumeSliderRow("Sound Effects", state.prefs.sfxVolume) { v -> viewModel.updatePrefs { it.copy(sfxVolume = v) } }
                        VolumeSliderRow("Music & Motifs", state.prefs.musicVolume) { v -> viewModel.updatePrefs { it.copy(musicVolume = v) } }
                        VolumeSliderRow("Room Ambience", state.prefs.ambientVolume) { v -> viewModel.updatePrefs { it.copy(ambientVolume = v) } }
                        VolumeSliderRow("Carrom Volume", state.prefs.carromVolume) { v -> viewModel.updatePrefs { it.copy(carromVolume = v) } }
                        VolumeSliderRow("Chess Volume", state.prefs.chessVolume) { v -> viewModel.updatePrefs { it.copy(chessVolume = v) } }
                        VolumeSliderRow("16 Guti Volume", state.prefs.sixteenGutiVolume) { v -> viewModel.updatePrefs { it.copy(sixteenGutiVolume = v) } }
                    }
                }

                item {
                    StudioCard("Preview Original Offline Sound Library (${SoundEngine.soundLibrary.size} Sounds)") {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SoundGroup.entries.forEach { grp ->
                                val count = SoundEngine.soundLibrary.count { it.group == grp }
                                FilterChip(
                                    selected = selectedSoundGroup == grp,
                                    onClick = { selectedSoundGroup = grp },
                                    label = { Text("${grp.label} ($count)") }
                                )
                            }
                        }
                        val cues = SoundEngine.soundLibrary.filter { it.group == selectedSoundGroup }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            cues.forEach { cue ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .clickable { viewModel.soundEngine.play(cue.id, forcePreview = true) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cue.name, style = MaterialTheme.typography.bodyMedium)
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Play ${cue.name}", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            StudioSection.ANIMATION -> {
                item {
                    StudioCard("Motion, Particles & Haptics") {
                        ToggleRow("Smooth Animations", state.prefs.animationEnabled) { on -> viewModel.updatePrefs { it.copy(animationEnabled = on) } }
                        ToggleRow("Particle Effects", state.prefs.particleEffectsEnabled) { on -> viewModel.updatePrefs { it.copy(particleEffectsEnabled = on) } }
                        ToggleRow("Victory Celebrations", state.prefs.victoryAnimationEnabled) { on -> viewModel.updatePrefs { it.copy(victoryAnimationEnabled = on) } }
                        ToggleRow("Haptic Feedback", state.prefs.hapticsEnabled) { on -> viewModel.updatePrefs { it.copy(hapticsEnabled = on) } }
                        ToggleRow("Reduced Motion (Accessibility)", state.prefs.reducedMotion) { on -> viewModel.updatePrefs { it.copy(reducedMotion = on) } }
                        VolumeSliderRow("Animation Speed (${String.format("%.1fx", state.prefs.animationSpeed)})", (state.prefs.animationSpeed - 0.5f) / 1.0f) { v ->
                            viewModel.updatePrefs { it.copy(animationSpeed = 0.5f + v) }
                        }
                    }
                }
            }

            StudioSection.DESIGN_3D -> {
                item {
                    StudioCard("Virtual Gaming Room (Optional)") {
                        ToggleRow("Enable Virtual Gaming Room", state.prefs.virtualRoomEnabled) { on ->
                            viewModel.updatePrefs { it.copy(virtualRoomEnabled = on) }
                        }
                        ToggleRow("Launch Games in 3D Perspective", state.prefs.defaultCamera3D) { on ->
                            viewModel.updatePrefs { it.copy(defaultCamera3D = on) }
                        }
                        VirtualRoomPreset.entries.forEach { room ->
                            val selected = state.prefs.virtualRoomId == room.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .clickable { viewModel.updatePrefs { it.copy(virtualRoomId = room.id, virtualRoomEnabled = true) } }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(room.label, style = MaterialTheme.typography.titleSmall)
                                    Text(room.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item {
                    StudioCard("Graphics & Performance") {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GraphicsQuality.entries.forEach { q ->
                                FilterChip(
                                    selected = state.prefs.graphicsQuality == q,
                                    onClick = { viewModel.updatePrefs { it.copy(graphicsQuality = q) } },
                                    label = { Text(q.label) }
                                )
                            }
                        }
                        ToggleRow("Battery Saver Mode", state.prefs.batterySaver) { on ->
                            viewModel.updatePrefs { it.copy(batterySaver = on) }
                        }
                    }
                }
            }

            StudioSection.GAME_SETTINGS -> {
                item {
                    StudioCard("Free Piece & Striker Customization (Fair Hitboxes)") {
                        Text("Carrom Coins", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Classic Wood", "Ivory Pearl", "Royal Gold", "Obsidian Blue").forEach { style ->
                                FilterChip(
                                    selected = state.prefs.carromPieceStyle == style,
                                    onClick = { viewModel.updatePrefs { it.copy(carromPieceStyle = style) } },
                                    label = { Text(style) }
                                )
                            }
                        }
                        Text("Carrom Striker", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Royal Crest", "Sapphire Pro", "Golden Crest").forEach { style ->
                                FilterChip(
                                    selected = state.prefs.carromStrikerStyle == style,
                                    onClick = { viewModel.updatePrefs { it.copy(carromStrikerStyle = style) } },
                                    label = { Text(style) }
                                )
                            }
                        }
                        ToggleRow("Carrom Aim Trajectory Guide", state.prefs.carromShowAimGuide) { on ->
                            viewModel.updatePrefs { it.copy(carromShowAimGuide = on) }
                        }
                        Text("Chess Pieces", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Staunton Classic", "Royal Gold").forEach { style ->
                                FilterChip(
                                    selected = state.prefs.chessPieceStyle == style,
                                    onClick = { viewModel.updatePrefs { it.copy(chessPieceStyle = style) } },
                                    label = { Text(style) }
                                )
                            }
                        }
                        Text("16 Guti Beads", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Ivory & Ebony", "Jade & Ruby", "Royal Blue & Amber").forEach { style ->
                                FilterChip(
                                    selected = state.prefs.sixteenGutiPieceStyle == style,
                                    onClick = { viewModel.updatePrefs { it.copy(sixteenGutiPieceStyle = style) } },
                                    label = { Text(style) }
                                )
                            }
                        }
                        ToggleRow("16 Guti Tournament Mandatory Capture Default", state.prefs.sixteenGutiMandatoryCapture) { on ->
                            viewModel.updatePrefs { it.copy(sixteenGutiMandatoryCapture = on) }
                        }
                    }
                }
            }

            StudioSection.MY_DESIGNS -> {
                item {
                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Save Current Studio Setup as Custom Design")
                    }
                }
                if (state.customPresets.isEmpty()) {
                    item {
                        StudioCard("No Custom Designs Yet") {
                            Text(
                                text = "Customize your theme, wooden board, virtual room, and sound pack, then save it here for 1-tap switching!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.customPresets, key = { it.id }) { preset ->
                        CustomPresetRowCard(
                            preset = preset,
                            onApply = { viewModel.applyCustomPreset(preset) },
                            onDuplicate = { viewModel.duplicateCustomPreset(preset) },
                            onToggleFav = { viewModel.toggleFavoritePreset(preset) },
                            onDelete = { viewModel.deleteCustomPreset(preset) }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Custom Design") },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text("Design Name") },
                    placeholder = { Text("e.g., Sunday Walnut Club") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveCurrentAsCustomPreset(presetNameInput)
                    presetNameInput = ""
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StudioLivePreviewCard(
    theme: AppThemePreset,
    boardMaterial: BoardMaterialPreset,
    prefs: StudioPreferences,
    hasPendingThemePreview: Boolean,
    onApplyPreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = theme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, theme.border, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Live Studio Preview", style = MaterialTheme.typography.labelSmall, color = theme.onSurfaceVariant)
                    Text(theme.name, style = MaterialTheme.typography.titleMedium, color = theme.onBackground, fontWeight = FontWeight.Bold)
                }
                if (hasPendingThemePreview) {
                    Button(onClick = onApplyPreview, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                        Text("Apply Theme")
                    }
                } else {
                    Surface(shape = RoundedCornerShape(8.dp), color = theme.primary.copy(alpha = 0.14f)) {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Mini live 3D board & piece swatch preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.background)
                    .border(1.dp, theme.border, RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Canvas(modifier = Modifier.size(70.dp)) {
                        drawRoundRect(color = Color(boardMaterial.frameHex))
                        val pad = size.width * 0.12f
                        drawRect(
                            color = Color(boardMaterial.surfaceHex),
                            topLeft = Offset(pad, pad),
                            size = androidx.compose.ui.geometry.Size(size.width - pad * 2, size.height - pad * 2)
                        )
                        drawCircle(Color(0xFFE11D48), radius = size.width * 0.12f, center = center)
                        drawCircle(Color(0xFFFAF6EE), radius = size.width * 0.11f, center = Offset(center.x - 16f, center.y + 12f))
                        drawCircle(Color(0xFF282625), radius = size.width * 0.11f, center = Offset(center.x + 16f, center.y - 10f))
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Board: ${boardMaterial.label}", style = MaterialTheme.typography.labelMedium, color = theme.onBackground)
                        Text("Room: ${VirtualRoomPreset.entries.firstOrNull { it.id == prefs.virtualRoomId }?.label ?: "Classic"}", style = MaterialTheme.typography.labelSmall, color = theme.onSurfaceVariant)
                        Text("Audio: ${SoundPackPreset.entries.firstOrNull { it.id == prefs.soundPackId }?.label ?: "Classic"}", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePresetTile(
    preset: AppThemePreset,
    isActive: Boolean,
    isPreviewing: Boolean,
    isFavorite: Boolean,
    onPreview: () -> Unit,
    onApply: () -> Unit,
    onToggleFav: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = preset.surface,
        modifier = modifier
            .border(
                width = if (isActive || isPreviewing) 2.dp else 1.dp,
                color = if (isActive || isPreviewing) preset.primary else preset.border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onPreview)
            .testTag("theme_tile_${preset.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(preset.background).border(1.dp, preset.border, CircleShape))
                    Box(Modifier.size(16.dp).clip(CircleShape).background(preset.primary))
                    Box(Modifier.size(16.dp).clip(CircleShape).background(preset.onBackground))
                }
                IconButton(onClick = onToggleFav, modifier = Modifier.size(26.dp)) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite theme",
                        tint = if (isFavorite) Color(0xFFDC2626) else preset.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                color = preset.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isActive) "Applied" else preset.category.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActive) preset.primary else preset.onSurfaceVariant
                )
                if (!isActive) {
                    Text(
                        text = "Apply",
                        style = MaterialTheme.typography.labelSmall,
                        color = preset.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(preset.primary.copy(alpha = 0.14f))
                            .clickable(onClick = onApply)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("apply_theme_${preset.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                content()
            }
        )
    }
}

@Composable
private fun VolumeSliderRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value.coerceIn(0f, 1f), onValueChange = onChange)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CustomPresetRowCard(
    preset: CustomPresetEntity,
    onApply: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleFav: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(preset.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "${ThemeCatalog.findById(preset.themeId).name} • ${resolveBoardMaterial(preset.boardMaterialId).label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onToggleFav) {
                    Icon(
                        if (preset.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite preset",
                        tint = if (preset.isFavorite) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDuplicate) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate preset")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete preset")
                }
                IconButton(onClick = onApply) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Apply preset", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

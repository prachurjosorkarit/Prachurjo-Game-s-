package com.example.carrom.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromStrings
import com.example.carrom.ui.components.PlayerAvatarBadge
import com.example.carrom.ui.components.goldShimmerSweep
import com.example.carrom.ui.components.staggeredEntrance
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.CarromThemeCatalog
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface

@Composable
fun ProfileSettingsScreen(
    career: CareerProfile,
    onUpdatePlayerName: (String) -> Unit,
    onOpenAvatarPicker: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onOpenRedeemCodes: () -> Unit,
    // General
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSetOrientation: (String) -> Unit,
    // Audio
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onSetMasterVolume: (Float) -> Unit,
    onSetMusicVolume: (Float) -> Unit,
    onSetSfxVolume: (Float) -> Unit,
    onPlaySoundTest: () -> Unit,
    // Gameplay
    onToggleAimGuide: (Boolean) -> Unit,
    onToggleTrajectory: (Boolean) -> Unit,
    onToggleShotTimer: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleAutoReplay: (Boolean) -> Unit,
    // Graphics
    onSetGraphicsQuality: (String) -> Unit,
    onSetTargetFps: (Int) -> Unit,
    onSetShadowQuality: (String) -> Unit,
    onSetAnimationQuality: (String) -> Unit,
    onToggleParticles: (Boolean) -> Unit,
    // Controls
    onToggleLeftHanded: (Boolean) -> Unit,
    onSetStrikerSensitivity: (Float) -> Unit,
    onSetAimSensitivity: (Float) -> Unit,
    onSetPowerSensitivity: (Float) -> Unit,
    onSetTouchControlStyle: (String) -> Unit,
    // Performance
    onToggleBatterySaver: (Boolean) -> Unit,
    onToggleLowRamMode: (Boolean) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    // Data
    onExportBackup: ((String) -> Unit) -> Unit,
    onImportBackup: (String) -> Unit,
    onResetStats: () -> Unit,
    onResetSettings: () -> Unit,
    onResetCareer: () -> Unit,
) {
    val bn = career.isBangla
    val clipboard = LocalClipboardManager.current

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var backupJsonText by remember { mutableStateOf("") }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreInput by remember { mutableStateOf("") }
    var confirmAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var rulesExpanded by remember { mutableStateOf(false) }

    val (rankTitle, nextXpTarget) = remember(career.xp) { CarromCatalog.rankTitleForXp(career.xp) }
    val xpFraction by animateFloatAsState(
        targetValue = (career.xp.toFloat() / nextXpTarget.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "xp_progress",
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Player Profile Card with Gallery Avatar Upload
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(0)
                        .clubCardSurface(shape = RoundedCornerShape(22.dp), highlightBorder = true)
                        .goldShimmerSweep()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clickable { onOpenAvatarPicker() }
                                .testTag("settings_avatar_picker_btn"),
                        ) {
                            PlayerAvatarBadge(career = career, size = 62.dp)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(CarromColors.Gold)
                                    .border(1.5.dp, CarromColors.BgDeep, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Change Avatar", tint = CarromColors.OnAccent, modifier = Modifier.size(12.dp))
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = career.playerName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CarromColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                IconButton(
                                    onClick = { showEditNameDialog = true },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Name", tint = CarromColors.Gold, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "Lv.${career.playerLevel} • $rankTitle",
                                style = MaterialTheme.typography.labelMedium,
                                color = CarromColors.GoldBright,
                            )
                            Text(
                                text = "${career.matchesWon}W / ${career.matchesLost}L • ${career.winRatePercent}% Win • Best ${career.highestScore}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                                color = CarromColors.TextSecondary,
                            )
                        }
                    }

                    // XP Bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Career XP", style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
                            Text("${career.xp} / $nextXpTarget XP", style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont), color = CarromColors.Gold)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(CarromColors.BgDeep),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(xpFraction)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Brush.horizontalGradient(listOf(CarromColors.Gold, CarromColors.Amber))),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onOpenAvatarPicker,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (bn) "গ্যালারি অ্যাভাটার" else "Upload Avatar", style = MaterialTheme.typography.labelSmall, color = CarromColors.Gold)
                        }
                        Button(
                            onClick = onOpenRedeemCodes,
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Redeem, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Redeem Code", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. General Settings (Language, Dark/Light/Auto Theme, Palette, Orientation)
            item {
                SettingsGroupCard(title = if (bn) "সাধারণ সেটিংস (General)" else "General Settings", icon = Icons.Default.Language) {
                    ChoiceChipRow(
                        label = if (bn) "ভাষা (Language)" else "Language",
                        options = listOf("en" to "English", "bn" to "বাংলা"),
                        selected = career.languageCode,
                        onSelect = onSetLanguage,
                    )
                    ChoiceChipRow(
                        label = if (bn) "থিম মোড (Appearance)" else "Appearance Mode",
                        options = listOf("dark" to "Dark", "light" to "Light", "auto" to "Auto"),
                        selected = career.themeMode,
                        onSelect = onSetThemeMode,
                    )
                    ChoiceChipRow(
                        label = "Screen Orientation",
                        options = listOf("auto" to "Auto", "portrait" to "Portrait", "landscape" to "Landscape"),
                        selected = career.orientationMode,
                        onSelect = onSetOrientation,
                    )
                    Text("Club Accent Palette", style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CarromThemeCatalog.allThemes.forEach { pal ->
                            val selected = career.appThemeId == pal.id
                            Surface(
                                color = pal.surfaceCard,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .border(if (selected) 2.dp else 1.dp, if (selected) pal.gold else CarromColors.BorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable { onSelectTheme(pal.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(pal.gold))
                                    Text(pal.name, style = MaterialTheme.typography.labelSmall, color = pal.textPrimary)
                                    if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = pal.gold, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Audio Settings
            item {
                SettingsGroupCard(title = "Audio Settings", icon = Icons.AutoMirrored.Filled.VolumeUp) {
                    SettingsToggleRow("Sound Effects (SFX)", "Wood clacks, rebounds & pocket drops", career.soundEnabled, onToggleSound)
                    SettingsToggleRow("Background Music", "Club ambiance & victory fanfares", career.musicEnabled, onToggleMusic)
                    SettingsSliderRow("Master Volume", career.soundVolume, 0f..1f, onSetMasterVolume)
                    SettingsSliderRow("Music Volume", career.musicVolume, 0f..1f, onSetMusicVolume)
                    SettingsSliderRow("SFX Volume", career.sfxVolume, 0f..1f, onSetSfxVolume)
                    OutlinedButton(onClick = onPlaySoundTest, modifier = Modifier.fillMaxWidth()) {
                        Text("Play Sound Test", style = MaterialTheme.typography.labelMedium, color = CarromColors.Gold)
                    }
                }
            }

            // 4. Gameplay Settings
            item {
                SettingsGroupCard(title = "Gameplay Settings", icon = Icons.Default.SportsEsports) {
                    SettingsToggleRow("Aim Guide", "Show laser sighting line while pulling striker", career.aimGuideEnabled, onToggleAimGuide)
                    SettingsToggleRow("Trajectory Prediction", "Ghost striker impact & rebound deflection preview", career.trajectoryPredictionEnabled, onToggleTrajectory)
                    SettingsToggleRow("Shot Timer (25s)", "Competitive countdown clock per turn", career.shotTimerEnabled, onToggleShotTimer)
                    SettingsToggleRow("Vibration", "Tactile vibration on power breaks & fouls", career.vibrationEnabled, onToggleVibration)
                    SettingsToggleRow("Haptic Feedback", "Crisp haptic ticks on UI & pocket drops", career.hapticsEnabled, onToggleHaptics)
                    SettingsToggleRow("Auto Shot Replay", "Automatically replay big pocket shots", career.autoReplayEnabled, onToggleAutoReplay)
                }
            }

            // 5. Graphics Settings
            item {
                SettingsGroupCard(title = "Graphics & FPS", icon = Icons.Default.Speed) {
                    ChoiceChipRow(
                        label = "Graphics Quality",
                        options = listOf("low" to "Low", "medium" to "Medium", "high" to "High", "ultra" to "Ultra"),
                        selected = career.graphicsQuality,
                        onSelect = onSetGraphicsQuality,
                    )
                    ChoiceChipRow(
                        label = "Target Frame Rate",
                        options = listOf("30" to "30 FPS", "60" to "60 FPS", "90" to "90 FPS", "120" to "120 FPS"),
                        selected = career.targetFps.toString(),
                        onSelect = { onSetTargetFps(it.toIntOrNull() ?: 60) },
                    )
                    ChoiceChipRow(
                        label = "Shadow Quality",
                        options = listOf("low" to "Low", "medium" to "Medium", "high" to "High"),
                        selected = career.shadowQuality,
                        onSelect = onSetShadowQuality,
                    )
                    ChoiceChipRow(
                        label = "Animation Quality",
                        options = listOf("low" to "Low", "medium" to "Medium", "high" to "High"),
                        selected = career.animationQuality,
                        onSelect = onSetAnimationQuality,
                    )
                    SettingsToggleRow("Particle Effects", "Pocket spark bursts, trails & victory confetti", career.particleEffectsEnabled, onToggleParticles)
                }
            }

            // 6. Controls Settings
            item {
                SettingsGroupCard(title = "Controls & Sensitivity", icon = Icons.Default.Gamepad) {
                    SettingsToggleRow("Left-Handed Mode", "Mirrors power & strike bar ergonomics", career.leftHandedMode, onToggleLeftHanded)
                    ChoiceChipRow(
                        label = "Touch Control Style",
                        options = listOf("pull_and_tap" to "Pull + Tap", "pull_only" to "Pull Back", "slider_aim" to "Precision"),
                        selected = career.touchControlStyle,
                        onSelect = onSetTouchControlStyle,
                    )
                    SettingsSliderRow("Striker Sensitivity", career.strikerSensitivity, 0.6f..1.6f, onSetStrikerSensitivity)
                    SettingsSliderRow("Aim Sensitivity", career.aimSensitivity, 0.6f..1.6f, onSetAimSensitivity)
                    SettingsSliderRow("Power Sensitivity", career.powerSensitivity, 0.6f..1.6f, onSetPowerSensitivity)
                }
            }

            // 7. Performance Settings
            item {
                SettingsGroupCard(title = "Performance & Battery", icon = Icons.Default.BatteryChargingFull) {
                    SettingsToggleRow("Battery Saver Mode", "Reduces background glow & caps FPS cleanly", career.batterySaverEnabled, onToggleBatterySaver)
                    SettingsToggleRow("Low RAM Mode", "Trims cached replay buffers for smooth play", career.lowRamModeEnabled, onToggleLowRamMode)
                    SettingsToggleRow("Auto Save Matches", "Automatically save & resume active matches", career.autoSaveEnabled, onToggleAutoSave)
                }
            }

            // 8. Data Management (Backup, Restore, Resets)
            item {
                SettingsGroupCard(title = "Offline Data & Backup", icon = Icons.Default.Save) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onExportBackup { json ->
                                    backupJsonText = json
                                    showBackupDialog = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Backup", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                restoreInput = ""
                                showRestoreDialog = true
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, tint = CarromColors.Sky, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restore", style = MaterialTheme.typography.labelSmall, color = CarromColors.Sky)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { confirmAction = "Reset all match statistics and history?" to onResetStats },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Reset Stats", style = MaterialTheme.typography.labelSmall, color = CarromColors.Amber)
                        }
                        OutlinedButton(
                            onClick = { confirmAction = "Restore all settings to factory defaults?" to onResetSettings },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Reset Settings", style = MaterialTheme.typography.labelSmall, color = CarromColors.Amber)
                        }
                    }

                    OutlinedButton(
                        onClick = { confirmAction = "Delete ALL local progress, unlocked skins, coins, and diamonds?" to onResetCareer },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = CarromColors.QueenRuby, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset All Game Data", style = MaterialTheme.typography.labelSmall, color = CarromColors.QueenRuby, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 9. Quick Rules Guide Accordion
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(18.dp))
                        .clickable { rulesExpanded = !rulesExpanded }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = CarromColors.Gold)
                            Text("Official Carrom Rules & Controls", style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary)
                        }
                        Icon(if (rulesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = CarromColors.TextSecondary)
                    }
                    AnimatedVisibility(visible = rulesExpanded) {
                        Text(
                            text = "• Classic Carrom: Pocket all 9 of your coins first. Red Queen requires a cover coin on the same or next shot.\n" +
                                "• Freestyle & Point Mode: Any coin scores (White 20, Black 10, Queen 50).\n" +
                                "• Fouls: Pocketing the striker returns a penalty coin and ends your turn.\n" +
                                "• Controls: Slide striker along the glowing rail, pull back to aim & release to strike — or tap any coin to lock aim.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CarromColors.TextSecondary,
                        )
                    }
                }
            }

            // 10. About & Developer Info Card (Explicitly Requested)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clubCardSurface(shape = RoundedCornerShape(20.dp), highlightBorder = true)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = CarromColors.Gold)
                        Text(
                            text = if (bn) "অ্যাপ ও ডেভেলপার তথ্য (About)" else "About & Developer Info",
                            style = MaterialTheme.typography.titleMedium,
                            color = CarromColors.TextPrimary,
                        )
                    }
                    AboutInfoRow("Application", "Carrom Pro — Premium Offline Edition")
                    AboutInfoRow("Version", "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                    AboutInfoRow("Developer", "Prachurjo Sorkar Porosh")
                    AboutInfoRow("Studio", "Porosh Interactive Studio (Bangladesh)")
                    AboutInfoRow("Contact", "prachurjosorkarporosh@gmail.com")
                    AboutInfoRow("Physics & AI", "Custom 2D Rigid-Body Impulse Engine • 6-Tier Tactical AI")
                    AboutInfoRow("Privacy & Mode", "100% Offline • Zero Login • Local Storage Only")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CarromColors.BgDeep.copy(alpha = 0.65f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = CarromColors.Emerald, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Crafted with Kotlin, Jetpack Compose & Material 3 for ultra-smooth offline board gaming.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.TextSecondary,
                        )
                    }
                }
            }
        }
    }

    // Edit Name Dialog
    if (showEditNameDialog) {
        var nameDraft by remember(career.playerName) { mutableStateOf(career.playerName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Edit Player Name", color = CarromColors.Gold) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { if (it.length <= 18) nameDraft = it },
                    singleLine = true,
                    label = { Text("Display Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CarromColors.Gold,
                        focusedTextColor = CarromColors.TextPrimary,
                        unfocusedTextColor = CarromColors.TextPrimary,
                    ),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePlayerName(nameDraft)
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel", color = CarromColors.TextSecondary) }
            },
        )
    }

    // Export Backup Dialog
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Offline Backup JSON", color = CarromColors.Gold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Copy this JSON string to save your offline progress:", style = MaterialTheme.typography.bodySmall, color = CarromColors.TextSecondary)
                    OutlinedTextField(
                        value = backupJsonText,
                        onValueChange = {},
                        readOnly = true,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(backupJsonText))
                        showBackupDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Gold, contentColor = CarromColors.OnAccent),
                ) { Text("Copy Backup", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text("Close", color = CarromColors.TextSecondary) }
            },
        )
    }

    // Restore Backup Dialog
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Restore Offline Progress", color = CarromColors.Sky) },
            text = {
                OutlinedTextField(
                    value = restoreInput,
                    onValueChange = { restoreInput = it },
                    placeholder = { Text("Paste Carrom Pro backup JSON here...") },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackup(restoreInput)
                        showRestoreDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.Sky, contentColor = CarromColors.OnAccent),
                ) { Text("Restore", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel", color = CarromColors.TextSecondary) }
            },
        )
    }

    // Confirm Reset Dialog
    confirmAction?.let { (message, action) ->
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            containerColor = CarromColors.SurfaceElevated,
            title = { Text("Confirm Reset", color = CarromColors.QueenRuby) },
            text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = CarromColors.TextPrimary) },
            confirmButton = {
                Button(
                    onClick = {
                        action()
                        confirmAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CarromColors.QueenRuby, contentColor = Color.White),
                ) { Text("Reset", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) { Text("Cancel", color = CarromColors.TextSecondary) }
            },
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clubCardSurface(shape = RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = CarromColors.Gold, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = CarromColors.TextPrimary)
        }
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = CarromColors.TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = CarromColors.OnAccent, checkedTrackColor = CarromColors.Gold),
        )
    }
}

@Composable
private fun SettingsSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = CarromColors.TextPrimary)
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                color = CarromColors.Gold,
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = CarromColors.Gold, activeTrackColor = CarromColors.Gold),
        )
    }
}

@Composable
private fun ChoiceChipRow(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = CarromColors.TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { (key, title) ->
                val isSelected = selected == key
                Surface(
                    color = if (isSelected) CarromColors.Gold else CarromColors.BgDeep.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, if (isSelected) CarromColors.GoldBright else CarromColors.BorderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onSelect(key) },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) CarromColors.OnAccent else CarromColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = CarromColors.TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = CarromColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

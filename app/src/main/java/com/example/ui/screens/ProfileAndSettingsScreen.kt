package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.audio.SoundEngine
import com.example.core.database.MatchHistoryEntity
import com.example.core.datastore.GraphicsQuality
import com.example.core.registry.GameRegistry
import com.example.ui.PrachurjoAppState
import com.example.ui.PrachurjoViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    state: PrachurjoAppState,
    viewModel: PrachurjoViewModel,
    onOpenSettings: () -> Unit
) {
    var showNewProfileDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var replayMatch by remember { mutableStateOf<MatchHistoryEntity?>(null) }

    val active = state.activeProfile
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Player Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("profile_settings_btn")) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                }
            }
        }

        // Active Profile Banner Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active?.avatarPhotoUri?.isNotBlank() == true) {
                            AsyncImage(
                                model = Uri.parse(active.avatarPhotoUri),
                                contentDescription = "Player avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(active?.name ?: "Prachurjo Player", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${active?.title ?: "Tabletop Pioneer"} • ${active?.frameStyle ?: "Royal Blue"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${state.achievements.count { it.unlocked }} earned badges • Local offline profile",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Local Multi-Profile Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.profiles.forEach { prof ->
                    FilterChip(
                        selected = prof.id == active?.id,
                        onClick = { viewModel.selectProfile(prof.id) },
                        label = { Text(prof.name) }
                    )
                }
                OutlinedButton(
                    onClick = { showNewProfileDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("add_profile_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Profile")
                }
            }
        }

        // Real Verified Statistics Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Verified Local Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMiniColumn("Played", "${state.stats.totalPlayed}")
                        StatMiniColumn("Wins", "${state.stats.wins}")
                        StatMiniColumn("Losses", "${state.stats.losses}")
                        StatMiniColumn("Draws", "${state.stats.draws}")
                        StatMiniColumn("Win %", "${state.stats.winRatePercent}%")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Carrom: ${state.stats.carromWins}/${state.stats.carromPlayed}", style = MaterialTheme.typography.labelSmall)
                        Text("Chess: ${state.stats.chessWins}/${state.stats.chessPlayed}", style = MaterialTheme.typography.labelSmall)
                        Text("16 Guti: ${state.stats.sixteenGutiWins}/${state.stats.sixteenGutiPlayed}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Match History Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Match History & Replays", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.matchHistory.isNotEmpty()) {
                    TextButton(onClick = { showClearHistoryDialog = true }) { Text("Clear All") }
                }
            }
        }

        if (state.matchHistory.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "No completed matches recorded yet. Finish a match in Carrom, Chess, or 16 Guti to view stats and step-by-step replays here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.matchHistory, key = { it.id }) { item ->
                val gName = GameRegistry.findById(item.gameId)?.name ?: item.gameId
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("$gName • ${item.mode}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(item.scoreSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "${dateFmt.format(Date(item.timestamp))} • ${item.movesCount} moves • ${item.durationSeconds}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            if (item.replayData.isNotBlank()) {
                                IconButton(onClick = { replayMatch = item }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "View match replay", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            IconButton(onClick = { viewModel.deleteHistoryItem(item.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete record")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showNewProfileDialog) {
        AlertDialog(
            onDismissRequest = { showNewProfileDialog = false },
            title = { Text("New Local Profile") },
            text = {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("Player Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createProfile(newProfileName)
                    newProfileName = ""
                    showNewProfileDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewProfileDialog = false }) { Text("Cancel") } }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear All Match History?") },
            text = { Text("This deletes saved match records and replays from local storage. Profiles and unlocked achievements remain safe.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.clearHistory()
                    showClearHistoryDialog = false
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") } }
        )
    }

    // Step-by-step Match Replay Dialog
    replayMatch?.let { rec ->
        val steps = remember(rec.id) {
            rec.replayData.split(Regex("[\\n\\s]+")).filter { it.isNotBlank() }
        }
        var currentStep by remember(rec.id) { mutableIntStateOf(0) }
        AlertDialog(
            onDismissRequest = { replayMatch = null },
            title = { Text("Match Replay (${GameRegistry.findById(rec.gameId)?.name ?: rec.gameId})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(rec.scoreSummary, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Step ${currentStep + 1} of ${steps.size.coerceAtLeast(1)}", style = MaterialTheme.typography.labelMedium)
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = steps.take(currentStep + 1).joinToString("  "),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(
                            onClick = { currentStep = (currentStep - 1).coerceAtLeast(0) },
                            enabled = currentStep > 0
                        ) { Text("Prev") }
                        Button(
                            onClick = { currentStep = (currentStep + 1).coerceAtMost((steps.size - 1).coerceAtLeast(0)) },
                            enabled = currentStep < steps.lastIndex
                        ) { Text("Next") }
                    }
                }
            },
            confirmButton = { Button(onClick = { replayMatch = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun StatMiniColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SettingsScreen(
    state: PrachurjoAppState,
    viewModel: PrachurjoViewModel,
    onOpenStudio: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAboutDialog by remember { mutableStateOf(false) }

    // Android Storage Access Framework (zero storage permissions!) for local JSON Backup & Restore
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    viewModel.showMessage("Local backup exported cleanly.")
                }.onFailure { viewModel.showMessage("Export failed: ${it.message}") }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    viewModel.importBackupJson(raw)
                }.onFailure { viewModel.showMessage("Import failed: ${it.message}") }
            }
        }
    }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Settings & Control Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        // Language & Theme
        item {
            SettingsGroupCard("Appearance & Language") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Active Theme", style = MaterialTheme.typography.titleSmall)
                        Text(state.activeTheme.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedButton(onClick = onOpenStudio) { Text("Change in Studio") }
                }
                Text("App Language", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.prefs.languageCode == "en",
                        onClick = { viewModel.updatePrefs { it.copy(languageCode = "en") } },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = state.prefs.languageCode == "bn",
                        onClick = { viewModel.updatePrefs { it.copy(languageCode = "bn") } },
                        label = { Text("বাংলা (Bangla)") }
                    )
                }
            }
        }

        // Audio & Haptics
        item {
            SettingsGroupCard("Audio, Haptics & Motion") {
                SettingSwitch("Master Sound", state.prefs.masterSoundEnabled) { on -> viewModel.updatePrefs { it.copy(masterSoundEnabled = on) } }
                SettingSwitch("Haptic Feedback", state.prefs.hapticsEnabled) { on -> viewModel.updatePrefs { it.copy(hapticsEnabled = on) } }
                SettingSwitch("Vibration", state.prefs.vibrationEnabled) { on -> viewModel.updatePrefs { it.copy(vibrationEnabled = on) } }
                SettingSwitch("UI & Piece Animations", state.prefs.animationEnabled) { on -> viewModel.updatePrefs { it.copy(animationEnabled = on) } }
                SettingSwitch("Reduced Motion", state.prefs.reducedMotion) { on -> viewModel.updatePrefs { it.copy(reducedMotion = on) } }
                Text("SFX Volume: ${(state.prefs.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                Slider(value = state.prefs.sfxVolume, onValueChange = { v -> viewModel.updatePrefs { it.copy(sfxVolume = v) } })
            }
        }

        // Graphics & Battery
        item {
            SettingsGroupCard("Graphics & Battery") {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GraphicsQuality.entries.forEach { q ->
                        FilterChip(
                            selected = state.prefs.graphicsQuality == q,
                            onClick = { viewModel.updatePrefs { it.copy(graphicsQuality = q) } },
                            label = { Text(q.label) }
                        )
                    }
                }
                SettingSwitch("Battery Saver (Reduces Shadows & Blur)", state.prefs.batterySaver) { on ->
                    viewModel.updatePrefs { it.copy(batterySaver = on) }
                }
            }
        }

        // Offline Data, Backup & Restore
        item {
            SettingsGroupCard("Offline Data, Backup & Storage") {
                Text(
                    text = "Stored locally: ${state.profiles.size} profile(s), ${state.matchHistory.size} match(es), ${state.customPresets.size} custom preset(s), ${state.tournaments.size} tournament(s).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { exportLauncher.launch("prachurjo-games-backup.json") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup JSON")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { viewModel.resetCustomization() }) { Text("Reset Studio Defaults") }
                    TextButton(onClick = { viewModel.clearHistory() }) { Text("Clear Match History") }
                }
            }
        }

        // About & Offline Privacy
        item {
            SettingsGroupCard("About Prachurjo Games & Privacy") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_logo),
                        contentDescription = "Prachurjo Games",
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text("Prachurjo Games v1.0.0", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Developer: Prachurjo Sorkar Porosh", style = MaterialTheme.typography.bodySmall)
                        Text("Play Beyond Imagination.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                    Text(
                        text = "100% Offline & Private: No accounts, no internet permission, no ads, no trackers. All ${SoundEngine.soundLibrary.size} sound cues are generated locally via original procedural synthesis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { showAboutDialog = true }) { Text("View Asset & Engine Inventory") }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Prachurjo Games — Architecture & Licenses") },
            text = {
                Text(
                    "App ID: pro.prachurjo.games\nVersion: 1.0.0\nDeveloper: Prachurjo Sorkar Porosh\n\n" +
                        "• Carrom Physics & AI: Original deterministic Kotlin circle-collision engine.\n" +
                        "• Chess Rules & AI: Original FIDE rules engine & Negamax Alpha-Beta solver.\n" +
                        "• 16 Guti (Sholo Guti): Original 37-point board graph & alpha-beta engine.\n" +
                        "• Audio: 108 original offline procedurally synthesized PCM sound cues.\n" +
                        "• Fonts: Space Grotesk, Plus Jakarta Sans, JetBrains Mono (SIL OFL)."
                )
            },
            confirmButton = { Button(onClick = { showAboutDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.AchievementEntity
import com.example.core.database.TournamentEntity
import com.example.core.registry.GameRegistry
import com.example.games.chess.engine.ChessPuzzles
import com.example.ui.PrachurjoAppState
import com.example.ui.PrachurjoViewModel
import java.util.Calendar

@Composable
fun AwardsScreen(
    state: PrachurjoAppState,
    viewModel: PrachurjoViewModel,
    onLaunchChessPuzzle: (puzzleIndex: Int) -> Unit,
    onLaunchGame: (gameId: String, modeHint: String?) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Achievements, 1=Tournaments, 2=Daily Challenge
    var showCreateTournament by remember { mutableStateOf(false) }

    val unlockedCount = state.achievements.count { it.unlocked }
    val totalCount = state.achievements.size.coerceAtLeast(1)

    // Deterministic device-local date index for offline Daily Challenge (zero server calls!)
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyPuzzleIdx = dayOfYear % ChessPuzzles.all.size
    val dailyPuzzle = ChessPuzzles.all[dailyPuzzleIdx]
    val dailyKey = "daily_${Calendar.getInstance().get(Calendar.YEAR)}_$dayOfYear"
    val dailyDone = dailyKey in state.prefs.completedDailyChallenges

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("awards_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Awards & Arena", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Verified milestones, offline tournaments, and bundled daily puzzles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("Achievements") })
                FilterChip(selected = selectedTab == 1, onClick = { selectedTab = 1 }, label = { Text("Tournaments") })
                FilterChip(selected = selectedTab == 2, onClick = { selectedTab = 2 }, label = { Text("Daily") })
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Milestone Progress", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("$unlockedCount / $totalCount Unlocked", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { unlockedCount.toFloat() / totalCount.toFloat() },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = "Achievements unlock strictly from verified gameplay events.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                items(state.achievements, key = { it.code }) { ach ->
                    AchievementRowCard(ach)
                }
            }

            1 -> {
                item {
                    Button(
                        onClick = { showCreateTournament = true },
                        modifier = Modifier.fillMaxWidth().testTag("create_tournament_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("New 4-Player Local Tournament")
                    }
                }
                if (state.tournaments.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("No Active Tournaments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Create a local 4-player knockout cup for Carrom, Chess, or 16 Guti, play each bracket match on this device, and crown a champion!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.tournaments, key = { it.id }) { tour ->
                        TournamentBracketCard(
                            tournament = tour,
                            onPlayMatch = { onLaunchGame(tour.gameId, "LOCAL_2P") },
                            onPickWinner = { matchIdx, winner ->
                                viewModel.recordTournamentMatchWinner(tour, matchIdx, winner)
                            },
                            onDelete = { viewModel.deleteTournament(tour) }
                        )
                    }
                }
            }

            2 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Column {
                                    Text("Today's Offline Tactical Challenge", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Bundled locally • Rotates by device date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                text = "Chess Puzzle: ${dailyPuzzle.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(dailyPuzzle.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onLaunchChessPuzzle(dailyPuzzleIdx) },
                                    modifier = Modifier.weight(1f).testTag("launch_daily_puzzle_btn")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (dailyDone) "Replay Puzzle" else "Solve Puzzle")
                                }
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("All 10 Bundled Chess Practice Puzzles", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            ChessPuzzles.all.forEachIndexed { idx, pz ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}. ${pz.title}", style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { onLaunchChessPuzzle(idx) }) { Text("Solve") }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCreateTournament) {
        CreateTournamentDialog(
            onDismiss = { showCreateTournament = false },
            onCreate = { name, gameId, players ->
                viewModel.createLocalTournament(name, gameId, players)
                showCreateTournament = false
            }
        )
    }
}

@Composable
private fun AchievementRowCard(ach: AchievementEntity) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (ach.unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (ach.unlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (ach.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (ach.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(ach.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (ach.unlocked) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = Color(0xFF16A34A))
            }
        }
    }
}

@Composable
private fun TournamentBracketCard(
    tournament: TournamentEntity,
    onPlayMatch: () -> Unit,
    onPickWinner: (matchIdx: Int, winnerName: String) -> Unit,
    onDelete: () -> Unit
) {
    val slots = tournament.matchesJson.split("|")
    val matchLabels = listOf("Semifinal 1", "Semifinal 2", "Grand Final")
    val gameName = GameRegistry.findById(tournament.gameId)?.name ?: tournament.gameId

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(tournament.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("$gameName • Round ${tournament.currentRound}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete tournament")
                }
            }

            if (tournament.championName.isNotBlank()) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFEF3C7)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFB45309))
                        Spacer(Modifier.width(8.dp))
                        Text("Champion: ${tournament.championName}", fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                    }
                }
            }

            slots.take(3).forEachIndexed { idx, raw ->
                val parts = raw.split(",")
                val pA = parts.getOrElse(0) { "" }
                val pB = parts.getOrElse(1) { "" }
                val winner = parts.getOrElse(2) { "" }

                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(matchLabels[idx], style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            if (winner.isNotBlank()) {
                                Text("Winner: $winner", style = MaterialTheme.typography.labelSmall, color = Color(0xFF16A34A))
                            }
                        }
                        if (pA.isNotBlank() && pB.isNotBlank()) {
                            Text("$pA vs $pB", style = MaterialTheme.typography.bodyMedium)
                            if (winner.isBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = onPlayMatch, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                        Text("Play Board")
                                    }
                                    TextButton(onClick = { onPickWinner(idx, pA) }) { Text("$pA Won") }
                                    TextButton(onClick = { onPickWinner(idx, pB) }) { Text("$pB Won") }
                                }
                            }
                        } else {
                            Text("Awaiting semifinal winners…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTournamentDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, gameId: String, players: List<String>) -> Unit
) {
    var cupName by remember { mutableStateOf("Prachurjo Weekend Cup") }
    var selectedGame by remember { mutableStateOf(GameRegistry.GAME_CARROM) }
    var p1 by remember { mutableStateOf("Player 1") }
    var p2 by remember { mutableStateOf("Player 2") }
    var p3 by remember { mutableStateOf("Player 3") }
    var p4 by remember { mutableStateOf("Player 4") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create 4-Player Local Cup") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = cupName, onValueChange = { cupName = it }, label = { Text("Tournament Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameRegistry.playableGames.forEach { g ->
                        FilterChip(selected = selectedGame == g.id, onClick = { selectedGame = g.id }, label = { Text(g.name) })
                    }
                }
                OutlinedTextField(value = p1, onValueChange = { p1 = it }, label = { Text("Player 1") }, singleLine = true)
                OutlinedTextField(value = p2, onValueChange = { p2 = it }, label = { Text("Player 2") }, singleLine = true)
                OutlinedTextField(value = p3, onValueChange = { p3 = it }, label = { Text("Player 3") }, singleLine = true)
                OutlinedTextField(value = p4, onValueChange = { p4 = it }, label = { Text("Player 4") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(cupName, selectedGame, listOf(p1, p2, p3, p4)) }) { Text("Create Bracket") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

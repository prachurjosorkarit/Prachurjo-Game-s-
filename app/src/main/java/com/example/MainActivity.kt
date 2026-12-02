package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.AppLocalization
import com.example.core.i18n.LocalAppStrings
import com.example.core.registry.GameRegistry
import com.example.games.carrom.engine.CarromMode
import com.example.games.carrom.ui.CarromScreen
import com.example.games.chess.engine.ChessMode
import com.example.games.chess.ui.ChessScreen
import com.example.games.sixteenguti.engine.SixteenGutiMode
import com.example.games.sixteenguti.ui.SixteenGutiScreen
import com.example.ui.PrachurjoViewModel
import com.example.ui.screens.AwardsScreen
import com.example.ui.screens.GamesLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.PrachurjoGamesTheme
import kotlinx.coroutines.delay
import java.util.Calendar

private enum class MainTab(
    val testTagId: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("nav_tab_home", Icons.Rounded.Home, Icons.Outlined.Home),
    GAMES("nav_tab_games", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    STUDIO("nav_tab_studio", Icons.Rounded.Palette, Icons.Outlined.Palette),
    AWARDS("nav_tab_awards", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("nav_tab_profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

private sealed interface ActiveDestination {
    data object MainTabs : ActiveDestination
    data object Settings : ActiveDestination
    data class Carrom(val mode: CarromMode) : ActiveDestination
    data class Chess(val mode: ChessMode, val fen: String? = null, val puzzleIndex: Int = 0) : ActiveDestination
    data class SixteenGuti(val mode: SixteenGutiMode, val payload: String? = null) : ActiveDestination
}

class MainActivity : ComponentActivity() {

    private val viewModel: PrachurjoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrachurjoGamesApp(viewModel = viewModel)
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.soundEngine.onPause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.soundEngine.onResume()
    }
}

@Composable
fun PrachurjoGamesApp(viewModel: PrachurjoViewModel) {
    val state by viewModel.appState.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var destination by remember { mutableStateOf<ActiveDestination>(ActiveDestination.MainTabs) }
    var showSplash by remember { mutableStateOf(true) }

    val localizedStrings = remember(state.prefs.languageCode) {
        AppLocalization.forCode(state.prefs.languageCode)
    }

    LaunchedEffect(Unit) {
        delay(850L)
        showSplash = false
    }

    LaunchedEffect(toastMsg) {
        val m = toastMsg
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearToast()
        }
    }

    fun launchGame(gameId: String, modeHint: String?, resumePayload: String?) {
        viewModel.soundEngine.play("ui_card_open")
        when (gameId) {
            GameRegistry.GAME_CARROM -> {
                val cMode = when (modeHint) {
                    "LOCAL_2P", "Local 2P" -> CarromMode.LOCAL_2P
                    "LOCAL_4P", "Local 4P (2v2)" -> CarromMode.LOCAL_4P
                    "PRACTICE", "Practice" -> CarromMode.PRACTICE
                    else -> CarromMode.VS_AI
                }
                destination = ActiveDestination.Carrom(cMode)
            }
            GameRegistry.GAME_CHESS -> {
                val chMode = when (modeHint) {
                    "LOCAL_2P", "Local 2P" -> ChessMode.LOCAL_2P
                    "PRACTICE", "Practice" -> ChessMode.PRACTICE
                    "PUZZLES", "Tactical Puzzles" -> ChessMode.PUZZLES
                    else -> ChessMode.VS_AI
                }
                destination = ActiveDestination.Chess(mode = chMode, fen = resumePayload)
            }
            GameRegistry.GAME_SIXTEEN_GUTI -> {
                val gMode = when (modeHint) {
                    "LOCAL_2P", "Local 2P" -> SixteenGutiMode.LOCAL_2P
                    "PRACTICE", "Practice" -> SixteenGutiMode.PRACTICE
                    else -> SixteenGutiMode.VS_AI
                }
                destination = ActiveDestination.SixteenGuti(mode = gMode, payload = resumePayload)
            }
        }
    }

    PrachurjoGamesTheme(themePreset = state.activeTheme) {
        CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (val dest = destination) {
                    is ActiveDestination.MainTabs -> {
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val isSel = selectedTab == tab
                                        val label = when (tab) {
                                            MainTab.HOME -> localizedStrings.navHome
                                            MainTab.GAMES -> localizedStrings.navGames
                                            MainTab.STUDIO -> localizedStrings.navStudio
                                            MainTab.AWARDS -> localizedStrings.navAwards
                                            MainTab.PROFILE -> localizedStrings.navProfile
                                        }
                                        NavigationBarItem(
                                            selected = isSel,
                                            onClick = {
                                                selectedTab = tab
                                                viewModel.soundEngine.play("ui_tab")
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSel) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            },
                                            label = { Text(label, maxLines = 1) },
                                            modifier = Modifier.testTag(tab.testTagId)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (selectedTab) {
                                    MainTab.HOME -> HomeScreen(
                                        state = state,
                                        onLaunchGame = ::launchGame,
                                        onToggleFavorite = { viewModel.toggleFavoriteGame(it) },
                                        onOpenStudio = { selectedTab = MainTab.STUDIO },
                                        onOpenAwards = { selectedTab = MainTab.AWARDS },
                                        onOpenSettings = { destination = ActiveDestination.Settings }
                                    )
                                    MainTab.GAMES -> GamesLibraryScreen(
                                        state = state,
                                        onLaunchGame = ::launchGame,
                                        onToggleFavorite = { viewModel.toggleFavoriteGame(it) }
                                    )
                                    MainTab.STUDIO -> StudioScreen(
                                        state = state,
                                        viewModel = viewModel
                                    )
                                    MainTab.AWARDS -> AwardsScreen(
                                        state = state,
                                        viewModel = viewModel,
                                        onLaunchChessPuzzle = { idx ->
                                            destination = ActiveDestination.Chess(mode = ChessMode.PUZZLES, puzzleIndex = idx)
                                        },
                                        onLaunchGame = { id, m -> launchGame(id, m, null) }
                                    )
                                    MainTab.PROFILE -> ProfileScreen(
                                        state = state,
                                        viewModel = viewModel,
                                        onOpenSettings = { destination = ActiveDestination.Settings }
                                    )
                                }
                            }
                        }
                    }

                    is ActiveDestination.Settings -> SettingsScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpenStudio = {
                            destination = ActiveDestination.MainTabs
                            selectedTab = MainTab.STUDIO
                        },
                        onBack = { destination = ActiveDestination.MainTabs }
                    )

                    is ActiveDestination.Carrom -> CarromScreen(
                        initialMode = dest.mode,
                        prefs = state.prefs,
                        soundEngine = viewModel.soundEngine,
                        playerName = state.activeProfile?.name ?: "Player 1",
                        onMatchFinished = { mode, res, score, shots, dur, replay ->
                            viewModel.recordMatchResult(GameRegistry.GAME_CARROM, mode, res, score, shots, dur, replay)
                        },
                        onQueenCovered = { viewModel.unlockAchievement("carrom_queen_cover") },
                        onSaveSession = { mode, diff, sum, payload ->
                            viewModel.saveSession(GameRegistry.GAME_CARROM, mode, diff, sum, payload)
                        },
                        onBack = { destination = ActiveDestination.MainTabs }
                    )

                    is ActiveDestination.Chess -> ChessScreen(
                        initialMode = dest.mode,
                        initialFen = dest.fen,
                        initialPuzzleIndex = dest.puzzleIndex,
                        prefs = state.prefs,
                        soundEngine = viewModel.soundEngine,
                        playerName = state.activeProfile?.name ?: "White",
                        onMatchFinished = { mode, res, score, moves, dur, replay ->
                            viewModel.recordMatchResult(GameRegistry.GAME_CHESS, mode, res, score, moves, dur, replay)
                        },
                        onCastlePerformed = { viewModel.unlockAchievement("chess_castler") },
                        onPuzzleSolved = { _ ->
                            viewModel.unlockAchievement("chess_puzzle_solver")
                            val dayKey = "daily_${Calendar.getInstance().get(Calendar.YEAR)}_${Calendar.getInstance().get(Calendar.DAY_OF_YEAR)}"
                            viewModel.markDailyChallengeComplete(dayKey)
                        },
                        onSaveSession = { mode, diff, sum, fen ->
                            viewModel.saveSession(GameRegistry.GAME_CHESS, mode, diff, sum, fen)
                        },
                        onBack = { destination = ActiveDestination.MainTabs }
                    )

                    is ActiveDestination.SixteenGuti -> SixteenGutiScreen(
                        initialMode = dest.mode,
                        initialPayload = dest.payload,
                        prefs = state.prefs,
                        soundEngine = viewModel.soundEngine,
                        playerName = state.activeProfile?.name ?: "Player 1",
                        onMatchFinished = { mode, res, score, moves, dur, replay ->
                            viewModel.recordMatchResult(GameRegistry.GAME_SIXTEEN_GUTI, mode, res, score, moves, dur, replay)
                        },
                        onMultiJumpAchieved = { viewModel.unlockAchievement("guti_chain") },
                        onSaveSession = { mode, diff, sum, payload ->
                            viewModel.saveSession(GameRegistry.GAME_SIXTEEN_GUTI, mode, diff, sum, payload)
                        },
                        onBack = { destination = ActiveDestination.MainTabs }
                    )
                }

                // Branded Premium White Splash Screen Overlay
                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_launcher_logo),
                                contentDescription = "Prachurjo Games Emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(26.dp))
                            )
                            Text(
                                text = "Prachurjo Games",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Play Beyond Imagination.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text = "by Prachurjo Sorkar Porosh • v1.0.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

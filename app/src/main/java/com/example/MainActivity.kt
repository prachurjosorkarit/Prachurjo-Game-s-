package com.example

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.carrom.data.CarromCareerRepository
import com.example.carrom.engine.CarromSoundEngine
import com.example.carrom.model.AiDifficulty
import com.example.carrom.model.BannerTone
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromCatalog
import com.example.carrom.model.CarromProgressionCatalog
import com.example.carrom.ui.components.AnimatedParlorBackdrop
import com.example.carrom.ui.components.AvatarPickerDialog
import com.example.carrom.ui.components.CarromTopNotificationBanner
import com.example.carrom.ui.components.DailyMissionsDialog
import com.example.carrom.ui.components.FloatingGlassNavBar
import com.example.carrom.ui.components.FloatingNavItem
import com.example.carrom.ui.components.LuckySpinWheelDialog
import com.example.carrom.ui.components.RedeemCodeDialog
import com.example.carrom.ui.screens.EquipmentVaultScreen
import com.example.carrom.ui.screens.LobbyScreen
import com.example.carrom.ui.screens.MatchArenaScreen
import com.example.carrom.ui.screens.ProfileSettingsScreen
import com.example.carrom.ui.screens.TournamentsScreen
import com.example.carrom.ui.theme.CarromProTheme
import com.example.carrom.ui.theme.clubBackground
import com.example.carrom.viewmodel.CarromViewModel
import com.example.games.arcade.ArcadeCatalog
import com.example.games.arcade.ArcadeGameHostScreen
import com.example.games.arcade.ArcadeHubScreen
import com.example.games.chess.RoyalChessScreen
import com.example.games.classic.CheckersProScreen
import com.example.games.classic.ConnectFourProScreen
import com.example.games.classic.OfflineBonusGame
import com.example.games.ludo.LudoRoyalFullScreen
import com.example.games.shologuti.SholoGutiProScreen
import com.example.games.snakes.SnakesLaddersProScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: CarromViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = CarromCareerRepository(applicationContext)
                val sound = CarromSoundEngine(applicationContext)
                return CarromViewModel(repo, sound) as T
            }
        }
        viewModel = ViewModelProvider(this, factory)[CarromViewModel::class.java]

        setContent {
            val career by viewModel.career.collectAsStateWithLifecycle()

            // Respect user's Screen Orientation preference
            val context = LocalContext.current
            LaunchedEffect(career.orientationMode) {
                val act = context as? Activity ?: return@LaunchedEffect
                act.requestedOrientation = when (career.orientationMode) {
                    "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    "landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }

            CarromProTheme(themeId = career.appThemeId, themeMode = career.themeMode) {
                CarromProApp(viewModel = viewModel, career = career)
            }
        }
    }
}

@Composable
fun CarromProApp(
    viewModel: CarromViewModel,
    career: CareerProfile,
) {
    val match by viewModel.match.collectAsStateWithLifecycle()
    val notification by viewModel.notification.collectAsStateWithLifecycle()

    var showOpeningLoader by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(650L)
        showOpeningLoader = false
    }

    var selectedTabIdx by rememberSaveable { mutableIntStateOf(0) }
    var activeBonusGameName by rememberSaveable { mutableStateOf<String?>(null) }
    val activeBonusGame = remember(activeBonusGameName) {
        activeBonusGameName?.let { name -> OfflineBonusGame.entries.firstOrNull { it.name == name } }
    }
    var activeArcadeGameId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeArcadeGame = remember(activeArcadeGameId) {
        activeArcadeGameId?.let { id -> ArcadeCatalog.games.firstOrNull { it.id == id } }
    }

    var showRedeemDialog by rememberSaveable { mutableStateOf(false) }
    var showLuckySpinDialog by rememberSaveable { mutableStateOf(false) }
    var showDailyMissionsDialog by rememberSaveable { mutableStateOf(false) }
    var showAvatarPicker by rememberSaveable { mutableStateOf(false) }

    // Zero-permission Android Photo Picker for Offline Gallery Avatar Upload
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.saveGalleryAvatar(uri)
            showAvatarPicker = false
        }
    }

    val claimableMissionsCount = remember(career) {
        CarromProgressionCatalog.dailyMissions.count { m ->
            m.id !in career.claimedDailyMissions && m.progressSelector(career) >= m.target
        }
    }

    val equippedBg = remember(career.equippedBackgroundId) {
        CarromCatalog.backgroundById(career.equippedBackgroundId)
    }

    val isBn = career.isBangla
    val navItems = remember(isBn) {
        listOf(
            FloatingNavItem(
                id = "home",
                label = if (isBn) "হোম" else "Home",
                selectedIcon = Icons.Filled.SportsEsports,
                unselectedIcon = Icons.Outlined.SportsEsports,
                testTag = "nav_home",
                longPressHint = "Ludo Royal, Royal Chess, Carrom Pro & All Modes",
            ),
            FloatingNavItem(
                id = "arcade",
                label = if (isBn) "১১২ গেম" else "100+ Games",
                selectedIcon = Icons.Filled.Apps,
                unselectedIcon = Icons.Outlined.Apps,
                testTag = "nav_arcade",
                longPressHint = "112 Playable Offline Arcade & Board Games Hub",
            ),
            FloatingNavItem(
                id = "cups",
                label = if (isBn) "কাপ" else "Cups",
                selectedIcon = Icons.Filled.EmojiEvents,
                unselectedIcon = Icons.Outlined.EmojiEvents,
                testTag = "nav_cups",
                longPressHint = "6 Offline Tournament Formats & Championships",
            ),
            FloatingNavItem(
                id = "vault",
                label = if (isBn) "ভল্ট" else "Vault",
                selectedIcon = Icons.Filled.Storefront,
                unselectedIcon = Icons.Outlined.Storefront,
                testTag = "nav_vault",
                longPressHint = "32+ Boards, 52+ Strikers, 204 Coins, Trails & Backgrounds",
            ),
            FloatingNavItem(
                id = "profile",
                label = if (isBn) "সেটিংস" else "Profile",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile",
                longPressHint = "Profile, Gallery Avatar, Settings & About Developer",
            ),
        )
    }

    Box(modifier = Modifier.fillMaxSize().clubBackground()) {
        // Equipped Parlor Background Wallpaper / Gradient
        if (equippedBg.drawableRes != null) {
            Image(
                painter = painterResource(id = equippedBg.drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.24f,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                equippedBg.topColor.copy(alpha = 0.65f),
                                equippedBg.midColor.copy(alpha = 0.55f),
                                equippedBg.bottomColor.copy(alpha = 0.72f),
                            )
                        )
                    ),
            )
        }

        if (!career.batterySaverEnabled) {
            AnimatedParlorBackdrop(modifier = Modifier.fillMaxSize())
        }

        // Main Routing: Active Carrom Match -> Active Bonus Game (Chess/Ludo/Checkers/Connect4) -> Home Shell
        when {
            match.isActive -> {
                MatchArenaScreen(
                    match = match,
                    career = career,
                    onMoveStriker = viewModel::moveStrikerOnBaseline,
                    onAimDrag = viewModel::updateAimDrag,
                    onAimRelease = viewModel::releaseAimAndShoot,
                    onAimCancel = viewModel::cancelAim,
                    onAimTowardPoint = viewModel::aimTowardBoardPoint,
                    onSetShotPower = viewModel::setShotPower,
                    onToggleSound = viewModel::setSoundEnabled,
                    onToggleTabletopFlip = viewModel::toggleTabletopFlip,
                    onReRackPractice = viewModel::reRackPracticeBoard,
                    onSendEmote = viewModel::sendQuickEmote,
                    onRematch = viewModel::rematchCurrentMode,
                    onExitToLobby = viewModel::exitMatchToLobby,
                    onTogglePause = viewModel::togglePause,
                    onReplayShot = viewModel::replayLastShot,
                    onSaveAndExit = viewModel::saveAndExitMatch,
                )
            }

            activeBonusGame == OfflineBonusGame.ROYAL_CHESS -> {
                RoyalChessScreen(
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlayMoveSound = viewModel::playBoardClickSound,
                    onPlayCaptureSound = viewModel::playBoardCaptureSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward("Royal Chess", won, coins, diamonds, xp)
                    },
                    onBack = { activeBonusGameName = null },
                )
            }

            activeBonusGame == OfflineBonusGame.LUDO_ROYAL -> {
                LudoRoyalFullScreen(
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlaySound = viewModel::playBoardClickSound,
                    onPlayCapture = viewModel::playBoardCaptureSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward("Ludo Royal", won, coins, diamonds, xp)
                    },
                    onBack = { activeBonusGameName = null },
                )
            }

            activeBonusGame == OfflineBonusGame.SHOLO_GUTI -> {
                SholoGutiProScreen(
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlaySound = viewModel::playBoardClickSound,
                    onPlayCapture = viewModel::playBoardCaptureSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward("Sholo Guti", won, coins, diamonds, xp)
                    },
                    onBack = { activeBonusGameName = null },
                )
            }

            activeBonusGame == OfflineBonusGame.SNAKES_LADDERS -> {
                SnakesLaddersProScreen(
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlaySound = viewModel::playBoardClickSound,
                    onPlayCapture = viewModel::playBoardCaptureSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward("Snakes & Ladders", won, coins, diamonds, xp)
                    },
                    onBack = { activeBonusGameName = null },
                )
            }

            activeBonusGame == OfflineBonusGame.CHECKERS_PRO -> {
                CheckersProScreen(
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlaySound = viewModel::playBoardClickSound,
                    onPlayCapture = viewModel::playBoardCaptureSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward("Checkers Pro", won, coins, diamonds, xp)
                    },
                    onBack = { activeBonusGameName = null },
                )
            }

            activeBonusGame == OfflineBonusGame.CONNECT_FOUR -> {
                ConnectFourProScreen(
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlaySound = viewModel::playBoardClickSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward("Connect Four", won, coins, diamonds, xp)
                    },
                    onBack = { activeBonusGameName = null },
                )
            }

            activeArcadeGame != null -> {
                ArcadeGameHostScreen(
                    spec = activeArcadeGame,
                    playerName = career.playerName,
                    isBangla = isBn,
                    onPlaySound = viewModel::playBoardClickSound,
                    onGameFinished = { won, coins, diamonds, xp ->
                        viewModel.recordBonusGameReward(activeArcadeGame.title, won, coins, diamonds, xp)
                    },
                    onBack = { activeArcadeGameId = null },
                )
            }

            else -> {
                Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                    AnimatedContent(
                        targetState = selectedTabIdx,
                        transitionSpec = {
                            val dir = if (targetState >= initialState) 1 else -1
                            (slideInHorizontally(tween(240)) { dir * it / 6 } + fadeIn(tween(220)) + scaleIn(tween(240), initialScale = 0.98f))
                                .togetherWith(slideOutHorizontally(tween(200)) { -dir * it / 8 } + fadeOut(tween(180)))
                        },
                        label = "carrom_tabs",
                        modifier = Modifier.fillMaxSize(),
                    ) { tab ->
                        when (tab) {
                            0 -> LobbyScreen(
                                career = career,
                                canClaimDailyBonus = viewModel.canClaimDailyBonus(),
                                freeSpinsLeft = viewModel.remainingFreeSpinsToday(),
                                claimableMissionsCount = claimableMissionsCount,
                                onClaimDailyBonus = viewModel::claimDailyBonus,
                                onOpenLuckySpin = { showLuckySpinDialog = true },
                                onOpenDailyMissions = { showDailyMissionsDialog = true },
                                onOpenRedeemCodes = { showRedeemDialog = true },
                                onOpenAvatarPicker = { showAvatarPicker = true },
                                onCycleTheme = viewModel::cycleAppTheme,
                                onResumeSavedMatch = viewModel::resumeSavedMatch,
                                onStartClassic = viewModel::startClassicMatch,
                                onStartFreestyle = viewModel::startFreestyleMatch,
                                onStartDiscPool = viewModel::startDiscPoolMatch,
                                onStartPointMode = viewModel::startPointModeMatch,
                                onStartTimeAttack = viewModel::startTimeAttackMatch,
                                onStartTargetChallenge = { viewModel.startTargetChallenge() },
                                onStartTrickShot = viewModel::startTrickShotChallenge,
                                onStartPractice = viewModel::startPracticeMatch,
                                onStartQueenChallenge = viewModel::startQueenChallenge,
                                onStartSurvival = viewModel::startSurvivalMatch,
                                onStartCareerStage = viewModel::startCareerStage,
                                onStartCustomMatch = viewModel::startCustomMatch,
                                onStartGoldenShot = viewModel::startGoldenShotMatch,
                                onStartTwoPlayer = viewModel::startTwoPlayerMatch,
                                onStartPassAndPlay = viewModel::startPassAndPlayMatch,
                                onStartThreePlayer = viewModel::startThreePlayerMatch,
                                onStartFourPlayer = viewModel::startFourPlayerMatch,
                                onStartAiVsAi = viewModel::startAiVsAiMatch,
                                onStartTournamentCup = viewModel::startOrContinueTournament,
                                onPurchaseShopBundle = { bundleId -> viewModel.purchaseShopBundle(bundleId) },
                                onClaimAchievement = viewModel::claimAchievement,
                                onOpenTournaments = { selectedTabIdx = 2 },
                                onOpenVault = { selectedTabIdx = 3 },
                                onOpenProfileSettings = { selectedTabIdx = 4 },
                                onOpenBonusGame = { game -> activeBonusGameName = game.name },
                                onOpenArcadeHub = { selectedTabIdx = 1 },
                                onOpenArcadeGame = { spec -> activeArcadeGameId = spec.id },
                            )

                            1 -> ArcadeHubScreen(
                                isBangla = isBn,
                                onLaunchCarrom = { viewModel.startClassicMatch(AiDifficulty.MEDIUM) },
                                onLaunchBonusGame = { game -> activeBonusGameName = game.name },
                                onLaunchArcadeGame = { spec -> activeArcadeGameId = spec.id },
                            )

                            2 -> TournamentsScreen(
                                career = career,
                                onStartOrContinueCup = viewModel::startOrContinueTournament,
                            )

                            3 -> EquipmentVaultScreen(
                                career = career,
                                onBuyOrEquipBoard = viewModel::buyOrEquipBoard,
                                onBuyOrEquipStriker = viewModel::buyOrEquipStriker,
                                onUpgradeStriker = { id -> viewModel.upgradeStriker(id) },
                                onBuyOrEquipPuckSet = viewModel::buyOrEquipPuckSet,
                                onBuyOrEquipTrail = viewModel::buyOrEquipTrail,
                                onBuyOrEquipBackground = viewModel::buyOrEquipBackground,
                                onUpdateCustomBoardColors = viewModel::updateCustomBoardColors,
                            )

                            else -> ProfileSettingsScreen(
                                career = career,
                                onUpdatePlayerName = viewModel::setPlayerName,
                                onOpenAvatarPicker = { showAvatarPicker = true },
                                onSelectTheme = viewModel::setAppTheme,
                                onOpenRedeemCodes = { showRedeemDialog = true },
                                onSetLanguage = viewModel::setLanguageCode,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetOrientation = viewModel::setOrientationMode,
                                onToggleSound = viewModel::setSoundEnabled,
                                onToggleMusic = viewModel::setMusicEnabled,
                                onSetMasterVolume = viewModel::setSoundVolume,
                                onSetMusicVolume = viewModel::setMusicVolume,
                                onSetSfxVolume = viewModel::setSfxVolume,
                                onPlaySoundTest = viewModel::playSoundTest,
                                onToggleAimGuide = viewModel::setAimGuideEnabled,
                                onToggleTrajectory = viewModel::setTrajectoryPredictionEnabled,
                                onToggleShotTimer = viewModel::setShotTimerEnabled,
                                onToggleVibration = viewModel::setVibrationEnabled,
                                onToggleHaptics = viewModel::setHapticsEnabled,
                                onToggleAutoReplay = viewModel::setAutoReplayEnabled,
                                onSetGraphicsQuality = viewModel::setGraphicsQuality,
                                onSetTargetFps = viewModel::setTargetFps,
                                onSetShadowQuality = viewModel::setShadowQuality,
                                onSetAnimationQuality = viewModel::setAnimationQuality,
                                onToggleParticles = viewModel::setParticleEffectsEnabled,
                                onToggleLeftHanded = viewModel::setLeftHandedMode,
                                onSetStrikerSensitivity = viewModel::setStrikerSensitivity,
                                onSetAimSensitivity = viewModel::setAimSensitivity,
                                onSetPowerSensitivity = viewModel::setPowerSensitivity,
                                onSetTouchControlStyle = viewModel::setTouchControlStyle,
                                onToggleBatterySaver = viewModel::setBatterySaverEnabled,
                                onToggleLowRamMode = viewModel::setLowRamModeEnabled,
                                onToggleAutoSave = viewModel::setAutoSaveEnabled,
                                onExportBackup = viewModel::exportBackupJson,
                                onImportBackup = viewModel::importBackupJson,
                                onResetStats = viewModel::resetStatistics,
                                onResetSettings = viewModel::resetSettings,
                                onResetCareer = viewModel::resetCareer,
                            )
                        }
                    }

                    FloatingGlassNavBar(
                        items = navItems,
                        selectedIndex = selectedTabIdx,
                        onSelectIndex = { selectedTabIdx = it },
                        onLongPressItem = { item ->
                            viewModel.notify(item.label, item.longPressHint, BannerTone.NEUTRAL)
                        },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }

        // Global Floating Top Notification Banner
        CarromTopNotificationBanner(
            notification = notification,
            onDismiss = viewModel::dismissNotification,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // Avatar Picker Dialog (12 Presets + Gallery Photo Upload)
        if (showAvatarPicker) {
            AvatarPickerDialog(
                career = career,
                onSelectPreset = { id ->
                    viewModel.setAvatarPreset(id)
                    showAvatarPicker = false
                },
                onPickFromGallery = {
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onClearCustomPhoto = {
                    viewModel.clearCustomAvatar()
                    showAvatarPicker = false
                },
                onDismiss = { showAvatarPicker = false },
            )
        }

        if (showRedeemDialog) {
            RedeemCodeDialog(
                career = career,
                onRedeemCode = viewModel::redeemCode,
                onDismiss = { showRedeemDialog = false },
            )
        }

        if (showLuckySpinDialog) {
            LuckySpinWheelDialog(
                career = career,
                freeSpinsLeft = viewModel.remainingFreeSpinsToday(),
                onReserveSpin = viewModel::reserveSpinAndPickSlice,
                onPlayTick = viewModel::playSpinWheelTick,
                onFinalizeReward = viewModel::finalizeSpinReward,
                onDismiss = { showLuckySpinDialog = false },
            )
        }

        if (showDailyMissionsDialog) {
            DailyMissionsDialog(
                career = career,
                onClaimMission = viewModel::claimDailyMission,
                onDismiss = { showDailyMissionsDialog = false },
            )
        }

        // Minimalist Opening Loading Overlay (ONLY App Logo + Clean Loader, zero blank screen or clutter!)
        AnimatedVisibility(
            visible = showOpeningLoader,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(260)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B132B)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.carrom_pro_logo_1795263049873),
                        contentDescription = "Carrom Pro Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(136.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .border(2.dp, Color(0xFFD4AF37), RoundedCornerShape(30.dp)),
                    )
                    Spacer(Modifier.height(26.dp))
                    CircularProgressIndicator(
                        color = Color(0xFFF5C451),
                        trackColor = Color(0x33FFFFFF),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }
}

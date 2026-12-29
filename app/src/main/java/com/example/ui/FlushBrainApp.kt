package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.ClickerCatalog
import com.example.data.LeaderboardRepository
import com.example.data.UserPreferencesRepository
import com.example.ui.components.LevelUpCelebrationDialog
import com.example.ui.components.ProfileEditorBottomSheet
import com.example.ui.components.PullDownControlTray
import com.example.ui.components.RemindersBottomSheet
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.XpBoosterBottomSheet
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SoundboardScreen
import com.example.ui.screens.ThroneScreen
import com.example.ui.screens.WisdomScreen
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintTile
import com.example.viewmodel.FlushBrainTab
import com.example.viewmodel.FlushBrainViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

private data class NavDestination(
    val tab: FlushBrainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navDestinations = listOf(
    NavDestination(
        tab = FlushBrainTab.THRONE,
        labelRes = R.string.nav_throne,
        selectedIcon = Icons.Filled.Chair,
        unselectedIcon = Icons.Outlined.Chair,
        testTag = "nav_tab_throne",
    ),
    NavDestination(
        tab = FlushBrainTab.QUIZ,
        labelRes = R.string.nav_quiz,
        selectedIcon = Icons.Filled.Psychology,
        unselectedIcon = Icons.Outlined.Psychology,
        testTag = "nav_tab_quiz",
    ),
    NavDestination(
        tab = FlushBrainTab.SOUNDFX,
        labelRes = R.string.nav_soundfx,
        selectedIcon = Icons.Filled.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        testTag = "nav_tab_soundfx",
    ),
    NavDestination(
        tab = FlushBrainTab.WISDOM,
        labelRes = R.string.nav_wisdom,
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_tab_wisdom",
    ),
    NavDestination(
        tab = FlushBrainTab.LEADERBOARD,
        labelRes = R.string.nav_leaderboard,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_tab_leaderboard",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlushBrainApp(
    currentUserId: String,
    accountEmail: String?,
    suggestedDisplayName: String,
) {
    val viewModel: FlushBrainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FlushBrainViewModel(
                    appContext = app.applicationContext,
                    prefsRepo = UserPreferencesRepository(app.applicationContext),
                    leaderboardRepo = LeaderboardRepository(db),
                    currentUserId = currentUserId,
                    suggestedDisplayName = suggestedDisplayName,
                )
            }
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val myProfile by viewModel.myProfile.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.persistClickerSnapshot()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var showXpToast by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.recentXpToken) {
        if (uiState.recentXpToken > 0 && uiState.recentXpPopup != null) {
            showXpToast = true
            delay(1300L)
            showXpToast = false
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.level_badge_short,
                                        uiState.levelProgress.level,
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            if (uiState.selectedTab != FlushBrainTab.THRONE) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        text = ClickerCatalog.formatCompact(uiState.flushes),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::openRemindersSheet,
                            modifier = Modifier.testTag("top_reminders_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.preferences.remindersEnabled) {
                                    Icons.Filled.NotificationsActive
                                } else {
                                    Icons.Filled.NotificationsNone
                                },
                                contentDescription = stringResource(R.string.action_reminders),
                                tint = if (uiState.preferences.remindersEnabled) {
                                    MintTile
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                        }
                        IconButton(
                            onClick = viewModel::toggleSound,
                            modifier = Modifier.testTag("toggle_sound_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.preferences.soundEnabled) {
                                    Icons.Filled.VolumeUp
                                } else {
                                    Icons.Filled.VolumeOff
                                },
                                contentDescription = if (uiState.preferences.soundEnabled) {
                                    stringResource(R.string.action_sound_on)
                                } else {
                                    stringResource(R.string.action_sound_off)
                                },
                                tint = if (uiState.preferences.soundEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                            )
                        }
                        IconButton(
                            onClick = viewModel::openSettingsSheet,
                            modifier = Modifier.testTag("top_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = uiState.selectedTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Interactive Pull-Down Tab for XP Booster, Profile, Settings, Reminders & Controls
                        PullDownControlTray(
                            uiState = uiState,
                            myProfile = myProfile,
                            onToggleExpanded = viewModel::togglePullDown,
                            onSetExpanded = viewModel::setPullDownExpanded,
                            onOpenXpBooster = viewModel::openXpBoosterSheet,
                            onOpenProfile = viewModel::openProfileSheet,
                            onOpenLeaderboard = { viewModel.selectTab(FlushBrainTab.LEADERBOARD) },
                            onOpenSettings = viewModel::openSettingsSheet,
                            onOpenReminders = viewModel::openRemindersSheet,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onPullFlushThought = viewModel::pullFlushForThought,
                            onSyncScore = { viewModel.syncScoreToLeaderboard(silent = false) },
                            modifier = Modifier.widthIn(max = 680.dp),
                        )

                        Box(
                            contentAlignment = Alignment.TopCenter,
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                        ) {
                            val screenModifier = Modifier.widthIn(max = 680.dp)
                            when (uiState.selectedTab) {
                                FlushBrainTab.THRONE -> ThroneScreen(
                                    uiState = uiState,
                                    onTapClicker = viewModel::tapToiletClicker,
                                    onBuyUpgrade = viewModel::buyUpgrade,
                                    onSelectUpgradeFilter = viewModel::selectUpgradeFilter,
                                    onPullFlushThought = viewModel::pullFlushForThought,
                                    onToggleTimer = viewModel::toggleThroneTimer,
                                    onResetTimer = viewModel::resetThroneTimer,
                                    onOpenReminders = viewModel::openRemindersSheet,
                                    onOpenXpBooster = viewModel::openXpBoosterSheet,
                                    onDismissOfflineBanner = viewModel::dismissOfflineBanner,
                                    modifier = screenModifier,
                                )

                                FlushBrainTab.QUIZ -> QuizScreen(
                                    quizStage = uiState.quizStage,
                                    completedPackIds = uiState.preferences.completedQuizPackIds,
                                    quizzesCompleted = uiState.preferences.quizzesCompleted,
                                    bestToiletIq = uiState.preferences.bestToiletIq,
                                    hapticsEnabled = uiState.preferences.hapticsEnabled,
                                    onStartPack = viewModel::startQuizPack,
                                    onSelectOption = viewModel::submitQuizAnswer,
                                    onNextQuestion = viewModel::advanceQuizQuestion,
                                    onExitToPacks = viewModel::exitQuizToPackSelection,
                                    modifier = screenModifier,
                                )

                                FlushBrainTab.SOUNDFX -> SoundboardScreen(
                                    activeSound = uiState.activeSound,
                                    soundPulseToken = uiState.soundPulseToken,
                                    soundEnabled = uiState.preferences.soundEnabled,
                                    hapticsEnabled = uiState.preferences.hapticsEnabled,
                                    isChaosRunning = uiState.isChaosRunning,
                                    isRecordingMix = uiState.isRecordingMix,
                                    customMixSlots = uiState.customMixSlots,
                                    isPlayingCustomMix = uiState.isPlayingCustomMix,
                                    onTriggerSound = { viewModel.triggerSoundPad(it) },
                                    onTriggerChaos = viewModel::triggerChaosCombo,
                                    onTriggerMystery = viewModel::triggerMysterySound,
                                    onToggleRecordMix = viewModel::toggleRecordCustomMix,
                                    onPlayCustomMix = viewModel::playCustomMix,
                                    onClearCustomMix = viewModel::clearCustomMix,
                                    modifier = screenModifier,
                                )

                                FlushBrainTab.WISDOM -> WisdomScreen(
                                    selectedCategory = uiState.selectedWisdomCategory,
                                    favoriteIds = uiState.preferences.favoriteWisdomIds,
                                    revealedRiddleIds = uiState.revealedRiddleIds,
                                    tpChallenge = uiState.tpChallenge,
                                    bestTpSeconds = uiState.preferences.bestTpSeconds,
                                    hapticsEnabled = uiState.preferences.hapticsEnabled,
                                    onSelectCategory = viewModel::selectWisdomCategory,
                                    onToggleFavorite = viewModel::toggleFavoriteWisdom,
                                    onToggleRiddle = viewModel::toggleRiddleReveal,
                                    onSelectTpTarget = viewModel::setTpTargetSheets,
                                    onPullTpSheet = viewModel::pullToiletPaperSheet,
                                    onResetTp = viewModel::resetTpChallenge,
                                    modifier = screenModifier,
                                )

                                FlushBrainTab.LEADERBOARD -> LeaderboardScreen(
                                    currentUserId = currentUserId,
                                    leaderboardState = leaderboardState,
                                    myProfile = myProfile,
                                    selectedSort = uiState.leaderboardSort,
                                    currentLevel = uiState.levelProgress.level,
                                    currentTotalXp = uiState.totalXp,
                                    currentLifetimeFlushes = uiState.lifetimeFlushes,
                                    isSyncingScore = uiState.isSyncingScore,
                                    statusMessage = uiState.profileStatusMessage,
                                    onSelectSort = viewModel::selectLeaderboardSort,
                                    onOpenProfileEditor = viewModel::openProfileSheet,
                                    onSyncScore = { viewModel.syncScoreToLeaderboard(silent = false) },
                                    modifier = screenModifier,
                                )
                            }
                        }
                    }
                }

                // Floating "+XP" Celebration Pill
                AnimatedVisibility(
                    visible = showXpToast && uiState.recentXpPopup != null,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp),
                ) {
                    Surface(
                        color = GoldenPlunger,
                        shape = CircleShape,
                        shadowElevation = 6.dp,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(
                                    R.string.xp_gain_pill,
                                    uiState.recentXpPopup ?: 0,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        // Level-Up Celebration Modal
        uiState.levelUpCelebration?.let { celebration ->
            LevelUpCelebrationDialog(
                celebration = celebration,
                onDismiss = viewModel::dismissLevelUpCelebration,
            )
        }

        // Slow XP Booster Clicker Sheet
        if (uiState.showXpBoosterSheet) {
            XpBoosterBottomSheet(
                flushes = uiState.flushes,
                levelProgress = uiState.levelProgress,
                autoXpLevel = uiState.autoXpLevel,
                nextAutoXpCost = uiState.nextAutoXpCost,
                xpBoosterTaps = uiState.xpBoosterTaps,
                xpTapPopups = uiState.xpTapPopups,
                hapticsEnabled = uiState.preferences.hapticsEnabled,
                onTapXp = viewModel::tapXpBooster,
                onBuyAutoXp = viewModel::buyAutoXpUpgrade,
                onBuyLevelSkip = viewModel::buyLevelSkip,
                onDismiss = viewModel::closeXpBoosterSheet,
            )
        }

        // Settings & Permissions Sheet (with App Version)
        if (uiState.showSettingsSheet) {
            SettingsBottomSheet(
                remindersEnabled = uiState.preferences.remindersEnabled,
                soundEnabled = uiState.preferences.soundEnabled,
                hapticsEnabled = uiState.preferences.hapticsEnabled,
                myProfile = myProfile,
                accountEmail = accountEmail,
                statusMessage = uiState.reminderStatusMessage,
                onSetRemindersEnabled = viewModel::setRemindersEnabled,
                onTurnOffAllNotifications = viewModel::turnOffAllNotifications,
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics,
                onOpenProfileEditor = viewModel::openProfileSheet,
                onOpenRemindersSchedule = viewModel::openRemindersSheet,
                onPermissionDenied = viewModel::onNotificationPermissionDenied,
                onDismiss = viewModel::closeSettingsSheet,
            )
        }

        // Profile Creator / Editor Sheet
        if (uiState.showProfileSheet) {
            ProfileEditorBottomSheet(
                existingProfile = myProfile,
                suggestedName = suggestedDisplayName,
                currentLevel = uiState.levelProgress.level,
                currentTotalXp = uiState.totalXp,
                currentLifetimeFlushes = uiState.lifetimeFlushes,
                isSaving = uiState.isSavingProfile,
                statusMessage = uiState.profileStatusMessage,
                onSave = viewModel::saveUserProfile,
                onDismiss = viewModel::closeProfileSheet,
            )
        }

        // Reminders Configuration Sheet
        if (uiState.showRemindersSheet) {
            RemindersBottomSheet(
                remindersEnabled = uiState.preferences.remindersEnabled,
                selectedFrequency = uiState.preferences.reminderFrequency,
                statusMessage = uiState.reminderStatusMessage,
                onSetRemindersEnabled = viewModel::setRemindersEnabled,
                onSelectFrequency = viewModel::selectReminderFrequency,
                onSendNow = viewModel::sendReminderNotificationNow,
                onSendIn10Seconds = viewModel::scheduleDemoReminderIn10Seconds,
                onPermissionDenied = viewModel::onNotificationPermissionDenied,
                onDismiss = viewModel::closeRemindersSheet,
            )
        }
    }
}

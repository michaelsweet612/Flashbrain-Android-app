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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Chair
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.ClickerCatalog
import com.example.ui.components.LevelUpCelebrationDialog
import com.example.ui.components.RemindersBottomSheet
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SoundboardScreen
import com.example.ui.screens.ThroneScreen
import com.example.ui.screens.WisdomScreen
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintTile
import com.example.viewmodel.FlushBrainTab
import com.example.viewmodel.FlushBrainViewModel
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
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlushBrainApp(
    viewModel: FlushBrainViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Persist clicker balance & timestamp whenever the app goes to background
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
                            onClick = viewModel::toggleHaptics,
                            modifier = Modifier.testTag("toggle_haptics_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = if (uiState.preferences.hapticsEnabled) {
                                    stringResource(R.string.action_haptics_on)
                                } else {
                                    stringResource(R.string.action_haptics_off)
                                },
                                tint = if (uiState.preferences.hapticsEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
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
                                        style = MaterialTheme.typography.labelMedium,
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
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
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
                        .padding(top = 6.dp),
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

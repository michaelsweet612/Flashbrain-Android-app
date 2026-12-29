package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SoundboardScreen
import com.example.ui.screens.ThroneScreen
import com.example.ui.screens.WisdomScreen
import com.example.viewmodel.FlushBrainTab
import com.example.viewmodel.FlushBrainViewModel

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
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    actions = {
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
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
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
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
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
                            onPullFlush = viewModel::pullFlushHandle,
                            onToggleTimer = viewModel::toggleThroneTimer,
                            onResetTimer = viewModel::resetThroneTimer,
                            modifier = screenModifier,
                        )

                        FlushBrainTab.QUIZ -> QuizScreen(
                            quizStage = uiState.quizStage,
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
                            onTriggerSound = viewModel::triggerSoundPad,
                            onTriggerChaos = viewModel::triggerChaosCombo,
                            modifier = screenModifier,
                        )

                        FlushBrainTab.WISDOM -> WisdomScreen(
                            selectedCategory = uiState.selectedWisdomCategory,
                            revealedRiddleIds = uiState.revealedRiddleIds,
                            tpChallenge = uiState.tpChallenge,
                            hapticsEnabled = uiState.preferences.hapticsEnabled,
                            onSelectCategory = viewModel::selectWisdomCategory,
                            onToggleRiddle = viewModel::toggleRiddleReveal,
                            onPullTpSheet = viewModel::pullToiletPaperSheet,
                            onResetTp = viewModel::resetTpChallenge,
                            modifier = screenModifier,
                        )
                    }
                }
            }
        }
    }
}

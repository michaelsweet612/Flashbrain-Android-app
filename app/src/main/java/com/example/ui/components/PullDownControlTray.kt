package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.ClickerCatalog
import com.example.data.LeaderboardProfile
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintTile
import com.example.ui.theme.RoyalFlushBlue
import com.example.viewmodel.FlushBrainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PullDownControlTray(
    uiState: FlushBrainUiState,
    myProfile: LeaderboardProfile?,
    onToggleExpanded: () -> Unit,
    onSetExpanded: (Boolean) -> Unit,
    onOpenXpBooster: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReminders: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onPullFlushThought: () -> Unit,
    onSyncScore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = if (uiState.isPullDownExpanded) 8.dp else 2.dp,
        shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(uiState.isPullDownExpanded) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDrag += dragAmount
                        if (!uiState.isPullDownExpanded && accumulatedDrag > 36f) {
                            onSetExpanded(true)
                            accumulatedDrag = 0f
                        } else if (uiState.isPullDownExpanded && accumulatedDrag < -36f) {
                            onSetExpanded(false)
                            accumulatedDrag = 0f
                        }
                    },
                )
            },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedVisibility(
                visible = uiState.isPullDownExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    // Quick Status Strip
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column {
                                Text(
                                    text = myProfile?.displayName ?: stringResource(R.string.pulldown_guest_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "LV ${uiState.levelProgress.level} • ${ClickerCatalog.formatRate(uiState.flushesPerSecond)}/s Flushes • +${uiState.autoXpLevel}/s XP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    // Action Grid for lots of quick tools
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        PullDownActionChip(
                            icon = Icons.Filled.AutoAwesome,
                            label = stringResource(R.string.pulldown_xp_booster),
                            accentColor = GoldenPlunger,
                            onClick = onOpenXpBooster,
                            testTag = "pulldown_action_xp_booster",
                        )
                        PullDownActionChip(
                            icon = Icons.Filled.Person,
                            label = stringResource(R.string.pulldown_profile),
                            accentColor = RoyalFlushBlue,
                            onClick = onOpenProfile,
                            testTag = "pulldown_action_profile",
                        )
                        PullDownActionChip(
                            icon = Icons.Filled.EmojiEvents,
                            label = stringResource(R.string.nav_leaderboard),
                            accentColor = GoldenPlunger,
                            onClick = onOpenLeaderboard,
                            testTag = "pulldown_action_leaderboard",
                        )
                        PullDownActionChip(
                            icon = Icons.Filled.Settings,
                            label = stringResource(R.string.pulldown_settings),
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenSettings,
                            testTag = "pulldown_action_settings",
                        )
                        PullDownActionChip(
                            icon = if (uiState.preferences.remindersEnabled) {
                                Icons.Filled.NotificationsActive
                            } else {
                                Icons.Filled.NotificationsOff
                            },
                            label = stringResource(R.string.pulldown_reminders),
                            accentColor = if (uiState.preferences.remindersEnabled) MintTile else MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onOpenReminders,
                            testTag = "pulldown_action_reminders",
                        )
                        PullDownActionChip(
                            icon = if (uiState.preferences.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            label = if (uiState.preferences.soundEnabled) "Sound ON" else "Sound OFF",
                            accentColor = if (uiState.preferences.soundEnabled) MintTile else MaterialTheme.colorScheme.error,
                            onClick = onToggleSound,
                            testTag = "pulldown_action_sound",
                        )
                        PullDownActionChip(
                            icon = Icons.Filled.Vibration,
                            label = if (uiState.preferences.hapticsEnabled) "Haptics ON" else "Haptics OFF",
                            accentColor = if (uiState.preferences.hapticsEnabled) MintTile else MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onToggleHaptics,
                            testTag = "pulldown_action_haptics",
                        )
                        PullDownActionChip(
                            icon = Icons.Filled.WaterDrop,
                            label = stringResource(R.string.pulldown_flush_thought),
                            accentColor = RoyalFlushBlue,
                            onClick = {
                                onSetExpanded(false)
                                onPullFlushThought()
                            },
                            testTag = "pulldown_action_flush_thought",
                        )
                        PullDownActionChip(
                            icon = Icons.Filled.Sync,
                            label = stringResource(R.string.pulldown_sync_score),
                            accentColor = MintTile,
                            onClick = {
                                onSetExpanded(false)
                                onSyncScore()
                            },
                            testTag = "pulldown_action_sync_score",
                        )
                    }
                }
            }

            // Pull-Down Handle Bar (min 48.dp touch height for accessibility)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpanded)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("pulldown_tab_handle"),
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(
                        if (uiState.isPullDownExpanded) R.string.pulldown_collapse_hint
                        else R.string.pulldown_expand_hint
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (uiState.isPullDownExpanded) {
                        Icons.Filled.ExpandLess
                    } else {
                        Icons.Filled.ExpandMore
                    },
                    contentDescription = stringResource(R.string.cd_pulldown_toggle),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun PullDownActionChip(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

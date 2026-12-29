package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvatarPreset
import com.example.data.ClickerCatalog
import com.example.data.LeaderboardProfile
import com.example.data.LeaderboardSort
import com.example.ui.theme.AquaSwirl
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintTile
import com.example.ui.theme.RoyalFlushBlue
import com.example.ui.theme.RubberDuckCoral
import com.example.viewmodel.LeaderboardUiState

fun avatarIconFor(avatarId: String): ImageVector = when (AvatarPreset.fromId(avatarId)) {
    AvatarPreset.CROWN -> Icons.Filled.WorkspacePremium
    AvatarPreset.BOLT -> Icons.Filled.Bolt
    AvatarPreset.STAR -> Icons.Filled.Star
    AvatarPreset.ROCKET -> Icons.Filled.RocketLaunch
    AvatarPreset.WATER -> Icons.Filled.WaterDrop
    AvatarPreset.BRAIN -> Icons.Filled.Psychology
}

@Composable
fun LeaderboardScreen(
    currentUserId: String,
    leaderboardState: LeaderboardUiState,
    myProfile: LeaderboardProfile?,
    selectedSort: LeaderboardSort,
    currentLevel: Int,
    currentTotalXp: Int,
    currentLifetimeFlushes: Double,
    isSyncingScore: Boolean,
    statusMessage: String?,
    onSelectSort: (LeaderboardSort) -> Unit,
    onOpenProfileEditor: () -> Unit,
    onSyncScore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sortedEntries = remember(leaderboardState, selectedSort) {
        val raw = (leaderboardState as? LeaderboardUiState.Success)?.profiles.orEmpty()
        when (selectedSort) {
            LeaderboardSort.XP -> raw.sortedWith(
                compareByDescending<LeaderboardProfile> { it.totalXp }
                    .thenByDescending { it.lifetimeFlushes }
            )

            LeaderboardSort.FLUSHES -> raw.sortedWith(
                compareByDescending<LeaderboardProfile> { it.lifetimeFlushes }
                    .thenByDescending { it.totalXp }
            )

            LeaderboardSort.LEVEL -> raw.sortedWith(
                compareByDescending<LeaderboardProfile> { it.level }
                    .thenByDescending { it.totalXp }
            )
        }
    }

    val myRank = remember(sortedEntries, currentUserId) {
        val idx = sortedEntries.indexOfFirst { it.userId == currentUserId || it.id == currentUserId }
        if (idx >= 0) idx + 1 else null
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item(key = "leaderboard_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.leaderboard_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.leaderboard_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "my_profile_card") {
            MyLeaderboardProfileCard(
                myProfile = myProfile,
                myRank = myRank,
                currentLevel = currentLevel,
                currentTotalXp = currentTotalXp,
                currentLifetimeFlushes = currentLifetimeFlushes,
                isSyncingScore = isSyncingScore,
                onOpenProfileEditor = onOpenProfileEditor,
                onSyncScore = onSyncScore,
            )
        }

        if (statusMessage != null) {
            item(key = "status_banner") {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        item(key = "sort_chips") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                LeaderboardSort.entries.forEach { sort ->
                    FilterChip(
                        selected = selectedSort == sort,
                        onClick = { onSelectSort(sort) },
                        label = {
                            Text(
                                text = sort.label,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("leaderboard_sort_${sort.name.lowercase()}"),
                    )
                }
            }
        }

        when (leaderboardState) {
            LeaderboardUiState.Loading -> {
                item(key = "loading_state") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = stringResource(R.string.leaderboard_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            is LeaderboardUiState.Error -> {
                item(key = "error_state") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(18.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.leaderboard_error_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = leaderboardState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }

            is LeaderboardUiState.Success -> {
                if (sortedEntries.isEmpty()) {
                    item(key = "empty_state") {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = GoldenPlunger,
                                    modifier = Modifier.size(44.dp),
                                )
                                Text(
                                    text = stringResource(R.string.leaderboard_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(R.string.leaderboard_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = onOpenProfileEditor,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("leaderboard_empty_create_profile"),
                                ) {
                                    Text(text = stringResource(R.string.profile_create_cta))
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = sortedEntries,
                        key = { _, profile -> profile.id.ifBlank { profile.userId } },
                    ) { index, profile ->
                        LeaderboardEntryRow(
                            rank = index + 1,
                            profile = profile,
                            isCurrentUser = profile.userId == currentUserId || profile.id == currentUserId,
                            selectedSort = selectedSort,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MyLeaderboardProfileCard(
    myProfile: LeaderboardProfile?,
    myRank: Int?,
    currentLevel: Int,
    currentTotalXp: Int,
    currentLifetimeFlushes: Double,
    isSyncingScore: Boolean,
    onOpenProfileEditor: () -> Unit,
    onSyncScore: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            if (myProfile == null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalFlushBlue, AquaSwirl))),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.leaderboard_no_profile_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.leaderboard_no_profile_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Button(
                    onClick = onOpenProfileEditor,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("leaderboard_create_profile_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.profile_create_cta),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalFlushBlue, AquaSwirl))),
                    ) {
                        Icon(
                            imageVector = avatarIconFor(myProfile.avatarId),
                            contentDescription = myProfile.displayName,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = myProfile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = if (myRank != null) "#$myRank" else if (myProfile.listedOnBoard) "SYNC" else "HIDDEN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        if (myProfile.motto.isNotBlank()) {
                            Text(
                                text = "\"${myProfile.motto}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "LV $currentLevel • ${ClickerCatalog.formatCompact(currentTotalXp.toDouble())} XP • ${ClickerCatalog.formatCompact(currentLifetimeFlushes)} Flushes",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onSyncScore,
                        enabled = !isSyncingScore,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("leaderboard_sync_score_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (isSyncingScore) R.string.leaderboard_syncing else R.string.leaderboard_sync_now
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenProfileEditor,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("leaderboard_edit_profile_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.profile_edit_cta),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardEntryRow(
    rank: Int,
    profile: LeaderboardProfile,
    isCurrentUser: Boolean,
    selectedSort: LeaderboardSort,
) {
    val rankAccent = when (rank) {
        1 -> GoldenPlunger
        2 -> AquaSwirl
        3 -> RubberDuckCoral
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val rankTextColor = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    val primaryMetric = when (selectedSort) {
        LeaderboardSort.XP -> "${ClickerCatalog.formatCompact(profile.totalXp.toDouble())} XP"
        LeaderboardSort.FLUSHES -> "${ClickerCatalog.formatCompact(profile.lifetimeFlushes.toDouble())} Flushes"
        LeaderboardSort.LEVEL -> "LV ${profile.level}"
    }
    val secondaryMetric = when (selectedSort) {
        LeaderboardSort.XP -> "LV ${profile.level} • ${ClickerCatalog.formatCompact(profile.lifetimeFlushes.toDouble())} Flushes"
        LeaderboardSort.FLUSHES -> "LV ${profile.level} • ${ClickerCatalog.formatCompact(profile.totalXp.toDouble())} XP"
        LeaderboardSort.LEVEL -> "${ClickerCatalog.formatCompact(profile.totalXp.toDouble())} XP • IQ ${profile.bestToiletIq}"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            width = if (isCurrentUser || rank == 1) 1.5.dp else 1.dp,
            color = when {
                isCurrentUser -> MaterialTheme.colorScheme.primary
                rank == 1 -> GoldenPlunger
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_row_$rank"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(rankAccent),
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = rankTextColor,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrentUser) RoyalFlushBlue else MaterialTheme.colorScheme.secondaryContainer
                    ),
            ) {
                Icon(
                    imageVector = avatarIconFor(profile.avatarId),
                    contentDescription = profile.displayName,
                    tint = if (isCurrentUser) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isCurrentUser) {
                        Surface(
                            color = MintTile,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = "YOU",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                if (profile.motto.isNotBlank()) {
                    Text(
                        text = profile.motto,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = secondaryMetric,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = primaryMetric,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
                if (profile.bestToiletIq > 0) {
                    Text(
                        text = "IQ ${profile.bestToiletIq}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

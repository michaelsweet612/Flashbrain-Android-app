package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cyclone
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ClickerCatalog
import com.example.data.ClickerUpgrade
import com.example.data.FlushBrainContent
import com.example.data.UpgradeFilter
import com.example.data.UpgradeType
import com.example.ui.components.LevelProgressCard
import com.example.ui.theme.AquaSwirl
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintTile
import com.example.ui.theme.RoyalFlushBlue
import com.example.ui.theme.RubberDuckCoral
import com.example.viewmodel.FlushBrainUiState
import com.example.viewmodel.OfflineEarningsBanner
import java.util.Locale

@Composable
fun ThroneScreen(
    uiState: FlushBrainUiState,
    onTapClicker: () -> Unit,
    onBuyUpgrade: (ClickerUpgrade) -> Unit,
    onSelectUpgradeFilter: (UpgradeFilter) -> Unit,
    onPullFlushThought: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenXpBooster: () -> Unit,
    onDismissOfflineBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val filteredUpgrades = remember(uiState.selectedUpgradeFilter) {
        when (uiState.selectedUpgradeFilter) {
            UpgradeFilter.ALL -> ClickerCatalog.upgrades
            UpgradeFilter.TAP_POWER -> ClickerCatalog.upgrades.filter { it.type == UpgradeType.TAP_POWER }
            UpgradeFilter.AUTO_CLICKER -> ClickerCatalog.upgrades.filter { it.type == UpgradeType.AUTO_CLICKER }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "offline_banner") {
            AnimatedVisibility(
                visible = uiState.offlineEarnings != null,
                enter = fadeIn() + expandVertically(),
            ) {
                uiState.offlineEarnings?.let { banner ->
                    OfflineAutoClickBanner(
                        banner = banner,
                        onDismiss = onDismissOfflineBanner,
                    )
                }
            }
        }

        item(key = "level_card") {
            LevelProgressCard(
                levelProgress = uiState.levelProgress,
                remindersEnabled = uiState.preferences.remindersEnabled,
                onOpenReminders = onOpenReminders,
            )
        }

        item(key = "xp_booster_launcher") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                ),
                border = BorderStroke(1.2.dp, GoldenPlunger),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenXpBooster)
                    .testTag("throne_open_xp_booster_card"),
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(GoldenPlunger),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.xp_booster_card_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.xp_booster_card_subtitle, uiState.autoXpLevel),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenXpBooster,
                        shape = CircleShape,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("throne_open_xp_booster_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.xp_booster_open_cta),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        item(key = "clicker_stage") {
            ToiletClickerStageCard(
                uiState = uiState,
                onTap = {
                    if (uiState.preferences.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onTapClicker()
                },
            )
        }

        item(key = "shop_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.clicker_shop_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.clicker_shop_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    UpgradeFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.selectedUpgradeFilter == filter,
                            onClick = { onSelectUpgradeFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("upgrade_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        items(filteredUpgrades, key = { it.id }) { upgrade ->
            val owned = uiState.upgradeCounts[upgrade.id] ?: 0
            val cost = upgrade.costForOwned(owned)
            val canAfford = uiState.flushes >= cost
            UpgradeShopRow(
                upgrade = upgrade,
                owned = owned,
                cost = cost,
                canAfford = canAfford,
                onBuy = {
                    if (uiState.preferences.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onBuyUpgrade(upgrade)
                },
            )
        }

        item(key = "throne_thought") {
            val shareTemplate = stringResource(
                R.string.throne_share_template,
                uiState.currentThought.prompt,
                uiState.levelProgress.level,
                uiState.levelProgress.title,
            )
            ThroneThoughtCard(
                thoughtText = uiState.currentThought.prompt,
                stupidityScore = uiState.currentThought.stupidityScore,
                isFlushing = uiState.isFlushing,
                onNextThought = {
                    if (uiState.preferences.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onPullFlushThought()
                },
                onShare = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareTemplate)
                    }
                    context.startActivity(Intent.createChooser(intent, null))
                },
            )
        }

        item(key = "numb_legs_timer") {
            NumbLegsTimerCard(
                timerSeconds = uiState.timerSeconds,
                isRunning = uiState.isTimerRunning,
                onToggle = {
                    if (uiState.preferences.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onToggleTimer()
                },
                onReset = onResetTimer,
            )
        }

        item(key = "throne_bottom_spacer") {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun OfflineAutoClickBanner(
    banner: OfflineEarningsBanner,
    onDismiss: () -> Unit,
) {
    val awayLabel = when {
        banner.awaySeconds >= 3600L -> "${banner.awaySeconds / 3600L}h ${(banner.awaySeconds % 3600L) / 60L}m"
        banner.awaySeconds >= 60L -> "${banner.awaySeconds / 60L}m"
        else -> "${banner.awaySeconds}s"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
        border = BorderStroke(1.5.dp, GoldenPlunger),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.clicker_offline_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                val offlineSummary = if (banner.xpEarned > 0) {
                    stringResource(
                        R.string.clicker_offline_body_with_xp,
                        ClickerCatalog.formatCompact(banner.flushesEarned.toDouble()),
                        banner.xpEarned,
                        awayLabel,
                    )
                } else {
                    stringResource(
                        R.string.clicker_offline_body,
                        ClickerCatalog.formatCompact(banner.flushesEarned.toDouble()),
                        awayLabel,
                    )
                }
                Text(
                    text = offlineSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("offline_collect_button"),
            ) {
                Text(
                    text = stringResource(R.string.clicker_offline_collect),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ToiletClickerStageCard(
    uiState: FlushBrainUiState,
    onTap: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_throne_hero_1798567281896)
    } else {
        null
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "clicker_bounce",
    )

    val infinite = rememberInfiniteTransition(label = "ring_spin")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (uiState.isFeverActive) 1800 else 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_angle",
    )

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(
            width = if (uiState.isFeverActive) 2.5.dp else 1.dp,
            color = if (uiState.isFeverActive) GoldenPlunger else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.surface,
                        )
                    )
                )
                .padding(20.dp),
        ) {
            // Balance & Rate Row
            Text(
                text = stringResource(R.string.clicker_balance_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = ClickerCatalog.formatCompact(uiState.flushes),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("clicker_balance_text"),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(
                                R.string.clicker_per_tap,
                                ClickerCatalog.formatRate(uiState.flushesPerTap),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cyclone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .size(15.dp)
                                .rotate(if (uiState.flushesPerSecond > 0.0) ringRotation else 0f),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(
                                R.string.clicker_per_sec,
                                ClickerCatalog.formatRate(uiState.flushesPerSecond),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Big Interactive Tap-to-Flush Medallion!
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(214.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(ringRotation)
                ) {
                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        brush = Brush.sweepGradient(
                            if (uiState.isFeverActive) {
                                listOf(GoldenPlunger, RubberDuckCoral, AquaSwirl, GoldenPlunger)
                            } else {
                                listOf(RoyalFlushBlue, AquaSwirl, Color.Transparent, RoyalFlushBlue)
                            }
                        ),
                        startAngle = 0f,
                        sweepAngle = 290f,
                        useCenter = false,
                        style = stroke,
                    )
                }

                Surface(
                    shape = CircleShape,
                    shadowElevation = if (isPressed) 2.dp else 10.dp,
                    border = BorderStroke(
                        width = 4.dp,
                        color = if (uiState.isFeverActive) GoldenPlunger else Color.White,
                    ),
                    modifier = Modifier
                        .size(186.dp)
                        .scale(pressScale)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(bounded = true),
                            onClick = onTap,
                        )
                        .testTag("toilet_clicker_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = R.drawable.img_throne_hero_1798567281896,
                            contentDescription = stringResource(R.string.clicker_tap_cta),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.55f),
                                        )
                                    )
                                )
                        )
                        Surface(
                            color = if (uiState.isFeverActive) GoldenPlunger else RoyalFlushBlue.copy(alpha = 0.92f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp),
                        ) {
                            Text(
                                text = if (uiState.isFeverActive) {
                                    stringResource(R.string.clicker_fever_active)
                                } else {
                                    stringResource(R.string.clicker_tap_cta)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                // Floating +1 / +5 Popups on Tap
                uiState.tapPopups.forEach { popup ->
                    Surface(
                        color = if (uiState.isFeverActive) GoldenPlunger else AquaSwirl,
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(x = (popup.horizontalBias * 64f).dp, y = (-6).dp),
                    ) {
                        Text(
                            text = popup.text,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fever Combo Meter
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (uiState.isFeverActive) RubberDuckCoral else GoldenPlunger,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (uiState.isFeverActive) {
                                stringResource(R.string.clicker_fever_active)
                            } else {
                                stringResource(R.string.clicker_fever_charge)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.isFeverActive) RubberDuckCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${(uiState.feverCharge * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { uiState.feverCharge },
                    strokeCap = StrokeCap.Round,
                    color = if (uiState.isFeverActive) RubberDuckCoral else GoldenPlunger,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                )
            }
        }
    }
}

@Composable
private fun UpgradeShopRow(
    upgrade: ClickerUpgrade,
    owned: Int,
    cost: Long,
    canAfford: Boolean,
    onBuy: () -> Unit,
) {
    val accent = when (upgrade.type) {
        UpgradeType.TAP_POWER -> GoldenPlunger
        UpgradeType.AUTO_CLICKER -> AquaSwirl
    }
    val bonusLabel = if (upgrade.type == UpgradeType.TAP_POWER) {
        "+${ClickerCatalog.formatRate(upgrade.tapBonus)} / tap"
    } else {
        "+${ClickerCatalog.formatRate(upgrade.autoPerSecBonus)} / sec auto"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (canAfford) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
        ),
        border = BorderStroke(
            width = if (canAfford) 1.5.dp else 1.dp,
            color = if (canAfford) accent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (canAfford) 2.dp else 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
            ) {
                Icon(
                    imageVector = upgradeIcon(upgrade.id),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = upgrade.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (owned > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = stringResource(R.string.clicker_owned_badge, owned),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = upgrade.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$bonusLabel  •  +${upgrade.xpPerPurchase} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onBuy,
                enabled = canAfford,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (upgrade.type == UpgradeType.AUTO_CLICKER) RoyalFlushBlue else GoldenPlunger,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("buy_upgrade_${upgrade.id}"),
            ) {
                Text(
                    text = ClickerCatalog.formatCompact(cost.toDouble()),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                    ),
                )
            }
        }
    }
}

private fun upgradeIcon(id: String): ImageVector = when (id) {
    "finger_grip" -> Icons.Filled.TouchApp
    "leaky_faucet" -> Icons.Filled.WaterDrop
    "rubber_duck_crew" -> Icons.Filled.Pets
    "golden_plunger" -> Icons.Filled.Plumbing
    "bidet_turbo" -> Icons.Filled.Bolt
    "bathroom_choir" -> Icons.Filled.MusicNote
    "royal_handle" -> Icons.Filled.Diamond
    "porcelain_bot" -> Icons.Filled.PrecisionManufacturing
    else -> Icons.Filled.Cyclone
}

@Composable
private fun ThroneThoughtCard(
    thoughtText: String,
    stupidityScore: Int,
    isFlushing: Boolean,
    onNextThought: () -> Unit,
    onShare: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "thought_spin")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin",
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.throne_thought_header),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "Absurdity: $stupidityScore/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f),
                        )
                    }
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("share_thought_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.cd_share_thought),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = thoughtText,
                transitionSpec = {
                    (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.94f, animationSpec = tween(220)))
                        .togetherWith(fadeOut(tween(140)))
                },
                label = "thought_transition",
            ) { text ->
                Text(
                    text = "\"$text\"",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            FilledTonalButton(
                onClick = onNextThought,
                enabled = !isFlushing,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("next_thought_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Cyclone,
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(if (isFlushing) spin else 0f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isFlushing) {
                        stringResource(R.string.throne_flushing_label)
                    } else {
                        stringResource(R.string.throne_thought_next)
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun NumbLegsTimerCard(
    timerSeconds: Int,
    isRunning: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit,
) {
    val minutes = timerSeconds / 60
    val seconds = timerSeconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d", minutes, seconds)
    val milestone = FlushBrainContent.timerStatusForSeconds(timerSeconds)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.throne_timer_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                    ),
                    color = if (timerSeconds >= 300) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp),
                ) {
                    Text(
                        text = milestone,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onToggle,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("timer_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isRunning) {
                            stringResource(R.string.cd_pause_timer)
                        } else {
                            stringResource(R.string.cd_start_timer)
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRunning) {
                            stringResource(R.string.throne_timer_pause)
                        } else {
                            stringResource(R.string.throne_timer_start)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = onReset,
                    enabled = timerSeconds > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("timer_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_timer),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.throne_timer_reset),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

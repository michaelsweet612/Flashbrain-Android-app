package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FlushBrainContent
import com.example.data.ToiletWisdom
import com.example.data.WisdomCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.TpChallengeState
import java.util.Locale

@Composable
fun WisdomScreen(
    selectedCategory: WisdomCategory,
    revealedRiddleIds: Set<String>,
    tpChallenge: TpChallengeState,
    hapticsEnabled: Boolean,
    onSelectCategory: (WisdomCategory) -> Unit,
    onToggleRiddle: (String) -> Unit,
    onPullTpSheet: () -> Unit,
    onResetTp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val filteredItems = remember(selectedCategory) {
        if (selectedCategory == WisdomCategory.ALL) {
            FlushBrainContent.wisdomLibrary
        } else {
            FlushBrainContent.wisdomLibrary.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "tp_mini_game") {
            ToiletPaperChallengeCard(
                state = tpChallenge,
                onPullSheet = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onPullTpSheet()
                },
                onReset = onResetTp,
            )
        }

        item(key = "wisdom_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.wisdom_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.wisdom_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "category_chips") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                WisdomCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("wisdom_filter_${category.name.lowercase()}"),
                    )
                }
            }
        }

        items(filteredItems, key = { it.id }) { item ->
            WisdomItemCard(
                item = item,
                isRevealed = item.id in revealedRiddleIds,
                onToggleReveal = { onToggleRiddle(item.id) },
            )
        }

        item(key = "wisdom_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ToiletPaperChallengeCard(
    state: TpChallengeState,
    onPullSheet: () -> Unit,
    onReset: () -> Unit,
) {
    val progress = state.sheetsUnrolled.toFloat() / state.targetSheets.toFloat()
    val elapsedSec = state.elapsedTenths / 10f
    val paperTint = MaterialTheme.colorScheme.surface
    val rollCoreTint = MaterialTheme.colorScheme.outlineVariant
    val dashColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.wisdom_tp_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.wisdom_tp_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1fs", elapsedSec),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated Toilet Paper Roll Graphic
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                val rollWidth = (size.width * 0.42f).coerceAtMost(180.dp.toPx())
                val rollX = (size.width - rollWidth) / 2f
                val shrink = (1f - progress * 0.55f).coerceIn(0.45f, 1f)
                val rollHeight = 36.dp.toPx() * shrink

                // Hanging paper sheet with perforation dashes
                val sheetTop = rollHeight * 0.65f
                val sheetHeight = size.height - sheetTop
                drawRoundRect(
                    color = paperTint,
                    topLeft = Offset(rollX + 8.dp.toPx(), sheetTop),
                    size = Size(rollWidth - 16.dp.toPx(), sheetHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )

                val dashOffset = ((state.sheetsUnrolled % 3) * 14f).dp.toPx()
                val dashY = (sheetTop + 14.dp.toPx() + dashOffset).coerceAtMost(size.height - 8.dp.toPx())
                drawLine(
                    color = dashColor,
                    start = Offset(rollX + 12.dp.toPx(), dashY),
                    end = Offset(rollX + rollWidth - 12.dp.toPx(), dashY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                )

                // Top toilet paper cylinder
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(rollX, 4.dp.toPx()),
                    size = Size(rollWidth, rollHeight),
                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                )

                // Cardboard inner core circle on right end
                drawCircle(
                    color = rollCoreTint,
                    radius = (rollHeight * 0.3f).coerceAtLeast(5.dp.toPx()),
                    center = Offset(rollX + rollWidth - 14.dp.toPx(), 4.dp.toPx() + rollHeight / 2f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (state.isFinished) {
                        stringResource(R.string.wisdom_tp_complete, elapsedSec)
                    } else {
                        stringResource(
                            R.string.wisdom_tp_sheets,
                            state.sheetsUnrolled,
                            state.targetSheets,
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                state.bestSeconds?.let { best ->
                    Text(
                        text = stringResource(R.string.wisdom_tp_best, best),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onPullSheet,
                    enabled = !state.isFinished,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("tp_pull_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwipeDown,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.wisdom_tp_tap_button),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                OutlinedButton(
                    onClick = onReset,
                    enabled = state.sheetsUnrolled > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("tp_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.wisdom_tp_reset),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.wisdom_tp_reset),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun WisdomItemCard(
    item: ToiletWisdom,
    isRevealed: Boolean,
    onToggleReveal: () -> Unit,
) {
    val isRiddle = item.punchline != null
    val icon = when (item.category) {
        WisdomCategory.BRAIN_MELTER -> Icons.Filled.EmojiObjects
        WisdomCategory.REAL_FACT -> Icons.Filled.Science
        WisdomCategory.BAD_RIDDLE -> Icons.Filled.HelpOutline
        WisdomCategory.ALL -> Icons.Filled.AutoAwesome
    }
    val badgeBg = when (item.category) {
        WisdomCategory.BRAIN_MELTER -> MaterialTheme.colorScheme.secondaryContainer
        WisdomCategory.REAL_FACT -> MaterialTheme.colorScheme.primaryContainer
        WisdomCategory.BAD_RIDDLE -> MaterialTheme.colorScheme.tertiaryContainer
        WisdomCategory.ALL -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when (item.category) {
        WisdomCategory.BRAIN_MELTER -> MaterialTheme.colorScheme.onSecondaryContainer
        WisdomCategory.REAL_FACT -> MaterialTheme.colorScheme.onPrimaryContainer
        WisdomCategory.BAD_RIDDLE -> MaterialTheme.colorScheme.onTertiaryContainer
        WisdomCategory.ALL -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = { if (isRiddle) onToggleReveal() },
        enabled = isRiddle,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wisdom_card_${item.id}"),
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
                Surface(
                    color = badgeBg,
                    shape = CircleShape,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = item.category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeFg,
                        )
                    }
                }
                Text(
                    text = "IQ Drain ${item.stupidityScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.prompt,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (isRiddle) {
                Spacer(modifier = Modifier.height(12.dp))
                if (!isRevealed) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.wisdom_tap_reveal),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
                AnimatedVisibility(
                    visible = isRevealed,
                    enter = fadeIn() + expandVertically(),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = item.punchline.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

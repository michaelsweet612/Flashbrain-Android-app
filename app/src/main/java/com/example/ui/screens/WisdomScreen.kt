package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.data.FlushBrainContent
import com.example.data.ToiletWisdom
import com.example.data.WisdomCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RubberDuckCoral
import com.example.viewmodel.TpChallengeState
import java.util.Locale

@Composable
fun WisdomScreen(
    selectedCategory: WisdomCategory,
    favoriteIds: Set<String>,
    revealedRiddleIds: Set<String>,
    tpChallenge: TpChallengeState,
    bestTpSeconds: Float?,
    hapticsEnabled: Boolean,
    onSelectCategory: (WisdomCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleRiddle: (String) -> Unit,
    onSelectTpTarget: (Int) -> Unit,
    onPullTpSheet: () -> Unit,
    onResetTp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val filteredItems = remember(selectedCategory, favoriteIds) {
        when (selectedCategory) {
            WisdomCategory.ALL -> FlushBrainContent.wisdomLibrary
            WisdomCategory.SAVED -> FlushBrainContent.wisdomLibrary.filter { it.id in favoriteIds }
            else -> FlushBrainContent.wisdomLibrary.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "wisdom_hero") {
            WisdomScrollHeroCard(savedCount = favoriteIds.size)
        }

        item(key = "tp_mini_game") {
            ToiletPaperChallengeCard(
                state = tpChallenge,
                bestSeconds = bestTpSeconds,
                onSelectTarget = onSelectTpTarget,
                onPullSheet = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onPullTpSheet()
                },
                onReset = onResetTp,
            )
        }

        item(key = "category_chips") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                WisdomCategory.entries.forEach { category ->
                    val label = if (category == WisdomCategory.SAVED && favoriteIds.isNotEmpty()) {
                        "${category.label} (${favoriteIds.size})"
                    } else {
                        category.label
                    }
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = {
                            Text(
                                text = label,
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

        if (filteredItems.isEmpty() && selectedCategory == WisdomCategory.SAVED) {
            item(key = "empty_saved") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.wisdom_empty_saved),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                WisdomItemCard(
                    item = item,
                    isFavorite = item.id in favoriteIds,
                    isRevealed = item.id in revealedRiddleIds,
                    onToggleFavorite = { onToggleFavorite(item.id) },
                    onToggleReveal = { onToggleRiddle(item.id) },
                    onShare = {
                        val shareBody = if (item.punchline != null) {
                            "${item.prompt}\n— ${item.punchline} (via FlushBrain)"
                        } else {
                            "\"${item.prompt}\" (via FlushBrain)"
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                    },
                )
            }
        }

        item(key = "wisdom_bottom_spacer") {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun WisdomScrollHeroCard(savedCount: Int) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_wisdom_scroll_1798573271873)
    } else {
        null
    }

    Card(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        ) {
            AsyncImage(
                model = R.drawable.img_wisdom_scroll_1798573271873,
                contentDescription = stringResource(R.string.cd_wisdom_scroll),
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
                                Color.Black.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.78f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.wisdom_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Text(
                    text = "${FlushBrainContent.wisdomLibrary.size} absurd gems • $savedCount saved",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }
    }
}

@Composable
private fun ToiletPaperChallengeCard(
    state: TpChallengeState,
    bestSeconds: Float?,
    onSelectTarget: (Int) -> Unit,
    onPullSheet: () -> Unit,
    onReset: () -> Unit,
) {
    val progress = state.sheetsUnrolled.toFloat() / state.targetSheets.toFloat()
    val elapsedSec = state.elapsedTenths / 10f
    val speedPerSec = if (elapsedSec > 0.2f) state.sheetsUnrolled / elapsedSec else 0f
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
                Column(horizontalAlignment = Alignment.End) {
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    if (speedPerSec > 0f) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.wisdom_tp_speed, speedPerSec),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Roll Size Selector (25 / 50 / 100)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(25 to "25 Sprint", 50 to "50 Classic", 100 to "100 Mega").forEach { (qty, label) ->
                    FilterChip(
                        selected = state.targetSheets == qty,
                        onClick = { onSelectTarget(qty) },
                        enabled = !state.isActive,
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tp_target_$qty"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                val rollWidth = (size.width * 0.42f).coerceAtMost(180.dp.toPx())
                val rollX = (size.width - rollWidth) / 2f
                val shrink = (1f - progress * 0.55f).coerceIn(0.45f, 1f)
                val rollHeight = 34.dp.toPx() * shrink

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

                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(rollX, 4.dp.toPx()),
                    size = Size(rollWidth, rollHeight),
                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                )

                drawCircle(
                    color = rollCoreTint,
                    radius = (rollHeight * 0.3f).coerceAtLeast(5.dp.toPx()),
                    center = Offset(rollX + rollWidth - 14.dp.toPx(), 4.dp.toPx() + rollHeight / 2f),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (state.isFinished) {
                        "${stringResource(R.string.wisdom_tp_complete, elapsedSec, state.lastRewardXp)} • +${ClickerCatalog.formatCompact(state.lastRewardFlushes.toDouble())} Flushes"
                    } else {
                        stringResource(
                            R.string.wisdom_tp_sheets,
                            state.sheetsUnrolled,
                            state.targetSheets,
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                bestSeconds?.let { best ->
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
    isFavorite: Boolean,
    isRevealed: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleReveal: () -> Unit,
    onShare: () -> Unit,
) {
    val isRiddle = item.punchline != null
    val icon = when (item.category) {
        WisdomCategory.BRAIN_MELTER -> Icons.Filled.EmojiObjects
        WisdomCategory.REAL_FACT -> Icons.Filled.Science
        WisdomCategory.BAD_RIDDLE -> Icons.Filled.HelpOutline
        else -> Icons.Filled.AutoAwesome
    }
    val badgeBg = when (item.category) {
        WisdomCategory.BRAIN_MELTER -> MaterialTheme.colorScheme.secondaryContainer
        WisdomCategory.REAL_FACT -> MaterialTheme.colorScheme.primaryContainer
        WisdomCategory.BAD_RIDDLE -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when (item.category) {
        WisdomCategory.BRAIN_MELTER -> MaterialTheme.colorScheme.onSecondaryContainer
        WisdomCategory.REAL_FACT -> MaterialTheme.colorScheme.onPrimaryContainer
        WisdomCategory.BAD_RIDDLE -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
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
                .padding(horizontal = 18.dp, vertical = 14.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("wisdom_fav_${item.id}"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_favorite_wisdom),
                            tint = if (isFavorite) RubberDuckCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("wisdom_share_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.cd_share_thought),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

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

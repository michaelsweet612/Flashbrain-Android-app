package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Cyclone
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.LooSound
import com.example.ui.theme.AquaSwirl
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.MintTile
import com.example.ui.theme.RoyalFlushBlue
import com.example.ui.theme.RubberDuckCoral
import kotlin.math.PI
import kotlin.math.sin

private val boardSounds = LooSound.entries.filter { it.isBoardPad }

@Composable
fun SoundboardScreen(
    activeSound: LooSound?,
    soundPulseToken: Int,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    isChaosRunning: Boolean,
    isRecordingMix: Boolean,
    customMixSlots: List<LooSound>,
    isPlayingCustomMix: Boolean,
    onTriggerSound: (LooSound) -> Unit,
    onTriggerChaos: () -> Unit,
    onTriggerMystery: () -> Unit,
    onToggleRecordMix: () -> Unit,
    onPlayCustomMix: () -> Unit,
    onClearCustomMix: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val rows = remember { boardSounds.chunked(3) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "dj_hero") {
            SoundboardHeroCard(
                activeSound = activeSound,
                soundPulseToken = soundPulseToken,
            )
        }

        if (!soundEnabled) {
            item(key = "muted_banner") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.sound_muted_banner),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        item(key = "custom_mixer") {
            CustomMixCard(
                isRecording = isRecordingMix,
                slots = customMixSlots,
                isPlaying = isPlayingCustomMix,
                onToggleRecord = onToggleRecordMix,
                onPlayMix = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onPlayCustomMix()
                },
                onClear = onClearCustomMix,
            )
        }

        items(rows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rowItems.forEach { sound ->
                    SoundTilePad(
                        sound = sound,
                        isActive = activeSound == sound,
                        pulseToken = if (activeSound == sound) soundPulseToken else 0,
                        onClick = {
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onTriggerSound(sound)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item(key = "chaos_and_mystery") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = {
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onTriggerChaos()
                    },
                    enabled = !isChaosRunning,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 54.dp)
                        .testTag("sound_chaos_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isChaosRunning) {
                            stringResource(R.string.sound_chaos_playing)
                        } else {
                            stringResource(R.string.sound_chaos_button)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = {
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onTriggerMystery()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 54.dp)
                        .testTag("sound_mystery_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.sound_mystery_button),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item(key = "sound_bottom_spacer") {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SoundboardHeroCard(
    activeSound: LooSound?,
    soundPulseToken: Int,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_soundfx_dj_1798573318224)
    } else {
        null
    }

    val eqEnergy = remember { Animatable(0f) }
    LaunchedEffect(soundPulseToken) {
        if (soundPulseToken > 0) {
            eqEnergy.snapTo(1f)
            eqEnergy.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            )
        }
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
                model = R.drawable.img_soundfx_dj_1798573318224,
                contentDescription = stringResource(R.string.cd_soundfx_dj),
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
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.78f),
                            )
                        )
                    )
            )

            // Live Equalizer Spectrum Overlay
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(width = 76.dp, height = 34.dp)
            ) {
                val barCount = 7
                val spacing = 4.dp.toPx()
                val barWidth = (size.width - spacing * (barCount - 1)) / barCount
                val energy = eqEnergy.value
                for (i in 0 until barCount) {
                    val wave = sin((i * 0.9 + energy * 4.5) * PI).toFloat()
                    val fraction = (0.22f + energy * (0.45f + 0.33f * kotlin.math.abs(wave))).coerceIn(0.2f, 1f)
                    val h = size.height * fraction
                    val barColor = when (i % 3) {
                        0 -> AquaSwirl
                        1 -> GoldenPlunger
                        else -> Color.White
                    }
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.92f),
                        topLeft = Offset(i * (barWidth + spacing), size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.sound_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (activeSound != null) {
                        stringResource(R.string.sound_now_playing, activeSound.label.uppercase())
                    } else {
                        stringResource(R.string.sound_ready)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }
    }
}

@Composable
private fun CustomMixCard(
    isRecording: Boolean,
    slots: List<LooSound>,
    isPlaying: Boolean,
    onToggleRecord: () -> Unit,
    onPlayMix: () -> Unit,
    onClear: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isRecording) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            },
        ),
        border = BorderStroke(
            width = if (isRecording) 1.5.dp else 1.dp,
            color = if (isRecording) RubberDuckCoral else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sound_mixer_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isRecording) {
                            stringResource(R.string.sound_mixer_hint_recording)
                        } else {
                            stringResource(R.string.sound_mixer_hint_idle)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 4 Beat Slots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (i in 0 until 4) {
                    val slotSound = slots.getOrNull(i)
                    Surface(
                        color = if (slotSound != null) {
                            soundAccentColor(slotSound).copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (slotSound != null) soundAccentColor(slotSound) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            if (slotSound != null) {
                                Text(
                                    text = slotSound.label.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = soundAccentColor(slotSound),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Text(
                                    text = "#${i + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilledTonalButton(
                    onClick = onToggleRecord,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("mixer_record_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FiberManualRecord,
                        contentDescription = null,
                        tint = if (isRecording) RubberDuckCoral else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRecording) {
                            stringResource(R.string.sound_mixer_recording)
                        } else {
                            stringResource(R.string.sound_mixer_record)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = onPlayMix,
                    enabled = slots.isNotEmpty() && !isPlaying,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(min = 48.dp)
                        .testTag("mixer_play_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.sound_mixer_play),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (slots.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClear,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mixer_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.sound_mixer_clear),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundTilePad(
    sound: LooSound,
    isActive: Boolean,
    pulseToken: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rippleProgress = remember { Animatable(1f) }
    LaunchedEffect(pulseToken) {
        if (pulseToken > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            )
        }
    }

    val accentColor = soundAccentColor(sound)
    val icon = soundIcon(sound)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                accentColor.copy(alpha = 0.16f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) accentColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp),
        modifier = modifier
            .aspectRatio(0.95f)
            .testTag("sound_pad_${sound.id}"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            if (rippleProgress.value < 1f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxRadius = size.minDimension * 0.65f
                    val currentRadius = maxRadius * rippleProgress.value
                    drawCircle(
                        color = accentColor.copy(alpha = (1f - rippleProgress.value) * 0.45f),
                        radius = currentRadius,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = 4.dp.toPx()),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = sound.label,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = sound.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = sound.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun soundAccentColor(sound: LooSound): Color = when (sound) {
    LooSound.MEGA_FLUSH -> RoyalFlushBlue
    LooSound.TURBO_PLUNGER -> RubberDuckCoral
    LooSound.RUBBER_DUCKY -> GoldenPlunger
    LooSound.SAD_TROMBONE -> AquaSwirl
    LooSound.BUBBLE_BLOOP -> MintTile
    LooSound.ROYAL_FANFARE -> GoldenPlunger
    LooSound.SUBMARINE_SONAR -> RoyalFlushBlue
    LooSound.LASER_ZAP -> RubberDuckCoral
    LooSound.POLITE_COUGH -> AquaSwirl
    LooSound.BA_DUM_TSS -> GoldenPlunger
    LooSound.CARTOON_BOING -> MintTile
    LooSound.TOOT_TRUMPET -> RubberDuckCoral
    LooSound.AIR_HORN -> RoyalFlushBlue
    LooSound.SLIDE_WHISTLE -> AquaSwirl
    LooSound.PIPE_CLANK -> MintTile
    else -> RoyalFlushBlue
}

private fun soundIcon(sound: LooSound): ImageVector = when (sound) {
    LooSound.MEGA_FLUSH -> Icons.Filled.Cyclone
    LooSound.TURBO_PLUNGER -> Icons.Filled.Plumbing
    LooSound.RUBBER_DUCKY -> Icons.Filled.Pets
    LooSound.SAD_TROMBONE -> Icons.Filled.MusicNote
    LooSound.BUBBLE_BLOOP -> Icons.Filled.BubbleChart
    LooSound.ROYAL_FANFARE -> Icons.Filled.Campaign
    LooSound.SUBMARINE_SONAR -> Icons.Filled.Radar
    LooSound.LASER_ZAP -> Icons.Filled.Bolt
    LooSound.POLITE_COUGH -> Icons.Filled.RecordVoiceOver
    LooSound.BA_DUM_TSS -> Icons.Filled.Celebration
    LooSound.CARTOON_BOING -> Icons.Filled.TrendingUp
    LooSound.TOOT_TRUMPET -> Icons.Filled.Air
    LooSound.AIR_HORN -> Icons.Filled.SurroundSound
    LooSound.SLIDE_WHISTLE -> Icons.Filled.GraphicEq
    LooSound.PIPE_CLANK -> Icons.Filled.Construction
    else -> Icons.Filled.GraphicEq
}

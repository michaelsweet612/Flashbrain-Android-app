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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cyclone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LooSound
import com.example.ui.theme.AquaSwirl
import com.example.ui.theme.GoldenPlunger
import com.example.ui.theme.MintTile
import com.example.ui.theme.RoyalFlushBlue
import com.example.ui.theme.RubberDuckCoral

private val boardSounds = listOf(
    LooSound.MEGA_FLUSH,
    LooSound.TURBO_PLUNGER,
    LooSound.RUBBER_DUCKY,
    LooSound.SAD_TROMBONE,
    LooSound.BUBBLE_BLOOP,
    LooSound.ROYAL_FANFARE,
    LooSound.SUBMARINE_SONAR,
    LooSound.LASER_ZAP,
    LooSound.POLITE_COUGH,
)

@Composable
fun SoundboardScreen(
    activeSound: LooSound?,
    soundPulseToken: Int,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    isChaosRunning: Boolean,
    onTriggerSound: (LooSound) -> Unit,
    onTriggerChaos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val rows = remember { boardSounds.chunked(3) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "sound_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.sound_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.sound_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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

        item(key = "acoustic_status") {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (activeSound != null) {
                            stringResource(R.string.sound_now_playing, activeSound.label.uppercase())
                        } else {
                            stringResource(R.string.sound_ready)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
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

        item(key = "chaos_button") {
            Button(
                onClick = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onTriggerChaos()
                },
                enabled = !isChaosRunning,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("sound_chaos_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isChaosRunning) {
                        stringResource(R.string.sound_chaos_playing)
                    } else {
                        stringResource(R.string.sound_chaos_button)
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        item(key = "sound_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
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
        shape = RoundedCornerShape(22.dp),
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
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = sound.label,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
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
    else -> Icons.Filled.GraphicEq
}

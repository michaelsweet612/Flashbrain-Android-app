package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class LooSound(
    val id: String,
    val label: String,
    val subtitle: String,
    val isBoardPad: Boolean = true,
) {
    MEGA_FLUSH("mega_flush", "Mega Flush", "Vortex swirl"),
    TURBO_PLUNGER("turbo_plunger", "Turbo Plunger", "Suction pop"),
    RUBBER_DUCKY("rubber_ducky", "Rubber Ducky", "Squeak squad"),
    SAD_TROMBONE("sad_trombone", "Sad Trombone", "Wah-wah fail"),
    BUBBLE_BLOOP("bubble_bloop", "Bubble Bloop", "Tank ripples"),
    ROYAL_FANFARE("royal_fanfare", "Royal Fanfare", "Hail the throne"),
    SUBMARINE_SONAR("submarine_sonar", "Porcelain Sonar", "Deep echo"),
    LASER_ZAP("laser_zap", "Turbo Bidet", "Sci-fi zap"),
    POLITE_COUGH("polite_cough", "Polite Ahem", "Tactical cover"),
    BA_DUM_TSS("ba_dum_tss", "Ba-Dum-Tss", "Comedy rimshot"),
    CARTOON_BOING("cartoon_boing", "Spring Boing", "Goofy bounce"),
    TOOT_TRUMPET("toot_trumpet", "Party Kazoo", "Cheeky horn"),
    AIR_HORN("air_horn", "Mega Airhorn", "Stadium hype"),
    SLIDE_WHISTLE("slide_whistle", "Slide Whistle", "Cartoon swoop"),
    PIPE_CLANK("pipe_clank", "Pipe Clank", "Plumbing gong"),
    QUIZ_CORRECT("quiz_correct", "Correct", "Sparkle chime", isBoardPad = false),
    QUIZ_WRONG("quiz_wrong", "Wrong", "Goofy boing", isBoardPad = false),
    TP_RIP("tp_rip", "TP Rip", "Paper tear", isBoardPad = false),
    LEVEL_UP("level_up", "Level Up", "Royal chime", isBoardPad = false),
}

class LooSoundSynthesizer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun play(sound: LooSound) {
        scope.launch {
            val samples = when (sound) {
                LooSound.MEGA_FLUSH -> synthFlush()
                LooSound.TURBO_PLUNGER -> synthPlunger()
                LooSound.RUBBER_DUCKY -> synthDucky()
                LooSound.SAD_TROMBONE -> synthSadTrombone()
                LooSound.BUBBLE_BLOOP -> synthBubbles()
                LooSound.ROYAL_FANFARE -> synthFanfare()
                LooSound.SUBMARINE_SONAR -> synthSonar()
                LooSound.LASER_ZAP -> synthLaser()
                LooSound.POLITE_COUGH -> synthPoliteCough()
                LooSound.BA_DUM_TSS -> synthBaDumTss()
                LooSound.CARTOON_BOING -> synthCartoonBoing()
                LooSound.TOOT_TRUMPET -> synthTootTrumpet()
                LooSound.AIR_HORN -> synthAirHorn()
                LooSound.SLIDE_WHISTLE -> synthSlideWhistle()
                LooSound.PIPE_CLANK -> synthPipeClank()
                LooSound.QUIZ_CORRECT -> synthQuizCorrect()
                LooSound.QUIZ_WRONG -> synthQuizWrong()
                LooSound.TP_RIP -> synthPaperRip()
                LooSound.LEVEL_UP -> synthLevelUp()
            }
            playPcm(samples)
        }
    }

    fun release() {
        scope.cancel()
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteCount = samples.size * 2
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(byteCount)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / sampleRate + 60L
                Thread.sleep(durationMs)
            }
        } catch (_: Throwable) {
            // Gracefully ignore audio unavailability on headless/test devices
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun synthFlush(): ShortArray {
        val durationSec = 1.55
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var lowPass = 0.0
        var prevLow = 0.0
        val rng = Random(42)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = t / durationSec
            val env = when {
                progress < 0.14 -> progress / 0.14
                progress < 0.65 -> 1.0 - 0.18 * ((progress - 0.14) / 0.51)
                else -> (1.0 - (progress - 0.65) / 0.35).coerceAtLeast(0.0) * 0.82
            }
            val white = rng.nextDouble(-1.0, 1.0)
            val alpha = 0.06 + 0.22 * sin(PI * progress).coerceAtLeast(0.0)
            lowPass += alpha * (white - lowPass)
            val band = lowPass - prevLow * 0.55
            prevLow = lowPass

            val gurgle = if (progress > 0.52) {
                val bubblePhase = sin(2.0 * PI * (120.0 + 180.0 * sin(2.0 * PI * 9.0 * t)) * t)
                bubblePhase * 0.24 * ((progress - 0.52) / 0.48)
            } else {
                0.0
            }

            val value = ((band * 1.65 + gurgle) * env).coerceIn(-1.0, 1.0)
            out[i] = (value * Short.MAX_VALUE * 0.82).toInt().toShort()
        }
        return out
    }

    private fun synthPlunger(): ShortArray {
        val durationSec = 0.58
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val popWindow = if (t < 0.24) t / 0.24 else (t - 0.24) / 0.34
            val freq = if (t < 0.24) {
                85.0 + 290.0 * popWindow * popWindow
            } else {
                110.0 + 420.0 * exp(-popWindow * 3.5) + 90.0 * sin(2.0 * PI * 14.0 * t)
            }
            phase += 2.0 * PI * freq / sampleRate
            val env = if (t < 0.24) sin(PI * popWindow) else exp(-popWindow * 4.2)
            val wave = (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2) * env
            out[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return out
    }

    private fun synthDucky(): ShortArray {
        val durationSec = 0.42
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val local = if (t < 0.19) t / 0.19 else ((t - 0.22) / 0.20).coerceIn(0.0, 1.0)
            val active = t < 0.19 || t >= 0.22
            val freq = if (t < 0.19) {
                1150.0 + 950.0 * sin(PI * local)
            } else {
                1300.0 + 1050.0 * sin(PI * local)
            }
            phase += 2.0 * PI * freq / sampleRate
            val env = if (!active) 0.0 else sin(PI * local)
            val harmonic = sin(phase) * 0.72 + sin(phase * 2.0) * 0.28
            out[i] = (harmonic * env * Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return out
    }

    private fun synthSadTrombone(): ShortArray {
        val notes = listOf(
            Triple(311.13, 0.0, 0.28),
            Triple(293.66, 0.30, 0.28),
            Triple(277.18, 0.60, 0.28),
            Triple(261.63, 0.90, 0.68),
        )
        val durationSec = 1.62
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((idx, note) in notes.withIndex()) {
                val (baseFreq, start, len) = note
                if (t >= start && t < start + len) {
                    val local = (t - start) / len
                    val freq = if (idx == 3) {
                        baseFreq * (1.0 - 0.09 * local) + 6.5 * sin(2.0 * PI * 6.5 * t)
                    } else {
                        baseFreq * (1.0 - 0.015 * local)
                    }
                    phase += 2.0 * PI * freq / sampleRate
                    val env = when {
                        local < 0.08 -> local / 0.08
                        local > 0.82 -> (1.0 - local) / 0.18
                        else -> 1.0
                    }
                    sample = (sin(phase) * 0.55 + sin(phase * 2.0) * 0.28 + sin(phase * 3.0) * 0.17) * env
                }
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        return out
    }

    private fun synthBubbles(): ShortArray {
        val durationSec = 0.72
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val drops = listOf(
            Triple(0.00, 0.13, 280.0),
            Triple(0.14, 0.14, 390.0),
            Triple(0.30, 0.15, 340.0),
            Triple(0.46, 0.22, 480.0),
        )
        for ((start, len, f0) in drops) {
            val startIdx = (start * sampleRate).toInt()
            val lenIdx = (len * sampleRate).toInt()
            var phase = 0.0
            for (j in 0 until lenIdx) {
                val idx = startIdx + j
                if (idx >= count) break
                val p = j.toDouble() / lenIdx
                val freq = f0 + f0 * 1.45 * p * p
                phase += 2.0 * PI * freq / sampleRate
                val env = sin(PI * p)
                val v = sin(phase) * env * 0.78
                val mixed = (out[idx] / Short.MAX_VALUE.toDouble() + v).coerceIn(-1.0, 1.0)
                out[idx] = (mixed * Short.MAX_VALUE * 0.75).toInt().toShort()
            }
        }
        return out
    }

    private fun synthFanfare(): ShortArray {
        val notes = listOf(
            Triple(523.25, 0.00, 0.13),
            Triple(659.25, 0.14, 0.13),
            Triple(783.99, 0.28, 0.13),
            Triple(1046.5, 0.42, 0.46),
        )
        val durationSec = 0.92
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((freq, start, len) in notes) {
                if (t >= start && t < start + len) {
                    val p = (t - start) / len
                    phase += 2.0 * PI * freq / sampleRate
                    val env = if (p < 0.08) p / 0.08 else exp(-(p - 0.08) * 2.1)
                    sample = (sin(phase) * 0.6 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.15) * env
                }
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.70).toInt().toShort()
        }
        return out
    }

    private fun synthSonar(): ShortArray {
        val durationSec = 1.05
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val ping1 = sin(2.0 * PI * 1180.0 * t) * exp(-t * 5.2)
            val ping2 = if (t > 0.35) {
                sin(2.0 * PI * 1180.0 * (t - 0.35)) * exp(-(t - 0.35) * 6.0) * 0.45
            } else {
                0.0
            }
            out[i] = ((ping1 + ping2).coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.68).toInt().toShort()
        }
        return out
    }

    private fun synthLaser(): ShortArray {
        val durationSec = 0.36
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = 1800.0 * exp(-p * 3.4) + 140.0
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - p).coerceAtLeast(0.0)
            val wave = (sin(phase) * 0.7 + sin(phase * 1.5) * 0.3) * env
            out[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        return out
    }

    private fun synthPoliteCough(): ShortArray {
        val durationSec = 0.56
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(7)
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val burst1 = if (t < 0.17) sin(PI * (t / 0.17)) else 0.0
            val burst2 = if (t in 0.24..0.48) sin(PI * ((t - 0.24) / 0.24)) else 0.0
            val env = burst1 * 0.85 + burst2
            val noise = rng.nextDouble(-1.0, 1.0)
            lp += 0.22 * (noise - lp)
            val vocal = sin(2.0 * PI * 195.0 * t) * 0.45 + lp * 0.9
            out[i] = ((vocal * env).coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.75).toInt().toShort()
        }
        return out
    }

    private fun synthBaDumTss(): ShortArray {
        val durationSec = 0.95
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(101)
        var prevNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            // "Ba" tom hit at 0.00s
            if (t < 0.16) {
                val freq = 165.0 * exp(-t * 8.0) + 60.0
                sample += sin(2.0 * PI * freq * t) * exp(-t * 16.0) * 0.85
            }
            // "Dum" snare hit at 0.18s
            if (t in 0.18..0.38) {
                val lt = t - 0.18
                val body = sin(2.0 * PI * (210.0 * exp(-lt * 6.0) + 95.0) * lt)
                val snap = rng.nextDouble(-1.0, 1.0) * 0.45
                sample += (body * 0.65 + snap) * exp(-lt * 14.0)
            }
            // "Tss!" sparkling cymbal crash at 0.40s
            if (t >= 0.40) {
                val lt = t - 0.40
                val white = rng.nextDouble(-1.0, 1.0)
                val hp = white - prevNoise * 0.85
                prevNoise = white
                val shimmer = sin(2.0 * PI * 5400.0 * lt) * 0.25 + sin(2.0 * PI * 7800.0 * lt) * 0.15
                sample += (hp * 0.85 + shimmer) * exp(-lt * 4.8) * 0.72
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.8).toInt().toShort()
        }
        return out
    }

    private fun synthCartoonBoing(): ShortArray {
        val durationSec = 0.68
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            val wobble = 95.0 * sin(2.0 * PI * 18.0 * t) * exp(-p * 2.2)
            val freq = 140.0 + 280.0 * p + wobble
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-p * 2.8) * (if (p < 0.05) p / 0.05 else 1.0)
            val wave = (sin(phase) * 0.65 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.1) * env
            out[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.78).toInt().toShort()
        }
        return out
    }

    private fun synthTootTrumpet(): ShortArray {
        val durationSec = 0.52
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            val freq = 220.0 + 45.0 * sin(PI * p) + 12.0 * sin(2.0 * PI * 28.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val env = when {
                p < 0.10 -> p / 0.10
                p > 0.78 -> (1.0 - p) / 0.22
                else -> 1.0
            }
            // Cheeky buzzy kazoo/party horn waveform
            val raw = sin(phase) * 0.45 + sin(phase * 2.0) * 0.30 + sin(phase * 3.0) * 0.18 + sin(phase * 5.0) * 0.10
            out[i] = (raw * env * Short.MAX_VALUE * 0.75).toInt().toShort()
        }
        return out
    }

    private fun synthAirHorn(): ShortArray {
        val blasts = listOf(
            0.00 to 0.14,
            0.18 to 0.14,
            0.36 to 0.48,
        )
        val durationSec = 0.88
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((start, len) in blasts) {
                if (t >= start && t < start + len) {
                    val lt = t - start
                    val p = lt / len
                    val env = if (p < 0.08) p / 0.08 else if (p > 0.82) (1.0 - p) / 0.18 else 1.0
                    // Classic detuned triad horn chord
                    val h1 = sin(2.0 * PI * 440.0 * lt) + 0.5 * sin(2.0 * PI * 880.0 * lt)
                    val h2 = sin(2.0 * PI * 554.37 * lt) + 0.4 * sin(2.0 * PI * 1108.7 * lt)
                    val h3 = sin(2.0 * PI * 662.0 * lt) * 0.65
                    sample = ((h1 + h2 + h3) / 3.2) * env
                }
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        return out
    }

    private fun synthSlideWhistle(): ShortArray {
        val durationSec = 0.72
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = if (p < 0.5) {
                520.0 + 1380.0 * (p * 2.0)
            } else {
                1900.0 - 1420.0 * ((p - 0.5) * 2.0)
            }
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * p)
            val tone = (sin(phase) * 0.86 + sin(phase * 2.0) * 0.14) * env
            out[i] = (tone.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.66).toInt().toShort()
        }
        return out
    }

    private fun synthPipeClank(): ShortArray {
        val durationSec = 0.75
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Inharmonic metallic pipe partials
            val s1 = sin(2.0 * PI * 318.0 * t) * exp(-t * 5.0)
            val s2 = sin(2.0 * PI * 762.0 * t) * exp(-t * 7.5) * 0.7
            val s3 = sin(2.0 * PI * 1340.0 * t) * exp(-t * 10.5) * 0.45
            val s4 = sin(2.0 * PI * 2110.0 * t) * exp(-t * 14.0) * 0.25
            val sum = (s1 + s2 + s3 + s4) * 0.55
            out[i] = (sum.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.82).toInt().toShort()
        }
        return out
    }

    private fun synthLevelUp(): ShortArray {
        val notes = listOf(
            Triple(523.25, 0.00, 0.11), // C5
            Triple(659.25, 0.10, 0.11), // E5
            Triple(783.99, 0.20, 0.11), // G5
            Triple(1046.5, 0.30, 0.14), // C6
            Triple(1318.5, 0.43, 0.42), // E6 sparkle finish
        )
        val durationSec = 0.90
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((freq, start, len) in notes) {
                if (t >= start && t < start + len) {
                    val lt = t - start
                    val p = lt / len
                    val env = if (p < 0.06) p / 0.06 else exp(-(p - 0.06) * 2.8)
                    val tone = sin(2.0 * PI * freq * lt) * 0.65 +
                        sin(2.0 * PI * freq * 2.0 * lt) * 0.25 +
                        sin(2.0 * PI * freq * 3.0 * lt) * 0.10
                    sample += tone * env * 0.72
                }
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.76).toInt().toShort()
        }
        return out
    }

    private fun synthQuizCorrect(): ShortArray {
        val durationSec = 0.34
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = if (t < 0.14) 660.0 else 990.0
            val localT = if (t < 0.14) t else t - 0.14
            val env = exp(-localT * 10.0)
            val sample = (sin(2.0 * PI * freq * t) * 0.75 + sin(4.0 * PI * freq * t) * 0.25) * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return out
    }

    private fun synthQuizWrong(): ShortArray {
        val durationSec = 0.38
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = 230.0 - 95.0 * p + 35.0 * sin(2.0 * PI * 16.0 * p)
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - p)
            out[i] = (sin(phase) * env * Short.MAX_VALUE * 0.70).toInt().toShort()
        }
        return out
    }

    private fun synthPaperRip(): ShortArray {
        val durationSec = 0.08
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(System.nanoTime())
        var prev = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val white = rng.nextDouble(-1.0, 1.0)
            val highPass = white - prev * 0.75
            prev = white
            val env = sin(PI * p)
            out[i] = ((highPass * env).coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.48).toInt().toShort()
        }
        return out
    }
}

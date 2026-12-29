package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.flushBrainDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flushbrain_prefs"
)

data class UserPreferences(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val remindersEnabled: Boolean = false,
    val reminderFrequency: ReminderFrequency = ReminderFrequency.EVERY_4_HOURS,
    val flushes: Double = 0.0,
    val lifetimeFlushes: Double = 0.0,
    val totalTaps: Int = 0,
    val upgradeCounts: Map<String, Int> = emptyMap(),
    val lastActiveEpochMs: Long = 0L,
    val totalXp: Int = 0,
    val autoXpLevel: Int = 0,
    val xpBoosterTaps: Int = 0,
    val quizzesCompleted: Int = 0,
    val bestToiletIq: Int = 0,
    val completedQuizPackIds: Set<String> = emptySet(),
    val favoriteWisdomIds: Set<String> = emptySet(),
    val bestTpSeconds: Float? = null,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_FREQUENCY = stringPreferencesKey("reminder_frequency")
        val FLUSHES = doublePreferencesKey("flushes_balance")
        val LIFETIME_FLUSHES = doublePreferencesKey("lifetime_flushes")
        val TOTAL_TAPS = intPreferencesKey("total_taps")
        val UPGRADE_COUNTS = stringPreferencesKey("upgrade_counts_csv")
        val LAST_ACTIVE_EPOCH_MS = longPreferencesKey("last_active_epoch_ms")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val AUTO_XP_LEVEL = intPreferencesKey("auto_xp_level")
        val XP_BOOSTER_TAPS = intPreferencesKey("xp_booster_taps")
        val QUIZZES_COMPLETED = intPreferencesKey("quizzes_completed")
        val BEST_TOILET_IQ = intPreferencesKey("best_toilet_iq")
        val COMPLETED_QUIZ_PACKS = stringSetPreferencesKey("completed_quiz_packs")
        val FAVORITE_WISDOM_IDS = stringSetPreferencesKey("favorite_wisdom_ids")
        val BEST_TP_SECONDS = floatPreferencesKey("best_tp_seconds")
    }

    val preferencesFlow: Flow<UserPreferences> = context.flushBrainDataStore.data.map { prefs ->
        val rawBestTp = prefs[Keys.BEST_TP_SECONDS] ?: -1f
        val freqId = prefs[Keys.REMINDER_FREQUENCY]
        UserPreferences(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            reminderFrequency = ReminderFrequency.fromId(freqId),
            flushes = prefs[Keys.FLUSHES] ?: 0.0,
            lifetimeFlushes = prefs[Keys.LIFETIME_FLUSHES] ?: 0.0,
            totalTaps = prefs[Keys.TOTAL_TAPS] ?: 0,
            upgradeCounts = decodeCounts(prefs[Keys.UPGRADE_COUNTS]),
            lastActiveEpochMs = prefs[Keys.LAST_ACTIVE_EPOCH_MS] ?: 0L,
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            autoXpLevel = prefs[Keys.AUTO_XP_LEVEL] ?: 0,
            xpBoosterTaps = prefs[Keys.XP_BOOSTER_TAPS] ?: 0,
            quizzesCompleted = prefs[Keys.QUIZZES_COMPLETED] ?: 0,
            bestToiletIq = prefs[Keys.BEST_TOILET_IQ] ?: 0,
            completedQuizPackIds = prefs[Keys.COMPLETED_QUIZ_PACKS] ?: emptySet(),
            favoriteWisdomIds = prefs[Keys.FAVORITE_WISDOM_IDS] ?: emptySet(),
            bestTpSeconds = if (rawBestTp > 0f) rawBestTp else null,
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.flushBrainDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.flushBrainDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setReminders(enabled: Boolean, frequency: ReminderFrequency) {
        context.flushBrainDataStore.edit {
            it[Keys.REMINDERS_ENABLED] = enabled
            it[Keys.REMINDER_FREQUENCY] = frequency.id
        }
    }

    suspend fun saveClickerProgress(
        flushes: Double,
        lifetimeFlushes: Double,
        totalTaps: Int,
        upgradeCounts: Map<String, Int>,
        totalXp: Int,
        autoXpLevel: Int,
        xpBoosterTaps: Int,
        nowEpochMs: Long,
    ) {
        context.flushBrainDataStore.edit { prefs ->
            prefs[Keys.FLUSHES] = flushes
            prefs[Keys.LIFETIME_FLUSHES] = lifetimeFlushes
            prefs[Keys.TOTAL_TAPS] = totalTaps
            prefs[Keys.UPGRADE_COUNTS] = encodeCounts(upgradeCounts)
            prefs[Keys.TOTAL_XP] = totalXp
            prefs[Keys.AUTO_XP_LEVEL] = autoXpLevel
            prefs[Keys.XP_BOOSTER_TAPS] = xpBoosterTaps
            prefs[Keys.LAST_ACTIVE_EPOCH_MS] = nowEpochMs
        }
    }

    suspend fun recordQuizCompletion(packId: String, estimatedIq: Int) {
        context.flushBrainDataStore.edit { prefs ->
            prefs[Keys.QUIZZES_COMPLETED] = (prefs[Keys.QUIZZES_COMPLETED] ?: 0) + 1
            val currentBest = prefs[Keys.BEST_TOILET_IQ] ?: 0
            if (estimatedIq > currentBest) {
                prefs[Keys.BEST_TOILET_IQ] = estimatedIq
            }
            val currentPacks = prefs[Keys.COMPLETED_QUIZ_PACKS] ?: emptySet()
            prefs[Keys.COMPLETED_QUIZ_PACKS] = currentPacks + packId
        }
    }

    suspend fun toggleFavoriteWisdom(wisdomId: String) {
        context.flushBrainDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_WISDOM_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_WISDOM_IDS] = if (wisdomId in current) {
                current - wisdomId
            } else {
                current + wisdomId
            }
        }
    }

    suspend fun recordTpBest(seconds: Float) {
        context.flushBrainDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_TP_SECONDS] ?: -1f
            if (currentBest <= 0f || seconds < currentBest) {
                prefs[Keys.BEST_TP_SECONDS] = seconds
            }
        }
    }

    private fun encodeCounts(counts: Map<String, Int>): String {
        return counts.entries
            .filter { it.value > 0 }
            .joinToString(",") { "${it.key}:${it.value}" }
    }

    private fun decodeCounts(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = mutableMapOf<String, Int>()
        raw.split(",").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val qty = parts[1].toIntOrNull()
                if (qty != null && qty > 0) {
                    result[parts[0]] = qty
                }
            }
        }
        return result
    }
}

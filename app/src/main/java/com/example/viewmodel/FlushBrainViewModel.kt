package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.LooSound
import com.example.audio.LooSoundSynthesizer
import com.example.data.ClickerCatalog
import com.example.data.ClickerUpgrade
import com.example.data.FlushBrainContent
import com.example.data.LevelProgress
import com.example.data.QuizPack
import com.example.data.QuizQuestion
import com.example.data.ReminderFrequency
import com.example.data.StupidityRank
import com.example.data.ToiletWisdom
import com.example.data.UpgradeFilter
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.WisdomCategory
import com.example.notifications.ThroneNotificationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FlushBrainTab {
    THRONE,
    QUIZ,
    SOUNDFX,
    WISDOM,
}

sealed interface QuizStage {
    data object PackSelection : QuizStage
    data class Playing(
        val pack: QuizPack,
        val questions: List<QuizQuestion>,
        val currentIndex: Int,
        val selectedOptionIndex: Int?,
        val correctCount: Int,
        val streak: Int,
        val earnedXpThisRun: Int,
        val earnedFlushesThisRun: Long,
    ) : QuizStage

    data class Completed(
        val pack: QuizPack,
        val correctCount: Int,
        val totalCount: Int,
        val estimatedIq: Int,
        val verdictTitle: String,
        val totalXpEarned: Int,
        val totalFlushesEarned: Long,
    ) : QuizStage
}

data class TpChallengeState(
    val sheetsUnrolled: Int = 0,
    val targetSheets: Int = 50,
    val isActive: Boolean = false,
    val isFinished: Boolean = false,
    val elapsedTenths: Int = 0,
    val lastRewardXp: Int = 0,
    val lastRewardFlushes: Long = 0L,
)

data class OfflineEarningsBanner(
    val flushesEarned: Long,
    val awaySeconds: Long,
)

data class LevelUpCelebration(
    val newLevel: Int,
    val title: String,
    val perk: String,
    val multiplierPercent: Int,
)

data class TapFloatingPopup(
    val id: Long,
    val text: String,
    val horizontalBias: Float,
)

data class FlushBrainUiState(
    val selectedTab: FlushBrainTab = FlushBrainTab.THRONE,
    val preferences: UserPreferences = UserPreferences(),
    // Clicker economy
    val flushes: Double = 0.0,
    val lifetimeFlushes: Double = 0.0,
    val totalTaps: Int = 0,
    val upgradeCounts: Map<String, Int> = emptyMap(),
    val selectedUpgradeFilter: UpgradeFilter = UpgradeFilter.ALL,
    val feverCharge: Float = 0f,
    val isFeverActive: Boolean = false,
    val tapPopups: List<TapFloatingPopup> = emptyList(),
    val offlineEarnings: OfflineEarningsBanner? = null,
    // Level & XP
    val totalXp: Int = 0,
    val levelProgress: LevelProgress = FlushBrainContent.levelProgressForXp(0),
    val levelUpCelebration: LevelUpCelebration? = null,
    val recentXpPopup: Int? = null,
    val recentXpToken: Int = 0,
    // Throne extras
    val stupidityLevel: Int = 18,
    val currentRank: StupidityRank = FlushBrainContent.rankForLevel(18),
    val isFlushing: Boolean = false,
    val currentThought: ToiletWisdom = FlushBrainContent.wisdomLibrary.first(),
    val timerSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    // Reminders UI
    val showRemindersSheet: Boolean = false,
    val reminderStatusMessage: String? = null,
    // Quiz
    val quizStage: QuizStage = QuizStage.PackSelection,
    // SoundFX & Custom Mixer
    val activeSound: LooSound? = null,
    val soundPulseToken: Int = 0,
    val isChaosRunning: Boolean = false,
    val isRecordingMix: Boolean = false,
    val customMixSlots: List<LooSound> = emptyList(),
    val isPlayingCustomMix: Boolean = false,
    // Wisdom & TP
    val selectedWisdomCategory: WisdomCategory = WisdomCategory.ALL,
    val revealedRiddleIds: Set<String> = emptySet(),
    val tpChallenge: TpChallengeState = TpChallengeState(),
) {
    val levelMultiplier: Double
        get() = ClickerCatalog.levelMultiplier(levelProgress.level)

    val flushesPerTap: Double
        get() {
            val base = ClickerCatalog.baseTapPower(upgradeCounts) * levelMultiplier
            return if (isFeverActive) base * 2.0 else base
        }

    val flushesPerSecond: Double
        get() = ClickerCatalog.baseAutoPerSecond(upgradeCounts) * levelMultiplier
}

class FlushBrainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefsRepo = UserPreferencesRepository(appContext)
    private val soundSynth = LooSoundSynthesizer()

    private val _uiState = MutableStateFlow(FlushBrainUiState())
    val uiState: StateFlow<FlushBrainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var flushAnimJob: Job? = null
    private var chaosJob: Job? = null
    private var customMixJob: Job? = null
    private var tpTimerJob: Job? = null
    private var autoTickJob: Job? = null
    private var feverJob: Job? = null
    private var demoReminderJob: Job? = null
    private var thoughtCursor = 0
    private var popupSeq = 0L
    private var dirtyTicks = 0
    private var numbLegsNotified = false

    init {
        ThroneNotificationManager.ensureChannel(appContext)
        initializeFromPreferences()
        startAutoClickerLoop()
    }

    private fun initializeFromPreferences() {
        viewModelScope.launch {
            val initial = prefsRepo.preferencesFlow.first()
            val levelInfo = FlushBrainContent.levelProgressForXp(initial.totalXp)
            val ratePerSec = ClickerCatalog.baseAutoPerSecond(initial.upgradeCounts) *
                ClickerCatalog.levelMultiplier(levelInfo.level)

            // Calculate background / offline auto-click earnings (capped at 8 hours)
            val nowMs = System.currentTimeMillis()
            var offlineBanner: OfflineEarningsBanner? = null
            var startingFlushes = initial.flushes
            var startingLifetime = initial.lifetimeFlushes

            if (initial.lastActiveEpochMs > 0L && ratePerSec > 0.0) {
                val awaySec = ((nowMs - initial.lastActiveEpochMs) / 1000L).coerceIn(0L, 8L * 3600L)
                if (awaySec >= 5L) {
                    val earned = (ratePerSec * awaySec).toLong()
                    if (earned > 0L) {
                        startingFlushes += earned
                        startingLifetime += earned
                        offlineBanner = OfflineEarningsBanner(
                            flushesEarned = earned,
                            awaySeconds = awaySec,
                        )
                    }
                }
            }

            _uiState.update {
                it.copy(
                    preferences = initial,
                    flushes = startingFlushes,
                    lifetimeFlushes = startingLifetime,
                    totalTaps = initial.totalTaps,
                    upgradeCounts = initial.upgradeCounts,
                    totalXp = initial.totalXp,
                    levelProgress = levelInfo,
                    offlineEarnings = offlineBanner,
                )
            }

            if (offlineBanner != null) {
                persistClickerSnapshot()
            }

            // Continue observing toggles / favorites / quiz bests
            prefsRepo.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
    }

    private fun startAutoClickerLoop() {
        autoTickJob?.cancel()
        autoTickJob = viewModelScope.launch {
            while (true) {
                delay(100L) // 10 Hz smooth counter tick
                val state = _uiState.value
                val perSec = state.flushesPerSecond
                val decayFever = if (!state.isFeverActive && state.feverCharge > 0f) {
                    (state.feverCharge - 0.008f).coerceAtLeast(0f)
                } else {
                    state.feverCharge
                }

                if (perSec > 0.0) {
                    val delta = perSec * 0.1
                    _uiState.update { s ->
                        s.copy(
                            flushes = s.flushes + delta,
                            lifetimeFlushes = s.lifetimeFlushes + delta,
                            feverCharge = decayFever,
                        )
                    }
                    dirtyTicks++
                } else if (decayFever != state.feverCharge) {
                    _uiState.update { it.copy(feverCharge = decayFever) }
                }

                if (dirtyTicks >= 20) { // Persist every ~2s when earning
                    dirtyTicks = 0
                    persistClickerSnapshot()
                }
            }
        }
    }

    fun selectTab(tab: FlushBrainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleSound() {
        val next = !_uiState.value.preferences.soundEnabled
        viewModelScope.launch { prefsRepo.setSoundEnabled(next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.preferences.hapticsEnabled
        viewModelScope.launch { prefsRepo.setHapticsEnabled(next) }
    }

    fun dismissOfflineBanner() {
        _uiState.update { it.copy(offlineEarnings = null) }
    }

    fun dismissLevelUpCelebration() {
        _uiState.update { it.copy(levelUpCelebration = null) }
    }

    // Main Clicker Tap Action!
    fun tapToiletClicker() {
        val state = _uiState.value
        val gain = state.flushesPerTap
        val nextTaps = state.totalTaps + 1

        // Crisp sound feedback: light bubble bloop on rapid taps, joyful plunger every 10th tap
        val tapSound = when {
            state.isFeverActive && nextTaps % 5 == 0 -> LooSound.BUBBLE_BLOOP
            nextTaps % 12 == 0 -> LooSound.TURBO_PLUNGER
            else -> LooSound.TP_RIP
        }
        playSoundIfEnabled(tapSound)

        val nextFever = if (state.isFeverActive) {
            1f
        } else {
            (state.feverCharge + 0.055f).coerceAtMost(1f)
        }
        val triggeredFever = !state.isFeverActive && nextFever >= 1f

        val popupId = ++popupSeq
        val formattedGain = if (gain >= 10.0) {
            "+${ClickerCatalog.formatCompact(gain)}"
        } else {
            "+${String.format(java.util.Locale.US, "%.1f", gain).removeSuffix(".0")}"
        }
        val bias = ((popupId % 7).toFloat() - 3f) / 4f
        val newPopup = TapFloatingPopup(id = popupId, text = formattedGain, horizontalBias = bias)

        val xpGain = if (nextTaps % 4 == 0) 3 else 1
        val nextStupidity = ((state.stupidityLevel + 1) % 100).let { if (it < 10) 15 else it }

        _uiState.update { s ->
            s.copy(
                flushes = s.flushes + gain,
                lifetimeFlushes = s.lifetimeFlushes + gain,
                totalTaps = nextTaps,
                feverCharge = nextFever,
                isFeverActive = s.isFeverActive || triggeredFever,
                stupidityLevel = nextStupidity,
                currentRank = FlushBrainContent.rankForLevel(nextStupidity),
                tapPopups = (s.tapPopups + newPopup).takeLast(6),
            )
        }

        awardXp(xpGain, showPopup = false)
        dirtyTicks += 4

        viewModelScope.launch {
            delay(750L)
            _uiState.update { s -> s.copy(tapPopups = s.tapPopups.filterNot { it.id == popupId }) }
        }

        if (triggeredFever) {
            playSoundIfEnabled(LooSound.AIR_HORN)
            awardXp(15, showPopup = true)
            feverJob?.cancel()
            feverJob = viewModelScope.launch {
                delay(7000L)
                _uiState.update { it.copy(isFeverActive = false, feverCharge = 0f) }
            }
        }
    }

    fun buyUpgrade(upgrade: ClickerUpgrade) {
        val state = _uiState.value
        val owned = state.upgradeCounts[upgrade.id] ?: 0
        val cost = upgrade.costForOwned(owned)
        if (state.flushes < cost) return

        playSoundIfEnabled(LooSound.ROYAL_FANFARE)
        val updatedCounts = state.upgradeCounts.toMutableMap().apply {
            put(upgrade.id, owned + 1)
        }
        _uiState.update { s ->
            s.copy(
                flushes = (s.flushes - cost).coerceAtLeast(0.0),
                upgradeCounts = updatedCounts,
            )
        }
        awardXp(upgrade.xpPerPurchase, showPopup = true)
        persistClickerSnapshot()
    }

    fun selectUpgradeFilter(filter: UpgradeFilter) {
        _uiState.update { it.copy(selectedUpgradeFilter = filter) }
    }

    // Flush for next absurd thought (also awards bonus clicks + XP!)
    fun pullFlushForThought() {
        if (_uiState.value.isFlushing) return
        playSoundIfEnabled(LooSound.MEGA_FLUSH)

        val library = FlushBrainContent.wisdomLibrary.filter { it.category != WisdomCategory.BAD_RIDDLE }
        thoughtCursor = (thoughtCursor + 1) % library.size
        val nextThought = library[thoughtCursor]
        val bonusFlushes = (_uiState.value.flushesPerTap * 3.0).coerceAtLeast(5.0)

        _uiState.update { state ->
            val nextLevel = ((state.stupidityLevel + 9) % 100).let { if (it < 12) it + 15 else it }
            state.copy(
                flushes = state.flushes + bonusFlushes,
                lifetimeFlushes = state.lifetimeFlushes + bonusFlushes,
                stupidityLevel = nextLevel,
                currentRank = FlushBrainContent.rankForLevel(nextLevel),
                isFlushing = true,
                currentThought = nextThought,
            )
        }
        awardXp(15, showPopup = true)
        persistClickerSnapshot()

        flushAnimJob?.cancel()
        flushAnimJob = viewModelScope.launch {
            delay(1000L)
            _uiState.update { it.copy(isFlushing = false) }
        }
    }

    // Reminders & Notification Controls
    fun openRemindersSheet() {
        _uiState.update { it.copy(showRemindersSheet = true, reminderStatusMessage = null) }
    }

    fun closeRemindersSheet() {
        _uiState.update { it.copy(showRemindersSheet = false) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        val freq = _uiState.value.preferences.reminderFrequency
        viewModelScope.launch {
            prefsRepo.setReminders(enabled, freq)
        }
        if (enabled) {
            ThroneNotificationManager.scheduleRepeatingReminder(appContext, freq)
            _uiState.update {
                it.copy(
                    reminderStatusMessage = appContext.getString(
                        R.string.reminder_status_enabled,
                        freq.label,
                    )
                )
            }
        } else {
            ThroneNotificationManager.cancelReminders(appContext)
            _uiState.update { it.copy(reminderStatusMessage = null) }
        }
    }

    fun selectReminderFrequency(frequency: ReminderFrequency) {
        val enabled = _uiState.value.preferences.remindersEnabled
        viewModelScope.launch {
            prefsRepo.setReminders(enabled, frequency)
        }
        if (enabled) {
            ThroneNotificationManager.scheduleRepeatingReminder(appContext, frequency)
            _uiState.update {
                it.copy(
                    reminderStatusMessage = appContext.getString(
                        R.string.reminder_status_enabled,
                        frequency.label,
                    )
                )
            }
        }
    }

    fun onNotificationPermissionDenied() {
        _uiState.update {
            it.copy(reminderStatusMessage = appContext.getString(R.string.reminder_status_denied))
        }
    }

    fun sendReminderNotificationNow() {
        val sent = ThroneNotificationManager.showReminderNotification(appContext)
        if (sent) {
            playSoundIfEnabled(LooSound.BUBBLE_BLOOP)
            awardXp(10, showPopup = true)
            _uiState.update {
                it.copy(reminderStatusMessage = appContext.getString(R.string.reminder_status_sent))
            }
        } else {
            onNotificationPermissionDenied()
        }
    }

    fun scheduleDemoReminderIn10Seconds() {
        if (!ThroneNotificationManager.hasNotificationPermission(appContext)) {
            onNotificationPermissionDenied()
            return
        }
        ThroneNotificationManager.scheduleQuickDemoReminder(appContext, delaySeconds = 10)
        // Also ensure immediate delivery if app stays foregrounded
        demoReminderJob?.cancel()
        demoReminderJob = viewModelScope.launch {
            delay(10_000L)
            ThroneNotificationManager.showReminderNotification(
                context = appContext,
                title = appContext.getString(R.string.notif_demo_title),
                body = appContext.getString(R.string.notif_demo_body),
            )
        }
        _uiState.update {
            it.copy(reminderStatusMessage = appContext.getString(R.string.reminder_status_scheduled_10s))
        }
    }

    // Throne Timer
    fun toggleThroneTimer() {
        val running = _uiState.value.isTimerRunning
        if (running) {
            timerJob?.cancel()
            _uiState.update { it.copy(isTimerRunning = false) }
        } else {
            _uiState.update { it.copy(isTimerRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val nextSec = _uiState.value.timerSeconds + 1
                    _uiState.update { state ->
                        val bonusLevel = if (nextSec % 30 == 0) {
                            (state.stupidityLevel + 3).coerceAtMost(99)
                        } else {
                            state.stupidityLevel
                        }
                        state.copy(
                            timerSeconds = nextSec,
                            stupidityLevel = bonusLevel,
                            currentRank = FlushBrainContent.rankForLevel(bonusLevel),
                        )
                    }
                    if (nextSec == 300 && !numbLegsNotified && _uiState.value.preferences.remindersEnabled) {
                        numbLegsNotified = true
                        ThroneNotificationManager.showReminderNotification(
                            context = appContext,
                            title = appContext.getString(R.string.notif_numb_legs_title),
                            body = appContext.getString(R.string.notif_numb_legs_body),
                        )
                    }
                }
            }
        }
    }

    fun resetThroneTimer() {
        timerJob?.cancel()
        numbLegsNotified = false
        _uiState.update { it.copy(timerSeconds = 0, isTimerRunning = false) }
    }

    // Quiz Actions (Awards Flushes + XP!)
    fun startQuizPack(pack: QuizPack) {
        val packQuestions = FlushBrainContent.quizQuestions.filter { it.pack == pack }
        if (packQuestions.isEmpty()) return
        _uiState.update {
            it.copy(
                quizStage = QuizStage.Playing(
                    pack = pack,
                    questions = packQuestions,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    correctCount = 0,
                    streak = 0,
                    earnedXpThisRun = 0,
                    earnedFlushesThisRun = 0L,
                )
            )
        }
    }

    fun submitQuizAnswer(optionIndex: Int) {
        val currentStage = _uiState.value.quizStage as? QuizStage.Playing ?: return
        if (currentStage.selectedOptionIndex != null) return

        val question = currentStage.questions[currentStage.currentIndex]
        val isCorrect = optionIndex == question.correctIndex
        playSoundIfEnabled(if (isCorrect) LooSound.QUIZ_CORRECT else LooSound.QUIZ_WRONG)

        val xpDelta = if (isCorrect) 25 else 10
        val flushReward = if (isCorrect) {
            (_uiState.value.flushesPerTap * 8.0 + 15.0).toLong()
        } else {
            (_uiState.value.flushesPerTap * 2.0 + 5.0).toLong()
        }

        _uiState.update { state ->
            val nextCorrect = if (isCorrect) currentStage.correctCount + 1 else currentStage.correctCount
            val nextStreak = if (isCorrect) currentStage.streak + 1 else 0
            val deltaStupidity = if (isCorrect) -4 else 11
            val nextLevel = (state.stupidityLevel + deltaStupidity).coerceIn(5, 99)
            state.copy(
                flushes = state.flushes + flushReward,
                lifetimeFlushes = state.lifetimeFlushes + flushReward,
                stupidityLevel = nextLevel,
                currentRank = FlushBrainContent.rankForLevel(nextLevel),
                quizStage = currentStage.copy(
                    selectedOptionIndex = optionIndex,
                    correctCount = nextCorrect,
                    streak = nextStreak,
                    earnedXpThisRun = currentStage.earnedXpThisRun + xpDelta,
                    earnedFlushesThisRun = currentStage.earnedFlushesThisRun + flushReward,
                ),
            )
        }
        awardXp(xpDelta, showPopup = true)
    }

    fun advanceQuizQuestion() {
        val currentStage = _uiState.value.quizStage as? QuizStage.Playing ?: return
        val nextIndex = currentStage.currentIndex + 1
        if (nextIndex < currentStage.questions.size) {
            _uiState.update {
                it.copy(
                    quizStage = currentStage.copy(
                        currentIndex = nextIndex,
                        selectedOptionIndex = null,
                    )
                )
            }
        } else {
            val (iq, verdict) = FlushBrainContent.quizVerdict(
                correct = currentStage.correctCount,
                total = currentStage.questions.size,
            )
            val completionXp = 40
            val completionFlushes = (_uiState.value.flushesPerTap * 15.0 + 40.0).toLong()
            playSoundIfEnabled(if (iq >= 110) LooSound.ROYAL_FANFARE else LooSound.SAD_TROMBONE)

            _uiState.update { state ->
                state.copy(
                    flushes = state.flushes + completionFlushes,
                    lifetimeFlushes = state.lifetimeFlushes + completionFlushes,
                    quizStage = QuizStage.Completed(
                        pack = currentStage.pack,
                        correctCount = currentStage.correctCount,
                        totalCount = currentStage.questions.size,
                        estimatedIq = iq,
                        verdictTitle = verdict,
                        totalXpEarned = currentStage.earnedXpThisRun + completionXp,
                        totalFlushesEarned = currentStage.earnedFlushesThisRun + completionFlushes,
                    ),
                )
            }
            awardXp(completionXp, showPopup = true)
            viewModelScope.launch {
                prefsRepo.recordQuizCompletion(currentStage.pack.id, iq)
            }
            persistClickerSnapshot()
        }
    }

    fun exitQuizToPackSelection() {
        _uiState.update { it.copy(quizStage = QuizStage.PackSelection) }
    }

    // Soundboard & Custom 4-Beat Mixer Actions
    fun triggerSoundPad(sound: LooSound, awardRewards: Boolean = true) {
        playSoundIfEnabled(sound)
        val bonusFlushes = if (awardRewards) (_uiState.value.flushesPerTap * 1.5).coerceAtLeast(2.0) else 0.0

        _uiState.update { state ->
            val updatedMix = if (state.isRecordingMix && sound.isBoardPad) {
                val nextSlots = (state.customMixSlots + sound).take(4)
                nextSlots
            } else {
                state.customMixSlots
            }
            val stillRecording = state.isRecordingMix && updatedMix.size < 4
            val nextLevel = (state.stupidityLevel + 2).coerceAtMost(99)
            state.copy(
                flushes = state.flushes + bonusFlushes,
                lifetimeFlushes = state.lifetimeFlushes + bonusFlushes,
                activeSound = sound,
                soundPulseToken = state.soundPulseToken + 1,
                stupidityLevel = nextLevel,
                currentRank = FlushBrainContent.rankForLevel(nextLevel),
                customMixSlots = updatedMix,
                isRecordingMix = stillRecording,
            )
        }
        if (awardRewards) {
            awardXp(5, showPopup = false)
            dirtyTicks += 3
        }
    }

    fun toggleRecordCustomMix() {
        _uiState.update { state ->
            if (state.isRecordingMix) {
                state.copy(isRecordingMix = false)
            } else {
                state.copy(isRecordingMix = true, customMixSlots = emptyList())
            }
        }
    }

    fun clearCustomMix() {
        customMixJob?.cancel()
        _uiState.update {
            it.copy(customMixSlots = emptyList(), isRecordingMix = false, isPlayingCustomMix = false)
        }
    }

    fun playCustomMix() {
        val slots = _uiState.value.customMixSlots
        if (slots.isEmpty() || _uiState.value.isPlayingCustomMix) return
        _uiState.update { it.copy(isPlayingCustomMix = true, isRecordingMix = false) }
        awardXp(20, showPopup = true)
        val bonus = (_uiState.value.flushesPerTap * 6.0 + 12.0).toLong()
        _uiState.update { it.copy(flushes = it.flushes + bonus, lifetimeFlushes = it.lifetimeFlushes + bonus) }
        persistClickerSnapshot()

        customMixJob?.cancel()
        customMixJob = viewModelScope.launch {
            try {
                for (sound in slots) {
                    triggerSoundPad(sound, awardRewards = false)
                    delay(520L)
                }
            } finally {
                _uiState.update { it.copy(isPlayingCustomMix = false) }
            }
        }
    }

    fun triggerMysterySound() {
        val pads = LooSound.entries.filter { it.isBoardPad }
        triggerSoundPad(pads.random())
    }

    fun triggerChaosCombo() {
        if (_uiState.value.isChaosRunning) return
        val sequence = listOf(
            LooSound.AIR_HORN to 460L,
            LooSound.TURBO_PLUNGER to 440L,
            LooSound.SLIDE_WHISTLE to 480L,
            LooSound.RUBBER_DUCKY to 400L,
            LooSound.MEGA_FLUSH to 1050L,
            LooSound.BA_DUM_TSS to 700L,
        )
        _uiState.update { it.copy(isChaosRunning = true) }
        awardXp(25, showPopup = true)
        val bonus = (_uiState.value.flushesPerTap * 8.0 + 20.0).toLong()
        _uiState.update { it.copy(flushes = it.flushes + bonus, lifetimeFlushes = it.lifetimeFlushes + bonus) }
        persistClickerSnapshot()

        chaosJob?.cancel()
        chaosJob = viewModelScope.launch {
            try {
                for ((sound, waitMs) in sequence) {
                    triggerSoundPad(sound, awardRewards = false)
                    delay(waitMs)
                }
            } finally {
                _uiState.update { it.copy(isChaosRunning = false) }
            }
        }
    }

    // Wisdom & TP Speed Challenge Actions
    fun selectWisdomCategory(category: WisdomCategory) {
        _uiState.update { it.copy(selectedWisdomCategory = category) }
    }

    fun toggleFavoriteWisdom(wisdomId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavoriteWisdom(wisdomId)
        }
    }

    fun toggleRiddleReveal(id: String) {
        val alreadyRevealed = id in _uiState.value.revealedRiddleIds
        _uiState.update { state ->
            val updated = if (alreadyRevealed) {
                state.revealedRiddleIds - id
            } else {
                state.revealedRiddleIds + id
            }
            state.copy(revealedRiddleIds = updated)
        }
        if (!alreadyRevealed) {
            playSoundIfEnabled(LooSound.BA_DUM_TSS)
            val bonus = (_uiState.value.flushesPerTap * 2.0 + 5.0).toLong()
            _uiState.update { it.copy(flushes = it.flushes + bonus, lifetimeFlushes = it.lifetimeFlushes + bonus) }
            awardXp(8, showPopup = true)
        }
    }

    fun setTpTargetSheets(target: Int) {
        tpTimerJob?.cancel()
        _uiState.update {
            it.copy(tpChallenge = TpChallengeState(targetSheets = target))
        }
    }

    fun pullToiletPaperSheet() {
        val current = _uiState.value.tpChallenge
        if (current.isFinished) return

        playSoundIfEnabled(LooSound.TP_RIP)
        val nextSheets = current.sheetsUnrolled + 1

        if (!current.isActive) {
            startTpTimer()
        }

        if (nextSheets >= current.targetSheets) {
            tpTimerJob?.cancel()
            val finalSeconds = (current.elapsedTenths.coerceAtLeast(1)) / 10f
            val rewardXp = when (current.targetSheets) {
                25 -> 30
                100 -> 95
                else -> 55
            }
            val rewardFlushes = (_uiState.value.flushesPerTap * current.targetSheets * 0.8 + 25.0).toLong()
            playSoundIfEnabled(LooSound.ROYAL_FANFARE)

            _uiState.update { state ->
                val boosted = (state.stupidityLevel + 10).coerceAtMost(99)
                state.copy(
                    flushes = state.flushes + rewardFlushes,
                    lifetimeFlushes = state.lifetimeFlushes + rewardFlushes,
                    stupidityLevel = boosted,
                    currentRank = FlushBrainContent.rankForLevel(boosted),
                    tpChallenge = current.copy(
                        sheetsUnrolled = current.targetSheets,
                        isActive = false,
                        isFinished = true,
                        lastRewardXp = rewardXp,
                        lastRewardFlushes = rewardFlushes,
                    ),
                )
            }
            awardXp(rewardXp, showPopup = true)
            if (current.targetSheets == 50) {
                viewModelScope.launch { prefsRepo.recordTpBest(finalSeconds) }
            }
            persistClickerSnapshot()
        } else {
            _uiState.update { state ->
                state.copy(
                    tpChallenge = current.copy(
                        sheetsUnrolled = nextSheets,
                        isActive = true,
                    )
                )
            }
        }
    }

    fun resetTpChallenge() {
        tpTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(tpChallenge = TpChallengeState(targetSheets = state.tpChallenge.targetSheets))
        }
    }

    private fun startTpTimer() {
        tpTimerJob?.cancel()
        tpTimerJob = viewModelScope.launch {
            while (true) {
                delay(100L)
                _uiState.update { state ->
                    if (state.tpChallenge.isActive) {
                        state.copy(
                            tpChallenge = state.tpChallenge.copy(
                                elapsedTenths = state.tpChallenge.elapsedTenths + 1
                            )
                        )
                    } else {
                        state
                    }
                }
            }
        }
    }

    private fun awardXp(deltaXp: Int, showPopup: Boolean) {
        if (deltaXp <= 0) return
        val beforeLevel = _uiState.value.levelProgress.level
        val nextXp = _uiState.value.totalXp + deltaXp
        val nextProgress = FlushBrainContent.levelProgressForXp(nextXp)
        val leveledUp = nextProgress.level > beforeLevel

        if (leveledUp) {
            playSoundIfEnabled(LooSound.LEVEL_UP)
        }

        _uiState.update { state ->
            state.copy(
                totalXp = nextXp,
                levelProgress = nextProgress,
                recentXpPopup = if (showPopup) deltaXp else state.recentXpPopup,
                recentXpToken = if (showPopup) state.recentXpToken + 1 else state.recentXpToken,
                levelUpCelebration = if (leveledUp) {
                    LevelUpCelebration(
                        newLevel = nextProgress.level,
                        title = nextProgress.title,
                        perk = nextProgress.perk,
                        multiplierPercent = ((ClickerCatalog.levelMultiplier(nextProgress.level) - 1.0) * 100).toInt(),
                    )
                } else {
                    state.levelUpCelebration
                },
            )
        }
    }

    fun persistClickerSnapshot() {
        val state = _uiState.value
        viewModelScope.launch {
            prefsRepo.saveClickerProgress(
                flushes = state.flushes,
                lifetimeFlushes = state.lifetimeFlushes,
                totalTaps = state.totalTaps,
                upgradeCounts = state.upgradeCounts,
                totalXp = state.totalXp,
                nowEpochMs = System.currentTimeMillis(),
            )
        }
    }

    private fun playSoundIfEnabled(sound: LooSound) {
        if (_uiState.value.preferences.soundEnabled) {
            soundSynth.play(sound)
        }
    }

    override fun onCleared() {
        persistClickerSnapshot()
        super.onCleared()
        autoTickJob?.cancel()
        timerJob?.cancel()
        flushAnimJob?.cancel()
        chaosJob?.cancel()
        customMixJob?.cancel()
        tpTimerJob?.cancel()
        feverJob?.cancel()
        demoReminderJob?.cancel()
        soundSynth.release()
    }
}

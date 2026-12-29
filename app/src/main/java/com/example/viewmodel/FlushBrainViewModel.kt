package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LooSound
import com.example.audio.LooSoundSynthesizer
import com.example.data.FlushBrainContent
import com.example.data.QuizPack
import com.example.data.QuizQuestion
import com.example.data.StupidityRank
import com.example.data.ToiletWisdom
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.WisdomCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    ) : QuizStage

    data class Completed(
        val pack: QuizPack,
        val correctCount: Int,
        val totalCount: Int,
        val estimatedIq: Int,
        val verdictTitle: String,
    ) : QuizStage
}

data class TpChallengeState(
    val sheetsUnrolled: Int = 0,
    val targetSheets: Int = 50,
    val isActive: Boolean = false,
    val isFinished: Boolean = false,
    val elapsedTenths: Int = 0,
    val bestSeconds: Float? = null,
)

data class FlushBrainUiState(
    val selectedTab: FlushBrainTab = FlushBrainTab.THRONE,
    val preferences: UserPreferences = UserPreferences(),
    val flushCount: Int = 0,
    val stupidityLevel: Int = 18,
    val currentRank: StupidityRank = FlushBrainContent.rankForLevel(18),
    val isFlushing: Boolean = false,
    val currentThought: ToiletWisdom = FlushBrainContent.wisdomLibrary.first(),
    val timerSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val quizStage: QuizStage = QuizStage.PackSelection,
    val activeSound: LooSound? = null,
    val soundPulseToken: Int = 0,
    val isChaosRunning: Boolean = false,
    val selectedWisdomCategory: WisdomCategory = WisdomCategory.ALL,
    val revealedRiddleIds: Set<String> = emptySet(),
    val tpChallenge: TpChallengeState = TpChallengeState(),
)

class FlushBrainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application.applicationContext)
    private val soundSynth = LooSoundSynthesizer()

    private val _uiState = MutableStateFlow(FlushBrainUiState())
    val uiState: StateFlow<FlushBrainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var flushAnimJob: Job? = null
    private var chaosJob: Job? = null
    private var tpTimerJob: Job? = null
    private var thoughtCursor = 0

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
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

    fun pullFlushHandle() {
        if (_uiState.value.isFlushing) return
        playSoundIfEnabled(LooSound.MEGA_FLUSH)

        val library = FlushBrainContent.wisdomLibrary.filter { it.category != WisdomCategory.BAD_RIDDLE }
        thoughtCursor = (thoughtCursor + 1) % library.size
        val nextThought = library[thoughtCursor]

        _uiState.update { state ->
            val nextFlushCount = state.flushCount + 1
            val nextLevel = ((state.stupidityLevel + 9) % 100).let { if (it < 12) it + 15 else it }
            state.copy(
                flushCount = nextFlushCount,
                stupidityLevel = nextLevel,
                currentRank = FlushBrainContent.rankForLevel(nextLevel),
                isFlushing = true,
                currentThought = nextThought,
            )
        }

        flushAnimJob?.cancel()
        flushAnimJob = viewModelScope.launch {
            delay(1100L)
            _uiState.update { it.copy(isFlushing = false) }
        }
    }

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
                    _uiState.update { state ->
                        val nextSec = state.timerSeconds + 1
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
                }
            }
        }
    }

    fun resetThroneTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timerSeconds = 0, isTimerRunning = false) }
    }

    // Quiz actions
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

        _uiState.update { state ->
            val nextCorrect = if (isCorrect) currentStage.correctCount + 1 else currentStage.correctCount
            val nextStreak = if (isCorrect) currentStage.streak + 1 else 0
            val deltaStupidity = if (isCorrect) -4 else 11
            val nextLevel = (state.stupidityLevel + deltaStupidity).coerceIn(5, 99)
            state.copy(
                stupidityLevel = nextLevel,
                currentRank = FlushBrainContent.rankForLevel(nextLevel),
                quizStage = currentStage.copy(
                    selectedOptionIndex = optionIndex,
                    correctCount = nextCorrect,
                    streak = nextStreak,
                ),
            )
        }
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
            playSoundIfEnabled(if (iq >= 110) LooSound.ROYAL_FANFARE else LooSound.SAD_TROMBONE)
            _uiState.update {
                it.copy(
                    quizStage = QuizStage.Completed(
                        pack = currentStage.pack,
                        correctCount = currentStage.correctCount,
                        totalCount = currentStage.questions.size,
                        estimatedIq = iq,
                        verdictTitle = verdict,
                    )
                )
            }
        }
    }

    fun exitQuizToPackSelection() {
        _uiState.update { it.copy(quizStage = QuizStage.PackSelection) }
    }

    // Soundboard actions
    fun triggerSoundPad(sound: LooSound) {
        playSoundIfEnabled(sound)
        _uiState.update {
            it.copy(
                activeSound = sound,
                soundPulseToken = it.soundPulseToken + 1,
                stupidityLevel = (it.stupidityLevel + 2).coerceAtMost(99),
                currentRank = FlushBrainContent.rankForLevel((it.stupidityLevel + 2).coerceAtMost(99)),
            )
        }
    }

    fun triggerChaosCombo() {
        if (_uiState.value.isChaosRunning) return
        val sequence = listOf(
            LooSound.POLITE_COUGH to 450L,
            LooSound.TURBO_PLUNGER to 460L,
            LooSound.RUBBER_DUCKY to 420L,
            LooSound.MEGA_FLUSH to 1100L,
            LooSound.ROYAL_FANFARE to 800L,
        )
        _uiState.update { it.copy(isChaosRunning = true) }
        chaosJob?.cancel()
        chaosJob = viewModelScope.launch {
            try {
                for ((sound, waitMs) in sequence) {
                    triggerSoundPad(sound)
                    delay(waitMs)
                }
            } finally {
                _uiState.update { it.copy(isChaosRunning = false) }
            }
        }
    }

    // Wisdom & TP Mini-Game actions
    fun selectWisdomCategory(category: WisdomCategory) {
        _uiState.update { it.copy(selectedWisdomCategory = category) }
    }

    fun toggleRiddleReveal(id: String) {
        _uiState.update { state ->
            val updated = if (id in state.revealedRiddleIds) {
                state.revealedRiddleIds - id
            } else {
                playSoundIfEnabled(LooSound.BUBBLE_BLOOP)
                state.revealedRiddleIds + id
            }
            state.copy(revealedRiddleIds = updated)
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
            val best = current.bestSeconds?.let { minOf(it, finalSeconds) } ?: finalSeconds
            playSoundIfEnabled(LooSound.ROYAL_FANFARE)
            _uiState.update { state ->
                val boosted = (state.stupidityLevel + 10).coerceAtMost(99)
                state.copy(
                    stupidityLevel = boosted,
                    currentRank = FlushBrainContent.rankForLevel(boosted),
                    tpChallenge = current.copy(
                        sheetsUnrolled = current.targetSheets,
                        isActive = false,
                        isFinished = true,
                        bestSeconds = best,
                    ),
                )
            }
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
            state.copy(
                tpChallenge = TpChallengeState(
                    bestSeconds = state.tpChallenge.bestSeconds
                )
            )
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

    private fun playSoundIfEnabled(sound: LooSound) {
        if (_uiState.value.preferences.soundEnabled) {
            soundSynth.play(sound)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        flushAnimJob?.cancel()
        chaosJob?.cancel()
        tpTimerJob?.cancel()
        soundSynth.release()
    }
}

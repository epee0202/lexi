package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.data.model.Part5Question
import com.epee0202.lexi.data.model.QuestionSourceType
import com.epee0202.lexi.data.repository.LexiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Part5Phase {
    READY,
    ACTIVE,
    SUMMARY
}

data class Part5UiState(
    val phase: Part5Phase = Part5Phase.READY,
    val selectedCategory: String? = null,
    val selectedSessionSize: Int = 10,
    val questions: List<Part5Question> = emptyList(),
    val currentIndex: Int = 0,
    val totalSecondsPerQuestion: Int = AppSettings.DEFAULT_PART5_SECONDS,
    val remainingSeconds: Int = AppSettings.DEFAULT_PART5_SECONDS,
    val selectedChoiceIndex: Int? = null,
    val isTimedOut: Boolean = false,
    val correctCount: Int = 0,
    val wrongCount: Int = 0
) {
    val currentQuestion: Part5Question?
        get() = questions.getOrNull(currentIndex)

    val isAnswered: Boolean
        get() = selectedChoiceIndex != null || isTimedOut
}

class Part5ViewModel(
    private val repository: LexiRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings
    val categories: List<String> = repository.part5Categories

    private val _uiState = MutableStateFlow(
        Part5UiState(
            selectedSessionSize = minOf(10, repository.part5Questions.size),
            totalSecondsPerQuestion = repository.settings.value.part5TimerSeconds,
            remainingSeconds = repository.settings.value.part5TimerSeconds
        )
    )
    val uiState: StateFlow<Part5UiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun availableCountFor(category: String?): Int {
        return if (category == null) {
            repository.part5Questions.size
        } else {
            repository.part5Questions.count { it.category == category }
        }
    }

    fun selectCategory(category: String?) {
        val available = availableCountFor(category).coerceAtLeast(1)
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                selectedSessionSize = state.selectedSessionSize.coerceAtMost(available)
            )
        }
    }

    fun setSessionSize(count: Int) {
        val available = availableCountFor(_uiState.value.selectedCategory).coerceAtLeast(1)
        _uiState.update { it.copy(selectedSessionSize = count.coerceIn(1, available)) }
    }

    fun setTimerSeconds(seconds: Int) {
        repository.setPart5TimerSeconds(seconds)
        _uiState.update {
            it.copy(
                totalSecondsPerQuestion = seconds,
                remainingSeconds = seconds
            )
        }
    }

    fun startDrill() {
        val category = _uiState.value.selectedCategory
        val pool = if (category == null) {
            repository.part5Questions
        } else {
            repository.part5Questions.filter { it.category == category }
        }
        val count = _uiState.value.selectedSessionSize.coerceIn(1, pool.size)
        val seconds = repository.settings.value.part5TimerSeconds
        val sessionQuestions = pool.shuffled().take(count)

        _uiState.value = Part5UiState(
            phase = Part5Phase.ACTIVE,
            selectedCategory = category,
            selectedSessionSize = count,
            questions = sessionQuestions,
            currentIndex = 0,
            totalSecondsPerQuestion = seconds,
            remainingSeconds = seconds,
            selectedChoiceIndex = null,
            isTimedOut = false,
            correctCount = 0,
            wrongCount = 0
        )
        startCountdown(seconds)
    }

    fun selectChoice(choiceIndex: Int) {
        val state = _uiState.value
        if (state.phase != Part5Phase.ACTIVE || state.isAnswered) return
        val question = state.currentQuestion ?: return

        timerJob?.cancel()
        val isCorrect = choiceIndex == question.correctIndex

        _uiState.update {
            it.copy(
                selectedChoiceIndex = choiceIndex,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                wrongCount = it.wrongCount + if (isCorrect) 0 else 1
            )
        }

        viewModelScope.launch {
            repository.recordQuizAnswer(
                questionId = question.id,
                sourceType = QuestionSourceType.PART5,
                modeLabel = "PART5",
                selectedIndex = choiceIndex,
                isCorrect = isCorrect
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        ttsManager.stop()
        if (state.currentIndex < state.questions.lastIndex) {
            val seconds = state.totalSecondsPerQuestion
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    remainingSeconds = seconds,
                    selectedChoiceIndex = null,
                    isTimedOut = false
                )
            }
            startCountdown(seconds)
        } else {
            timerJob?.cancel()
            _uiState.update { it.copy(phase = Part5Phase.SUMMARY) }
        }
    }

    fun returnToReady() {
        timerJob?.cancel()
        ttsManager.stop()
        val seconds = repository.settings.value.part5TimerSeconds
        _uiState.update {
            it.copy(
                phase = Part5Phase.READY,
                totalSecondsPerQuestion = seconds,
                remainingSeconds = seconds,
                selectedChoiceIndex = null,
                isTimedOut = false
            )
        }
    }

    fun speakCompletedSentence() {
        val sentence = _uiState.value.currentQuestion?.completedSentence() ?: return
        ttsManager.speak(sentence)
    }

    private fun startCountdown(seconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                _uiState.update { it.copy(remainingSeconds = remaining) }
            }
            handleTimeout()
        }
    }

    private fun handleTimeout() {
        val state = _uiState.value
        if (state.phase != Part5Phase.ACTIVE || state.isAnswered) return
        val question = state.currentQuestion ?: return

        _uiState.update {
            it.copy(
                isTimedOut = true,
                wrongCount = it.wrongCount + 1
            )
        }

        viewModelScope.launch {
            repository.recordQuizAnswer(
                questionId = question.id,
                sourceType = QuestionSourceType.PART5,
                modeLabel = "PART5",
                selectedIndex = -1,
                isCorrect = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        ttsManager.stop()
    }
}

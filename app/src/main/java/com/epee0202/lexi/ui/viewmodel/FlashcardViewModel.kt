package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.data.model.TtsAccent
import com.epee0202.lexi.data.model.VocabCardWithProgress
import com.epee0202.lexi.data.model.VocabStatus
import com.epee0202.lexi.data.repository.LexiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FlashcardFilter(val labelJa: String) {
    ALL("すべて"),
    UNMASTERED("未学習・まだ"),
    MASTERED("覚えた")
}

data class FlashcardUiState(
    val filter: FlashcardFilter = FlashcardFilter.ALL,
    val queue: List<VocabCardWithProgress> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val sessionMasteredCount: Int = 0,
    val sessionLearningCount: Int = 0,
    val isSessionFinished: Boolean = false
) {
    val currentCard: VocabCardWithProgress?
        get() = queue.getOrNull(currentIndex)
}

class FlashcardViewModel(
    private val repository: LexiRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    val allCards: StateFlow<List<VocabCardWithProgress>> = repository
        .observeVocabCardsWithProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.vocabCards.map { VocabCardWithProgress(it, VocabStatus.UNSEEN, 0) }
        )

    val settings: StateFlow<AppSettings> = repository.settings
    val ttsStatusMessage: StateFlow<String?> = ttsManager.statusMessage

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    init {
        loadQueue(FlashcardFilter.ALL)
    }

    fun selectFilter(filter: FlashcardFilter) {
        loadQueue(filter)
    }

    fun restartDeck() {
        loadQueue(_uiState.value.filter)
    }

    private fun loadQueue(filter: FlashcardFilter) {
        viewModelScope.launch {
            val latest = repository.observeVocabCardsWithProgress().first()
            val filtered = when (filter) {
                FlashcardFilter.ALL -> latest
                FlashcardFilter.UNMASTERED -> latest.filter { it.status != VocabStatus.MASTERED }
                FlashcardFilter.MASTERED -> latest.filter { it.status == VocabStatus.MASTERED }
            }
            _uiState.value = FlashcardUiState(
                filter = filter,
                queue = filtered,
                currentIndex = 0,
                isAnswerRevealed = false,
                sessionMasteredCount = 0,
                sessionLearningCount = 0,
                isSessionFinished = false
            )
        }
    }

    fun toggleReveal() {
        _uiState.update { it.copy(isAnswerRevealed = !it.isAnswerRevealed) }
    }

    fun markCurrentCard(status: VocabStatus) {
        val state = _uiState.value
        val card = state.currentCard ?: return
        ttsManager.stop()

        viewModelScope.launch {
            repository.recordVocabJudgment(card.card.id, status)
        }

        val nextIndex = state.currentIndex + 1
        val finished = nextIndex >= state.queue.size
        _uiState.update {
            it.copy(
                currentIndex = if (finished) it.currentIndex else nextIndex,
                isAnswerRevealed = false,
                sessionMasteredCount = it.sessionMasteredCount + if (status == VocabStatus.MASTERED) 1 else 0,
                sessionLearningCount = it.sessionLearningCount + if (status == VocabStatus.LEARNING) 1 else 0,
                isSessionFinished = finished
            )
        }
    }

    fun speakText(text: String) {
        ttsManager.speak(text)
    }

    fun setAccent(accent: TtsAccent) {
        repository.setTtsAccent(accent)
        ttsManager.setAccent(accent)
    }

    fun clearTtsMessage() {
        ttsManager.clearStatusMessage()
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.stop()
    }
}

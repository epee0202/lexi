package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.model.ReviewQuestionItem
import com.epee0202.lexi.data.model.VocabCardWithProgress
import com.epee0202.lexi.data.model.VocabStatus
import com.epee0202.lexi.data.repository.LexiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReviewTab(val labelJa: String) {
    QUESTIONS("間違えた問題"),
    VOCAB("「まだ」の単語")
}

enum class ReviewSessionMode {
    OVERVIEW,
    QUESTION_DRILL,
    VOCAB_DRILL,
    SUMMARY
}

data class WeaknessReviewUiState(
    val selectedTab: ReviewTab = ReviewTab.QUESTIONS,
    val sessionMode: ReviewSessionMode = ReviewSessionMode.OVERVIEW,
    val questionQueue: List<ReviewQuestionItem> = emptyList(),
    val questionIndex: Int = 0,
    val selectedChoiceIndex: Int? = null,
    val vocabQueue: List<VocabCardWithProgress> = emptyList(),
    val vocabIndex: Int = 0,
    val isVocabRevealed: Boolean = false,
    val clearedCount: Int = 0,
    val remainingAgainCount: Int = 0,
    val summaryTitle: String = ""
) {
    val currentQuestion: ReviewQuestionItem? get() = questionQueue.getOrNull(questionIndex)
    val currentVocab: VocabCardWithProgress? get() = vocabQueue.getOrNull(vocabIndex)
}

class WeaknessReviewViewModel(
    private val repository: LexiRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    val weakQuestions: StateFlow<List<ReviewQuestionItem>> = repository
        .observeWeakQuestions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val weakVocabCards: StateFlow<List<VocabCardWithProgress>> = repository
        .observeWeakVocabCards()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(WeaknessReviewUiState())
    val uiState: StateFlow<WeaknessReviewUiState> = _uiState.asStateFlow()

    fun selectTab(tab: ReviewTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun startQuestionReview() {
        val list = weakQuestions.value
        if (list.isEmpty()) return
        _uiState.update {
            it.copy(
                sessionMode = ReviewSessionMode.QUESTION_DRILL,
                questionQueue = list,
                questionIndex = 0,
                selectedChoiceIndex = null,
                clearedCount = 0,
                remainingAgainCount = 0
            )
        }
    }

    fun selectQuestionChoice(choiceIndex: Int) {
        val state = _uiState.value
        if (state.selectedChoiceIndex != null) return
        val item = state.currentQuestion ?: return
        val isCorrect = choiceIndex == item.correctIndex

        _uiState.update {
            it.copy(
                selectedChoiceIndex = choiceIndex,
                clearedCount = it.clearedCount + if (isCorrect) 1 else 0,
                remainingAgainCount = it.remainingAgainCount + if (isCorrect) 0 else 1
            )
        }

        viewModelScope.launch {
            repository.recordQuizAnswer(
                questionId = item.questionId,
                sourceType = item.sourceType,
                modeLabel = "REVIEW",
                selectedIndex = choiceIndex,
                isCorrect = isCorrect
            )
        }
    }

    fun nextReviewQuestion() {
        val state = _uiState.value
        ttsManager.stop()
        if (state.questionIndex < state.questionQueue.lastIndex) {
            _uiState.update {
                it.copy(
                    questionIndex = it.questionIndex + 1,
                    selectedChoiceIndex = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    sessionMode = ReviewSessionMode.SUMMARY,
                    summaryTitle = "間違えた問題の復習が完了！"
                )
            }
        }
    }

    fun startVocabReview() {
        val list = weakVocabCards.value
        if (list.isEmpty()) return
        _uiState.update {
            it.copy(
                sessionMode = ReviewSessionMode.VOCAB_DRILL,
                vocabQueue = list,
                vocabIndex = 0,
                isVocabRevealed = false,
                clearedCount = 0,
                remainingAgainCount = 0
            )
        }
    }

    fun toggleVocabReveal() {
        _uiState.update { it.copy(isVocabRevealed = !it.isVocabRevealed) }
    }

    fun markReviewVocab(status: VocabStatus) {
        val state = _uiState.value
        val item = state.currentVocab ?: return
        ttsManager.stop()

        viewModelScope.launch {
            repository.recordVocabJudgment(item.card.id, status)
        }

        val isMastered = status == VocabStatus.MASTERED
        val nextIndex = state.vocabIndex + 1
        if (nextIndex < state.vocabQueue.size) {
            _uiState.update {
                it.copy(
                    vocabIndex = nextIndex,
                    isVocabRevealed = false,
                    clearedCount = it.clearedCount + if (isMastered) 1 else 0,
                    remainingAgainCount = it.remainingAgainCount + if (isMastered) 0 else 1
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    sessionMode = ReviewSessionMode.SUMMARY,
                    clearedCount = it.clearedCount + if (isMastered) 1 else 0,
                    remainingAgainCount = it.remainingAgainCount + if (isMastered) 0 else 1,
                    summaryTitle = "「まだ」の単語復習が完了！"
                )
            }
        }
    }

    fun backToOverview() {
        ttsManager.stop()
        _uiState.update { it.copy(sessionMode = ReviewSessionMode.OVERVIEW) }
    }

    fun speak(text: String) {
        ttsManager.speak(text)
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.stop()
    }
}

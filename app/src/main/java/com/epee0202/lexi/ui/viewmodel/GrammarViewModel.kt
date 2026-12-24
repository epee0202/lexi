package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.model.GrammarUnit
import com.epee0202.lexi.data.model.GrammarUnitProgress
import com.epee0202.lexi.data.model.QuestionSourceType
import com.epee0202.lexi.data.repository.LexiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GrammarUnitPhase {
    CARDS,
    QUIZ,
    SUMMARY
}

data class GrammarStudyUiState(
    val unit: GrammarUnit? = null,
    val phase: GrammarUnitPhase = GrammarUnitPhase.CARDS,
    val cardIndex: Int = 0,
    val questionIndex: Int = 0,
    val selectedChoiceIndex: Int? = null,
    val correctCount: Int = 0
)

class GrammarViewModel(
    private val repository: LexiRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    val unitsWithProgress: StateFlow<List<GrammarUnitProgress>> = repository
        .observeGrammarUnitsWithProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.grammarUnits.map { GrammarUnitProgress(it, 0, 0) }
        )

    private val _studyState = MutableStateFlow(GrammarStudyUiState())
    val studyState: StateFlow<GrammarStudyUiState> = _studyState.asStateFlow()

    fun openUnit(unitId: String) {
        val unit = repository.getGrammarUnitById(unitId) ?: return
        _studyState.value = GrammarStudyUiState(
            unit = unit,
            phase = GrammarUnitPhase.CARDS,
            cardIndex = 0,
            questionIndex = 0,
            selectedChoiceIndex = null,
            correctCount = 0
        )
    }

    fun nextCard() {
        val state = _studyState.value
        val unit = state.unit ?: return
        if (state.cardIndex < unit.cards.lastIndex) {
            _studyState.update { it.copy(cardIndex = it.cardIndex + 1) }
        } else {
            startQuiz()
        }
    }

    fun previousCard() {
        _studyState.update { state ->
            state.copy(cardIndex = (state.cardIndex - 1).coerceAtLeast(0))
        }
    }

    fun startQuiz() {
        _studyState.update {
            it.copy(
                phase = GrammarUnitPhase.QUIZ,
                questionIndex = 0,
                selectedChoiceIndex = null,
                correctCount = 0
            )
        }
    }

    fun selectChoice(choiceIndex: Int) {
        val state = _studyState.value
        val unit = state.unit ?: return
        if (state.selectedChoiceIndex != null) return
        val question = unit.questions.getOrNull(state.questionIndex) ?: return
        val isCorrect = choiceIndex == question.correctIndex

        _studyState.update {
            it.copy(
                selectedChoiceIndex = choiceIndex,
                correctCount = it.correctCount + if (isCorrect) 1 else 0
            )
        }

        viewModelScope.launch {
            repository.recordQuizAnswer(
                questionId = question.id,
                sourceType = QuestionSourceType.GRAMMAR,
                modeLabel = "GRAMMAR",
                selectedIndex = choiceIndex,
                isCorrect = isCorrect
            )
        }
    }

    fun nextQuestion() {
        val state = _studyState.value
        val unit = state.unit ?: return
        if (state.questionIndex < unit.questions.lastIndex) {
            _studyState.update {
                it.copy(
                    questionIndex = it.questionIndex + 1,
                    selectedChoiceIndex = null
                )
            }
        } else {
            _studyState.update { it.copy(phase = GrammarUnitPhase.SUMMARY) }
        }
    }

    fun restartCards() {
        _studyState.update {
            it.copy(
                phase = GrammarUnitPhase.CARDS,
                cardIndex = 0,
                questionIndex = 0,
                selectedChoiceIndex = null,
                correctCount = 0
            )
        }
    }

    fun speakExample(text: String) {
        ttsManager.speak(text)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }
}

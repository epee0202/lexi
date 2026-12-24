package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.model.Part6Passage
import com.epee0202.lexi.data.model.Part6PassageProgress
import com.epee0202.lexi.data.model.QuestionSourceType
import com.epee0202.lexi.data.repository.LexiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Part6StudyUiState(
    val passage: Part6Passage? = null,
    val questionIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val showTranslation: Boolean = false,
    val isFinished: Boolean = false
) {
    val currentQuestion get() = passage?.questions?.getOrNull(questionIndex)
    val selectedChoiceForCurrent: Int?
        get() = currentQuestion?.let { answers[it.id] }
    val correctCount: Int
        get() = passage?.questions?.count { q -> answers[q.id] == q.correctIndex } ?: 0
}

class Part6ViewModel(
    private val repository: LexiRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    val passagesWithProgress: StateFlow<List<Part6PassageProgress>> = repository
        .observePart6PassagesWithProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.part6Passages.map { Part6PassageProgress(it, 0, 0) }
        )

    private val _studyState = MutableStateFlow(Part6StudyUiState())
    val studyState: StateFlow<Part6StudyUiState> = _studyState.asStateFlow()

    fun openPassage(passageId: String) {
        val passage = repository.getPart6PassageById(passageId) ?: return
        _studyState.value = Part6StudyUiState(passage = passage)
    }

    fun selectChoice(choiceIndex: Int) {
        val state = _studyState.value
        val question = state.currentQuestion ?: return
        if (state.answers.containsKey(question.id)) return

        val isCorrect = choiceIndex == question.correctIndex
        _studyState.update {
            it.copy(answers = it.answers + (question.id to choiceIndex))
        }

        viewModelScope.launch {
            repository.recordQuizAnswer(
                questionId = question.id,
                sourceType = QuestionSourceType.PART6,
                modeLabel = "PART6",
                selectedIndex = choiceIndex,
                isCorrect = isCorrect
            )
        }
    }

    fun nextQuestion() {
        val state = _studyState.value
        val passage = state.passage ?: return
        if (state.questionIndex < passage.questions.lastIndex) {
            _studyState.update { it.copy(questionIndex = it.questionIndex + 1) }
        } else {
            _studyState.update { it.copy(isFinished = true) }
        }
    }

    fun jumpToQuestion(index: Int) {
        val passage = _studyState.value.passage ?: return
        if (index in passage.questions.indices) {
            _studyState.update { it.copy(questionIndex = index, isFinished = false) }
        }
    }

    fun toggleTranslation() {
        _studyState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    fun retryPassage() {
        val passage = _studyState.value.passage ?: return
        _studyState.value = Part6StudyUiState(passage = passage)
    }

    fun speakPassage() {
        val passage = _studyState.value.passage ?: return
        var completed = passage.body
        passage.questions.forEach { q ->
            val answer = q.choices.getOrElse(q.correctIndex) { "" }
            completed = completed.replace("[${q.blankNumber}]", answer)
        }
        ttsManager.speak(completed)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }
}

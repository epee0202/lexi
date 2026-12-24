package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.data.model.HomeDashboardStats
import com.epee0202.lexi.data.model.TtsAccent
import com.epee0202.lexi.data.repository.LexiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: LexiRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    val dashboardStats: StateFlow<HomeDashboardStats> = repository
        .observeHomeDashboardStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeDashboardStats(
                totalGrammarUnits = repository.grammarUnits.size,
                totalVocabCount = repository.vocabCards.size,
                totalPart5Count = repository.part5Questions.size,
                totalPart6Passages = repository.part6Passages.size,
                totalPart7Passages = repository.part7Passages.size
            )
        )

    val settings: StateFlow<AppSettings> = repository.settings
    val ttsStatusMessage: StateFlow<String?> = ttsManager.statusMessage

    val totalGrammarQuestions: Int get() = repository.grammarUnits.sumOf { it.questions.size }
    val totalPart5Count: Int get() = repository.part5Questions.size
    val totalPart6Questions: Int get() = repository.part6Passages.sumOf { it.questions.size }
    val totalPart7Questions: Int get() = repository.part7Passages.sumOf { it.questions.size }

    fun setTtsAccent(accent: TtsAccent) {
        repository.setTtsAccent(accent)
        ttsManager.setAccent(accent)
    }

    fun setPart5TimerSeconds(seconds: Int) {
        repository.setPart5TimerSeconds(seconds)
    }

    fun testTtsVoice() {
        ttsManager.speak("Welcome to Lexi. Let's aim for a TOEIC score of 700.")
    }

    fun clearTtsMessage() {
        ttsManager.clearStatusMessage()
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }
}

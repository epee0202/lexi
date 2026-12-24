package com.epee0202.lexi.data.model

import java.util.Locale

enum class TtsAccent(
    val code: String,
    val labelJa: String,
    val shortLabel: String,
    val locale: Locale
) {
    US("en-US", "アメリカ英語 (en-US)", "US", Locale.US),
    UK("en-GB", "イギリス英語 (en-GB)", "UK", Locale.UK);

    companion object {
        fun fromCode(code: String?): TtsAccent =
            entries.firstOrNull { it.code == code } ?: US
    }
}

enum class VocabStatus {
    UNSEEN,
    LEARNING,
    MASTERED;

    companion object {
        fun fromStorage(raw: String?): VocabStatus =
            entries.firstOrNull { it.name == raw } ?: UNSEEN
    }
}

enum class QuestionSourceType {
    GRAMMAR,
    PART5
}

data class AppSettings(
    val ttsAccent: TtsAccent = TtsAccent.US,
    val part5TimerSeconds: Int = DEFAULT_PART5_SECONDS
) {
    companion object {
        const val DEFAULT_PART5_SECONDS = 30
        const val FAST_PART5_SECONDS = 20
    }
}

data class VocabCardWithProgress(
    val card: VocabCard,
    val status: VocabStatus,
    val reviewCount: Int
)

data class GrammarUnitProgress(
    val unit: GrammarUnit,
    val masteredCount: Int,
    val attemptedCount: Int
) {
    val totalQuestions: Int get() = unit.questions.size
    val isCompleted: Boolean get() = totalQuestions > 0 && masteredCount >= totalQuestions
}

data class ReviewQuestionItem(
    val questionId: String,
    val sourceType: QuestionSourceType,
    val categoryLabel: String,
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanationJa: String,
    val translationJa: String? = null,
    val wrongCount: Int = 1
) {
    fun completedSentence(): String {
        val answer = choices.getOrElse(correctIndex) { "" }
        return prompt.replace("_______", answer)
    }
}

data class HomeDashboardStats(
    val todayAnswerCount: Int = 0,
    val streakDays: Int = 0,
    val accuracyPercent: Int? = null,
    val totalQuizAnswers: Int = 0,
    val completedGrammarUnits: Int = 0,
    val totalGrammarUnits: Int = 0,
    val masteredVocabCount: Int = 0,
    val totalVocabCount: Int = 0,
    val weakQuestionCount: Int = 0,
    val weakVocabCount: Int = 0
) {
    val totalWeakCount: Int get() = weakQuestionCount + weakVocabCount
}

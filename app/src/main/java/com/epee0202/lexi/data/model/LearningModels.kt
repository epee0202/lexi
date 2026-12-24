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
    PART5,
    PART6,
    PART7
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

data class Part6PassageProgress(
    val passage: Part6Passage,
    val masteredCount: Int,
    val attemptedCount: Int
) {
    val totalQuestions: Int get() = passage.questions.size
    val isCompleted: Boolean get() = totalQuestions > 0 && masteredCount >= totalQuestions
}

data class Part7PassageProgress(
    val passage: Part7Passage,
    val masteredCount: Int,
    val attemptedCount: Int
) {
    val totalQuestions: Int get() = passage.questions.size
    val isCompleted: Boolean get() = totalQuestions > 0 && masteredCount >= totalQuestions
}

data class ReviewQuestionItem(
    val questionId: String,
    val sourceType: QuestionSourceType,
    val categoryLabel: String,
    val prompt: String,
    val passageTitle: String? = null,
    val passageBody: String? = null,
    val choices: List<String>,
    val correctIndex: Int,
    val explanationJa: String,
    val translationJa: String? = null,
    val wrongCount: Int = 1
) {
    fun speakableText(): String {
        val answer = choices.getOrElse(correctIndex) { "" }
        return if (prompt.contains("_______")) {
            prompt.replace("_______", answer)
        } else {
            prompt
        }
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
    val totalPart5Count: Int = 0,
    val completedPart6Passages: Int = 0,
    val totalPart6Passages: Int = 0,
    val completedPart7Passages: Int = 0,
    val totalPart7Passages: Int = 0,
    val weakQuestionCount: Int = 0,
    val weakVocabCount: Int = 0
) {
    val totalWeakCount: Int get() = weakQuestionCount + weakVocabCount
}

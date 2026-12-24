package com.epee0202.lexi.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GrammarUnit(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val levelTag: String,
    val summary: String,
    val cards: List<GrammarCard>,
    val questions: List<GrammarQuestion>
)

@Serializable
data class GrammarCard(
    val heading: String,
    val body: String,
    val exampleEn: String,
    val exampleJa: String,
    val tip: String
)

@Serializable
data class GrammarQuestion(
    val id: String,
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanationJa: String
)

@Serializable
data class VocabCard(
    val id: String,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaningJa: String,
    val exampleEn: String,
    val exampleJa: String,
    val category: String
)

@Serializable
data class Part5Question(
    val id: String,
    val category: String,
    val sentence: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanationJa: String,
    val translationJa: String
) {
    fun completedSentence(): String {
        val answer = choices.getOrElse(correctIndex) { "" }
        return sentence.replace("_______", answer)
    }
}

@Serializable
data class Part6Passage(
    val id: String,
    val order: Int,
    val title: String,
    val documentType: String,
    val body: String,
    val translationJa: String,
    val questions: List<Part6Question>
)

@Serializable
data class Part6Question(
    val id: String,
    val blankNumber: Int,
    val questionType: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanationJa: String
)

@Serializable
data class Part7Passage(
    val id: String,
    val order: Int,
    val title: String,
    val documentType: String,
    val levelTag: String,
    val documents: List<Part7Document>,
    val translationJa: String,
    val questions: List<Part7Question>
) {
    fun combinedBodyForReading(): String =
        documents.joinToString("\n\n---\n\n") { "${it.header}\n\n${it.body}" }
}

@Serializable
data class Part7Document(
    val header: String,
    val body: String
)

@Serializable
data class Part7Question(
    val id: String,
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanationJa: String
)

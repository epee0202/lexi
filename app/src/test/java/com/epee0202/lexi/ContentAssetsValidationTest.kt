package com.epee0202.lexi

import com.epee0202.lexi.data.model.GrammarUnit
import com.epee0202.lexi.data.model.Part5Question
import com.epee0202.lexi.data.model.VocabCard
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ContentAssetsValidationTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun assetFile(name: String): File {
        val candidates = listOf(
            File("src/main/assets/content/$name"),
            File("app/src/main/assets/content/$name")
        )
        return candidates.first { it.exists() }
    }

    @Test
    fun grammarUnitsJsonHasFiveValidUnitsWithThreeQuestionsEach() {
        val units = json.decodeFromString<List<GrammarUnit>>(assetFile("grammar_units.json").readText())
        assertEquals(5, units.size)

        val questionIds = mutableSetOf<String>()
        units.forEach { unit ->
            assertTrue("Unit ${unit.id} should have cards", unit.cards.isNotEmpty())
            assertEquals("Unit ${unit.id} should have 3 questions", 3, unit.questions.size)
            unit.questions.forEach { q ->
                assertTrue("Duplicate question id ${q.id}", questionIds.add(q.id))
                assertEquals("Question ${q.id} must have 4 choices", 4, q.choices.size)
                assertTrue("Question ${q.id} correctIndex out of range", q.correctIndex in 0..3)
                assertTrue("Question ${q.id} explanation must not be blank", q.explanationJa.isNotBlank())
            }
        }
    }

    @Test
    fun vocabularyCardsJsonHasValidEntriesAndUniqueIds() {
        val cards = json.decodeFromString<List<VocabCard>>(assetFile("vocabulary_cards.json").readText())
        assertTrue("Expected at least 20 vocab cards", cards.size >= 20)

        val ids = mutableSetOf<String>()
        cards.forEach { card ->
            assertTrue("Duplicate vocab id ${card.id}", ids.add(card.id))
            assertTrue(card.word.isNotBlank())
            assertTrue(card.phonetic.isNotBlank())
            assertTrue(card.partOfSpeech.isNotBlank())
            assertTrue(card.meaningJa.isNotBlank())
            assertTrue(card.exampleEn.isNotBlank())
            assertTrue(card.exampleJa.isNotBlank())
        }
    }

    @Test
    fun part5QuestionsJsonHasValidFourChoiceQuestions() {
        val questions = json.decodeFromString<List<Part5Question>>(assetFile("part5_questions.json").readText())
        assertTrue("Expected at least 15 Part 5 questions", questions.size >= 15)

        val ids = mutableSetOf<String>()
        questions.forEach { q ->
            assertTrue("Duplicate Part 5 id ${q.id}", ids.add(q.id))
            assertTrue("Question ${q.id} should contain blank", q.sentence.contains("_______"))
            assertEquals("Question ${q.id} must have 4 choices", 4, q.choices.size)
            assertTrue("Question ${q.id} correctIndex out of range", q.correctIndex in 0..3)
            assertTrue(q.explanationJa.isNotBlank())
            assertTrue(q.translationJa.isNotBlank())
        }
    }
}

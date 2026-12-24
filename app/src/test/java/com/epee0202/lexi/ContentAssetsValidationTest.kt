package com.epee0202.lexi

import com.epee0202.lexi.data.model.GrammarUnit
import com.epee0202.lexi.data.model.Part5Question
import com.epee0202.lexi.data.model.Part6Passage
import com.epee0202.lexi.data.model.Part7Passage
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
    fun grammarUnitsJsonHasFifteenValidUnitsWithFourQuestionsEach() {
        val units = json.decodeFromString<List<GrammarUnit>>(assetFile("grammar_units.json").readText())
        assertEquals(15, units.size)

        val questionIds = mutableSetOf<String>()
        units.forEach { unit ->
            assertEquals("Unit ${unit.id} should have 3 cards", 3, unit.cards.size)
            assertEquals("Unit ${unit.id} should have 4 questions", 4, unit.questions.size)
            unit.questions.forEach { q ->
                assertTrue("Duplicate question id ${q.id}", questionIds.add(q.id))
                assertEquals("Question ${q.id} must have 4 choices", 4, q.choices.size)
                assertTrue("Question ${q.id} correctIndex out of range", q.correctIndex in 0..3)
                assertTrue("Question ${q.id} explanation must not be blank", q.explanationJa.isNotBlank())
            }
        }
        assertEquals(60, questionIds.size)
    }

    @Test
    fun vocabularyCardsJsonHasTwoHundredValidEntriesAcrossTenCategories() {
        val cards = json.decodeFromString<List<VocabCard>>(assetFile("vocabulary_cards.json").readText())
        assertEquals(200, cards.size)
        assertEquals(10, cards.map { it.category }.toSet().size)

        val ids = mutableSetOf<String>()
        val words = mutableSetOf<String>()
        cards.forEach { card ->
            assertTrue("Duplicate vocab id ${card.id}", ids.add(card.id))
            assertTrue("Duplicate vocab word ${card.word}", words.add(card.word))
            assertTrue(card.word.isNotBlank())
            assertTrue(card.phonetic.isNotBlank())
            assertTrue(card.partOfSpeech.isNotBlank())
            assertTrue(card.meaningJa.isNotBlank())
            assertTrue(card.exampleEn.isNotBlank())
            assertTrue(card.exampleJa.isNotBlank())
            assertTrue(card.category.isNotBlank())
        }
    }

    @Test
    fun part5QuestionsJsonHasHundredValidQuestionsAcrossTenCategories() {
        val questions = json.decodeFromString<List<Part5Question>>(assetFile("part5_questions.json").readText())
        assertEquals(100, questions.size)
        assertEquals(10, questions.map { it.category }.toSet().size)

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

    @Test
    fun part6PassagesJsonHasTenPassagesAndFortyValidQuestions() {
        val passages = json.decodeFromString<List<Part6Passage>>(assetFile("part6_passages.json").readText())
        assertEquals(10, passages.size)

        val ids = mutableSetOf<String>()
        passages.forEach { p ->
            assertEquals("Passage ${p.id} should have 4 questions", 4, p.questions.size)
            assertTrue(p.translationJa.isNotBlank())
            p.questions.forEach { q ->
                assertTrue("Duplicate Part 6 id ${q.id}", ids.add(q.id))
                assertTrue("Missing blank [${q.blankNumber}] in ${p.id}", p.body.contains("[${q.blankNumber}]"))
                assertEquals(4, q.choices.size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue(q.explanationJa.isNotBlank())
            }
        }
        assertEquals(40, ids.size)
    }

    @Test
    fun part7PassagesJsonHasTenPassagesAndThirtyFiveValidQuestions() {
        val passages = json.decodeFromString<List<Part7Passage>>(assetFile("part7_passages.json").readText())
        assertEquals(10, passages.size)

        val ids = mutableSetOf<String>()
        passages.forEach { p ->
            assertTrue("Passage ${p.id} should have documents", p.documents.isNotEmpty())
            assertTrue("Passage ${p.id} should have questions", p.questions.isNotEmpty())
            assertTrue(p.translationJa.isNotBlank())
            p.documents.forEach { d ->
                assertTrue(d.header.isNotBlank())
                assertTrue(d.body.isNotBlank())
            }
            p.questions.forEach { q ->
                assertTrue("Duplicate Part 7 id ${q.id}", ids.add(q.id))
                assertTrue(q.prompt.isNotBlank())
                assertEquals(4, q.choices.size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue(q.explanationJa.isNotBlank())
            }
        }
        assertEquals(35, ids.size)
    }

    @Test
    fun allQuizQuestionIdsAreGloballyUniqueAcrossModes() {
        val grammar = json.decodeFromString<List<GrammarUnit>>(assetFile("grammar_units.json").readText())
        val part5 = json.decodeFromString<List<Part5Question>>(assetFile("part5_questions.json").readText())
        val part6 = json.decodeFromString<List<Part6Passage>>(assetFile("part6_passages.json").readText())
        val part7 = json.decodeFromString<List<Part7Passage>>(assetFile("part7_passages.json").readText())

        val allIds = buildList {
            grammar.forEach { u -> u.questions.forEach { add(it.id) } }
            part5.forEach { add(it.id) }
            part6.forEach { p -> p.questions.forEach { add(it.id) } }
            part7.forEach { p -> p.questions.forEach { add(it.id) } }
        }
        assertEquals(235, allIds.size)
        assertEquals("Global question IDs must be unique", allIds.size, allIds.toSet().size)
    }
}

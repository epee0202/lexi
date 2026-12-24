package com.epee0202.lexi.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Records every answered quiz question (Grammar, Part 5, or Weakness Review).
 */
@Entity(
    tableName = "answer_history",
    indices = [Index("answeredDate"), Index("questionId")]
)
data class AnswerHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val mode: String,
    val isCorrect: Boolean,
    val selectedIndex: Int,
    val answeredDate: String,
    val answeredAtMillis: Long
)

/**
 * Tracks current mastery / weakness state per question so Weakness Review can re-ask missed questions.
 */
@Entity(tableName = "question_mastery")
data class QuestionMasteryEntity(
    @PrimaryKey val questionId: String,
    val sourceType: String,
    val isWeak: Boolean,
    val wrongCount: Int,
    val correctCount: Int,
    val lastAnsweredAtMillis: Long
)

/**
 * Stores flashcard memorization state ("MASTERED" = 覚えた, "LEARNING" = まだ).
 */
@Entity(tableName = "vocab_progress")
data class VocabProgressEntity(
    @PrimaryKey val vocabId: String,
    val status: String,
    val reviewCount: Int,
    val updatedAtMillis: Long
)

/**
 * Unified daily study log across quizzes and flashcards for daily count & streak tracking.
 */
@Entity(
    tableName = "study_log",
    indices = [Index("studyDate")]
)
data class StudyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studyDate: String,
    val activityType: String,
    val createdAtMillis: Long
)

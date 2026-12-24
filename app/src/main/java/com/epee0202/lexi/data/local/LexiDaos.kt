package com.epee0202.lexi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {
    @Insert
    suspend fun insertAnswerHistory(entity: AnswerHistoryEntity)

    @Insert
    suspend fun insertStudyLog(entity: StudyLogEntity)

    @Query("SELECT * FROM question_mastery WHERE questionId = :questionId")
    suspend fun getQuestionMastery(questionId: String): QuestionMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestionMastery(entity: QuestionMasteryEntity)

    @Query("SELECT * FROM question_mastery")
    fun observeAllQuestionMastery(): Flow<List<QuestionMasteryEntity>>

    @Query("SELECT * FROM question_mastery WHERE isWeak = 1 ORDER BY lastAnsweredAtMillis DESC")
    fun observeWeakQuestions(): Flow<List<QuestionMasteryEntity>>

    @Query("SELECT COUNT(*) FROM study_log WHERE studyDate = :todayDate")
    fun observeTodayAnswerCount(todayDate: String): Flow<Int>

    @Query("SELECT DISTINCT studyDate FROM study_log ORDER BY studyDate DESC")
    fun observeDistinctStudyDates(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM answer_history")
    fun observeTotalQuizAnswers(): Flow<Int>

    @Query("SELECT COUNT(*) FROM answer_history WHERE isCorrect = 1")
    fun observeCorrectQuizAnswers(): Flow<Int>

    @Query("DELETE FROM answer_history")
    suspend fun clearAnswerHistory()

    @Query("DELETE FROM question_mastery")
    suspend fun clearQuestionMastery()

    @Query("DELETE FROM study_log")
    suspend fun clearStudyLog()
}

@Dao
interface VocabDao {
    @Query("SELECT * FROM vocab_progress")
    fun observeAllVocabProgress(): Flow<List<VocabProgressEntity>>

    @Query("SELECT * FROM vocab_progress WHERE status = 'LEARNING' ORDER BY updatedAtMillis DESC")
    fun observeLearningVocab(): Flow<List<VocabProgressEntity>>

    @Query("SELECT * FROM vocab_progress WHERE vocabId = :vocabId")
    suspend fun getVocabProgress(vocabId: String): VocabProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabProgress(entity: VocabProgressEntity)

    @Query("DELETE FROM vocab_progress")
    suspend fun clearVocabProgress()
}

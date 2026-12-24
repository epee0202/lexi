package com.epee0202.lexi.data.repository

import com.epee0202.lexi.data.assets.AssetContentLoader
import com.epee0202.lexi.data.local.AnswerHistoryEntity
import com.epee0202.lexi.data.local.LearningDao
import com.epee0202.lexi.data.local.QuestionMasteryEntity
import com.epee0202.lexi.data.local.StudyLogEntity
import com.epee0202.lexi.data.local.UserPreferences
import com.epee0202.lexi.data.local.VocabDao
import com.epee0202.lexi.data.local.VocabProgressEntity
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.data.model.GrammarUnit
import com.epee0202.lexi.data.model.GrammarUnitProgress
import com.epee0202.lexi.data.model.HomeDashboardStats
import com.epee0202.lexi.data.model.Part5Question
import com.epee0202.lexi.data.model.Part6Passage
import com.epee0202.lexi.data.model.Part6PassageProgress
import com.epee0202.lexi.data.model.Part7Passage
import com.epee0202.lexi.data.model.Part7PassageProgress
import com.epee0202.lexi.data.model.QuestionSourceType
import com.epee0202.lexi.data.model.ReviewQuestionItem
import com.epee0202.lexi.data.model.TtsAccent
import com.epee0202.lexi.data.model.VocabCard
import com.epee0202.lexi.data.model.VocabCardWithProgress
import com.epee0202.lexi.data.model.VocabStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class LexiRepository(
    private val assetLoader: AssetContentLoader,
    private val learningDao: LearningDao,
    private val vocabDao: VocabDao,
    private val userPreferences: UserPreferences
) {
    val grammarUnits: List<GrammarUnit> by lazy { assetLoader.loadGrammarUnits() }
    val vocabCards: List<VocabCard> by lazy { assetLoader.loadVocabCards() }
    val part5Questions: List<Part5Question> by lazy { assetLoader.loadPart5Questions() }
    val part6Passages: List<Part6Passage> by lazy { assetLoader.loadPart6Passages() }
    val part7Passages: List<Part7Passage> by lazy { assetLoader.loadPart7Passages() }

    val vocabCategories: List<String> by lazy { vocabCards.map { it.category }.distinct() }
    val part5Categories: List<String> by lazy { part5Questions.map { it.category }.distinct() }

    val settings: StateFlow<AppSettings> = userPreferences.settings

    fun setTtsAccent(accent: TtsAccent) {
        userPreferences.setTtsAccent(accent)
    }

    fun setPart5TimerSeconds(seconds: Int) {
        userPreferences.setPart5TimerSeconds(seconds)
    }

    fun getGrammarUnitById(unitId: String): GrammarUnit? =
        grammarUnits.firstOrNull { it.id == unitId }

    fun getPart6PassageById(passageId: String): Part6Passage? =
        part6Passages.firstOrNull { it.id == passageId }

    fun getPart7PassageById(passageId: String): Part7Passage? =
        part7Passages.firstOrNull { it.id == passageId }

    fun observeHomeDashboardStats(today: LocalDate = LocalDate.now()): Flow<HomeDashboardStats> {
        val todayStr = today.toString()
        val quizMetricsFlow = combine(
            learningDao.observeTodayAnswerCount(todayStr),
            learningDao.observeDistinctStudyDates(),
            learningDao.observeTotalQuizAnswers(),
            learningDao.observeCorrectQuizAnswers()
        ) { todayCount, dates, totalQuiz, correctQuiz ->
            QuizMetrics(
                todayCount = todayCount,
                streakDays = StreakCalculator.calculateStreak(dates, today),
                totalQuizAnswers = totalQuiz,
                accuracyPercent = StreakCalculator.calculateAccuracyPercent(correctQuiz, totalQuiz)
            )
        }

        return combine(
            quizMetricsFlow,
            learningDao.observeAllQuestionMastery(),
            vocabDao.observeAllVocabProgress()
        ) { metrics, masteryList, vocabProgressList ->
            val masteryMap = masteryList.associateBy { it.questionId }

            fun isQuestionMastered(questionId: String): Boolean {
                val state = masteryMap[questionId]
                return state != null && !state.isWeak && state.correctCount > 0
            }

            val completedUnits = grammarUnits.count { unit ->
                unit.questions.isNotEmpty() && unit.questions.all { isQuestionMastered(it.id) }
            }
            val completedPart6 = part6Passages.count { p ->
                p.questions.isNotEmpty() && p.questions.all { isQuestionMastered(it.id) }
            }
            val completedPart7 = part7Passages.count { p ->
                p.questions.isNotEmpty() && p.questions.all { isQuestionMastered(it.id) }
            }

            val knownQuestionIds = buildSet {
                grammarUnits.forEach { unit -> unit.questions.forEach { add(it.id) } }
                part5Questions.forEach { add(it.id) }
                part6Passages.forEach { p -> p.questions.forEach { add(it.id) } }
                part7Passages.forEach { p -> p.questions.forEach { add(it.id) } }
            }
            val weakQuestions = masteryList.count { it.isWeak && it.questionId in knownQuestionIds }

            val vocabIds = vocabCards.map { it.id }.toSet()
            val masteredVocab = vocabProgressList.count {
                it.vocabId in vocabIds && VocabStatus.fromStorage(it.status) == VocabStatus.MASTERED
            }
            val weakVocab = vocabProgressList.count {
                it.vocabId in vocabIds && VocabStatus.fromStorage(it.status) == VocabStatus.LEARNING
            }

            HomeDashboardStats(
                todayAnswerCount = metrics.todayCount,
                streakDays = metrics.streakDays,
                accuracyPercent = metrics.accuracyPercent,
                totalQuizAnswers = metrics.totalQuizAnswers,
                completedGrammarUnits = completedUnits,
                totalGrammarUnits = grammarUnits.size,
                masteredVocabCount = masteredVocab,
                totalVocabCount = vocabCards.size,
                totalPart5Count = part5Questions.size,
                completedPart6Passages = completedPart6,
                totalPart6Passages = part6Passages.size,
                completedPart7Passages = completedPart7,
                totalPart7Passages = part7Passages.size,
                weakQuestionCount = weakQuestions,
                weakVocabCount = weakVocab
            )
        }
    }

    fun observeGrammarUnitsWithProgress(): Flow<List<GrammarUnitProgress>> {
        return learningDao.observeAllQuestionMastery().combine(settings) { masteryList, _ ->
            val masteryMap = masteryList.associateBy { it.questionId }
            grammarUnits.map { unit ->
                val mastered = unit.questions.count { q ->
                    val m = masteryMap[q.id]
                    m != null && !m.isWeak && m.correctCount > 0
                }
                val attempted = unit.questions.count { q -> masteryMap.containsKey(q.id) }
                GrammarUnitProgress(unit = unit, masteredCount = mastered, attemptedCount = attempted)
            }
        }
    }

    fun observePart6PassagesWithProgress(): Flow<List<Part6PassageProgress>> {
        return learningDao.observeAllQuestionMastery().combine(settings) { masteryList, _ ->
            val masteryMap = masteryList.associateBy { it.questionId }
            part6Passages.map { passage ->
                val mastered = passage.questions.count { q ->
                    val m = masteryMap[q.id]
                    m != null && !m.isWeak && m.correctCount > 0
                }
                val attempted = passage.questions.count { q -> masteryMap.containsKey(q.id) }
                Part6PassageProgress(passage = passage, masteredCount = mastered, attemptedCount = attempted)
            }
        }
    }

    fun observePart7PassagesWithProgress(): Flow<List<Part7PassageProgress>> {
        return learningDao.observeAllQuestionMastery().combine(settings) { masteryList, _ ->
            val masteryMap = masteryList.associateBy { it.questionId }
            part7Passages.map { passage ->
                val mastered = passage.questions.count { q ->
                    val m = masteryMap[q.id]
                    m != null && !m.isWeak && m.correctCount > 0
                }
                val attempted = passage.questions.count { q -> masteryMap.containsKey(q.id) }
                Part7PassageProgress(passage = passage, masteredCount = mastered, attemptedCount = attempted)
            }
        }
    }

    fun observeVocabCardsWithProgress(): Flow<List<VocabCardWithProgress>> {
        return vocabDao.observeAllVocabProgress().combine(settings) { progressList, _ ->
            val progressMap = progressList.associateBy { it.vocabId }
            vocabCards.map { card ->
                val progress = progressMap[card.id]
                VocabCardWithProgress(
                    card = card,
                    status = VocabStatus.fromStorage(progress?.status),
                    reviewCount = progress?.reviewCount ?: 0
                )
            }
        }
    }

    fun observeWeakQuestions(): Flow<List<ReviewQuestionItem>> {
        val lookup = buildMap<String, ReviewQuestionItem> {
            grammarUnits.forEach { unit ->
                unit.questions.forEach { q ->
                    put(
                        q.id,
                        ReviewQuestionItem(
                            questionId = q.id,
                            sourceType = QuestionSourceType.GRAMMAR,
                            categoryLabel = "基礎文法・${unit.title}",
                            prompt = q.prompt,
                            choices = q.choices,
                            correctIndex = q.correctIndex,
                            explanationJa = q.explanationJa
                        )
                    )
                }
            }
            part5Questions.forEach { q ->
                put(
                    q.id,
                    ReviewQuestionItem(
                        questionId = q.id,
                        sourceType = QuestionSourceType.PART5,
                        categoryLabel = "Part 5・${q.category}",
                        prompt = q.sentence,
                        choices = q.choices,
                        correctIndex = q.correctIndex,
                        explanationJa = q.explanationJa,
                        translationJa = q.translationJa
                    )
                )
            }
            part6Passages.forEach { p ->
                p.questions.forEach { q ->
                    put(
                        q.id,
                        ReviewQuestionItem(
                            questionId = q.id,
                            sourceType = QuestionSourceType.PART6,
                            categoryLabel = "Part 6・${q.questionType}",
                            prompt = "空欄 [${q.blankNumber}] に入る最も適切な語句・文を選んでください。",
                            passageTitle = p.title,
                            passageBody = p.body,
                            choices = q.choices,
                            correctIndex = q.correctIndex,
                            explanationJa = q.explanationJa,
                            translationJa = p.translationJa
                        )
                    )
                }
            }
            part7Passages.forEach { p ->
                val combinedBody = p.combinedBodyForReading()
                p.questions.forEach { q ->
                    put(
                        q.id,
                        ReviewQuestionItem(
                            questionId = q.id,
                            sourceType = QuestionSourceType.PART7,
                            categoryLabel = "Part 7・${p.documentType}",
                            prompt = q.prompt,
                            passageTitle = p.title,
                            passageBody = combinedBody,
                            choices = q.choices,
                            correctIndex = q.correctIndex,
                            explanationJa = q.explanationJa,
                            translationJa = p.translationJa
                        )
                    )
                }
            }
        }

        return learningDao.observeWeakQuestions().combine(settings) { weakEntities, _ ->
            weakEntities.mapNotNull { entity ->
                lookup[entity.questionId]?.copy(wrongCount = entity.wrongCount)
            }
        }
    }

    fun observeWeakVocabCards(): Flow<List<VocabCardWithProgress>> {
        val cardMap = vocabCards.associateBy { it.id }
        return vocabDao.observeLearningVocab().combine(settings) { learningEntities, _ ->
            learningEntities.mapNotNull { entity ->
                cardMap[entity.vocabId]?.let { card ->
                    VocabCardWithProgress(
                        card = card,
                        status = VocabStatus.LEARNING,
                        reviewCount = entity.reviewCount
                    )
                }
            }
        }
    }

    suspend fun recordQuizAnswer(
        questionId: String,
        sourceType: QuestionSourceType,
        modeLabel: String,
        selectedIndex: Int,
        isCorrect: Boolean,
        today: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val todayStr = today.toString()
        learningDao.insertAnswerHistory(
            AnswerHistoryEntity(
                questionId = questionId,
                mode = modeLabel,
                isCorrect = isCorrect,
                selectedIndex = selectedIndex,
                answeredDate = todayStr,
                answeredAtMillis = nowMillis
            )
        )
        learningDao.insertStudyLog(
            StudyLogEntity(
                studyDate = todayStr,
                activityType = modeLabel,
                createdAtMillis = nowMillis
            )
        )

        val current = learningDao.getQuestionMastery(questionId)
        val updated = QuestionMasteryEntity(
            questionId = questionId,
            sourceType = sourceType.name,
            isWeak = !isCorrect,
            wrongCount = (current?.wrongCount ?: 0) + if (isCorrect) 0 else 1,
            correctCount = (current?.correctCount ?: 0) + if (isCorrect) 1 else 0,
            lastAnsweredAtMillis = nowMillis
        )
        learningDao.upsertQuestionMastery(updated)
    }

    suspend fun recordVocabJudgment(
        vocabId: String,
        status: VocabStatus,
        today: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val current = vocabDao.getVocabProgress(vocabId)
        vocabDao.upsertVocabProgress(
            VocabProgressEntity(
                vocabId = vocabId,
                status = status.name,
                reviewCount = (current?.reviewCount ?: 0) + 1,
                updatedAtMillis = nowMillis
            )
        )
        learningDao.insertStudyLog(
            StudyLogEntity(
                studyDate = today.toString(),
                activityType = "VOCAB",
                createdAtMillis = nowMillis
            )
        )
    }

    suspend fun resetAllProgress() {
        learningDao.clearAnswerHistory()
        learningDao.clearQuestionMastery()
        learningDao.clearStudyLog()
        vocabDao.clearVocabProgress()
    }

    private data class QuizMetrics(
        val todayCount: Int,
        val streakDays: Int,
        val totalQuizAnswers: Int,
        val accuracyPercent: Int?
    )
}

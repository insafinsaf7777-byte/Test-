package com.example.data.repository

import android.content.Context
import com.example.data.local.AcademyDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.LessonEntity
import com.example.data.local.McqAttemptEntity
import com.example.data.local.McqEntity
import com.example.data.local.TestResultEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPrefsState
import com.example.data.model.ExamCatalog
import com.example.data.model.ExamMode
import com.example.data.model.FontScaleLevel
import com.example.data.model.LanguageMode
import com.example.data.model.SubjectStat
import com.example.data.model.TestConfig
import com.example.data.seed.SeedElectricalCableMcqs
import com.example.data.seed.SeedEnglishUrduMcqs
import com.example.data.seed.SeedGkMathScienceMcqs
import com.example.data.seed.SeedGridMcqs
import com.example.data.seed.SeedLessons
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ContentPackDto(
    val packName: String = "Imported Pack",
    val mcqs: List<McqPackItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class McqPackItemDto(
    val id: String,
    val subjectId: String,
    val topic: String = "General",
    val examTags: String = "NTS,OTS,PPSC",
    val difficulty: String = "Medium",
    val questionEn: String,
    val questionUr: String = "",
    val optionAEn: String,
    val optionAUr: String = "",
    val optionBEn: String,
    val optionBUr: String = "",
    val optionCEn: String,
    val optionCUr: String = "",
    val optionDEn: String,
    val optionDUr: String = "",
    val correctIndex: Int,
    val explanationEn: String,
    val explanationUr: String = "",
    val sourceLabel: String = "Imported Verified Pack",
    val infoDate: String = "2026-12"
)

class AcademyRepository(context: Context) {
    private val db = AcademyDatabase.getInstance(context)
    private val mcqDao = db.mcqDao()
    private val lessonDao = db.lessonDao()
    private val bookmarkDao = db.bookmarkDao()
    private val progressDao = db.progressDao()
    private val prefs = UserPreferences(context)

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val allMcqs: Flow<List<McqEntity>> = mcqDao.observeAllMcqs()
    val mcqCount: Flow<Int> = mcqDao.observeMcqCount()
    val allLessons: Flow<List<LessonEntity>> = lessonDao.observeAllLessons()
    val bookmarkIds: Flow<List<String>> = bookmarkDao.observeBookmarkIds()
    val allAttempts: Flow<List<McqAttemptEntity>> = progressDao.observeAllAttempts()
    val wrongMcqIds: Flow<List<String>> = progressDao.observeWrongMcqIds()
    val testResults: Flow<List<TestResultEntity>> = progressDao.observeTestResults()
    val userPrefs: Flow<UserPrefsState> = prefs.prefsFlow

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val currentMcqs = mcqDao.getMcqCount()
        val seedMcqs = SeedGridMcqs.list +
            SeedElectricalCableMcqs.list +
            SeedGkMathScienceMcqs.list +
            SeedEnglishUrduMcqs.list
        if (currentMcqs < seedMcqs.size) {
            mcqDao.insertAll(seedMcqs)
        }
        val currentLessons = lessonDao.getLessonCount()
        if (currentLessons < SeedLessons.allLessons.size) {
            lessonDao.insertAllIgnore(SeedLessons.allLessons)
        }
    }

    suspend fun buildTestQuestions(config: TestConfig): List<McqEntity> = withContext(Dispatchers.IO) {
        val all = mcqDao.getAllMcqsOnce()
        if (all.isEmpty()) return@withContext emptyList()

        val filtered = when (config.mode) {
            ExamMode.WEAK_TOPICS -> {
                val wrongIds = progressDao.getWrongMcqIdsOnce().toSet()
                val wrongPool = all.filter { it.id in wrongIds }
                if (wrongPool.isNotEmpty()) wrongPool else all
            }
            ExamMode.DAILY_TEST -> {
                val daySeed = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
                all.shuffled(kotlin.random.Random(daySeed))
            }
            ExamMode.TOPIC_WISE -> {
                if (!config.subjectId.isNullOrBlank()) {
                    all.filter { it.subjectId.equals(config.subjectId, ignoreCase = true) }
                } else all
            }
            ExamMode.FULL_MOCK, ExamMode.FINAL_EXAM, ExamMode.RANDOM -> all.shuffled()
            else -> {
                val bySubject = if (!config.subjectId.isNullOrBlank()) {
                    all.filter { it.subjectId.equals(config.subjectId, ignoreCase = true) }
                } else all
                val byCategory = if (!config.categoryId.isNullOrBlank()) {
                    bySubject.filter { it.matchesExam(config.categoryId) }
                } else bySubject
                if (byCategory.isNotEmpty()) byCategory.shuffled() else bySubject.shuffled()
            }
        }
        filtered.take(config.questionCount.coerceAtLeast(1))
    }

    suspend fun recordAttempt(
        mcq: McqEntity,
        selectedIndex: Int,
        categoryId: String
    ) = withContext(Dispatchers.IO) {
        val isCorrect = selectedIndex == mcq.correctIndex
        progressDao.insertAttempt(
            McqAttemptEntity(
                mcqId = mcq.id,
                subjectId = mcq.subjectId,
                categoryId = categoryId,
                selectedIndex = selectedIndex,
                isCorrect = isCorrect
            )
        )
        prefs.recordStudyActivity()
    }

    suspend fun saveTestResult(result: TestResultEntity): Long = withContext(Dispatchers.IO) {
        prefs.recordStudyActivity()
        progressDao.insertTestResult(result)
    }

    suspend fun toggleBookmark(mcqId: String, currentlyBookmarked: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyBookmarked) {
            bookmarkDao.removeBookmark(mcqId)
        } else {
            bookmarkDao.addBookmark(BookmarkEntity(mcqId = mcqId))
        }
    }

    suspend fun setLessonCompleted(lessonId: String, completed: Boolean) = withContext(Dispatchers.IO) {
        lessonDao.setLessonCompleted(lessonId, completed)
        if (completed) prefs.recordStudyActivity()
    }

    suspend fun setLessonDownloaded(lessonId: String, downloaded: Boolean) = withContext(Dispatchers.IO) {
        lessonDao.setLessonDownloaded(lessonId, downloaded)
    }

    suspend fun setLanguageMode(mode: LanguageMode) = prefs.setLanguageMode(mode)
    suspend fun setFontScaleLevel(level: FontScaleLevel) = prefs.setFontScaleLevel(level)

    suspend fun importContentPackJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val adapter = moshi.adapter(ContentPackDto::class.java)
            val pack = adapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("Could not parse JSON content pack.")
            val validEntities = pack.mcqs
                .filter { it.id.isNotBlank() && it.questionEn.isNotBlank() && it.correctIndex in 0..3 }
                .map { dto ->
                    McqEntity(
                        id = dto.id.trim(),
                        subjectId = dto.subjectId.trim().uppercase(),
                        topic = dto.topic.trim(),
                        examTags = dto.examTags.trim(),
                        difficulty = dto.difficulty.trim(),
                        questionEn = dto.questionEn.trim(),
                        questionUr = dto.questionUr.trim(),
                        optionAEn = dto.optionAEn.trim(),
                        optionAUr = dto.optionAUr.trim(),
                        optionBEn = dto.optionBEn.trim(),
                        optionBUr = dto.optionBUr.trim(),
                        optionCEn = dto.optionCEn.trim(),
                        optionCUr = dto.optionCUr.trim(),
                        optionDEn = dto.optionDEn.trim(),
                        optionDUr = dto.optionDUr.trim(),
                        correctIndex = dto.correctIndex,
                        explanationEn = dto.explanationEn.trim(),
                        explanationUr = dto.explanationUr.trim(),
                        sourceLabel = dto.sourceLabel.trim().ifBlank { pack.packName },
                        infoDate = dto.infoDate.trim()
                    )
                }
            if (validEntities.isEmpty()) {
                throw IllegalArgumentException("No valid MCQs found (require id, questionEn, and correctIndex 0..3).")
            }
            mcqDao.insertAll(validEntities)
            validEntities.size
        }
    }

    fun computeSubjectStats(attempts: List<McqAttemptEntity>): List<SubjectStat> {
        val grouped = attempts.groupBy { it.subjectId }
        return ExamCatalog.subjects.map { meta ->
            val list = grouped[meta.id].orEmpty()
            val attempted = list.size
            val correct = list.count { it.isCorrect }
            val pct = if (attempted > 0) (correct * 100) / attempted else 0
            SubjectStat(
                subjectId = meta.id,
                titleEn = meta.titleEn,
                titleUr = meta.titleUr,
                attempted = attempted,
                correct = correct,
                accuracyPercent = pct
            )
        }
    }
}

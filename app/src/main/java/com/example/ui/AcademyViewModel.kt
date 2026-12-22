package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LessonEntity
import com.example.data.local.McqAttemptEntity
import com.example.data.local.McqEntity
import com.example.data.local.TestResultEntity
import com.example.data.local.UserPrefsState
import com.example.data.model.CableCalcInput
import com.example.data.model.CableCalcResult
import com.example.data.model.ExamMode
import com.example.data.model.FontScaleLevel
import com.example.data.model.LanguageMode
import com.example.data.model.SavedAnswerEntry
import com.example.data.model.SubjectStat
import com.example.data.model.TestConfig
import com.example.data.repository.AcademyRepository
import com.example.domain.CableCalculatorEngine
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RootTab(val route: String, val labelEn: String, val labelUr: String) {
    HOME("home", "Home", "ہوم"),
    TESTS("tests", "Tests", "ٹیسٹ"),
    LIBRARY("library", "Library", "کتب"),
    CALC("calc", "Cable", "کیبل"),
    PROGRESS("progress", "Progress", "کارکردگی")
}

sealed class OverlayScreen {
    data class ExamDetail(val examId: String) : OverlayScreen()
    data class TestSetup(val presetMode: ExamMode = ExamMode.PRACTICE, val categoryId: String? = null, val subjectId: String? = null, val title: String = "Configure Test") : OverlayScreen()
    data object LiveTest : OverlayScreen()
    data class TestResult(val result: TestResultEntity, val reviewMcqs: List<McqEntity>, val answers: List<SavedAnswerEntry>) : OverlayScreen()
    data class LessonDetail(val lesson: LessonEntity) : OverlayScreen()
    data object Bookmarks : OverlayScreen()
    data object WeakQuestions : OverlayScreen()
    data object TestHistory : OverlayScreen()
    data object OfflineLessons : OverlayScreen()
    data object SettingsAndPacks : OverlayScreen()
    data class SearchResults(val initialQuery: String = "") : OverlayScreen()
}

data class ActiveTestSession(
    val config: TestConfig,
    val questions: List<McqEntity>,
    val currentIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val markedIds: Set<String> = emptySet(),
    val skippedIds: Set<String> = emptySet(),
    val showExplanationForId: String? = null,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val isSubmitted: Boolean = false
)

data class AcademyUiState(
    val isReady: Boolean = false,
    val prefs: UserPrefsState = UserPrefsState(),
    val allMcqs: List<McqEntity> = emptyList(),
    val allLessons: List<LessonEntity> = emptyList(),
    val bookmarkIds: Set<String> = emptySet(),
    val wrongMcqIds: Set<String> = emptySet(),
    val attempts: List<McqAttemptEntity> = emptyList(),
    val testResults: List<TestResultEntity> = emptyList(),
    val subjectStats: List<SubjectStat> = emptyList(),
    val currentTab: RootTab = RootTab.HOME,
    val backStack: List<OverlayScreen> = emptyList(),
    val activeTest: ActiveTestSession? = null,
    val cableInput: CableCalcInput = CableCalcInput(),
    val cableResult: CableCalcResult = CableCalculatorEngine.calculate(CableCalcInput()),
    val statusMessage: String? = null
) {
    val topOverlay: OverlayScreen? get() = backStack.lastOrNull()
    val totalAttempted: Int get() = attempts.size
    val totalCorrect: Int get() = attempts.count { it.isCorrect }
    val totalWrong: Int get() = totalAttempted - totalCorrect
    val overallAccuracy: Int get() = if (totalAttempted > 0) (totalCorrect * 100) / totalAttempted else 0
    val completedLessons: Int get() = allLessons.count { it.isCompleted }
    val downloadedLessons: Int get() = allLessons.count { it.isDownloaded }
}

class AcademyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AcademyRepository(application)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val answerListAdapter = moshi.adapter<List<SavedAnswerEntry>>(
        Types.newParameterizedType(List::class.java, SavedAnswerEntry::class.java)
    )

    private val _currentTab = MutableStateFlow(RootTab.HOME)
    private val _backStack = MutableStateFlow<List<OverlayScreen>>(emptyList())
    private val _activeTest = MutableStateFlow<ActiveTestSession?>(null)
    private val _cableInput = MutableStateFlow(CableCalcInput())
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isSeeded = MutableStateFlow(false)

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    private data class DbSnapshot(
        val prefs: UserPrefsState,
        val mcqs: List<McqEntity>,
        val lessons: List<LessonEntity>,
        val bookmarks: List<String>,
        val wrongIds: List<String>,
        val attempts: List<McqAttemptEntity>,
        val results: List<TestResultEntity>
    )

    private val dbFlow = combine(
        combine(repository.userPrefs, repository.allMcqs, repository.allLessons) { p, m, l -> Triple(p, m, l) },
        combine(repository.bookmarkIds, repository.wrongMcqIds, repository.allAttempts, repository.testResults) { b, w, a, r ->
            listOf(b, w, a, r)
        }
    ) { (prefs, mcqs, lessons), rest ->
        @Suppress("UNCHECKED_CAST")
        DbSnapshot(
            prefs = prefs,
            mcqs = mcqs,
            lessons = lessons,
            bookmarks = rest[0] as List<String>,
            wrongIds = rest[1] as List<String>,
            attempts = rest[2] as List<McqAttemptEntity>,
            results = rest[3] as List<TestResultEntity>
        )
    }

    val uiState: StateFlow<AcademyUiState> = combine(
        dbFlow,
        _currentTab,
        _backStack,
        _activeTest,
        combine(_cableInput, _statusMessage, _isSeeded) { c, s, ready -> Triple(c, s, ready) }
    ) { snap, tab, stack, active, (cableIn, statusMsg, ready) ->
        AcademyUiState(
            isReady = ready,
            prefs = snap.prefs,
            allMcqs = snap.mcqs,
            allLessons = snap.lessons,
            bookmarkIds = snap.bookmarks.toSet(),
            wrongMcqIds = snap.wrongIds.toSet(),
            attempts = snap.attempts,
            testResults = snap.results,
            subjectStats = repository.computeSubjectStats(snap.attempts),
            currentTab = tab,
            backStack = stack,
            activeTest = active,
            cableInput = cableIn,
            cableResult = CableCalculatorEngine.calculate(cableIn),
            statusMessage = statusMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AcademyUiState()
    )

    // Navigation
    fun selectTab(tab: RootTab) {
        _currentTab.value = tab
        _backStack.value = emptyList()
    }

    fun pushOverlay(screen: OverlayScreen) {
        _backStack.update { it + screen }
    }

    fun popOverlay() {
        val currentTop = _backStack.value.lastOrNull()
        if (currentTop is OverlayScreen.LiveTest) {
            timerJob?.cancel()
        }
        _backStack.update { if (it.isNotEmpty()) it.dropLast(1) else it }
    }

    fun clearOverlays() {
        timerJob?.cancel()
        _backStack.value = emptyList()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    // Preferences
    fun setLanguageMode(mode: LanguageMode) {
        viewModelScope.launch { repository.setLanguageMode(mode) }
    }

    fun setFontScale(level: FontScaleLevel) {
        viewModelScope.launch { repository.setFontScaleLevel(level) }
    }

    // Library & Bookmarks
    fun toggleBookmark(mcqId: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(mcqId, currentlyBookmarked)
            _statusMessage.value = if (currentlyBookmarked) "Removed from bookmarks" else "Saved to bookmarks"
        }
    }

    fun toggleLessonCompleted(lesson: LessonEntity) {
        viewModelScope.launch { repository.setLessonCompleted(lesson.id, !lesson.isCompleted) }
    }

    fun toggleLessonDownloaded(lesson: LessonEntity) {
        viewModelScope.launch { repository.setLessonDownloaded(lesson.id, !lesson.isDownloaded) }
    }

    // Cable Calculator
    fun updateCableInput(transform: (CableCalcInput) -> CableCalcInput) {
        _cableInput.update(transform)
    }

    // JSON Content Pack Import
    fun importContentPack(json: String) {
        viewModelScope.launch {
            val result = repository.importContentPackJson(json)
            result.onSuccess { count ->
                _statusMessage.value = "Imported $count verified MCQs offline!"
            }.onFailure { err ->
                _statusMessage.value = "Import failed: ${err.message}"
            }
        }
    }

    // Test Engine
    fun startTest(config: TestConfig) {
        viewModelScope.launch {
            val questions = repository.buildTestQuestions(config)
            if (questions.isEmpty()) {
                _statusMessage.value = "No MCQs matched this filter yet. Try a broader topic or import a pack."
                return@launch
            }
            val totalSeconds = if (config.mode.hasTimer) config.durationMinutes * 60 else 0
            _activeTest.value = ActiveTestSession(
                config = config,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = totalSeconds
            )
            if (questions.size < config.questionCount) {
                _statusMessage.value = "Loaded all ${questions.size} verified offline MCQs available (import JSON packs to expand up to ${config.questionCount}+)."
            }
            pushOverlay(OverlayScreen.LiveTest)
            startTimerIfNeeded(config.mode.hasTimer)
        }
    }

    private fun startTimerIfNeeded(hasTimer: Boolean) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _activeTest.value ?: break
                if (session.isSubmitted) break
                val newElapsed = session.elapsedSeconds + 1
                val newRemaining = if (hasTimer) (session.remainingSeconds - 1).coerceAtLeast(0) else 0
                _activeTest.value = session.copy(elapsedSeconds = newElapsed, remainingSeconds = newRemaining)
                if (hasTimer && newRemaining == 0) {
                    submitActiveTest()
                    break
                }
            }
        }
    }

    fun selectAnswer(mcq: McqEntity, optionIndex: Int) {
        val session = _activeTest.value ?: return
        if (session.isSubmitted) return
        val alreadyAnswered = session.answers.containsKey(mcq.id)
        if (session.config.mode.instantFeedback && alreadyAnswered) return

        val updatedAnswers = session.answers + (mcq.id to optionIndex)
        val updatedSkipped = session.skippedIds - mcq.id
        _activeTest.value = session.copy(
            answers = updatedAnswers,
            skippedIds = updatedSkipped,
            showExplanationForId = if (session.config.mode.instantFeedback) mcq.id else session.showExplanationForId
        )
        viewModelScope.launch {
            repository.recordAttempt(
                mcq = mcq,
                selectedIndex = optionIndex,
                categoryId = session.config.categoryId ?: mcq.subjectId
            )
        }
    }

    fun toggleMarkForReview(mcqId: String) {
        _activeTest.update { session ->
            session ?: return@update null
            val next = if (mcqId in session.markedIds) session.markedIds - mcqId else session.markedIds + mcqId
            session.copy(markedIds = next)
        }
    }

    fun toggleExplanation(mcqId: String) {
        _activeTest.update { session ->
            session ?: return@update null
            val next = if (session.showExplanationForId == mcqId) null else mcqId
            session.copy(showExplanationForId = next)
        }
    }

    fun goToQuestion(index: Int) {
        _activeTest.update { session ->
            session ?: return@update null
            val safe = index.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
            session.copy(currentIndex = safe)
        }
    }

    fun skipCurrentAndNext() {
        _activeTest.update { session ->
            session ?: return@update null
            val q = session.questions.getOrNull(session.currentIndex) ?: return@update session
            val nextSkipped = if (!session.answers.containsKey(q.id)) session.skippedIds + q.id else session.skippedIds
            val nextIdx = (session.currentIndex + 1).coerceAtMost(session.questions.lastIndex)
            session.copy(skippedIds = nextSkipped, currentIndex = nextIdx)
        }
    }

    fun nextQuestion() {
        _activeTest.update { session ->
            session ?: return@update null
            if (session.currentIndex < session.questions.lastIndex) {
                session.copy(currentIndex = session.currentIndex + 1)
            } else session
        }
    }

    fun previousQuestion() {
        _activeTest.update { session ->
            session ?: return@update null
            if (session.currentIndex > 0) {
                session.copy(currentIndex = session.currentIndex - 1)
            } else session
        }
    }

    fun restartActiveTest() {
        val current = _activeTest.value ?: return
        _activeTest.value = ActiveTestSession(
            config = current.config,
            questions = current.questions.shuffled(),
            remainingSeconds = if (current.config.mode.hasTimer) current.config.durationMinutes * 60 else 0
        )
        startTimerIfNeeded(current.config.mode.hasTimer)
    }

    fun submitActiveTest() {
        timerJob?.cancel()
        val session = _activeTest.value ?: return
        if (session.isSubmitted) return

        val questions = session.questions
        var correct = 0
        var wrong = 0
        var skipped = 0
        val wrongSubjectCounts = mutableMapOf<String, Int>()
        val entries = mutableListOf<SavedAnswerEntry>()

        questions.forEach { mcq ->
            val sel = session.answers[mcq.id]
            entries.add(
                SavedAnswerEntry(
                    mcqId = mcq.id,
                    selectedIndex = sel,
                    correctIndex = mcq.correctIndex,
                    markedForReview = mcq.id in session.markedIds
                )
            )
            when {
                sel == null -> {
                    skipped++
                    wrongSubjectCounts[mcq.subjectId] = (wrongSubjectCounts[mcq.subjectId] ?: 0) + 1
                }
                sel == mcq.correctIndex -> correct++
                else -> {
                    wrong++
                    wrongSubjectCounts[mcq.subjectId] = (wrongSubjectCounts[mcq.subjectId] ?: 0) + 1
                }
            }
        }

        val total = questions.size
        val pct = if (total > 0) (correct * 100) / total else 0
        val passed = pct >= session.config.mode.passPercent
        val weakCsv = wrongSubjectCounts.entries
            .sortedByDescending { it.value }
            .take(3)
            .joinToString(",") { it.key }

        val resultEntity = TestResultEntity(
            mode = session.config.mode.id,
            title = session.config.title,
            categoryId = session.config.categoryId ?: session.config.subjectId ?: "MIXED",
            totalQuestions = total,
            obtainedMarks = correct,
            correctCount = correct,
            wrongCount = wrong,
            skippedCount = skipped,
            percentage = pct,
            passed = passed,
            durationSeconds = session.elapsedSeconds,
            weakSubjectsCsv = weakCsv,
            answersJson = answerListAdapter.toJson(entries)
        )

        _activeTest.value = session.copy(isSubmitted = true)
        viewModelScope.launch {
            val savedId = repository.saveTestResult(resultEntity)
            val persisted = resultEntity.copy(id = savedId)
            _backStack.update { stack ->
                val withoutLive = stack.dropLastWhile { it is OverlayScreen.LiveTest }
                withoutLive + OverlayScreen.TestResult(persisted, questions, entries)
            }
        }
    }

    fun openHistoryResult(result: TestResultEntity, allMcqs: List<McqEntity>) {
        val entries = runCatching { answerListAdapter.fromJson(result.answersJson) }.getOrNull().orEmpty()
        val mcqMap = allMcqs.associateBy { it.id }
        val orderedMcqs = entries.mapNotNull { mcqMap[it.mcqId] }
        pushOverlay(OverlayScreen.TestResult(result, orderedMcqs, entries))
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ExamMode
import com.example.data.model.FontScaleLevel
import com.example.data.model.LanguageMode
import com.example.data.model.TestConfig
import com.example.ui.AcademyUiState
import com.example.ui.AcademyViewModel
import com.example.ui.OverlayScreen
import com.example.ui.RootTab
import com.example.ui.screens.CableCalculatorScreen
import com.example.ui.screens.ExamDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveTestScreen
import com.example.ui.screens.OfflineLessonsScreen
import com.example.ui.screens.ProgressTrackerScreen
import com.example.ui.screens.SavedMcqsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsAndPacksScreen
import com.example.ui.screens.TestHistoryScreen
import com.example.ui.screens.TestHubScreen
import com.example.ui.screens.TestResultScreen
import com.example.ui.screens.TestSetupScreen
import com.example.ui.theme.AcademyTheme
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: AcademyViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            AcademyTheme(fontScale = state.prefs.fontScaleLevel.scale) {
                AcademyAppShell(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}

private fun tabIcon(tab: RootTab, selected: Boolean): ImageVector = when (tab) {
    RootTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    RootTab.TESTS -> if (selected) Icons.Filled.Quiz else Icons.Outlined.Quiz
    RootTab.LIBRARY -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    RootTab.CALC -> if (selected) Icons.Filled.Cable else Icons.Outlined.Cable
    RootTab.PROGRESS -> if (selected) Icons.Filled.Analytics else Icons.Outlined.Analytics
}

@Composable
fun AcademyAppShell(
    state: AcademyUiState,
    viewModel: AcademyViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val overlay = state.topOverlay
    val showBottomChrome = overlay == null

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val cycleFontSize = {
        val entries = FontScaleLevel.entries
        val next = entries[(state.prefs.fontScaleLevel.ordinal + 1) % entries.size]
        viewModel.setFontScale(next)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        val isWide = maxWidth >= 840.dp

        Scaffold(
            containerColor = NavyDeepest,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomChrome && !isWide) {
                    NavigationBar(
                        containerColor = NavySurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        RootTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            val label = if (state.prefs.languageMode == LanguageMode.URDU) tab.labelUr else tab.labelEn
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyDeepest,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = ElectricBlue,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showBottomChrome && isWide) {
                    NavigationRail(
                        containerColor = NavySurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        RootTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.labelEn) },
                                label = { Text(tab.labelEn, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyDeepest,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = ElectricBlue,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (overlay != null) {
                        OverlayHost(overlay, state, viewModel, cycleFontSize)
                    } else {
                        when (state.currentTab) {
                            RootTab.HOME -> HomeDashboardScreen(
                                state = state,
                                onLanguageChange = viewModel::setLanguageMode,
                                onCycleFontSize = cycleFontSize,
                                onOpenOverlay = viewModel::pushOverlay,
                                onSelectTab = viewModel::selectTab,
                                onQuickStartTest = viewModel::startTest
                            )
                            RootTab.TESTS -> TestHubScreen(
                                state = state,
                                onOpenSetup = viewModel::pushOverlay,
                                onQuickStart = viewModel::startTest
                            )
                            RootTab.LIBRARY -> LibraryScreen(
                                state = state,
                                onOpenLesson = { viewModel.pushOverlay(OverlayScreen.LessonDetail(it)) },
                                onToggleComplete = viewModel::toggleLessonCompleted
                            )
                            RootTab.CALC -> CableCalculatorScreen(
                                state = state,
                                onUpdateInput = viewModel::updateCableInput
                            )
                            RootTab.PROGRESS -> ProgressTrackerScreen(
                                state = state,
                                onOpenOverlay = viewModel::pushOverlay,
                                onQuickStart = viewModel::startTest
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayHost(
    overlay: OverlayScreen,
    state: AcademyUiState,
    viewModel: AcademyViewModel,
    cycleFontSize: () -> Unit
) {
    when (overlay) {
        is OverlayScreen.ExamDetail -> ExamDetailScreen(
            examId = overlay.examId,
            state = state,
            onBack = viewModel::popOverlay,
            onStartConfigured = viewModel::pushOverlay,
            onQuickStart = viewModel::startTest
        )
        is OverlayScreen.TestSetup -> TestSetupScreen(
            preset = overlay,
            state = state,
            onBack = viewModel::popOverlay,
            onStart = viewModel::startTest
        )
        OverlayScreen.LiveTest -> LiveTestScreen(
            state = state,
            onExit = viewModel::popOverlay,
            onSelectAnswer = viewModel::selectAnswer,
            onToggleMark = viewModel::toggleMarkForReview,
            onToggleExplanation = viewModel::toggleExplanation,
            onToggleBookmark = viewModel::toggleBookmark,
            onPrev = viewModel::previousQuestion,
            onNext = viewModel::nextQuestion,
            onSkip = viewModel::skipCurrentAndNext,
            onGoTo = viewModel::goToQuestion,
            onRestart = viewModel::restartActiveTest,
            onSubmit = viewModel::submitActiveTest,
            onCycleFontSize = cycleFontSize
        )
        is OverlayScreen.TestResult -> TestResultScreen(
            result = overlay.result,
            reviewMcqs = overlay.reviewMcqs,
            answers = overlay.answers,
            onBack = viewModel::popOverlay,
            onPracticeWeak = viewModel::startTest
        )
        is OverlayScreen.LessonDetail -> LessonDetailScreen(
            lesson = overlay.lesson,
            state = state,
            onBack = viewModel::popOverlay,
            onToggleComplete = viewModel::toggleLessonCompleted,
            onToggleDownload = viewModel::toggleLessonDownloaded,
            onPracticeSubject = viewModel::startTest
        )
        OverlayScreen.Bookmarks -> SavedMcqsScreen(
            title = "Bookmarked Questions",
            subtitleUr = "محفوظ شدہ سوالات",
            mcqs = state.allMcqs.filter { it.id in state.bookmarkIds },
            bookmarkIds = state.bookmarkIds,
            emptyMessage = "No bookmarked questions yet. Tap the bookmark icon during any test to save questions offline.",
            onBack = viewModel::popOverlay,
            onToggleBookmark = viewModel::toggleBookmark
        )
        OverlayScreen.WeakQuestions -> {
            val weakList = state.allMcqs.filter { it.id in state.wrongMcqIds }
            SavedMcqsScreen(
                title = "Weak Questions to Review",
                subtitleUr = "کمزور اور غلط شدہ سوالات",
                mcqs = weakList,
                bookmarkIds = state.bookmarkIds,
                emptyMessage = "Great work! No missed questions yet. Attempt tests to track weak topics automatically.",
                onBack = viewModel::popOverlay,
                onToggleBookmark = viewModel::toggleBookmark,
                onStartDrill = {
                    viewModel.startTest(
                        TestConfig(
                            mode = ExamMode.WEAK_TOPICS,
                            title = "Weak Questions Drill",
                            questionCount = weakList.size.coerceAtLeast(20)
                        )
                    )
                }
            )
        }
        OverlayScreen.TestHistory -> TestHistoryScreen(
            results = state.testResults,
            onBack = viewModel::popOverlay,
            onOpenResult = { res -> viewModel.openHistoryResult(res, state.allMcqs) }
        )
        OverlayScreen.OfflineLessons -> OfflineLessonsScreen(
            lessons = state.allLessons,
            onBack = viewModel::popOverlay,
            onOpenLesson = { viewModel.pushOverlay(OverlayScreen.LessonDetail(it)) }
        )
        OverlayScreen.SettingsAndPacks -> SettingsAndPacksScreen(
            state = state,
            onBack = viewModel::popOverlay,
            onLanguageChange = viewModel::setLanguageMode,
            onFontScaleChange = viewModel::setFontScale,
            onImportPackJson = viewModel::importContentPack
        )
        is OverlayScreen.SearchResults -> SearchScreen(
            initialQuery = overlay.initialQuery,
            allMcqs = state.allMcqs,
            bookmarkIds = state.bookmarkIds,
            onBack = viewModel::popOverlay,
            onToggleBookmark = viewModel::toggleBookmark
        )
    }
}

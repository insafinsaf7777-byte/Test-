package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExamCatalog
import com.example.data.model.ExamMode
import com.example.data.model.LanguageMode
import com.example.data.model.TestConfig
import com.example.ui.AcademyUiState
import com.example.ui.OverlayScreen
import com.example.ui.components.AcademyTopBar
import com.example.ui.components.InitialsBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCorrect
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.urduBodyStyle

@Composable
fun TestHubScreen(
    state: AcademyUiState,
    onOpenSetup: (OverlayScreen.TestSetup) -> Unit,
    onQuickStart: (TestConfig) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Interactive Exam Engine",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            if (state.prefs.languageMode != LanguageMode.ENGLISH) {
                Text(
                    text = "لائیو ٹیسٹ سسٹم — تمام 10 امتحانی موڈز",
                    style = urduBodyStyle(LocalFontScale.current, 15f),
                    color = AmberOrange
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Choose any mode below. Configure 20, 50, 100, 200, or 500 MCQ sets and exam timer.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        items(ExamMode.entries) { mode ->
            Surface(
                onClick = {
                    if (mode == ExamMode.DAILY_TEST) {
                        onQuickStart(TestConfig(mode = mode, title = "Daily Test", questionCount = 20, durationMinutes = 20))
                    } else {
                        onOpenSetup(OverlayScreen.TestSetup(presetMode = mode, title = mode.titleEn))
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (mode.instantFeedback) ElectricBlue.copy(alpha = 0.4f) else AmberOrange.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .testTag("mode_card_${mode.id.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (mode.hasTimer) Icons.Filled.Timer else Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (mode.instantFeedback) ElectricBlue else AmberOrange,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.titleEn, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                        if (state.prefs.languageMode != LanguageMode.ENGLISH) {
                            Text(mode.titleUr, style = urduBodyStyle(LocalFontScale.current, 14f), color = AmberOrange)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(mode.descriptionEn, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Surface(
                        color = if (mode.instantFeedback) EmeraldCorrect.copy(alpha = 0.16f) else AmberOrange.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (mode.instantFeedback) "Instant" else "Exam",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mode.instantFeedback) EmeraldCorrect else AmberOrange,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExamDetailScreen(
    examId: String,
    state: AcademyUiState,
    onBack: () -> Unit,
    onStartConfigured: (OverlayScreen.TestSetup) -> Unit,
    onQuickStart: (TestConfig) -> Unit
) {
    BackHandler(onBack = onBack)
    val exam = ExamCatalog.getExamById(examId) ?: return
    val matchingCount = state.allMcqs.count { it.matchesExam(examId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        AcademyTopBar(
            title = exam.titleEn,
            subtitleUr = exam.titleUr,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavyCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, exam.accentColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InitialsBadge(text = exam.shortBadge, color = exam.accentColor)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exam.titleEn, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(exam.titleUr, style = urduBodyStyle(LocalFontScale.current, 15f), color = exam.accentColor)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(exam.patternSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = NavyCardElevated,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = AmberOrange, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "$matchingCount tagged verified practice MCQs offline • Practice pattern only (not official past paper).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onQuickStart(
                            TestConfig(
                                mode = ExamMode.PRACTICE,
                                categoryId = exam.id,
                                title = "${exam.titleEn} Practice",
                                questionCount = 20,
                                durationMinutes = 25
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("exam_detail_practice_btn")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start Instant Practice Mode", fontWeight = FontWeight.Bold)
                }
            }

            item {
                Button(
                    onClick = {
                        onStartConfigured(
                            OverlayScreen.TestSetup(
                                presetMode = ExamMode.TIMED_TEST,
                                categoryId = exam.id,
                                title = "${exam.titleEn} Timed Test"
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberOrange, contentColor = NavyDeepest),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("exam_detail_timed_btn")
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Configure Timed / Mock Exam", fontWeight = FontWeight.ExtraBold)
                }
            }

            item {
                SectionHeader(titleEn = "Recommended Modes", titleUr = "مناسب ٹیسٹ موڈز")
            }
            items(listOf(ExamMode.PAST_PATTERN, ExamMode.FULL_MOCK, ExamMode.WEAK_TOPICS, ExamMode.FINAL_EXAM)) { mode ->
                Surface(
                    onClick = {
                        onStartConfigured(OverlayScreen.TestSetup(mode, categoryId = exam.id, title = "${exam.shortBadge} • ${mode.titleEn}"))
                    },
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.titleEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(mode.descriptionEn, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Text("Open", style = MaterialTheme.typography.labelLarge, color = ElectricBlue)
                    }
                }
            }
        }
    }
}

@Composable
fun TestSetupScreen(
    preset: OverlayScreen.TestSetup,
    state: AcademyUiState,
    onBack: () -> Unit,
    onStart: (TestConfig) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedMode by rememberSaveable { mutableStateOf(preset.presetMode) }
    var selectedSubject by rememberSaveable { mutableStateOf(preset.subjectId) }
    var selectedCount by rememberSaveable { mutableIntStateOf(20) }
    var selectedMinutes by rememberSaveable { mutableIntStateOf(30) }

    val availablePool = state.allMcqs.count { mcq ->
        val okSubj = selectedSubject == null || mcq.subjectId == selectedSubject
        val okCat = preset.categoryId == null || mcq.matchesExam(preset.categoryId)
        okSubj && okCat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        AcademyTopBar(
            title = preset.title,
            subtitleUr = selectedMode.titleUr,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(titleEn = "1. Exam Mode", titleUr = "ٹیسٹ موڈ منتخب کریں")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExamMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.titleEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = NavyDeepest
                            )
                        )
                    }
                }
            }

            item {
                SectionHeader(titleEn = "2. Subject Filter", titleUr = "مضمون منتخب کریں")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { selectedSubject = null },
                        label = { Text("All Subjects") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberOrange,
                            selectedLabelColor = NavyDeepest
                        )
                    )
                    ExamCatalog.subjects.forEach { s ->
                        FilterChip(
                            selected = selectedSubject == s.id,
                            onClick = { selectedSubject = s.id },
                            label = { Text(s.titleEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberOrange,
                                selectedLabelColor = NavyDeepest
                            )
                        )
                    }
                }
            }

            item {
                SectionHeader(titleEn = "3. Question Count Target", titleUr = "سوالات کی تعداد")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(20, 50, 100, 200, 500).forEach { count ->
                        FilterChip(
                            selected = selectedCount == count,
                            onClick = { selectedCount = count },
                            label = { Text("$count MCQs") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = NavyDeepest
                            )
                        )
                    }
                }
                if (availablePool < selectedCount) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Note: Current offline bank has $availablePool matching verified MCQs (no duplicate filler generated). Import JSON packs in Settings to expand up to $selectedCount+.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberOrange
                    )
                }
            }

            item {
                SectionHeader(titleEn = "4. Test Duration", titleUr = "ٹیسٹ کا وقت")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 30, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = selectedMinutes == mins,
                            onClick = { selectedMinutes = mins },
                            label = { Text("$mins min") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldCorrect,
                                selectedLabelColor = NavyDeepest
                            )
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    onStart(
                        TestConfig(
                            mode = selectedMode,
                            categoryId = preset.categoryId,
                            subjectId = selectedSubject,
                            title = preset.title,
                            questionCount = selectedCount,
                            durationMinutes = selectedMinutes
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(54.dp)
                    .testTag("start_configured_test_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "START ${selectedMode.titleEn.uppercase()}",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

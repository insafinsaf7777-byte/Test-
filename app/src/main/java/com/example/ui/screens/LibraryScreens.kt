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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonEntity
import com.example.data.model.ExamMode
import com.example.data.model.LanguageMode
import com.example.data.model.TestConfig
import com.example.ui.AcademyUiState
import com.example.ui.components.AcademyTopBar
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

private val LIBRARY_FILTERS = listOf(
    "ALL" to "All Books",
    "DAE_ELECTRICAL" to "DAE 3-Year",
    "GRID_STATION" to "Power Grid",
    "CABLE_GUIDE" to "Cable Guide",
    "GK" to "Pakistan GK",
    "MATH" to "Math",
    "ENGLISH" to "English",
    "URDU" to "Urdu",
    "COMPUTER" to "Computer"
)

@Composable
fun LibraryScreen(
    state: AcademyUiState,
    onOpenLesson: (LessonEntity) -> Unit,
    onToggleComplete: (LessonEntity) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedYear by rememberSaveable { mutableIntStateOf(0) } // 0 = All years

    val filtered = state.allLessons.filter { lesson ->
        val okType = selectedFilter == "ALL" || lesson.libraryType == selectedFilter
        val okYear = selectedFilter != "DAE_ELECTRICAL" || selectedYear == 0 || lesson.year == selectedYear
        okType && okYear
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Study Library & DAE Books",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            if (state.prefs.languageMode != LanguageMode.ENGLISH) {
                Text(
                    text = "ڈی اے ای الیکٹریکل (3 سال) اور تمام مضامین کے نوٹس",
                    style = urduBodyStyle(LocalFontScale.current, 15f),
                    color = AmberOrange
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Core reference notes, formulas, solved numericals, short & long questions. Verify official PBTE/TEVTA syllabus editions for diploma exams.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LIBRARY_FILTERS.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = {
                            selectedFilter = key
                            if (key != "DAE_ELECTRICAL") selectedYear = 0
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = NavyDeepest
                        )
                    )
                }
            }
        }

        if (selectedFilter == "DAE_ELECTRICAL") {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "All 3 Years", 1 to "Year 1", 2 to "Year 2", 3 to "Year 3").forEach { (yr, label) ->
                        FilterChip(
                            selected = selectedYear == yr,
                            onClick = { selectedYear = yr },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberOrange,
                                selectedLabelColor = NavyDeepest
                            )
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { lesson ->
            Surface(
                onClick = { onOpenLesson(lesson) },
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (lesson.isCompleted) EmeraldCorrect.copy(alpha = 0.5f) else NavyOutline,
                        RoundedCornerShape(16.dp)
                    )
                    .testTag("lesson_card_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = if (lesson.year > 0) ElectricBlue else AmberOrange,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (lesson.year > 0) ElectricBlue.copy(alpha = 0.16f) else AmberOrange.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (lesson.year > 0) "Year ${lesson.year} • Ch ${lesson.chapterNumber}" else lesson.libraryType.replace("_", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (lesson.year > 0) ElectricBlue else AmberOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (lesson.isDownloaded) {
                                Icon(Icons.Filled.CloudDone, contentDescription = "Saved offline", tint = EmeraldCorrect, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(lesson.titleEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        if (state.prefs.languageMode != LanguageMode.ENGLISH) {
                            Text(
                                text = lesson.titleUr,
                                style = urduBodyStyle(LocalFontScale.current, 13.5f),
                                color = TextSecondary
                            )
                        }
                        Text(lesson.subject, style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    }
                    IconButton(onClick = { onToggleComplete(lesson) }) {
                        Icon(
                            imageVector = if (lesson.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = if (lesson.isCompleted) "Mark incomplete" else "Mark completed",
                            tint = if (lesson.isCompleted) EmeraldCorrect else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LessonDetailScreen(
    lesson: LessonEntity,
    state: AcademyUiState,
    onBack: () -> Unit,
    onToggleComplete: (LessonEntity) -> Unit,
    onToggleDownload: (LessonEntity) -> Unit,
    onPracticeSubject: (TestConfig) -> Unit
) {
    BackHandler(onBack = onBack)
    val latestLesson = state.allLessons.find { it.id == lesson.id } ?: lesson
    val fontScale = LocalFontScale.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        AcademyTopBar(
            title = latestLesson.subject,
            subtitleUr = latestLesson.subjectUr,
            onBack = onBack,
            actions = {
                IconButton(onClick = { onToggleDownload(latestLesson) }, modifier = Modifier.testTag("lesson_download_btn")) {
                    Icon(
                        imageVector = if (latestLesson.isDownloaded) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                        contentDescription = "Toggle offline save",
                        tint = if (latestLesson.isDownloaded) EmeraldCorrect else TextSecondary
                    )
                }
                IconButton(onClick = { onToggleComplete(latestLesson) }, modifier = Modifier.testTag("lesson_complete_btn")) {
                    Icon(
                        imageVector = if (latestLesson.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = "Toggle completed",
                        tint = if (latestLesson.isCompleted) EmeraldCorrect else AmberOrange
                    )
                }
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = latestLesson.titleEn,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = latestLesson.titleUr,
                    style = urduBodyStyle(fontScale, 17f, FontWeight.Bold),
                    color = AmberOrange,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                InfoBlockCard("Core Lesson", latestLesson.contentEn, latestLesson.contentUr, ElectricBlue)
            }

            item {
                SectionHeader(titleEn = "Important Definitions", titleUr = "اہم تعریفیں")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    latestLesson.definitions.split("|").map { it.trim() }.filter { it.isNotEmpty() }.forEach { def ->
                        Surface(
                            color = NavyCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(12.dp))
                        ) {
                            Text(def, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }

            item {
                SectionHeader(titleEn = "Important Formulas", titleUr = "اہم فارمولے")
                Surface(
                    color = NavyCardElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, AmberOrange.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        latestLesson.formulas.split("|").map { it.trim() }.filter { it.isNotEmpty() }.forEach { f ->
                            Text(
                                text = "• $f",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFE5B8)
                            )
                        }
                    }
                }
            }

            item {
                InfoBlockCard(
                    "Solved Numerical / Example",
                    latestLesson.solvedNumericalEn,
                    latestLesson.solvedNumericalUr,
                    EmeraldCorrect
                )
            }

            item {
                InfoBlockCard(
                    "Short & Long Questions",
                    "Short:\n${latestLesson.shortQuestions}\n\nLong:\n${latestLesson.longQuestions}",
                    "",
                    ElectricBlue
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    onPracticeSubject(
                        TestConfig(
                            mode = ExamMode.TOPIC_WISE,
                            subjectId = latestLesson.linkedSubjectId,
                            title = "${latestLesson.subject} MCQs",
                            questionCount = 20
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp).testTag("lesson_practice_mcqs_btn")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Practice Related MCQs", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun InfoBlockCard(
    heading: String,
    bodyEn: String,
    bodyUr: String,
    accent: Color
) {
    Surface(
        color = NavyCard,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(heading, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.ExtraBold)
            Text(bodyEn, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            if (bodyUr.isNotBlank()) {
                Text(
                    text = bodyUr,
                    style = urduBodyStyle(LocalFontScale.current, 15f),
                    color = Color(0xFFFFE5B8),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonEntity
import com.example.data.local.McqEntity
import com.example.data.local.TestResultEntity
import com.example.data.model.ExamMode
import com.example.data.model.FontScaleLevel
import com.example.data.model.LanguageMode
import com.example.data.model.TestConfig
import com.example.ui.AcademyUiState
import com.example.ui.OverlayScreen
import com.example.ui.components.AcademyTopBar
import com.example.ui.components.LanguageAndFontBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadgeCard
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.CrimsonWrong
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
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun ProgressTrackerScreen(
    state: AcademyUiState,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onQuickStart: (TestConfig) -> Unit
) {
    val weakSubjects = state.subjectStats
        .filter { it.attempted > 0 && it.accuracyPercent < 70 }
        .sortedBy { it.accuracyPercent }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Performance & Progress",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            if (state.prefs.languageMode != LanguageMode.ENGLISH) {
                Text("طلبہ کی کارکردگی اور پیشرفت رپورٹ", style = urduBodyStyle(LocalFontScale.current, 15f), color = AmberOrange)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBadgeCard("${state.totalAttempted}", "Attempted", ElectricBlue, Modifier.weight(1f))
                StatBadgeCard("${state.totalCorrect}", "Correct", EmeraldCorrect, Modifier.weight(1f))
                StatBadgeCard("${state.totalWrong}", "Wrong", CrimsonWrong, Modifier.weight(1f))
                StatBadgeCard("${state.overallAccuracy}%", "Accuracy", AmberOrange, Modifier.weight(1f))
            }
        }

        item {
            Surface(
                color = NavyCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Daily Learning Streak: ${state.prefs.streakDays} day(s)", style = MaterialTheme.typography.titleSmall, color = AmberOrange, fontWeight = FontWeight.Bold)
                        Text("Completed Chapters: ${state.completedLessons} / ${state.allLessons.size}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    OutlinedButton(onClick = { onOpenOverlay(OverlayScreen.SettingsAndPacks) }) {
                        Text("Packs / Settings", color = ElectricBlue)
                    }
                }
            }
        }

        if (weakSubjects.isNotEmpty()) {
            item {
                Surface(
                    color = AmberOrange.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, AmberOrange.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Auto-Recommended Weak Subjects", style = MaterialTheme.typography.titleSmall, color = AmberOrange, fontWeight = FontWeight.Bold)
                        Text(weakSubjects.joinToString(" • ") { "${it.titleEn} (${it.accuracyPercent}%)" }, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Button(
                            onClick = { onQuickStart(TestConfig(ExamMode.WEAK_TOPICS, title = "Weak Topics Drill", questionCount = 20)) },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberOrange, contentColor = NavyDeepest),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Practice Weak Subjects Now", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(titleEn = "Subject-wise Accuracy", titleUr = "مضمون کے لحاظ سے کارکردگی")
        }

        items(state.subjectStats) { stat ->
            Surface(
                color = NavyCard,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stat.titleEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (stat.attempted == 0) "Not started" else "${stat.correct}/${stat.attempted} (${stat.accuracyPercent}%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                stat.attempted == 0 -> TextSecondary
                                stat.accuracyPercent >= 70 -> EmeraldCorrect
                                else -> AmberOrange
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (stat.attempted == 0) 0f else stat.accuracyPercent / 100f },
                        color = if (stat.accuracyPercent >= 70) EmeraldCorrect else AmberOrange,
                        trackColor = NavyOutline,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onOpenOverlay(OverlayScreen.TestHistory) },
                    modifier = Modifier.weight(1f)
                ) { Text("Test History (${state.testResults.size})", color = ElectricBlue) }
                OutlinedButton(
                    onClick = { onOpenOverlay(OverlayScreen.Bookmarks) },
                    modifier = Modifier.weight(1f)
                ) { Text("Bookmarks (${state.bookmarkIds.size})", color = EmeraldCorrect) }
            }
        }
    }
}

@Composable
fun SavedMcqsScreen(
    title: String,
    subtitleUr: String,
    mcqs: List<McqEntity>,
    bookmarkIds: Set<String>,
    emptyMessage: String,
    onBack: () -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    onStartDrill: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(NavyDeepest)) {
        AcademyTopBar(title = title, subtitleUr = subtitleUr, onBack = onBack)
        if (mcqs.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.BookmarkBorder, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(emptyMessage, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onStartDrill != null) {
                    item {
                        Button(
                            onClick = onStartDrill,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberOrange, contentColor = NavyDeepest),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Practice All ${mcqs.size} Questions", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                items(mcqs, key = { it.id }) { mcq ->
                    val bookmarked = mcq.id in bookmarkIds
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(mcq.questionEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onToggleBookmark(mcq.id, bookmarked) }) {
                                    Icon(
                                        imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.Delete,
                                        contentDescription = "Remove bookmark",
                                        tint = if (bookmarked) EmeraldCorrect else TextSecondary
                                    )
                                }
                            }
                            if (mcq.questionUr.isNotBlank()) {
                                Text(mcq.questionUr, style = urduBodyStyle(LocalFontScale.current, 14.5f), color = Color(0xFFFFE5B8), modifier = Modifier.fillMaxWidth())
                            }
                            Text(
                                text = "✅ ${listOf("A", "B", "C", "D")[mcq.correctIndex]}. ${mcq.optionEn(mcq.correctIndex)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldCorrect,
                                fontWeight = FontWeight.Bold
                            )
                            Text(mcq.explanationEn, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TestHistoryScreen(
    results: List<TestResultEntity>,
    onBack: () -> Unit,
    onOpenResult: (TestResultEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val platformLocale = androidx.compose.ui.platform.LocalLocale.current.platformLocale
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", platformLocale)
    Column(modifier = Modifier.fillMaxSize().background(NavyDeepest)) {
        AcademyTopBar(title = "My Test Results", subtitleUr = "میرے ٹیسٹ رزلٹ", onBack = onBack)
        if (results.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No completed tests yet. Start a Practice or Mock Test to see your history!", color = TextSecondary)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(results, key = { it.id }) { res ->
                    Surface(
                        onClick = { onOpenResult(res) },
                        color = NavyCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, (if (res.passed) EmeraldCorrect else CrimsonWrong).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(res.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${res.mode} • ${sdf.format(Date(res.timestamp))}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text("Correct: ${res.correctCount} • Wrong: ${res.wrongCount} • Skip: ${res.skippedCount}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${res.percentage}%", style = MaterialTheme.typography.titleLarge, color = if (res.passed) EmeraldCorrect else CrimsonWrong, fontWeight = FontWeight.ExtraBold)
                                Text(if (res.passed) "PASS" else "RETRY", style = MaterialTheme.typography.labelSmall, color = if (res.passed) EmeraldCorrect else CrimsonWrong, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineLessonsScreen(
    lessons: List<LessonEntity>,
    onBack: () -> Unit,
    onOpenLesson: (LessonEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val offline = lessons.filter { it.isDownloaded }
    Column(modifier = Modifier.fillMaxSize().background(NavyDeepest)) {
        AcademyTopBar(title = "Downloaded Offline Lessons", subtitleUr = "آف لائن محفوظ اسباق", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(offline, key = { it.id }) { lesson ->
                Surface(
                    onClick = { onOpenLesson(lesson) },
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.CloudDone, contentDescription = null, tint = EmeraldCorrect)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lesson.titleEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text(lesson.subject, style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    initialQuery: String,
    allMcqs: List<McqEntity>,
    bookmarkIds: Set<String>,
    onBack: () -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val matches = if (query.isBlank()) allMcqs.take(15) else allMcqs.filter {
        it.questionEn.contains(query, ignoreCase = true) ||
            it.questionUr.contains(query, ignoreCase = true) ||
            it.topic.contains(query, ignoreCase = true) ||
            it.examTags.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().background(NavyDeepest)) {
        AcademyTopBar(title = "Search MCQ Bank", subtitleUr = "سوالات تلاش کریں", onBack = onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search transformer, NTS, OLTC, Urdu...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).testTag("search_input")
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(matches, key = { it.id }) { mcq ->
                val bookmarked = mcq.id in bookmarkIds
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(mcq.questionEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onToggleBookmark(mcq.id, bookmarked) }) {
                                Icon(
                                    if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (bookmarked) EmeraldCorrect else TextSecondary
                                )
                            }
                        }
                        if (mcq.questionUr.isNotBlank()) {
                            Text(mcq.questionUr, style = urduBodyStyle(LocalFontScale.current, 14f), color = Color(0xFFFFE5B8), modifier = Modifier.fillMaxWidth())
                        }
                        Text("✅ ${mcq.optionEn(mcq.correctIndex)}", style = MaterialTheme.typography.bodySmall, color = EmeraldCorrect, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsAndPacksScreen(
    state: AcademyUiState,
    onBack: () -> Unit,
    onLanguageChange: (LanguageMode) -> Unit,
    onFontScaleChange: (FontScaleLevel) -> Unit,
    onImportPackJson: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var jsonInput by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(NavyDeepest)) {
        AcademyTopBar(title = "Settings & Expandable Packs", subtitleUr = "سیٹنگز اور آف لائن پیک", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SectionHeader(titleEn = "Language & Font Size", titleUr = "زبان اور فونٹ کا سائز")
                LanguageAndFontBar(
                    languageMode = state.prefs.languageMode,
                    fontScaleLevel = state.prefs.fontScaleLevel,
                    onLanguageChange = onLanguageChange,
                    onCycleFontSize = {
                        val values = FontScaleLevel.entries
                        val next = values[(state.prefs.fontScaleLevel.ordinal + 1) % values.size]
                        onFontScaleChange(next)
                    }
                )
            }

            item {
                SectionHeader(titleEn = "Offline Database Status", titleUr = "آف لائن ڈیٹا بیس")
                Surface(color = NavyCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, NavyOutline, RoundedCornerShape(16.dp))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Installed Verified MCQs: ${state.allMcqs.size}", style = MaterialTheme.typography.titleSmall, color = ElectricBlue, fontWeight = FontWeight.Bold)
                        Text("Installed Study Chapters: ${state.allLessons.size}", style = MaterialTheme.typography.titleSmall, color = EmeraldCorrect, fontWeight = FontWeight.Bold)
                        Text("100% functional offline — no account or internet required.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            item {
                SectionHeader(titleEn = "Import Expandable MCQ Pack (JSON)", titleUr = "اضافی ایم سی کیو پیک شامل کریں")
                Text(
                    text = "Paste a verified JSON content pack below to permanently add hundreds or thousands of new bilingual MCQs into your offline Room database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    placeholder = { Text("{\"packName\":\"WAPDA Extra\",\"mcqs\":[...]}") },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("json_pack_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onImportPackJson(jsonInput)
                        jsonInput = ""
                    },
                    enabled = jsonInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("import_pack_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import Pack into Offline Database", fontWeight = FontWeight.Bold)
                }
            }

            item {
                Surface(color = NavyCardElevated, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("App Info", style = MaterialTheme.typography.labelLarge, color = AmberOrange)
                        Text("Pakistan Master Test Academy Pro\nPackage: com.pakistan.mastertestacademy.pro\nOffline Room + DataStore Architecture", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ExamCatalog
import com.example.data.model.ExamCategory
import com.example.data.model.ExamGroup
import com.example.data.model.ExamMode
import com.example.data.model.FontScaleLevel
import com.example.data.model.LanguageMode
import com.example.data.model.TestConfig
import com.example.ui.AcademyUiState
import com.example.ui.OverlayScreen
import com.example.ui.RootTab
import com.example.ui.components.InitialsBadge
import com.example.ui.components.LanguageAndFontBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadgeCard
import com.example.ui.components.subjectIconFor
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
fun HomeDashboardScreen(
    state: AcademyUiState,
    onLanguageChange: (LanguageMode) -> Unit,
    onCycleFontSize: () -> Unit,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onSelectTab: (RootTab) -> Unit,
    onQuickStartTest: (TestConfig) -> Unit
) {
    var selectedGroup by rememberSaveable { mutableStateOf<ExamGroup?>(null) }
    val filteredExams = if (selectedGroup == null) ExamCatalog.examCategories
    else ExamCatalog.examCategories.filter { it.group == selectedGroup }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, NavyOutline, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_academy_hero_1797936781303),
                    contentDescription = "Pakistan Master Test Academy Pro Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyDeepest.copy(alpha = 0.94f),
                                    NavyDeepest.copy(alpha = 0.72f),
                                    NavyDeepest.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = AmberOrange.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "OFFLINE BILINGUAL PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberOrange,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "PAKISTAN MASTER\nTEST ACADEMY PRO",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "پاکستان ماسٹر ٹیسٹ اکیڈمی پرو",
                                style = urduBodyStyle(LocalFontScale.current, 15f, FontWeight.Bold),
                                color = AmberOrange
                            )
                        }
                        IconButton(
                            onClick = { onOpenOverlay(OverlayScreen.SettingsAndPacks) },
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings and content packs",
                                tint = TextPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onQuickStartTest(
                                    TestConfig(
                                        mode = ExamMode.DAILY_TEST,
                                        title = "Daily Mixed Test",
                                        questionCount = 20,
                                        durationMinutes = 20
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("home_start_daily_test")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Daily Test", fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            onClick = { onOpenOverlay(OverlayScreen.SearchResults("")) },
                            shape = RoundedCornerShape(12.dp),
                            color = NavyCard.copy(alpha = 0.9f),
                            modifier = Modifier
                                .border(1.dp, NavyOutline, RoundedCornerShape(12.dp))
                                .testTag("home_search_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Search MCQs", tint = TextPrimary, modifier = Modifier.size(18.dp))
                                Text("Search", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Language + Font Size Bar
        item {
            LanguageAndFontBar(
                languageMode = state.prefs.languageMode,
                fontScaleLevel = state.prefs.fontScaleLevel,
                onLanguageChange = onLanguageChange,
                onCycleFontSize = onCycleFontSize
            )
        }

        // Real Live Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatBadgeCard(
                    value = "${state.allMcqs.size}",
                    label = "Verified MCQs",
                    accent = ElectricBlue,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    value = "${state.overallAccuracy}%",
                    label = "Accuracy",
                    accent = EmeraldCorrect,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    value = "${state.prefs.streakDays}d",
                    label = "Streak",
                    accent = AmberOrange,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    value = "${state.completedLessons}/${state.allLessons.size}",
                    label = "Lessons",
                    accent = Color(0xFF00D4FF),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions Grid (Bookmarks, Weak Questions, Mock Test, Results, Offline Lessons)
        item {
            SectionHeader(
                titleEn = "My Learning Workspace",
                titleUr = "میری تیاری کا ڈیش بورڈ",
                languageMode = state.prefs.languageMode
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        title = "Mock Test",
                        subtitle = "Full syllabus",
                        icon = Icons.Filled.Quiz,
                        accent = ElectricBlue,
                        modifier = Modifier.weight(1f).testTag("qa_mock_test")
                    ) {
                        onOpenOverlay(OverlayScreen.TestSetup(ExamMode.FULL_MOCK, title = "Full Mock Test"))
                    }
                    QuickActionTile(
                        title = "Weak Topics",
                        subtitle = "${state.wrongMcqIds.size} to review",
                        icon = Icons.Filled.ErrorOutline,
                        accent = AmberOrange,
                        modifier = Modifier.weight(1f).testTag("qa_weak_questions")
                    ) {
                        onOpenOverlay(OverlayScreen.WeakQuestions)
                    }
                    QuickActionTile(
                        title = "Bookmarks",
                        subtitle = "${state.bookmarkIds.size} saved",
                        icon = Icons.Filled.Bookmark,
                        accent = EmeraldCorrect,
                        modifier = Modifier.weight(1f).testTag("qa_bookmarks")
                    ) {
                        onOpenOverlay(OverlayScreen.Bookmarks)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        title = "My Results",
                        subtitle = "${state.testResults.size} attempts",
                        icon = Icons.Filled.History,
                        accent = Color(0xFF8B7CFF),
                        modifier = Modifier.weight(1f).testTag("qa_results")
                    ) {
                        onOpenOverlay(OverlayScreen.TestHistory)
                    }
                    QuickActionTile(
                        title = "Offline Books",
                        subtitle = "${state.downloadedLessons} ready",
                        icon = Icons.Filled.CloudDone,
                        accent = Color(0xFF00D4FF),
                        modifier = Modifier.weight(1f).testTag("qa_offline_lessons")
                    ) {
                        onOpenOverlay(OverlayScreen.OfflineLessons)
                    }
                    QuickActionTile(
                        title = "Daily Test",
                        subtitle = "Mixed set",
                        icon = Icons.Filled.Today,
                        accent = AmberOrange,
                        modifier = Modifier.weight(1f).testTag("qa_daily_test")
                    ) {
                        onQuickStartTest(TestConfig(ExamMode.DAILY_TEST, title = "Daily Test", questionCount = 20, durationMinutes = 20))
                    }
                }
            }
        }

        // Power Grid Station Academy Spotlight Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, AmberOrange.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .clickable {
                        onOpenOverlay(
                            OverlayScreen.TestSetup(
                                presetMode = ExamMode.PRACTICE,
                                subjectId = "GRID",
                                title = "Power Grid Station Academy"
                            )
                        )
                    }
                    .testTag("grid_academy_spotlight")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_grid_banner_1797936783586),
                    contentDescription = "132 kV Power Grid Station Academy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(NavyDeepest.copy(alpha = 0.92f), NavyDeepest.copy(alpha = 0.35f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.CenterStart)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = AmberOrange, modifier = Modifier.size(18.dp))
                        Text("POWER GRID STATION ACADEMY", style = MaterialTheme.typography.labelLarge, color = AmberOrange, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("11–500 kV • Transformers • Relays • SCADA", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("گرڈ اسٹیشن آپریشن، پروٹیکشن ریلے اور سیفٹی", style = urduBodyStyle(LocalFontScale.current, 14f), color = TextSecondary)
                }
            }
        }

        // All 24 Examination Categories
        item {
            SectionHeader(
                titleEn = "Examination Categories (24)",
                titleUr = "امتحانی کیٹیگریز",
                languageMode = state.prefs.languageMode
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedGroup == null,
                    onClick = { selectedGroup = null },
                    label = { Text("All 24") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = NavyDeepest
                    )
                )
                ExamGroup.entries.forEach { group ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = { Text(group.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = NavyDeepest
                        )
                    )
                }
            }
        }

        // 2-column grid of exam categories
        val chunked = filteredExams.chunked(2)
        items(chunked.size) { rowIndex ->
            val pair = chunked[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { exam ->
                    ExamCategoryCard(
                        exam = exam,
                        languageMode = state.prefs.languageMode,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenOverlay(OverlayScreen.ExamDetail(exam.id)) }
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Subjects Hub
        item {
            SectionHeader(
                titleEn = "Subject Study Banks",
                titleUr = "مضامین کے اسٹڈی بینک",
                languageMode = state.prefs.languageMode,
                actionLabel = "All Books",
                onAction = { onSelectTab(RootTab.LIBRARY) }
            )
        }

        val subjectChunks = ExamCatalog.subjects.chunked(2)
        items(subjectChunks.size) { idx ->
            val pair = subjectChunks[idx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { subj ->
                    val count = state.allMcqs.count { it.subjectId == subj.id }
                    Surface(
                        onClick = {
                            onOpenOverlay(
                                OverlayScreen.TestSetup(
                                    presetMode = ExamMode.TOPIC_WISE,
                                    subjectId = subj.id,
                                    title = subj.titleEn
                                )
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = NavyCard,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, NavyOutline, RoundedCornerShape(16.dp))
                            .testTag("subject_card_${subj.id.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = subjectIconFor(subj.iconKey),
                                    contentDescription = subj.titleEn,
                                    tint = subj.accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "$count MCQs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subj.accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = subj.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (state.prefs.languageMode != LanguageMode.ENGLISH) {
                                Text(
                                    text = subj.titleUr,
                                    style = urduBodyStyle(LocalFontScale.current, 13f),
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Honest Readiness Notice
        item {
            Surface(
                color = NavyCardElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp)
                    .border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = AmberOrange, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Honest Preparation Guarantee: No app can guarantee 100% exam selection. This academy provides verified bilingual practice, real-time explanations, and expandable offline JSON packs to maximize your readiness.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = NavyCard,
        modifier = modifier.border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ExamCategoryCard(
    exam: ExamCategory,
    languageMode: LanguageMode,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = NavyCard,
        modifier = modifier
            .border(1.dp, exam.accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .testTag("exam_cat_${exam.id.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InitialsBadge(text = exam.shortBadge, color = exam.accentColor)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exam.titleEn,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (languageMode != LanguageMode.ENGLISH) {
                    Text(
                        text = exam.titleUr,
                        style = urduBodyStyle(LocalFontScale.current, 12.5f),
                        color = exam.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

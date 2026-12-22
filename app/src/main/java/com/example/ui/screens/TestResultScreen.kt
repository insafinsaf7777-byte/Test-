package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.McqEntity
import com.example.data.local.TestResultEntity
import com.example.data.model.ExamCatalog
import com.example.data.model.ExamMode
import com.example.data.model.SavedAnswerEntry
import com.example.data.model.TestConfig
import com.example.ui.components.AcademyTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadgeCard
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonWrong
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldCorrect
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.urduBodyStyle

private val LETTERS = listOf("A", "B", "C", "D")

@Composable
fun TestResultScreen(
    result: TestResultEntity,
    reviewMcqs: List<McqEntity>,
    answers: List<SavedAnswerEntry>,
    onBack: () -> Unit,
    onPracticeWeak: (TestConfig) -> Unit
) {
    BackHandler(onBack = onBack)
    val answerMap = answers.associateBy { it.mcqId }
    val statusColor = if (result.passed) EmeraldCorrect else CrimsonWrong

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        AcademyTopBar(
            title = "Test Result & Answer Key",
            subtitleUr = "نتیجہ اور مکمل وضاحت",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pass/Fail Score Hero
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (result.passed) EmeraldContainer.copy(alpha = 0.55f) else CrimsonContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, statusColor, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (result.passed) Icons.Filled.EmojiEvents else Icons.Filled.Cancel,
                                contentDescription = if (result.passed) "Passed" else "Failed",
                                tint = statusColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (result.passed) "PASSED • کامیاب" else "NEEDS PRACTICE • مزید مشق کریں",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor
                        )
                        Text(
                            text = "${result.percentage}%",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Marks: ${result.obtainedMarks} / ${result.totalQuestions} • Time: ${result.durationSeconds / 60}m ${result.durationSeconds % 60}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Breakdown row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBadgeCard("${result.correctCount}", "Correct", EmeraldCorrect, Modifier.weight(1f))
                    StatBadgeCard("${result.wrongCount}", "Wrong", CrimsonWrong, Modifier.weight(1f))
                    StatBadgeCard("${result.skippedCount}", "Skipped", AmberOrange, Modifier.weight(1f))
                }
            }

            // Weak subjects recommendation
            if (result.weakSubjectsCsv.isNotBlank()) {
                val weakTitles = result.weakSubjectsCsv.split(",").mapNotNull { id ->
                    ExamCatalog.getSubjectById(id)?.titleEn ?: id.takeIf { it.isNotBlank() }
                }
                if (weakTitles.isNotEmpty()) {
                    item {
                        Surface(
                            color = NavyCard,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, AmberOrange.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Weak Subjects to Improve", style = MaterialTheme.typography.titleSmall, color = AmberOrange, fontWeight = FontWeight.Bold)
                                Text(weakTitles.joinToString(" • "), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Button(
                                    onClick = {
                                        onPracticeWeak(
                                            TestConfig(
                                                mode = ExamMode.WEAK_TOPICS,
                                                title = "Weak Topics Practice",
                                                questionCount = 20
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberOrange, contentColor = NavyDeepest),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("result_practice_weak_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Practice Weak Topics Now", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

            // Complete Answer Key
            item {
                SectionHeader(titleEn = "Complete Answer Key & Explanations", titleUr = "مکمل جوابی کلید اور اردو وضاحت")
            }
            itemsIndexed(reviewMcqs) { idx, mcq ->
                val ans = answerMap[mcq.id]
                val sel = ans?.selectedIndex
                val isCorrect = sel == mcq.correctIndex
                val accent = when {
                    sel == null -> AmberOrange
                    isCorrect -> EmeraldCorrect
                    else -> CrimsonWrong
                }
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Q${idx + 1}. ${mcq.questionEn}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (mcq.questionUr.isNotBlank()) {
                            Text(
                                text = mcq.questionUr,
                                style = urduBodyStyle(LocalFontScale.current, 14.5f, FontWeight.SemiBold),
                                color = Color(0xFFFFE5B8),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = if (sel == null) "Skipped" else "Your Answer: ${LETTERS[sel]}. ${mcq.optionEn(sel)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Correct Answer: ${LETTERS[mcq.correctIndex]}. ${mcq.optionEn(mcq.correctIndex)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldCorrect,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = mcq.explanationEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (mcq.explanationUr.isNotBlank()) {
                            Text(
                                text = "اردو وضاحت: ${mcq.explanationUr}",
                                style = urduBodyStyle(LocalFontScale.current, 13.5f),
                                color = TextPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Done", color = ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

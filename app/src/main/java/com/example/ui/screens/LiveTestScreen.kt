package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.McqEntity
import com.example.data.model.LanguageMode
import com.example.ui.AcademyUiState
import com.example.ui.components.AcademyTopBar
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonWrong
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldCorrect
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.urduBodyStyle
import com.example.ui.theme.urduQuestionStyle

private val OPTION_LETTERS = listOf("A", "B", "C", "D")

@Composable
fun LiveTestScreen(
    state: AcademyUiState,
    onExit: () -> Unit,
    onSelectAnswer: (McqEntity, Int) -> Unit,
    onToggleMark: (String) -> Unit,
    onToggleExplanation: (String) -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onGoTo: (Int) -> Unit,
    onRestart: () -> Unit,
    onSubmit: () -> Unit,
    onCycleFontSize: () -> Unit
) {
    val session = state.activeTest ?: return
    val mcq = session.questions.getOrNull(session.currentIndex) ?: return
    val fontScale = LocalFontScale.current
    val lang = state.prefs.languageMode

    var showPalette by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    BackHandler { showExitConfirm = true }

    val selectedIndex = session.answers[mcq.id]
    val instant = session.config.mode.instantFeedback
    val showFeedback = instant && selectedIndex != null
    val isMarked = mcq.id in session.markedIds
    val isBookmarked = mcq.id in state.bookmarkIds
    val explanationVisible = showFeedback || session.showExplanationForId == mcq.id

    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        AcademyTopBar(
            title = session.config.title,
            subtitleUr = "${session.currentIndex + 1} / ${session.questions.size} • ${session.config.mode.titleEn}",
            onBack = { showExitConfirm = true },
            actions = {
                IconButton(onClick = onCycleFontSize, modifier = Modifier.testTag("test_font_size_btn")) {
                    Icon(Icons.Filled.FormatSize, contentDescription = "Change font size", tint = AmberOrange)
                }
                IconButton(onClick = { showPalette = true }, modifier = Modifier.testTag("test_palette_btn")) {
                    Icon(Icons.Filled.GridView, contentDescription = "Question palette", tint = ElectricBlue)
                }
                IconButton(onClick = onRestart, modifier = Modifier.testTag("test_restart_btn")) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Restart test", tint = TextSecondary)
                }
            }
        )

        // Progress + Timer strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = ElectricBlue,
                trackColor = NavyOutline,
                modifier = Modifier
                    .weight(1f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            if (session.config.mode.hasTimer) {
                val mins = session.remainingSeconds / 60
                val secs = session.remainingSeconds % 60
                val urgent = session.remainingSeconds < 60
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = "Remaining time",
                        tint = if (urgent) CrimsonWrong else AmberOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (urgent) CrimsonWrong else AmberOrange,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Text(
                    text = "${session.answers.size}/${session.questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldCorrect
                )
            }
        }

        // Scrollable question + options + explanation
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Meta Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = ElectricBlue.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = mcq.topic,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(color = AmberOrange.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = mcq.difficulty,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleMark(mcq.id) }, modifier = Modifier.testTag("test_mark_review_btn")) {
                            Icon(
                                imageVector = if (isMarked) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                                contentDescription = "Mark for review",
                                tint = if (isMarked) AmberOrange else TextSecondary
                            )
                        }
                        IconButton(onClick = { onToggleBookmark(mcq.id, isBookmarked) }, modifier = Modifier.testTag("test_bookmark_btn")) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark question",
                                tint = if (isBookmarked) EmeraldCorrect else TextSecondary
                            )
                        }
                    }
                }
            }

            // Question Card (Very Large, Bold, Clear English & Urdu)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NavyCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NavyOutline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (lang != LanguageMode.URDU || mcq.questionUr.isBlank()) {
                            Text(
                                text = "Q${session.currentIndex + 1}. ${mcq.questionEn}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }
                        if (lang != LanguageMode.ENGLISH && mcq.questionUr.isNotBlank()) {
                            Text(
                                text = "اردو سوال: ${mcq.questionUr}",
                                style = urduQuestionStyle(fontScale, 19f),
                                color = Color(0xFFFFE5B8),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = "${mcq.sourceLabel} • Info: ${mcq.infoDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            // Options A, B, C, D
            items(4) { idx ->
                val isSelected = selectedIndex == idx
                val isCorrectOption = idx == mcq.correctIndex

                val bgColor = when {
                    showFeedback && isCorrectOption -> EmeraldContainer
                    showFeedback && isSelected && !isCorrectOption -> CrimsonContainer
                    !showFeedback && isSelected -> ElectricBlue.copy(alpha = 0.22f)
                    else -> NavyCard
                }
                val borderColor = when {
                    showFeedback && isCorrectOption -> EmeraldCorrect
                    showFeedback && isSelected && !isCorrectOption -> CrimsonWrong
                    !showFeedback && isSelected -> ElectricBlue
                    else -> NavyOutline
                }
                val badgeBg = when {
                    showFeedback && isCorrectOption -> EmeraldCorrect
                    showFeedback && isSelected && !isCorrectOption -> CrimsonWrong
                    !showFeedback && isSelected -> ElectricBlue
                    else -> NavyCardElevated
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(if (isSelected || (showFeedback && isCorrectOption)) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
                        .clickable { onSelectAnswer(mcq, idx) }
                        .testTag("option_${OPTION_LETTERS[idx].lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = OPTION_LETTERS[idx],
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected || (showFeedback && isCorrectOption)) NavyDeepest else TextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (lang != LanguageMode.URDU || mcq.optionUr(idx).isBlank()) {
                                Text(
                                    text = mcq.optionEn(idx),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            if (lang != LanguageMode.ENGLISH && mcq.optionUr(idx).isNotBlank()) {
                                Text(
                                    text = mcq.optionUr(idx),
                                    style = urduBodyStyle(fontScale, 15.5f, FontWeight.SemiBold),
                                    color = if (showFeedback && isCorrectOption) EmeraldCorrect else TextSecondary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (showFeedback && isCorrectOption) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Correct answer", tint = EmeraldCorrect)
                        } else if (showFeedback && isSelected && !isCorrectOption) {
                            Icon(Icons.Filled.Cancel, contentDescription = "Wrong answer", tint = CrimsonWrong)
                        }
                    }
                }
            }

            // Instant Feedback & Explanation Panel
            item {
                AnimatedVisibility(visible = explanationVisible) {
                    val isRight = selectedIndex == mcq.correctIndex
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selectedIndex == null) NavyCardElevated else if (isRight) EmeraldContainer.copy(alpha = 0.75f) else CrimsonContainer.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.5.dp,
                                if (selectedIndex == null) ElectricBlue else if (isRight) EmeraldCorrect else CrimsonWrong,
                                RoundedCornerShape(18.dp)
                            )
                            .testTag("instant_feedback_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (selectedIndex != null) {
                                if (!isRight) {
                                    Text(
                                        text = "❌ Your Answer: ${OPTION_LETTERS[selectedIndex]}. ${mcq.optionEn(selectedIndex)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrimsonWrong,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "✅ Correct Answer: ${OPTION_LETTERS[mcq.correctIndex]}. ${mcq.optionEn(mcq.correctIndex)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldCorrect,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (!isRight && mcq.optionNoteEn(selectedIndex).isNotBlank()) {
                                    Text(
                                        text = "Why your option was wrong: ${mcq.optionNoteEn(selectedIndex)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                            if (lang != LanguageMode.ENGLISH && mcq.explanationUr.isNotBlank()) {
                                Text(
                                    text = "اردو وضاحت: ${mcq.explanationUr}",
                                    style = urduBodyStyle(fontScale, 15.5f, FontWeight.SemiBold),
                                    color = Color(0xFFFFE5B8),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (selectedIndex != null && selectedIndex != mcq.correctIndex && mcq.optionNoteUr(selectedIndex).isNotBlank()) {
                                    Text(
                                        text = "آپ کا جواب کیوں غلط تھا: ${mcq.optionNoteUr(selectedIndex)}",
                                        style = urduBodyStyle(fontScale, 14f),
                                        color = TextPrimary,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            if (lang != LanguageMode.URDU) {
                                Text(
                                    text = "Explanation: ${mcq.explanationEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Optional Explanation Button (for Practice or Real mode peek disabled in Real Test until submit)
            if (instant && !explanationVisible) {
                item {
                    OutlinedButton(
                        onClick = { onToggleExplanation(mcq.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("show_explanation_btn")
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = AmberOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Show Explanation", color = AmberOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bottom Controls Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("prev_question_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous")
                }

                OutlinedButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("skip_question_btn")
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Skip", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Skip")
                }

                val isLast = session.currentIndex == session.questions.lastIndex
                Button(
                    onClick = {
                        if (isLast) showSubmitConfirm = true else onNext()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isLast) EmeraldCorrect else ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag(if (isLast) "submit_test_btn" else "next_question_btn")
                ) {
                    Text(
                        text = if (isLast) "SUBMIT TEST" else "NEXT QUESTION",
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyDeepest
                    )
                    if (!isLast) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = NavyDeepest)
                    }
                }
            }
        }
    }

    if (showPalette) {
        AlertDialog(
            onDismissRequest = { showPalette = false },
            containerColor = NavyCard,
            title = { Text("Question Palette", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    itemsIndexed(session.questions) { idx, q ->
                        val answered = session.answers.containsKey(q.id)
                        val marked = q.id in session.markedIds
                        val current = idx == session.currentIndex
                        val bg = when {
                            marked -> AmberOrange
                            answered -> EmeraldCorrect
                            else -> NavyCardElevated
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(if (current) 2.5.dp else 1.dp, if (current) ElectricBlue else NavyOutline, RoundedCornerShape(10.dp))
                                .clickable {
                                    onGoTo(idx)
                                    showPalette = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontWeight = FontWeight.Bold,
                                color = if (answered || marked) NavyDeepest else TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPalette = false
                    showSubmitConfirm = true
                }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldCorrect)) {
                    Text("Submit Test", color = NavyDeepest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPalette = false }) { Text("Close", color = TextSecondary) }
            }
        )
    }

    if (showSubmitConfirm) {
        val answeredCount = session.answers.size
        val unanswered = session.questions.size - answeredCount
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            containerColor = NavyCard,
            title = { Text("Submit Examination?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Answered: $answeredCount • Unanswered: $unanswered • Marked: ${session.markedIds.size}.\nSubmit now to see complete answer key & Urdu explanations?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCorrect)
                ) {
                    Text("Submit Now", color = NavyDeepest, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) { Text("Continue Test", color = TextSecondary) }
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = NavyCard,
            title = { Text("Exit Current Test?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Your answered items in Practice mode are already saved to your performance stats. Exit this test session?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonWrong)
                ) {
                    Text("Exit", color = NavyDeepest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Stay", color = ElectricBlue) }
            }
        )
    }
}

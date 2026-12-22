package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mcqs")
data class McqEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val topic: String,
    val examTags: String,       // Comma-separated exam category IDs
    val difficulty: String,     // Easy, Medium, Hard
    val questionEn: String,
    val questionUr: String,
    val optionAEn: String,
    val optionAUr: String,
    val optionBEn: String,
    val optionBUr: String,
    val optionCEn: String,
    val optionCUr: String,
    val optionDEn: String,
    val optionDUr: String,
    val correctIndex: Int,      // 0=A, 1=B, 2=C, 3=D
    val explanationEn: String,
    val explanationUr: String,
    val optionNotesEn: String = "",  // Pipe-separated 4 notes explaining each option
    val optionNotesUr: String = "",
    val sourceLabel: String = "Academy Verified Practice",
    val infoDate: String = "2026-12"
) {
    fun optionEn(index: Int): String = when (index) {
        0 -> optionAEn
        1 -> optionBEn
        2 -> optionCEn
        else -> optionDEn
    }

    fun optionUr(index: Int): String = when (index) {
        0 -> optionAUr
        1 -> optionBUr
        2 -> optionCUr
        else -> optionDUr
    }

    fun optionNoteEn(index: Int): String {
        val parts = optionNotesEn.split("|")
        return parts.getOrNull(index)?.trim().orEmpty()
    }

    fun optionNoteUr(index: Int): String {
        val parts = optionNotesUr.split("|")
        return parts.getOrNull(index)?.trim().orEmpty()
    }

    fun matchesExam(examId: String): Boolean =
        examTags.split(",").any { it.trim().equals(examId, ignoreCase = true) }
}

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val libraryType: String,    // DAE_ELECTRICAL, GRID_STATION, CABLE_GUIDE, MATH, ENGLISH, URDU, PHYSICS, CHEMISTRY, GK, COMPUTER
    val year: Int,              // 1, 2, 3 for DAE; 0 otherwise
    val subject: String,
    val subjectUr: String,
    val chapterNumber: Int,
    val titleEn: String,
    val titleUr: String,
    val summaryEn: String,
    val contentEn: String,
    val contentUr: String,
    val definitions: String,    // Pipe-separated "Term: Meaning"
    val formulas: String,       // Pipe-separated formulas
    val solvedNumericalEn: String,
    val solvedNumericalUr: String,
    val shortQuestions: String,
    val longQuestions: String,
    val linkedSubjectId: String,
    val isDownloaded: Boolean = true,
    val isCompleted: Boolean = false
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val mcqId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mcq_attempts")
data class McqAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mcqId: String,
    val subjectId: String,
    val categoryId: String,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val title: String,
    val categoryId: String,
    val totalQuestions: Int,
    val obtainedMarks: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val percentage: Int,
    val passed: Boolean,
    val durationSeconds: Int,
    val weakSubjectsCsv: String,
    val answersJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

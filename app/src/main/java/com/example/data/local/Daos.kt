package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface McqDao {
    @Query("SELECT * FROM mcqs ORDER BY id ASC")
    fun observeAllMcqs(): Flow<List<McqEntity>>

    @Query("SELECT COUNT(*) FROM mcqs")
    fun observeMcqCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mcqs")
    suspend fun getMcqCount(): Int

    @Query("SELECT * FROM mcqs")
    suspend fun getAllMcqsOnce(): List<McqEntity>

    @Query("SELECT * FROM mcqs WHERE subjectId = :subjectId")
    suspend fun getMcqsBySubject(subjectId: String): List<McqEntity>

    @Query("SELECT * FROM mcqs WHERE id IN (:ids)")
    suspend fun getMcqsByIds(ids: List<String>): List<McqEntity>

    @Query(
        "SELECT * FROM mcqs WHERE questionEn LIKE '%' || :query || '%' OR " +
            "questionUr LIKE '%' || :query || '%' OR topic LIKE '%' || :query || '%' OR " +
            "examTags LIKE '%' || :query || '%'"
    )
    fun searchMcqs(query: String): Flow<List<McqEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mcqs: List<McqEntity>)
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY libraryType ASC, year ASC, subject ASC, chapterNumber ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun getLessonCount(): Int

    @Query("UPDATE lessons SET isCompleted = :completed WHERE id = :lessonId")
    suspend fun setLessonCompleted(lessonId: String, completed: Boolean)

    @Query("UPDATE lessons SET isDownloaded = :downloaded WHERE id = :lessonId")
    suspend fun setLessonDownloaded(lessonId: String, downloaded: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReplace(lessons: List<LessonEntity>)
}

@Dao
interface BookmarkDao {
    @Query("SELECT mcqId FROM bookmarks ORDER BY savedAt DESC")
    fun observeBookmarkIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE mcqId = :mcqId")
    suspend fun removeBookmark(mcqId: String)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM mcq_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<McqAttemptEntity>>

    @Query("SELECT DISTINCT mcqId FROM mcq_attempts WHERE isCorrect = 0 ORDER BY timestamp DESC")
    fun observeWrongMcqIds(): Flow<List<String>>

    @Query("SELECT DISTINCT mcqId FROM mcq_attempts WHERE isCorrect = 0")
    suspend fun getWrongMcqIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: McqAttemptEntity)

    @Query("SELECT * FROM test_results ORDER BY timestamp DESC")
    fun observeTestResults(): Flow<List<TestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestResult(result: TestResultEntity): Long

    @Query("DELETE FROM mcq_attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM test_results")
    suspend fun clearResults()
}

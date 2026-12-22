package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.FontScaleLevel
import com.example.data.model.LanguageMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

private val Context.academyDataStore by preferencesDataStore(name = "academy_preferences")

data class UserPrefsState(
    val languageMode: LanguageMode = LanguageMode.BILINGUAL,
    val fontScaleLevel: FontScaleLevel = FontScaleLevel.LARGE,
    val streakDays: Int = 0,
    val lastStudyEpochDay: Long = -1L
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_mode")
        val FONT_SCALE = stringPreferencesKey("font_scale_level")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_STUDY_DAY = longPreferencesKey("last_study_epoch_day")
    }

    val prefsFlow: Flow<UserPrefsState> = context.academyDataStore.data.map { prefs ->
        val lang = prefs[Keys.LANGUAGE]?.let { code ->
            LanguageMode.entries.find { it.name == code }
        } ?: LanguageMode.BILINGUAL
        val font = prefs[Keys.FONT_SCALE]?.let { name ->
            FontScaleLevel.entries.find { it.name == name }
        } ?: FontScaleLevel.NORMAL
        UserPrefsState(
            languageMode = lang,
            fontScaleLevel = font,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            lastStudyEpochDay = prefs[Keys.LAST_STUDY_DAY] ?: -1L
        )
    }

    suspend fun setLanguageMode(mode: LanguageMode) {
        context.academyDataStore.edit { it[Keys.LANGUAGE] = mode.name }
    }

    suspend fun setFontScaleLevel(level: FontScaleLevel) {
        context.academyDataStore.edit { it[Keys.FONT_SCALE] = level.name }
    }

    suspend fun recordStudyActivity() {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        context.academyDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_STUDY_DAY] ?: -1L
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            when {
                last == today -> { /* already counted today */ }
                last == today - 1 -> {
                    prefs[Keys.STREAK_DAYS] = currentStreak + 1
                    prefs[Keys.LAST_STUDY_DAY] = today
                }
                else -> {
                    prefs[Keys.STREAK_DAYS] = 1
                    prefs[Keys.LAST_STUDY_DAY] = today
                }
            }
        }
    }
}

package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyXDataStore: DataStore<Preferences> by preferencesDataStore(name = "studyx_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val SCHOOL_NAME = stringPreferencesKey("school_name")
        val GRADE_LEVEL = stringPreferencesKey("grade_level")
        val DAILY_GOAL_TASKS = intPreferencesKey("daily_goal_tasks")
        val DAILY_STUDY_MINUTES = intPreferencesKey("daily_study_minutes")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val COMPACT_CARDS = booleanPreferencesKey("compact_cards")
        val DEMO_SEEDED = booleanPreferencesKey("demo_seeded")
    }

    val settings: Flow<UserProfileSettings> = context.studyXDataStore.data.map { prefs ->
        UserProfileSettings(
            studentName = prefs[Keys.STUDENT_NAME] ?: "Alex Rivera",
            schoolName = prefs[Keys.SCHOOL_NAME] ?: "Westbridge High School",
            gradeLevel = prefs[Keys.GRADE_LEVEL] ?: "Grade 11 • Science",
            dailyGoalTasks = prefs[Keys.DAILY_GOAL_TASKS] ?: 5,
            dailyStudyMinutes = prefs[Keys.DAILY_STUDY_MINUTES] ?: 180,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
                ?: AppThemeMode.LIGHT,
            accent = BlueAccent.entries.firstOrNull { it.name == prefs[Keys.ACCENT] }
                ?: BlueAccent.ROYAL,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            compactCards = prefs[Keys.COMPACT_CARDS] ?: false
        )
    }

    val isDemoSeeded: Flow<Boolean> = context.studyXDataStore.data.map { prefs ->
        prefs[Keys.DEMO_SEEDED] ?: false
    }

    suspend fun markDemoSeeded() {
        context.studyXDataStore.edit { it[Keys.DEMO_SEEDED] = true }
    }

    suspend fun updateProfile(name: String, school: String, grade: String, dailyGoalTasks: Int, dailyStudyMinutes: Int) {
        context.studyXDataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name.trim()
            prefs[Keys.SCHOOL_NAME] = school.trim()
            prefs[Keys.GRADE_LEVEL] = grade.trim()
            prefs[Keys.DAILY_GOAL_TASKS] = dailyGoalTasks.coerceIn(1, 15)
            prefs[Keys.DAILY_STUDY_MINUTES] = dailyStudyMinutes.coerceIn(30, 480)
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.studyXDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateAccent(accent: BlueAccent) {
        context.studyXDataStore.edit { it[Keys.ACCENT] = accent.name }
    }

    suspend fun updateNotifications(enabled: Boolean) {
        context.studyXDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun updateSound(enabled: Boolean) {
        context.studyXDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun updateCompactCards(compact: Boolean) {
        context.studyXDataStore.edit { it[Keys.COMPACT_CARDS] = compact }
    }
}

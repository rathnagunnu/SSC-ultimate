package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ssc_cgl_prefs")

data class UserPreferences(
    val studentName: String = "Aspirant",
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val fontScale: Float = 1.0f,
    val dailyTargetHours: Float = 4.0f,
    val studyStreakDays: Int = 5,
    val todayStudiedMinutes: Int = 85,
    val totalLearningMinutes: Int = 1420,
    val targetExamCycle: String = "SSC CGL 2026 Tier I & II",
    val daysToExam: Int = 112,
    val onboardingCompleted: Boolean = false,
    val dailyReminderEnabled: Boolean = true,
    val revisionReminderEnabled: Boolean = true,
    val factCardAlertEnabled: Boolean = true,
    val vocabAlertEnabled: Boolean = true,
    val quietHoursLabel: String = "10:30 PM – 06:00 AM",
    val reminderTimeLabel: String = "07:30 AM"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DAILY_TARGET_HOURS = floatPreferencesKey("daily_target_hours")
        val STUDY_STREAK = intPreferencesKey("study_streak")
        val TODAY_MINUTES = intPreferencesKey("today_minutes")
        val TOTAL_MINUTES = intPreferencesKey("total_minutes")
        val TARGET_EXAM = stringPreferencesKey("target_exam")
        val DAYS_TO_EXAM = intPreferencesKey("days_to_exam")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val REMINDER_DAILY = booleanPreferencesKey("reminder_daily")
        val REMINDER_REVISION = booleanPreferencesKey("reminder_revision")
        val REMINDER_FACT = booleanPreferencesKey("reminder_fact")
        val REMINDER_VOCAB = booleanPreferencesKey("reminder_vocab")
        val QUIET_HOURS = stringPreferencesKey("quiet_hours")
        val REMINDER_TIME = stringPreferencesKey("reminder_time")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            studentName = prefs[Keys.STUDENT_NAME] ?: "Aspirant",
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: "dark"),
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            dailyTargetHours = prefs[Keys.DAILY_TARGET_HOURS] ?: 4.0f,
            studyStreakDays = prefs[Keys.STUDY_STREAK] ?: 5,
            todayStudiedMinutes = prefs[Keys.TODAY_MINUTES] ?: 85,
            totalLearningMinutes = prefs[Keys.TOTAL_MINUTES] ?: 1420,
            targetExamCycle = prefs[Keys.TARGET_EXAM] ?: "SSC CGL 2026 Tier I & II",
            daysToExam = prefs[Keys.DAYS_TO_EXAM] ?: 112,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            dailyReminderEnabled = prefs[Keys.REMINDER_DAILY] ?: true,
            revisionReminderEnabled = prefs[Keys.REMINDER_REVISION] ?: true,
            factCardAlertEnabled = prefs[Keys.REMINDER_FACT] ?: true,
            vocabAlertEnabled = prefs[Keys.REMINDER_VOCAB] ?: true,
            quietHoursLabel = prefs[Keys.QUIET_HOURS] ?: "10:30 PM – 06:00 AM",
            reminderTimeLabel = prefs[Keys.REMINDER_TIME] ?: "07:30 AM"
        )
    }

    suspend fun completeOnboarding(name: String, language: AppLanguage, dailyHours: Float, themeMode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name.trim().ifEmpty { "Aspirant" }
            prefs[Keys.LANGUAGE] = language.code
            prefs[Keys.DAILY_TARGET_HOURS] = dailyHours.coerceIn(1f, 12f)
            prefs[Keys.THEME_MODE] = themeMode.key
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.key }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.30f) }
    }

    suspend fun setDailyTargetHours(hours: Float) {
        context.dataStore.edit { it[Keys.DAILY_TARGET_HOURS] = hours.coerceIn(1f, 12f) }
    }

    suspend fun logStudyMinutes(minutes: Int) {
        context.dataStore.edit { prefs ->
            val currentToday = prefs[Keys.TODAY_MINUTES] ?: 85
            val currentTotal = prefs[Keys.TOTAL_MINUTES] ?: 1420
            prefs[Keys.TODAY_MINUTES] = currentToday + minutes
            prefs[Keys.TOTAL_MINUTES] = currentTotal + minutes
        }
    }

    suspend fun updateNotificationPrefs(
        daily: Boolean,
        revision: Boolean,
        fact: Boolean,
        vocab: Boolean,
        reminderTime: String,
        quietHours: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_DAILY] = daily
            prefs[Keys.REMINDER_REVISION] = revision
            prefs[Keys.REMINDER_FACT] = fact
            prefs[Keys.REMINDER_VOCAB] = vocab
            prefs[Keys.REMINDER_TIME] = reminderTime
            prefs[Keys.QUIET_HOURS] = quietHours
        }
    }
}

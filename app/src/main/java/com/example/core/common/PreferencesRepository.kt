package com.example.core.common

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "edulingo_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val NATIVE_LANG = stringPreferencesKey("native_lang")
        val LEARNING_LANG = stringPreferencesKey("learning_lang")
        val ENROLLED_COURSES = stringSetPreferencesKey("enrolled_courses")
        val PROFICIENCY = stringPreferencesKey("proficiency")
        val DAILY_GOAL_XP = intPreferencesKey("daily_goal_xp")
        val STREAK_GOAL_DAYS = intPreferencesKey("streak_goal_days")
        val LEARNING_REASON = stringPreferencesKey("learning_reason")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val MOTIVATIONAL = booleanPreferencesKey("motivational_messages")
        val LISTENING = booleanPreferencesKey("listening_exercises")
        val REMINDERS = booleanPreferencesKey("daily_reminders")
        val LEADERBOARD_OPT_IN = booleanPreferencesKey("leaderboard_opt_in")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val DAILY_XP = intPreferencesKey("daily_xp")
        val GEMS = intPreferencesKey("gems")
        val HEARTS = intPreferencesKey("hearts")
        val STREAK_FREEZES = intPreferencesKey("streak_freezes")
        val DOUBLE_OR_NOTHING = booleanPreferencesKey("double_or_nothing")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val LAST_PRACTICE_DATE = stringPreferencesKey("last_practice_date")
        val WEEKLY_XP_CSV = stringPreferencesKey("weekly_xp_csv")
        val COMPLETED_LESSONS = intPreferencesKey("completed_lessons")
        val PERFECT_LESSONS = intPreferencesKey("perfect_lessons")
        val TRANSLATIONS_PRACTICED = intPreferencesKey("translations_practiced")
        val LISTENING_COMPLETED = intPreferencesKey("listening_completed")
        val WORDS_MASTERED = intPreferencesKey("words_mastered")
        val MINUTES_SPENT = intPreferencesKey("minutes_spent")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val nativeLang = AppLanguage.fromCode(prefs[Keys.NATIVE_LANG] ?: "en")
        val learningLang = AppLanguage.fromCode(prefs[Keys.LEARNING_LANG] ?: "ar")
        val todayKey = todayDateKey()
        val savedDate = prefs[Keys.LAST_PRACTICE_DATE] ?: ""
        val dailyXp = if (savedDate == todayKey) (prefs[Keys.DAILY_XP] ?: 0) else 0
        val weeklyCsv = prefs[Keys.WEEKLY_XP_CSV] ?: "0,0,0,0,0,0,0"
        val weeklyList = weeklyCsv.split(",").mapNotNull { it.toIntOrNull() }.let { list ->
            if (list.size == 7) list else listOf(0, 0, 0, 0, 0, 0, 0)
        }
        UserPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            nativeLanguage = nativeLang,
            learningLanguage = if (learningLang == nativeLang) {
                AppLanguage.entries.first { it != nativeLang }
            } else learningLang,
            enrolledCourseIds = prefs[Keys.ENROLLED_COURSES] ?: setOf("${nativeLang.code}_${learningLang.code}"),
            proficiencyLevel = ProficiencyLevel.entries.firstOrNull {
                it.name == prefs[Keys.PROFICIENCY]
            } ?: ProficiencyLevel.BEGINNER,
            dailyGoalXp = prefs[Keys.DAILY_GOAL_XP] ?: 20,
            streakGoalDays = prefs[Keys.STREAK_GOAL_DAYS] ?: 14,
            learningReason = prefs[Keys.LEARNING_REASON] ?: "Culture",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            soundEffects = prefs[Keys.SOUND_EFFECTS] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
            motivationalMessages = prefs[Keys.MOTIVATIONAL] ?: true,
            listeningExercises = prefs[Keys.LISTENING] ?: true,
            dailyReminders = prefs[Keys.REMINDERS] ?: true,
            leaderboardOptIn = prefs[Keys.LEADERBOARD_OPT_IN] ?: true,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Learner",
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            dailyXp = dailyXp,
            gems = prefs[Keys.GEMS] ?: 150,
            hearts = prefs[Keys.HEARTS] ?: 5,
            streakFreezes = prefs[Keys.STREAK_FREEZES] ?: 2,
            doubleOrNothingActive = prefs[Keys.DOUBLE_OR_NOTHING] ?: false,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            longestStreak = prefs[Keys.LONGEST_STREAK] ?: 0,
            lastPracticeDateKey = savedDate,
            weeklyXpByDay = weeklyList,
            completedLessonsCount = prefs[Keys.COMPLETED_LESSONS] ?: 0,
            perfectLessonsCount = prefs[Keys.PERFECT_LESSONS] ?: 0,
            translationsPracticed = prefs[Keys.TRANSLATIONS_PRACTICED] ?: 0,
            listeningCompleted = prefs[Keys.LISTENING_COMPLETED] ?: 0,
            wordsMasteredCount = prefs[Keys.WORDS_MASTERED] ?: 0,
            totalMinutesSpent = prefs[Keys.MINUTES_SPENT] ?: 0
        )
    }

    suspend fun completeOnboarding(
        nativeLang: AppLanguage,
        learningLang: AppLanguage,
        proficiency: ProficiencyLevel,
        reason: String,
        dailyGoalXp: Int,
        streakGoalDays: Int,
        remindersEnabled: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.NATIVE_LANG] = nativeLang.code
            prefs[Keys.LEARNING_LANG] = learningLang.code
            val existing = prefs[Keys.ENROLLED_COURSES] ?: emptySet()
            prefs[Keys.ENROLLED_COURSES] = existing + "${nativeLang.code}_${learningLang.code}"
            prefs[Keys.PROFICIENCY] = proficiency.name
            prefs[Keys.LEARNING_REASON] = reason
            prefs[Keys.DAILY_GOAL_XP] = dailyGoalXp
            prefs[Keys.STREAK_GOAL_DAYS] = streakGoalDays
            prefs[Keys.REMINDERS] = remindersEnabled
        }
    }

    suspend fun skipOnboarding() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun switchCourse(source: AppLanguage, target: AppLanguage) {
        if (source == target) return
        context.dataStore.edit { prefs ->
            prefs[Keys.NATIVE_LANG] = source.code
            prefs[Keys.LEARNING_LANG] = target.code
            val existing = prefs[Keys.ENROLLED_COURSES] ?: emptySet()
            prefs[Keys.ENROLLED_COURSES] = existing + "${source.code}_${target.code}"
        }
    }

    suspend fun recordLessonReward(
        xpEarned: Int,
        gemsEarned: Int,
        isPerfect: Boolean,
        translationsCount: Int,
        listeningCount: Int,
        minutesSpent: Int
    ) {
        val todayKey = todayDateKey()
        val yesterdayKey = yesterdayDateKey()
        val dayIndex = todayWeekIndex()
        context.dataStore.edit { prefs ->
            val currentTotal = prefs[Keys.TOTAL_XP] ?: 0
            val lastDate = prefs[Keys.LAST_PRACTICE_DATE] ?: ""
            val currentDaily = if (lastDate == todayKey) (prefs[Keys.DAILY_XP] ?: 0) else 0
            val oldStreak = prefs[Keys.CURRENT_STREAK] ?: 0
            val newStreak = when (lastDate) {
                todayKey -> maxOf(1, oldStreak)
                yesterdayKey -> oldStreak + 1
                else -> 1
            }
            val longest = maxOf(prefs[Keys.LONGEST_STREAK] ?: 0, newStreak)

            val weekly = (prefs[Keys.WEEKLY_XP_CSV] ?: "0,0,0,0,0,0,0")
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .toMutableList()
                .apply {
                    while (size < 7) add(0)
                    this[dayIndex] = this[dayIndex] + xpEarned
                }

            prefs[Keys.TOTAL_XP] = currentTotal + xpEarned
            prefs[Keys.DAILY_XP] = currentDaily + xpEarned
            prefs[Keys.GEMS] = (prefs[Keys.GEMS] ?: 150) + gemsEarned
            prefs[Keys.CURRENT_STREAK] = newStreak
            prefs[Keys.LONGEST_STREAK] = longest
            prefs[Keys.LAST_PRACTICE_DATE] = todayKey
            prefs[Keys.WEEKLY_XP_CSV] = weekly.take(7).joinToString(",")
            prefs[Keys.COMPLETED_LESSONS] = (prefs[Keys.COMPLETED_LESSONS] ?: 0) + 1
            if (isPerfect) {
                prefs[Keys.PERFECT_LESSONS] = (prefs[Keys.PERFECT_LESSONS] ?: 0) + 1
            }
            prefs[Keys.TRANSLATIONS_PRACTICED] = (prefs[Keys.TRANSLATIONS_PRACTICED] ?: 0) + translationsCount
            prefs[Keys.LISTENING_COMPLETED] = (prefs[Keys.LISTENING_COMPLETED] ?: 0) + listeningCount
            prefs[Keys.MINUTES_SPENT] = (prefs[Keys.MINUTES_SPENT] ?: 0) + minutesSpent.coerceAtLeast(1)
        }
    }

    suspend fun spendGemsForStreakFreeze(): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val gems = prefs[Keys.GEMS] ?: 150
            val freezes = prefs[Keys.STREAK_FREEZES] ?: 0
            if (gems >= 40 && freezes < 2) {
                prefs[Keys.GEMS] = gems - 40
                prefs[Keys.STREAK_FREEZES] = freezes + 1
                success = true
            }
        }
        return success
    }

    suspend fun activateDoubleOrNothing(): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val gems = prefs[Keys.GEMS] ?: 150
            val active = prefs[Keys.DOUBLE_OR_NOTHING] ?: false
            if (!active && gems >= 50) {
                prefs[Keys.GEMS] = gems - 50
                prefs[Keys.DOUBLE_OR_NOTHING] = true
                success = true
            }
        }
        return success
    }

    suspend fun refillHearts(): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val gems = prefs[Keys.GEMS] ?: 150
            val hearts = prefs[Keys.HEARTS] ?: 5
            if (hearts < 5 && gems >= 30) {
                prefs[Keys.GEMS] = gems - 30
                prefs[Keys.HEARTS] = 5
                success = true
            }
        }
        return success
    }

    suspend fun updateSettings(
        displayName: String? = null,
        darkMode: Boolean? = null,
        soundEffects: Boolean? = null,
        animationsEnabled: Boolean? = null,
        motivationalMessages: Boolean? = null,
        listeningExercises: Boolean? = null,
        dailyReminders: Boolean? = null,
        leaderboardOptIn: Boolean? = null,
        dailyGoalXp: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            displayName?.let { prefs[Keys.DISPLAY_NAME] = it }
            darkMode?.let { prefs[Keys.DARK_MODE] = it }
            soundEffects?.let { prefs[Keys.SOUND_EFFECTS] = it }
            animationsEnabled?.let { prefs[Keys.ANIMATIONS] = it }
            motivationalMessages?.let { prefs[Keys.MOTIVATIONAL] = it }
            listeningExercises?.let { prefs[Keys.LISTENING] = it }
            dailyReminders?.let { prefs[Keys.REMINDERS] = it }
            leaderboardOptIn?.let { prefs[Keys.LEADERBOARD_OPT_IN] = it }
            dailyGoalXp?.let { prefs[Keys.DAILY_GOAL_XP] = it }
        }
    }

    suspend fun incrementMasteredWords(delta: Int = 1) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WORDS_MASTERED] = ((prefs[Keys.WORDS_MASTERED] ?: 0) + delta).coerceAtLeast(0)
        }
    }

    suspend fun applyCloudProfileSnapshot(
        displayName: String,
        totalXp: Int,
        gems: Int,
        currentStreak: Int,
        longestStreak: Int,
        completedLessons: Int
    ) {
        context.dataStore.edit { prefs ->
            if (displayName.isNotBlank()) prefs[Keys.DISPLAY_NAME] = displayName
            prefs[Keys.TOTAL_XP] = maxOf(prefs[Keys.TOTAL_XP] ?: 0, totalXp)
            prefs[Keys.GEMS] = maxOf(prefs[Keys.GEMS] ?: 150, gems)
            prefs[Keys.CURRENT_STREAK] = maxOf(prefs[Keys.CURRENT_STREAK] ?: 0, currentStreak)
            prefs[Keys.LONGEST_STREAK] = maxOf(prefs[Keys.LONGEST_STREAK] ?: 0, longestStreak)
            prefs[Keys.COMPLETED_LESSONS] = maxOf(prefs[Keys.COMPLETED_LESSONS] ?: 0, completedLessons)
        }
    }

    suspend fun clearAllLocalData() {
        context.dataStore.edit { it.clear() }
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun todayWeekIndex(): Int {
        val cal = Calendar.getInstance()
        // Map Monday=0 .. Sunday=6
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }
}

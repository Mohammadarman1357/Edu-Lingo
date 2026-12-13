package com.example.core.common

import com.example.ui.theme.AppLanguage

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class LanguagePair(
    val source: AppLanguage,
    val target: AppLanguage
) {
    val id: String get() = "${source.code}_${target.code}"
    val displayTitle: String get() = "${source.englishName} → ${target.englishName}"
    val nativeTitle: String get() = "${source.nativeName} → ${target.nativeName}"

    companion object {
        fun allTwelvePairs(): List<LanguagePair> {
            val langs = AppLanguage.entries
            return buildList {
                for (src in langs) {
                    for (tgt in langs) {
                        if (src != tgt) add(LanguagePair(src, tgt))
                    }
                }
            }
        }

        fun fromId(id: String?): LanguagePair {
            val parts = id?.split("_") ?: emptyList()
            if (parts.size == 2) {
                val s = AppLanguage.fromCode(parts[0])
                val t = AppLanguage.fromCode(parts[1])
                if (s != t) return LanguagePair(s, t)
            }
            return LanguagePair(AppLanguage.ENGLISH, AppLanguage.ARABIC)
        }
    }
}

enum class ProficiencyLevel(val label: String, val subtitle: String, val unlockedWorldIndex: Int) {
    BEGINNER("New to it", "Start from scratch with essentials", 0),
    ELEMENTARY("Know a little", "Jump past the first greeting words", 1),
    INTERMEDIATE("Conversational", "Focus on grammar and dialogue", 2),
    ADVANCED("Proficient", "Master idioms, nuances, and fluency", 3)
}

enum class DailyGoalOption(val xpTarget: Int, val title: String, val minutesLabel: String) {
    CASUAL(10, "Casual", "5 min / day"),
    REGULAR(20, "Regular", "10 min / day"),
    SERIOUS(30, "Serious", "15 min / day"),
    INTENSE(50, "Intense", "20 min / day")
}

enum class StreakGoalOption(val days: Int, val subtitle: String) {
    THREE_DAYS(3, "Baby steps"),
    SEVEN_DAYS(7, "Strong start"),
    FOURTEEN_DAYS(14, "Clearly committed"),
    THIRTY_DAYS(30, "Unstoppable streak")
}

data class UserPreferencesState(
    val onboardingCompleted: Boolean = false,
    val nativeLanguage: AppLanguage = AppLanguage.ENGLISH,
    val learningLanguage: AppLanguage = AppLanguage.ARABIC,
    val enrolledCourseIds: Set<String> = setOf("en_ar", "en_bn", "en_ur"),
    val proficiencyLevel: ProficiencyLevel = ProficiencyLevel.BEGINNER,
    val dailyGoalXp: Int = 20,
    val streakGoalDays: Int = 14,
    val learningReason: String = "Culture",
    val darkMode: Boolean = false,
    val soundEffects: Boolean = true,
    val animationsEnabled: Boolean = true,
    val motivationalMessages: Boolean = true,
    val listeningExercises: Boolean = true,
    val dailyReminders: Boolean = true,
    val leaderboardOptIn: Boolean = true,
    val displayName: String = "Learner",
    val totalXp: Int = 0,
    val dailyXp: Int = 0,
    val gems: Int = 150,
    val hearts: Int = 5,
    val streakFreezes: Int = 2,
    val doubleOrNothingActive: Boolean = false,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastPracticeDateKey: String = "",
    val weeklyXpByDay: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    val completedLessonsCount: Int = 0,
    val perfectLessonsCount: Int = 0,
    val translationsPracticed: Int = 0,
    val listeningCompleted: Int = 0,
    val wordsMasteredCount: Int = 0,
    val totalMinutesSpent: Int = 0
) {
    val activePair: LanguagePair get() = LanguagePair(nativeLanguage, learningLanguage)
    val userLevel: Int get() = (totalXp / 100) + 1
}

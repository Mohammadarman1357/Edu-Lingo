package com.example.core.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val nativeLanguage: String = "en",
    val learningLanguage: String = "ar",
    val dailyGoalXp: Long = 20L,
    val totalXp: Long = 0L,
    val gems: Long = 150L,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val completedLessons: Long = 0L,
    val leaderboardOptIn: Boolean = true,
    val suspended: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgressDoc(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val lessonId: String = "",
    val status: String = "AVAILABLE",
    val bestAccuracy: Long = 0L,
    val xpEarned: Long = 0L,
    val attempts: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedWordDoc(
    @DocumentId val id: String = "",
    val wordId: String = "",
    val englishWord: String = "",
    val collectionName: String = "Favorites",
    val userNote: String = "",
    val masteryLevel: Long = 0L,
    val difficult: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val weeklyXp: Long = 0L,
    val totalXp: Long = 0L,
    val league: String = "Bronze",
    val activeCourse: String = "en_ar",
    val optedIn: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalAppConfig(
    val wordOfTheDayId: String = "peace_greeting",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val announcementBanner: String = "",
    val aiTutorEnabled: Boolean = true,
    val dailyAiLimit: Int = 40,
    val freeDictEnabled: Boolean = true,
    val wiktionaryEnabled: Boolean = true,
    val myMemoryEnabled: Boolean = true,
    val baseLessonXp: Int = 15,
    val perfectBonusXp: Int = 10
)

@Keep
@IgnoreExtraProperties
data class CloudPackMeta(
    val packId: String = "",
    val languageCode: String = "en",
    val title: String = "",
    val description: String = "",
    val entryCount: Int = 0,
    val sizeMb: Float = 1.0f,
    val version: Int = 1,
    val packType: String = "DICTIONARY",
    val status: String = "published"
)

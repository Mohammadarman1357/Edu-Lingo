package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.common.DataProvenance
import com.example.core.common.DictionarySense
import com.example.core.common.GrammaticalCategory
import com.example.core.common.TextNormalizer
import com.example.ui.theme.AppLanguage

@Entity(tableName = "dictionary_entries")
data class DictionaryEntryEntity(
    @PrimaryKey val id: String,
    val englishWord: String,
    val banglaWord: String,
    val arabicWord: String,
    val urduWord: String,
    val englishIpa: String,
    val banglaTranslit: String,
    val arabicTranslit: String,
    val urduTranslit: String,
    val partOfSpeech: String,
    val englishDefinition: String,
    val banglaDefinition: String,
    val arabicDefinition: String,
    val urduDefinition: String,
    val exampleEnglish: String,
    val exampleBangla: String,
    val exampleArabic: String,
    val exampleUrdu: String,
    val synonymsCsv: String,
    val antonymsCsv: String,
    val etymology: String,
    val grammarNote: String,
    val usageLabel: String,
    val category: String,
    val difficulty: String,
    val isTrending: Boolean = false,
    val isWordOfDay: Boolean = false,
    val isSaved: Boolean = false,
    val collectionName: String = "Favorites",
    val userNote: String = "",
    val masteryLevel: Int = 0,
    val isDifficult: Boolean = false,
    val reviewCount: Int = 0,
    val nextReviewAtMillis: Long = 0L,
    val lastReviewedAtMillis: Long = 0L,
    // Schema v2 fields for universal multilingual dictionary, grammar classification, and offline provenance
    val posBangla: String = "",
    val posArabic: String = "",
    val posUrdu: String = "",
    val sensesJson: String = "",
    val relatedWordsCsv: String = "",
    val wordFormsCsv: String = "",
    val pluralForm: String = "",
    val singularForm: String = "",
    val arabicRoot: String = "",
    val arabicGender: String = "",
    val urduGender: String = "",
    val verbConjugationsJson: String = "",
    val audioUrl: String = "",
    val provenance: String = DataProvenance.VERIFIED_LEXICON.name,
    val confidenceScore: Float = 1.0f,
    val isVerified: Boolean = true,
    val packId: String = "core",
    val normalizedSearchIndex: String = "",
    val version: Int = 1
) {
    fun wordFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> englishWord
        AppLanguage.BANGLA -> banglaWord
        AppLanguage.ARABIC -> arabicWord
        AppLanguage.URDU -> urduWord
    }

    fun translitOrIpaFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> englishIpa
        AppLanguage.BANGLA -> banglaTranslit
        AppLanguage.ARABIC -> arabicTranslit
        AppLanguage.URDU -> urduTranslit
    }

    fun definitionFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> englishDefinition
        AppLanguage.BANGLA -> banglaDefinition
        AppLanguage.ARABIC -> arabicDefinition
        AppLanguage.URDU -> urduDefinition
    }

    fun exampleFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> exampleEnglish
        AppLanguage.BANGLA -> exampleBangla
        AppLanguage.ARABIC -> exampleArabic
        AppLanguage.URDU -> exampleUrdu
    }

    fun posLabelFor(language: AppLanguage): String {
        val explicit = when (language) {
            AppLanguage.ENGLISH -> partOfSpeech
            AppLanguage.BANGLA -> posBangla
            AppLanguage.ARABIC -> posArabic
            AppLanguage.URDU -> posUrdu
        }
        if (explicit.isNotBlank()) return explicit
        return GrammaticalCategory.fromRaw(partOfSpeech)
            .joinToString(" / ") { it.labelFor(language) }
    }

    fun parsedSenses(): List<DictionarySense> = DictionarySense.parseList(sensesJson)

    fun provenanceEnum(): DataProvenance =
        DataProvenance.entries.firstOrNull { it.name == provenance } ?: DataProvenance.VERIFIED_LEXICON

    fun withComputedSearchIndex(): DictionaryEntryEntity {
        val raw = listOf(
            englishWord, banglaWord, arabicWord, urduWord,
            banglaTranslit, arabicTranslit, urduTranslit,
            englishDefinition, synonymsCsv, relatedWordsCsv, wordFormsCsv
        ).joinToString(" ")
        return copy(normalizedSearchIndex = TextNormalizer.normalizeForSearch(raw))
    }
}

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val compositeKey: String,
    val courseId: String,
    val lessonId: String,
    val status: String,
    val bestAccuracy: Int = 0,
    val xpEarned: Int = 0,
    val attempts: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "word_history")
data class WordHistoryEntity(
    @PrimaryKey val wordId: String,
    val queryText: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "language_packs")
data class LanguagePackEntity(
    @PrimaryKey val packId: String,
    val languageCode: String,
    val title: String,
    val description: String,
    val entryCount: Int,
    val sizeMb: Float,
    val status: String, // NOT_DOWNLOADED, DOWNLOADING, PAUSED, DOWNLOADED, UPDATE_AVAILABLE
    val progress: Float = 0f,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val version: Int = 1,
    val installedVersion: Int = 0,
    val packType: String = "DICTIONARY" // DICTIONARY, LESSONS, FULL_BUNDLE
)

@Entity(tableName = "pending_sync_ops")
data class PendingSyncOpEntity(
    @PrimaryKey val opId: String, // deterministic idempotency key e.g. "lesson_reward_en_ar__w1_u1_l1_1"
    val opType: String, // PROFILE_SYNC, LESSON_PROGRESS, SAVED_WORD, LESSON_REWARD, WORD_REPORT
    val payloadJson: String,
    val retryCount: Int = 0,
    val lastError: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_lessons")
data class OfflineLessonEntity(
    @PrimaryKey val lessonId: String,
    val worldId: String,
    val unitId: String,
    val title: String,
    val subtitle: String,
    val nodeType: String,
    val categoriesCsv: String,
    val difficulty: String,
    val xpReward: Int,
    val exerciseTypesCsv: String,
    val packId: String = "lessons_core",
    val version: Int = 1,
    val published: Boolean = true
)

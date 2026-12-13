package com.example.data.curriculum

import com.example.core.common.LanguagePair
import com.example.ui.theme.AppLanguage

enum class LessonNodeType {
    STANDARD,
    CHEST,
    STORY,
    TROPHY,
    BONUS
}

enum class LessonStatus {
    LOCKED,
    AVAILABLE,
    IN_PROGRESS,
    COMPLETED,
    PERFECT,
    REVIEW_REQUIRED,
    BONUS
}

enum class ExerciseType(val displayTitle: String) {
    MULTIPLE_CHOICE("Multiple Choice"),
    WORD_MATCHING("Tap the matching pairs"),
    TRANSLATION("Translate this expression"),
    FILL_IN_BLANK("Fill in the blank"),
    SENTENCE_BUILDER("Arrange the words"),
    LISTENING("What do you hear?"),
    PRONUNCIATION("Speak this phrase"),
    SPELLING("Spelling challenge"),
    FLASHCARD("Flashcard review"),
    SYNONYM_ANTONYM("Synonyms & Antonyms"),
    GRAMMAR("Grammar practice"),
    READING_COMPREHENSION("Reading comprehension"),
    CONVERSATION("Dialogue practice"),
    REVISION("Revision challenge")
}

data class LearningWorld(
    val id: String,
    val worldNumber: Int,
    val title: String,
    val subtitle: String,
    val units: List<LearningUnit>
)

data class LearningUnit(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val subtitle: String,
    val accentColorHex: Long,
    val lessons: List<LearningLesson>,
    val guidebookPhrases: List<GuidebookPhrase>,
    val grammarTipTitle: String,
    val grammarTipBody: String
)

data class GuidebookPhrase(
    val entryId: String,
    val speakerIndex: Int
)

data class LearningLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val nodeType: LessonNodeType,
    val categories: List<String>,
    val difficulty: String,
    val xpReward: Int,
    val exerciseTypes: List<ExerciseType>
)

data class ExerciseQuestion(
    val id: String,
    val type: ExerciseType,
    val promptTitle: String,
    val promptText: String,
    val promptLanguage: AppLanguage,
    val targetLanguage: AppLanguage,
    val audioText: String,
    val audioLanguage: AppLanguage,
    val options: List<String> = emptyList(),
    val correctOption: String = "",
    val matchingPairs: List<Pair<String, String>> = emptyList(),
    val wordBankTiles: List<String> = emptyList(),
    val correctTileOrder: List<String> = emptyList(),
    val flashcardBack: String = "",
    val explanation: String = "",
    val relatedEntryId: String? = null
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val rewardGems: Int,
    val badgeColorHex: Long
)

data class DailyQuestDef(
    val id: String,
    val title: String,
    val targetCount: Int,
    val rewardGems: Int
)

data class CourseCurriculum(
    val pair: LanguagePair,
    val worlds: List<LearningWorld>
)

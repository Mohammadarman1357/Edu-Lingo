package com.example.data.curriculum

import com.example.core.common.LanguagePair
import com.example.core.common.UserPreferencesState

object CurriculumCatalog {

    fun buildCurriculum(pair: LanguagePair): CourseCurriculum {
        val targetName = pair.target.englishName
        val worlds = listOf(
            LearningWorld(
                id = "w1",
                worldNumber = 1,
                title = "Foundations",
                subtitle = "Essential greetings, everyday life & core $targetName structure",
                units = listOf(
                    LearningUnit(
                        id = "w1_u1",
                        unitNumber = 1,
                        title = "Unit 1: First Words",
                        subtitle = "Use basic phrases, greet people in $targetName",
                        accentColorHex = 0xFF58CC02,
                        lessons = listOf(
                            LearningLesson(
                                id = "w1_u1_l1",
                                title = "Greetings & Peace",
                                subtitle = "Say hello, peace, and polite expressions",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Greetings"),
                                difficulty = "Beginner",
                                xpReward = 15,
                                exerciseTypes = listOf(
                                    ExerciseType.MULTIPLE_CHOICE,
                                    ExerciseType.LISTENING,
                                    ExerciseType.WORD_MATCHING,
                                    ExerciseType.TRANSLATION,
                                    ExerciseType.FLASHCARD
                                )
                            ),
                            LearningLesson(
                                id = "w1_u1_l2",
                                title = "Everyday Objects",
                                subtitle = "Books, pens, water & home essentials",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Everyday Objects", "Home"),
                                difficulty = "Beginner",
                                xpReward = 15,
                                exerciseTypes = listOf(
                                    ExerciseType.MULTIPLE_CHOICE,
                                    ExerciseType.FILL_IN_BLANK,
                                    ExerciseType.SPELLING,
                                    ExerciseType.PRONUNCIATION,
                                    ExerciseType.WORD_MATCHING
                                )
                            ),
                            LearningLesson(
                                id = "w1_u1_chest",
                                title = "Reward Chest",
                                subtitle = "Bonus quick-match & gem treasure",
                                nodeType = LessonNodeType.CHEST,
                                categories = listOf("Greetings", "Everyday Objects"),
                                difficulty = "Beginner",
                                xpReward = 25,
                                exerciseTypes = listOf(
                                    ExerciseType.WORD_MATCHING,
                                    ExerciseType.MULTIPLE_CHOICE,
                                    ExerciseType.LISTENING
                                )
                            ),
                            LearningLesson(
                                id = "w1_u1_story",
                                title = "Morning Dialogue",
                                subtitle = "Read and follow a first $targetName greeting",
                                nodeType = LessonNodeType.STORY,
                                categories = listOf("Greetings", "Communication"),
                                difficulty = "Beginner",
                                xpReward = 20,
                                exerciseTypes = listOf(
                                    ExerciseType.CONVERSATION,
                                    ExerciseType.READING_COMPREHENSION,
                                    ExerciseType.SENTENCE_BUILDER
                                )
                            ),
                            LearningLesson(
                                id = "w1_u1_trophy",
                                title = "Unit 1 Milestone",
                                subtitle = "Prove your Unit 1 mastery",
                                nodeType = LessonNodeType.TROPHY,
                                categories = listOf("Greetings", "Everyday Objects", "Home"),
                                difficulty = "Beginner",
                                xpReward = 30,
                                exerciseTypes = listOf(
                                    ExerciseType.TRANSLATION,
                                    ExerciseType.FILL_IN_BLANK,
                                    ExerciseType.SYNONYM_ANTONYM,
                                    ExerciseType.LISTENING,
                                    ExerciseType.REVISION
                                )
                            )
                        ),
                        guidebookPhrases = listOf(
                            GuidebookPhrase("hello_welcome", 0),
                            GuidebookPhrase("peace_greeting", 1),
                            GuidebookPhrase("thank_you", 0),
                            GuidebookPhrase("please_kindly", 1)
                        ),
                        grammarTipTitle = "Script Direction & Courtesy Forms",
                        grammarTipBody = "When switching between ${pair.source.englishName} (${if (pair.source.isRtl) "RTL" else "LTR"}) and ${pair.target.englishName} (${if (pair.target.isRtl) "RTL" else "LTR"}), pay attention to polite phrasing and script spacing. Tap any speaker icon above to hear native rhythm."
                    ),
                    LearningUnit(
                        id = "w1_u2",
                        unitNumber = 2,
                        title = "Unit 2: Everyday Life",
                        subtitle = "Family, food, numbers & colors",
                        accentColorHex = 0xFF1CB0F6,
                        lessons = listOf(
                            LearningLesson(
                                id = "w1_u2_l1",
                                title = "Family & Mentors",
                                subtitle = "Mother, father, friend & teacher",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Family"),
                                difficulty = "Beginner",
                                xpReward = 15,
                                exerciseTypes = listOf(
                                    ExerciseType.MULTIPLE_CHOICE,
                                    ExerciseType.SENTENCE_BUILDER,
                                    ExerciseType.PRONUNCIATION,
                                    ExerciseType.WORD_MATCHING
                                )
                            ),
                            LearningLesson(
                                id = "w1_u2_l2",
                                title = "Food, Numbers & Colors",
                                subtitle = "Bread, apples, counting & vibrant colors",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Food & Drink", "Numbers", "Colors"),
                                difficulty = "Beginner",
                                xpReward = 20,
                                exerciseTypes = listOf(
                                    ExerciseType.MULTIPLE_CHOICE,
                                    ExerciseType.FILL_IN_BLANK,
                                    ExerciseType.LISTENING,
                                    ExerciseType.SPELLING
                                )
                            ),
                            LearningLesson(
                                id = "w1_u2_trophy",
                                title = "Unit 2 Milestone",
                                subtitle = "Everyday Life assessment",
                                nodeType = LessonNodeType.TROPHY,
                                categories = listOf("Family", "Food & Drink", "Colors"),
                                difficulty = "Beginner",
                                xpReward = 30,
                                exerciseTypes = listOf(
                                    ExerciseType.TRANSLATION,
                                    ExerciseType.WORD_MATCHING,
                                    ExerciseType.GRAMMAR,
                                    ExerciseType.READING_COMPREHENSION
                                )
                            )
                        ),
                        guidebookPhrases = listOf(
                            GuidebookPhrase("mother_noun", 0),
                            GuidebookPhrase("friend_noun", 1),
                            GuidebookPhrase("bread_food", 0),
                            GuidebookPhrase("green_color", 1)
                        ),
                        grammarTipTitle = "Nouns & Descriptive Agreement",
                        grammarTipBody = "Compare how ${pair.target.englishName} links nouns and colors: Arabic adjectives follow the noun and agree in gender, while Bangla and Urdu place modifiers before the noun."
                    )
                )
            ),
            LearningWorld(
                id = "w2",
                worldNumber = 2,
                title = "Communication",
                subtitle = "Conversations, questions, travel & hospitality",
                units = listOf(
                    LearningUnit(
                        id = "w2_u1",
                        unitNumber = 3,
                        title = "Unit 3: Asking & Traveling",
                        subtitle = "Questions, directions & welcoming guests",
                        accentColorHex = 0xFF9069CD,
                        lessons = listOf(
                            LearningLesson(
                                id = "w2_u1_l1",
                                title = "Travel & Questions",
                                subtitle = "Journeys, airports & inquiries",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Travel", "Communication"),
                                difficulty = "Intermediate",
                                xpReward = 20,
                                exerciseTypes = listOf(
                                    ExerciseType.CONVERSATION,
                                    ExerciseType.SENTENCE_BUILDER,
                                    ExerciseType.LISTENING,
                                    ExerciseType.TRANSLATION
                                )
                            ),
                            LearningLesson(
                                id = "w2_u1_bonus",
                                title = "Hospitality Challenge",
                                subtitle = "Bonus cultural dialogue & synonyms",
                                nodeType = LessonNodeType.BONUS,
                                categories = listOf("Communication", "Greetings"),
                                difficulty = "Intermediate",
                                xpReward = 30,
                                exerciseTypes = listOf(
                                    ExerciseType.SYNONYM_ANTONYM,
                                    ExerciseType.PRONUNCIATION,
                                    ExerciseType.READING_COMPREHENSION
                                )
                            )
                        ),
                        guidebookPhrases = listOf(
                            GuidebookPhrase("question_noun", 0),
                            GuidebookPhrase("airport_noun", 1),
                            GuidebookPhrase("journey_noun", 0),
                            GuidebookPhrase("hospitality_noun", 1)
                        ),
                        grammarTipTitle = "Polite Questions & Action Verbs",
                        grammarTipBody = "Forming questions across Bangla (কি), English (do/can), Arabic (هل), and Urdu (کیا) uses dedicated question particles at the start or clause boundary."
                    )
                )
            ),
            LearningWorld(
                id = "w3",
                worldNumber = 3,
                title = "Language Development",
                subtitle = "Verbs, grammar structures & comprehension",
                units = listOf(
                    LearningUnit(
                        id = "w3_u1",
                        unitNumber = 4,
                        title = "Unit 4: Essential Grammar",
                        subtitle = "Verbs, adjectives & sentence building",
                        accentColorHex = 0xFFFF9600,
                        lessons = listOf(
                            LearningLesson(
                                id = "w3_u1_l1",
                                title = "Core Verbs & Modifiers",
                                subtitle = "Speak, learn, know & describe",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Grammar"),
                                difficulty = "Intermediate",
                                xpReward = 25,
                                exerciseTypes = listOf(
                                    ExerciseType.GRAMMAR,
                                    ExerciseType.FILL_IN_BLANK,
                                    ExerciseType.SENTENCE_BUILDER,
                                    ExerciseType.SPELLING
                                )
                            )
                        ),
                        guidebookPhrases = listOf(
                            GuidebookPhrase("speak_verb", 0),
                            GuidebookPhrase("learn_verb", 1),
                            GuidebookPhrase("knowledge_noun", 0),
                            GuidebookPhrase("beautiful_adj", 1)
                        ),
                        grammarTipTitle = "Verb Roots & Infinitives",
                        grammarTipBody = "Arabic verbs derive from 3-consonant roots (e.g. ʿ-L-M for knowledge/learning), while Urdu infinitives end in -nā and Bangla verbal nouns in -ā/-no."
                    )
                )
            ),
            LearningWorld(
                id = "w4",
                worldNumber = 4,
                title = "Advanced Language",
                subtitle = "Idioms, eloquence & academic precision",
                units = listOf(
                    LearningUnit(
                        id = "w4_u1",
                        unitNumber = 5,
                        title = "Unit 5: Rhetoric & Idioms",
                        subtitle = "Expressive idioms, synonyms & proverbs",
                        accentColorHex = 0xFF00CD9C,
                        lessons = listOf(
                            LearningLesson(
                                id = "w4_u1_l1",
                                title = "Idioms & Eloquence",
                                subtitle = "Proverbs, rhetoric & formal tone",
                                nodeType = LessonNodeType.STANDARD,
                                categories = listOf("Idioms", "Academic"),
                                difficulty = "Advanced",
                                xpReward = 30,
                                exerciseTypes = listOf(
                                    ExerciseType.SYNONYM_ANTONYM,
                                    ExerciseType.READING_COMPREHENSION,
                                    ExerciseType.TRANSLATION,
                                    ExerciseType.GRAMMAR
                                )
                            )
                        ),
                        guidebookPhrases = listOf(
                            GuidebookPhrase("eloquence_noun", 0),
                            GuidebookPhrase("perseverance_noun", 1),
                            GuidebookPhrase("idiom_early_bird", 0)
                        ),
                        grammarTipTitle = "Idiomatic Equivalence",
                        grammarTipBody = "Proverbs convey cultural wisdom rather than literal word order. Notice how 'early bird' maps to 'Al-barakatu fil-bukūr' in Arabic."
                    )
                )
            ),
            LearningWorld(
                id = "w5",
                worldNumber = 5,
                title = "Mastery",
                subtitle = "Comprehensive multilingual synthesis & final assessment",
                units = listOf(
                    LearningUnit(
                        id = "w5_u1",
                        unitNumber = 6,
                        title = "Unit 6: Fluency Synthesis",
                        subtitle = "Final mastery across all skills",
                        accentColorHex = 0xFFFFC800,
                        lessons = listOf(
                            LearningLesson(
                                id = "w5_u1_final",
                                title = "Grand Mastery Exam",
                                subtitle = "Mixed high-accuracy fluency challenge",
                                nodeType = LessonNodeType.TROPHY,
                                categories = listOf("Greetings", "Grammar", "Academic", "Idioms"),
                                difficulty = "Advanced",
                                xpReward = 50,
                                exerciseTypes = listOf(
                                    ExerciseType.TRANSLATION,
                                    ExerciseType.SENTENCE_BUILDER,
                                    ExerciseType.LISTENING,
                                    ExerciseType.PRONUNCIATION,
                                    ExerciseType.REVISION
                                )
                            )
                        ),
                        guidebookPhrases = listOf(
                            GuidebookPhrase("perseverance_noun", 0),
                            GuidebookPhrase("knowledge_noun", 1),
                            GuidebookPhrase("peace_greeting", 0)
                        ),
                        grammarTipTitle = "Four-Language Synthesis",
                        grammarTipBody = "Notice shared historical cognates across Arabic, Urdu, and Bangla (such as qalam/kolom and ʿilm/ilm) alongside distinct syntactic structures."
                    )
                )
            )
        )
        return CourseCurriculum(pair = pair, worlds = worlds)
    }

    fun buildAchievements(prefs: UserPreferencesState, savedCount: Int): List<Pair<AchievementDef, Int>> {
        val defs = listOf(
            AchievementDef("first_lesson", "First Steps", "Complete your first lesson", 1, 15, 0xFF58CC02) to prefs.completedLessonsCount,
            AchievementDef("wildfire", "Wildfire Streak", "Reach a 7-day learning streak", 7, 30, 0xFFFF9600) to prefs.longestStreak,
            AchievementDef("sage", "Sage Scholar", "Earn 1,000 total XP", 1000, 50, 0xFF1CB0F6) to prefs.totalXp,
            AchievementDef("sharpshooter", "Sharpshooter", "Finish 5 perfect lessons (100%)", 5, 35, 0xFF9069CD) to prefs.perfectLessonsCount,
            AchievementDef("vocab_explorer", "Vocabulary Explorer", "Save or master 15 words", 15, 25, 0xFFFF4B4B) to (savedCount + prefs.wordsMasteredCount),
            AchievementDef("four_lang", "Four-Language Explorer", "Enroll in 3+ language courses", 3, 40, 0xFF00CD9C) to prefs.enrolledCourseIds.size,
            AchievementDef("translator", "Translation Expert", "Complete 20 translation exercises", 20, 30, 0xFFFFC800) to prefs.translationsPracticed,
            AchievementDef("listener", "Listening Master", "Finish 10 listening exercises", 10, 25, 0xFF1899D6) to prefs.listeningCompleted
        )
        return defs
    }

    fun buildDailyQuests(prefs: UserPreferencesState): List<Pair<DailyQuestDef, Int>> = listOf(
        DailyQuestDef("q_xp", "Earn ${prefs.dailyGoalXp} XP today", prefs.dailyGoalXp, 20) to prefs.dailyXp,
        DailyQuestDef("q_lessons", "Complete 2 lessons", 2, prefs.completedLessonsCount.coerceAtMost(2)) to prefs.completedLessonsCount.coerceAtMost(2),
        DailyQuestDef("q_translate", "Practice 5 translations", 5, 15) to prefs.translationsPracticed.coerceAtMost(5)
    )
}

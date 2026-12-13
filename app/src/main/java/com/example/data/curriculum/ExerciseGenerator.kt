package com.example.data.curriculum

import com.example.core.common.LanguagePair
import com.example.core.database.DictionaryEntryEntity

object ExerciseGenerator {

    fun generateForLesson(
        lesson: LearningLesson,
        pair: LanguagePair,
        corpus: List<DictionaryEntryEntity>
    ): List<ExerciseQuestion> {
        if (corpus.isEmpty()) return emptyList()
        val matching = corpus.filter { it.category in lesson.categories }
            .ifEmpty { corpus.take(8) }
        val pool = (matching + corpus).distinctBy { it.id }

        return lesson.exerciseTypes.mapIndexed { index, type ->
            val targetEntry = matching[index % matching.size]
            val distractors = pool.filter { it.id != targetEntry.id }.shuffled().take(3)
            buildExercise(
                id = "${lesson.id}_q$index",
                type = type,
                entry = targetEntry,
                distractors = distractors,
                pair = pair,
                pool = pool
            )
        }
    }

    fun generatePracticeSession(
        modeTitle: String,
        preferredType: ExerciseType?,
        pair: LanguagePair,
        corpus: List<DictionaryEntryEntity>
    ): List<ExerciseQuestion> {
        if (corpus.isEmpty()) return emptyList()
        val selected = if (modeTitle.contains("Revision", ignoreCase = true)) {
            corpus.filter { it.isDifficult || it.masteryLevel < 2 }.ifEmpty { corpus }
        } else {
            corpus
        }.shuffled().take(6)

        val fallbackTypes = listOf(
            ExerciseType.MULTIPLE_CHOICE,
            ExerciseType.TRANSLATION,
            ExerciseType.WORD_MATCHING,
            ExerciseType.LISTENING,
            ExerciseType.FILL_IN_BLANK,
            ExerciseType.FLASHCARD
        )

        return selected.mapIndexed { idx, entry ->
            val type = preferredType ?: fallbackTypes[idx % fallbackTypes.size]
            val distractors = corpus.filter { it.id != entry.id }.shuffled().take(3)
            buildExercise("practice_${idx}_${entry.id}", type, entry, distractors, pair, corpus)
        }
    }

    private fun buildExercise(
        id: String,
        type: ExerciseType,
        entry: DictionaryEntryEntity,
        distractors: List<DictionaryEntryEntity>,
        pair: LanguagePair,
        pool: List<DictionaryEntryEntity>
    ): ExerciseQuestion {
        val srcWord = entry.wordFor(pair.source)
        val tgtWord = entry.wordFor(pair.target)
        val srcExample = entry.exampleFor(pair.source)
        val tgtExample = entry.exampleFor(pair.target)
        val choiceWords = (listOf(tgtWord) + distractors.map { it.wordFor(pair.target) }).distinct().shuffled()

        return when (type) {
            ExerciseType.MULTIPLE_CHOICE -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "How do you say \"$srcWord\" in ${pair.target.englishName}?",
                promptText = srcWord,
                promptLanguage = pair.source,
                targetLanguage = pair.target,
                audioText = tgtWord,
                audioLanguage = pair.target,
                options = choiceWords,
                correctOption = tgtWord,
                explanation = "\"$srcWord\" translates to \"$tgtWord\" (${entry.translitOrIpaFor(pair.target)}). ${entry.grammarNote}",
                relatedEntryId = entry.id
            )

            ExerciseType.WORD_MATCHING -> {
                val pairEntries = (listOf(entry) + distractors.take(3)).distinctBy { it.id }
                val pairs = pairEntries.map { it.wordFor(pair.source) to it.wordFor(pair.target) }
                ExerciseQuestion(
                    id = id,
                    type = type,
                    promptTitle = "Tap the matching pairs",
                    promptText = "${pair.source.englishName} ↔ ${pair.target.englishName}",
                    promptLanguage = pair.source,
                    targetLanguage = pair.target,
                    audioText = tgtWord,
                    audioLanguage = pair.target,
                    matchingPairs = pairs,
                    explanation = "Great pairing! ${entry.wordFor(pair.source)} = ${entry.wordFor(pair.target)}.",
                    relatedEntryId = entry.id
                )
            }

            ExerciseType.TRANSLATION -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Write this in ${pair.target.englishName}",
                promptText = srcWord,
                promptLanguage = pair.source,
                targetLanguage = pair.target,
                audioText = srcWord,
                audioLanguage = pair.source,
                options = choiceWords,
                correctOption = tgtWord,
                explanation = "$srcWord (${pair.source.englishName}) → $tgtWord (${entry.translitOrIpaFor(pair.target)}).",
                relatedEntryId = entry.id
            )

            ExerciseType.FILL_IN_BLANK -> {
                val words = tgtExample.split(" ").filter { it.isNotBlank() }
                val blankTarget = words.maxByOrNull { it.length } ?: tgtWord
                val masked = if (words.size > 1) {
                    words.joinToString(" ") { if (it == blankTarget) "______" else it }
                } else {
                    "______"
                }
                val distractorTokens = distractors.map { it.wordFor(pair.target).split(" ").first() }
                val opts = (listOf(blankTarget) + distractorTokens).distinct().shuffled()
                ExerciseQuestion(
                    id = id,
                    type = type,
                    promptTitle = "Fill in the blank",
                    promptText = "$masked\n(${srcExample})",
                    promptLanguage = pair.target,
                    targetLanguage = pair.target,
                    audioText = tgtExample,
                    audioLanguage = pair.target,
                    options = opts,
                    correctOption = blankTarget,
                    explanation = "Complete sentence: $tgtExample",
                    relatedEntryId = entry.id
                )
            }

            ExerciseType.SENTENCE_BUILDER -> {
                val tiles = tgtExample.split(" ").filter { it.isNotBlank() }.take(7)
                val extraTile = distractors.firstOrNull()?.wordFor(pair.target)?.split(" ")?.firstOrNull()
                val bank = (tiles + listOfNotNull(extraTile)).shuffled()
                ExerciseQuestion(
                    id = id,
                    type = type,
                    promptTitle = "Build the ${pair.target.englishName} sentence",
                    promptText = srcExample,
                    promptLanguage = pair.source,
                    targetLanguage = pair.target,
                    audioText = tgtExample,
                    audioLanguage = pair.target,
                    wordBankTiles = bank,
                    correctTileOrder = tiles,
                    explanation = "Target sentence: $tgtExample",
                    relatedEntryId = entry.id
                )
            }

            ExerciseType.LISTENING -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "What do you hear?",
                promptText = "Tap the speaker to listen in ${pair.target.englishName}",
                promptLanguage = pair.target,
                targetLanguage = pair.target,
                audioText = tgtWord,
                audioLanguage = pair.target,
                options = choiceWords,
                correctOption = tgtWord,
                explanation = "You heard \"$tgtWord\" (${entry.translitOrIpaFor(pair.target)}), meaning \"$srcWord\".",
                relatedEntryId = entry.id
            )

            ExerciseType.PRONUNCIATION -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Speak this ${pair.target.englishName} phrase",
                promptText = tgtWord,
                promptLanguage = pair.target,
                targetLanguage = pair.target,
                audioText = tgtWord,
                audioLanguage = pair.target,
                correctOption = tgtWord,
                explanation = "Phonetic guide: ${entry.translitOrIpaFor(pair.target)}. Meaning: $srcWord.",
                relatedEntryId = entry.id
            )

            ExerciseType.SPELLING -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Type the ${pair.target.englishName} spelling for \"$srcWord\"",
                promptText = "${entry.definitionFor(pair.source)}\nHint: ${entry.translitOrIpaFor(pair.target)}",
                promptLanguage = pair.source,
                targetLanguage = pair.target,
                audioText = tgtWord,
                audioLanguage = pair.target,
                correctOption = tgtWord.split(" / ").first().trim(),
                explanation = "Correct spelling: ${tgtWord.split(" / ").first().trim()}",
                relatedEntryId = entry.id
            )

            ExerciseType.FLASHCARD -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Flashcard Review",
                promptText = tgtWord,
                promptLanguage = pair.target,
                targetLanguage = pair.source,
                audioText = tgtWord,
                audioLanguage = pair.target,
                flashcardBack = "$srcWord\n${entry.definitionFor(pair.source)}\nExample: $tgtExample",
                explanation = "Spaced repetition scheduled based on your confidence.",
                relatedEntryId = entry.id
            )

            ExerciseType.SYNONYM_ANTONYM -> {
                val syns = entry.synonymsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                val correctSyn = syns.firstOrNull() ?: entry.englishWord
                val fakeSyns = pool.filter { it.id != entry.id }
                    .mapNotNull { it.antonymsCsv.split(",").firstOrNull()?.trim() }
                    .filter { it.isNotBlank() && it != correctSyn }
                    .take(3)
                val opts = (listOf(correctSyn) + fakeSyns).distinct().shuffled()
                ExerciseQuestion(
                    id = id,
                    type = type,
                    promptTitle = "Select a synonym for \"${entry.englishWord}\" ($tgtWord)",
                    promptText = "${entry.englishWord} (${entry.partOfSpeech})",
                    promptLanguage = com.example.ui.theme.AppLanguage.ENGLISH,
                    targetLanguage = com.example.ui.theme.AppLanguage.ENGLISH,
                    audioText = entry.englishWord,
                    audioLanguage = com.example.ui.theme.AppLanguage.ENGLISH,
                    options = opts,
                    correctOption = correctSyn,
                    explanation = "Synonyms: ${entry.synonymsCsv}. Antonyms: ${entry.antonymsCsv}.",
                    relatedEntryId = entry.id
                )
            }

            ExerciseType.GRAMMAR -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Grammar Check: What part of speech is \"$srcWord\"?",
                promptText = "\"$srcExample\"",
                promptLanguage = pair.source,
                targetLanguage = com.example.ui.theme.AppLanguage.ENGLISH,
                audioText = tgtExample,
                audioLanguage = pair.target,
                options = listOf("noun", "verb", "adjective", "interjection").let { base ->
                    if (entry.partOfSpeech in base) base else (listOf(entry.partOfSpeech) + base.take(3)).shuffled()
                },
                correctOption = entry.partOfSpeech,
                explanation = entry.grammarNote,
                relatedEntryId = entry.id
            )

            ExerciseType.READING_COMPREHENSION -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Read the ${pair.target.englishName} sentence and choose its meaning",
                promptText = tgtExample,
                promptLanguage = pair.target,
                targetLanguage = pair.source,
                audioText = tgtExample,
                audioLanguage = pair.target,
                options = (listOf(srcExample) + distractors.map { it.exampleFor(pair.source) }).distinct().shuffled(),
                correctOption = srcExample,
                explanation = "Translation: $srcExample",
                relatedEntryId = entry.id
            )

            ExerciseType.CONVERSATION -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Complete the dialogue",
                promptText = "Speaker A: ${entry.exampleFor(pair.target)}\nHow would you respond using \"$srcWord\"?",
                promptLanguage = pair.target,
                targetLanguage = pair.target,
                audioText = tgtExample,
                audioLanguage = pair.target,
                options = choiceWords,
                correctOption = tgtWord,
                explanation = "Natural response uses \"$tgtWord\" (${entry.translitOrIpaFor(pair.target)}).",
                relatedEntryId = entry.id
            )

            ExerciseType.REVISION -> ExerciseQuestion(
                id = id,
                type = type,
                promptTitle = "Revision Challenge",
                promptText = "Match \"$tgtWord\" to its ${pair.source.englishName} meaning",
                promptLanguage = pair.target,
                targetLanguage = pair.source,
                audioText = tgtWord,
                audioLanguage = pair.target,
                options = (listOf(srcWord) + distractors.map { it.wordFor(pair.source) }).distinct().shuffled(),
                correctOption = srcWord,
                explanation = "$tgtWord = $srcWord (${entry.definitionFor(pair.source)})",
                relatedEntryId = entry.id
            )
        }
    }
}

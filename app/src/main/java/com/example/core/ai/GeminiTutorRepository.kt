package com.example.core.ai

import android.util.Log
import com.example.ui.theme.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiTutorRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class GeminiTutorRepository {

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        useSearchGrounding: Boolean = false,
        instructionText: String? = null
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        tools = if (useSearchGrounding) listOf(Tool.googleSearch()) else null,
        systemInstruction = instructionText?.let { content { text(it) } }
    )

    private val primaryFastModel by lazy {
        createModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            instructionText = "You are Edu Lingo's multilingual tutor for Bangla, English, Arabic, and Urdu. Be concise, accurate, and clearly label AI explanations."
        )
    }

    private val fallbackFastModel by lazy {
        createModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            instructionText = "You are Edu Lingo's multilingual tutor for Bangla, English, Arabic, and Urdu. Be concise, accurate, and clearly label AI explanations."
        )
    }

    // High-thinking model (ThinkingLevel.HIGH, no maxOutputTokens cap) for deep grammar & etymology reasoning
    private val deepThinkingModel by lazy {
        createModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.HIGH,
            instructionText = "You are a principal linguist specializing in Bangla, English, Arabic, and Urdu comparative grammar, roots, and script morphology."
        )
    }

    // Search-grounded model (gemini-4-hydrogen + Google Search tool) for real-world usage & current cultural context
    private val searchGroundedModel by lazy {
        createModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            useSearchGrounding = true,
            instructionText = "Provide up-to-date cultural and real-world usage context across Bangla, English, Arabic, and Urdu."
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryFastModel,
        fallback: GenerativeModel = fallbackFastModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamDeepGrammarAnalysis(
        word: String,
        sourceLang: AppLanguage,
        targetLang: AppLanguage
    ): Flow<String> = flow {
        val prompt = """
            Analyze the word "$word" (${sourceLang.englishName}) for a learner studying ${targetLang.englishName}.
            Provide:
            1. Comparative morphology / root across Bangla, English, Arabic, and Urdu.
            2. Register & nuance differences (formal vs everyday).
            3. Common learner mistakes to avoid and 2 natural example sentences.
            Note clearly at the top: "AI Linguistic Analysis (High Thinking)".
        """.trimIndent()

        val buffer = StringBuilder()
        runWithFallback(primary = deepThinkingModel, fallback = fallbackFastModel) { model ->
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
        }
    }

    fun streamSearchGroundedUsage(word: String, targetLang: AppLanguage): Flow<String> = flow {
        val prompt = """
            Using current real-world language references, explain how "$word" is used today in ${targetLang.englishName} (${targetLang.nativeName}), including regional variations, idioms, or modern expressions.
            Start with "Search-Grounded Usage Insights:".
        """.trimIndent()

        val buffer = StringBuilder()
        runWithFallback(primary = searchGroundedModel, fallback = fallbackFastModel) { model ->
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
        }
    }

    suspend fun evaluatePronunciationText(
        expectedPhrase: String,
        spokenTranscript: String,
        language: AppLanguage
    ): String {
        val prompt = """
            A student practiced pronouncing the ${language.englishName} phrase: "$expectedPhrase".
            On-device speech recognition heard: "$spokenTranscript".
            Give friendly 2-sentence phonetic coaching comparing what was heard vs the target phrase, and clearly remind that this is speech-recognition feedback rather than acoustic scoring.
        """.trimIndent()
        return runWithFallback { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }

    fun streamConversationReply(
        history: List<Content>,
        userMessage: String,
        sourceLang: AppLanguage,
        targetLang: AppLanguage
    ): Flow<String> = flow {
        val contextualPrompt = """
            [Course: ${sourceLang.englishName} -> ${targetLang.englishName}]
            Respond naturally in ${targetLang.englishName} (${targetLang.nativeName}), followed by a short ${sourceLang.englishName} translation in parentheses, and one gentle tip.
            Learner says: $userMessage
        """.trimIndent()

        val buffer = StringBuilder()
        runWithFallback { model ->
            val chat = model.startChat(history = history)
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
        }
    }

    fun streamStudyChant(
        words: List<String>,
        targetLang: AppLanguage
    ): Flow<String> = flow {
        val prompt = """
            Create a short, catchy 4-line rhythmic memory chant to help memorize these ${targetLang.englishName} vocabulary words: ${words.joinToString(", ")}.
            Include the ${targetLang.englishName} script and a crisp English rhythm cue so the learner can recite or listen to it.
        """.trimIndent()

        val buffer = StringBuilder()
        runWithFallback { model ->
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
        }
    }
}

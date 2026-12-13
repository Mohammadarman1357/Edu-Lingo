package com.example.core.network

import android.content.Context
import com.example.R
import com.example.core.common.DataProvenance
import com.example.core.common.DictionarySense
import com.example.core.common.GrammaticalCategory
import com.example.core.common.TextNormalizer
import com.example.core.database.DictionaryEntryEntity
import com.example.ui.theme.AppLanguage
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class ExternalDictionaryResult(
    val word: String,
    val phonetic: String?,
    val audioUrl: String?,
    val partOfSpeech: String?,
    val definitions: List<String>,
    val examples: List<String>,
    val synonyms: List<String>,
    val sourceLabel: String
)

interface DictionaryProvider {
    val providerName: String
    val provenance: DataProvenance
    suspend fun lookupWord(word: String, languageCode: String): Result<ExternalDictionaryResult?>
}

@JsonClass(generateAdapter = true)
data class FreeDictResponse(
    val word: String = "",
    val phonetic: String? = null,
    val phonetics: List<FreeDictPhonetic> = emptyList(),
    val meanings: List<FreeDictMeaning> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FreeDictPhonetic(
    val text: String? = null,
    val audio: String? = null
)

@JsonClass(generateAdapter = true)
data class FreeDictMeaning(
    val partOfSpeech: String? = null,
    val definitions: List<FreeDictDefinition> = emptyList(),
    val synonyms: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FreeDictDefinition(
    val definition: String = "",
    val example: String? = null
)

interface FreeDictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun getEnglishWord(@Path("word") word: String): List<FreeDictResponse>
}

interface MyMemoryApi {
    @GET("get")
    suspend fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String
    ): MyMemoryResponse
}

@JsonClass(generateAdapter = true)
data class MyMemoryResponse(
    val responseData: MyMemoryResponseData? = null,
    val responseStatus: Int = 200
)

@JsonClass(generateAdapter = true)
data class MyMemoryResponseData(
    val translatedText: String = "",
    val match: Double = 0.0
)

class FreeDictionaryProvider : DictionaryProvider {
    override val providerName: String = "Free Dictionary API (Wiktionary CC BY-SA)"
    override val provenance: DataProvenance = DataProvenance.WIKTIONARY

    private val api: FreeDictionaryApi by lazy {
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val client = OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FreeDictionaryApi::class.java)
    }

    override suspend fun lookupWord(word: String, languageCode: String): Result<ExternalDictionaryResult?> =
        withContext(Dispatchers.IO) {
            if (languageCode != "en" || word.isBlank()) {
                return@withContext Result.success(null)
            }
            try {
                val cleanWord = word.trim().lowercase()
                val entries = api.getEnglishWord(cleanWord)
                val first = entries.firstOrNull() ?: return@withContext Result.success(null)
                val phonetic = first.phonetic ?: first.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text
                val audioUrl = first.phonetics.firstOrNull { !it.audio.isNullOrBlank() }?.audio
                val allPos = first.meanings.mapNotNull { it.partOfSpeech }.distinct().joinToString(" / ")
                val defs = first.meanings.flatMap { it.definitions }.map { it.definition }.filter { it.isNotBlank() }.take(5)
                val examples = first.meanings.flatMap { it.definitions }.mapNotNull { it.example }.filter { it.isNotBlank() }.take(3)
                val syns = first.meanings.flatMap { it.synonyms }.distinct().take(8)

                Result.success(
                    ExternalDictionaryResult(
                        word = first.word,
                        phonetic = phonetic,
                        audioUrl = audioUrl,
                        partOfSpeech = allPos.ifBlank { first.meanings.firstOrNull()?.partOfSpeech },
                        definitions = defs,
                        examples = examples,
                        synonyms = syns,
                        sourceLabel = providerName
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}

/**
 * Queries language-specific Wiktionary MediaWiki REST/Action APIs for Bangla, Arabic, Urdu, and English
 * to retrieve verified dictionary summaries without inventing meanings.
 */
class WiktionaryMultilingualProvider : DictionaryProvider {
    override val providerName: String = "Multilingual Wiktionary (CC BY-SA)"
    override val provenance: DataProvenance = DataProvenance.WIKTIONARY

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .build()
    }

    override suspend fun lookupWord(word: String, languageCode: String): Result<ExternalDictionaryResult?> =
        withContext(Dispatchers.IO) {
            val clean = word.trim()
            if (clean.isBlank()) return@withContext Result.success(null)
            val host = when (languageCode) {
                "bn" -> "bn.wiktionary.org"
                "ar" -> "ar.wiktionary.org"
                "ur" -> "ur.wiktionary.org"
                else -> "en.wiktionary.org"
            }
            try {
                val encoded = URLEncoder.encode(clean, "UTF-8").replace("+", "%20")
                val url = "https://$host/api/rest_v1/page/summary/$encoded"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "EduLingo4LangDict/2.0 (Android; contact: edulingo@example.com)")
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@withContext Result.success(null)
                    }
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@withContext Result.success(null)
                    val json = JSONObject(body)
                    val extract = json.optString("extract", "").trim()
                    val title = json.optString("title", clean)
                    if (extract.isBlank()) return@withContext Result.success(null)
                    val guessedPos = GrammaticalCategory.fromRaw(extract).firstOrNull()?.english
                    Result.success(
                        ExternalDictionaryResult(
                            word = title,
                            phonetic = null,
                            audioUrl = null,
                            partOfSpeech = guessedPos,
                            definitions = listOf(extract),
                            examples = emptyList(),
                            synonyms = emptyList(),
                            sourceLabel = "$host Wiktionary"
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}

/**
 * Cross-language translation lookup using MyMemory public REST API with strict rate/error handling
 * and explicit SOURCED_TRANSLATION provenance. Never fabricates translations offline.
 */
class MyMemoryTranslationProvider {
    private val api: MyMemoryApi by lazy {
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val client = OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.mymemory.translated.net/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(MyMemoryApi::class.java)
    }

    suspend fun translate(text: String, sourceLang: AppLanguage, targetLang: AppLanguage): String? =
        withContext(Dispatchers.IO) {
            if (text.isBlank() || sourceLang == targetLang) return@withContext text
            try {
                val res = api.translate(text.trim(), "${sourceLang.code}|${targetLang.code}")
                val translated = res.responseData?.translatedText?.trim().orEmpty()
                if (res.responseStatus == 200 &&
                    translated.isNotBlank() &&
                    !translated.equals(text.trim(), ignoreCase = true) &&
                    !translated.contains("MYMEMORY WARNING", ignoreCase = true)
                ) {
                    translated
                } else null
            } catch (_: Exception) {
                null
            }
        }
}

/**
 * Reads admin-published verified entries from Cloud Firestore `/dictionary_entries`
 * (works cleanly according to publication status `status == "published"`).
 */
class FirestorePublishedDictionaryProvider(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    suspend fun fetchPublishedEntries(limitCount: Long = 100): Result<List<DictionaryEntryEntity>> =
        withContext(Dispatchers.IO) {
            try {
                val snap = db.collection("dictionary_entries")
                    .whereEqualTo("status", "published")
                    .limit(limitCount)
                    .get()
                    .await()
                val mapped = snap.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val en = (data["englishWord"] as? String).orEmpty()
                    val bn = (data["banglaWord"] as? String).orEmpty()
                    val ar = (data["arabicWord"] as? String).orEmpty()
                    val ur = (data["urduWord"] as? String).orEmpty()
                    if (en.isBlank() && bn.isBlank() && ar.isBlank() && ur.isBlank()) return@mapNotNull null

                    val posEn = (data["partOfSpeech"] as? String).orEmpty().ifBlank { "Noun" }
                    DictionaryEntryEntity(
                        id = doc.id,
                        englishWord = en,
                        banglaWord = bn,
                        arabicWord = ar,
                        urduWord = ur,
                        englishIpa = (data["englishIpa"] as? String).orEmpty(),
                        banglaTranslit = (data["banglaTranslit"] as? String).orEmpty(),
                        arabicTranslit = (data["arabicTranslit"] as? String).orEmpty(),
                        urduTranslit = (data["urduTranslit"] as? String).orEmpty(),
                        partOfSpeech = posEn,
                        posBangla = (data["posBangla"] as? String).orEmpty(),
                        posArabic = (data["posArabic"] as? String).orEmpty(),
                        posUrdu = (data["posUrdu"] as? String).orEmpty(),
                        englishDefinition = (data["englishDefinition"] as? String).orEmpty(),
                        banglaDefinition = (data["banglaDefinition"] as? String).orEmpty(),
                        arabicDefinition = (data["arabicDefinition"] as? String).orEmpty(),
                        urduDefinition = (data["urduDefinition"] as? String).orEmpty(),
                        exampleEnglish = (data["exampleEnglish"] as? String).orEmpty(),
                        exampleBangla = (data["exampleBangla"] as? String).orEmpty(),
                        exampleArabic = (data["exampleArabic"] as? String).orEmpty(),
                        exampleUrdu = (data["exampleUrdu"] as? String).orEmpty(),
                        synonymsCsv = (data["synonymsCsv"] as? String).orEmpty(),
                        antonymsCsv = (data["antonymsCsv"] as? String).orEmpty(),
                        relatedWordsCsv = (data["relatedWordsCsv"] as? String).orEmpty(),
                        etymology = (data["etymology"] as? String).orEmpty(),
                        grammarNote = (data["grammarNote"] as? String).orEmpty(),
                        usageLabel = (data["usageLabel"] as? String).orEmpty().ifBlank { "Editorial" },
                        category = (data["category"] as? String).orEmpty().ifBlank { "General" },
                        difficulty = (data["difficulty"] as? String).orEmpty().ifBlank { "Intermediate" },
                        arabicRoot = (data["arabicRoot"] as? String).orEmpty(),
                        arabicGender = (data["arabicGender"] as? String).orEmpty(),
                        urduGender = (data["urduGender"] as? String).orEmpty(),
                        pluralForm = (data["pluralForm"] as? String).orEmpty(),
                        singularForm = (data["singularForm"] as? String).orEmpty(),
                        audioUrl = (data["audioUrl"] as? String).orEmpty(),
                        sensesJson = (data["sensesJson"] as? String).orEmpty(),
                        provenance = DataProvenance.ADMIN_PUBLISHED.name,
                        confidenceScore = ((data["confidenceScore"] as? Number)?.toFloat() ?: 1.0f),
                        isVerified = (data["isVerified"] as? Boolean) ?: true,
                        packId = "cloud_published",
                        version = ((data["version"] as? Number)?.toInt() ?: 1)
                    ).withComputedSearchIndex()
                }
                Result.success(mapped)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}

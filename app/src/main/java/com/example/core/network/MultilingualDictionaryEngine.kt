package com.example.core.network

import android.content.Context
import com.example.core.common.DataProvenance
import com.example.core.common.GrammaticalCategory
import com.example.core.common.TextNormalizer
import com.example.core.database.DictionaryDao
import com.example.core.database.DictionaryEntryEntity
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.detectTextLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

data class UniversalLookupOutcome(
    val entries: List<DictionaryEntryEntity>,
    val suggestions: List<String>,
    val detectedLanguage: AppLanguage,
    val sourceUsed: String,
    val fromCacheOnly: Boolean,
    val errorNote: String? = null
)

/**
 * Orchestrates universal 4-language search:
 * 1. Unicode-normalized + diacritic-stripped + typo-tolerant Room search
 * 2. Admin-published Firestore dictionary entries synced into Room
 * 3. Live Wiktionary (en/bn/ar/ur) + FreeDictionary (IPA/audio) + MyMemory cross-language bridge
 * Never fabricates translations if providers are unavailable offline.
 */
class MultilingualDictionaryEngine(
    context: Context,
    private val dictDao: DictionaryDao
) {
    private val freeDict = FreeDictionaryProvider()
    private val wiktionary = WiktionaryMultilingualProvider()
    private val translator = MyMemoryTranslationProvider()
    private val cloudPublished = FirestorePublishedDictionaryProvider(context)

    suspend fun syncPublishedDictionaryToLocal(): Int = withContext(Dispatchers.IO) {
        val res = cloudPublished.fetchPublishedEntries(limitCount = 150)
        val cloudEntries = res.getOrNull().orEmpty()
        if (cloudEntries.isNotEmpty()) {
            val existingMap = dictDao.getAllSnapshot().associateBy { it.id }
            val merged = cloudEntries.map { cloud ->
                val old = existingMap[cloud.id]
                if (old != null) {
                    cloud.copy(
                        isSaved = old.isSaved,
                        collectionName = old.collectionName,
                        userNote = old.userNote,
                        masteryLevel = old.masteryLevel,
                        isDifficult = old.isDifficult,
                        reviewCount = old.reviewCount,
                        nextReviewAtMillis = old.nextReviewAtMillis,
                        lastReviewedAtMillis = old.lastReviewedAtMillis
                    )
                } else cloud
            }
            dictDao.insertAll(merged)
        }
        cloudEntries.size
    }

    suspend fun searchLocalWithTypoTolerance(
        query: String,
        explicitSourceLang: AppLanguage? = null
    ): UniversalLookupOutcome = withContext(Dispatchers.IO) {
        val all = dictDao.getAllSnapshot()
        val trimmed = query.trim()
        val detected = explicitSourceLang ?: detectTextLanguage(trimmed)
        if (trimmed.isBlank()) {
            return@withContext UniversalLookupOutcome(
                entries = all,
                suggestions = emptyList(),
                detectedLanguage = detected,
                sourceUsed = "Local Offline Lexicon",
                fromCacheOnly = true
            )
        }

        val normQuery = TextNormalizer.normalizeForSearch(trimmed)
        val exactOrPrefix = mutableListOf<DictionaryEntryEntity>()
        val containsMatches = mutableListOf<DictionaryEntryEntity>()
        val fuzzyMatches = mutableListOf<DictionaryEntryEntity>()

        for (entry in all) {
            val words = listOf(
                entry.englishWord, entry.banglaWord, entry.arabicWord, entry.urduWord,
                entry.banglaTranslit, entry.arabicTranslit, entry.urduTranslit
            )
            val normWords = words.map { TextNormalizer.normalizeForSearch(it) }
            val normDef = TextNormalizer.normalizeForSearch(
                "${entry.englishDefinition} ${entry.banglaDefinition} ${entry.arabicDefinition} ${entry.urduDefinition} ${entry.synonymsCsv} ${entry.relatedWordsCsv}"
            )
            when {
                normWords.any { it == normQuery || it.startsWith(normQuery) } -> exactOrPrefix.add(entry)
                normWords.any { it.contains(normQuery) } || normDef.contains(normQuery) -> containsMatches.add(entry)
                normWords.any { TextNormalizer.isFuzzyMatch(trimmed, it) } -> fuzzyMatches.add(entry)
            }
        }

        val combined = (exactOrPrefix + containsMatches + fuzzyMatches).distinctBy { it.id }
        val suggestions = if (combined.isEmpty() || fuzzyMatches.isNotEmpty()) {
            all.map { it.wordFor(detected) }
                .filter { TextNormalizer.isFuzzyMatch(trimmed, it) }
                .distinct()
                .take(5)
        } else emptyList()

        UniversalLookupOutcome(
            entries = combined,
            suggestions = suggestions,
            detectedLanguage = detected,
            sourceUsed = "Room Offline Cache",
            fromCacheOnly = true
        )
    }

    /**
     * Resolves a word dynamically across Wiktionary + MyMemory 4-language bridge when missing from local lexicon,
     * caches the verified/sourced entry in Room for future offline availability, and returns it honestly labeled.
     */
    suspend fun lookupUniversalOnline(
        query: String,
        sourceLang: AppLanguage
    ): Result<DictionaryEntryEntity?> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext Result.success(null)

        try {
            // Step 1: Resolve primary dictionary metadata in the input language
            val freeDictDef = if (sourceLang == AppLanguage.ENGLISH) {
                async { freeDict.lookupWord(clean, "en").getOrNull() }
            } else null

            val wikiSourceDef = async { wiktionary.lookupWord(clean, sourceLang.code).getOrNull() }

            // Step 2: Translate input word reliably to English pivot first if input is not English
            val englishWord = if (sourceLang == AppLanguage.ENGLISH) {
                clean
            } else {
                translator.translate(clean, sourceLang, AppLanguage.ENGLISH) ?: ""
            }

            // If non-English word translated to an English word, also fetch English FreeDict IPA/definitions
            val pivotFreeDict = if (sourceLang != AppLanguage.ENGLISH && englishWord.isNotBlank()) {
                freeDict.lookupWord(englishWord, "en").getOrNull()
            } else freeDictDef?.await()

            val wikiRes = wikiSourceDef.await()

            // Step 3: Fetch equivalents for the remaining 3 languages concurrently
            val pivotText = englishWord.ifBlank { clean }
            val pivotLang = if (englishWord.isNotBlank()) AppLanguage.ENGLISH else sourceLang

            val bnAsync = async {
                if (sourceLang == AppLanguage.BANGLA) clean
                else translator.translate(pivotText, pivotLang, AppLanguage.BANGLA) ?: ""
            }
            val arAsync = async {
                if (sourceLang == AppLanguage.ARABIC) clean
                else translator.translate(pivotText, pivotLang, AppLanguage.ARABIC) ?: ""
            }
            val urAsync = async {
                if (sourceLang == AppLanguage.URDU) clean
                else translator.translate(pivotText, pivotLang, AppLanguage.URDU) ?: ""
            }

            val bnWord = bnAsync.await()
            val arWord = arAsync.await()
            val urWord = urAsync.await()

            val engDefs = pivotFreeDict?.definitions.orEmpty()
            val sourceWikiDefs = wikiRes?.definitions.orEmpty()

            // Never invent a fake result if NO reliable dictionary or translation source returned data
            val hasAnyRealData = engDefs.isNotEmpty() || sourceWikiDefs.isNotEmpty() ||
                listOf(bnWord, arWord, urWord, englishWord).count { it.isNotBlank() } >= 2
            if (!hasAnyRealData) {
                return@withContext Result.success(null)
            }

            val rawPos = pivotFreeDict?.partOfSpeech ?: wikiRes?.partOfSpeech ?: "Noun"
            val categories = GrammaticalCategory.fromRaw(rawPos)
            val posEn = categories.joinToString(" / ") { it.english }
            val posBn = categories.joinToString(" / ") { it.bangla }
            val posAr = categories.joinToString(" / ") { it.arabic }
            val posUr = categories.joinToString(" / ") { it.urdu }

            val enDefText = engDefs.firstOrNull() ?: if (sourceLang == AppLanguage.ENGLISH) sourceWikiDefs.firstOrNull().orEmpty() else ""
            val bnDefText = if (sourceLang == AppLanguage.BANGLA) sourceWikiDefs.firstOrNull().orEmpty()
            else if (enDefText.isNotBlank()) translator.translate(enDefText.take(180), AppLanguage.ENGLISH, AppLanguage.BANGLA).orEmpty() else ""
            val arDefText = if (sourceLang == AppLanguage.ARABIC) sourceWikiDefs.firstOrNull().orEmpty()
            else if (enDefText.isNotBlank()) translator.translate(enDefText.take(180), AppLanguage.ENGLISH, AppLanguage.ARABIC).orEmpty() else ""
            val urDefText = if (sourceLang == AppLanguage.URDU) sourceWikiDefs.firstOrNull().orEmpty()
            else if (enDefText.isNotBlank()) translator.translate(enDefText.take(180), AppLanguage.ENGLISH, AppLanguage.URDU).orEmpty() else ""

            val provenance = if (pivotFreeDict != null || wikiRes != null) {
                DataProvenance.WIKTIONARY
            } else {
                DataProvenance.SOURCED_TRANSLATION
            }

            val safeId = "ext_${TextNormalizer.normalizeForSearch(pivotText).replace(Regex("[^a-z0-9]"), "_").take(40)}_${sourceLang.code}"
            val entity = DictionaryEntryEntity(
                id = safeId,
                englishWord = englishWord.ifBlank { if (sourceLang == AppLanguage.ENGLISH) clean else "" },
                banglaWord = bnWord,
                arabicWord = arWord,
                urduWord = urWord,
                englishIpa = pivotFreeDict?.phonetic.orEmpty(),
                banglaTranslit = "",
                arabicTranslit = "",
                urduTranslit = "",
                partOfSpeech = posEn,
                posBangla = posBn,
                posArabic = posAr,
                posUrdu = posUr,
                englishDefinition = enDefText,
                banglaDefinition = bnDefText,
                arabicDefinition = arDefText,
                urduDefinition = urDefText,
                exampleEnglish = pivotFreeDict?.examples?.firstOrNull().orEmpty(),
                exampleBangla = "",
                exampleArabic = "",
                exampleUrdu = "",
                synonymsCsv = pivotFreeDict?.synonyms?.joinToString(", ").orEmpty(),
                antonymsCsv = "",
                relatedWordsCsv = pivotFreeDict?.synonyms?.joinToString(", ").orEmpty(),
                etymology = "",
                grammarNote = "Source: ${pivotFreeDict?.sourceLabel ?: wikiRes?.sourceLabel ?: "MyMemory Translation"}",
                usageLabel = provenance.badgeLabel,
                category = "Universal Lookup",
                difficulty = "Intermediate",
                audioUrl = pivotFreeDict?.audioUrl.orEmpty(),
                provenance = provenance.name,
                confidenceScore = if (pivotFreeDict != null) 0.95f else 0.78f,
                isVerified = pivotFreeDict != null,
                packId = "online_cache"
            ).withComputedSearchIndex()

            // Persist resolved entry into Room so subsequent offline searches succeed immediately
            val existing = dictDao.getEntryById(entity.id)
            val toSave = if (existing != null) {
                entity.copy(
                    isSaved = existing.isSaved,
                    collectionName = existing.collectionName,
                    userNote = existing.userNote,
                    masteryLevel = existing.masteryLevel,
                    isDifficult = existing.isDifficult,
                    reviewCount = existing.reviewCount,
                    nextReviewAtMillis = existing.nextReviewAtMillis,
                    lastReviewedAtMillis = existing.lastReviewedAtMillis
                )
            } else entity
            dictDao.insert(toSave)
            Result.success(toSave)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

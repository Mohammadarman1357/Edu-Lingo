package com.example.core.common

import com.example.ui.theme.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer

enum class GrammaticalCategory(
    val english: String,
    val bangla: String,
    val arabic: String,
    val urdu: String
) {
    NOUN("Noun", "বিশেষ্য", "اسم", "اسم"),
    PRONOUN("Pronoun", "সর্বনাম", "ضمير", "ضمیر"),
    VERB("Verb", "ক্রিয়া", "فعل", "فعل"),
    ADJECTIVE("Adjective", "বিশেষণ", "صفة", "صفت"),
    ADVERB("Adverb", "ক্রিয়া বিশেষণ", "ظرف / حال", "متعلقِ فعل"),
    PREPOSITION("Preposition", "পদান্বয়ী অব্যয়", "حرف جر", "حرفِ جار"),
    CONJUNCTION("Conjunction", "সংযোজক অব্যয়", "حرف عطف", "حرفِ عطف"),
    INTERJECTION("Interjection", "আবেগসূচক অব্যয়", "أداة تعجب", "حرفِ ندا"),
    IDIOM("Idiom / Phrase", "বাগধারা", "تعبير اصطلاحي", "محاورہ"),
    NUMBER("Numeral", "সংখ্যাবাচক শব্দ", "عدد", "عدد");

    fun labelFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.BANGLA -> bangla
        AppLanguage.ARABIC -> arabic
        AppLanguage.URDU -> urdu
    }

    companion object {
        fun fromRaw(raw: String?): List<GrammaticalCategory> {
            val clean = raw.orEmpty().lowercase()
            val found = mutableListOf<GrammaticalCategory>()
            if ("noun" in clean || "বিশেষ্য" in clean || "اسم" in clean) found.add(NOUN)
            if ("pronoun" in clean || "সর্বনাম" in clean || "ضمير" in clean || "ضمیر" in clean) found.add(PRONOUN)
            if ("verb" in clean || "ক্রিয়া" in clean || "فعل" in clean) found.add(VERB)
            if ("adjective" in clean || "বিশেষণ" in clean || "صفة" in clean || "صفت" in clean) found.add(ADJECTIVE)
            if ("adverb" in clean || "ظرف" in clean || "متعلق" in clean) found.add(ADVERB)
            if ("preposition" in clean || "পদান্বয়ী" in clean || "حرف جر" in clean || "حرفِ جار" in clean) found.add(PREPOSITION)
            if ("conjunction" in clean || "সংযোজক" in clean || "عطف" in clean) found.add(CONJUNCTION)
            if ("interjection" in clean || "আবেগসূচক" in clean || "تعجب" in clean || "ندا" in clean) found.add(INTERJECTION)
            if ("idiom" in clean || "phrase" in clean || "বাগধারা" in clean || "محاورہ" in clean) found.add(IDIOM)
            if ("number" in clean || "numeral" in clean || "সংখ্যা" in clean || "عدد" in clean) found.add(NUMBER)
            return found.ifEmpty { listOf(NOUN) }
        }
    }
}

enum class DataProvenance(val badgeLabel: String, val description: String) {
    VERIFIED_LEXICON("Verified Lexicon", "Curated and verified 4-language dictionary entry"),
    ADMIN_PUBLISHED("Editorial Published", "Published and reviewed by 4 Language Dictionary editors"),
    WIKTIONARY("Wiktionary API", "Live entry retrieved from Wiktionary / Free Dictionary CC BY-SA"),
    SOURCED_TRANSLATION("Sourced Translation", "Cross-language translation matched from external translation provider"),
    AI_ASSISTED("AI-Assisted Draft", "Generated with Firebase AI Logic — verify with a human reference")
}

data class DictionarySense(
    val partOfSpeech: String,
    val englishPos: String,
    val banglaPos: String,
    val arabicPos: String,
    val urduPos: String,
    val englishDefinition: String,
    val banglaDefinition: String = "",
    val arabicDefinition: String = "",
    val urduDefinition: String = "",
    val exampleEnglish: String = "",
    val exampleBangla: String = "",
    val exampleArabic: String = "",
    val exampleUrdu: String = "",
    val contextTag: String = ""
) {
    companion object {
        fun parseList(json: String): List<DictionarySense> {
            if (json.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(json)
                (0 until arr.length()).mapNotNull { idx ->
                    val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                    DictionarySense(
                        partOfSpeech = obj.optString("partOfSpeech", "noun"),
                        englishPos = obj.optString("englishPos", obj.optString("partOfSpeech", "Noun")),
                        banglaPos = obj.optString("banglaPos", ""),
                        arabicPos = obj.optString("arabicPos", ""),
                        urduPos = obj.optString("urduPos", ""),
                        englishDefinition = obj.optString("englishDefinition", ""),
                        banglaDefinition = obj.optString("banglaDefinition", ""),
                        arabicDefinition = obj.optString("arabicDefinition", ""),
                        urduDefinition = obj.optString("urduDefinition", ""),
                        exampleEnglish = obj.optString("exampleEnglish", ""),
                        exampleBangla = obj.optString("exampleBangla", ""),
                        exampleArabic = obj.optString("exampleArabic", ""),
                        exampleUrdu = obj.optString("exampleUrdu", ""),
                        contextTag = obj.optString("contextTag", "")
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun serializeList(senses: List<DictionarySense>): String {
            val arr = JSONArray()
            senses.forEach { s ->
                arr.put(
                    JSONObject().apply {
                        put("partOfSpeech", s.partOfSpeech)
                        put("englishPos", s.englishPos)
                        put("banglaPos", s.banglaPos)
                        put("arabicPos", s.arabicPos)
                        put("urduPos", s.urduPos)
                        put("englishDefinition", s.englishDefinition)
                        put("banglaDefinition", s.banglaDefinition)
                        put("arabicDefinition", s.arabicDefinition)
                        put("urduDefinition", s.urduDefinition)
                        put("exampleEnglish", s.exampleEnglish)
                        put("exampleBangla", s.exampleBangla)
                        put("exampleArabic", s.exampleArabic)
                        put("exampleUrdu", s.exampleUrdu)
                        put("contextTag", s.contextTag)
                    }
                )
            }
            return arr.toString()
        }
    }
}

object TextNormalizer {
    private val ARABIC_DIACRITICS = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val PUNCTUATION = Regex("[\\p{Punct}،؛؟।]+")

    fun normalizeForSearch(raw: String): String {
        if (raw.isBlank()) return ""
        val nfc = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
        val noDiacritics = ARABIC_DIACRITICS.replace(nfc, "")
        return noDiacritics
            // Arabic & Urdu normalization
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ی', 'ي')
            .replace('ک', 'ك')
            .replace('ہ', 'ه')
            .replace('ة', 'ه')
            // Bangla variant conjunct / diacritic normalization
            .replace("য়", "য")
            .replace("\u09DF", "য")
            .replace("ড়", "ড")
            .replace("\u09DC", "ড")
            .replace("ঢ়", "ঢ")
            .replace("\u09DD", "ঢ")
            .replace(PUNCTUATION, " ")
            .replace(Regex("\\s+"), " ")
            .lowercase()
            .trim()
    }

    fun levenshteinDistance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(
                    curr[j - 1] + 1,
                    prev[j] + 1,
                    prev[j - 1] + cost
                )
            }
            for (j in 0..b.length) prev[j] = curr[j]
        }
        return prev[b.length]
    }

    fun isFuzzyMatch(query: String, candidate: String): Boolean {
        val q = normalizeForSearch(query)
        val c = normalizeForSearch(candidate)
        if (q.isEmpty() || c.isEmpty()) return false
        if (c.contains(q)) return true
        val tokens = c.split(" ", "/")
        val maxDist = if (q.length >= 6) 2 else 1
        return tokens.any { token ->
            token.isNotEmpty() && kotlin.math.abs(token.length - q.length) <= maxDist &&
                levenshteinDistance(q, token) <= maxDist
        }
    }
}

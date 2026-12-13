package com.example

import com.example.core.common.DataProvenance
import com.example.core.common.GrammaticalCategory
import com.example.core.common.LanguagePair
import com.example.core.common.TextNormalizer
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.LexiconPackCatalog
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.detectTextLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EduLingoLogicTest {

    @Test
    fun textNormalizer_stripsArabicDiacriticsAndVariantLetters() {
        val withTashkeel = "شَمْس"
        val plain = "شمس"
        assertEquals(TextNormalizer.normalizeForSearch(plain), TextNormalizer.normalizeForSearch(withTashkeel))

        val alifHamza = "أَحْمَد إِسْلَام آدَم"
        val plainAlif = "احمد اسلام ادم"
        assertEquals(TextNormalizer.normalizeForSearch(plainAlif), TextNormalizer.normalizeForSearch(alifHamza))

        // Urdu kaf / yeh / heh folding
        val urdu = "کتاب سلامتی"
        val arabicForm = "كتاب سلامتي"
        assertEquals(TextNormalizer.normalizeForSearch(arabicForm), TextNormalizer.normalizeForSearch(urdu))
    }

    @Test
    fun textNormalizer_levenshteinAndFuzzyMatch_handlesTypos() {
        assertEquals(0, TextNormalizer.levenshteinDistance("peace", "peace"))
        assertEquals(1, TextNormalizer.levenshteinDistance("peace", "pease"))
        assertTrue(TextNormalizer.isFuzzyMatch("pease", "Peace"))
        assertTrue(TextNormalizer.isFuzzyMatch("knowlege", "Knowledge"))
        assertFalse(TextNormalizer.isFuzzyMatch("xyz", "Peace"))
    }

    @Test
    fun grammaticalCategory_mapsAllFourLanguages() {
        val verbCats = GrammaticalCategory.fromRaw("Verb / ক্রিয়া / فعل")
        assertTrue(verbCats.contains(GrammaticalCategory.VERB))
        assertEquals("Verb", GrammaticalCategory.VERB.labelFor(AppLanguage.ENGLISH))
        assertEquals("ক্রিয়া", GrammaticalCategory.VERB.labelFor(AppLanguage.BANGLA))
        assertEquals("فعل", GrammaticalCategory.VERB.labelFor(AppLanguage.ARABIC))
        assertEquals("فعل", GrammaticalCategory.VERB.labelFor(AppLanguage.URDU))

        val fallback = GrammaticalCategory.fromRaw("")
        assertEquals(listOf(GrammaticalCategory.NOUN), fallback)
    }

    @Test
    fun languageDetection_identifiesBanglaEnglishArabic() {
        assertEquals(AppLanguage.ENGLISH, detectTextLanguage("Knowledge"))
        assertEquals(AppLanguage.BANGLA, detectTextLanguage("সূর্য"))
        assertEquals(AppLanguage.ARABIC, detectTextLanguage("شَمْس"))
    }

    @Test
    fun languagePair_buildsAllTwelveDirectionalCombinations() {
        val pairs = LanguagePair.allTwelvePairs()
        assertEquals(12, pairs.size)
        assertTrue(pairs.all { it.source != it.target })
        assertEquals(12, pairs.map { it.id }.distinct().size)
    }

    @Test
    fun lexiconPackCatalog_providesDistinctPackBundlesAndCorePos() {
        val packs = LexiconPackCatalog.defaultLanguagePacks()
        assertTrue(packs.any { it.packId == "bn" && it.status == "DOWNLOADED" })
        assertTrue(packs.any { it.packId == "full_4lang" && it.packType == "FULL_BUNDLE" })

        val enBnEntries = LexiconPackCatalog.entriesForPack("en_bn")
        assertTrue(enBnEntries.isNotEmpty())
        assertTrue(enBnEntries.all { it.normalizedSearchIndex.isNotBlank() })
        assertTrue(enBnEntries.any { it.englishWord == "Sun" && it.arabicRoot == "ش-م-س" })
    }

    @Test
    fun dictionaryEntry_posLabelAndProvenanceFallbackSafely() {
        val entry = DictionaryEntryEntity(
            id = "test_1",
            englishWord = "Compassion",
            banglaWord = "করুণা",
            arabicWord = "رَحْمَة",
            urduWord = "رحم",
            englishIpa = "",
            banglaTranslit = "",
            arabicTranslit = "",
            urduTranslit = "",
            partOfSpeech = "Noun",
            englishDefinition = "Kindness",
            banglaDefinition = "",
            arabicDefinition = "",
            urduDefinition = "",
            exampleEnglish = "",
            exampleBangla = "",
            exampleArabic = "",
            exampleUrdu = "",
            synonymsCsv = "",
            antonymsCsv = "",
            etymology = "",
            grammarNote = "",
            usageLabel = "",
            category = "Values",
            difficulty = "Beginner",
            provenance = DataProvenance.ADMIN_PUBLISHED.name
        )

        assertEquals(DataProvenance.ADMIN_PUBLISHED, entry.provenanceEnum())
        assertEquals("Noun", entry.posLabelFor(AppLanguage.ENGLISH))
        assertEquals("বিশেষ্য", entry.posLabelFor(AppLanguage.BANGLA))
        assertEquals("اسم", entry.posLabelFor(AppLanguage.ARABIC))
        assertEquals("اسم", entry.posLabelFor(AppLanguage.URDU))
    }
}

package com.example.core.database

import com.example.core.common.DataProvenance
import com.example.core.common.DictionarySense

object LexiconPackCatalog {

    fun defaultLanguagePacks(): List<LanguagePackEntity> = listOf(
        LanguagePackEntity(
            packId = "bn",
            languageCode = "bn",
            title = "Bangla Core Pack (বাংলা)",
            description = "Core Bangla lexicon, grammatical classifications (বিশেষ্য/ক্রিয়া/বিশেষণ), and conjunct forms.",
            entryCount = 24,
            sizeMb = 1.8f,
            status = "DOWNLOADED",
            progress = 1f,
            version = 2,
            installedVersion = 2,
            packType = "DICTIONARY"
        ),
        LanguagePackEntity(
            packId = "en",
            languageCode = "en",
            title = "English Core Pack",
            description = "Oxford-style definitions, IPA phonetics, multi-sense classifications, and example sentences.",
            entryCount = 24,
            sizeMb = 1.6f,
            status = "DOWNLOADED",
            progress = 1f,
            version = 2,
            installedVersion = 2,
            packType = "DICTIONARY"
        ),
        LanguagePackEntity(
            packId = "en_bn",
            languageCode = "bn",
            title = "English–Bangla Bidirectional Pack",
            description = "Essential everyday, academic, and verb pairs between English and Bangla.",
            entryCount = 18,
            sizeMb = 1.4f,
            status = "NOT_DOWNLOADED",
            progress = 0f,
            version = 1,
            installedVersion = 0,
            packType = "DICTIONARY"
        ),
        LanguagePackEntity(
            packId = "ar_bn",
            languageCode = "ar",
            title = "Arabic–Bangla Morphological Pack (العربية)",
            description = "Arabic roots, gender, broken plurals, diacritic forms & Bangla equivalents.",
            entryCount = 18,
            sizeMb = 1.7f,
            status = "NOT_DOWNLOADED",
            progress = 0f,
            version = 1,
            installedVersion = 0,
            packType = "DICTIONARY"
        ),
        LanguagePackEntity(
            packId = "ur_en",
            languageCode = "ur",
            title = "Urdu–English Nastaliq Pack (اردو)",
            description = "Urdu Nastaliq vocabulary, gender forms, postpositions, and English meanings.",
            entryCount = 18,
            sizeMb = 1.5f,
            status = "NOT_DOWNLOADED",
            progress = 0f,
            version = 1,
            installedVersion = 0,
            packType = "DICTIONARY"
        ),
        LanguagePackEntity(
            packId = "full_4lang",
            languageCode = "all",
            title = "Complete 4-Language Bundle",
            description = "All verified Bangla, English, Arabic, and Urdu packs plus offline lessons.",
            entryCount = 54,
            sizeMb = 4.6f,
            status = "NOT_DOWNLOADED",
            progress = 0f,
            version = 1,
            installedVersion = 0,
            packType = "FULL_BUNDLE"
        )
    )

    fun entriesForPack(packId: String): List<DictionaryEntryEntity> {
        val enBn = listOf(
            DictionaryEntryEntity(
                id = "sun_noun",
                englishWord = "Sun",
                banglaWord = "সূর্য",
                arabicWord = "شَمْس",
                urduWord = "سورج",
                englishIpa = "/sʌn/",
                banglaTranslit = "Shurjo",
                arabicTranslit = "Shams",
                urduTranslit = "Sūraj",
                partOfSpeech = "Noun",
                posBangla = "বিশেষ্য",
                posArabic = "اسم",
                posUrdu = "اسم",
                englishDefinition = "The star around which the Earth orbits, providing light and warmth.",
                banglaDefinition = "পৃথিবীর নিকটতম নক্ষত্র যা আলো ও তাপ দেয়।",
                arabicDefinition = "النجم الذي تدور حوله الأرض ويمنحها الضوء والحرارة.",
                urduDefinition = "وہ ستارہ جس کے گرد زمین گھومتی ہے اور جو روشنی و حرارت دیتا ہے۔",
                exampleEnglish = "The morning sun rises in the east.",
                exampleBangla = "সকালের সূর্য পূর্ব দিকে ওঠে।",
                exampleArabic = "تشرق الشمس صباحاً من الشرق.",
                exampleUrdu = "صبح کا سورج مشرق سے نکلتا ہے۔",
                synonymsCsv = "star, daylight",
                antonymsCsv = "moon, night",
                etymology = "Old English sunne.",
                grammarNote = "Arabic 'shams' is grammatically feminine without a tāʾ marbūṭa ending.",
                usageLabel = "Everyday",
                category = "Nature",
                difficulty = "Beginner",
                arabicRoot = "ش-م-س",
                arabicGender = "Feminine (مؤنث)",
                urduGender = "Masculine (مذکر)",
                pluralForm = "suns / شموس",
                singularForm = "sun / شمس",
                relatedWordsCsv = "sunlight, sunrise, solar",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "moon_noun",
                englishWord = "Moon",
                banglaWord = "চাঁদ",
                arabicWord = "قَمَر",
                urduWord = "چاند",
                englishIpa = "/muːn/",
                banglaTranslit = "Chānd",
                arabicTranslit = "Qamar",
                urduTranslit = "Chānd",
                partOfSpeech = "Noun",
                posBangla = "বিশেষ্য",
                posArabic = "اسم",
                posUrdu = "اسم",
                englishDefinition = "The natural satellite of the Earth, visible by reflected sunlight.",
                banglaDefinition = "পৃথিবীর একমাত্র প্রাকৃতিক উপগ্রহ।",
                arabicDefinition = "الجرم السماوي الذي يدور حول الأرض ويعكس ضوء الشمس.",
                urduDefinition = "زمین کا قدرتی سیارہ جو رات کو چمکتا ہے۔",
                exampleEnglish = "The full moon brightened the sky.",
                exampleBangla = "পূর্ণিমার চাঁদ আকাশ আলোকিত করেছে।",
                exampleArabic = "أنار القمرُ السماءَ ليلاً.",
                exampleUrdu = "چودھویں کے چاند نے آسمان روشن کر دیا۔",
                synonymsCsv = "crescent, satellite",
                antonymsCsv = "sun",
                etymology = "Old English mōna.",
                grammarNote = "Arabic 'qamar' is masculine; plural 'aqmār' (أقمار).",
                usageLabel = "Everyday",
                category = "Nature",
                difficulty = "Beginner",
                arabicRoot = "ق-م-ر",
                arabicGender = "Masculine (مذكر)",
                urduGender = "Masculine (مذکر)",
                pluralForm = "moons / أقمار",
                singularForm = "moon / قمر",
                relatedWordsCsv = "crescent, lunar, moonlight",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "write_verb",
                englishWord = "Write",
                banglaWord = "লেখা",
                arabicWord = "يَكْتُبُ",
                urduWord = "لکھنا",
                englishIpa = "/raɪt/",
                banglaTranslit = "Lekha",
                arabicTranslit = "Yaktubu",
                urduTranslit = "Likhnā",
                partOfSpeech = "Verb",
                posBangla = "ক্রিয়া",
                posArabic = "فعل",
                posUrdu = "فعل",
                englishDefinition = "To mark letters, words, or symbols on a surface or compose text.",
                banglaDefinition = "কাগজ বা পর্দায় অক্ষর বা শব্দ অঙ্কন করা; রচনা করা।",
                arabicDefinition = "تدوين الحروف والكلمات على الورق أو تأليف نص.",
                urduDefinition = "کاغذ یا اسکرین پر حروف اور الفاظ تحریر کرنا۔",
                exampleEnglish = "Please write your answer clearly.",
                exampleBangla = "দয়া করে তোমার উত্তরটি স্পষ্টভাবে লেখো।",
                exampleArabic = "من فضلك اكتب إجابتك بوضوح.",
                exampleUrdu = "براہِ کرم اپنا جواب واضح لکھیں۔",
                synonymsCsv = "compose, record, inscribe",
                antonymsCsv = "erase, delete",
                etymology = "Old English wrītan (to scratch, draw, write).",
                grammarNote = "English irregular forms: write / wrote / written. Arabic root K-T-B generates kitāb (book) & maktaba (library).",
                usageLabel = "Everyday",
                category = "Grammar",
                difficulty = "Beginner",
                arabicRoot = "ك-ت-ب",
                wordFormsCsv = "write, writes, wrote, written, writing",
                verbConjugationsJson = "Past: wrote / كَتَبَ / لکھا | Present: write / يَكْتُبُ / لکھتا ہے | Future: will write / سَيَكْتُبُ / لکھے گا",
                relatedWordsCsv = "writer, writing, book, letter",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "honest_adj",
                englishWord = "Honest",
                banglaWord = "সৎ",
                arabicWord = "صَادِق / أَمِين",
                urduWord = "ایماندار / سچا",
                englishIpa = "/ˈɒnɪst/",
                banglaTranslit = "Shot",
                arabicTranslit = "Ṣādiq / Amīn",
                urduTranslit = "Īmāndār / Sachā",
                partOfSpeech = "Adjective",
                posBangla = "বিশেষণ",
                posArabic = "صفة",
                posUrdu = "صفت",
                englishDefinition = "Free of deceit; truthful, sincere, and morally upright.",
                banglaDefinition = "সত্যবাদী, বিশ্বস্ত এবং প্রতারণামুক্ত।",
                arabicDefinition = "يتصف بالصدق والأمانة والاستقامة.",
                urduDefinition = "جو سچ بولے اور امانت داری سے کام لے۔",
                exampleEnglish = "An honest merchant earns lasting trust.",
                exampleBangla = "একজন সৎ ব্যবসায়ী স্থায়ী বিশ্বাস অর্জন করেন।",
                exampleArabic = "التاجر الصادق يكسب ثقة الناس.",
                exampleUrdu = "ایماندار تاجر سب کا اعتماد جیت لیتا ہے۔",
                synonymsCsv = "truthful, sincere, trustworthy",
                antonymsCsv = "dishonest, deceitful",
                etymology = "Old French honeste, from Latin honestus.",
                grammarNote = "Arabic 'ṣādiq' (m.) becomes 'ṣādiqa' (f.). Urdu 'sachā' inflects to 'sachī' (f.).",
                usageLabel = "Formal & Everyday",
                category = "Academic",
                difficulty = "Intermediate",
                arabicRoot = "ص-د-ق",
                arabicGender = "Masculine / Feminine inflected",
                urduGender = "Inflects (-ā / -ī)",
                relatedWordsCsv = "honesty, truth, trust",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "quickly_adv",
                englishWord = "Quickly",
                banglaWord = "দ্রুত",
                arabicWord = "بِسُرْعَة",
                urduWord = "تیزی سے / جلدی",
                englishIpa = "/ˈkwɪkli/",
                banglaTranslit = "Druto",
                arabicTranslit = "Bi-surʿa",
                urduTranslit = "Tezī se / Jaldī",
                partOfSpeech = "Adverb",
                posBangla = "ক্রিয়া বিশেষণ",
                posArabic = "ظرف / حال",
                posUrdu = "متعلقِ فعل",
                englishDefinition = "At a fast speed; rapidly or without delay.",
                banglaDefinition = "অল্প সময়ে বা ক্ষিপ্রতার সাথে।",
                arabicDefinition = "على نحوٍ سريعٍ ودون تأخير.",
                urduDefinition = "تیز رفتاری کے ساتھ اور بغیر دیر کیے۔",
                exampleEnglish = "She learned the script quickly.",
                exampleBangla = "সে দ্রুত বর্ণমালা শিখে নিয়েছে।",
                exampleArabic = "تعلّمت الخط بسرعة.",
                exampleUrdu = "اس نے رسم الخط جلدی سیکھ لیا۔",
                synonymsCsv = "rapidly, swiftly, promptly",
                antonymsCsv = "slowly, gradually",
                etymology = "Old English cwic (alive, nimble) + -ly.",
                grammarNote = "Arabic often forms adverbs using preposition 'bi-' + abstract noun (bi-surʿa = with speed).",
                usageLabel = "Everyday",
                category = "Grammar",
                difficulty = "Beginner",
                arabicRoot = "س-ر-ع",
                relatedWordsCsv = "quick, speed, swift",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            )
        )

        val arBn = listOf(
            DictionaryEntryEntity(
                id = "compassion_noun",
                englishWord = "Compassion",
                banglaWord = "করুণা / দয়া",
                arabicWord = "رَحْمَة",
                urduWord = "رحم دلی / شفقت",
                englishIpa = "/kəmˈpæʃən/",
                banglaTranslit = "Koruna / Doya",
                arabicTranslit = "Raḥma",
                urduTranslit = "Raḥm-dilī / Shafaqat",
                partOfSpeech = "Noun",
                posBangla = "বিশেষ্য",
                posArabic = "اسم",
                posUrdu = "اسم",
                englishDefinition = "Sympathetic pity and concern for the sufferings or misfortunes of others.",
                banglaDefinition = "অন্যের দুঃখ-কষ্টের প্রতি গভীর সহানুভূতি ও মমতা।",
                arabicDefinition = "رقّة القلب والعطف على الآخرين ومساعدتهم.",
                urduDefinition = "دوسروں کے دکھ درد کا احساس اور نرمی کا برتاؤ۔",
                exampleEnglish = "Speak with compassion and wisdom.",
                exampleBangla = "করুণা ও প্রজ্ঞার সাথে কথা বলুন।",
                exampleArabic = "تحدّث برحمة وحكمة.",
                exampleUrdu = "شفقت اور دانائی کے ساتھ بات کریں۔",
                synonymsCsv = "mercy, empathy, kindness",
                antonymsCsv = "cruelty, indifference",
                etymology = "Late Latin compassiō (suffering together).",
                grammarNote = "Arabic 'raḥma' stems from root R-Ḥ-M (mercy, kinship) and is feminine (ends in tāʾ marbūṭa).",
                usageLabel = "Formal & Literary",
                category = "Communication",
                difficulty = "Intermediate",
                arabicRoot = "ر-ح-م",
                arabicGender = "Feminine (مؤنث)",
                urduGender = "Feminine (مؤنث)",
                relatedWordsCsv = "merciful, empathy, kindness",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "with_prep",
                englishWord = "With",
                banglaWord = "সাথে / দ্বারা",
                arabicWord = "مَعَ / بِـ",
                urduWord = "کے ساتھ",
                englishIpa = "/wɪð/",
                banglaTranslit = "Shathe / Dara",
                arabicTranslit = "Maʿa / Bi-",
                urduTranslit = "Ke sāth",
                partOfSpeech = "Preposition",
                posBangla = "পদান্বয়ী অব্যয়",
                posArabic = "حرف جر",
                posUrdu = "حرفِ جار",
                englishDefinition = "Accompanied by another person or thing; using as an instrument.",
                banglaDefinition = "সঙ্গী হয়ে বা কোনো উপকরণের সাহায্যে।",
                arabicDefinition = "أداة تدل على المصاحبة أو الاستعانة.",
                urduDefinition = "رفاقت یا کسی وسیلے کو ظاہر کرنے والا لفظ۔",
                exampleEnglish = "Study with patience.",
                exampleBangla = "ধৈর্যের সাথে অধ্যয়ন করো।",
                exampleArabic = "ادرس مع الصبر.",
                exampleUrdu = "صبر کے ساتھ مطالعہ کریں۔",
                synonymsCsv = "alongside, by means of",
                antonymsCsv = "without",
                etymology = "Old English wiþ.",
                grammarNote = "Arabic uses 'maʿa' for accompaniment and prefixed 'bi-' for instrumentality; Bangla & Urdu use postpositions after the noun.",
                usageLabel = "Everyday",
                category = "Grammar",
                difficulty = "Beginner",
                relatedWordsCsv = "within, without, together",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "and_conj",
                englishWord = "And",
                banglaWord = "এবং / ও",
                arabicWord = "وَ",
                urduWord = "اور",
                englishIpa = "/ænd/",
                banglaTranslit = "Ebong / O",
                arabicTranslit = "Wa",
                urduTranslit = "Aur",
                partOfSpeech = "Conjunction",
                posBangla = "সংযোজক অব্যয়",
                posArabic = "حرف عطف",
                posUrdu = "حرفِ عطف",
                englishDefinition = "Used to connect words of the same part of speech, clauses, or sentences.",
                banglaDefinition = "দুটি শব্দ বা বাক্যাংশকে সংযুক্ত করার অব্যয়।",
                arabicDefinition = "حرف يربط بين الكلمات أو الجمل للمشاركة.",
                urduDefinition = "دو الفاظ یا جملوں کو آپس میں ملانے والا لفظ۔",
                exampleEnglish = "Read and write daily.",
                exampleBangla = "প্রতিদিন পড়ো এবং লেখো।",
                exampleArabic = "اقرأ واكتب كل يوم.",
                exampleUrdu = "روزانہ پڑھیں اور لکھیں۔",
                synonymsCsv = "plus, also",
                antonymsCsv = "but, or",
                etymology = "Old English and.",
                grammarNote = "Arabic 'wa-' (وَ) attaches directly to the beginning of the following word with no space.",
                usageLabel = "Everyday",
                category = "Grammar",
                difficulty = "Beginner",
                relatedWordsCsv = "also, moreover",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            )
        )

        val urEn = listOf(
            DictionaryEntryEntity(
                id = "they_pronoun",
                englishWord = "We",
                banglaWord = "আমরা",
                arabicWord = "نَحْنُ",
                urduWord = "ہم",
                englishIpa = "/wiː/",
                banglaTranslit = "Amra",
                arabicTranslit = "Naḥnu",
                urduTranslit = "Ham",
                partOfSpeech = "Pronoun",
                posBangla = "সর্বনাম",
                posArabic = "ضمير",
                posUrdu = "ضمیر",
                englishDefinition = "Used by a speaker to refer to himself or herself and one or more other people.",
                banglaDefinition = "বক্তা ও তাঁর সঙ্গীদের নির্দেশক উত্তম পুরুষ বহুবচন সর্বনাম।",
                arabicDefinition = "ضمير رفع منفصل للمتكلمين الجمع.",
                urduDefinition = "متکلم جمع کے لیے استعمال ہونے والا ضمیر۔",
                exampleEnglish = "We learn four languages together.",
                exampleBangla = "আমরা একসাথে চারটি ভাষা শিখি।",
                exampleArabic = "نحن نتعلّم أربع لغات معاً.",
                exampleUrdu = "ہم مل کر چار زبانیں سیکھتے ہیں۔",
                synonymsCsv = "ourselves",
                antonymsCsv = "they",
                etymology = "Old English wē.",
                grammarNote = "Arabic 'naḥnu' is a detached subject pronoun used for both masculine and feminine plural.",
                usageLabel = "Everyday",
                category = "Grammar",
                difficulty = "Beginner",
                relatedWordsCsv = "us, our, ours",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            ),
            DictionaryEntryEntity(
                id = "heart_noun",
                englishWord = "Heart",
                banglaWord = "হৃদয় / মন",
                arabicWord = "قَلْب",
                urduWord = "دل",
                englishIpa = "/hɑːrt/",
                banglaTranslit = "Hridoy / Mon",
                arabicTranslit = "Qalb",
                urduTranslit = "Dil",
                partOfSpeech = "Noun",
                posBangla = "বিশেষ্য",
                posArabic = "اسم",
                posUrdu = "اسم",
                englishDefinition = "The muscular organ that pumps blood; the center of emotion and affection.",
                banglaDefinition = "হৃৎপিণ্ড; অনুভূতি ও ভালোবাসার কেন্দ্রস্থল।",
                arabicDefinition = "العضو الذي يضخ الدم؛ موضع المشاعر والعاطفة.",
                urduDefinition = "جسم میں خون پمپ کرنے والا عضو؛ جذبات اور محبت کا مرکز۔",
                exampleEnglish = "Learn every language from the heart.",
                exampleBangla = "প্রতিটি ভাষা হৃদয় থেকে শেখো।",
                exampleArabic = "تعلّم كل لغة من القلب.",
                exampleUrdu = "ہر زبان دل سے سیکھیں۔",
                synonymsCsv = "soul, spirit, core",
                antonymsCsv = "apathy",
                etymology = "Old English heorte.",
                grammarNote = "Arabic broken plural: 'qulūb' (قلوب). Urdu 'dil' is masculine.",
                usageLabel = "Everyday & Poetic",
                category = "Family",
                difficulty = "Beginner",
                arabicRoot = "ق-ل-ب",
                arabicGender = "Masculine (مذكر)",
                urduGender = "Masculine (مذکر)",
                pluralForm = "hearts / قلوب",
                singularForm = "heart / قلب",
                relatedWordsCsv = "heartfelt, courage, affection",
                packId = packId,
                provenance = DataProvenance.VERIFIED_LEXICON.name
            )
        )

        val selected = when (packId) {
            "en_bn" -> enBn
            "ar_bn" -> arBn
            "ur_en" -> urEn
            "full_4lang" -> enBn + arBn + urEn
            else -> enBn.take(3)
        }
        return selected.map { it.withComputedSearchIndex() }
    }

    fun enrichCoreEntry(entry: DictionaryEntryEntity): DictionaryEntryEntity {
        val multiSenses = when (entry.id) {
            "book_noun" -> listOf(
                DictionarySense(
                    partOfSpeech = "Noun",
                    englishPos = "Noun",
                    banglaPos = "বিশেষ্য",
                    arabicPos = "اسم",
                    urduPos = "اسم",
                    englishDefinition = entry.englishDefinition,
                    banglaDefinition = entry.banglaDefinition,
                    arabicDefinition = entry.arabicDefinition,
                    urduDefinition = entry.urduDefinition,
                    exampleEnglish = entry.exampleEnglish,
                    exampleBangla = entry.exampleBangla,
                    exampleArabic = entry.exampleArabic,
                    exampleUrdu = entry.exampleUrdu,
                    contextTag = "Reading & Study"
                ),
                DictionarySense(
                    partOfSpeech = "Verb",
                    englishPos = "Verb",
                    banglaPos = "ক্রিয়া",
                    arabicPos = "فعل",
                    urduPos = "فعل",
                    englishDefinition = "To reserve or arrange accommodations, tickets, or a seat in advance.",
                    banglaDefinition = "আগে থেকে টিকিট বা আসন সংরক্ষণ করা।",
                    arabicDefinition = "حجز تذكرة أو مقعد مسبقاً (يَحْجِزُ).",
                    urduDefinition = "پیشگی نشست یا ٹکٹ محفوظ کرنا (بُک کرنا).",
                    exampleEnglish = "We should book our flight early.",
                    exampleBangla = "আমাদের আগে থেকেই ফ্লাইটের টিকিট বুক করা উচিত।",
                    exampleArabic = "ينبغي أن نحجز رحلتنا مبكراً.",
                    exampleUrdu = "ہمیں اپنی پرواز کی بکنگ پہلے کر لینی چاہیے۔",
                    contextTag = "Travel Reservation"
                )
            )
            "light_noun" -> listOf(
                DictionarySense(
                    partOfSpeech = "Noun",
                    englishPos = "Noun",
                    banglaPos = "বিশেষ্য",
                    arabicPos = "اسم",
                    urduPos = "اسم",
                    englishDefinition = entry.englishDefinition,
                    banglaDefinition = entry.banglaDefinition,
                    arabicDefinition = entry.arabicDefinition,
                    urduDefinition = entry.urduDefinition,
                    exampleEnglish = entry.exampleEnglish,
                    exampleBangla = entry.exampleBangla,
                    exampleArabic = entry.exampleArabic,
                    exampleUrdu = entry.exampleUrdu,
                    contextTag = "Illumination"
                ),
                DictionarySense(
                    partOfSpeech = "Adjective",
                    englishPos = "Adjective",
                    banglaPos = "বিশেষণ",
                    arabicPos = "صفة",
                    urduPos = "صفت",
                    englishDefinition = "Of little weight; not heavy (Bangla: হালকা; Arabic: خَفِيف; Urdu: ہلکا).",
                    banglaDefinition = "ওজনে কম; ভারী নয় এমন।",
                    arabicDefinition = "قليل الوزن وسهل الحمل (خفيف).",
                    urduDefinition = "کم وزن والا؛ بھاری نہ ہونا۔",
                    exampleEnglish = "Carry a light bag when traveling.",
                    exampleBangla = "ভ্রমণের সময় একটি হালকা ব্যাগ সাথে নিন।",
                    exampleArabic = "احمل حقيبة خفيفة أثناء السفر.",
                    exampleUrdu = "سفر کے دوران ہلکا بیگ ساتھ رکھیں۔",
                    contextTag = "Weight"
                )
            )
            else -> emptyList()
        }

        val plural = when (entry.id) {
            "apple_food" -> "apples / تُفّاح / سیب"
            "book_noun" -> "books / كُتُب / کتابیں"
            "house_home" -> "homes / بُيُوت / گھر"
            "friend_noun" -> "friends / أَصْدِقَاء / دوست"
            "question_noun" -> "questions / أَسْئِلَة / سوالات"
            else -> entry.pluralForm
        }
        val singular = when (entry.id) {
            "apple_food" -> "apple / تُفَّاحَة / سیب"
            "book_noun" -> "book / كِتَاب / کتاب"
            "house_home" -> "home / بَيْت / گھر"
            else -> entry.singularForm
        }
        val arRoot = when (entry.id) {
            "peace_greeting" -> "س-ل-م"
            "book_noun" -> "ك-ت-ب"
            "knowledge_noun" -> "ع-ل-م"
            "friend_noun" -> "ص-د-ق"
            "teacher_noun" -> "ع-ل-م"
            "airport_noun" -> "ط-ي-ر"
            "question_noun" -> "س-أ-ل"
            "journey_noun" -> "ر-ح-ل"
            else -> entry.arabicRoot
        }
        val arGender = when (entry.id) {
            "apple_food" -> "Feminine singular (تُفَّاحَة)"
            "mother_noun" -> "Feminine (مؤنث)"
            "father_noun", "book_noun", "pen_noun", "water_noun" -> "Masculine (مذكر)"
            else -> entry.arabicGender
        }
        val urGender = when (entry.id) {
            "book_noun", "bread_food", "mother_noun", "light_noun" -> "Feminine (مؤنث)"
            "apple_food", "water_noun", "house_home", "pen_noun", "friend_noun" -> "Masculine (مذکر)"
            else -> entry.urduGender
        }

        val posFormatted = entry.partOfSpeech.split("/").joinToString(" / ") { part ->
            com.example.core.common.GrammaticalCategory.fromRaw(part).first().english
        }
        val posBn = com.example.core.common.GrammaticalCategory.fromRaw(entry.partOfSpeech)
            .joinToString(" / ") { it.bangla }
        val posAr = com.example.core.common.GrammaticalCategory.fromRaw(entry.partOfSpeech)
            .joinToString(" / ") { it.arabic }
        val posUr = com.example.core.common.GrammaticalCategory.fromRaw(entry.partOfSpeech)
            .joinToString(" / ") { it.urdu }

        return entry.copy(
            partOfSpeech = posFormatted,
            posBangla = posBn,
            posArabic = posAr,
            posUrdu = posUr,
            sensesJson = if (multiSenses.isNotEmpty()) DictionarySense.serializeList(multiSenses) else entry.sensesJson,
            pluralForm = plural,
            singularForm = singular,
            arabicRoot = arRoot,
            arabicGender = arGender,
            urduGender = urGender,
            relatedWordsCsv = entry.synonymsCsv,
            provenance = DataProvenance.VERIFIED_LEXICON.name,
            isVerified = true,
            packId = "core"
        ).withComputedSearchIndex()
    }
}

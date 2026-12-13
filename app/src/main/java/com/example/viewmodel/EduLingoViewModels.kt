package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.ai.GeminiTutorRepository
import com.example.core.common.LanguagePair
import com.example.core.common.PreferencesRepository
import com.example.core.common.ProficiencyLevel
import com.example.core.common.TextNormalizer
import com.example.core.common.UiState
import com.example.core.common.UserPreferencesState
import com.example.core.database.DatabaseSeeder
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.EduLingoDatabase
import com.example.core.database.LanguagePackEntity
import com.example.core.database.LessonProgressEntity
import com.example.core.database.WordHistoryEntity
import com.example.core.firebase.CloudSyncRepository
import com.example.core.firebase.GlobalAppConfig
import com.example.core.firebase.LeaderboardEntryDoc
import com.example.core.firebase.OperationType
import com.example.core.firebase.UserProfileDoc
import com.example.core.firebase.handleFirestoreError
import com.example.core.network.AudioPronunciationManager
import com.example.core.network.ExternalDictionaryResult
import com.example.core.network.FreeDictionaryProvider
import com.example.core.network.MultilingualDictionaryEngine
import com.example.core.offline.ConnectivityObserver
import com.example.core.offline.OfflinePackRepository
import com.example.core.offline.SyncOutboxManager
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.ExerciseGenerator
import com.example.data.curriculum.ExerciseQuestion
import com.example.data.curriculum.ExerciseType
import com.example.data.curriculum.LearningLesson
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.detectTextLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class LessonCompletionSummary(
    val lessonId: String,
    val lessonTitle: String,
    val xpEarned: Int,
    val gemsEarned: Int,
    val accuracyPercent: Int,
    val timeSeconds: Int,
    val newStreak: Int,
    val isPerfect: Boolean
)

data class ActiveLessonSession(
    val sessionTitle: String,
    val lessonId: String?,
    val baseXpReward: Int,
    val pair: LanguagePair,
    val questions: List<ExerciseQuestion>,
    val currentIndex: Int = 0,
    val heartsRemaining: Int = 5,
    val correctAnswers: Int = 0,
    val totalAnswered: Int = 0,
    val consecutiveCorrect: Int = 0,
    val translationsDone: Int = 0,
    val listeningDone: Int = 0,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val answerChecked: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
    val feedbackBannerMessage: String = "",
    val pronunciationFeedback: String = "",
    val completionSummary: LessonCompletionSummary? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class EduLingoViewModel(
    private val prefsRepo: PreferencesRepository,
    private val db: EduLingoDatabase,
    private val dictionaryProvider: FreeDictionaryProvider,
    private val dictionaryEngine: MultilingualDictionaryEngine,
    private val packRepo: OfflinePackRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val outboxManager: SyncOutboxManager,
    private val cloudRepo: CloudSyncRepository,
    private val audioManager: AudioPronunciationManager,
    private val geminiRepo: GeminiTutorRepository
) : ViewModel() {

    private val dictDao = db.dictionaryDao()
    private val progressDao = db.progressDao()

    val prefsState: StateFlow<UserPreferencesState> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesState())

    val isOnline: StateFlow<Boolean> = connectivityObserver.isOnline

    val pendingSyncCount: StateFlow<Int> = outboxManager.pendingCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _globalAppConfig = MutableStateFlow(GlobalAppConfig())
    val globalAppConfig: StateFlow<GlobalAppConfig> = _globalAppConfig.asStateFlow()

    val allEntries: StateFlow<List<DictionaryEntryEntity>> = dictDao.observeAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedEntries: StateFlow<List<DictionaryEntryEntity>> = dictDao.observeSavedEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val revisionQueue: StateFlow<List<DictionaryEntryEntity>> = dictDao.observeRevisionQueue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyEntries: StateFlow<List<WordHistoryEntity>> = dictDao.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val languagePacks: StateFlow<List<LanguagePackEntity>> = packRepo.observePacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonProgressList: StateFlow<List<LessonProgressEntity>> = progressDao.observeAllProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSearchLang = MutableStateFlow<AppLanguage?>(null)
    val selectedSearchLang: StateFlow<AppLanguage?> = _selectedSearchLang.asStateFlow()

    private val searchOutcomeFlow = combine(_searchQuery, _selectedSearchLang, allEntries) { q, explicitLang, entries ->
        val trimmed = q.trim()
        val detected = explicitLang ?: detectTextLanguage(trimmed)
        if (trimmed.isEmpty()) {
            Triple(entries, emptyList<String>(), detected)
        } else {
            val normQuery = TextNormalizer.normalizeForSearch(trimmed)
            val exactOrPrefix = mutableListOf<DictionaryEntryEntity>()
            val containsMatches = mutableListOf<DictionaryEntryEntity>()
            val fuzzyMatches = mutableListOf<DictionaryEntryEntity>()

            for (entry in entries) {
                val langWords = if (explicitLang != null) {
                    listOf(entry.wordFor(explicitLang), entry.translitOrIpaFor(explicitLang))
                } else {
                    listOf(
                        entry.englishWord, entry.banglaWord, entry.arabicWord, entry.urduWord,
                        entry.banglaTranslit, entry.arabicTranslit, entry.urduTranslit
                    )
                }
                val normWords = langWords.map { TextNormalizer.normalizeForSearch(it) }.filter { it.isNotEmpty() }
                val normDef = TextNormalizer.normalizeForSearch(
                    "${entry.englishDefinition} ${entry.banglaDefinition} ${entry.arabicDefinition} ${entry.urduDefinition} ${entry.synonymsCsv} ${entry.relatedWordsCsv} ${entry.wordFormsCsv}"
                )
                when {
                    normWords.any { it == normQuery || it.startsWith(normQuery) } -> exactOrPrefix.add(entry)
                    normWords.any { it.contains(normQuery) } || normDef.contains(normQuery) -> containsMatches.add(entry)
                    normWords.any { TextNormalizer.isFuzzyMatch(trimmed, it) } -> fuzzyMatches.add(entry)
                }
            }

            val combined = (exactOrPrefix + containsMatches + fuzzyMatches).distinctBy { it.id }
            val suggestions = if (combined.isEmpty() || fuzzyMatches.isNotEmpty()) {
                entries.map { it.wordFor(detected) }
                    .filter { it.isNotBlank() && TextNormalizer.isFuzzyMatch(trimmed, it) }
                    .distinct()
                    .take(5)
            } else emptyList()

            Triple(combined, suggestions, detected)
        }
    }

    val searchResults: StateFlow<List<DictionaryEntryEntity>> = searchOutcomeFlow
        .map { it.first }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchSuggestions: StateFlow<List<String>> = searchOutcomeFlow
        .map { it.second }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val detectedSearchLang: StateFlow<AppLanguage> = searchOutcomeFlow
        .map { it.third }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    private val _universalLookupState = MutableStateFlow<UiState<DictionaryEntryEntity?>>(UiState.Idle)
    val universalLookupState: StateFlow<UiState<DictionaryEntryEntity?>> = _universalLookupState.asStateFlow()

    private val _externalLookupState = MutableStateFlow<UiState<ExternalDictionaryResult?>>(UiState.Idle)
    val externalLookupState: StateFlow<UiState<ExternalDictionaryResult?>> = _externalLookupState.asStateFlow()

    private val _deepGrammarState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deepGrammarState: StateFlow<UiState<String>> = _deepGrammarState.asStateFlow()

    private val _searchUsageState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val searchUsageState: StateFlow<UiState<String>> = _searchUsageState.asStateFlow()

    private val _chantState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val chantState: StateFlow<UiState<String>> = _chantState.asStateFlow()

    private val _tutorMessages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome_tutor",
                isUser = false,
                text = "Marḥaban! I'm your Edu Lingo multilingual practice coach. Tap the mic or type a phrase in Bangla, English, Arabic, or Urdu to practice together."
            )
        )
    )
    val tutorMessages: StateFlow<List<TutorChatMessage>> = _tutorMessages.asStateFlow()

    private val _tutorStreaming = MutableStateFlow(false)
    val tutorStreaming: StateFlow<Boolean> = _tutorStreaming.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveLessonSession?>(null)
    val activeSession: StateFlow<ActiveLessonSession?> = _activeSession.asStateFlow()

    private val _britishEnglish = MutableStateFlow(false)
    val britishEnglish: StateFlow<Boolean> = _britishEnglish.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            DatabaseSeeder.seedIfEmpty(db)
            if (connectivityObserver.checkCurrentlyOnline()) {
                refreshRemoteCatalogAndConfig()
            }
        }
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                if (online) {
                    refreshRemoteCatalogAndConfig()
                    if (Firebase.auth.currentUser != null) {
                        outboxManager.flushPendingOps()
                    }
                }
            }
        }
    }

    private suspend fun refreshRemoteCatalogAndConfig() {
        try {
            cloudRepo.fetchAppConfig().getOrNull()?.let { _globalAppConfig.value = it }
            dictionaryEngine.syncPublishedDictionaryToLocal()
            packRepo.refreshCloudPackCatalog()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("EduLingoVM", "Remote catalog refresh skipped: ${e.message}")
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun setBritishEnglish(enabled: Boolean) {
        _britishEnglish.value = enabled
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _universalLookupState.value = UiState.Idle
    }

    fun setSearchLanguageFilter(lang: AppLanguage?) {
        _selectedSearchLang.value = lang
    }

    fun performUniversalOnlineLookup(query: String = _searchQuery.value) {
        val clean = query.trim()
        if (clean.isBlank()) return
        if (!connectivityObserver.checkCurrentlyOnline()) {
            _universalLookupState.value = UiState.Error(
                "You are offline. Showing cached offline results only — connect to search Wiktionary and live translations."
            )
            return
        }
        val sourceLang = _selectedSearchLang.value ?: detectTextLanguage(clean)
        _universalLookupState.value = UiState.Loading
        viewModelScope.launch {
            val res = dictionaryEngine.lookupUniversalOnline(clean, sourceLang)
            res.fold(
                onSuccess = { entry ->
                    if (entry != null) {
                        _universalLookupState.value = UiState.Success(entry)
                        cloudRepo.logAnalyticsEvent("universal_lookup_hit", sourceLang.code, prefsState.value.activePair.id)
                    } else {
                        _universalLookupState.value = UiState.Error(
                            "No verified definition or translation returned for \"$clean\"."
                        )
                    }
                },
                onFailure = { err ->
                    _universalLookupState.value = UiState.Error(
                        err.localizedMessage ?: "Online lookup unavailable right now."
                    )
                }
            )
        }
    }

    fun reportWordIssue(
        entryId: String,
        wordText: String,
        languageCode: String,
        reason: String
    ) {
        val cleanReason = reason.trim()
        if (cleanReason.isBlank()) {
            _toastMessage.value = "Please describe the missing translation or issue."
            return
        }
        viewModelScope.launch {
            outboxManager.enqueueWordReport(entryId, wordText, languageCode, cleanReason)
            if (Firebase.auth.currentUser == null) {
                _toastMessage.value = "Saved offline — sign in with Google in Profile to send feedback reports."
            } else if (!connectivityObserver.checkCurrentlyOnline()) {
                _toastMessage.value = "Report queued offline — it will send automatically when back online."
            } else {
                outboxManager.flushPendingOps()
                _toastMessage.value = "Feedback report submitted. Thank you!"
            }
        }
    }

    fun speak(
        text: String,
        language: AppLanguage,
        slowMode: Boolean = false,
        licensedUrl: String? = null
    ) {
        audioManager.speak(
            text = text,
            language = language,
            slowMode = slowMode,
            britishEnglish = _britishEnglish.value,
            licensedAudioUrl = licensedUrl
        )
    }

    fun completeOnboarding(
        nativeLang: AppLanguage,
        learningLang: AppLanguage,
        proficiency: ProficiencyLevel,
        reason: String,
        dailyGoalXp: Int,
        streakGoalDays: Int,
        remindersEnabled: Boolean
    ) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(
                nativeLang = nativeLang,
                learningLang = learningLang,
                proficiency = proficiency,
                reason = reason,
                dailyGoalXp = dailyGoalXp,
                streakGoalDays = streakGoalDays,
                remindersEnabled = remindersEnabled
            )
            val pair = LanguagePair(nativeLang, learningLang)
            val curriculum = CurriculumCatalog.buildCurriculum(pair)
            val toSeed = mutableListOf<LessonProgressEntity>()
            curriculum.worlds.forEachIndexed { wIdx, world ->
                world.units.forEachIndexed { uIdx, unit ->
                    unit.lessons.forEachIndexed { lIdx, lesson ->
                        val unlocked = wIdx < proficiency.unlockedWorldIndex ||
                            (wIdx == proficiency.unlockedWorldIndex && uIdx == 0 && lIdx == 0)
                        val status = if (wIdx < proficiency.unlockedWorldIndex) {
                            "COMPLETED"
                        } else if (unlocked) {
                            "AVAILABLE"
                        } else {
                            "LOCKED"
                        }
                        val key = "${pair.id}__${lesson.id}"
                        if (progressDao.getProgress(key) == null) {
                            toSeed.add(
                                LessonProgressEntity(
                                    compositeKey = key,
                                    courseId = pair.id,
                                    lessonId = lesson.id,
                                    status = status
                                )
                            )
                        }
                    }
                }
            }
            if (toSeed.isNotEmpty()) {
                progressDao.upsertAll(toSeed)
            }
            outboxManager.enqueueProfileSync()
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            prefsRepo.skipOnboarding()
        }
    }

    fun switchCourse(source: AppLanguage, target: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.switchCourse(source, target)
            outboxManager.enqueueProfileSync()
            _toastMessage.value = "Switched to ${source.englishName} → ${target.englishName}"
        }
    }

    fun recordSearchHistory(entry: DictionaryEntryEntity) {
        viewModelScope.launch {
            dictDao.upsertHistory(
                WordHistoryEntity(
                    wordId = entry.id,
                    queryText = entry.englishWord.ifBlank { entry.banglaWord.ifBlank { entry.arabicWord } }
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            dictDao.clearHistory()
        }
    }

    fun toggleSaveWord(entry: DictionaryEntryEntity, collectionName: String = entry.collectionName) {
        viewModelScope.launch {
            val nextSaved = !entry.isSaved
            dictDao.updateSavedState(entry.id, nextSaved, collectionName)
            outboxManager.enqueueSavedWord(entry.id)
            if (connectivityObserver.checkCurrentlyOnline() && Firebase.auth.currentUser != null) {
                outboxManager.flushPendingOps()
            }
            _toastMessage.value = if (nextSaved) "Saved to $collectionName" else "Removed from saved words"
        }
    }

    fun updateWordNote(wordId: String, note: String) {
        viewModelScope.launch {
            dictDao.updateUserNote(wordId, note.take(300))
            val entry = dictDao.getEntryById(wordId)
            if (entry?.isSaved == true) {
                outboxManager.enqueueSavedWord(wordId)
                if (connectivityObserver.checkCurrentlyOnline() && Firebase.auth.currentUser != null) {
                    outboxManager.flushPendingOps()
                }
            }
            _toastMessage.value = "Word note updated"
        }
    }

    fun recordWordReview(entry: DictionaryEntryEntity, remembered: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newMastery = if (remembered) (entry.masteryLevel + 1).coerceAtMost(3) else 1
            val intervalHours = when (newMastery) {
                0 -> 4L
                1 -> 12L
                2 -> 48L
                else -> 120L
            }
            val nextReview = now + intervalHours * 3600_000L
            dictDao.updateSpacedRepetition(
                id = entry.id,
                masteryLevel = newMastery,
                isDifficult = !remembered,
                nextReviewAtMillis = nextReview,
                reviewedAtMillis = now
            )
            if (remembered && entry.masteryLevel < 3 && newMastery == 3) {
                prefsRepo.incrementMasteredWords(1)
            }
            if (entry.isSaved) {
                outboxManager.enqueueSavedWord(entry.id)
            }
        }
    }

    fun lookupExternalDictionary(word: String, language: AppLanguage) {
        _externalLookupState.value = UiState.Loading
        viewModelScope.launch {
            val lookupTerm = word.trim()
            if (language != AppLanguage.ENGLISH) {
                _externalLookupState.value = UiState.Success(null)
                return@launch
            }
            val res = dictionaryProvider.lookupWord(lookupTerm, "en")
            _externalLookupState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Live lookup unavailable offline") }
            )
        }
    }

    fun clearAiInsights() {
        _deepGrammarState.value = UiState.Idle
        _searchUsageState.value = UiState.Idle
        _externalLookupState.value = UiState.Idle
        _universalLookupState.value = UiState.Idle
    }

    fun requestDeepGrammar(word: String, sourceLang: AppLanguage, targetLang: AppLanguage) {
        if (!_globalAppConfig.value.aiTutorEnabled) {
            _deepGrammarState.value = UiState.Error("AI linguistic insights are currently paused by the administrator.")
            return
        }
        aiJob?.cancel()
        _deepGrammarState.value = UiState.Loading
        aiJob = viewModelScope.launch {
            geminiRepo.streamDeepGrammarAnalysis(word, sourceLang, targetLang)
                .catch { e ->
                    if (e is CancellationException) throw e
                    _deepGrammarState.value = UiState.Error(
                        e.localizedMessage ?: "AI linguistic analysis unavailable right now."
                    )
                }
                .collectLatest { text ->
                    _deepGrammarState.value = UiState.Success(text)
                }
        }
    }

    fun requestSearchUsage(word: String, targetLang: AppLanguage) {
        if (!_globalAppConfig.value.aiTutorEnabled) {
            _searchUsageState.value = UiState.Error("AI usage insights are currently paused by the administrator.")
            return
        }
        aiJob?.cancel()
        _searchUsageState.value = UiState.Loading
        aiJob = viewModelScope.launch {
            geminiRepo.streamSearchGroundedUsage(word, targetLang)
                .catch { e ->
                    if (e is CancellationException) throw e
                    _searchUsageState.value = UiState.Error(
                        e.localizedMessage ?: "Search-grounded insights unavailable right now."
                    )
                }
                .collectLatest { text ->
                    _searchUsageState.value = UiState.Success(text)
                }
        }
    }

    fun sendTutorMessage(userText: String) {
        val clean = userText.trim()
        if (clean.isBlank() || _tutorStreaming.value) return
        if (!_globalAppConfig.value.aiTutorEnabled) {
            _toastMessage.value = "AI Tutor is temporarily disabled by the administrator."
            return
        }
        val prefs = prefsState.value
        val userMsg = TutorChatMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = clean)
        val assistantId = "a_${System.currentTimeMillis() + 1}"
        val historyContent: List<Content> = _tutorMessages.value.takeLast(8).map { msg ->
            content(role = if (msg.isUser) "user" else "model") { text(msg.text) }
        }
        _tutorMessages.update { it + userMsg + TutorChatMessage(id = assistantId, isUser = false, text = "...") }
        _tutorStreaming.value = true

        viewModelScope.launch {
            geminiRepo.streamConversationReply(
                history = historyContent,
                userMessage = clean,
                sourceLang = prefs.nativeLanguage,
                targetLang = prefs.learningLanguage
            ).catch { e ->
                if (e is CancellationException) throw e
                _tutorMessages.update { list ->
                    list.map {
                        if (it.id == assistantId) {
                            it.copy(text = "Sorry, the AI tutor could not reach the server: ${e.localizedMessage ?: "offline"}.")
                        } else it
                    }
                }
                _tutorStreaming.value = false
            }.collectLatest { streamed ->
                _tutorMessages.update { list ->
                    list.map { if (it.id == assistantId) it.copy(text = streamed) else it }
                }
            }
            _tutorStreaming.value = false
        }
    }

    fun clearTutorChat() {
        _tutorMessages.value = listOf(
            TutorChatMessage(
                id = "welcome_reset",
                isUser = false,
                text = "Fresh session ready! Say hello in ${prefsState.value.learningLanguage.englishName} to start."
            )
        )
    }

    fun generateStudyChant() {
        if (!_globalAppConfig.value.aiTutorEnabled) {
            _chantState.value = UiState.Error("AI study chant is currently paused by the administrator.")
            return
        }
        val prefs = prefsState.value
        val words = allEntries.value.take(5).map { it.wordFor(prefs.learningLanguage) }
        if (words.isEmpty()) return
        _chantState.value = UiState.Loading
        viewModelScope.launch {
            geminiRepo.streamStudyChant(words, prefs.learningLanguage)
                .catch { e ->
                    if (e is CancellationException) throw e
                    _chantState.value = UiState.Error(e.localizedMessage ?: "Unable to compose study chant.")
                }
                .collectLatest { text ->
                    _chantState.value = UiState.Success(text)
                }
        }
    }

    // --- Real Offline Pack Lifecycle ---

    fun startOrResumePack(pack: LanguagePackEntity) {
        packRepo.startOrResumePack(viewModelScope, pack) { msg ->
            _toastMessage.value = msg
        }
    }

    fun pausePack(pack: LanguagePackEntity) {
        viewModelScope.launch {
            packRepo.pausePack(pack)
            _toastMessage.value = "Paused ${pack.title}"
        }
    }

    fun cancelPack(pack: LanguagePackEntity) {
        viewModelScope.launch {
            packRepo.cancelPack(pack)
            _toastMessage.value = "Cancelled ${pack.title} download"
        }
    }

    fun removePack(pack: LanguagePackEntity) {
        viewModelScope.launch {
            val removed = packRepo.removePack(pack)
            _toastMessage.value = if (removed) {
                "Removed ${pack.title} offline bundle"
            } else {
                "Core default pack stays ready for instant offline lookup"
            }
        }
    }

    fun toggleLanguagePackAction(pack: LanguagePackEntity) {
        when (pack.status) {
            "DOWNLOADING" -> pausePack(pack)
            "DOWNLOADED" -> removePack(pack)
            else -> startOrResumePack(pack)
        }
    }

    // --- Interactive Lesson & Exercise Engine ---

    fun startLesson(lesson: LearningLesson) {
        val prefs = prefsState.value
        val corpus = allEntries.value
        val questions = ExerciseGenerator.generateForLesson(lesson, prefs.activePair, corpus)
        _activeSession.value = ActiveLessonSession(
            sessionTitle = lesson.title,
            lessonId = lesson.id,
            baseXpReward = lesson.xpReward,
            pair = prefs.activePair,
            questions = questions,
            heartsRemaining = prefs.hearts.coerceAtLeast(3)
        )
    }

    fun startPracticeMode(title: String, preferredType: ExerciseType?) {
        val prefs = prefsState.value
        val corpus = allEntries.value
        val questions = ExerciseGenerator.generatePracticeSession(title, preferredType, prefs.activePair, corpus)
        _activeSession.value = ActiveLessonSession(
            sessionTitle = title,
            lessonId = null,
            baseXpReward = 20,
            pair = prefs.activePair,
            questions = questions,
            heartsRemaining = prefs.hearts.coerceAtLeast(5)
        )
    }

    fun submitAnswer(isCorrect: Boolean, question: ExerciseQuestion) {
        val current = _activeSession.value ?: return
        if (current.answerChecked) return

        val isTranslation = question.type == ExerciseType.TRANSLATION || question.type == ExerciseType.SENTENCE_BUILDER
        val isListening = question.type == ExerciseType.LISTENING || question.type == ExerciseType.PRONUNCIATION

        val newHearts = if (isCorrect) current.heartsRemaining else (current.heartsRemaining - 1).coerceAtLeast(0)
        val banner = if (isCorrect) {
            if (current.consecutiveCorrect >= 1) "Awesome! ${current.consecutiveCorrect + 1} in a row!" else "Excellent!"
        } else {
            "Not quite. ${question.explanation}"
        }

        _activeSession.value = current.copy(
            heartsRemaining = newHearts,
            correctAnswers = current.correctAnswers + if (isCorrect) 1 else 0,
            totalAnswered = current.totalAnswered + 1,
            consecutiveCorrect = if (isCorrect) current.consecutiveCorrect + 1 else 0,
            translationsDone = current.translationsDone + if (isTranslation) 1 else 0,
            listeningDone = current.listeningDone + if (isListening) 1 else 0,
            answerChecked = true,
            lastAnswerCorrect = isCorrect,
            feedbackBannerMessage = banner
        )

        val relatedId = question.relatedEntryId
        if (relatedId != null) {
            viewModelScope.launch {
                dictDao.getEntryById(relatedId)?.let { entry ->
                    recordWordReview(entry, isCorrect)
                }
            }
        }
    }

    fun skipListeningForAccessibility(question: ExerciseQuestion) {
        val current = _activeSession.value ?: return
        if (current.answerChecked) return
        _activeSession.value = current.copy(
            totalAnswered = current.totalAnswered + 1,
            correctAnswers = current.correctAnswers + 1,
            answerChecked = true,
            lastAnswerCorrect = true,
            feedbackBannerMessage = "Skipped listening audio — ${question.correctOption} means \"${question.promptText}\"."
        )
    }

    fun evaluateSpokenPronunciation(expected: String, spoken: String, language: AppLanguage) {
        val session = _activeSession.value ?: return
        val normalizedExpected = TextNormalizer.normalizeForSearch(expected)
        val normalizedSpoken = TextNormalizer.normalizeForSearch(spoken)
        val matches = normalizedSpoken.contains(normalizedExpected.take(3)) ||
            normalizedExpected.contains(normalizedSpoken.take(3))
        val question = session.questions.getOrNull(session.currentIndex) ?: return

        viewModelScope.launch {
            val aiNote = try {
                if (!_globalAppConfig.value.aiTutorEnabled) {
                    "Speech recognition heard \"$spoken\"."
                } else {
                    geminiRepo.evaluatePronunciationText(expected, spoken, language)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Speech recognition heard \"$spoken\" (speech-recognition feedback, not acoustic scoring)."
            }
            _activeSession.update { it?.copy(pronunciationFeedback = aiNote) }
        }
        submitAnswer(matches, question)
    }

    fun advanceOrFinishLesson(onCompletedSaved: (() -> Unit)? = null) {
        val current = _activeSession.value ?: return
        val nextIndex = current.currentIndex + 1
        if (current.heartsRemaining <= 0 || nextIndex >= current.questions.size) {
            finishCurrentSession(current, onCompletedSaved)
        } else {
            _activeSession.value = current.copy(
                currentIndex = nextIndex,
                answerChecked = false,
                lastAnswerCorrect = null,
                feedbackBannerMessage = "",
                pronunciationFeedback = ""
            )
        }
    }

    private fun finishCurrentSession(
        session: ActiveLessonSession,
        onCompletedSaved: (() -> Unit)?
    ) {
        val accuracy = if (session.totalAnswered == 0) 100 else {
            ((session.correctAnswers * 100f) / session.totalAnswered).toInt().coerceIn(0, 100)
        }
        val isPerfect = accuracy == 100 && session.heartsRemaining > 0
        val doubleMultiplier = if (prefsState.value.doubleOrNothingActive) 2 else 1
        val configPerfectBonus = _globalAppConfig.value.perfectBonusXp
        val earnedXp = ((session.baseXpReward + if (isPerfect) configPerfectBonus else 0) * doubleMultiplier)
            .coerceAtLeast(10)
        val earnedGems = if (isPerfect) 15 else 8
        val elapsedSec = ((System.currentTimeMillis() - session.startedAtMillis) / 1000L).toInt().coerceAtLeast(15)

        viewModelScope.launch {
            prefsRepo.recordLessonReward(
                xpEarned = earnedXp,
                gemsEarned = earnedGems,
                isPerfect = isPerfect,
                translationsCount = session.translationsDone,
                listeningCount = session.listeningDone,
                minutesSpent = (elapsedSec / 60).coerceAtLeast(1)
            )
            val lessonId = session.lessonId
            if (lessonId != null) {
                val courseId = session.pair.id
                val compositeKey = "${courseId}__$lessonId"
                val existing = progressDao.getProgress(compositeKey)
                val status = if (isPerfect) "PERFECT" else "COMPLETED"
                progressDao.upsert(
                    LessonProgressEntity(
                        compositeKey = compositeKey,
                        courseId = courseId,
                        lessonId = lessonId,
                        status = status,
                        bestAccuracy = maxOf(existing?.bestAccuracy ?: 0, accuracy),
                        xpEarned = maxOf(existing?.xpEarned ?: 0, earnedXp),
                        attempts = (existing?.attempts ?: 0) + 1
                    )
                )
                unlockNextLessonInCurriculum(session.pair, lessonId)
                outboxManager.enqueueLessonProgress(compositeKey)
            }

            // Enqueue idempotent reward claim and profile update in persistent Room outbox
            val claimId = "${session.pair.id}_${lessonId ?: "practice"}_${session.startedAtMillis}"
            outboxManager.enqueueLessonReward(
                claimId = claimId,
                courseId = session.pair.id,
                lessonId = lessonId ?: "practice",
                xpEarned = earnedXp,
                gemsEarned = earnedGems,
                isPerfect = isPerfect
            )
            outboxManager.enqueueProfileSync()

            if (connectivityObserver.checkCurrentlyOnline() && Firebase.auth.currentUser != null) {
                outboxManager.flushPendingOps()
                cloudRepo.logAnalyticsEvent("lesson_completed", session.pair.target.code, session.pair.id)
            }

            val updatedPrefs = prefsRepo.preferencesFlow.first()
            _activeSession.update {
                it?.copy(
                    completionSummary = LessonCompletionSummary(
                        lessonId = session.lessonId ?: "practice",
                        lessonTitle = session.sessionTitle,
                        xpEarned = earnedXp,
                        gemsEarned = earnedGems,
                        accuracyPercent = accuracy,
                        timeSeconds = elapsedSec,
                        newStreak = updatedPrefs.currentStreak,
                        isPerfect = isPerfect
                    )
                )
            }
            onCompletedSaved?.invoke()
        }
    }

    private suspend fun unlockNextLessonInCurriculum(pair: LanguagePair, completedLessonId: String) {
        val curriculum = CurriculumCatalog.buildCurriculum(pair)
        val flatLessons = curriculum.worlds.flatMap { w -> w.units.flatMap { it.lessons } }
        val idx = flatLessons.indexOfFirst { it.id == completedLessonId }
        if (idx >= 0 && idx + 1 < flatLessons.size) {
            val nextLesson = flatLessons[idx + 1]
            val nextKey = "${pair.id}__${nextLesson.id}"
            val nextExisting = progressDao.getProgress(nextKey)
            if (nextExisting == null || nextExisting.status == "LOCKED") {
                progressDao.upsert(
                    LessonProgressEntity(
                        compositeKey = nextKey,
                        courseId = pair.id,
                        lessonId = nextLesson.id,
                        status = "AVAILABLE"
                    )
                )
            }
        }
    }

    fun dismissActiveSession() {
        _activeSession.value = null
    }

    // --- Shop & Settings ---

    fun buyStreakFreeze() {
        viewModelScope.launch {
            val ok = prefsRepo.spendGemsForStreakFreeze()
            if (ok) outboxManager.enqueueProfileSync()
            _toastMessage.value = if (ok) "Streak Freeze equipped!" else "Need 40 gems (max 2 freezes)"
        }
    }

    fun activateDoubleOrNothing() {
        viewModelScope.launch {
            val ok = prefsRepo.activateDoubleOrNothing()
            if (ok) outboxManager.enqueueProfileSync()
            _toastMessage.value = if (ok) "Double XP active for your next session!" else "Need 50 gems or already active"
        }
    }

    fun refillHearts() {
        viewModelScope.launch {
            val ok = prefsRepo.refillHearts()
            if (ok) outboxManager.enqueueProfileSync()
            _toastMessage.value = if (ok) "Hearts refilled to 5!" else "Hearts full or need 30 gems"
        }
    }

    fun updateSettings(
        displayName: String? = null,
        darkMode: Boolean? = null,
        soundEffects: Boolean? = null,
        animationsEnabled: Boolean? = null,
        motivationalMessages: Boolean? = null,
        listeningExercises: Boolean? = null,
        dailyReminders: Boolean? = null,
        leaderboardOptIn: Boolean? = null,
        dailyGoalXp: Int? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateSettings(
                displayName = displayName,
                darkMode = darkMode,
                soundEffects = soundEffects,
                animationsEnabled = animationsEnabled,
                motivationalMessages = motivationalMessages,
                listeningExercises = listeningExercises,
                dailyReminders = dailyReminders,
                leaderboardOptIn = leaderboardOptIn,
                dailyGoalXp = dailyGoalXp
            )
            outboxManager.enqueueProfileSync()
            if (connectivityObserver.checkCurrentlyOnline() && Firebase.auth.currentUser != null) {
                outboxManager.flushPendingOps()
            }
        }
    }

    fun buildExportJson(): String {
        val prefs = prefsState.value
        val saved = savedEntries.value
        val root = JSONObject().apply {
            put("app", "Edu Lingo — 4 Language Dictionary")
            put("developer", "Mohammad Arman")
            put("displayName", prefs.displayName)
            put("activeCourse", prefs.activePair.id)
            put("totalXp", prefs.totalXp)
            put("currentStreak", prefs.currentStreak)
            put("completedLessons", prefs.completedLessonsCount)
            put("savedWords", JSONArray().apply {
                saved.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.id)
                        put("en", w.englishWord)
                        put("bn", w.banglaWord)
                        put("ar", w.arabicWord)
                        put("ur", w.urduWord)
                        put("collection", w.collectionName)
                        put("note", w.userNote)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            prefsRepo.clearAllLocalData()
            progressDao.clearAll()
            dictDao.clearHistory()
            db.pendingSyncDao().clearAll()
            _toastMessage.value = "Local learning progress cleared"
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.shutdown()
        connectivityObserver.unregister()
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            val db = EduLingoDatabase.getInstance(appCtx)
            return EduLingoViewModel(
                prefsRepo = PreferencesRepository(appCtx),
                db = db,
                dictionaryProvider = FreeDictionaryProvider(),
                dictionaryEngine = MultilingualDictionaryEngine(appCtx, db.dictionaryDao()),
                packRepo = OfflinePackRepository(appCtx, db),
                connectivityObserver = ConnectivityObserver(appCtx),
                outboxManager = SyncOutboxManager(appCtx),
                cloudRepo = CloudSyncRepository(appCtx),
                audioManager = AudioPronunciationManager(appCtx),
                geminiRepo = GeminiTutorRepository()
            ) as T
        }
    }
}

class CloudSyncViewModel(
    private val cloudRepo: CloudSyncRepository,
    private val db: EduLingoDatabase,
    private val prefsRepo: PreferencesRepository,
    private val outboxManager: SyncOutboxManager,
    private val userId: String
) : ViewModel() {

    private val _cloudProfileState = MutableStateFlow<UiState<UserProfileDoc?>>(UiState.Loading)
    val cloudProfileState: StateFlow<UiState<UserProfileDoc?>> = _cloudProfileState.asStateFlow()

    private val _leaderboardState = MutableStateFlow<UiState<List<LeaderboardEntryDoc>>>(UiState.Loading)
    val leaderboardState: StateFlow<UiState<List<LeaderboardEntryDoc>>> = _leaderboardState.asStateFlow()

    private val _syncNotice = MutableStateFlow<String?>(null)
    val syncNotice: StateFlow<String?> = _syncNotice.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                cloudRepo.observeUserProfile(userId)
                    .catch { error ->
                        val fsEx = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsEx == null && error is CancellationException) throw error
                        if (Firebase.auth.currentUser?.uid == userId) {
                            val toLog = fsEx ?: (error as? Exception)
                            if (toLog != null) handleFirestoreError(toLog, OperationType.GET, "users/$userId")
                            _cloudProfileState.value = UiState.Error(
                                error.localizedMessage ?: "Unable to sync cloud profile."
                            )
                        }
                    }
                    .collect { profile ->
                        _cloudProfileState.value = UiState.Success(profile)
                        if (profile != null) {
                            if (profile.suspended) {
                                _syncNotice.value = "Account suspended by administrator. Cloud sync is paused."
                            } else {
                                prefsRepo.applyCloudProfileSnapshot(
                                    displayName = profile.displayName,
                                    totalXp = profile.totalXp.toInt(),
                                    gems = profile.gems.toInt(),
                                    currentStreak = profile.currentStreak.toInt(),
                                    longestStreak = profile.longestStreak.toInt(),
                                    completedLessons = profile.completedLessons.toInt()
                                )
                            }
                        }
                    }
            }

            launch {
                cloudRepo.observeLeaderboard()
                    .catch { error ->
                        val fsEx = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsEx == null && error is CancellationException) throw error
                        if (Firebase.auth.currentUser?.uid == userId) {
                            val toLog = fsEx ?: (error as? Exception)
                            if (toLog != null) handleFirestoreError(toLog, OperationType.LIST, "leaderboard")
                            _leaderboardState.value = UiState.Error(
                                error.localizedMessage ?: "Unable to load leaderboard."
                            )
                        }
                    }
                    .collect { entries ->
                        _leaderboardState.value = UiState.Success(entries)
                    }
            }

            syncLocalToCloud()
        }
    }

    fun syncLocalToCloud() {
        viewModelScope.launch {
            try {
                outboxManager.flushPendingOps()
                val prefs = prefsRepo.preferencesFlow.first()
                cloudRepo.syncUserProfile(prefs)
                val progress = db.progressDao().observeAllProgress().first()
                progress.take(25).forEach { cloudRepo.syncLessonProgress(it) }
                val saved = db.dictionaryDao().observeSavedEntries().first()
                saved.take(25).forEach { cloudRepo.syncSavedWord(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("CloudSyncVM", "Background sync skipped: ${e.message}")
            }
        }
    }

    fun deleteCloudAccountData(onComplete: () -> Unit) {
        viewModelScope.launch {
            cloudRepo.deleteUserCloudData()
            _syncNotice.value = "Cloud account data deleted"
            onComplete()
        }
    }

    class Factory(
        private val context: Context,
        private val userId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            return CloudSyncViewModel(
                cloudRepo = CloudSyncRepository(appCtx),
                db = EduLingoDatabase.getInstance(appCtx),
                prefsRepo = PreferencesRepository(appCtx),
                outboxManager = SyncOutboxManager(appCtx),
                userId = userId
            ) as T
        }
    }
}

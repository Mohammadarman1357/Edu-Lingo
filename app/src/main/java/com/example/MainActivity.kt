package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.common.UiState
import com.example.core.common.configureAppCheck
import com.example.core.database.DictionaryEntryEntity
import com.example.core.firebase.LeaderboardEntryDoc
import com.example.core.firebase.attemptAutoSignIn
import com.example.core.firebase.authStateFlow
import com.example.core.firebase.onGoogleSignInClicked
import com.example.core.firebase.signOutUser
import com.example.ui.components.TopGamificationBar
import com.example.ui.feature.auth.AuthScreen
import com.example.ui.feature.dictionary.DictionaryScreen
import com.example.ui.feature.home.HomeScreen
import com.example.ui.feature.learn.LearnPathScreen
import com.example.ui.feature.lesson.LessonEngineScreen
import com.example.ui.feature.onboarding.OnboardingScreen
import com.example.ui.feature.practice.PracticeHubScreen
import com.example.ui.feature.profile.CourseSwitcherDialog
import com.example.ui.feature.profile.ProfileScreen
import com.example.ui.feature.profile.SettingsScreen
import com.example.ui.theme.EduLingoTheme
import com.example.viewmodel.CloudSyncViewModel
import com.example.viewmodel.EduLingoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Default.Home, "nav_home"),
    LEARN("Learn", Icons.Default.School, "nav_learn"),
    DICTIONARY("Dictionary", Icons.AutoMirrored.Filled.MenuBook, "nav_dictionary"),
    PRACTICE("Practice", Icons.Default.Bolt, "nav_practice"),
    PROFILE("Profile", Icons.Default.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // App Check MUST run before setContent or any Firebase/ViewModel initialization.
        configureAppCheck(this, intent)

        setContent {
            EduLingoRoot()
        }
    }
}

@Composable
private fun EduLingoRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val mainVm: EduLingoViewModel = viewModel(factory = EduLingoViewModel.Factory(context))
    val prefs by mainVm.prefsState.collectAsStateWithLifecycle()
    val isOnline by mainVm.isOnline.collectAsStateWithLifecycle()
    val pendingSyncCount by mainVm.pendingSyncCount.collectAsStateWithLifecycle()
    val globalAppConfig by mainVm.globalAppConfig.collectAsStateWithLifecycle()
    val allEntries by mainVm.allEntries.collectAsStateWithLifecycle()
    val savedEntries by mainVm.savedEntries.collectAsStateWithLifecycle()
    val historyEntries by mainVm.historyEntries.collectAsStateWithLifecycle()
    val languagePacks by mainVm.languagePacks.collectAsStateWithLifecycle()
    val progressList by mainVm.lessonProgressList.collectAsStateWithLifecycle()
    val searchQuery by mainVm.searchQuery.collectAsStateWithLifecycle()
    val selectedSearchLang by mainVm.selectedSearchLang.collectAsStateWithLifecycle()
    val detectedSearchLang by mainVm.detectedSearchLang.collectAsStateWithLifecycle()
    val searchSuggestions by mainVm.searchSuggestions.collectAsStateWithLifecycle()
    val searchResults by mainVm.searchResults.collectAsStateWithLifecycle()
    val universalLookupState by mainVm.universalLookupState.collectAsStateWithLifecycle()
    val externalLookupState by mainVm.externalLookupState.collectAsStateWithLifecycle()
    val deepGrammarState by mainVm.deepGrammarState.collectAsStateWithLifecycle()
    val searchUsageState by mainVm.searchUsageState.collectAsStateWithLifecycle()
    val tutorMessages by mainVm.tutorMessages.collectAsStateWithLifecycle()
    val tutorStreaming by mainVm.tutorStreaming.collectAsStateWithLifecycle()
    val chantState by mainVm.chantState.collectAsStateWithLifecycle()
    val activeSession by mainVm.activeSession.collectAsStateWithLifecycle()
    val britishEnglish by mainVm.britishEnglish.collectAsStateWithLifecycle()
    val toastMessage by mainVm.toastMessage.collectAsStateWithLifecycle()

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var showAuthScreen by remember { mutableStateOf(false) }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                mainVm.skipOnboarding()
            },
            onUnauthenticated = {},
            scope = scope
        )
    }

    fun launchGoogleSignIn() {
        authLoading = true
        authError = null
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                authLoading = false
                showAuthScreen = false
                mainVm.skipOnboarding()
                mainVm.showToast("Signed in with Google")
            },
            onAuthError = { msg ->
                authLoading = false
                authError = msg
                mainVm.showToast(msg)
            },
            scope = scope,
            onAuthCancelled = {
                authLoading = false
            }
        )
    }

    var leaderboardState: UiState<List<LeaderboardEntryDoc>> = UiState.Idle
    var syncCloudCallback: () -> Unit = {}
    var deleteCloudCallback: (() -> Unit) -> Unit = { onDone ->
        mainVm.clearAllLocalData()
        onDone()
    }

    if (currentUser != null) {
        val uid = currentUser!!.uid
        key(uid) {
            val cloudVm: CloudSyncViewModel = viewModel(
                key = uid,
                factory = CloudSyncViewModel.Factory(context, uid)
            )
            val lb by cloudVm.leaderboardState.collectAsStateWithLifecycle()
            val syncNotice by cloudVm.syncNotice.collectAsStateWithLifecycle()
            leaderboardState = lb
            syncCloudCallback = { cloudVm.syncLocalToCloud() }
            deleteCloudCallback = { onDone ->
                cloudVm.deleteCloudAccountData {
                    mainVm.clearAllLocalData()
                    signOutUser(credentialManager, scope, onDone)
                }
            }
            LaunchedEffect(syncNotice) {
                syncNotice?.let { mainVm.showToast(it) }
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainVm.clearToast()
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.LEARN) }
    var practiceSubTab by remember { mutableIntStateOf(0) }
    var selectedDictionaryEntryId by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showCourseSwitcher by remember { mutableStateOf(false) }

    val selectedDictionaryEntry: DictionaryEntryEntity? = remember(selectedDictionaryEntryId, allEntries) {
        allEntries.firstOrNull { it.id == selectedDictionaryEntryId }
    }

    EduLingoTheme(darkTheme = prefs.darkMode) {
        if (showAuthScreen) {
            BackHandler { showAuthScreen = false }
            AuthScreen(
                isLoading = authLoading,
                errorMessage = authError,
                onGoogleSignIn = ::launchGoogleSignIn,
                onContinueAsGuest = {
                    showAuthScreen = false
                    mainVm.skipOnboarding()
                }
            )
            return@EduLingoTheme
        }

        if (!prefs.onboardingCompleted) {
            OnboardingScreen(
                onComplete = { nativeLang, learningLang, proficiency, reason, dailyGoalXp, streakGoalDays, reminders ->
                    mainVm.completeOnboarding(
                        nativeLang,
                        learningLang,
                        proficiency,
                        reason,
                        dailyGoalXp,
                        streakGoalDays,
                        reminders
                    )
                },
                onSkip = { mainVm.skipOnboarding() },
                onGoogleSignInClick = { showAuthScreen = true }
            )
            return@EduLingoTheme
        }

        val currentSession = activeSession
        if (currentSession != null) {
            LessonEngineScreen(
                session = currentSession,
                onSpeak = { text, lang, slow -> mainVm.speak(text, lang, slow) },
                onSubmitAnswer = { isCorrect, q -> mainVm.submitAnswer(isCorrect, q) },
                onEvaluateSpoken = { expected, spoken, lang ->
                    mainVm.evaluateSpokenPronunciation(expected, spoken, lang)
                },
                onSkipListeningForAccessibility = { q -> mainVm.skipListeningForAccessibility(q) },
                onAdvance = {
                    mainVm.advanceOrFinishLesson(onCompletedSaved = syncCloudCallback)
                },
                onExitSession = {
                    mainVm.dismissActiveSession()
                    syncCloudCallback()
                }
            )
            return@EduLingoTheme
        }

        if (showSettings) {
            SettingsScreen(
                prefs = prefs,
                britishEnglish = britishEnglish,
                isSignedIn = currentUser != null,
                onBack = { showSettings = false },
                onUpdateSettings = { name, dark, sound, anim, motiv, listen, remind, lbOpt, goalXp ->
                    mainVm.updateSettings(name, dark, sound, anim, motiv, listen, remind, lbOpt, goalXp)
                    syncCloudCallback()
                },
                onToggleBritishEnglish = { mainVm.setBritishEnglish(it) },
                onExportJson = { mainVm.buildExportJson() },
                onClearLocalData = { mainVm.clearAllLocalData() },
                onDeleteCloudAccount = {
                    deleteCloudCallback {
                        showSettings = false
                    }
                }
            )
            return@EduLingoTheme
        }

        if (showCourseSwitcher) {
            CourseSwitcherDialog(
                currentPair = prefs.activePair,
                onSelectPair = { src, tgt ->
                    mainVm.switchCourse(src, tgt)
                    syncCloudCallback()
                },
                onDismiss = { showCourseSwitcher = false }
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopGamificationBar(
                        activePair = prefs.activePair,
                        streak = prefs.currentStreak,
                        gems = prefs.gems,
                        hearts = prefs.hearts,
                        onCourseClick = { showCourseSwitcher = true },
                        onStreakClick = {
                            selectedTab = MainTab.PROFILE
                        },
                        onGemsClick = {
                            practiceSubTab = 2
                            selectedTab = MainTab.PRACTICE
                        }
                    )
                },
                bottomBar = {
                    if (!isExpandedScreen && selectedDictionaryEntry == null) {
                        NavigationBar {
                            MainTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = {
                                        selectedDictionaryEntryId = null
                                        selectedTab = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpandedScreen) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            MainTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = selectedTab == tab,
                                    onClick = {
                                        selectedDictionaryEntryId = null
                                        selectedTab = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.tag}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (selectedTab) {
                            MainTab.HOME -> HomeScreen(
                                prefs = prefs,
                                allEntries = allEntries,
                                history = historyEntries,
                                packs = languagePacks,
                                progressList = progressList,
                                isSignedIn = currentUser != null,
                                isOnline = isOnline,
                                pendingSyncCount = pendingSyncCount,
                                globalAppConfig = globalAppConfig,
                                onContinueLesson = { lesson -> mainVm.startLesson(lesson) },
                                onOpenDictionarySearch = { selectedTab = MainTab.DICTIONARY },
                                onOpenWordDetail = { entry ->
                                    mainVm.clearAiInsights()
                                    mainVm.recordSearchHistory(entry)
                                    selectedDictionaryEntryId = entry.id
                                    selectedTab = MainTab.DICTIONARY
                                },
                                onOpenQuests = {
                                    practiceSubTab = 2
                                    selectedTab = MainTab.PRACTICE
                                },
                                onOpenOfflinePacks = { selectedTab = MainTab.PROFILE },
                                onOpenCourseSwitcher = { showCourseSwitcher = true },
                                onOpenAuthScreen = { showAuthScreen = true },
                                onSpeak = { text, lang -> mainVm.speak(text, lang) }
                            )

                            MainTab.LEARN -> LearnPathScreen(
                                prefs = prefs,
                                progressList = progressList,
                                allEntries = allEntries,
                                onStartLesson = { lesson -> mainVm.startLesson(lesson) },
                                onSpeak = { text, lang -> mainVm.speak(text, lang) }
                            )

                            MainTab.DICTIONARY -> DictionaryScreen(
                                prefs = prefs,
                                searchQuery = searchQuery,
                                selectedSearchLang = selectedSearchLang,
                                detectedSearchLang = detectedSearchLang,
                                searchSuggestions = searchSuggestions,
                                isOnline = isOnline,
                                results = searchResults,
                                selectedEntry = selectedDictionaryEntry,
                                universalLookupState = universalLookupState,
                                externalLookupState = externalLookupState,
                                deepGrammarState = deepGrammarState,
                                searchUsageState = searchUsageState,
                                onSearchQueryChange = { mainVm.updateSearchQuery(it) },
                                onSearchLangChange = { mainVm.setSearchLanguageFilter(it) },
                                onPerformUniversalLookup = { mainVm.performUniversalOnlineLookup(it) },
                                onSelectEntry = { entry ->
                                    mainVm.clearAiInsights()
                                    mainVm.recordSearchHistory(entry)
                                    selectedDictionaryEntryId = entry.id
                                },
                                onCloseEntry = { selectedDictionaryEntryId = null },
                                onSpeak = { text, lang, slow, url ->
                                    mainVm.speak(text, lang, slow, url)
                                },
                                onToggleSave = { entry, col ->
                                    mainVm.toggleSaveWord(entry, col)
                                    syncCloudCallback()
                                },
                                onUpdateNote = { id, note ->
                                    mainVm.updateWordNote(id, note)
                                    syncCloudCallback()
                                },
                                onMarkReview = { entry, remembered ->
                                    mainVm.recordWordReview(entry, remembered)
                                    mainVm.showToast(if (remembered) "Marked mastered" else "Added to spaced repetition queue")
                                },
                                onPracticeWord = { entry ->
                                    selectedDictionaryEntryId = null
                                    mainVm.startPracticeMode("Practice: ${entry.englishWord.ifBlank { entry.banglaWord }}", null)
                                },
                                onLookupExternal = { word, lang -> mainVm.lookupExternalDictionary(word, lang) },
                                onRequestDeepGrammar = { word, src, tgt -> mainVm.requestDeepGrammar(word, src, tgt) },
                                onRequestSearchUsage = { word, tgt -> mainVm.requestSearchUsage(word, tgt) },
                                onReportWordIssue = { id, word, langCode, reason ->
                                    mainVm.reportWordIssue(id, word, langCode, reason)
                                }
                            )

                            MainTab.PRACTICE -> PracticeHubScreen(
                                initialTabIndex = practiceSubTab,
                                prefs = prefs,
                                isSignedIn = currentUser != null,
                                aiTutorEnabled = globalAppConfig.aiTutorEnabled,
                                leaderboardState = leaderboardState,
                                tutorMessages = tutorMessages,
                                tutorStreaming = tutorStreaming,
                                chantState = chantState,
                                onStartPractice = { title, type -> mainVm.startPracticeMode(title, type) },
                                onSendTutorMessage = { mainVm.sendTutorMessage(it) },
                                onClearTutorChat = { mainVm.clearTutorChat() },
                                onGenerateChant = { mainVm.generateStudyChant() },
                                onSpeak = { text, lang -> mainVm.speak(text, lang) },
                                onBuyStreakFreeze = { mainVm.buyStreakFreeze() },
                                onActivateDoubleOrNothing = { mainVm.activateDoubleOrNothing() },
                                onRefillHearts = { mainVm.refillHearts() },
                                onToggleLeaderboardOptIn = { opt ->
                                    mainVm.updateSettings(leaderboardOptIn = opt)
                                    syncCloudCallback()
                                },
                                onSignInRequested = { showAuthScreen = true }
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                prefs = prefs,
                                userPhotoUrl = currentUser?.photoUrl?.toString(),
                                userEmail = currentUser?.email,
                                isSignedIn = currentUser != null,
                                isOnline = isOnline,
                                pendingSyncCount = pendingSyncCount,
                                savedEntries = savedEntries,
                                languagePacks = languagePacks,
                                britishEnglish = britishEnglish,
                                onOpenSettings = { showSettings = true },
                                onOpenCourseSwitcher = { showCourseSwitcher = true },
                                onOpenWordDetail = { entry ->
                                    mainVm.clearAiInsights()
                                    selectedDictionaryEntryId = entry.id
                                    selectedTab = MainTab.DICTIONARY
                                },
                                onStartOrResumePack = { mainVm.startOrResumePack(it) },
                                onPausePack = { mainVm.pausePack(it) },
                                onCancelPack = { mainVm.cancelPack(it) },
                                onRemovePack = { mainVm.removePack(it) },
                                onSyncNow = syncCloudCallback,
                                onSignInClick = { showAuthScreen = true },
                                onSignOutClick = {
                                    signOutUser(credentialManager, scope) {
                                        mainVm.showToast("Signed out")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

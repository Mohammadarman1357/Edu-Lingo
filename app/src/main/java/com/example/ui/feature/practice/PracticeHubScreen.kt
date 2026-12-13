package com.example.ui.feature.practice

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.UiState
import com.example.core.common.UserPreferencesState
import com.example.core.firebase.LeaderboardEntryDoc
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.ExerciseType
import com.example.ui.components.EduLingoOutlineButton
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenDark
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuestPurple
import com.example.ui.theme.SkyBlue
import com.example.viewmodel.TutorChatMessage

private data class PracticeModeItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: androidx.compose.ui.graphics.Color,
    val type: ExerciseType?
)

@Composable
fun PracticeHubScreen(
    initialTabIndex: Int = 0,
    prefs: UserPreferencesState,
    isSignedIn: Boolean,
    aiTutorEnabled: Boolean,
    leaderboardState: UiState<List<LeaderboardEntryDoc>>,
    tutorMessages: List<TutorChatMessage>,
    tutorStreaming: Boolean,
    chantState: UiState<String>,
    onStartPractice: (String, ExerciseType?) -> Unit,
    onSendTutorMessage: (String) -> Unit,
    onClearTutorChat: () -> Unit,
    onGenerateChant: () -> Unit,
    onSpeak: (String, AppLanguage) -> Unit,
    onBuyStreakFreeze: () -> Unit,
    onActivateDoubleOrNothing: () -> Unit,
    onRefillHearts: () -> Unit,
    onToggleLeaderboardOptIn: (Boolean) -> Unit,
    onSignInRequested: () -> Unit
) {
    var selectedTab by remember(initialTabIndex) { mutableIntStateOf(initialTabIndex.coerceIn(0, 3)) }
    val tabs = listOf("Drills", "Voice Tutor", "Quests & Shop", "League")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("practice_tab_$idx")
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (selectedTab) {
                0 -> PracticeDrillsTab(
                    chantState = chantState,
                    targetLanguage = prefs.learningLanguage,
                    onStartPractice = onStartPractice,
                    onGenerateChant = onGenerateChant,
                    onSpeak = onSpeak
                )
                1 -> VoiceTutorTab(
                    targetLanguage = prefs.learningLanguage,
                    aiTutorEnabled = aiTutorEnabled,
                    messages = tutorMessages,
                    isStreaming = tutorStreaming,
                    onSendMessage = onSendTutorMessage,
                    onClearChat = onClearTutorChat,
                    onSpeak = onSpeak
                )
                2 -> QuestsAndShopTab(
                    prefs = prefs,
                    onBuyStreakFreeze = onBuyStreakFreeze,
                    onActivateDoubleOrNothing = onActivateDoubleOrNothing,
                    onRefillHearts = onRefillHearts
                )
                3 -> LeaderboardTab(
                    prefs = prefs,
                    isSignedIn = isSignedIn,
                    leaderboardState = leaderboardState,
                    onToggleOptIn = onToggleLeaderboardOptIn,
                    onSignInRequested = onSignInRequested
                )
            }
        }
    }
}

@Composable
private fun PracticeDrillsTab(
    chantState: UiState<String>,
    targetLanguage: AppLanguage,
    onStartPractice: (String, ExerciseType?) -> Unit,
    onGenerateChant: () -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    val modes = listOf(
        PracticeModeItem("Vocabulary Revision", "Review weak & spaced-repetition words", Icons.Default.Refresh, FeatherGreen, ExerciseType.REVISION),
        PracticeModeItem("Flashcard Deck", "Flip cards with audio and examples", Icons.Default.Style, SkyBlue, ExerciseType.FLASHCARD),
        PracticeModeItem("Spelling Challenge", "Type exact words in target script", Icons.Default.Spellcheck, QuestPurple, ExerciseType.SPELLING),
        PracticeModeItem("Speaking Practice", "Speak aloud & get speech feedback", Icons.Default.Mic, CoralRed, ExerciseType.PRONUNCIATION),
        PracticeModeItem("Listening Challenge", "Train ear with normal & slow speed", Icons.Default.Hearing, FlameOrange, ExerciseType.LISTENING),
        PracticeModeItem("Quick Mixed Quiz", "Fast multi-skill sprint for XP", Icons.Default.Quiz, AmberGold, null),
        PracticeModeItem("Grammar Builder", "Sentence order, POS & fill-in-blanks", Icons.Default.Layers, EmeraldTeal, ExerciseType.SENTENCE_BUILDER),
        PracticeModeItem("Synonyms & Antonyms", "Deepen lexical nuance & precision", Icons.Default.SwapHoriz, SkyBlue, ExerciseType.SYNONYM_ANTONYM)
    )

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(modes) { mode ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onStartPractice(mode.title, mode.type) }
                    .testTag("practice_mode_${mode.title.lowercase().replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(mode.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(mode.icon, contentDescription = null, tint = mode.accent)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Study Rhythm / Mnemonic Chant Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = QuestPurple.copy(alpha = 0.08f),
                border = BorderStroke(2.dp, QuestPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = QuestPurple)
                        Spacer(Modifier.width(8.dp))
                        Text("AI Vocabulary Rhythm Chant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Turn 5 words into a catchy 4-line memory chant and hear it spoken aloud.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EduLingoPrimaryButton(
                        text = "Compose Study Chant",
                        onClick = onGenerateChant,
                        containerColor = QuestPurple,
                        lipColor = QuestPurple.copy(alpha = 0.7f),
                        testTag = "practice_compose_chant_btn"
                    )
                    when (chantState) {
                        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        is UiState.Success -> {
                            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(chantState.data, style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { onSpeak(chantState.data, targetLanguage) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Listen to Chant")
                                    }
                                }
                            }
                        }
                        is UiState.Error -> Text(chantState.message, color = CoralRed, style = MaterialTheme.typography.bodySmall)
                        UiState.Idle -> {}
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceTutorTab(
    targetLanguage: AppLanguage,
    aiTutorEnabled: Boolean,
    messages: List<TutorChatMessage>,
    isStreaming: Boolean,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var micStatus by remember { mutableStateOf<String?>(null) }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }
    DisposableEffect(recognizer) { onDispose { recognizer?.destroy() } }

    fun startVoiceInput() {
        if (recognizer == null) {
            micStatus = "Speech recognizer unavailable on this device."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLanguage.code)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { micStatus = "Listening..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { micStatus = null }
            override fun onError(error: Int) { micStatus = "Tap mic again or type your message." }
            override fun onResults(results: Bundle?) {
                micStatus = null
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) onSendMessage(spoken)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) startVoiceInput() else micStatus = "Microphone permission needed for voice input."
    }

    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .imePadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SkyBlue)
                Spacer(Modifier.width(8.dp))
                Text("AI Conversation Tutor (${targetLanguage.englishName})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onClearChat) { Text("Reset") }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isUser) SkyBlue else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.widthIn(max = 340.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg.text,
                                color = if (msg.isUser) PureWhite else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!msg.isUser && msg.text != "...") {
                                IconButton(
                                    onClick = { onSpeak(msg.text, targetLanguage) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak reply", tint = SkyBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!aiTutorEnabled) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoralRed.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    "AI Voice Tutor is currently paused by the administrator.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoralRed,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (micStatus != null) {
            Text(micStatus!!, style = MaterialTheme.typography.labelSmall, color = SkyBlue)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                enabled = !isStreaming && aiTutorEnabled,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("tutor_mic_button")
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Speak to tutor", tint = CoralRed)
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                enabled = aiTutorEnabled,
                placeholder = { Text(if (aiTutorEnabled) "Say something or ask grammar..." else "AI Tutor disabled") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tutor_text_input"),
                singleLine = true
            )
            IconButton(
                onClick = {
                    val toSend = draft
                    draft = ""
                    onSendMessage(toSend)
                },
                enabled = aiTutorEnabled && draft.isNotBlank() && !isStreaming,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("tutor_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = FeatherGreen)
            }
        }
    }
}

@Composable
private fun QuestsAndShopTab(
    prefs: UserPreferencesState,
    onBuyStreakFreeze: () -> Unit,
    onActivateDoubleOrNothing: () -> Unit,
    onRefillHearts: () -> Unit
) {
    val quests = remember(prefs) { CurriculumCatalog.buildDailyQuests(prefs) }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SkyBlue.copy(alpha = 0.1f),
                border = BorderStroke(2.dp, SkyBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("YOUR GEMS", style = MaterialTheme.typography.labelLarge, color = SkyBlue, fontWeight = FontWeight.Bold)
                        Text("${prefs.gems} Gems", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Rounded.Diamond, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(36.dp))
                }
            }
        }

        item {
            Text("DAILY QUESTS", style = MaterialTheme.typography.labelLarge, color = AmberGold, fontWeight = FontWeight.Bold)
        }

        items(quests) { (quest, progress) ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(quest.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("+${quest.rewardGems} Gems", color = SkyBlue, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    SegmentedProgressBar(
                        progress = progress.toFloat() / quest.targetCount.coerceAtLeast(1),
                        indicatorColor = AmberGold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("$progress / ${quest.targetCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("POWER-UPS SHOP", style = MaterialTheme.typography.labelLarge, color = FeatherGreenDark, fontWeight = FontWeight.Bold)
        }

        item {
            ShopItemCard(
                icon = Icons.Default.AcUnit,
                title = "Streak Freeze",
                subtitle = "Protect your streak if you miss one day (${prefs.streakFreezes}/2 equipped)",
                costText = "40 Gems",
                accent = SkyBlue,
                onClick = onBuyStreakFreeze,
                testTag = "shop_buy_streak_freeze"
            )
        }

        item {
            ShopItemCard(
                icon = Icons.Default.Bolt,
                title = "Double or Nothing",
                subtitle = if (prefs.doubleOrNothingActive) "Active! Next lesson yields 2x XP" else "Double the XP on your next completed lesson",
                costText = if (prefs.doubleOrNothingActive) "ACTIVE" else "50 Gems",
                accent = AmberGold,
                onClick = onActivateDoubleOrNothing,
                testTag = "shop_buy_double_xp"
            )
        }

        item {
            ShopItemCard(
                icon = Icons.Default.Favorite,
                title = "Heart Refill",
                subtitle = "Restore full 5 hearts immediately (${prefs.hearts}/5 current)",
                costText = "30 Gems",
                accent = CoralRed,
                onClick = onRefillHearts,
                testTag = "shop_refill_hearts"
            )
        }
    }
}

@Composable
private fun ShopItemCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    costText: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Surface(color = accent.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    costText,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun LeaderboardTab(
    prefs: UserPreferencesState,
    isSignedIn: Boolean,
    leaderboardState: UiState<List<LeaderboardEntryDoc>>,
    onToggleOptIn: (Boolean) -> Unit,
    onSignInRequested: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AmberGold.copy(alpha = 0.14f),
                border = BorderStroke(2.dp, AmberGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val leagueName = when {
                            prefs.totalXp >= 1500 -> "Diamond League"
                            prefs.totalXp >= 750 -> "Sapphire League"
                            prefs.totalXp >= 300 -> "Gold League"
                            prefs.totalXp >= 100 -> "Silver League"
                            else -> "Bronze League"
                        }
                        Text(leagueName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Top learners advance to the next league weekly", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show me on Leaderboards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Opt out anytime for private solo study", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = prefs.leaderboardOptIn,
                        onCheckedChange = onToggleOptIn,
                        modifier = Modifier.testTag("leaderboard_optin_switch")
                    )
                }
            }
        }

        if (!isSignedIn) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Leaderboard, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(36.dp))
                        Text("Sign in with Google to Join Weekly Leagues", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Leaderboards sync verified learner scores via Firebase Firestore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        EduLingoPrimaryButton(
                            text = "Sign in with Google",
                            onClick = onSignInRequested,
                            testTag = "leaderboard_signin_button"
                        )
                    }
                }
            }
        } else {
            when (leaderboardState) {
                is UiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> item {
                    Text(leaderboardState.message, color = CoralRed)
                }
                is UiState.Success -> {
                    val entries = leaderboardState.data
                    if (entries.isEmpty()) {
                        item {
                            Text("Complete a lesson while opted-in to appear on the weekly board!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(entries.size) { index ->
                            val row = entries[index]
                            val zoneLabel = when {
                                index < 3 -> "PROMOTION"
                                index >= entries.size - 2 && entries.size > 5 -> "DEMOTION"
                                else -> null
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "#${index + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (index < 3) FeatherGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(36.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(row.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${row.league} • ${row.activeCourse}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (zoneLabel != null) {
                                        Text(
                                            zoneLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (zoneLabel == "PROMOTION") FeatherGreen else CoralRed,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(end = 8.dp)
                                        )
                                    }
                                    Text("${row.weeklyXp} XP", fontWeight = FontWeight.Bold, color = FlameOrange)
                                }
                            }
                        }
                    }
                }
                UiState.Idle -> {}
            }
        }
    }
}

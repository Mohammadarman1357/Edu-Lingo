package com.example.ui.feature.lesson

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.ExerciseQuestion
import com.example.data.curriculum.ExerciseType
import com.example.ui.components.EduLingoOptionCard
import com.example.ui.components.EduLingoOutlineButton
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.MultilingualText
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.CoralRedTint
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenDark
import com.example.ui.theme.FeatherGreenTint
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.viewmodel.ActiveLessonSession
import com.example.viewmodel.LessonCompletionSummary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonEngineScreen(
    session: ActiveLessonSession,
    onSpeak: (String, AppLanguage, Boolean) -> Unit,
    onSubmitAnswer: (Boolean, ExerciseQuestion) -> Unit,
    onEvaluateSpoken: (String, String, AppLanguage) -> Unit,
    onSkipListeningForAccessibility: (ExerciseQuestion) -> Unit,
    onAdvance: () -> Unit,
    onExitSession: () -> Unit
) {
    var showQuitDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (session.completionSummary != null) {
            onExitSession()
        } else {
            showQuitDialog = true
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text("Quit this lesson?") },
            text = { Text("All progress in this active session will be lost if you quit now.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showQuitDialog = false
                        onExitSession()
                    },
                    modifier = Modifier.testTag("confirm_quit_lesson")
                ) {
                    Text("QUIT", color = CoralRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text("KEEP LEARNING", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val summary = session.completionSummary
    if (summary != null) {
        LessonCelebrationFlow(summary = summary, onDone = onExitSession)
        return
    }

    val question = session.questions.getOrNull(session.currentIndex)
    if (question == null) {
        onExitSession()
        return
    }

    var selectedOption by remember(question.id) { mutableStateOf<String?>(null) }
    var typedInput by remember(question.id) { mutableStateOf("") }
    var flashcardFlipped by remember(question.id) { mutableStateOf(false) }
    val selectedTiles = remember(question.id) { mutableStateListOf<String>() }

    // Word matching local state
    var selectedLeft by remember(question.id) { mutableStateOf<String?>(null) }
    val matchedLefts = remember(question.id) { mutableStateListOf<String>() }
    val shuffledRight = remember(question.id) { question.matchingPairs.map { it.second }.shuffled() }

    val canCheck = when (question.type) {
        ExerciseType.WORD_MATCHING -> matchedLefts.size == question.matchingPairs.size
        ExerciseType.SENTENCE_BUILDER -> selectedTiles.isNotEmpty()
        ExerciseType.SPELLING -> typedInput.isNotBlank()
        ExerciseType.FLASHCARD -> flashcardFlipped
        ExerciseType.PRONUNCIATION -> typedInput.isNotBlank() || session.answerChecked
        else -> selectedOption != null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Top Progress & Hearts Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showQuitDialog = true },
                    modifier = Modifier.testTag("lesson_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Quit lesson")
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (session.consecutiveCorrect >= 2) {
                        Text(
                            text = "${session.consecutiveCorrect} IN A ROW",
                            style = MaterialTheme.typography.labelSmall,
                            color = FeatherGreenDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    SegmentedProgressBar(
                        progress = (session.currentIndex + if (session.answerChecked) 1 else 0).toFloat() /
                            session.questions.size.coerceAtLeast(1),
                        indicatorColor = AmberGold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Default.Favorite, contentDescription = "Hearts remaining", tint = CoralRed)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = session.heartsRemaining.toString(),
                    color = CoralRed,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = question.type.displayTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = question.promptTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                // Audio Controls Card (Normal + Slow Turtle)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onSpeak(question.audioText, question.audioLanguage, false) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlue)
                                .testTag("lesson_speak_normal")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Play normal speed", tint = PureWhite)
                        }
                        Spacer(Modifier.width(10.dp))
                        IconButton(
                            onClick = { onSpeak(question.audioText, question.audioLanguage, true) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlue.copy(alpha = 0.16f))
                                .testTag("lesson_speak_slow")
                        ) {
                            Icon(Icons.Default.SlowMotionVideo, contentDescription = "Play slow turtle speed", tint = SkyBlueDark)
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            MultilingualText(
                                text = question.promptText,
                                language = question.promptLanguage,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Exercise-specific UI
                when (question.type) {
                    ExerciseType.WORD_MATCHING -> {
                        Text(
                            text = "Tap a ${question.promptLanguage.englishName} word, then its ${question.targetLanguage.englishName} match.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                question.matchingPairs.forEach { (left, _) ->
                                    val isMatched = left in matchedLefts
                                    EduLingoOptionCard(
                                        selected = selectedLeft == left || isMatched,
                                        onClick = { if (!isMatched && !session.answerChecked) selectedLeft = left },
                                        testTag = "match_left_$left"
                                    ) {
                                        MultilingualText(
                                            text = if (isMatched) "✓ $left" else left,
                                            language = question.promptLanguage,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                shuffledRight.forEach { right ->
                                    val pairedLeft = question.matchingPairs.firstOrNull { it.second == right }?.first
                                    val isMatched = pairedLeft != null && pairedLeft in matchedLefts
                                    EduLingoOptionCard(
                                        selected = isMatched,
                                        onClick = {
                                            if (!isMatched && selectedLeft != null && !session.answerChecked) {
                                                val expectedRight = question.matchingPairs.firstOrNull { it.first == selectedLeft }?.second
                                                if (expectedRight == right && selectedLeft != null) {
                                                    matchedLefts.add(selectedLeft!!)
                                                    selectedLeft = null
                                                    if (matchedLefts.size == question.matchingPairs.size) {
                                                        onSubmitAnswer(true, question)
                                                    }
                                                } else {
                                                    selectedLeft = null
                                                }
                                            }
                                        },
                                        testTag = "match_right_$right"
                                    ) {
                                        MultilingualText(
                                            text = if (isMatched) "✓ $right" else right,
                                            language = question.targetLanguage,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ExerciseType.SENTENCE_BUILDER -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedTiles.isEmpty()) {
                                    Text(
                                        "Tap tiles below to arrange sentence...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    selectedTiles.forEachIndexed { idx, tile ->
                                        FilterChip(
                                            selected = true,
                                            onClick = { if (!session.answerChecked) selectedTiles.removeAt(idx) },
                                            label = {
                                                MultilingualText(tile, language = question.targetLanguage, fontSize = 15.sp)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            question.wordBankTiles.forEach { tile ->
                                val usedCount = selectedTiles.count { it == tile }
                                val totalCount = question.wordBankTiles.count { it == tile }
                                val available = usedCount < totalCount
                                FilterChip(
                                    selected = false,
                                    enabled = available && !session.answerChecked,
                                    onClick = { selectedTiles.add(tile) },
                                    label = {
                                        MultilingualText(tile, language = question.targetLanguage, fontSize = 15.sp)
                                    }
                                )
                            }
                        }
                    }

                    ExerciseType.SPELLING -> {
                        OutlinedTextField(
                            value = typedInput,
                            onValueChange = { typedInput = it },
                            enabled = !session.answerChecked,
                            label = { Text("Type exact ${question.targetLanguage.englishName} word") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spelling_input_field"),
                            singleLine = true
                        )
                    }

                    ExerciseType.FLASHCARD -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (flashcardFlipped) FeatherGreenTint else SkyBlue.copy(alpha = 0.1f),
                            border = BorderStroke(2.dp, if (flashcardFlipped) FeatherGreen else SkyBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { flashcardFlipped = !flashcardFlipped }
                                .testTag("flashcard_flip_surface")
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (flashcardFlipped) "MEANING & EXAMPLE" else "TAP TO FLIP CARD",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SkyBlueDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(12.dp))
                                if (!flashcardFlipped) {
                                    MultilingualText(
                                        text = question.promptText,
                                        language = question.promptLanguage,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    Text(
                                        text = question.flashcardBack,
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    ExerciseType.PRONUNCIATION -> {
                        PronunciationExerciseCard(
                            question = question,
                            typedFallback = typedInput,
                            onTypedFallbackChange = { typedInput = it },
                            answerChecked = session.answerChecked,
                            aiCoachingNote = session.pronunciationFeedback,
                            onSpeechCaptured = { spoken ->
                                onEvaluateSpoken(question.correctOption, spoken, question.targetLanguage)
                            }
                        )
                    }

                    else -> {
                        question.options.forEachIndexed { idx, option ->
                            EduLingoOptionCard(
                                selected = selectedOption == option,
                                onClick = { if (!session.answerChecked) selectedOption = option },
                                testTag = "exercise_option_$idx"
                            ) {
                                MultilingualText(
                                    text = option,
                                    language = question.targetLanguage,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Feedback Banner or Check CTA
            AnimatedVisibility(visible = session.answerChecked) {
                val isOk = session.lastAnswerCorrect == true
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isOk) FeatherGreenTint else CoralRedTint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isOk) "Excellent!" else "Correct solution: ${question.correctOption}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isOk) FeatherGreenDark else CoralRedDark,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = session.feedbackBannerMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOk) FeatherGreenDark else CoralRedDark
                        )
                        Spacer(Modifier.height(10.dp))
                        EduLingoPrimaryButton(
                            text = "Continue",
                            onClick = onAdvance,
                            containerColor = if (isOk) FeatherGreen else CoralRed,
                            lipColor = if (isOk) FeatherGreenDark else CoralRedDark,
                            testTag = "lesson_continue_button"
                        )
                    }
                }
            }

            if (!session.answerChecked) {
                Spacer(Modifier.height(8.dp))
                if (question.type == ExerciseType.LISTENING || question.type == ExerciseType.PRONUNCIATION) {
                    TextButton(
                        onClick = { onSkipListeningForAccessibility(question) },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("lesson_cant_listen_btn")
                    ) {
                        Text("CAN'T LISTEN NOW (SKIP AUDIO)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    }
                }
                EduLingoPrimaryButton(
                    text = if (question.type == ExerciseType.FLASHCARD) "Mark Mastered" else "Check",
                    enabled = canCheck,
                    onClick = {
                        when (question.type) {
                            ExerciseType.SENTENCE_BUILDER -> {
                                val ok = selectedTiles.toList() == question.correctTileOrder
                                onSubmitAnswer(ok, question)
                            }
                            ExerciseType.SPELLING -> {
                                val ok = typedInput.trim().equals(question.correctOption.trim(), ignoreCase = true)
                                onSubmitAnswer(ok, question)
                            }
                            ExerciseType.FLASHCARD -> onSubmitAnswer(true, question)
                            ExerciseType.PRONUNCIATION -> onEvaluateSpoken(question.correctOption, typedInput, question.targetLanguage)
                            ExerciseType.WORD_MATCHING -> onSubmitAnswer(true, question)
                            else -> onSubmitAnswer(selectedOption == question.correctOption, question)
                        }
                    },
                    testTag = "lesson_check_button"
                )
            }
        }
    }
}

@Composable
private fun PronunciationExerciseCard(
    question: ExerciseQuestion,
    typedFallback: String,
    onTypedFallbackChange: (String) -> Unit,
    answerChecked: Boolean,
    aiCoachingNote: String,
    onSpeechCaptured: (String) -> Unit
) {
    val context = LocalContext.current
    var listeningState by remember(question.id) { mutableStateOf("Tap the microphone and speak aloud") }
    var isRecording by remember(question.id) { mutableStateOf(false) }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(recognizer) {
        onDispose { recognizer?.destroy() }
    }

    fun startSpeechCapture() {
        if (recognizer == null) {
            listeningState = "Speech recognizer unavailable on this device — use typed check below."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, question.targetLanguage.code)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isRecording = true
                listeningState = "Listening..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isRecording = false }
            override fun onError(error: Int) {
                isRecording = false
                listeningState = "Could not capture clear audio (code $error). Try again or type below."
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    listeningState = "Heard: \"$spoken\""
                    onSpeechCaptured(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeechCapture() else listeningState = "Microphone permission denied. Type phrase below to practice."
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EduLingoOutlineButton(
            text = if (isRecording) "Listening..." else "Tap to Speak",
            onClick = {
                if (!answerChecked) {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            testTag = "pronunciation_mic_button"
        )
        Text(
            text = listeningState,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (aiCoachingNote.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SkyBlue.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = aiCoachingNote,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        OutlinedTextField(
            value = typedFallback,
            onValueChange = onTypedFallbackChange,
            enabled = !answerChecked,
            label = { Text("Or type what you practiced") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LessonCelebrationFlow(
    summary: LessonCompletionSummary,
    onDone: () -> Unit
) {
    var showStreakStep by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            if (!showStreakStep) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_celebrate),
                        contentDescription = "Lesson complete mascot celebration",
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(28.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = if (summary.isPerfect) "Lesson Complete! Perfect!" else "Lesson Complete!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AmberGold,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = summary.lessonTitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadgeCard("TOTAL XP", "+${summary.xpEarned}", AmberGold, Modifier.weight(1f))
                        StatBadgeCard("ACCURACY", "${summary.accuracyPercent}%", FeatherGreen, Modifier.weight(1f))
                        StatBadgeCard("GEMS", "+${summary.gemsEarned}", SkyBlue, Modifier.weight(1f))
                    }
                }
                EduLingoPrimaryButton(
                    text = "Continue",
                    onClick = { showStreakStep = true },
                    containerColor = SkyBlue,
                    lipColor = SkyBlueDark,
                    testTag = "celebration_continue_streak"
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(FlameOrange.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak flame",
                            tint = FlameOrange,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "${summary.newStreak} day streak!",
                        style = MaterialTheme.typography.displayLarge,
                        color = FlameOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Every day you practice locks in Bangla, English, Arabic, and Urdu fluency.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { idx, d ->
                                val active = idx < summary.newStreak.coerceAtMost(7)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(d, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (active) FlameOrange else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (active) {
                                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                EduLingoPrimaryButton(
                    text = "Back to Path",
                    onClick = onDone,
                    testTag = "celebration_finish_button"
                )
            }
        }
    }
}

@Composable
private fun StatBadgeCard(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, color),
        color = color.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

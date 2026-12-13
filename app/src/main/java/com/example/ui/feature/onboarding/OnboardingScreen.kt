package com.example.ui.feature.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.common.DailyGoalOption
import com.example.core.common.ProficiencyLevel
import com.example.core.common.StreakGoalOption
import com.example.ui.components.EduLingoOptionCard
import com.example.ui.components.EduLingoOutlineButton
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.MultilingualText
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuestPurple
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.AppLanguage

@Composable
fun OnboardingScreen(
    onComplete: (
        nativeLang: AppLanguage,
        learningLang: AppLanguage,
        proficiency: ProficiencyLevel,
        reason: String,
        dailyGoalXp: Int,
        streakGoalDays: Int,
        remindersEnabled: Boolean
    ) -> Unit,
    onSkip: () -> Unit,
    onGoogleSignInClick: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0=Welcome, 1=Languages, 2=Reason, 3=Path/Level, 4=DailyGoal, 5=StreakGoal, 6=Reminders&Auth
    var nativeLang by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var learningLang by remember { mutableStateOf(AppLanguage.ARABIC) }
    var reason by remember { mutableStateOf("Culture") }
    var proficiency by remember { mutableStateOf(ProficiencyLevel.BEGINNER) }
    var dailyGoal by remember { mutableStateOf(DailyGoalOption.SERIOUS) }
    var streakGoal by remember { mutableStateOf(StreakGoalOption.FOURTEEN_DAYS) }
    var remindersEnabled by remember { mutableStateOf(true) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        remindersEnabled = granted
        step = 6
    }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (step == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EDU LINGO",
                        style = MaterialTheme.typography.titleLarge,
                        color = FeatherGreen,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("SKIP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    SegmentedProgressBar(
                        progress = step / 6f,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("onboarding_skip_top")
                    ) {
                        Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentStep) {
                        0 -> WelcomeStep()
                        1 -> LanguagePairStep(
                            nativeLang = nativeLang,
                            learningLang = learningLang,
                            onSelectNative = { chosen ->
                                nativeLang = chosen
                                if (learningLang == chosen) {
                                    learningLang = AppLanguage.entries.first { it != chosen }
                                }
                            },
                            onSelectLearning = { chosen ->
                                if (chosen != nativeLang) learningLang = chosen
                            }
                        )
                        2 -> ReasonStep(selectedReason = reason, onSelect = { reason = it })
                        3 -> ProficiencyStep(
                            targetLang = learningLang,
                            selected = proficiency,
                            onSelect = { proficiency = it }
                        )
                        4 -> DailyGoalStep(selected = dailyGoal, onSelect = { dailyGoal = it })
                        5 -> StreakGoalStep(selected = streakGoal, onSelect = { streakGoal = it })
                        6 -> RemindersAndAccountStep(
                            remindersEnabled = remindersEnabled,
                            onEnableNotifications = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    remindersEnabled = true
                                }
                            },
                            onGoogleSignInClick = onGoogleSignInClick
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            when (step) {
                0 -> {
                    EduLingoPrimaryButton(
                        text = "Get Started",
                        onClick = { step = 1 },
                        testTag = "onboarding_get_started"
                    )
                    Spacer(Modifier.height(10.dp))
                    EduLingoOutlineButton(
                        text = "I already have an account",
                        onClick = onGoogleSignInClick,
                        testTag = "onboarding_existing_account"
                    )
                }
                5 -> {
                    EduLingoPrimaryButton(
                        text = "Set Streak Goal & Notifications",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                step = 6
                            }
                        },
                        testTag = "onboarding_next_notifications"
                    )
                }
                6 -> {
                    EduLingoPrimaryButton(
                        text = "Start Learning as Guest",
                        onClick = {
                            onComplete(
                                nativeLang,
                                learningLang,
                                proficiency,
                                reason,
                                dailyGoal.xpTarget,
                                streakGoal.days,
                                remindersEnabled
                            )
                        },
                        testTag = "onboarding_finish_guest"
                    )
                }
                else -> {
                    EduLingoPrimaryButton(
                        text = "Continue",
                        onClick = { step += 1 },
                        testTag = "onboarding_continue_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(Modifier.height(10.dp))
        Image(
            painter = painterResource(id = R.drawable.img_mascot_welcome),
            contentDescription = "Edu Lingo scholarly mascot",
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(28.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "4 Language Dictionary & Gamified Fluency",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Master Bangla, English, Arabic, and Urdu with Oxford-grade entries, interactive lessons, and AI conversation coaching.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        val highlights = listOf(
            Triple(Icons.Default.Translate, "All 12 Language Combinations", "Learn in any direction with native scripts & fonts"),
            Triple(Icons.AutoMirrored.Filled.MenuBook, "Oxford-Grade Offline Lexicon", "IPA, transliterations, roots, grammar & examples"),
            Triple(Icons.Default.RecordVoiceOver, "Listening, Speaking & Streaks", "Daily XP goals, quests, chests, and spaced repetition")
        )
        highlights.forEach { (icon, title, desc) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(FeatherGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = FeatherGreen)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Developed by Mohammad Arman",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LanguagePairStep(
    nativeLang: AppLanguage,
    learningLang: AppLanguage,
    onSelectNative: (AppLanguage) -> Unit,
    onSelectLearning: (AppLanguage) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Choose your languages",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Edu Lingo supports all 12 directional combinations across Bangla, English, Arabic, and Urdu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        Text("I speak (Native language):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        AppLanguage.entries.forEach { lang ->
            EduLingoOptionCard(
                selected = nativeLang == lang,
                onClick = { onSelectNative(lang) },
                modifier = Modifier.padding(vertical = 4.dp),
                testTag = "native_lang_${lang.code}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(lang.englishName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    MultilingualText(
                        text = lang.nativeName,
                        language = lang,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (nativeLang == lang) SkyBlue else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("I want to learn:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        AppLanguage.entries.filter { it != nativeLang }.forEach { lang ->
            EduLingoOptionCard(
                selected = learningLang == lang,
                onClick = { onSelectLearning(lang) },
                modifier = Modifier.padding(vertical = 4.dp),
                testTag = "learning_lang_${lang.code}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(lang.englishName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (lang.isRtl) "Right-to-Left script" else "Left-to-Right script",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    MultilingualText(
                        text = lang.nativeName,
                        language = lang,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (learningLang == lang) SkyBlue else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ReasonStep(selectedReason: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "Job Opportunities" to Icons.Default.WorkOutline,
        "Culture" to Icons.Default.Explore,
        "Brain Training" to Icons.Default.School,
        "Family & Friends" to Icons.Default.CheckCircle,
        "Travel" to Icons.Default.Translate,
        "School" to Icons.AutoMirrored.Filled.MenuBook
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Why are you learning a language?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        options.forEach { (label, icon) ->
            EduLingoOptionCard(
                selected = selectedReason == label,
                onClick = { onSelect(label) },
                modifier = Modifier.padding(vertical = 5.dp),
                testTag = "reason_${label.lowercase().replace(" ", "_")}"
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selectedReason == label) SkyBlue else AmberGold
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ProficiencyStep(
    targetLang: AppLanguage,
    selected: ProficiencyLevel,
    onSelect: (ProficiencyLevel) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Choose your ${targetLang.englishName} path",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        ProficiencyLevel.entries.forEach { level ->
            EduLingoOptionCard(
                selected = selected == level,
                onClick = { onSelect(level) },
                modifier = Modifier.padding(vertical = 6.dp),
                testTag = "proficiency_${level.name.lowercase()}"
            ) {
                Column {
                    Text(level.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(level.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun DailyGoalStep(
    selected: DailyGoalOption,
    onSelect: (DailyGoalOption) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Great. Now choose a daily goal.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        DailyGoalOption.entries.forEach { option ->
            EduLingoOptionCard(
                selected = selected == option,
                onClick = { onSelect(option) },
                modifier = Modifier.padding(vertical = 5.dp),
                testTag = "daily_goal_${option.name.lowercase()}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = option.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected == option) SkyBlue else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${option.xpTarget} XP target",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = option.minutesLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected == option) SkyBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakGoalStep(
    selected: StreakGoalOption,
    onSelect: (StreakGoalOption) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Commit to a streak goal",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        StreakGoalOption.entries.forEach { option ->
            EduLingoOptionCard(
                selected = selected == option,
                onClick = { onSelect(option) },
                modifier = Modifier.padding(vertical = 5.dp),
                testTag = "streak_goal_${option.days}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${option.days} day streak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = FlameOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RemindersAndAccountStep(
    remindersEnabled: Boolean,
    onEnableNotifications: () -> Unit,
    onGoogleSignInClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(QuestPurple.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "Daily reminders",
                tint = QuestPurple,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Save your progress & daily streaks",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Sign in with Google to sync XP, streaks, saved vocabulary, and leaderboards across devices—or begin offline as a guest.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        EduLingoOptionCard(
            selected = remindersEnabled,
            onClick = onEnableNotifications,
            testTag = "toggle_reminder_card"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Practice Reminders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    if (remindersEnabled) "ENABLED" else "ENABLE",
                    color = FeatherGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        EduLingoPrimaryButton(
            text = "Continue with Google",
            onClick = onGoogleSignInClick,
            containerColor = SkyBlue,
            lipColor = com.example.ui.theme.SkyBlueDark,
            testTag = "onboarding_google_signin"
        )
    }
}

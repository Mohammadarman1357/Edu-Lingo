package com.example.ui.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.common.UserPreferencesState
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.LanguagePackEntity
import com.example.core.database.LessonProgressEntity
import com.example.core.database.WordHistoryEntity
import com.example.core.firebase.GlobalAppConfig
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.LearningLesson
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.MultilingualText
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.CoralRed
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenDark
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.QuestPurple
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    prefs: UserPreferencesState,
    allEntries: List<DictionaryEntryEntity>,
    history: List<WordHistoryEntity>,
    packs: List<LanguagePackEntity>,
    progressList: List<LessonProgressEntity>,
    isSignedIn: Boolean,
    isOnline: Boolean,
    pendingSyncCount: Int,
    globalAppConfig: GlobalAppConfig,
    onContinueLesson: (LearningLesson) -> Unit,
    onOpenDictionarySearch: () -> Unit,
    onOpenWordDetail: (DictionaryEntryEntity) -> Unit,
    onOpenQuests: () -> Unit,
    onOpenOfflinePacks: () -> Unit,
    onOpenCourseSwitcher: () -> Unit,
    onOpenAuthScreen: () -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    val pair = prefs.activePair
    val curriculum = CurriculumCatalog.buildCurriculum(pair)
    val allLessons = curriculum.worlds.flatMap { w -> w.units.flatMap { it.lessons } }
    val progressMap = progressList.filter { it.courseId == pair.id }.associateBy { it.lessonId }
    val nextLesson = allLessons.firstOrNull { lesson ->
        val st = progressMap[lesson.id]?.status
        st == "AVAILABLE" || st == "IN_PROGRESS"
    } ?: allLessons.first()

    val wordOfDay = allEntries.firstOrNull { it.id == globalAppConfig.wordOfTheDayId }
        ?: allEntries.firstOrNull { it.isWordOfDay }
        ?: allEntries.firstOrNull()
    val dailyQuests = CurriculumCatalog.buildDailyQuests(prefs)
    val downloadedPacks = packs.count { it.status == "DOWNLOADED" }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back, ${prefs.displayName}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Learning ${pair.displayTitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AssistChip(
                        onClick = onOpenCourseSwitcher,
                        label = { Text("Switch Course") },
                        modifier = Modifier.testTag("home_switch_course_chip")
                    )
                }
            }

            if (globalAppConfig.maintenanceMode) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CoralRed.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, CoralRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = CoralRed)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = globalAppConfig.maintenanceMessage.ifBlank {
                                    "Cloud maintenance in progress — all downloaded offline packs and lessons continue working normally."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else if (globalAppConfig.announcementBanner.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuestPurple.copy(alpha = 0.1f),
                        border = BorderStroke(1.5.dp, QuestPurple.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = QuestPurple)
                            Spacer(Modifier.width(10.dp))
                            Text(globalAppConfig.announcementBanner, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (!isOnline || pendingSyncCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FlameOrange.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudOff, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = buildString {
                                    if (!isOnline) append("Offline Mode • Downloaded dictionary & lessons ready. ")
                                    if (pendingSyncCount > 0) append("$pendingSyncCount change(s) queued to sync when online.")
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            if (!isSignedIn) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SkyBlue.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, SkyBlue.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = SkyBlue)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Offline Guest Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Sign in with Google to back up XP, streaks, and saved words.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = onOpenAuthScreen,
                                modifier = Modifier.testTag("home_signin_prompt")
                            ) {
                                Text("SIGN IN", fontWeight = FontWeight.Bold, color = SkyBlue)
                            }
                        }
                    }
                }
            }

            // Quick Dictionary Search Bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenDictionarySearch)
                        .testTag("home_quick_search_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search Dictionary", tint = SkyBlue)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Search Bangla, English, Arabic, or Urdu words...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Daily Goal Progress Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Daily XP Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${prefs.dailyXp} / ${prefs.dailyGoalXp} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = FlameOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        SegmentedProgressBar(
                            progress = prefs.dailyXp.toFloat() / prefs.dailyGoalXp.coerceAtLeast(1),
                            indicatorColor = AmberGold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (prefs.dailyXp >= prefs.dailyGoalXp) {
                                "Goal reached today! Your ${prefs.currentStreak}-day streak is protected."
                            } else {
                                "Earn ${(prefs.dailyGoalXp - prefs.dailyXp).coerceAtLeast(1)} more XP to keep your streak alive."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Continue Learning Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = FeatherGreen.copy(alpha = 0.12f),
                    border = BorderStroke(2.dp, FeatherGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(FeatherGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("CONTINUE LEARNING", style = MaterialTheme.typography.labelMedium, color = FeatherGreenDark, fontWeight = FontWeight.Bold)
                                Text(nextLesson.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(nextLesson.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        EduLingoPrimaryButton(
                            text = "Start Lesson (+${nextLesson.xpReward} XP)",
                            onClick = { onContinueLesson(nextLesson) },
                            testTag = "home_continue_lesson_button"
                        )
                    }
                }
            }

            // Word of the Day Card (Responsive 4 Scripts)
            if (wordOfDay != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenWordDetail(wordOfDay) }
                            .testTag("home_word_of_day_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoStories, contentDescription = null, tint = QuestPurple)
                                    Spacer(Modifier.width(8.dp))
                                    Text("WORD OF THE DAY", style = MaterialTheme.typography.labelLarge, color = QuestPurple, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { onSpeak(wordOfDay.wordFor(pair.target), pair.target) },
                                    modifier = Modifier.testTag("home_wotd_audio_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to Word of the Day", tint = SkyBlue)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${wordOfDay.englishWord}  ${wordOfDay.englishIpa}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = wordOfDay.englishDefinition,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val narrow = maxWidth < 340.dp
                                val scripts = listOf(AppLanguage.BANGLA, AppLanguage.ARABIC, AppLanguage.URDU)
                                if (narrow) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        scripts.forEach { lang ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text(lang.englishName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(Modifier.height(2.dp))
                                                    MultilingualText(
                                                        text = wordOfDay.wordFor(lang),
                                                        language = lang,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        scripts.forEach { lang ->
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text(lang.englishName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(Modifier.height(2.dp))
                                                    MultilingualText(
                                                        text = wordOfDay.wordFor(lang),
                                                        language = lang,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Quests Preview + Offline Packs Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val firstQuest = dailyQuests.firstOrNull()
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenQuests)
                            .testTag("home_quests_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberGold)
                            Spacer(Modifier.height(6.dp))
                            Text("Daily Quests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (firstQuest != null) {
                                Text(
                                    text = "${firstQuest.second}/${firstQuest.first.targetCount} • ${firstQuest.first.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenOfflinePacks)
                            .testTag("home_offline_packs_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = FeatherGreen)
                            Spacer(Modifier.height(6.dp))
                            Text("Offline Packs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "$downloadedPacks of ${packs.size} packs ready",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Recently Searched Words
            if (history.isNotEmpty()) {
                item {
                    Column {
                        Text("Recent Vocabulary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(history.take(8), key = { it.wordId }) { hist ->
                                val match = allEntries.firstOrNull { it.id == hist.wordId }
                                AssistChip(
                                    onClick = { if (match != null) onOpenWordDetail(match) else onOpenDictionarySearch() },
                                    label = { Text(hist.queryText) }
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

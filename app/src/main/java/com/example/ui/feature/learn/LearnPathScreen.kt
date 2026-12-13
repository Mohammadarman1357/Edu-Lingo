package com.example.ui.feature.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.common.UserPreferencesState
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.LessonProgressEntity
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.LearningLesson
import com.example.data.curriculum.LearningUnit
import com.example.data.curriculum.LessonNodeType
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.MultilingualText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueTint

@Composable
fun LearnPathScreen(
    prefs: UserPreferencesState,
    progressList: List<LessonProgressEntity>,
    allEntries: List<DictionaryEntryEntity>,
    onStartLesson: (LearningLesson) -> Unit,
    onSpeak: (String, AppLanguage) -> Unit
) {
    val pair = prefs.activePair
    val curriculum = remember(pair) { CurriculumCatalog.buildCurriculum(pair) }
    var selectedWorldIndex by remember { mutableIntStateOf(0) }
    var activeGuidebookUnit by remember { mutableStateOf<LearningUnit?>(null) }

    val progressMap = remember(progressList, pair.id) {
        progressList.filter { it.courseId == pair.id }.associateBy { it.lessonId }
    }

    if (activeGuidebookUnit != null) {
        GuidebookScreen(
            unit = activeGuidebookUnit!!,
            pair = pair,
            allEntries = allEntries,
            onBack = { activeGuidebookUnit = null },
            onSpeak = onSpeak,
            onStartFirstLesson = {
                val firstLesson = activeGuidebookUnit!!.lessons.first()
                activeGuidebookUnit = null
                onStartLesson(firstLesson)
            }
        )
        return
    }

    val currentWorld = curriculum.worlds.getOrElse(selectedWorldIndex) { curriculum.worlds.first() }
    val activeLessonId = remember(currentWorld, progressMap) {
        val allLessons = currentWorld.units.flatMap { it.lessons }
        allLessons.firstOrNull { l ->
            val st = progressMap[l.id]?.status
            st == "AVAILABLE" || st == "IN_PROGRESS"
        }?.id ?: allLessons.firstOrNull()?.id
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // World selector strip
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(curriculum.worlds) { idx, world ->
                        FilterChip(
                            selected = idx == selectedWorldIndex,
                            onClick = { selectedWorldIndex = idx },
                            label = { Text("World ${world.worldNumber}: ${world.title}") },
                            modifier = Modifier.testTag("world_chip_${world.worldNumber}")
                        )
                    }
                }
            }

            currentWorld.units.forEach { unit ->
                val accent = Color(unit.accentColorHex)
                val accentDark = accent.copy(
                    red = (accent.red * 0.8f).coerceIn(0f, 1f),
                    green = (accent.green * 0.8f).coerceIn(0f, 1f),
                    blue = (accent.blue * 0.8f).coerceIn(0f, 1f)
                )

                // Sticky colored Unit Header inspired by screenshot Auto Layout Vertical.png
                item(key = "header_${unit.id}") {
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = unit.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = unit.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.92f)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Surface(
                                color = accentDark,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activeGuidebookUnit = unit }
                                    .testTag("guidebook_button_${unit.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = "Open ${unit.title} Guidebook",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }

                // Zigzag winding path nodes
                itemsIndexed(unit.lessons, key = { _, l -> l.id }) { idx, lesson ->
                    val status = progressMap[lesson.id]?.status ?: run {
                        if (lesson.id == activeLessonId) "AVAILABLE" else "LOCKED"
                    }
                    val isCurrent = lesson.id == activeLessonId || status == "AVAILABLE" || status == "IN_PROGRESS"
                    val isDone = status == "COMPLETED" || status == "PERFECT"
                    val isLocked = status == "LOCKED" && lesson.id != activeLessonId && idx > 0

                    val horizontalOffsets = listOf(0.dp, (-52).dp, (-72).dp, (-24).dp, 46.dp, 0.dp)
                    val offsetX = horizontalOffsets[idx % horizontalOffsets.size]

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val isNarrowScreen = maxWidth < 360.dp
                        val mascotOffsetX = if (isNarrowScreen) 64.dp else 96.dp
                        val scaledOffsetX = if (isNarrowScreen) offsetX * 0.65f else offsetX

                        // Companion mascot beside mid-path
                        if (idx == 2) {
                            Image(
                                painter = painterResource(id = R.drawable.img_mascot_welcome),
                                contentDescription = "Edu Lingo path companion",
                                modifier = Modifier
                                    .offset(x = mascotOffsetX)
                                    .size(if (isNarrowScreen) 58.dp else 72.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset(x = scaledOffsetX)
                        ) {
                            if (isCurrent && !isDone) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                                    shadowElevation = 2.dp
                                ) {
                                    Text(
                                        text = "START",
                                        color = accent,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                            }

                            val nodeColor = when {
                                isDone -> AmberGold
                                isCurrent -> accent
                                lesson.nodeType == LessonNodeType.BONUS -> SkyBlue
                                else -> Color(0xFFE5E5E5)
                            }
                            val nodeLip = when {
                                isDone -> Color(0xFFD39E00)
                                isCurrent -> accentDark
                                lesson.nodeType == LessonNodeType.BONUS -> Color(0xFF1899D6)
                                else -> Color(0xFFC4C4C4)
                            }
                            val iconTint = if (isLocked && lesson.nodeType != LessonNodeType.BONUS) {
                                Color(0xFFAFAFAF)
                            } else PureWhite

                            val nodeIcon = when {
                                isDone -> Icons.Default.Check
                                isLocked && lesson.nodeType == LessonNodeType.STANDARD -> Icons.Default.Lock
                                lesson.nodeType == LessonNodeType.CHEST -> Icons.Default.CardGiftcard
                                lesson.nodeType == LessonNodeType.STORY -> Icons.AutoMirrored.Filled.MenuBook
                                lesson.nodeType == LessonNodeType.TROPHY -> Icons.Default.EmojiEvents
                                lesson.nodeType == LessonNodeType.BONUS -> Icons.Default.AutoAwesome
                                else -> Icons.Default.Star
                            }

                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(nodeLip)
                                    .padding(bottom = 6.dp)
                                    .clip(CircleShape)
                                    .background(nodeColor)
                                    .clickable(enabled = !isLocked || lesson.nodeType == LessonNodeType.BONUS) {
                                        onStartLesson(lesson)
                                    }
                                    .testTag("lesson_node_${lesson.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = nodeIcon,
                                    contentDescription = "${lesson.title} ($status)",
                                    tint = iconTint,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GuidebookScreen(
    unit: LearningUnit,
    pair: com.example.core.common.LanguagePair,
    allEntries: List<DictionaryEntryEntity>,
    onBack: () -> Unit,
    onSpeak: (String, AppLanguage) -> Unit,
    onStartFirstLesson: () -> Unit
) {
    BackHandler { onBack() }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("guidebook_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Guidebook")
                }
                Column {
                    Text("${unit.title} Guidebook", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(unit.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("KEY PHRASES", style = MaterialTheme.typography.labelLarge, color = SkyBlue, fontWeight = FontWeight.Bold)

                unit.guidebookPhrases.forEach { phrase ->
                    val entry = allEntries.firstOrNull { it.id == phrase.entryId }
                    if (entry != null) {
                        val isRight = phrase.speakerIndex % 2 == 1
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isRight) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isRight) SkyBlueTint.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.widthIn(max = 360.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onSpeak(entry.wordFor(pair.target), pair.target) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", tint = SkyBlue)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        MultilingualText(
                                            text = entry.wordFor(pair.target),
                                            language = pair.target,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = entry.translitOrIpaFor(pair.target),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        MultilingualText(
                                            text = entry.wordFor(pair.source),
                                            language = pair.source,
                                            fontSize = 14.sp,
                                            color = FeatherGreenDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Grammar Tip Table
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("TIP: ${unit.grammarTipTitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FeatherGreenDark)
                        Spacer(Modifier.height(6.dp))
                        Text(unit.grammarTipBody, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        // 4-Language Comparison Table
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text("Language", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Text("Script", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Text("Key Word", Modifier.weight(1.2f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                        val sample = allEntries.firstOrNull { it.id == unit.guidebookPhrases.firstOrNull()?.entryId }
                        AppLanguage.entries.forEach { lang ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(lang.englishName, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                Text(if (lang.isRtl) "RTL" else "LTR", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                Box(modifier = Modifier.weight(1.2f)) {
                                    if (sample != null) {
                                        MultilingualText(
                                            text = sample.wordFor(lang),
                                            language = lang,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                EduLingoPrimaryButton(
                    text = "Start Unit Practice",
                    onClick = onStartFirstLesson,
                    testTag = "guidebook_start_lesson"
                )
            }
        }
    }
}

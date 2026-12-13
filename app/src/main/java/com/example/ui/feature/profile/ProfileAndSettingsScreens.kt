package com.example.ui.feature.profile

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.common.DailyGoalOption
import com.example.core.common.LanguagePair
import com.example.core.common.UserPreferencesState
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.LanguagePackEntity
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.components.EduLingoOutlineButton
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.CoralRed
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuestPurple
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    prefs: UserPreferencesState,
    userPhotoUrl: String?,
    userEmail: String?,
    isSignedIn: Boolean,
    isOnline: Boolean,
    pendingSyncCount: Int,
    savedEntries: List<DictionaryEntryEntity>,
    languagePacks: List<LanguagePackEntity>,
    britishEnglish: Boolean,
    onOpenSettings: () -> Unit,
    onOpenCourseSwitcher: () -> Unit,
    onOpenWordDetail: (DictionaryEntryEntity) -> Unit,
    onStartOrResumePack: (LanguagePackEntity) -> Unit,
    onPausePack: (LanguagePackEntity) -> Unit,
    onCancelPack: (LanguagePackEntity) -> Unit,
    onRemovePack: (LanguagePackEntity) -> Unit,
    onSyncNow: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val achievements = remember(prefs, savedEntries.size) {
        CurriculumCatalog.buildAchievements(prefs, savedEntries.size)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Header
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!userPhotoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = userPhotoUrl,
                                contentDescription = "User avatar",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(FeatherGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = prefs.displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prefs.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (isSignedIn) (userEmail ?: "Google Synced") else "Guest Mode (Local Storage)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Level ${prefs.userLevel} • ${prefs.activePair.displayTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_button")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Open Settings")
                        }
                    }
                }
            }

            // Connectivity & Pending Outbox Sync Status
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isOnline && pendingSyncCount == 0) FeatherGreen.copy(alpha = 0.09f) else FlameOrange.copy(alpha = 0.1f),
                    border = BorderStroke(
                        1.dp,
                        if (isOnline && pendingSyncCount == 0) FeatherGreen.copy(alpha = 0.4f) else FlameOrange.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.Sync else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = if (isOnline && pendingSyncCount == 0) FeatherGreen else FlameOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = when {
                                    !isOnline -> "Offline • $pendingSyncCount change(s) queued in local outbox"
                                    pendingSyncCount > 0 -> "Online • $pendingSyncCount change(s) waiting to sync"
                                    isSignedIn -> "All progress synced with Firebase Firestore"
                                    else -> "Online • Guest storage active locally"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (isSignedIn && isOnline && pendingSyncCount > 0) {
                            TextButton(onClick = onSyncNow) {
                                Text("SYNC NOW", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Account & Course Actions
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    EduLingoOutlineButton(
                        text = "Switch Course",
                        onClick = onOpenCourseSwitcher,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_switch_course_btn"
                    )
                    if (isSignedIn) {
                        EduLingoOutlineButton(
                            text = "Sign Out",
                            onClick = onSignOutClick,
                            contentColor = CoralRed,
                            modifier = Modifier.weight(1f),
                            testTag = "profile_signout_btn"
                        )
                    } else {
                        EduLingoPrimaryButton(
                            text = "Sync with Google",
                            onClick = onSignInClick,
                            containerColor = SkyBlue,
                            lipColor = Color(0xFF1899D6),
                            modifier = Modifier.weight(1f),
                            testTag = "profile_google_signin_btn"
                        )
                    }
                }
            }

            // 2x2 Statistics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STATISTICS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileStatCard("${prefs.currentStreak}", "Day Streak", FlameOrange, Modifier.weight(1f))
                        ProfileStatCard("${prefs.totalXp}", "Total XP", AmberGold, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileStatCard("${prefs.completedLessonsCount}", "Lessons Done", FeatherGreen, Modifier.weight(1f))
                        ProfileStatCard("${savedEntries.size}", "Saved Words", SkyBlue, Modifier.weight(1f))
                    }
                }
            }

            // Weekly XP Bar Chart using Canvas
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("WEEKLY XP ACTIVITY", style = MaterialTheme.typography.labelLarge, color = SkyBlue, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        val weekly = prefs.weeklyXpByDay
                        val maxVal = (weekly.maxOrNull() ?: 20).coerceAtLeast(20).toFloat()
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            val barWidth = size.width / (weekly.size * 2f)
                            weekly.forEachIndexed { idx, xp ->
                                val barHeight = ((xp / maxVal) * size.height * 0.85f).coerceAtLeast(8f)
                                val x = (idx * 2f + 0.5f) * barWidth
                                val y = size.height - barHeight
                                drawRoundRect(
                                    color = if (xp > 0) FeatherGreen else Color(0xFFD9E1E5),
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Offline Language Packs Manager
            item {
                Text("OFFLINE LANGUAGE PACKS", style = MaterialTheme.typography.labelLarge, color = FeatherGreen, fontWeight = FontWeight.Bold)
            }
            items(languagePacks, key = { it.packId }) { pack ->
                val isCore = pack.packId == "en" || pack.packId == "bn"
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pack.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    pack.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${pack.entryCount} entries • ${pack.sizeMb} MB • v${pack.version} • ${pack.status}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pack.status == "DOWNLOADED") FeatherGreen else SkyBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (pack.status == "DOWNLOADED") {
                                Icon(Icons.Default.DownloadDone, contentDescription = "Downloaded", tint = FeatherGreen)
                            }
                        }

                        if (pack.status == "DOWNLOADING" || pack.status == "PAUSED") {
                            LinearProgressIndicator(
                                progress = { pack.progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            when (pack.status) {
                                "DOWNLOADING" -> {
                                    AssistChip(
                                        onClick = { onPausePack(pack) },
                                        label = { Text("Pause") },
                                        leadingIcon = { Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("pack_pause_${pack.packId}")
                                    )
                                    AssistChip(
                                        onClick = { onCancelPack(pack) },
                                        label = { Text("Cancel") },
                                        leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("pack_cancel_${pack.packId}")
                                    )
                                }
                                "PAUSED" -> {
                                    AssistChip(
                                        onClick = { onStartOrResumePack(pack) },
                                        label = { Text("Resume") },
                                        leadingIcon = { Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("pack_action_${pack.packId}")
                                    )
                                    AssistChip(
                                        onClick = { onCancelPack(pack) },
                                        label = { Text("Cancel") },
                                        leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("pack_cancel_${pack.packId}")
                                    )
                                }
                                "UPDATE_AVAILABLE" -> {
                                    AssistChip(
                                        onClick = { onStartOrResumePack(pack) },
                                        label = { Text("Update to v${pack.version}") },
                                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("pack_action_${pack.packId}")
                                    )
                                    if (!isCore) {
                                        AssistChip(
                                            onClick = { onRemovePack(pack) },
                                            label = { Text("Remove") },
                                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            modifier = Modifier.testTag("pack_remove_${pack.packId}")
                                        )
                                    }
                                }
                                "DOWNLOADED" -> {
                                    if (!isCore) {
                                        AssistChip(
                                            onClick = { onRemovePack(pack) },
                                            label = { Text("Remove (${pack.sizeMb} MB)") },
                                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            modifier = Modifier.testTag("pack_action_${pack.packId}")
                                        )
                                    } else {
                                        AssistChip(
                                            onClick = { onStartOrResumePack(pack) },
                                            label = { Text("Verify Core Pack") },
                                            leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            modifier = Modifier.testTag("pack_action_${pack.packId}")
                                        )
                                    }
                                }
                                else -> {
                                    AssistChip(
                                        onClick = { onStartOrResumePack(pack) },
                                        label = { Text("Download (${pack.sizeMb} MB)") },
                                        leadingIcon = { Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("pack_action_${pack.packId}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Achievements
            item {
                Text("ACHIEVEMENTS", style = MaterialTheme.typography.labelLarge, color = QuestPurple, fontWeight = FontWeight.Bold)
            }
            items(achievements) { (def, current) ->
                val unlocked = current >= def.targetCount
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (unlocked) Color(def.badgeColorHex) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = if (unlocked) Color(def.badgeColorHex) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(def.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(def.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "${current.coerceAtMost(def.targetCount)}/${def.targetCount}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        SegmentedProgressBar(
                            progress = current.toFloat() / def.targetCount.coerceAtLeast(1),
                            indicatorColor = Color(def.badgeColorHex),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Saved Vocabulary Bookmarks
            if (savedEntries.isNotEmpty()) {
                item {
                    Text("SAVED VOCABULARY (${savedEntries.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                items(savedEntries, key = { "saved_${it.id}" }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenWordDetail(entry) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(entry.englishWord, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${entry.collectionName} • Mastery ${entry.masteryLevel}/3", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Open →", color = SkyBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Edu Lingo — 4 Language Dictionary • Developed by Mohammad Arman",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CourseSwitcherDialog(
    currentPair: LanguagePair,
    onSelectPair: (AppLanguage, AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val allPairs = remember { LanguagePair.allTwelvePairs() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = SkyBlue)
                Spacer(Modifier.width(8.dp))
                Text("Select Course (12 Pairs)")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .height(340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allPairs.forEach { pair ->
                    val selected = pair.id == currentPair.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) SkyBlue else MaterialTheme.colorScheme.outline),
                        color = if (selected) SkyBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectPair(pair.source, pair.target)
                                onDismiss()
                            }
                            .testTag("course_pair_${pair.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(pair.displayTitle, fontWeight = FontWeight.Bold)
                            Text(pair.nativeTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CLOSE") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferencesState,
    britishEnglish: Boolean,
    isSignedIn: Boolean,
    onBack: () -> Unit,
    onUpdateSettings: (
        displayName: String?,
        darkMode: Boolean?,
        soundEffects: Boolean?,
        animationsEnabled: Boolean?,
        motivationalMessages: Boolean?,
        listeningExercises: Boolean?,
        dailyReminders: Boolean?,
        leaderboardOptIn: Boolean?,
        dailyGoalXp: Int?
    ) -> Unit,
    onToggleBritishEnglish: (Boolean) -> Unit,
    onExportJson: () -> String,
    onClearLocalData: () -> Unit,
    onDeleteCloudAccount: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var nameDraft by remember(prefs.displayName) { mutableStateOf(prefs.displayName) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account & Progress?") },
            text = { Text("This clears your local progress and, if signed in, removes your Firestore profile, saved words, and leaderboard entry.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCloudAccount()
                    }
                ) {
                    Text("DELETE", color = CoralRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("CANCEL") }
            }
        )
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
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
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Display Name") },
                    trailingIcon = {
                        TextButton(onClick = { onUpdateSettings(nameDraft, null, null, null, null, null, null, null, null) }) {
                            Text("SAVE")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("DAILY XP GOAL", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DailyGoalOption.entries.forEach { goal ->
                        FilterChip(
                            selected = prefs.dailyGoalXp == goal.xpTarget,
                            onClick = { onUpdateSettings(null, null, null, null, null, null, null, null, goal.xpTarget) },
                            label = { Text("${goal.xpTarget} XP") }
                        )
                    }
                }

                SettingSwitchRow("Dark Mode", prefs.darkMode, "setting_dark_mode") {
                    onUpdateSettings(null, it, null, null, null, null, null, null, null)
                }
                SettingSwitchRow("British English Pronunciation (UK/US)", britishEnglish, "setting_uk_english", onToggleBritishEnglish)
                SettingSwitchRow("Sound Effects", prefs.soundEffects, "setting_sound_effects") {
                    onUpdateSettings(null, null, it, null, null, null, null, null, null)
                }
                SettingSwitchRow("Animations", prefs.animationsEnabled, "setting_animations") {
                    onUpdateSettings(null, null, null, it, null, null, null, null, null)
                }
                SettingSwitchRow("Motivational Messages", prefs.motivationalMessages, "setting_motivational") {
                    onUpdateSettings(null, null, null, null, it, null, null, null, null)
                }
                SettingSwitchRow("Listening Exercises", prefs.listeningExercises, "setting_listening") {
                    onUpdateSettings(null, null, null, null, null, it, null, null, null)
                }
                SettingSwitchRow("Daily Reminders", prefs.dailyReminders, "setting_reminders") {
                    onUpdateSettings(null, null, null, null, null, null, it, null, null)
                }
                SettingSwitchRow("Public Leaderboard Opt-In", prefs.leaderboardOptIn, "setting_leaderboard") {
                    onUpdateSettings(null, null, null, null, null, null, null, it, null)
                }

                EduLingoOutlineButton(
                    text = "Export Learning Data (JSON)",
                    onClick = {
                        val payload = onExportJson()
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Edu Lingo Backup")
                            putExtra(Intent.EXTRA_TEXT, payload)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export Edu Lingo Progress"))
                    },
                    testTag = "settings_export_json"
                )

                EduLingoOutlineButton(
                    text = "Reset Local Progress",
                    contentColor = FlameOrange,
                    onClick = onClearLocalData,
                    testTag = "settings_clear_local"
                )

                if (isSignedIn) {
                    EduLingoOutlineButton(
                        text = "Delete Cloud Account Data",
                        contentColor = CoralRed,
                        onClick = { showDeleteConfirm = true },
                        testTag = "settings_delete_account"
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Edu Lingo — 4 Language Dictionary • Developed by Mohammad Arman",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

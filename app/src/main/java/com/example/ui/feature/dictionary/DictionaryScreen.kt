package com.example.ui.feature.dictionary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.common.DataProvenance
import com.example.core.common.UiState
import com.example.core.common.UserPreferencesState
import com.example.core.database.DictionaryEntryEntity
import com.example.core.network.ExternalDictionaryResult
import com.example.ui.components.EduLingoOutlineButton
import com.example.ui.components.EduLingoPrimaryButton
import com.example.ui.components.MultilingualText
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.CoralRed
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenDark
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.QuestPurple
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DictionaryScreen(
    prefs: UserPreferencesState,
    searchQuery: String,
    selectedSearchLang: AppLanguage?,
    detectedSearchLang: AppLanguage,
    searchSuggestions: List<String>,
    isOnline: Boolean,
    results: List<DictionaryEntryEntity>,
    selectedEntry: DictionaryEntryEntity?,
    universalLookupState: UiState<DictionaryEntryEntity?>,
    externalLookupState: UiState<ExternalDictionaryResult?>,
    deepGrammarState: UiState<String>,
    searchUsageState: UiState<String>,
    onSearchQueryChange: (String) -> Unit,
    onSearchLangChange: (AppLanguage?) -> Unit,
    onPerformUniversalLookup: (String) -> Unit,
    onSelectEntry: (DictionaryEntryEntity) -> Unit,
    onCloseEntry: () -> Unit,
    onSpeak: (String, AppLanguage, Boolean, String?) -> Unit,
    onToggleSave: (DictionaryEntryEntity, String) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onMarkReview: (DictionaryEntryEntity, Boolean) -> Unit,
    onPracticeWord: (DictionaryEntryEntity) -> Unit,
    onLookupExternal: (String, AppLanguage) -> Unit,
    onRequestDeepGrammar: (String, AppLanguage, AppLanguage) -> Unit,
    onRequestSearchUsage: (String, AppLanguage) -> Unit,
    onReportWordIssue: (String, String, String, String) -> Unit
) {
    if (selectedEntry != null) {
        WordDetailView(
            entry = selectedEntry,
            prefs = prefs,
            isOnline = isOnline,
            externalLookupState = externalLookupState,
            deepGrammarState = deepGrammarState,
            searchUsageState = searchUsageState,
            onBack = onCloseEntry,
            onSpeak = onSpeak,
            onToggleSave = onToggleSave,
            onUpdateNote = onUpdateNote,
            onMarkReview = onMarkReview,
            onPracticeWord = { onPracticeWord(selectedEntry) },
            onLookupExternal = onLookupExternal,
            onRequestDeepGrammar = onRequestDeepGrammar,
            onRequestSearchUsage = onRequestSearchUsage,
            onReportWordIssue = onReportWordIssue
        )
        return
    }

    var selectedCategory by remember { mutableStateOf("All") }
    var filterSavedOnly by remember { mutableStateOf(false) }

    val categories = remember(results) {
        listOf("All", "Trending") + results.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val displayed = remember(results, selectedCategory, filterSavedOnly) {
        results.filter { entry ->
            val catOk = when (selectedCategory) {
                "All" -> true
                "Trending" -> entry.isTrending
                else -> entry.category == selectedCategory
            }
            val savedOk = !filterSavedOnly || entry.isSaved
            catOk && savedOk
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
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
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_dictionary),
                            contentDescription = "4 Language Dictionary banner",
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("4-Language Dictionary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                "Bangla, English, Arabic & Urdu • Diacritic-Tolerant Offline Search + Live Wiktionary",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dictionary_search_input"),
                    placeholder = { Text("Search in Bangla, English, Arabic, or Urdu...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SkyBlue) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Language scope filter (Auto-detect or explicit 4 languages)
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedSearchLang == null,
                        onClick = { onSearchLangChange(null) },
                        label = {
                            Text(
                                if (searchQuery.isNotBlank()) "Auto (${detectedSearchLang.shortBadge})" else "Auto"
                            )
                        },
                        modifier = Modifier.testTag("dict_lang_auto")
                    )
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedSearchLang == lang,
                            onClick = { onSearchLangChange(lang) },
                            label = { Text(lang.nativeName) },
                            modifier = Modifier.testTag("dict_lang_${lang.code}")
                        )
                    }
                }
            }

            // Did you mean typo suggestions
            if (searchSuggestions.isNotEmpty() && searchQuery.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SkyBlue.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Did you mean?",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBlue,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                searchSuggestions.forEach { suggestion ->
                                    AssistChip(
                                        onClick = { onSearchQueryChange(suggestion) },
                                        label = {
                                            MultilingualText(
                                                text = suggestion,
                                                language = detectedSearchLang,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Universal Live 4-Language Lookup CTA when user searches a term
            if (searchQuery.trim().length >= 2) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.5.dp, SkyBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isOnline) "Search Online Lexicon (4 Languages)" else "Offline Cache Mode",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isOnline) {
                                            "Query live Wiktionary, Free Dictionary & cross-language sources for \"${searchQuery.trim()}\""
                                        } else {
                                            "Showing cached offline lexicon only. Connect to look up new online words."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!isOnline) {
                                    Icon(Icons.Default.CloudOff, contentDescription = "Offline", tint = FlameOrange)
                                }
                            }

                            if (isOnline) {
                                EduLingoOutlineButton(
                                    text = "Lookup \"${searchQuery.trim()}\" Online",
                                    onClick = { onPerformUniversalLookup(searchQuery) },
                                    testTag = "dict_universal_online_btn"
                                )
                            }

                            when (universalLookupState) {
                                is UiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text("Resolving 4-language definitions & translations...", style = MaterialTheme.typography.bodySmall)
                                }
                                is UiState.Success -> {
                                    universalLookupState.data?.let { resolved ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.5.dp, FeatherGreen),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectEntry(resolved) }
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    "${resolved.provenanceEnum().badgeLabel} • Cached Offline",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = FeatherGreenDark,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    listOf(resolved.englishWord, resolved.banglaWord, resolved.arabicWord, resolved.urduWord)
                                                        .filter { it.isNotBlank() }
                                                        .joinToString("  •  "),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (resolved.englishDefinition.isNotBlank()) {
                                                    Text(resolved.englishDefinition, style = MaterialTheme.typography.bodySmall)
                                                }
                                                Text("Tap to open full entry →", style = MaterialTheme.typography.labelSmall, color = SkyBlue)
                                            }
                                        }
                                    }
                                }
                                is UiState.Error -> Text(
                                    universalLookupState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralRed
                                )
                                UiState.Idle -> {}
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filterSavedOnly,
                            onClick = { filterSavedOnly = !filterSavedOnly },
                            label = { Text("Saved") },
                            leadingIcon = {
                                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("dictionary_filter_saved")
                        )
                    }
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("dictionary_cat_$cat")
                        )
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No local dictionary entries match \"$searchQuery\".", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Try another script, tap a spelling suggestion, or use the Online Lexicon lookup above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(displayed, key = { it.id }) { entry ->
                    val prov = entry.provenanceEnum()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectEntry(entry) }
                            .testTag("dictionary_entry_${entry.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.englishWord.ifBlank { entry.banglaWord }}  •  ${entry.partOfSpeech}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = listOf(entry.englishIpa, entry.category, prov.badgeLabel)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (prov == DataProvenance.VERIFIED_LEXICON || prov == DataProvenance.ADMIN_PUBLISHED) {
                                            FeatherGreenDark
                                        } else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    val spokenTarget = entry.wordFor(prefs.learningLanguage).ifBlank { entry.englishWord }
                                    IconButton(
                                        onClick = { onSpeak(spokenTarget, prefs.learningLanguage, false, entry.audioUrl.ifBlank { null }) }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Pronounce word", tint = SkyBlue)
                                    }
                                    IconButton(
                                        onClick = { onToggleSave(entry, entry.collectionName) },
                                        modifier = Modifier.testTag("save_word_${entry.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (entry.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = if (entry.isSaved) "Remove bookmark" else "Save word",
                                            tint = if (entry.isSaved) FeatherGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (entry.englishDefinition.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = entry.englishDefinition,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(AppLanguage.BANGLA, AppLanguage.ARABIC, AppLanguage.URDU).forEach { lang ->
                                    val word = entry.wordFor(lang)
                                    if (word.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            MultilingualText(
                                                text = word,
                                                language = lang,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordDetailView(
    entry: DictionaryEntryEntity,
    prefs: UserPreferencesState,
    isOnline: Boolean,
    externalLookupState: UiState<ExternalDictionaryResult?>,
    deepGrammarState: UiState<String>,
    searchUsageState: UiState<String>,
    onBack: () -> Unit,
    onSpeak: (String, AppLanguage, Boolean, String?) -> Unit,
    onToggleSave: (DictionaryEntryEntity, String) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onMarkReview: (DictionaryEntryEntity, Boolean) -> Unit,
    onPracticeWord: () -> Unit,
    onLookupExternal: (String, AppLanguage) -> Unit,
    onRequestDeepGrammar: (String, AppLanguage, AppLanguage) -> Unit,
    onRequestSearchUsage: (String, AppLanguage) -> Unit,
    onReportWordIssue: (String, String, String, String) -> Unit
) {
    BackHandler { onBack() }
    var noteDraft by remember(entry.id) { mutableStateOf(entry.userNote) }
    var collectionDraft by remember(entry.id) { mutableStateOf(entry.collectionName) }
    var showReportDialog by remember(entry.id) { mutableStateOf(false) }
    var reportReason by remember(entry.id) { mutableStateOf("") }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Missing or Incorrect Data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Help Mohammad Arman & editors improve \"${entry.englishWord.ifBlank { entry.banglaWord }}\".",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("What needs fixing? (translation, script, POS, audio)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReportWordIssue(
                            entry.id,
                            entry.englishWord.ifBlank { entry.banglaWord },
                            prefs.learningLanguage.code,
                            reportReason
                        )
                        reportReason = ""
                        showReportDialog = false
                    },
                    enabled = reportReason.isNotBlank(),
                    modifier = Modifier.testTag("submit_word_report_btn")
                ) {
                    Text("SUBMIT REPORT", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("CANCEL") }
            }
        )
    }

    val prov = entry.provenanceEnum()
    val senses = remember(entry.id, entry.sensesJson) { entry.parsedSenses() }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("word_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to dictionary")
                    }
                    Column {
                        Text(entry.englishWord.ifBlank { entry.banglaWord }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${entry.partOfSpeech} • ${prov.badgeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = { showReportDialog = true },
                        modifier = Modifier.testTag("detail_report_issue_button")
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = "Report content issue", tint = FlameOrange)
                    }
                    IconButton(
                        onClick = { onToggleSave(entry, collectionDraft) },
                        modifier = Modifier.testTag("detail_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (entry.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save word",
                            tint = if (entry.isSaved) FeatherGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Provenance Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FeatherGreen.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, FeatherGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = FeatherGreenDark, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(prov.badgeLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = FeatherGreenDark)
                            Text(prov.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // 4-Language Meanings & Scripts Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("4-LANGUAGE LEXICON & CLASSIFICATION", style = MaterialTheme.typography.labelLarge, color = FeatherGreenDark, fontWeight = FontWeight.Bold)
                        AppLanguage.entries.forEachIndexed { idx, lang ->
                            val word = entry.wordFor(lang)
                            val translit = entry.translitOrIpaFor(lang)
                            val def = entry.definitionFor(lang)
                            val example = entry.exampleFor(lang)
                            val posLabel = entry.posLabelFor(lang)
                            if (idx > 0) HorizontalDivider()
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${lang.englishName} (${lang.nativeName}) • $posLabel",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SkyBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (word.isNotBlank()) {
                                            MultilingualText(
                                                text = word,
                                                language = lang,
                                                fontSize = 21.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Text(
                                                "Translation not yet available in this bundle",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (translit.isNotBlank()) {
                                            Text(
                                                text = translit,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (word.isNotBlank()) {
                                        Row {
                                            val audioUrl = if (lang == AppLanguage.ENGLISH) entry.audioUrl.ifBlank { null } else null
                                            IconButton(onClick = { onSpeak(word, lang, false, audioUrl) }) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak ${lang.englishName}", tint = SkyBlue)
                                            }
                                            IconButton(onClick = { onSpeak(word, lang, true, null) }) {
                                                Icon(Icons.Default.SlowMotionVideo, contentDescription = "Speak slow ${lang.englishName}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                                if (def.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    MultilingualText(text = def, language = lang, fontSize = 14.sp)
                                }
                                if (example.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        MultilingualText(
                                            text = example,
                                            language = lang,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Multi-sense contextual meanings (if present)
                if (senses.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("MULTIPLE MEANINGS & CONTEXTS", style = MaterialTheme.typography.labelLarge, color = SkyBlue, fontWeight = FontWeight.Bold)
                            senses.forEachIndexed { idx, sense ->
                                if (idx > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        listOf(
                                            sense.englishPos.ifBlank { sense.partOfSpeech },
                                            sense.banglaPos,
                                            sense.arabicPos,
                                            sense.urduPos,
                                            sense.contextTag
                                        ).filter { it.isNotBlank() }.joinToString(" • "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = QuestPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (sense.englishDefinition.isNotBlank()) {
                                        Text("${idx + 1}. ${sense.englishDefinition}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (sense.banglaDefinition.isNotBlank()) {
                                        MultilingualText(sense.banglaDefinition, AppLanguage.BANGLA, fontSize = 14.sp)
                                    }
                                    if (sense.arabicDefinition.isNotBlank()) {
                                        MultilingualText(sense.arabicDefinition, AppLanguage.ARABIC, fontSize = 14.sp)
                                    }
                                    if (sense.urduDefinition.isNotBlank()) {
                                        MultilingualText(sense.urduDefinition, AppLanguage.URDU, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Morphological Metadata & Study Notes (hide blank fields gracefully)
                val morphFields = listOfNotNull(
                    entry.pluralForm.takeIf { it.isNotBlank() }?.let { "Plural Form" to it },
                    entry.singularForm.takeIf { it.isNotBlank() }?.let { "Singular Form" to it },
                    entry.arabicRoot.takeIf { it.isNotBlank() }?.let { "Arabic Root (جذر)" to it },
                    entry.arabicGender.takeIf { it.isNotBlank() }?.let { "Arabic Gender" to it },
                    entry.urduGender.takeIf { it.isNotBlank() }?.let { "Urdu Gender" to it },
                    entry.wordFormsCsv.takeIf { it.isNotBlank() }?.let { "Word Forms & Inflections" to it },
                    entry.verbConjugationsJson.takeIf { it.isNotBlank() }?.let { "Verb Conjugations" to it },
                    entry.synonymsCsv.takeIf { it.isNotBlank() }?.let { "Synonyms" to it },
                    entry.antonymsCsv.takeIf { it.isNotBlank() }?.let { "Antonyms" to it },
                    entry.relatedWordsCsv.takeIf { it.isNotBlank() }?.let { "Related Vocabulary" to it },
                    entry.etymology.takeIf { it.isNotBlank() }?.let { "Etymology" to it },
                    entry.grammarNote.takeIf { it.isNotBlank() }?.let { "Grammar Note" to it }
                )

                if (morphFields.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("GRAMMAR, MORPHOLOGY & STUDY NOTES", style = MaterialTheme.typography.labelLarge, color = QuestPurple, fontWeight = FontWeight.Bold)
                            morphFields.forEach { (label, value) ->
                                Column {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    Text(value, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // Live Wiktionary Lookup & Gemini AI Features (FlowRow prevents overflow)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("LIVE LOOKUP & AI INSIGHTS", style = MaterialTheme.typography.labelLarge, color = SkyBlue, fontWeight = FontWeight.Bold)

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AssistChip(
                                onClick = { onLookupExternal(entry.englishWord, AppLanguage.ENGLISH) },
                                enabled = isOnline && entry.englishWord.isNotBlank(),
                                label = { Text("Wiktionary API") },
                                leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("detail_wiktionary_btn")
                            )
                            AssistChip(
                                onClick = {
                                    onRequestDeepGrammar(
                                        entry.englishWord.ifBlank { entry.wordFor(prefs.learningLanguage) },
                                        prefs.nativeLanguage,
                                        prefs.learningLanguage
                                    )
                                },
                                label = { Text("AI Grammar") },
                                leadingIcon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("detail_ai_grammar_btn")
                            )
                            AssistChip(
                                onClick = { onRequestSearchUsage(entry.wordFor(prefs.learningLanguage), prefs.learningLanguage) },
                                label = { Text("Usage") },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("detail_ai_usage_btn")
                            )
                        }

                        when (externalLookupState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            is UiState.Success -> {
                                externalLookupState.data?.let { res ->
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(res.sourceLabel, style = MaterialTheme.typography.labelSmall, color = SkyBlue, fontWeight = FontWeight.Bold)
                                            res.phonetic?.let { Text("Phonetic: $it", style = MaterialTheme.typography.bodySmall) }
                                            res.definitions.forEach { d -> Text("• $d", style = MaterialTheme.typography.bodySmall) }
                                            res.audioUrl?.let { audioUrl ->
                                                TextButton(onClick = { onSpeak(res.word, AppLanguage.ENGLISH, false, audioUrl) }) {
                                                    Text("Play Wiktionary Pronunciation Audio")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            is UiState.Error -> Text(externalLookupState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            UiState.Idle -> {}
                        }

                        when (deepGrammarState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            is UiState.Success -> {
                                Surface(color = QuestPurple.copy(alpha = 0.08f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(deepGrammarState.data, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }
                            is UiState.Error -> Text(deepGrammarState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            UiState.Idle -> {}
                        }

                        when (searchUsageState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            is UiState.Success -> {
                                Surface(color = SkyBlue.copy(alpha = 0.08f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(searchUsageState.data, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }
                            is UiState.Error -> Text(searchUsageState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            UiState.Idle -> {}
                        }
                    }
                }

                // Collection, Study Note & Spaced Repetition (FlowRow prevents chip overflow)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("PERSONAL STUDY NOTE & COLLECTION", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Favorites", "Travel", "Academic", "Daily").forEach { col ->
                                FilterChip(
                                    selected = collectionDraft == col,
                                    onClick = {
                                        collectionDraft = col
                                        if (entry.isSaved) onToggleSave(entry.copy(isSaved = false), col)
                                    },
                                    label = { Text(col) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            label = { Text("Custom mnemonic or note") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            EduLingoOutlineButton(
                                text = "Save Note",
                                onClick = { onUpdateNote(entry.id, noteDraft) },
                                modifier = Modifier.weight(1f),
                                testTag = "detail_save_note_btn"
                            )
                            EduLingoOutlineButton(
                                text = "Need Review",
                                onClick = { onMarkReview(entry, false) },
                                modifier = Modifier.weight(1f),
                                testTag = "detail_need_review_btn"
                            )
                        }
                        EduLingoPrimaryButton(
                            text = "Practice This Word",
                            onClick = onPracticeWord,
                            testTag = "detail_practice_word_btn"
                        )
                    }
                }
            }
        }
    }
}

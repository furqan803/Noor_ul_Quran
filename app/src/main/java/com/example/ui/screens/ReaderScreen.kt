package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioPhase
import com.example.data.audio.AudioPlayerState
import com.example.data.local.CollectionEntity
import com.example.data.local.NoteEntity
import com.example.data.model.Ayah
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderViewMode
import com.example.data.model.ReadingTheme
import com.example.data.model.ReciterOption
import com.example.data.model.SurahInfo
import com.example.data.model.SurahWithAyahs
import com.example.data.model.UrduFontChoice
import com.example.data.model.UrduTranslator
import com.example.ui.components.AyahCard
import com.example.ui.components.LiveUrduTranslationCard
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.MushafFlowCard
import com.example.ui.components.SurahHeroHeader
import com.example.ui.theme.LocalAasanColors
import com.example.ui.theme.ScheherazadeQuranFontFamily
import com.example.ui.theme.urduFontFamilyFor
import com.example.ui.viewmodel.ReaderMode
import com.example.ui.viewmodel.ReaderUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed interface ReaderListItem {
    val key: String

    data class Header(
        val surah: SurahInfo,
        val showBismillah: Boolean
    ) : ReaderListItem {
        override val key: String = "header_${surah.id}"
    }

    data class MushafBlock(
        val surah: SurahInfo,
        val ayahs: List<Ayah>
    ) : ReaderListItem {
        override val key: String = "mushaf_${surah.id}"
    }

    data class AyahItem(
        val surah: SurahInfo,
        val ayah: Ayah,
        val allInSurah: List<Ayah>
    ) : ReaderListItem {
        override val key: String = "ayah_${ayah.globalNumber}"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    bookmarkedIds: Set<Int>,
    bookmarkedSurahIds: Set<Int>,
    notesMap: Map<Int, NoteEntity>,
    collections: List<CollectionEntity>,
    settings: ReaderSettings,
    audioState: AudioPlayerState,
    isSectionDownloaded: (SurahWithAyahs) -> Boolean,
    onBack: () -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onNavigateParah: (Int) -> Unit,
    onJumpToAyah: (Int, Int) -> Unit,
    onToggleBookmark: (SurahInfo, Ayah) -> Unit,
    onToggleSurahBookmark: (SurahInfo) -> Unit,
    onMarkLastRead: (SurahInfo, Ayah) -> Unit,
    onSaveNote: (SurahInfo, Ayah, String) -> Unit,
    onAddToCollection: (Long, SurahInfo, Ayah) -> Unit,
    onCreateAndAddToCollection: (String, SurahInfo, Ayah) -> Unit,
    onPlayFromAyah: (SurahInfo, List<Ayah>, Ayah) -> Unit,
    onPlaySection: (SurahWithAyahs) -> Unit,
    onDownloadSectionOffline: (SurahWithAyahs) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onToggleRepeat: () -> Unit,
    onStopAudio: () -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onUrduFontSizeChange: (Float) -> Unit,
    onShowUrduChange: (Boolean) -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onTranslatorChange: (UrduTranslator) -> Unit,
    onUrduFontChange: (UrduFontChoice) -> Unit,
    onViewModeChange: (ReaderViewMode) -> Unit,
    onReciterChange: (ReciterOption) -> Unit,
    onPlayUrduAudioChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showJumpAyahDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var editingNoteFor by remember { mutableStateOf<Pair<SurahInfo, Ayah>?>(null) }
    var collectingAyah by remember { mutableStateOf<Pair<SurahInfo, Ayah>?>(null) }

    var autoScrollActive by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableFloatStateOf(1f) }
    val listState = rememberLazyListState()

    LaunchedEffect(autoScrollActive, autoScrollSpeed) {
        if (autoScrollActive) {
            while (autoScrollActive) {
                listState.dispatchRawDelta(1.8f * autoScrollSpeed)
                delay(28)
            }
        }
    }

    val primarySection = (uiState as? ReaderUiState.Ready)?.sections?.firstOrNull()
    val isPrimarySurahBookmarked = primarySection?.surah?.id?.let { it in bookmarkedSurahIds } == true
    val isDownloading = audioState.downloadProgress != null
    val alreadyDownloaded = primarySection?.let { isSectionDownloaded(it) } == true

    // Calculate live scroll progress fraction for top progress bar (matches screenshot 184717)
    val scrollProgress by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            if (total <= 1) 0f
            else (listState.firstVisibleItemIndex.toFloat() / (total - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.headerTop)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.headerContent
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = primarySection != null) { showJumpAyahDialog = true }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        when (uiState) {
                            is ReaderUiState.Ready -> {
                                Column {
                                    Text(
                                        text = uiState.titleEn,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.headerContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val liveSubtitle = if (audioState.isActive && audioState.currentAyah != null) {
                                        val phaseLabel = if (audioState.phase == AudioPhase.URDU) "Urdu Translation" else "Recitation"
                                        "Ayah ${audioState.currentAyah.numberInSurah} / ${audioState.totalAyahs} · $phaseLabel"
                                    } else {
                                        uiState.subtitle
                                    }
                                    Text(
                                        text = liveSubtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                                        color = colors.headerContentMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            else -> Text(
                                text = "Noor-ul-Quran",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.headerContent
                            )
                        }
                    }

                    // Clean 4-icon toolbar matching screenshots 184717 & 180021
                    if (primarySection != null) {
                        IconButton(
                            onClick = { showJumpAyahDialog = true },
                            modifier = Modifier.testTag("reader_jump_ayah_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = "Jump to Ayah",
                                tint = colors.headerContent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Display Settings",
                            tint = colors.headerContent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    val readyFlatItems = remember(uiState, settings.readerViewMode) {
                        val ready = uiState as? ReaderUiState.Ready ?: return@remember emptyList<ReaderListItem>()
                        buildList {
                            ready.sections.forEach { section ->
                                val startsAtBeginning = section.ayahs.firstOrNull()?.numberInSurah == 1
                                val showBismillah = startsAtBeginning &&
                                    section.surah.id != 1 &&
                                    section.surah.id != 9
                                add(ReaderListItem.Header(section.surah, showBismillah))

                                if (settings.readerViewMode == ReaderViewMode.MUSHAF) {
                                    add(ReaderListItem.MushafBlock(section.surah, section.ayahs))
                                } else {
                                    section.ayahs.forEach { ayah ->
                                        add(ReaderListItem.AyahItem(section.surah, ayah, section.ayahs))
                                    }
                                }
                            }
                        }
                    }

                    if (primarySection != null) {
                        IconButton(
                            onClick = {
                                val visibleItem = readyFlatItems.getOrNull(listState.firstVisibleItemIndex)
                                if (visibleItem is ReaderListItem.AyahItem) {
                                    onPlayFromAyah(visibleItem.surah, visibleItem.allInSurah, visibleItem.ayah)
                                } else {
                                    onPlaySection(primarySection)
                                }
                            },
                            modifier = Modifier.testTag("reader_play_surah_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = "Listen to Audio",
                                tint = colors.headerContent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("reader_overflow_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More Options",
                                    tint = colors.headerContent,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(if (isPrimarySurahBookmarked) "Remove Surah Bookmark" else "Bookmark Surah")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isPrimarySurahBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        onToggleSurahBookmark(primarySection.surah)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when {
                                                isDownloading -> "Downloading Audio..."
                                                alreadyDownloaded -> "Audio Downloaded Offline"
                                                else -> "Download Surah Audio Offline"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (alreadyDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (!isDownloading) {
                                            onDownloadSectionOffline(primarySection)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Downloading ${primarySection.surah.englishName} audio...")
                                            }
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Change Reciter") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Headphones, contentDescription = null)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showReciterSheet = true
                                    }
                                )
                            }
                        }
                    }
                }

                // Thin reading progress line directly under header (matches screenshot 184717)
                LinearProgressIndicator(
                    progress = { scrollProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = colors.headerContent.copy(alpha = 0.85f),
                    trackColor = colors.headerContent.copy(alpha = 0.16f)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (uiState) {
                is ReaderUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                is ReaderUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(uiState.message, color = MaterialTheme.colorScheme.error)
                    }
                }

                is ReaderUiState.Ready -> {
                    val flatItems = remember(uiState.sections, settings.readerViewMode) {
                        buildList {
                            uiState.sections.forEach { section ->
                                val startsAtBeginning = section.ayahs.firstOrNull()?.numberInSurah == 1
                                val showBismillah = startsAtBeginning &&
                                    section.surah.id != 1 &&
                                    section.surah.id != 9
                                add(ReaderListItem.Header(section.surah, showBismillah))

                                if (settings.readerViewMode == ReaderViewMode.MUSHAF) {
                                    add(ReaderListItem.MushafBlock(section.surah, section.ayahs))
                                } else {
                                    section.ayahs.forEach { ayah ->
                                        add(ReaderListItem.AyahItem(section.surah, ayah, section.ayahs))
                                    }
                                }
                            }
                        }
                    }

                    var expandedAyahGlobal by remember(uiState) {
                        mutableStateOf<Int?>(null)
                    }
                    val urduOffsetsByGlobal = remember(uiState) { mutableStateMapOf<Int, Int>() }
                    val mushafLineYByGlobal = remember(uiState) { mutableStateMapOf<Int, Int>() }

                    LaunchedEffect(uiState.scrollToGlobalAyah, flatItems) {
                        val target = uiState.scrollToGlobalAyah ?: return@LaunchedEffect
                        val idx = flatItems.indexOfFirst {
                            it is ReaderListItem.AyahItem && it.ayah.globalNumber == target
                        }
                        if (idx >= 0) {
                            listState.scrollToItem(idx)
                        }
                    }

                    // Keep the screen smoothly scrolled to the exact Ayah & phase (Arabic vs Urdu translation) being recited
                    val activeAudioGlobal = if (audioState.isActive) audioState.currentAyah?.globalNumber else null
                    val activeAudioPhase = if (audioState.isActive) audioState.phase else null
                    val activeUrduOffsetPx = activeAudioGlobal?.let { urduOffsetsByGlobal[it] } ?: 0
                    val activeMushafLineYPx = activeAudioGlobal?.let { mushafLineYByGlobal[it] } ?: 0

                    suspend fun scrollToActiveAudioTarget() {
                        val targetGlobal = activeAudioGlobal ?: return
                        if (settings.readerViewMode == ReaderViewMode.MUSHAF) {
                            val mushafIdx = flatItems.indexOfFirst {
                                it is ReaderListItem.MushafBlock && it.ayahs.any { a -> a.globalNumber == targetGlobal }
                            }
                            if (mushafIdx >= 0) {
                                val lineY = mushafLineYByGlobal[targetGlobal] ?: 0
                                listState.animateScrollToItem(
                                    index = mushafIdx,
                                    scrollOffset = (lineY - 56).coerceAtLeast(0)
                                )
                            }
                            return
                        }

                        val idx = flatItems.indexOfFirst {
                            it is ReaderListItem.AyahItem && it.ayah.globalNumber == targetGlobal
                        }
                        if (idx >= 0) {
                            if (activeAudioPhase == AudioPhase.URDU) {
                                val urduTop = urduOffsetsByGlobal[targetGlobal] ?: 0
                                val scrollOffset = if (urduTop > 220) {
                                    (urduTop - 36).coerceAtLeast(0)
                                } else {
                                    0
                                }
                                listState.animateScrollToItem(index = idx, scrollOffset = scrollOffset)
                            } else {
                                listState.animateScrollToItem(index = idx, scrollOffset = 0)
                            }
                        }
                    }

                    LaunchedEffect(activeAudioGlobal) {
                        if (activeAudioGlobal != null) {
                            autoScrollActive = false
                            val currentSurah = audioState.currentSurah
                            val currentAyah = audioState.currentAyah
                            if (currentSurah != null && currentAyah != null) {
                                onMarkLastRead(currentSurah, currentAyah)
                            }
                        }
                    }

                    LaunchedEffect(activeAudioGlobal, activeAudioPhase, flatItems, settings.readerViewMode) {
                        if (activeAudioGlobal == null) return@LaunchedEffect
                        if (activeAudioPhase == AudioPhase.URDU) {
                            delay(60)
                        }
                        scrollToActiveAudioTarget()
                    }

                    // Secondary sync once Urdu section layout position is measured for a newly composed tall Ayah card
                    LaunchedEffect(activeAudioGlobal, activeAudioPhase, activeUrduOffsetPx, settings.readerViewMode) {
                        if (activeAudioGlobal == null || settings.readerViewMode == ReaderViewMode.MUSHAF) return@LaunchedEffect
                        if (activeAudioPhase == AudioPhase.URDU && activeUrduOffsetPx > 220) {
                            scrollToActiveAudioTarget()
                        }
                    }

                    // Secondary sync for Mushaf mode once exact line Y coordinate is computed by TextLayoutResult
                    LaunchedEffect(activeAudioGlobal, activeMushafLineYPx, settings.readerViewMode) {
                        if (activeAudioGlobal == null || settings.readerViewMode != ReaderViewMode.MUSHAF) return@LaunchedEffect
                        if (activeMushafLineYPx > 0) {
                            scrollToActiveAudioTarget()
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        // Clean understated View Mode Tab Strip (Word by Word | Translation | Mushaf | Dual Urdu)
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ReaderViewMode.entries.forEach { mode ->
                                        val selected = settings.readerViewMode == mode
                                        Surface(
                                            onClick = {
                                                autoScrollActive = false
                                                onViewModeChange(mode)
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) colors.pillBg else Color.Transparent,
                                            border = if (selected) null else BorderStroke(0.7.dp, colors.cardDivider),
                                            modifier = Modifier.testTag("view_mode_${mode.name.lowercase()}")
                                        ) {
                                            Text(
                                                text = mode.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                ),
                                                color = if (selected) colors.pillContent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = colors.cardDivider)
                            }
                        }

                        if (audioState.downloadProgress != null) {
                            val (done, total) = audioState.downloadProgress
                            Surface(
                                color = colors.pillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Downloading offline audio: $done / $total files...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.pillContent,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 12.dp,
                                    end = 12.dp,
                                    top = 12.dp,
                                    bottom = when {
                                        audioState.isActive && settings.readerViewMode == ReaderViewMode.MUSHAF && audioState.phase == AudioPhase.URDU -> 420.dp
                                        audioState.isActive -> 320.dp
                                        else -> 96.dp
                                    }
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(flatItems, key = { it.key }) { item ->
                                    when (item) {
                                        is ReaderListItem.Header -> {
                                            SurahHeroHeader(
                                                surah = item.surah,
                                                showBismillah = item.showBismillah,
                                                settings = settings
                                            )
                                        }

                                        is ReaderListItem.MushafBlock -> {
                                            MushafFlowCard(
                                                ayahs = item.ayahs,
                                                settings = settings,
                                                activePlayingGlobalNumber = activeAudioGlobal,
                                                activeAudioPhase = activeAudioPhase,
                                                onActiveAyahLineY = { globalNum, lineY ->
                                                    mushafLineYByGlobal[globalNum] = lineY
                                                }
                                            )
                                        }

                                        is ReaderListItem.AyahItem -> {
                                            val ayah = item.ayah
                                            val surah = item.surah
                                            val words = uiState.wordMeaningsBySurah[surah.id]
                                                ?.get(ayah.numberInSurah)
                                                .orEmpty()
                                            val isThisAyahPlaying = activeAudioGlobal == ayah.globalNumber
                                            AyahCard(
                                                surah = surah,
                                                ayah = ayah,
                                                words = words,
                                                isBookmarked = ayah.globalNumber in bookmarkedIds,
                                                isExpandedActions = expandedAyahGlobal == ayah.globalNumber,
                                                isAudioPlaying = isThisAyahPlaying,
                                                activeAudioPhase = if (isThisAyahPlaying) activeAudioPhase else null,
                                                note = notesMap[ayah.globalNumber],
                                                settings = settings,
                                                onToggleBookmark = { onToggleBookmark(surah, ayah) },
                                                onPlayAyah = { onPlayFromAyah(surah, item.allInSurah, ayah) },
                                                onEditNote = { editingNoteFor = surah to ayah },
                                                onAddToCollection = { collectingAyah = surah to ayah },
                                                onCopy = {
                                                    copyAyahToClipboard(context, surah, ayah, settings.urduTranslator)
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Copied ${surah.englishName} ${surah.id}:${ayah.numberInSurah}")
                                                    }
                                                },
                                                onShare = { shareAyah(context, surah, ayah, settings.urduTranslator) },
                                                onTapAyah = {
                                                    expandedAyahGlobal = if (expandedAyahGlobal == ayah.globalNumber) {
                                                        null
                                                    } else {
                                                        ayah.globalNumber
                                                    }
                                                    onMarkLastRead(surah, ayah)
                                                },
                                                onUrduSectionTopOffset = { topPx ->
                                                    urduOffsetsByGlobal[ayah.globalNumber] = topPx
                                                }
                                            )
                                        }
                                    }
                                }

                                item(key = "reader_footer_nav") {
                                    ReaderFooterNavigation(
                                        mode = uiState.mode,
                                        onNavigateSurah = onNavigateSurah,
                                        onNavigateParah = onNavigateParah
                                    )
                                }
                            }

                            // Floating Bottom Auto Scroll Pill (exact match to screenshots 184717, 180046, 180112)
                            if (!audioState.isActive) {
                                val canGoPrev = when (val m = uiState.mode) {
                                    is ReaderMode.BySurah -> m.surahId > 1
                                    is ReaderMode.ByParah -> m.parahNumber > 1
                                }
                                val canGoNext = when (val m = uiState.mode) {
                                    is ReaderMode.BySurah -> m.surahId < 114
                                    is ReaderMode.ByParah -> m.parahNumber < 30
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = 8.dp,
                                    border = BorderStroke(0.6.dp, colors.cardDivider),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(bottom = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            enabled = canGoPrev,
                                            onClick = {
                                                when (val m = uiState.mode) {
                                                    is ReaderMode.BySurah -> onNavigateSurah(m.surahId - 1)
                                                    is ReaderMode.ByParah -> onNavigateParah(m.parahNumber - 1)
                                                }
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SkipPrevious,
                                                contentDescription = "Previous",
                                                tint = if (canGoPrev) colors.pillContent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Surface(
                                            onClick = { autoScrollActive = !autoScrollActive },
                                            shape = RoundedCornerShape(50),
                                            color = colors.pillBg,
                                            modifier = Modifier.testTag("mushaf_autoscroll_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (autoScrollActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Text(
                                                    text = if (autoScrollActive) "Pause" else "Auto Scroll",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 13.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }

                                        if (autoScrollActive) {
                                            Surface(
                                                onClick = {
                                                    autoScrollSpeed = when (autoScrollSpeed) {
                                                        1f -> 1.6f
                                                        1.6f -> 2.4f
                                                        else -> 1f
                                                    }
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = colors.pillBg
                                            ) {
                                                Text(
                                                    text = "${autoScrollSpeed}x",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = colors.pillContent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }

                                        IconButton(
                                            enabled = canGoNext,
                                            onClick = {
                                                when (val m = uiState.mode) {
                                                    is ReaderMode.BySurah -> onNavigateSurah(m.surahId + 1)
                                                    is ReaderMode.ByParah -> onNavigateParah(m.parahNumber + 1)
                                                }
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SkipNext,
                                                contentDescription = "Next",
                                                tint = if (canGoNext) colors.pillContent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Audio Player Sheet Bar (+ Live Urdu Translation Card in Mushaf mode during Urdu audio)
                            if (audioState.isActive) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val playingSurah = audioState.currentSurah
                                    val playingAyah = audioState.currentAyah
                                    if (settings.readerViewMode == ReaderViewMode.MUSHAF &&
                                        audioState.phase == AudioPhase.URDU &&
                                        playingSurah != null &&
                                        playingAyah != null
                                    ) {
                                        LiveUrduTranslationCard(
                                            surah = playingSurah,
                                            ayah = playingAyah,
                                            settings = settings
                                        )
                                    }
                                    MiniAudioPlayerBar(
                                        audioState = audioState,
                                        onTogglePlayPause = onTogglePlayPause,
                                        onPrevious = onPreviousAyah,
                                        onNext = onNextAyah,
                                        onSeekTo = onSeekTo,
                                        onSkipBy = onSkipBy,
                                        onToggleRepeat = onToggleRepeat,
                                        onTogglePlayUrdu = onPlayUrduAudioChange,
                                        onOpenReciterPicker = { showReciterSheet = true },
                                        onStop = onStopAudio,
                                        onJumpToPlayingAyah = {
                                            scope.launch { scrollToActiveAudioTarget() }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ReaderSettingsSheetContent(
                settings = settings,
                onArabicFontSizeChange = onArabicFontSizeChange,
                onUrduFontSizeChange = onUrduFontSizeChange,
                onShowUrduChange = onShowUrduChange,
                onThemeChange = onThemeChange,
                onTranslatorChange = onTranslatorChange,
                onUrduFontChange = onUrduFontChange,
                onOpenReciterPicker = {
                    showSettingsSheet = false
                    showReciterSheet = true
                }
            )
        }
    }

    if (showReciterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReciterSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 20.dp)
            ) {
                Text("Select Quran Reciter", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                ReciterOption.ALL.forEach { option ->
                    val selected = option.id == settings.selectedReciterId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                onReciterChange(option)
                                showReciterSheet = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(option.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${option.bitrate} kbps MP3",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJumpAyahDialog && primarySection != null) {
        var ayahInput by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { showJumpAyahDialog = false },
            title = { Text("Jump to Ayah (${primarySection.surah.englishName})") },
            text = {
                OutlinedTextField(
                    value = ayahInput,
                    onValueChange = { ayahInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ayah number (1 - ${primarySection.surah.ayahCount})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val target = (ayahInput.toIntOrNull() ?: 1).coerceIn(1, primarySection.surah.ayahCount)
                    showJumpAyahDialog = false
                    onJumpToAyah(primarySection.surah.id, target)
                }) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpAyahDialog = false }) { Text("Cancel") }
            }
        )
    }

    editingNoteFor?.let { (surah, ayah) ->
        val existing = notesMap[ayah.globalNumber]?.noteText ?: ""
        var noteText by remember(ayah.globalNumber) { mutableStateOf(existing) }
        AlertDialog(
            onDismissRequest = { editingNoteFor = null },
            title = { Text("Note · ${surah.englishName} ${surah.id}:${ayah.numberInSurah}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Write reflection or study note") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(surah, ayah, noteText)
                    editingNoteFor = null
                    scope.launch { snackbarHostState.showSnackbar("Note saved") }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteFor = null }) { Text("Cancel") }
            }
        )
    }

    collectingAyah?.let { (surah, ayah) ->
        var newCollectionName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { collectingAyah = null },
            title = { Text("Save to Collection (${surah.id}:${ayah.numberInSurah})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (collections.isNotEmpty()) {
                        collections.forEach { col ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddToCollection(col.id, surah, ayah)
                                        collectingAyah = null
                                        scope.launch { snackbarHostState.showSnackbar("Added to ${col.name}") }
                                    }
                            ) {
                                Text(
                                    text = col.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newCollectionName,
                        onValueChange = { newCollectionName = it },
                        label = { Text("Or create new collection") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = newCollectionName.isNotBlank(),
                    onClick = {
                        onCreateAndAddToCollection(newCollectionName, surah, ayah)
                        collectingAyah = null
                        scope.launch { snackbarHostState.showSnackbar("Saved to collection") }
                    }
                ) {
                    Text("Create & Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { collectingAyah = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ReaderFooterNavigation(
    mode: ReaderMode,
    onNavigateSurah: (Int) -> Unit,
    onNavigateParah: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (mode) {
            is ReaderMode.BySurah -> {
                if (mode.surahId > 1) {
                    FilledTonalButton(
                        onClick = { onNavigateSurah(mode.surahId - 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prev_surah_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev Surah")
                    }
                }
                if (mode.surahId < 114) {
                    Button(
                        onClick = { onNavigateSurah(mode.surahId + 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("next_surah_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Next Surah")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            is ReaderMode.ByParah -> {
                if (mode.parahNumber > 1) {
                    FilledTonalButton(
                        onClick = { onNavigateParah(mode.parahNumber - 1) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev Parah")
                    }
                }
                if (mode.parahNumber < 30) {
                    Button(
                        onClick = { onNavigateParah(mode.parahNumber + 1) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Next Parah")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderSettingsSheetContent(
    settings: ReaderSettings,
    onArabicFontSizeChange: (Float) -> Unit,
    onUrduFontSizeChange: (Float) -> Unit,
    onShowUrduChange: (Boolean) -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onTranslatorChange: (UrduTranslator) -> Unit,
    onUrduFontChange: (UrduFontChoice) -> Unit,
    onOpenReciterPicker: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = "Reading & Display Settings",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(14.dp))

        Text("Reading Theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        ThemeSelectorGrid(
            selectedTheme = settings.readingTheme,
            onThemeSelected = onThemeChange
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text("Urdu Font Style", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            UrduFontChoice.entries.forEachIndexed { idx, font ->
                SegmentedButton(
                    selected = settings.urduFontChoice == font,
                    onClick = { onUrduFontChange(font) },
                    shape = SegmentedButtonDefaults.itemShape(idx, UrduFontChoice.entries.size),
                    modifier = Modifier.testTag("urdu_font_${font.name.lowercase()}")
                ) {
                    Text(font.label, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Urdu Translation", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            UrduTranslator.entries.forEachIndexed { idx, translator ->
                SegmentedButton(
                    selected = settings.urduTranslator == translator,
                    onClick = { onTranslatorChange(translator) },
                    shape = SegmentedButtonDefaults.itemShape(idx, UrduTranslator.entries.size)
                ) {
                    Text(translator.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Show Urdu Translation", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Display full Urdu translation beneath Arabic",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = settings.showUrduTranslation,
                onCheckedChange = onShowUrduChange,
                modifier = Modifier.testTag("toggle_urdu_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        FilledTonalButton(
            onClick = onOpenReciterPicker,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reciter: ${ReciterOption.byId(settings.selectedReciterId).name}")
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Arabic Text Size", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${settings.arabicFontSizeSp.toInt()} sp",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = settings.arabicFontSizeSp, onValueChange = onArabicFontSizeChange, valueRange = 20f..42f)

        if (settings.showUrduTranslation) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Urdu Font Size", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${settings.urduFontSizeSp.toInt()} sp",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(value = settings.urduFontSizeSp, onValueChange = onUrduFontSizeChange, valueRange = 13f..26f)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            fontFamily = ScheherazadeQuranFontFamily,
            fontSize = settings.arabicFontSizeSp.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (settings.showUrduTranslation) {
            Text(
                text = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے",
                fontFamily = urduFontFamilyFor(settings.urduFontChoice),
                fontSize = settings.urduFontSizeSp.sp,
                lineHeight = (settings.urduFontSizeSp * 1.9f).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun copyAyahToClipboard(
    context: Context,
    surah: SurahInfo,
    ayah: Ayah,
    translator: UrduTranslator
) {
    val text = buildString {
        appendLine("${surah.englishName} (${surah.id}:${ayah.numberInSurah})")
        appendLine(ayah.arabicText)
        appendLine(ayah.translationFor(translator))
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Quran Ayah", text))
}

private fun shareAyah(
    context: Context,
    surah: SurahInfo,
    ayah: Ayah,
    translator: UrduTranslator
) {
    val text = buildString {
        appendLine("${surah.englishName} (${surah.id}:${ayah.numberInSurah})")
        appendLine()
        appendLine(ayah.arabicText)
        appendLine()
        appendLine(ayah.translationFor(translator))
        appendLine()
        append("— Noor-ul-Quran")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Ayah"))
}

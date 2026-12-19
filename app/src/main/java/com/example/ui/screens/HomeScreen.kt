package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioPlayerState
import com.example.data.local.PrayerTimeCalculator
import com.example.data.model.ReaderSettings
import com.example.data.model.ReadingTheme
import com.example.data.model.SurahInfo
import com.example.data.model.UrduFontChoice
import com.example.data.model.UrduTranslator
import com.example.data.update.ReleaseInfo
import com.example.data.update.UpdateUiState
import com.example.ui.components.CleanFilterBar
import com.example.ui.components.FloatingResumeBar
import com.example.ui.components.PrayerHeaderSection
import com.example.ui.components.SurahListRow
import com.example.ui.theme.LocalAasanColors
import com.example.ui.viewmodel.HomeUiState
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

data class AppUpdateCallbacks(
    val updateState: UpdateUiState,
    val currentVersionName: String,
    val onCheckForUpdates: () -> Unit,
    val onDownloadUpdate: (ReleaseInfo) -> Unit,
    val canInstallPackages: () -> Boolean,
    val buildInstallPermissionIntent: () -> Intent,
    val buildInstallApkIntent: (File) -> Intent
)

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    settings: ReaderSettings,
    audioState: AudioPlayerState,
    updateCallbacks: AppUpdateCallbacks,
    onFilterQueryChange: (String) -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onPlaySurahAudio: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotes: () -> Unit,
    onToggleQuickNightMode: () -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onUrduFontSizeChange: (Float) -> Unit,
    onTranslatorChange: (UrduTranslator) -> Unit,
    onUrduFontChange: (UrduFontChoice) -> Unit,
    onCityChange: (String) -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: suspend (String) -> Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    var showFindAyahDialog by remember { mutableStateOf(false) }

    SharedHomeOverlays(
        settings = settings,
        updateCallbacks = updateCallbacks,
        onThemeChange = onThemeChange,
        onArabicFontSizeChange = onArabicFontSizeChange,
        onUrduFontSizeChange = onUrduFontSizeChange,
        onTranslatorChange = onTranslatorChange,
        onUrduFontChange = onUrduFontChange,
        onCityChange = onCityChange,
        onExportBackup = onExportBackup,
        onImportBackup = onImportBackup
    ) { overlayActions ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            when (uiState) {
                is HomeUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading Holy Quran...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is HomeUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(uiState.message, color = MaterialTheme.colorScheme.error)
                    }
                }

                is HomeUiState.Success -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 92.dp)
                        ) {
                            // Top Royal Blue / Theme Header with Prayer Timeline
                            item(key = "prayer_header") {
                                PrayerHeaderSection(
                                    title = "Noor-ul-Quran",
                                    prayerSchedule = uiState.prayerSchedule,
                                    isDarkTheme = settings.readingTheme.isDark,
                                    showOverflowMenu = overlayActions.showOverflowMenu,
                                    onToggleOverflow = overlayActions.onToggleOverflow,
                                    onOpenSettings = overlayActions.onOpenSettings,
                                    onToggleQuickNight = onToggleQuickNightMode,
                                    onSelectCity = overlayActions.onOpenCityPicker,
                                    onOpenBackup = overlayActions.onOpenBackup,
                                    onCheckForUpdates = overlayActions.onOpenUpdateDialog,
                                    onShareApp = overlayActions.onShareApp,
                                    onShowTranslatorInfo = overlayActions.onShowTranslatorInfo,
                                    onShowAppIntro = overlayActions.onShowAppIntro
                                )
                            }

                            // Clean 4-Action White Card (Find Ayah | Search | Notes | Recitation)
                            item(key = "quick_actions") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(colors.headerBottom)
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                                        color = MaterialTheme.colorScheme.background
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            shadowElevation = 1.dp,
                                            border = BorderStroke(0.5.dp, colors.cardDivider)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                QuickIconAction(
                                                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                                                    label = "Find Ayah",
                                                    onClick = { showFindAyahDialog = true },
                                                    testTag = "quick_find_ayah",
                                                    modifier = Modifier.weight(1f)
                                                )
                                                QuickIconAction(
                                                    icon = Icons.Default.Search,
                                                    label = "Search",
                                                    onClick = onOpenSearch,
                                                    testTag = "quick_search",
                                                    modifier = Modifier.weight(1f)
                                                )
                                                QuickIconAction(
                                                    icon = Icons.Outlined.Description,
                                                    label = "Notes",
                                                    onClick = onOpenNotes,
                                                    testTag = "quick_notes",
                                                    modifier = Modifier.weight(1f)
                                                )
                                                QuickIconAction(
                                                    icon = Icons.Default.Headphones,
                                                    label = "Recitation",
                                                    onClick = {
                                                        val targetId = uiState.lastRead?.surahId ?: 1
                                                        onPlaySurahAudio(targetId)
                                                        onOpenSurah(targetId, uiState.lastRead?.ayahNumber ?: 1)
                                                    },
                                                    testTag = "quick_recitation",
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Automatic In-App Update Available Banner (only visible when a newer GitHub release exists)
                            val activeUpdate = updateCallbacks.updateState
                            if (activeUpdate is UpdateUiState.Available ||
                                activeUpdate is UpdateUiState.Downloading ||
                                activeUpdate is UpdateUiState.ReadyToInstall
                            ) {
                                item(key = "update_available_banner") {
                                    val versionLabel = when (activeUpdate) {
                                        is UpdateUiState.Available -> "v${activeUpdate.release.versionName}"
                                        is UpdateUiState.Downloading -> "v${activeUpdate.release.versionName}"
                                        is UpdateUiState.ReadyToInstall -> "v${activeUpdate.release.versionName}"
                                    }
                                    val subtitleText = when (activeUpdate) {
                                        is UpdateUiState.Downloading -> "Downloading ${(activeUpdate.progress * 100).toInt()}%..."
                                        is UpdateUiState.ReadyToInstall -> "Ready to install without uninstalling"
                                        else -> "New version available — tap to update in-place"
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 4.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { overlayActions.onShowExistingUpdateDialog() }
                                            .testTag("home_update_banner"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.pillBg,
                                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SystemUpdate,
                                                contentDescription = null,
                                                tint = colors.pillContent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Update $versionLabel Available",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = subtitleText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primary
                                            ) {
                                                Text(
                                                    text = if (activeUpdate is UpdateUiState.ReadyToInstall) "Install" else "Update",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Active Audio Banner if playing
                            if (audioState.isActive) {
                                item(key = "active_audio_banner") {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                val sId = audioState.currentSurah?.id ?: 1
                                                val aNum = audioState.currentAyah?.numberInSurah ?: 1
                                                onOpenSurah(sId, aNum)
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.pillBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Headphones,
                                                contentDescription = null,
                                                tint = colors.pillContent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Now playing: ${audioState.currentSurah?.englishName ?: ""} · Ayah ${audioState.currentAyah?.numberInSurah ?: 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.pillContent,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Clean Filter Bar
                            item(key = "filter_bar") {
                                CleanFilterBar(
                                    value = uiState.surahFilter,
                                    placeholder = "Filter Surah List by Number or Name",
                                    onValueChange = onFilterQueryChange,
                                    testTag = "home_filter_input",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            // 114 Surah Cards
                            items(uiState.surahs, key = { it.id }) { surah ->
                                SurahListRow(
                                    surah = surah,
                                    onClick = { onOpenSurah(surah.id, 1) },
                                    onPlayAudio = {
                                        onPlaySurahAudio(surah.id)
                                        onOpenSurah(surah.id, 1)
                                    },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Floating White Resume Bar
                        val lastRead = uiState.lastRead
                        val lastSurahTotal = lastRead?.let { lr ->
                            uiState.allSurahs.firstOrNull { it.id == lr.surahId }?.ayahCount
                        }
                        FloatingResumeBar(
                            title = lastRead?.surahNameEn ?: "Al-Faatiha",
                            subtitle = if (lastRead != null) {
                                if (lastSurahTotal != null) {
                                    "Ayah ${lastRead.ayahNumber} of $lastSurahTotal"
                                } else {
                                    "Ayah ${lastRead.ayahNumber} · Parah ${lastRead.juzNumber}"
                                }
                            } else {
                                "Ayah 1 of 7"
                            },
                            onClick = {
                                if (lastRead != null) {
                                    onOpenSurah(lastRead.surahId, lastRead.ayahNumber)
                                } else {
                                    onOpenSurah(1, 1)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    if (showFindAyahDialog && uiState is HomeUiState.Success) {
        FindAyahDialog(
            surahs = uiState.allSurahs,
            onDismiss = { showFindAyahDialog = false },
            onNavigate = { surahId, ayahNum ->
                showFindAyahDialog = false
                onOpenSurah(surahId, ayahNum)
            }
        )
    }
}

@Composable
internal fun QuickIconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(colors.pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.pillContent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal class HeaderOverlayActions(
    val showOverflowMenu: Boolean,
    val onToggleOverflow: (Boolean) -> Unit,
    val onOpenSettings: () -> Unit,
    val onOpenCityPicker: () -> Unit,
    val onOpenBackup: () -> Unit,
    val onOpenUpdateDialog: () -> Unit,
    val onShowExistingUpdateDialog: () -> Unit,
    val onShareApp: () -> Unit,
    val onShowTranslatorInfo: () -> Unit,
    val onShowAppIntro: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SharedHomeOverlays(
    settings: ReaderSettings,
    updateCallbacks: AppUpdateCallbacks,
    onThemeChange: (ReadingTheme) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onUrduFontSizeChange: (Float) -> Unit,
    onTranslatorChange: (UrduTranslator) -> Unit,
    onUrduFontChange: (UrduFontChoice) -> Unit,
    onCityChange: (String) -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: suspend (String) -> Int,
    content: @Composable (HeaderOverlayActions) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCityPickerDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var backupStatusMsg by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = onExportBackup()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    backupStatusMsg = "Backup exported successfully."
                } catch (e: Exception) {
                    backupStatusMsg = "Export failed: ${e.localizedMessage}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        it.readText()
                    } ?: ""
                    val count = onImportBackup(text)
                    backupStatusMsg = "Restored $count items successfully."
                } catch (e: Exception) {
                    backupStatusMsg = "Restore failed: ${e.localizedMessage}"
                }
            }
        }
    }

    val actions = HeaderOverlayActions(
        showOverflowMenu = showOverflowMenu,
        onToggleOverflow = { showOverflowMenu = it },
        onOpenSettings = { showSettingsSheet = true },
        onOpenCityPicker = { showCityPickerDialog = true },
        onOpenBackup = {
            showOverflowMenu = false
            showBackupDialog = true
        },
        onOpenUpdateDialog = {
            showOverflowMenu = false
            showUpdateDialog = true
            updateCallbacks.onCheckForUpdates()
        },
        onShowExistingUpdateDialog = {
            showUpdateDialog = true
        },
        onShareApp = {
            showOverflowMenu = false
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Read the Holy Quran offline with Urdu translation, colour-coded word-by-word meanings, Mushaf mode, and Ayah-by-Ayah recitation in Noor-ul-Quran."
                )
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share App"))
        },
        onShowTranslatorInfo = {
            showOverflowMenu = false
            showInfoDialog = "Translations & Sources" to
                "Arabic Script: Standard Uthmani Mushaf text.\n\n" +
                "Bundled Offline Urdu Translations:\n" +
                "• Maulana Fateh Muhammad Jalandhri\n" +
                "• Maulana Abul A'ala Maududi\n" +
                "• Colour-coded Word-by-Word Urdu meanings across all 6,236 Ayahs.\n\n" +
                "Audio Recitations: Mishary Rashid Alafasy, Abdul Basit, Mahmoud Khalil Al-Husary, Mohamed Siddiq Al-Minshawi, and Urdu translation audio."
        },
        onShowAppIntro = {
            showOverflowMenu = false
            showInfoDialog = "About Noor-ul-Quran" to
                "Noor-ul-Quran (نور القرآن) v${updateCallbacks.currentVersionName}\n\n" +
                "Offline-first Android Quran reading app:\n" +
                "• Complete 114 Surahs & 30 Parahs offline\n" +
                "• Colour-coded Word-by-Word Urdu meanings, Full Translation, Dual Urdu & Printed Mushaf mode\n" +
                "• 6 Reading Themes (Green, Blue, Dark, Dusk, Night, Sepia)\n" +
                "• Selectable Urdu fonts (Gulzar, Nastaliq, Naskh)\n" +
                "• Ayah-by-Ayah audio with Urdu translation & offline downloads\n" +
                "• Bookmarks, Notes, Collections, Backup/Restore & In-App Updates"
        }
    )

    content(actions)

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text("Display & Reading Settings", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Reading Theme",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                ThemeSelectorGrid(
                    selectedTheme = settings.readingTheme,
                    onThemeSelected = onThemeChange
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Urdu Font Style",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    UrduFontChoice.entries.forEachIndexed { idx, font ->
                        SegmentedButton(
                            selected = settings.urduFontChoice == font,
                            onClick = { onUrduFontChange(font) },
                            shape = SegmentedButtonDefaults.itemShape(idx, UrduFontChoice.entries.size)
                        ) {
                            Text(font.label, maxLines = 1)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Urdu Translation",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    UrduTranslator.entries.forEachIndexed { idx, tr ->
                        SegmentedButton(
                            selected = settings.urduTranslator == tr,
                            onClick = { onTranslatorChange(tr) },
                            shape = SegmentedButtonDefaults.itemShape(idx, UrduTranslator.entries.size)
                        ) {
                            Text(tr.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Arabic Size: ${settings.arabicFontSizeSp.toInt()} sp", style = MaterialTheme.typography.titleMedium)
                Slider(value = settings.arabicFontSizeSp, onValueChange = onArabicFontSizeChange, valueRange = 20f..42f)
                Text("Urdu Size: ${settings.urduFontSizeSp.toInt()} sp", style = MaterialTheme.typography.titleMedium)
                Slider(value = settings.urduFontSizeSp, onValueChange = onUrduFontSizeChange, valueRange = 13f..26f)

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = LocalAasanColors.current.cardDivider)
                Spacer(modifier = Modifier.height(12.dp))

                // Clean In-App Update Button inside Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("App Updates", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Installed version: v${updateCallbacks.currentVersionName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            showSettingsSheet = false
                            showUpdateDialog = true
                            updateCallbacks.onCheckForUpdates()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("settings_check_updates_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Check Update")
                    }
                }
            }
        }
    }

    if (showUpdateDialog) {
        AppUpdateDialog(
            updateCallbacks = updateCallbacks,
            onDismiss = { showUpdateDialog = false }
        )
    }

    if (showCityPickerDialog) {
        AlertDialog(
            onDismissRequest = { showCityPickerDialog = false },
            title = { Text("Prayer Times City") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrayerTimeCalculator.CITIES.forEach { city ->
                        val selected = city.key == settings.prayerCityKey
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCityChange(city.key)
                                    showCityPickerDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${city.name}, ${city.country}", style = MaterialTheme.typography.bodyLarge)
                                if (selected) {
                                    Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPickerDialog = false }) { Text("Close") }
            }
        )
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = {
                showBackupDialog = false
                backupStatusMsg = null
            },
            title = { Text("Backup & Restore") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Export your Bookmarks, Notes, and Collections to a JSON file, or restore from a saved backup.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { exportLauncher.launch("noor_ul_quran_backup.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Export Backup (.json)")
                    }
                    FilledTonalButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Restore from Backup")
                    }
                    backupStatusMsg?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showBackupDialog = false
                    backupStatusMsg = null
                }) { Text("Done") }
            }
        )
    }

    showInfoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(onClick = { showInfoDialog = null }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun AppUpdateDialog(
    updateCallbacks: AppUpdateCallbacks,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val state = updateCallbacks.updateState

    // Auto-launch Android in-place installer once APK download completes (if permission already granted)
    LaunchedEffect(state) {
        if (state is UpdateUiState.ReadyToInstall && updateCallbacks.canInstallPackages()) {
            context.startActivity(updateCallbacks.buildInstallApkIntent(state.apkFile))
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (state !is UpdateUiState.Downloading) onDismiss()
        },
        icon = {
            Icon(
                imageVector = if (state is UpdateUiState.UpToDate) Icons.Default.CheckCircle else Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = when (state) {
                    is UpdateUiState.Checking -> "Checking for Updates"
                    is UpdateUiState.UpToDate -> "You're Up to Date"
                    is UpdateUiState.Available -> "Update v${state.release.versionName}"
                    is UpdateUiState.Downloading -> "Downloading Update"
                    is UpdateUiState.ReadyToInstall -> "Ready to Install"
                    is UpdateUiState.Error -> "App Updates"
                    is UpdateUiState.Idle -> "App Updates"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (state) {
                    is UpdateUiState.Idle, is UpdateUiState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text("Checking GitHub Releases for new version...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    is UpdateUiState.UpToDate -> {
                        Text(
                            text = "Noor-ul-Quran v${state.currentVersion} is the latest version.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    is UpdateUiState.Available -> {
                        val sizeMb = if (state.release.apkSizeBytes > 0) {
                            String.format(Locale.US, " (%.1f MB)", state.release.apkSizeBytes / (1024.0 * 1024.0))
                        } else ""
                        Text(
                            text = "Version ${updateCallbacks.currentVersionName} → ${state.release.versionName}$sizeMb",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = state.release.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Installs directly over your existing app — no need to uninstall. All bookmarks, notes, and collections remain safe.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    is UpdateUiState.Downloading -> {
                        val downMb = state.bytesDownloaded / (1024.0 * 1024.0)
                        val totalMb = state.totalBytes / (1024.0 * 1024.0)
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (state.totalBytes > 0) {
                                String.format(Locale.US, "%.1f MB / %.1f MB (%d%%)", downMb, totalMb, (state.progress * 100).toInt())
                            } else {
                                String.format(Locale.US, "Downloaded %.1f MB...", downMb)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    is UpdateUiState.ReadyToInstall -> {
                        val allowed = updateCallbacks.canInstallPackages()
                        Text(
                            text = if (allowed) {
                                "Noor-ul-Quran v${state.release.versionName} is ready. Tap Install Update to upgrade without uninstalling."
                            } else {
                                "Allow Noor-ul-Quran to install updates once in Android settings, then return and tap Install Update."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    is UpdateUiState.Error -> {
                        Text(
                            text = "Current version: v${updateCallbacks.currentVersionName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateUiState.Available -> {
                    Button(onClick = { updateCallbacks.onDownloadUpdate(state.release) }) {
                        Text("Download & Update")
                    }
                }

                is UpdateUiState.ReadyToInstall -> {
                    if (!updateCallbacks.canInstallPackages()) {
                        Button(onClick = { context.startActivity(updateCallbacks.buildInstallPermissionIntent()) }) {
                            Text("Allow & Install")
                        }
                    } else {
                        Button(onClick = { context.startActivity(updateCallbacks.buildInstallApkIntent(state.apkFile)) }) {
                            Text("Install Update")
                        }
                    }
                }

                is UpdateUiState.Error -> {
                    Button(onClick = {
                        if (state.release != null) {
                            updateCallbacks.onDownloadUpdate(state.release)
                        } else {
                            updateCallbacks.onCheckForUpdates()
                        }
                    }) {
                        Text("Retry")
                    }
                }

                is UpdateUiState.UpToDate -> {
                    Button(onClick = onDismiss) { Text("OK") }
                }

                else -> {}
            }
        },
        dismissButton = {
            if (state !is UpdateUiState.Downloading && state !is UpdateUiState.UpToDate) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
internal fun ThemeSelectorGrid(
    selectedTheme: ReadingTheme,
    onThemeSelected: (ReadingTheme) -> Unit
) {
    val rows = ReadingTheme.entries.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { rowThemes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowThemes.forEach { theme ->
                    val selected = selectedTheme == theme
                    Surface(
                        onClick = { onThemeSelected(theme) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FindAyahDialog(
    surahs: List<SurahInfo>,
    onDismiss: () -> Unit,
    onNavigate: (Int, Int) -> Unit
) {
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }
    val selectedSurah = surahs.firstOrNull { it.id == surahInput.toIntOrNull() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Find Ayah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = surahInput,
                    onValueChange = { surahInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Surah Number (1 - 114)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (selectedSurah != null) {
                    Text(
                        text = "${selectedSurah.englishName} (${selectedSurah.ayahCount} Verses)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = ayahInput,
                    onValueChange = { ayahInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ayah Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val sId = (surahInput.toIntOrNull() ?: 1).coerceIn(1, 114)
                val maxAyah = surahs.firstOrNull { it.id == sId }?.ayahCount ?: 1
                val aId = (ayahInput.toIntOrNull() ?: 1).coerceIn(1, maxAyah)
                onNavigate(sId, aId)
            }) {
                Text("Go to Ayah")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

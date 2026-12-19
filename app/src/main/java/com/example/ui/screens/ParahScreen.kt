package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.ReaderSettings
import com.example.data.model.ReadingTheme
import com.example.data.model.UrduFontChoice
import com.example.data.model.UrduTranslator
import com.example.ui.components.CleanFilterBar
import com.example.ui.components.FloatingResumeBar
import com.example.ui.components.ParahListRow
import com.example.ui.components.PrayerHeaderSection
import com.example.ui.theme.LocalAasanColors
import com.example.ui.viewmodel.HomeUiState

@Composable
fun ParahScreen(
    uiState: HomeUiState,
    settings: ReaderSettings,
    updateCallbacks: AppUpdateCallbacks,
    onFilterChange: (String) -> Unit,
    onOpenParah: (Int) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenTranslationTab: () -> Unit,
    onResumeLastRead: (Int, Int) -> Unit,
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
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
                            item(key = "parah_header") {
                                PrayerHeaderSection(
                                    title = "Parah",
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

                            // 2-Action Card (Parah Bookmarks | Translation) matching screenshot 180046
                            item(key = "parah_quick_actions") {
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
                                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                QuickIconAction(
                                                    icon = Icons.Outlined.BookmarkBorder,
                                                    label = "Parah Bookmarks",
                                                    onClick = onOpenBookmarks,
                                                    testTag = "parah_bookmarks_quick",
                                                    modifier = Modifier.weight(1f)
                                                )
                                                QuickIconAction(
                                                    icon = Icons.Outlined.History,
                                                    label = "Translation",
                                                    onClick = onOpenTranslationTab,
                                                    testTag = "parah_translation_quick",
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "parah_filter") {
                                CleanFilterBar(
                                    value = uiState.parahFilter,
                                    placeholder = "Filter Parah List by Number or Name",
                                    onValueChange = onFilterChange,
                                    testTag = "parah_filter_input",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            items(uiState.parahs, key = { it.number }) { parah ->
                                ParahListRow(
                                    parah = parah,
                                    onClick = { onOpenParah(parah.number) },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }
                        }

                        val lastRead = uiState.lastRead
                        val currentParah = lastRead?.let { lr ->
                            uiState.parahs.firstOrNull { it.number == lr.juzNumber }
                        }
                        FloatingResumeBar(
                            title = if (lastRead != null) "Parah ${lastRead.juzNumber}" else "Parah 1",
                            subtitle = currentParah?.transliteration ?: "Alif-Laam-Meem",
                            onClick = {
                                if (lastRead != null) {
                                    onResumeLastRead(lastRead.surahId, lastRead.ayahNumber)
                                } else {
                                    onOpenParah(1)
                                }
                            },
                            testTag = "parah_resume_button",
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

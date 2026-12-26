package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.audio.AudioPhase
import com.example.data.audio.AudioPlayerState
import com.example.data.local.NoteEntity
import com.example.data.local.PrayerSchedule
import com.example.data.model.Ayah
import com.example.data.model.ParahInfo
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderViewMode
import com.example.data.model.SurahInfo
import com.example.data.model.UrduTranslator
import com.example.data.model.WordMeaning
import com.example.ui.theme.LocalAasanColors
import com.example.ui.theme.ScheherazadeQuranFontFamily
import com.example.ui.theme.arabicTextStyle
import com.example.ui.theme.urduFontFamilyFor
import com.example.ui.theme.urduTextStyle
import java.util.Locale

fun Int.toArabicDigits(): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return this.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

internal fun formatMillis(ms: Int): String {
    val totalSec = (ms.coerceAtLeast(0)) / 1000
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

@Composable
fun NumberPillBadge(
    number: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.pillBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.pillContent
        )
    }
}

@Composable
fun PrayerHeaderSection(
    title: String,
    prayerSchedule: PrayerSchedule,
    isDarkTheme: Boolean,
    showOverflowMenu: Boolean,
    onToggleOverflow: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onToggleQuickNight: () -> Unit,
    onSelectCity: () -> Unit,
    onOpenBackup: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onShareApp: () -> Unit,
    onShowTranslatorInfo: () -> Unit,
    onShowAppIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.headerTop, colors.headerBottom)
                )
            )
            .statusBarsPadding()
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 18.dp)
    ) {
        // Top App Title + Action Icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = colors.headerContent
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = colors.headerContent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onToggleQuickNight,
                    modifier = Modifier.testTag("home_night_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Dark Theme",
                        tint = colors.headerContent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Box {
                    IconButton(
                        onClick = { onToggleOverflow(true) },
                        modifier = Modifier.testTag("home_overflow_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Options",
                            tint = colors.headerContent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { onToggleOverflow(false) },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Backup & Restore") },
                            onClick = onOpenBackup
                        )
                        DropdownMenuItem(
                            text = { Text("Check for Updates") },
                            onClick = onCheckForUpdates
                        )
                        DropdownMenuItem(
                            text = { Text("Share App") },
                            onClick = onShareApp
                        )
                        DropdownMenuItem(
                            text = { Text("Translations & Sources") },
                            onClick = onShowTranslatorInfo
                        )
                        DropdownMenuItem(
                            text = { Text("App Introduction") },
                            onClick = onShowAppIntro
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Prayer Times Hero Section (tapping changes city)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onSelectCity)
                .padding(vertical = 4.dp)
                .testTag("prayer_hero_card")
        ) {
            // Hijri Date + City row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NightsStay,
                    contentDescription = null,
                    tint = colors.headerContentMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${prayerSchedule.hijriDateLabel}  ·  ${prayerSchedule.city.name} ▾",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.headerContentMuted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Current Prayer + NOW pill | Remaining Countdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = prayerSchedule.currentPrayerName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp
                            ),
                            color = colors.headerContent
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.headerChipBg
                        ) {
                            Text(
                                text = "NOW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = colors.headerChipContent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Next ${prayerSchedule.nextPrayerName} at ${prayerSchedule.nextPrayerTime}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headerContentMuted
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = prayerSchedule.remainingLabel,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.headerContent
                    )
                    Text(
                        text = "remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headerContentMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5-Node Horizontal Prayer Timeline
            PrayerTimelineRow(
                prayerSchedule = prayerSchedule,
                lineColor = colors.headerContent.copy(alpha = 0.28f),
                dotColor = colors.headerContent.copy(alpha = 0.45f),
                activeDotColor = colors.headerChipBg,
                labelColor = colors.headerContent,
                mutedColor = colors.headerContentMuted
            )
        }
    }
}

@Composable
private fun PrayerTimelineRow(
    prayerSchedule: PrayerSchedule,
    lineColor: Color,
    dotColor: Color,
    activeDotColor: Color,
    labelColor: Color,
    mutedColor: Color
) {
    val entries = prayerSchedule.entries
    val activeIdx = prayerSchedule.activeIndex

    Column(modifier = Modifier.fillMaxWidth()) {
        // Connecting Line + 5 Nodes
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            if (entries.isEmpty()) return@Canvas
            val count = entries.size
            val slotW = size.width / count
            val firstX = slotW / 2f
            val lastX = size.width - slotW / 2f
            val cy = size.height / 2f

            drawLine(
                color = lineColor,
                start = Offset(firstX, cy),
                end = Offset(lastX, cy),
                strokeWidth = 1.6.dp.toPx()
            )

            entries.forEachIndexed { idx, _ ->
                val cx = slotW * idx + slotW / 2f
                val isCurrent = idx == activeIdx
                if (isCurrent) {
                    drawCircle(
                        color = activeDotColor.copy(alpha = 0.30f),
                        radius = 6.5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = activeDotColor,
                        radius = 4.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                } else {
                    drawCircle(
                        color = dotColor,
                        radius = 3.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            entries.forEachIndexed { idx, entry ->
                val isCurrent = idx == activeIdx
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isCurrent) labelColor else mutedColor,
                        maxLines = 1
                    )
                    Text(
                        text = entry.compactTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp
                        ),
                        color = if (isCurrent) labelColor.copy(alpha = 0.92f) else mutedColor.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CleanFilterBar(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, colors.cardDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = "Filter",
                tint = colors.pillContent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (value.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear filter",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onValueChange("") }
                )
            }
        }
    }
}

@Composable
fun SurahHeroHeader(
    surah: SurahInfo,
    showBismillah: Boolean,
    settings: ReaderSettings,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, colors.cardDivider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = surah.cleanArabicName,
                fontFamily = ScheherazadeQuranFontFamily,
                fontSize = 30.sp,
                lineHeight = 46.sp,
                color = colors.arabicAccent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${surah.id} · ${surah.englishName}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${surah.revelationType} · ${surah.ayahCount} Verses · Parah ${surah.startJuz}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (showBismillah) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(
                    color = colors.cardDivider,
                    thickness = 0.8.dp
                )
                Spacer(modifier = Modifier.height(12.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = stringResource(id = R.string.bismillah_arabic),
                        fontFamily = ScheherazadeQuranFontFamily,
                        fontSize = (settings.arabicFontSizeSp * 0.92f).coerceIn(22f, 34f).sp,
                        lineHeight = 44.sp,
                        color = colors.arabicAccent,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun MushafFlowCard(
    ayahs: List<Ayah>,
    settings: ReaderSettings,
    activePlayingGlobalNumber: Int?,
    activeAudioPhase: AudioPhase? = null,
    onActiveAyahLineY: ((Int, Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    val markerColor = colors.arabicAccent.copy(alpha = 0.72f)
    val activeBgColor = if (activeAudioPhase == AudioPhase.URDU) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    val (mushafAnnotated, ayahOffsets) = remember(ayahs, activePlayingGlobalNumber, activeAudioPhase, settings.arabicFontSizeSp, markerColor, activeBgColor) {
        val offsets = HashMap<Int, Int>(ayahs.size)
        val built = buildAnnotatedString {
            ayahs.forEachIndexed { index, ayah ->
                offsets[ayah.globalNumber] = length
                val isPlaying = ayah.globalNumber == activePlayingGlobalNumber
                if (isPlaying) {
                    withStyle(
                        SpanStyle(
                            background = activeBgColor,
                            color = colors.arabicAccent
                        )
                    ) {
                        append(ayah.arabicText)
                    }
                } else {
                    append(ayah.arabicText)
                }
                append(" ")
                withStyle(
                    SpanStyle(
                        color = markerColor,
                        fontSize = (settings.arabicFontSizeSp * 0.74f).sp
                    )
                ) {
                    append("﴿${ayah.numberInSurah.toArabicDigits()}﴾")
                }
                if (index != ayahs.lastIndex) {
                    append("  ")
                }
            }
        }
        built to offsets
    }

    LaunchedEffect(activePlayingGlobalNumber, textLayoutResult, ayahOffsets) {
        val target = activePlayingGlobalNumber ?: return@LaunchedEffect
        val layout = textLayoutResult ?: return@LaunchedEffect
        val charOffset = ayahOffsets[target] ?: return@LaunchedEffect
        val clamped = charOffset.coerceIn(0, (mushafAnnotated.length - 1).coerceAtLeast(0))
        val line = layout.getLineForOffset(clamped)
        val lineTopPx = layout.getLineTop(line).toInt()
        onActiveAyahLineY?.invoke(target, lineTopPx)
    }

    val ruleColor = colors.mushafRuleLine

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, colors.cardDivider)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = mushafAnnotated,
                style = arabicTextStyle(settings.arabicFontSizeSp + 1f).copy(
                    lineHeight = ((settings.arabicFontSizeSp + 1f) * 2.15f).sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Justify,
                onTextLayout = { textLayoutResult = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .drawBehind {
                        val layout = textLayoutResult ?: return@drawBehind
                        for (line in 0 until layout.lineCount) {
                            val y = layout.getLineBottom(line) - 2.dp.toPx()
                            drawLine(
                                color = ruleColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.9.dp.toPx()
                            )
                        }
                    }
            )
        }
    }
}

@Composable
fun LiveUrduTranslationCard(
    surah: SurahInfo,
    ayah: Ayah,
    settings: ReaderSettings,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Urdu Translation · ${surah.englishName} ${surah.id}:${ayah.numberInSurah}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayah.translationFor(settings.urduTranslator),
                    style = urduTextStyle(settings.urduFontSizeSp, settings.urduFontChoice),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

internal fun mergeEmptyWordMeanings(words: List<WordMeaning>): List<WordMeaning> {
    if (words.isEmpty()) return emptyList()
    val merged = mutableListOf<WordMeaning>()
    val pendingArabic = StringBuilder()
    for (word in words) {
        val ar = word.arabic.trim()
        val ur = word.urdu.trim()
        if (ar.isEmpty()) continue
        if (ur.isEmpty()) {
            if (pendingArabic.isNotEmpty()) pendingArabic.append(' ')
            pendingArabic.append(ar)
        } else {
            val combinedAr = if (pendingArabic.isNotEmpty()) {
                val res = "$pendingArabic $ar"
                pendingArabic.clear()
                res
            } else {
                ar
            }
            merged.add(WordMeaning(arabic = combinedAr, urdu = ur))
        }
    }
    if (pendingArabic.isNotEmpty()) {
        val trailing = pendingArabic.toString()
        if (merged.isNotEmpty()) {
            val last = merged.removeAt(merged.lastIndex)
            merged.add(last.copy(arabic = "${last.arabic} $trailing"))
        } else {
            merged.add(WordMeaning(arabic = trailing, urdu = ""))
        }
    }
    return merged
}

@Composable
fun AyahCard(
    surah: SurahInfo,
    ayah: Ayah,
    words: List<WordMeaning>,
    isBookmarked: Boolean,
    isExpandedActions: Boolean,
    isAudioPlaying: Boolean,
    activeAudioPhase: AudioPhase? = null,
    note: NoteEntity?,
    settings: ReaderSettings,
    onToggleBookmark: () -> Unit,
    onPlayAyah: () -> Unit,
    onEditNote: () -> Unit,
    onAddToCollection: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onTapAyah: () -> Unit,
    onUrduSectionTopOffset: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    val isArabicPlaying = isAudioPlaying && activeAudioPhase != AudioPhase.URDU
    val isUrduPlaying = isAudioPlaying && activeAudioPhase == AudioPhase.URDU
    val containerColor = MaterialTheme.colorScheme.surface
    val borderColor = when {
        isAudioPlaying -> MaterialTheme.colorScheme.primary
        isExpandedActions -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> colors.cardDivider
    }

    val selectedUrduFont = urduFontFamilyFor(settings.urduFontChoice)
    val showWordMeanings = settings.readerViewMode == ReaderViewMode.WORD_BY_WORD &&
        words.isNotEmpty()
    val shouldShowUrduSection = settings.showUrduTranslation || isUrduPlaying

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isAudioPlaying) 1.5.dp else 0.7.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onTapAyah() }
            .testTag("ayah_card_${surah.id}_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        shadowElevation = if (isAudioPlaying) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // 1. Full Arabic Ayah (highlighted cleanly when Arabic recitation is playing)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isArabicPlaying) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    Color.Transparent
                },
                border = if (isArabicPlaying) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                } else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isArabicPlaying) 10.dp else 4.dp,
                            vertical = if (isArabicPlaying) 8.dp else 4.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isArabicPlaying) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Reciting Arabic",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Reciting Ayah ${ayah.numberInSurah}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = ayah.arabicText,
                            style = arabicTextStyle(settings.arabicFontSizeSp),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Centered Ayah Number Pill sitting cleanly on a hairline divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = colors.cardDivider,
                    thickness = 0.8.dp
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.pillBg,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${ayah.numberInSurah}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.pillContent
                        )
                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "Bookmarked",
                                tint = colors.pillContent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        if (ayah.sajda) {
                            Text(
                                text = "سجدہ",
                                fontFamily = selectedUrduFont,
                                fontSize = 11.sp,
                                color = colors.metadataFooter
                            )
                        }
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = colors.cardDivider,
                    thickness = 0.8.dp
                )
            }

            // 2. Inline Colour-Coded Word-by-Word Urdu Meanings (exact crimson Arabic + cobalt Urdu)
            if (showWordMeanings) {
                Spacer(modifier = Modifier.height(12.dp))
                val mergedWords = remember(words) { mergeEmptyWordMeanings(words) }
                val wbwArabicSp = (settings.arabicFontSizeSp * 0.80f).coerceIn(18f, 32f).sp
                val wbwUrduSp = (settings.urduFontSizeSp * 0.96f).coerceIn(14f, 25f).sp
                val wbwLineHeight = (settings.urduFontSizeSp * 2.15f).coerceIn(32f, 52f).sp

                val wbwAnnotated = buildAnnotatedString {
                    mergedWords.forEachIndexed { idx, pair ->
                        withStyle(
                            SpanStyle(
                                color = colors.wbwArabic,
                                fontFamily = ScheherazadeQuranFontFamily,
                                fontSize = wbwArabicSp
                            )
                        ) {
                            append(pair.arabic)
                        }
                        if (pair.urdu.isNotBlank()) {
                            withStyle(
                                SpanStyle(
                                    color = colors.wbwUrdu,
                                    fontFamily = selectedUrduFont,
                                    fontSize = wbwUrduSp
                                )
                            ) {
                                append(" : ")
                                append(pair.urdu)
                            }
                        }
                        if (idx != mergedWords.lastIndex) {
                            append("   ")
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = wbwAnnotated,
                        lineHeight = wbwLineHeight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp)
                    )
                }
            }

            // 3. Full Sentence Urdu Translation (highlighted & auto-scrolled when Urdu audio is playing)
            if (shouldShowUrduSection) {
                Spacer(modifier = Modifier.height(12.dp))
                if (showWordMeanings) {
                    HorizontalDivider(color = colors.cardDivider, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isUrduPlaying) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                    } else {
                        Color.Transparent
                    },
                    border = if (isUrduPlaying) {
                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            onUrduSectionTopOffset?.invoke(coords.positionInParent().y.toInt())
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isUrduPlaying) 10.dp else 0.dp,
                                vertical = if (isUrduPlaying) 8.dp else 0.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isUrduPlaying) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Playing Urdu Translation",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Urdu Translation · Ayah ${ayah.numberInSurah}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            if (settings.readerViewMode == ReaderViewMode.DUAL_URDU) {
                                Text(
                                    text = UrduTranslator.JALANDHRY.urduLabel,
                                    fontFamily = selectedUrduFont,
                                    fontSize = 12.sp,
                                    lineHeight = 22.sp,
                                    color = colors.arabicAccent,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = ayah.urduText,
                                    style = urduTextStyle(settings.urduFontSizeSp, settings.urduFontChoice),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = colors.cardDivider, thickness = 0.6.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = UrduTranslator.MAUDUDI.urduLabel,
                                    fontFamily = selectedUrduFont,
                                    fontSize = 12.sp,
                                    lineHeight = 22.sp,
                                    color = colors.metadataFooter,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = ayah.maududiUrduText.ifBlank { ayah.urduText },
                                    style = urduTextStyle(settings.urduFontSizeSp, settings.urduFontChoice),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    text = ayah.translationFor(settings.urduTranslator),
                                    style = urduTextStyle(settings.urduFontSizeSp, settings.urduFontChoice),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 4. Personal Study Note (if added by user)
            if (note != null) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.cardDivider, thickness = 0.6.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.pillBg.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = "Note",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.pillContent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = note.noteText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.cardDivider, thickness = 0.7.dp)
            Spacer(modifier = Modifier.height(6.dp))

            // 5. Warm Orange RTL Metadata Strip (matches reference screenshot 184717)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "${surah.arabicName} ${surah.id}   آیت نمبر ${ayah.numberInSurah}   پارہ ${ayah.juz}   رکوع ${ayah.ruku}",
                    fontFamily = selectedUrduFont,
                    fontSize = 12.5.sp,
                    lineHeight = 22.sp,
                    color = colors.metadataFooter,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 6. Contextual Action Bar — smoothly expands on tap (keeps active reading card clean & compact!)
            AnimatedVisibility(
                visible = isExpandedActions,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = colors.cardDivider, thickness = 0.7.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AyahActionItem(
                            icon = Icons.Outlined.PlayArrow,
                            label = "Play",
                            highlighted = isAudioPlaying,
                            onClick = onPlayAyah,
                            testTag = "play_ayah_${ayah.globalNumber}"
                        )
                        AyahActionItem(
                            icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            label = "Bookmark",
                            highlighted = isBookmarked,
                            onClick = onToggleBookmark,
                            testTag = "bookmark_ayah_${ayah.globalNumber}"
                        )
                        AyahActionItem(
                            icon = Icons.Outlined.EditNote,
                            label = "Note",
                            highlighted = note != null,
                            onClick = onEditNote,
                            testTag = "note_ayah_${ayah.globalNumber}"
                        )
                        AyahActionItem(
                            icon = Icons.Outlined.CreateNewFolder,
                            label = "Collect",
                            highlighted = false,
                            onClick = onAddToCollection,
                            testTag = "collect_ayah_${ayah.globalNumber}"
                        )
                        AyahActionItem(
                            icon = Icons.Outlined.ContentCopy,
                            label = "Copy",
                            highlighted = false,
                            onClick = onCopy,
                            testTag = "copy_ayah_${ayah.globalNumber}"
                        )
                        AyahActionItem(
                            icon = Icons.Outlined.Share,
                            label = "Share",
                            highlighted = false,
                            onClick = onShare,
                            testTag = "share_ayah_${ayah.globalNumber}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahActionItem(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val tint = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = tint
        )
    }
}

@Composable
fun FloatingResumeBar(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "resume_reading_button"
) {
    val colors = LocalAasanColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(0.6.dp, colors.cardDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.pillBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "Resume Reading",
                    tint = colors.pillContent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.pillBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = colors.pillContent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Resume",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.pillContent
                    )
                }
            }
        }
    }
}

@Composable
fun SurahListRow(
    surah: SurahInfo,
    onClick: () -> Unit,
    onPlayAudio: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("surah_item_${surah.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, colors.cardDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumberPillBadge(number = surah.id)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.englishName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${surah.revelationType} - ${surah.ayahCount} Verses",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = surah.cleanArabicName,
                fontFamily = ScheherazadeQuranFontFamily,
                fontSize = 21.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (onPlayAudio != null) {
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onPlayAudio,
                    modifier = Modifier.testTag("play_surah_${surah.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.pillBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = "Listen to ${surah.englishName}",
                            tint = colors.pillContent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
fun ParahListRow(
    parah: ParahInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("parah_item_${parah.number}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, colors.cardDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumberPillBadge(number = parah.number)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = parah.transliteration,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Verses: ${parah.ayahCount}  ·  ${parah.startSurahName} : ${parah.startAyahNumber}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = parah.arabicName,
                fontFamily = ScheherazadeQuranFontFamily,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlayerState,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onToggleRepeat: () -> Unit,
    onTogglePlayUrdu: (Boolean) -> Unit,
    onOpenReciterPicker: () -> Unit,
    onStop: () -> Unit,
    onJumpToPlayingAyah: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalAasanColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.7.dp, colors.cardDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Top Row: Reciter picker + Repeat pill + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenReciterPicker)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.pillBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = colors.pillContent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = audioState.reciter.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Reciter · tap to change",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    onClick = onToggleRepeat,
                    shape = RoundedCornerShape(50),
                    color = if (audioState.repeatAyah) MaterialTheme.colorScheme.primary else colors.pillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Repeat Ayah",
                            tint = if (audioState.repeatAyah) MaterialTheme.colorScheme.onPrimary else colors.pillContent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (audioState.repeatAyah) "1x" else "Off",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (audioState.repeatAyah) MaterialTheme.colorScheme.onPrimary else colors.pillContent
                        )
                    }
                }

                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Audio Player",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Play Urdu Translation Toggle Card (matches screenshot 180055)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Translate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Play Urdu translation",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "After each ayah",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = audioState.playUrduAfter,
                        onCheckedChange = onTogglePlayUrdu
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Interactive Scrubber Slider
            val duration = audioState.durationMs.coerceAtLeast(1)
            val progress = (audioState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            Slider(
                value = progress,
                onValueChange = { fraction ->
                    if (audioState.durationMs > 0) {
                        onSeekTo((fraction * audioState.durationMs).toInt())
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = colors.pillBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            )

            // Timestamps + Playing Ayah X of Y (tap to jump screen straight to active Ayah)
            val ayahNum = audioState.currentAyah?.numberInSurah ?: 1
            val phaseSuffix = if (audioState.phase == AudioPhase.URDU) " · Urdu Translation" else " · Arabic"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatMillis(audioState.positionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = audioState.errorMessage
                        ?: "Playing Ayah $ayahNum of ${audioState.totalAyahs}$phaseSuffix",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (audioState.errorMessage != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        colors.pillContent
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = onJumpToPlayingAyah != null) { onJumpToPlayingAyah?.invoke() }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    text = formatMillis(audioState.durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5-Button Transport Controls (matches screenshot 180055)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.pillBg)
                        .clickable(onClick = onPrevious),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Ayah",
                        tint = colors.pillContent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.pillBg)
                        .clickable { onSkipBy(-5000) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FastRewind,
                        contentDescription = "Rewind 5 seconds",
                        tint = colors.pillContent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.pillBg)
                        .clickable { onSkipBy(5000) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Forward 5 seconds",
                        tint = colors.pillContent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.pillBg)
                        .clickable(onClick = onNext),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Ayah",
                        tint = colors.pillContent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

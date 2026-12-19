package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.model.ReadingTheme

@Immutable
data class AasanExtendedColors(
    val headerTop: Color,
    val headerBottom: Color,
    val headerContent: Color,
    val headerContentMuted: Color,
    val headerChipBg: Color,
    val headerChipContent: Color,
    val pillBg: Color,
    val pillContent: Color,
    val cardDivider: Color,
    val arabicAccent: Color,
    val wbwArabic: Color,
    val wbwUrdu: Color,
    val metadataFooter: Color,
    val searchHighlight: Color,
    val mushafRuleLine: Color
)

val LocalAasanColors = staticCompositionLocalOf {
    AasanExtendedColors(
        headerTop = ClassicGreenPrimary,
        headerBottom = ClassicGreenDeep,
        headerContent = Color.White,
        headerContentMuted = Color(0xFFCDE5D9),
        headerChipBg = Color.White,
        headerChipContent = ClassicGreenDeep,
        pillBg = ClassicGreenContainer,
        pillContent = ClassicGreenPrimary,
        cardDivider = ClassicGreenDivider,
        arabicAccent = ClassicGreenPrimary,
        wbwArabic = WbwArabicLight,
        wbwUrdu = WbwUrduLight,
        metadataFooter = MetadataOrangeLight,
        searchHighlight = SearchHighlightLight,
        mushafRuleLine = Color(0xFFE4ECE7)
    )
}

private val RoyalBlueScheme = lightColorScheme(
    primary = RoyalBluePrimary,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueContainer,
    onPrimaryContainer = RoyalBlueOnContainer,
    secondary = RoyalBluePrimary,
    onSecondary = Color.White,
    secondaryContainer = RoyalBlueContainer,
    onSecondaryContainer = RoyalBlueOnContainer,
    tertiary = RoyalBlueDeep,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightDivider
)

private val DarkCharcoalScheme = darkColorScheme(
    primary = CharcoalGold,
    onPrimary = Color(0xFF211B09),
    primaryContainer = Color(0xFF332D1B),
    onPrimaryContainer = Color(0xFFF7E8BA),
    secondary = CharcoalGold,
    onSecondary = Color(0xFF211B09),
    secondaryContainer = Color(0xFF2E2C24),
    onSecondaryContainer = CharcoalGold,
    tertiary = CharcoalGold,
    background = CharcoalCanvas,
    onBackground = CharcoalInk,
    surface = CharcoalCard,
    onSurface = CharcoalInk,
    surfaceVariant = CharcoalVariant,
    onSurfaceVariant = CharcoalMuted,
    outline = CharcoalDivider
)

private val DuskBlueScheme = darkColorScheme(
    primary = DuskAccent,
    onPrimary = Color(0xFF14212C),
    primaryContainer = Color(0xFF1F3242),
    onPrimaryContainer = DuskAccent,
    secondary = DuskAccent,
    onSecondary = Color(0xFF14212C),
    secondaryContainer = Color(0xFF1C2D3B),
    onSecondaryContainer = DuskAccent,
    tertiary = DuskAccent,
    background = DuskCanvas,
    onBackground = DuskInk,
    surface = DuskCard,
    onSurface = DuskInk,
    surfaceVariant = DuskVariant,
    onSurfaceVariant = DuskMuted,
    outline = DuskDivider
)

private val NightOledScheme = darkColorScheme(
    primary = NightAccent,
    onPrimary = Color(0xFF0E132B),
    primaryContainer = Color(0xFF1E2642),
    onPrimaryContainer = Color(0xFFD6DFFF),
    secondary = NightAccent,
    onSecondary = Color(0xFF0E132B),
    secondaryContainer = Color(0xFF1B2030),
    onSecondaryContainer = Color(0xFFD6DFFF),
    tertiary = NightAccent,
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightCard,
    onSurface = NightInk,
    surfaceVariant = NightVariant,
    onSurfaceVariant = NightMuted,
    outline = NightDivider
)

private val SepiaScheme = lightColorScheme(
    primary = SepiaHeader,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE0CE),
    onPrimaryContainer = Color(0xFF3E2723),
    secondary = Color(0xFF7B533E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE0CE),
    onSecondaryContainer = Color(0xFF3E2723),
    tertiary = SepiaHeader,
    background = SepiaCanvas,
    onBackground = SepiaInk,
    surface = SepiaCard,
    onSurface = SepiaInk,
    surfaceVariant = SepiaVariant,
    onSurfaceVariant = SepiaMuted,
    outline = SepiaDivider
)

private val ClassicGreenScheme = lightColorScheme(
    primary = ClassicGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = ClassicGreenContainer,
    onPrimaryContainer = ClassicGreenOnContainer,
    secondary = ClassicGreenPrimary,
    onSecondary = Color.White,
    secondaryContainer = ClassicGreenContainer,
    onSecondaryContainer = ClassicGreenOnContainer,
    tertiary = ClassicGreenDeep,
    background = ClassicGreenCanvas,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = Color(0xFFEAF0EC),
    onSurfaceVariant = Color(0xFF5A6B62),
    outline = ClassicGreenDivider
)

private fun extendedColorsFor(theme: ReadingTheme): AasanExtendedColors = when (theme) {
    ReadingTheme.ROYAL_BLUE -> AasanExtendedColors(
        headerTop = RoyalBluePrimary,
        headerBottom = RoyalBlueDeep,
        headerContent = Color.White,
        headerContentMuted = Color(0xFFD6DDFB),
        headerChipBg = Color.White,
        headerChipContent = RoyalBlueDeep,
        pillBg = RoyalBlueContainer,
        pillContent = RoyalBluePrimary,
        cardDivider = LightDivider,
        arabicAccent = RoyalBluePrimary,
        wbwArabic = WbwArabicLight,
        wbwUrdu = WbwUrduLight,
        metadataFooter = MetadataOrangeLight,
        searchHighlight = SearchHighlightLight,
        mushafRuleLine = Color(0xFFE9ECF2)
    )
    ReadingTheme.DARK_CHARCOAL -> AasanExtendedColors(
        headerTop = CharcoalHeader,
        headerBottom = CharcoalCanvas,
        headerContent = CharcoalInk,
        headerContentMuted = CharcoalMuted,
        headerChipBg = CharcoalGold,
        headerChipContent = Color(0xFF1C180B),
        pillBg = Color(0xFF2C2C27),
        pillContent = CharcoalGold,
        cardDivider = CharcoalDivider,
        arabicAccent = CharcoalGold,
        wbwArabic = WbwArabicDark,
        wbwUrdu = WbwUrduDark,
        metadataFooter = MetadataOrangeDark,
        searchHighlight = SearchHighlightDark,
        mushafRuleLine = Color(0xFF2D2D28)
    )
    ReadingTheme.DUSK_BLUE -> AasanExtendedColors(
        headerTop = DuskHeader,
        headerBottom = DuskCanvas,
        headerContent = DuskInk,
        headerContentMuted = DuskMuted,
        headerChipBg = DuskAccent,
        headerChipContent = DuskHeader,
        pillBg = Color(0xFF1D2F3D),
        pillContent = DuskAccent,
        cardDivider = DuskDivider,
        arabicAccent = DuskAccent,
        wbwArabic = WbwArabicDark,
        wbwUrdu = WbwUrduDark,
        metadataFooter = MetadataOrangeDark,
        searchHighlight = SearchHighlightDark,
        mushafRuleLine = Color(0xFF1F3140)
    )
    ReadingTheme.NIGHT_OLED -> AasanExtendedColors(
        headerTop = NightHeader,
        headerBottom = NightCanvas,
        headerContent = NightInk,
        headerContentMuted = NightMuted,
        headerChipBg = NightAccent,
        headerChipContent = NightHeader,
        pillBg = Color(0xFF1D2234),
        pillContent = NightAccent,
        cardDivider = NightDivider,
        arabicAccent = NightAccent,
        wbwArabic = WbwArabicDark,
        wbwUrdu = WbwUrduDark,
        metadataFooter = MetadataOrangeDark,
        searchHighlight = SearchHighlightDark,
        mushafRuleLine = Color(0xFF1E2332)
    )
    ReadingTheme.SEPIA -> AasanExtendedColors(
        headerTop = SepiaHeader,
        headerBottom = SepiaHeaderDeep,
        headerContent = Color(0xFFFBF6EC),
        headerContentMuted = Color(0xFFE3D5C5),
        headerChipBg = Color(0xFFFBF6EC),
        headerChipContent = SepiaHeaderDeep,
        pillBg = Color(0xFFEDE0CE),
        pillContent = SepiaHeader,
        cardDivider = SepiaDivider,
        arabicAccent = SepiaHeader,
        wbwArabic = Color(0xFFB71C1C),
        wbwUrdu = Color(0xFF1A438A),
        metadataFooter = Color(0xFFB85E12),
        searchHighlight = SearchHighlightLight,
        mushafRuleLine = Color(0xFFE5DAC6)
    )
    ReadingTheme.CLASSIC_GREEN -> AasanExtendedColors(
        headerTop = ClassicGreenPrimary,
        headerBottom = ClassicGreenDeep,
        headerContent = Color.White,
        headerContentMuted = Color(0xFFCDE5D9),
        headerChipBg = Color.White,
        headerChipContent = ClassicGreenDeep,
        pillBg = ClassicGreenContainer,
        pillContent = ClassicGreenPrimary,
        cardDivider = ClassicGreenDivider,
        arabicAccent = ClassicGreenPrimary,
        wbwArabic = WbwArabicLight,
        wbwUrdu = WbwUrduLight,
        metadataFooter = MetadataOrangeLight,
        searchHighlight = SearchHighlightLight,
        mushafRuleLine = Color(0xFFE4ECE7)
    )
}

@Composable
fun AasanQuranTheme(
    readingTheme: ReadingTheme = ReadingTheme.CLASSIC_GREEN,
    content: @Composable () -> Unit
) {
    val colorScheme = when (readingTheme) {
        ReadingTheme.ROYAL_BLUE -> RoyalBlueScheme
        ReadingTheme.DARK_CHARCOAL -> DarkCharcoalScheme
        ReadingTheme.DUSK_BLUE -> DuskBlueScheme
        ReadingTheme.NIGHT_OLED -> NightOledScheme
        ReadingTheme.SEPIA -> SepiaScheme
        ReadingTheme.CLASSIC_GREEN -> ClassicGreenScheme
    }
    val extended = extendedColorsFor(readingTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = extended.headerTop.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    CompositionLocalProvider(LocalAasanColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

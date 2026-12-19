package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UrduFontChoice

val UiFontFamily: FontFamily = FontFamily.SansSerif

val ScheherazadeQuranFontFamily = FontFamily(
    Font(R.font.scheherazade_new, FontWeight.Normal),
    Font(R.font.scheherazade_new, FontWeight.Bold)
)

val GulzarUrduFontFamily = FontFamily(
    Font(R.font.gulzar, FontWeight.Normal)
)

val NotoNastaliqUrduFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal)
)

fun urduFontFamilyFor(choice: UrduFontChoice): FontFamily = when (choice) {
    UrduFontChoice.GULZAR -> GulzarUrduFontFamily
    UrduFontChoice.NOTO_NASTALIQ -> NotoNastaliqUrduFontFamily
    UrduFontChoice.SCHEHERAZADE -> ScheherazadeQuranFontFamily
}

val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Suppress("DEPRECATION")
fun arabicTextStyle(fontSizeSp: Float): TextStyle = TextStyle(
    fontFamily = ScheherazadeQuranFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = fontSizeSp.sp,
    lineHeight = (fontSizeSp * 1.95f).sp,
    platformStyle = PlatformTextStyle(includeFontPadding = true)
)

@Suppress("DEPRECATION")
fun urduTextStyle(
    fontSizeSp: Float,
    choice: UrduFontChoice = UrduFontChoice.GULZAR
): TextStyle {
    val lineMultiplier = when (choice) {
        UrduFontChoice.GULZAR -> 1.90f
        UrduFontChoice.NOTO_NASTALIQ -> 2.15f
        UrduFontChoice.SCHEHERAZADE -> 1.75f
    }
    return TextStyle(
        fontFamily = urduFontFamilyFor(choice),
        fontWeight = FontWeight.Normal,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * lineMultiplier).sp,
        platformStyle = PlatformTextStyle(includeFontPadding = true)
    )
}

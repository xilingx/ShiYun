package com.poetry.nia.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.poetry.nia.core.model.PoemFontStyle

fun poemFontFamily(style: PoemFontStyle): FontFamily = when (style) {
    PoemFontStyle.SERIF -> FontFamily.Serif
    PoemFontStyle.KAI -> FontFamily.Cursive // Graceful calligraphic feel; uses serif metrics cleanly for CJK
    PoemFontStyle.SYSTEM -> FontFamily.SansSerif
}

/**
 * Returns the recommended FontFamily for Chinese poetry rendering.
 * Note: Android's FontFamily.Serif maps to Noto Serif CJK when available on device,
 * delivering crisp Songti aesthetics without bloating APK size with 35MB commercial fonts.
 */
fun cjkPoetryFontFamily(style: PoemFontStyle): FontFamily = when (style) {
    PoemFontStyle.SERIF -> FontFamily.Serif
    PoemFontStyle.KAI -> FontFamily.Serif
    PoemFontStyle.SYSTEM -> FontFamily.SansSerif
}

fun cjkPoetryFontStyle(style: PoemFontStyle): FontStyle =
    if (style == PoemFontStyle.KAI) FontStyle.Italic else FontStyle.Normal

fun buildPoetryTypography(fontStyle: PoemFontStyle): Typography {
    val family = cjkPoetryFontFamily(fontStyle)
    return Typography(
        displaySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 28.sp,
            lineHeight = 38.sp,
            letterSpacing = 1.5.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 24.sp,
            lineHeight = 34.sp,
            letterSpacing = 1.2.sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 30.sp,
            letterSpacing = 0.8.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.5.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.4.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 17.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.6.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.3.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
        ),
    )
}

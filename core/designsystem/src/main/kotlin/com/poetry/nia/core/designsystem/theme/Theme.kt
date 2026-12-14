package com.poetry.nia.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PoemFontStyle

@Immutable
data class PoetryColorPalette(
    val paperTheme: PaperTheme,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val pinyinColor: Color,
    val accent: Color,
    val accentContainer: Color,
    val divider: Color,
    val paperGrainColor: Color,
    val isDark: Boolean,
)

val LocalPoetryColors = staticCompositionLocalOf {
    paletteFor(PaperTheme.XUAN_WHITE)
}

fun paletteFor(theme: PaperTheme): PoetryColorPalette = when (theme) {
    PaperTheme.XUAN_WHITE -> PoetryColorPalette(
        paperTheme = theme,
        background = XuanPaperBg,
        surface = XuanPaperSurface,
        surfaceVariant = XuanPaperSurfaceVariant,
        inkPrimary = XuanInkPrimary,
        inkSecondary = XuanInkSecondary,
        pinyinColor = XuanInkPinyin,
        accent = CinnabarRed,
        accentContainer = CinnabarContainer,
        divider = XuanDivider,
        paperGrainColor = Color(0xFF9B8B73),
        isDark = false,
    )

    PaperTheme.ANTIQUE_YELLOW -> PoetryColorPalette(
        paperTheme = theme,
        background = AntiquePaperBg,
        surface = AntiquePaperSurface,
        surfaceVariant = AntiquePaperSurfaceVariant,
        inkPrimary = AntiqueInkPrimary,
        inkSecondary = AntiqueInkSecondary,
        pinyinColor = AntiqueInkPinyin,
        accent = CinnabarRed,
        accentContainer = Color(0xFFEBD8D0),
        divider = AntiqueDivider,
        paperGrainColor = Color(0xFF8C7352),
        isDark = false,
    )

    PaperTheme.BAMBOO_GREEN -> PoetryColorPalette(
        paperTheme = theme,
        background = BambooPaperBg,
        surface = BambooPaperSurface,
        surfaceVariant = BambooPaperSurfaceVariant,
        inkPrimary = BambooInkPrimary,
        inkSecondary = BambooInkSecondary,
        pinyinColor = BambooInkPinyin,
        accent = CinnabarRed,
        accentContainer = Color(0xFFD9E6D6),
        divider = BambooDivider,
        paperGrainColor = Color(0xFF6B8468),
        isDark = false,
    )

    PaperTheme.INK_NIGHT -> PoetryColorPalette(
        paperTheme = theme,
        background = InkNightBg,
        surface = InkNightSurface,
        surfaceVariant = InkNightSurfaceVariant,
        inkPrimary = InkNightText,
        inkSecondary = InkNightSecondary,
        pinyinColor = InkNightPinyin,
        accent = CinnabarRedDark,
        accentContainer = CinnabarContainerDark,
        divider = InkNightDivider,
        paperGrainColor = Color(0xFF6A6560),
        isDark = true,
    )
}

@Composable
fun PoetryTheme(
    paperTheme: PaperTheme = PaperTheme.XUAN_WHITE,
    fontStyle: PoemFontStyle = PoemFontStyle.SERIF,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(paperTheme)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.accentContainer,
            onPrimaryContainer = palette.inkPrimary,
            secondary = AntiqueGold,
            background = palette.background,
            onBackground = palette.inkPrimary,
            surface = palette.surface,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.divider,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.accentContainer,
            onPrimaryContainer = palette.accent,
            secondary = AntiqueGold,
            background = palette.background,
            onBackground = palette.inkPrimary,
            surface = palette.surface,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.divider,
        )
    }

    CompositionLocalProvider(LocalPoetryColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildPoetryTypography(fontStyle),
            content = content,
        )
    }
}

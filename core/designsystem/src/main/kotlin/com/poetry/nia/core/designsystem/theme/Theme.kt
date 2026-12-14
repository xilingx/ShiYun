package com.poetry.nia.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PoemFontStyle

@Immutable
data class PoetryColorPalette(
    val paperTheme: PaperTheme,
    val accentTheme: AccentColorTheme,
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
    paletteFor(PaperTheme.XUAN_WHITE, AccentColorTheme.CINNABAR)
}

fun accentColorsFor(accentTheme: AccentColorTheme, isDark: Boolean): Pair<Color, Color> =
    when (accentTheme) {
        AccentColorTheme.CINNABAR -> if (isDark) {
            CinnabarRedDark to CinnabarContainerDark
        } else {
            CinnabarRed to CinnabarContainer
        }

        AccentColorTheme.AZURE_INK -> if (isDark) {
            Color(0xFF6FA3D6) to Color(0xFF1F3244)
        } else {
            Color(0xFF2B4C6F) to Color(0xFFDCE7F2)
        }

        AccentColorTheme.BAMBOO_JADE -> if (isDark) {
            Color(0xFF6CC296) to Color(0xFF1E382B)
        } else {
            Color(0xFF2E6B4E) to Color(0xFFDCECE4)
        }

        AccentColorTheme.AUTUMN_GOLD -> if (isDark) {
            Color(0xFFD9A75A) to Color(0xFF3E301D)
        } else {
            Color(0xFF9C6B28) to Color(0xFFF3E7D4)
        }

        AccentColorTheme.PLUM_PURPLE -> if (isDark) {
            Color(0xFFC084AE) to Color(0xFF392333)
        } else {
            Color(0xFF6D3B5E) to Color(0xFFEDE0EA)
        }

        AccentColorTheme.INK_CHARCOAL -> if (isDark) {
            Color(0xFFB5AEA7) to Color(0xFF33312F)
        } else {
            Color(0xFF3D3A37) to Color(0xFFE6E3DF)
        }
    }

fun paletteFor(
    theme: PaperTheme,
    accentTheme: AccentColorTheme = AccentColorTheme.CINNABAR,
): PoetryColorPalette {
    val isDark = theme == PaperTheme.INK_NIGHT
    val (accent, accentContainer) = accentColorsFor(accentTheme, isDark)

    return when (theme) {
        PaperTheme.XUAN_WHITE -> PoetryColorPalette(
            paperTheme = theme,
            accentTheme = accentTheme,
            background = XuanPaperBg,
            surface = XuanPaperSurface,
            surfaceVariant = XuanPaperSurfaceVariant,
            inkPrimary = XuanInkPrimary,
            inkSecondary = XuanInkSecondary,
            pinyinColor = XuanInkPinyin,
            accent = accent,
            accentContainer = accentContainer,
            divider = XuanDivider,
            paperGrainColor = Color(0xFF9B8B73),
            isDark = false,
        )

        PaperTheme.ANTIQUE_YELLOW -> PoetryColorPalette(
            paperTheme = theme,
            accentTheme = accentTheme,
            background = AntiquePaperBg,
            surface = AntiquePaperSurface,
            surfaceVariant = AntiquePaperSurfaceVariant,
            inkPrimary = AntiqueInkPrimary,
            inkSecondary = AntiqueInkSecondary,
            pinyinColor = AntiqueInkPinyin,
            accent = accent,
            accentContainer = accentContainer,
            divider = AntiqueDivider,
            paperGrainColor = Color(0xFF8C7352),
            isDark = false,
        )

        PaperTheme.BAMBOO_GREEN -> PoetryColorPalette(
            paperTheme = theme,
            accentTheme = accentTheme,
            background = BambooPaperBg,
            surface = BambooPaperSurface,
            surfaceVariant = BambooPaperSurfaceVariant,
            inkPrimary = BambooInkPrimary,
            inkSecondary = BambooInkSecondary,
            pinyinColor = BambooInkPinyin,
            accent = accent,
            accentContainer = accentContainer,
            divider = BambooDivider,
            paperGrainColor = Color(0xFF6B8468),
            isDark = false,
        )

        PaperTheme.INK_NIGHT -> PoetryColorPalette(
            paperTheme = theme,
            accentTheme = accentTheme,
            background = InkNightBg,
            surface = InkNightSurface,
            surfaceVariant = InkNightSurfaceVariant,
            inkPrimary = InkNightText,
            inkSecondary = InkNightSecondary,
            pinyinColor = InkNightPinyin,
            accent = accent,
            accentContainer = accentContainer,
            divider = InkNightDivider,
            paperGrainColor = Color(0xFF6A6560),
            isDark = true,
        )
    }
}

@Composable
fun PoetryTheme(
    paperTheme: PaperTheme = PaperTheme.XUAN_WHITE,
    accentTheme: AccentColorTheme = AccentColorTheme.CINNABAR,
    fontStyle: PoemFontStyle = PoemFontStyle.SERIF,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(paperTheme, accentTheme)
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

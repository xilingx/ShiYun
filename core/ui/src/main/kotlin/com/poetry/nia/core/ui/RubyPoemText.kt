package com.poetry.nia.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.designsystem.theme.cjkPoetryFontFamily
import com.poetry.nia.core.designsystem.theme.cjkPoetryFontStyle
import com.poetry.nia.core.model.PinyinChar
import com.poetry.nia.core.model.PoemFontStyle

/**
 * Classical Chinese poetry Ruby-annotation text component.
 *
 * Renders each Hanzi paired vertically with its centered tone-marked pinyin above it,
 * while keeping punctuation cleanly aligned on the baseline without pinyin.
 * Wraps gracefully via FlowRow so a character and its pinyin never split across lines.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RubyPoemLine(
    tokens: List<PinyinChar>,
    showPinyin: Boolean,
    fontStyle: PoemFontStyle,
    modifier: Modifier = Modifier,
    charFontSize: TextUnit = 22.sp,
    pinyinFontSize: TextUnit = 11.sp,
    charWeight: FontWeight = FontWeight.Normal,
    charColor: Color = LocalPoetryColors.current.inkPrimary,
    pinyinColor: Color = LocalPoetryColors.current.pinyinColor,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
) {
    val family = cjkPoetryFontFamily(fontStyle)
    val style = cjkPoetryFontStyle(fontStyle)

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = Arrangement.spacedBy(if (showPinyin) 8.dp else 4.dp),
    ) {
        for (token in tokens) {
            RubyCharacterCell(
                token = token,
                showPinyin = showPinyin,
                charFontSize = charFontSize,
                pinyinFontSize = pinyinFontSize,
                charWeight = charWeight,
                charColor = charColor,
                pinyinColor = pinyinColor,
                fontFamily = family,
                fontStyle = style,
            )
        }
    }
}

@Composable
private fun RubyCharacterCell(
    token: PinyinChar,
    showPinyin: Boolean,
    charFontSize: TextUnit,
    pinyinFontSize: TextUnit,
    charWeight: FontWeight,
    charColor: Color,
    pinyinColor: Color,
    fontFamily: FontFamily,
    fontStyle: androidx.compose.ui.text.font.FontStyle,
) {
    val horizontalPad = if (token.isPunctuation) 0.dp else if (showPinyin) 3.dp else 1.5.dp
    Column(
        modifier = Modifier
            .padding(horizontal = horizontalPad)
            .widthIn(min = if (token.isPunctuation) 10.dp else if (showPinyin) 24.dp else 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showPinyin) {
            Text(
                text = if (token.isPunctuation || token.pinyin.isNullOrBlank()) " " else token.pinyin!!,
                color = pinyinColor,
                fontSize = pinyinFontSize,
                lineHeight = (pinyinFontSize.value * 1.25f).sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(modifier = Modifier.height(1.dp))
        }
        Text(
            text = token.char.toString(),
            color = charColor,
            fontSize = charFontSize,
            lineHeight = (charFontSize.value * 1.32f).sp,
            fontFamily = fontFamily,
            fontStyle = fontStyle,
            fontWeight = charWeight,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun RubyPoemBody(
    annotatedParagraphs: List<List<PinyinChar>>,
    showPinyin: Boolean,
    fontStyle: PoemFontStyle,
    fontScale: Float,
    modifier: Modifier = Modifier,
) {
    val charSize = (21f * fontScale).sp
    val pinyinSize = (10.5f * fontScale).sp
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (showPinyin) 14.dp else 10.dp),
    ) {
        annotatedParagraphs.forEach { lineTokens ->
            RubyPoemLine(
                tokens = lineTokens,
                showPinyin = showPinyin,
                fontStyle = fontStyle,
                charFontSize = charSize,
                pinyinFontSize = pinyinSize,
            )
        }
    }
}

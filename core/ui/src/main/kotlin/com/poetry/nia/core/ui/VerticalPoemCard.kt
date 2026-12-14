package com.poetry.nia.core.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poetry.nia.core.designsystem.component.CinnabarSeal
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.designsystem.theme.cjkPoetryFontFamily
import com.poetry.nia.core.designsystem.theme.cjkPoetryFontStyle
import com.poetry.nia.core.model.Poem
import com.poetry.nia.core.model.PoemFontStyle

/**
 * Traditional right-to-left vertical poetry layout (古风竖排),
 * inspired by XiChuangZhu's vertical quote & reader display.
 */
@Composable
fun VerticalPoemLayout(
    poem: Poem,
    fontStyle: PoemFontStyle,
    fontScale: Float,
    modifier: Modifier = Modifier,
    maxColumns: Int = 12,
) {
    val colors = LocalPoetryColors.current
    val family = cjkPoetryFontFamily(fontStyle)
    val style = cjkPoetryFontStyle(fontStyle)

    // Split paragraphs into clean vertical clauses (on Chinese sentence punctuation)
    val clauses = poem.paragraphs
        .flatMap { line ->
            line.split(Regex("(?<=[，。！？；])"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }
        .take(maxColumns)

    val charSize = (20f * fontScale).sp
    val titleSize = (18f * fontScale).sp
    val metaSize = (14f * fontScale).sp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Top,
    ) {
        // Leftmost column: author + seal (in traditional R-to-L reading order, signature sits on the left)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 24.dp),
        ) {
            CinnabarSeal(text = poem.sealText, size = 20.dp)
            Spacer(modifier = Modifier.height(6.dp))
            poem.author.forEach { ch ->
                Text(
                    text = ch.toString(),
                    color = colors.inkSecondary,
                    fontSize = metaSize,
                    fontFamily = family,
                    fontStyle = style,
                )
            }
        }

        // Poem body columns displayed right-to-left (reverse order so first clause is on the right)
        clauses.reversed().forEach { clause ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                clause.forEach { ch ->
                    Text(
                        text = ch.toString(),
                        color = colors.inkPrimary,
                        fontSize = charSize,
                        fontFamily = family,
                        fontStyle = style,
                    )
                }
            }
        }

        // Rightmost column: poem title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            poem.title.take(14).forEach { ch ->
                Text(
                    text = ch.toString(),
                    color = colors.inkPrimary,
                    fontSize = titleSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = family,
                    fontStyle = style,
                )
            }
        }
    }
}

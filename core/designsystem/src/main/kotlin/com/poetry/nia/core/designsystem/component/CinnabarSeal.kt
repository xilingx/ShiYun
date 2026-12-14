package com.poetry.nia.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors

/**
 * Traditional Chinese cinnabar-red square seal stamp (朱砂印章),
 * matching the iconic dynasty/brand stamp aesthetic from XiChuangZhu.
 */
@Composable
fun CinnabarSeal(
    text: String,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    outlined: Boolean = false,
) {
    val colors = LocalPoetryColors.current
    val shape = RoundedCornerShape(4.dp)
    val fontSize = (size.value * 0.54f).sp

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(
                if (outlined) {
                    Modifier.border(1.dp, colors.accent, shape)
                } else {
                    Modifier.background(colors.accent)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.take(1),
            color = if (outlined) colors.accent else Color(0xFFFFF8F2),
            fontSize = fontSize,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            lineHeight = fontSize,
        )
    }
}

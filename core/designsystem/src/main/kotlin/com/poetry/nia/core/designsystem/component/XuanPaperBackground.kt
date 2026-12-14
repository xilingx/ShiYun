package com.poetry.nia.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import kotlin.random.Random

/**
 * Procedural Xuan-paper (宣纸) background surface with subtle warm vignette,
 * organic fine paper fiber speckles, and gentle ink-wash corner depth.
 */
@Composable
fun XuanPaperBackground(
    modifier: Modifier = Modifier,
    showCornerInkWash: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalPoetryColors.current
    val grainSeeds = remember {
        val rng = Random(20260815)
        List(160) {
            Triple(
                rng.nextFloat(),
                rng.nextFloat(),
                0.6f + rng.nextFloat() * 1.4f,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft warm parchment radial gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.surface.copy(alpha = if (colors.isDark) 0.14f else 0.55f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.35f),
                    radius = maxOf(w, h) * 0.75f,
                ),
            )

            // Delicate ink-wash cloud accents at top-right and bottom-left corners
            if (showCornerInkWash) {
                val washColor = if (colors.isDark) {
                    colors.accent.copy(alpha = 0.05f)
                } else {
                    colors.paperGrainColor.copy(alpha = 0.07f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(washColor, Color.Transparent),
                        center = Offset(w * 0.92f, h * 0.08f),
                        radius = w * 0.55f,
                    ),
                    radius = w * 0.55f,
                    center = Offset(w * 0.92f, h * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(washColor, Color.Transparent),
                        center = Offset(w * 0.08f, h * 0.90f),
                        radius = w * 0.50f,
                    ),
                    radius = w * 0.50f,
                    center = Offset(w * 0.08f, h * 0.90f),
                )
            }

            // Organic Xuan-paper fiber speckles
            val dotAlpha = if (colors.isDark) 0.05f else 0.09f
            val dotColor = colors.paperGrainColor.copy(alpha = dotAlpha)
            for ((rx, ry, radius) in grainSeeds) {
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = Offset(rx * w, ry * h),
                )
            }
        }
        content()
    }
}

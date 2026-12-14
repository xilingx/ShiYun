package com.poetry.nia.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.designsystem.theme.accentColorsFor
import com.poetry.nia.core.designsystem.theme.paletteFor
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.ReadingPreferences

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReadingSettingsSheet(
    preferences: ReadingPreferences,
    onDismiss: () -> Unit,
    onTogglePinyin: (Boolean) -> Unit,
    onSelectPaperTheme: (PaperTheme) -> Unit,
    onSelectAccentTheme: (AccentColorTheme) -> Unit,
    onSelectFontStyle: (PoemFontStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleVertical: (Boolean) -> Unit,
) {
    val colors = LocalPoetryColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.inkPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "主题配色与纸墨设置",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary,
            )

            // Paper theme swatches
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("纸张背景", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PaperTheme.entries.forEach { theme ->
                        val previewPalette = paletteFor(theme, preferences.accentTheme)
                        val selected = theme == preferences.paperTheme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPaperTheme(theme) }
                                .padding(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(previewPalette.background)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) colors.accent else colors.divider,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.accent else colors.inkSecondary,
                            )
                        }
                    }
                }
            }

            // Chinese traditional accent color swatches
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("主题配色", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AccentColorTheme.entries.forEach { accent ->
                        val (swatchColor, _) = accentColorsFor(accent, colors.isDark)
                        val selected = accent == preferences.accentTheme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectAccentTheme(accent) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 0.dp,
                                        color = if (selected) colors.inkPrimary else Color.Transparent,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = accent.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.accent else colors.inkSecondary,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.divider)

            // Pinyin toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("古诗词注音", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Text("在汉字正上方显示带声调拼音", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                }
                Switch(
                    checked = preferences.showPinyin,
                    onCheckedChange = onTogglePinyin,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                )
            }

            // Vertical layout toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("古风竖排", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Text("从右向左传统竖排阅读", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                }
                Switch(
                    checked = preferences.isVerticalLayout,
                    onCheckedChange = onToggleVertical,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                )
            }

            HorizontalDivider(color = colors.divider)

            // Font style chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("字体风格", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PoemFontStyle.entries.forEach { font ->
                        val selected = font == preferences.fontStyle
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFontStyle(font) },
                            label = { Text(font.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accentContainer,
                                selectedLabelColor = colors.accent,
                            ),
                            border = BorderStroke(
                                0.8.dp,
                                if (selected) colors.accent else colors.divider,
                            ),
                        )
                    }
                }
            }

            // Font scale slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("字号大小", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Text(
                        text = "${(preferences.fontScale * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.accent,
                    )
                }
                Slider(
                    value = preferences.fontScale,
                    onValueChange = onFontScaleChange,
                    valueRange = 0.85f..1.45f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

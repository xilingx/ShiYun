package com.poetry.nia.feature.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poetry.nia.core.designsystem.component.CinnabarSeal
import com.poetry.nia.core.designsystem.component.XuanPaperBackground
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.ui.ReadingSettingsSheet
import com.poetry.nia.core.ui.RubyPoemBody
import com.poetry.nia.core.ui.RubyPoemLine
import com.poetry.nia.core.ui.VerticalPoemLayout

@Composable
fun PoemDetailRoute(
    onBackClick: () -> Unit,
    viewModel: PoemDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PoemDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onToggleBookmark = viewModel::toggleBookmark,
        onTogglePinyin = viewModel::setShowPinyin,
        onSelectPaperTheme = viewModel::setPaperTheme,
        onSelectAccentTheme = viewModel::setAccentTheme,
        onSelectFontStyle = viewModel::setFontStyle,
        onFontScaleChange = viewModel::setFontScale,
        onToggleVertical = viewModel::setVerticalLayout,
    )
}

@Composable
fun PoemDetailScreen(
    uiState: PoemDetailUiState,
    onBackClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTogglePinyin: (Boolean) -> Unit,
    onSelectPaperTheme: (PaperTheme) -> Unit,
    onSelectAccentTheme: (AccentColorTheme) -> Unit,
    onSelectFontStyle: (PoemFontStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleVertical: (Boolean) -> Unit,
) {
    val colors = LocalPoetryColors.current
    val clipboard = LocalClipboardManager.current
    var showSettings by remember { mutableStateOf(false) }

    XuanPaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar: Back + One-tap Pinyin toggle + Paper/Font settings + Bookmark
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "返回",
                        tint = colors.inkPrimary,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Iconic one-tap "注音" capsule toggle
                    val pinyinOn = uiState.preferences.showPinyin
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (pinyinOn) colors.accent else colors.surface.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, if (pinyinOn) colors.accent else colors.divider),
                        modifier = Modifier.clickable { onTogglePinyin(!pinyinOn) },
                    ) {
                        Text(
                            text = if (pinyinOn) "注音 · 开" else "注音 · 关",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (pinyinOn) Color.White else colors.inkSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "纸墨设置",
                            tint = colors.inkPrimary,
                        )
                    }

                    uiState.detail?.let { detail ->
                        IconButton(
                            onClick = {
                                val text = buildString {
                                    appendLine(detail.poem.title)
                                    appendLine(detail.poem.dynastyAndAuthor)
                                    appendLine()
                                    detail.poem.paragraphs.forEach { appendLine(it) }
                                }
                                clipboard.setText(AnnotatedString(text))
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "复制诗词",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (detail.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (detail.isBookmarked) "取消收藏" else "收藏",
                                tint = if (detail.isBookmarked) colors.accent else colors.inkPrimary,
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.accent)
                }
            } else {
                val detail = uiState.detail
                if (detail == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("未找到该首诗词", color = colors.inkSecondary)
                    }
                } else {
                    val prefs = uiState.preferences
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (prefs.isVerticalLayout) {
                            Spacer(modifier = Modifier.height(12.dp))
                            VerticalPoemLayout(
                                poem = detail.poem,
                                fontStyle = prefs.fontStyle,
                                fontScale = prefs.fontScale,
                            )
                        } else {
                            // Title (with synchronized Ruby pinyin)
                            RubyPoemLine(
                                tokens = uiState.titlePinyin,
                                showPinyin = prefs.showPinyin,
                                fontStyle = prefs.fontStyle,
                                charFontSize = (24f * prefs.fontScale).sp,
                                pinyinFontSize = (10.5f * prefs.fontScale).sp,
                                charWeight = FontWeight.SemiBold,
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Dynasty Seal + Author
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                CinnabarSeal(text = detail.poem.sealText, size = 20.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = detail.poem.dynastyAndAuthor,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.inkSecondary,
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // Main Poem Body with Ruby Pinyin
                            RubyPoemBody(
                                annotatedParagraphs = uiState.bodyPinyin,
                                showPinyin = prefs.showPinyin,
                                fontStyle = prefs.fontStyle,
                                fontScale = prefs.fontScale,
                            )
                        }

                        // Tags
                        if (detail.poem.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(32.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                detail.poem.tags.take(4).forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.surfaceVariant.copy(alpha = 0.7f),
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.inkSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Author biography card
                        detail.authorInfo?.takeIf { it.description.isNotBlank() }?.let { author ->
                            Spacer(modifier = Modifier.height(28.dp))
                            HorizontalDivider(thickness = 0.6.dp, color = colors.divider)
                            Spacer(modifier = Modifier.height(20.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surface.copy(alpha = 0.85f),
                                border = BorderStroke(0.6.dp, colors.divider),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CinnabarSeal(text = "传", size = 20.dp, outlined = true)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${author.name}小传",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.inkPrimary,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = author.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.inkSecondary,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(36.dp))
                    }
                }
            }
        }
    }

    if (showSettings) {
        ReadingSettingsSheet(
            preferences = uiState.preferences,
            onDismiss = { showSettings = false },
            onTogglePinyin = onTogglePinyin,
            onSelectPaperTheme = onSelectPaperTheme,
            onSelectAccentTheme = onSelectAccentTheme,
            onSelectFontStyle = onSelectFontStyle,
            onFontScaleChange = onFontScaleChange,
            onToggleVertical = onToggleVertical,
        )
    }
}

package com.poetry.nia.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poetry.nia.core.designsystem.component.CinnabarSeal
import com.poetry.nia.core.designsystem.component.XuanPaperBackground
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PinyinChar
import com.poetry.nia.core.model.Poem
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.ReadingPreferences
import com.poetry.nia.core.ui.PoemListCard
import com.poetry.nia.core.ui.ReadingSettingsSheet
import com.poetry.nia.core.ui.RubyPoemLine

@Composable
fun HomeRoute(
    onPoemClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onPoemClick = onPoemClick,
        onShuffleDaily = viewModel::shuffleDailyPoem,
        onSelectCollection = viewModel::selectCollection,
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
fun HomeScreen(
    uiState: HomeUiState,
    onPoemClick: (Long) -> Unit,
    onShuffleDaily: () -> Unit,
    onSelectCollection: (HomeCollection) -> Unit,
    onToggleBookmark: (Long) -> Unit,
    onTogglePinyin: (Boolean) -> Unit,
    onSelectPaperTheme: (PaperTheme) -> Unit,
    onSelectAccentTheme: (AccentColorTheme) -> Unit,
    onSelectFontStyle: (PoemFontStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleVertical: (Boolean) -> Unit,
) {
    val colors = LocalPoetryColors.current
    var showThemeSheet by remember { mutableStateOf(false) }

    XuanPaperBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Poetic Header
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CinnabarSeal(text = "拾", size = 26.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "拾韵",
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.inkPrimary,
                            )
                            Text(
                                text = "品读中华千年诗词",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showThemeSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "主题配色",
                                tint = colors.accent,
                            )
                        }
                        IconButton(onClick = onShuffleDaily) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "换一首每日诗词",
                                tint = colors.inkSecondary,
                            )
                        }
                    }
                }
            }

            // Daily Poem Hero Card
            uiState.dailyPoem?.let { dailyPoem ->
                item(key = "daily_card") {
                    DailyPoemHeroCard(
                        poem = dailyPoem,
                        annotatedLines = uiState.dailyPreviewPinyin,
                        isBookmarked = uiState.isDailyBookmarked,
                        preferences = uiState.preferences,
                        onClick = { onPoemClick(dailyPoem.id) },
                        onToggleBookmark = { onToggleBookmark(dailyPoem.id) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // Collection filter chips
            item(key = "collections") {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = "雅集文库",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(HomeCollection.entries) { collection ->
                            val selected = collection == uiState.selectedCollection
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCollection(collection) },
                                label = { Text(collection.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colors.surface.copy(alpha = 0.85f),
                                    labelColor = colors.inkSecondary,
                                    selectedContainerColor = colors.accent,
                                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                ),
                                border = BorderStroke(
                                    0.6.dp,
                                    if (selected) colors.accent else colors.divider,
                                ),
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = colors.accent)
                    }
                }
            } else {
                items(
                    items = uiState.poems,
                    key = { it.poem.id },
                ) { item ->
                    PoemListCard(
                        poem = item.poem,
                        isBookmarked = item.isBookmarked,
                        onClick = { onPoemClick(item.poem.id) },
                        onToggleBookmark = { onToggleBookmark(item.poem.id) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }

    if (showThemeSheet) {
        ReadingSettingsSheet(
            preferences = uiState.preferences,
            onDismiss = { showThemeSheet = false },
            onTogglePinyin = onTogglePinyin,
            onSelectPaperTheme = onSelectPaperTheme,
            onSelectAccentTheme = onSelectAccentTheme,
            onSelectFontStyle = onSelectFontStyle,
            onFontScaleChange = onFontScaleChange,
            onToggleVertical = onToggleVertical,
        )
    }
}

@Composable
private fun DailyPoemHeroCard(
    poem: Poem,
    annotatedLines: List<List<PinyinChar>>,
    isBookmarked: Boolean,
    preferences: ReadingPreferences,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPoetryColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface.copy(alpha = 0.94f),
        border = BorderStroke(0.8.dp, colors.divider),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.accentContainer.copy(alpha = 0.7f),
                ) {
                    Text(
                        text = "每日一诗",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "取消收藏" else "收藏",
                        tint = if (isBookmarked) colors.accent else colors.inkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = poem.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (annotatedLines.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(if (preferences.showPinyin) 12.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    annotatedLines.forEach { tokens ->
                        RubyPoemLine(
                            tokens = tokens,
                            showPinyin = preferences.showPinyin,
                            fontStyle = preferences.fontStyle,
                            charFontSize = 20.sp,
                            pinyinFontSize = 10.sp,
                        )
                    }
                }
            } else {
                poem.paragraphs.take(2).forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                CinnabarSeal(text = poem.sealText, size = 18.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${poem.dynastyAndAuthor}  《${poem.title}》",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                )
            }
        }
    }
}

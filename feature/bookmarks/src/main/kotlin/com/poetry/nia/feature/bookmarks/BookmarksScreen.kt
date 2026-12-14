package com.poetry.nia.feature.bookmarks

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poetry.nia.core.designsystem.component.CinnabarSeal
import com.poetry.nia.core.designsystem.component.XuanPaperBackground
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.ui.PoemListCard

@Composable
fun BookmarksRoute(
    onPoemClick: (Long) -> Unit,
    onExploreClick: () -> Unit,
    viewModel: BookmarksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookmarksScreen(
        uiState = uiState,
        onPoemClick = onPoemClick,
        onExploreClick = onExploreClick,
        onSelectDynasty = viewModel::selectDynasty,
        onRemoveBookmark = viewModel::removeBookmark,
    )
}

@Composable
fun BookmarksScreen(
    uiState: BookmarksUiState,
    onPoemClick: (Long) -> Unit,
    onExploreClick: () -> Unit,
    onSelectDynasty: (String) -> Unit,
    onRemoveBookmark: (Long) -> Unit,
) {
    val colors = LocalPoetryColors.current

    XuanPaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CinnabarSeal(text = "藏", size = 26.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "我的收藏",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary,
                        )
                        Text(
                            text = "共珍藏 ${uiState.allBookmarks.size} 首诗词",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                        )
                    }
                }
            }

            if (uiState.availableDynasties.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    items(uiState.availableDynasties) { dynasty ->
                        val selected = uiState.selectedDynasty == dynasty
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDynasty(dynasty) },
                            label = { Text("${dynasty}代") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.surface.copy(alpha = 0.85f),
                                labelColor = colors.inkSecondary,
                                selectedContainerColor = colors.accent,
                                selectedLabelColor = Color.White,
                            ),
                            border = BorderStroke(0.6.dp, if (selected) colors.accent else colors.divider),
                        )
                    }
                }
            }

            if (!uiState.isLoading && uiState.allBookmarks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp),
                    ) {
                        CinnabarSeal(text = "雅", size = 44.dp, outlined = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "书匣尚空，静待墨香",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "在首页或搜索中点击书签图标，即可珍藏喜爱的诗词",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        OutlinedButton(
                            onClick = onExploreClick,
                            border = BorderStroke(1.dp, colors.accent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accent),
                        ) {
                            Text("去首页赏诗")
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.filteredBookmarks, key = { it.id }) { poem ->
                        PoemListCard(
                            poem = poem,
                            isBookmarked = true,
                            onClick = { onPoemClick(poem.id) },
                            onToggleBookmark = { onRemoveBookmark(poem.id) },
                        )
                    }
                }
            }
        }
    }
}

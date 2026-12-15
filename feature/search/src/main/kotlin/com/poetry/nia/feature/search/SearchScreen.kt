package com.poetry.nia.feature.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poetry.nia.core.designsystem.component.XuanPaperBackground
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.core.ui.PoemListCard

private val DYNASTY_FILTERS = listOf("唐", "宋", "明", "清", "元", "魏晋南北朝", "汉", "五代", "辽金", "隋", "先秦")
private val CATEGORY_FILTERS = listOf("诗", "词", "曲", "诗经", "楚辞")
private val HOT_POETS = listOf("李白", "杜甫", "苏轼", "辛弃疾", "李清照", "陆游", "王安石", "杨慎", "唐寅", "陶渊明", "纳兰性德", "龚自珍")
private val HOT_THEMES = listOf("明月", "春风", "江南", "相思", "长安", "梅花", "秋水", "山水")

@Composable
fun SearchRoute(
    onPoemClick: (Long) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSubmitQuery = viewModel::submitQuery,
        onSelectDynasty = viewModel::selectDynasty,
        onSelectCategory = viewModel::selectCategory,
        onRemoveRecent = viewModel::removeRecentSearch,
        onClearRecent = viewModel::clearRecentSearches,
        onPoemClick = onPoemClick,
        onToggleBookmark = viewModel::toggleBookmark,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onSelectDynasty: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onPoemClick: (Long) -> Unit,
    onToggleBookmark: (Long) -> Unit,
) {
    val colors = LocalPoetryColors.current

    XuanPaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // Search input field
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = "搜诗名、诗人、诗句（如：明月、李白、水调歌头）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = colors.accent,
                    )
                },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "清除",
                                tint = colors.inkSecondary,
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitQuery(uiState.query) }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface.copy(alpha = 0.9f),
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                    cursorColor = colors.accent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )

            // Dynasty & category filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DYNASTY_FILTERS) { dynasty ->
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
                items(CATEGORY_FILTERS) { cat ->
                    val selected = uiState.selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.surface.copy(alpha = 0.85f),
                            labelColor = colors.inkSecondary,
                            selectedContainerColor = colors.accentContainer,
                            selectedLabelColor = colors.accent,
                        ),
                        border = BorderStroke(0.6.dp, if (selected) colors.accent else colors.divider),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!uiState.hasActiveFilter) {
                // Discovery view: Recent searches + Hot Poets + Hot Imagery
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (uiState.recentSearches.isNotEmpty()) {
                        item(key = "recent") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("搜索历史", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                                    IconButton(onClick = onClearRecent, modifier = Modifier.size(28.dp)) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "清空历史",
                                            tint = colors.inkSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    uiState.recentSearches.forEach { term ->
                                        SearchSuggestionTag(
                                            text = term,
                                            onClick = { onSubmitQuery(term) },
                                            onRemove = { onRemoveRecent(term) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "hot_poets") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("名家诗人", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                HOT_POETS.forEach { poet ->
                                    SearchSuggestionTag(
                                        text = poet,
                                        onClick = { onSubmitQuery(poet) },
                                    )
                                }
                            }
                        }
                    }

                    item(key = "hot_themes") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("经典意象", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                HOT_THEMES.forEach { theme ->
                                    SearchSuggestionTag(
                                        text = theme,
                                        onClick = { onSubmitQuery(theme) },
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (uiState.isSearching) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.accent)
                }
            } else if (uiState.results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("未寻得相关诗词", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("不妨换个词牌、诗人或诗句试试", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "count") {
                        Text(
                            text = "寻得 ${uiState.results.size} 首诗词",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary,
                        )
                    }
                    items(uiState.results, key = { it.poem.id }) { item ->
                        PoemListCard(
                            poem = item.poem,
                            isBookmarked = item.isBookmarked,
                            onClick = {
                                if (uiState.query.isNotBlank()) onSubmitQuery(uiState.query)
                                onPoemClick(item.poem.id)
                            },
                            onToggleBookmark = { onToggleBookmark(item.poem.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestionTag(
    text: String,
    onClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
) {
    val colors = LocalPoetryColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surface.copy(alpha = 0.9f),
        border = BorderStroke(0.6.dp, colors.divider),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
            if (onRemove != null) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "删除",
                    tint = colors.inkSecondary,
                    modifier = Modifier
                        .size(14.dp)
                        .clickable(onClick = onRemove),
                )
            }
        }
    }
}

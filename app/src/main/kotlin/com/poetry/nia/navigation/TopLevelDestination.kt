package com.poetry.nia.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.poetry.nia.feature.bookmarks.BOOKMARKS_ROUTE
import com.poetry.nia.feature.home.HOME_ROUTE
import com.poetry.nia.feature.search.SEARCH_ROUTE

/**
 * The 3 top-level destinations following the Now in Android navigation pattern:
 * 首页 (Home), 搜索 (Search), 收藏 (Bookmarks).
 */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(
        route = HOME_ROUTE,
        label = "首页",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    SEARCH(
        route = SEARCH_ROUTE,
        label = "搜索",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
    ),
    BOOKMARKS(
        route = BOOKMARKS_ROUTE,
        label = "收藏",
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
    ),
}

package com.poetry.nia.feature.bookmarks

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable

const val BOOKMARKS_ROUTE = "bookmarks"

fun NavController.navigateToBookmarks(navOptions: NavOptions? = null) {
    navigate(BOOKMARKS_ROUTE, navOptions)
}

fun NavGraphBuilder.bookmarksScreen(
    onPoemClick: (Long) -> Unit,
    onExploreClick: () -> Unit,
) {
    composable(route = BOOKMARKS_ROUTE) {
        BookmarksRoute(
            onPoemClick = onPoemClick,
            onExploreClick = onExploreClick,
        )
    }
}

package com.poetry.nia.feature.search

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable

const val SEARCH_ROUTE = "search"

fun NavController.navigateToSearch(navOptions: NavOptions? = null) {
    navigate(SEARCH_ROUTE, navOptions)
}

fun NavGraphBuilder.searchScreen(
    onPoemClick: (Long) -> Unit,
) {
    composable(route = SEARCH_ROUTE) {
        SearchRoute(onPoemClick = onPoemClick)
    }
}

package com.poetry.nia.feature.home

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable

const val HOME_ROUTE = "home"

fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    navigate(HOME_ROUTE, navOptions)
}

fun NavGraphBuilder.homeScreen(
    onPoemClick: (Long) -> Unit,
) {
    composable(route = HOME_ROUTE) {
        HomeRoute(onPoemClick = onPoemClick)
    }
}

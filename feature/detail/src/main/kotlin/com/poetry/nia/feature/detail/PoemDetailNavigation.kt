package com.poetry.nia.feature.detail

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

internal const val POEM_ID_ARG = "poemId"
private const val DETAIL_ROUTE_BASE = "poem_detail"
const val DETAIL_ROUTE = "$DETAIL_ROUTE_BASE/{$POEM_ID_ARG}"

fun NavController.navigateToPoemDetail(poemId: Long) {
    navigate("$DETAIL_ROUTE_BASE/$poemId")
}

fun NavGraphBuilder.poemDetailScreen(
    onBackClick: () -> Unit,
) {
    composable(
        route = DETAIL_ROUTE,
        arguments = listOf(
            navArgument(POEM_ID_ARG) { type = NavType.LongType },
        ),
    ) {
        PoemDetailRoute(onBackClick = onBackClick)
    }
}

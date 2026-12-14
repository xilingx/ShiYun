package com.poetry.nia.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.poetry.nia.core.designsystem.component.PoetryNavigationBar
import com.poetry.nia.core.designsystem.component.PoetryNavigationBarItem
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors
import com.poetry.nia.feature.bookmarks.bookmarksScreen
import com.poetry.nia.feature.bookmarks.navigateToBookmarks
import com.poetry.nia.feature.detail.navigateToPoemDetail
import com.poetry.nia.feature.detail.poemDetailScreen
import com.poetry.nia.feature.home.HOME_ROUTE
import com.poetry.nia.feature.home.homeScreen
import com.poetry.nia.feature.home.navigateToHome
import com.poetry.nia.feature.search.navigateToSearch
import com.poetry.nia.feature.search.searchScreen
import com.poetry.nia.navigation.TopLevelDestination

@Composable
fun PoetryApp(
    navController: NavHostController = rememberNavController(),
) {
    val colors = LocalPoetryColors.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val topLevelRoutes = TopLevelDestination.entries.map { it.route }.toSet()
    val showBottomBar = currentDestination?.route in topLevelRoutes

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                PoetryNavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route
                        } == true
                        PoetryNavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(navController, destination) },
                            icon = {
                                Icon(
                                    imageVector = destination.unselectedIcon,
                                    contentDescription = destination.label,
                                )
                            },
                            selectedIcon = {
                                Icon(
                                    imageVector = destination.selectedIcon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = HOME_ROUTE,
            ) {
                homeScreen(
                    onPoemClick = { poemId -> navController.navigateToPoemDetail(poemId) },
                )
                searchScreen(
                    onPoemClick = { poemId -> navController.navigateToPoemDetail(poemId) },
                )
                bookmarksScreen(
                    onPoemClick = { poemId -> navController.navigateToPoemDetail(poemId) },
                    onExploreClick = { navigateToTopLevel(navController, TopLevelDestination.HOME) },
                )
                poemDetailScreen(
                    onBackClick = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun navigateToTopLevel(
    navController: NavHostController,
    destination: TopLevelDestination,
) {
    val options = navOptions {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
    when (destination) {
        TopLevelDestination.HOME -> navController.navigateToHome(options)
        TopLevelDestination.SEARCH -> navController.navigateToSearch(options)
        TopLevelDestination.BOOKMARKS -> navController.navigateToBookmarks(options)
    }
}

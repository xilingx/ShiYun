package com.poetry.nia.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.poetry.nia.core.designsystem.theme.LocalPoetryColors

@Composable
fun PoetryNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = LocalPoetryColors.current
    Column(modifier = modifier) {
        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
        NavigationBar(
            containerColor = colors.surface.copy(alpha = 0.96f),
            contentColor = colors.inkPrimary,
            tonalElevation = 0.dp,
            content = content,
        )
    }
}

@Composable
fun RowScope.PoetryNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    selectedIcon: @Composable () -> Unit = icon,
    label: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPoetryColors.current
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = if (selected) selectedIcon else icon,
        modifier = modifier,
        label = label,
        alwaysShowLabel = true,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = colors.accent,
            unselectedIconColor = colors.inkSecondary,
            selectedTextColor = colors.accent,
            unselectedTextColor = colors.inkSecondary,
            indicatorColor = colors.accentContainer.copy(alpha = 0.7f),
        ),
    )
}

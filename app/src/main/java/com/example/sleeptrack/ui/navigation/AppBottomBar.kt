package com.example.sleeptrack.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.sleeptrack.ui.theme.MimpyTheme

@Composable
fun AppBottomBar(
    currentDestination: NavDestination?,
    onNavigateToRoute: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MimpyTheme.colors.surface,
        contentColor = MimpyTheme.colors.textPrimary
    ) {
        Screen.bottomBarScreens.forEach { screen ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigateToRoute(screen) },
                icon = {
                    screen.icon?.let { iconVector ->
                        Icon(
                            imageVector = iconVector,
                            contentDescription = screen.title
                        )
                    }
                },
                label = {
                    screen.title?.let { titleText ->
                        Text(
                            text = titleText,
                            style = MimpyTheme.typography.labelMedium
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MimpyTheme.colors.primary,
                    selectedTextColor = MimpyTheme.colors.primary,
                    indicatorColor = MimpyTheme.colors.primaryContainer,
                    unselectedIconColor = MimpyTheme.colors.textSecondary,
                    unselectedTextColor = MimpyTheme.colors.textSecondary
                )
            )
        }
    }
}

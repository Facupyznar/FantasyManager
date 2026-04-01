package com.example.fantasy.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.fantasy.R
import com.example.fantasy.ui.screens.Screens
import com.example.fantasy.ui.theme.FantasyTheme


private data class BottomNavItem(
    val screen: Screens,
    val icon: ImageVector,
    val labelRes: Int
)

private val bottomNavItems = listOf(
    BottomNavItem(Screens.Field, Icons.Default.Home, R.string.bottom_nav_field),
    BottomNavItem(Screens.Results, Icons.Default.Star, R.string.bottom_nav_results),
    BottomNavItem(Screens.Profile, Icons.Default.Person, R.string.bottom_nav_profile)
)

@Composable
private fun MyBottomBarContent(
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
    onNavigate: (route: String) -> Unit
) {
    NavigationBar(modifier = modifier) {
        bottomNavItems.forEach { item ->
            val label = stringResource(item.labelRes)
            NavigationBarItem(
                selected = currentDestination?.route == item.screen.route,
                onClick = { onNavigate(item.screen.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = label
                    )
                },
                label = { Text(text = label) }
            )
        }
    }
}

@Composable
fun MyBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    MyBottomBarContent(
        currentDestination = navBackStackEntry?.destination,
        onNavigate = { route ->
            navController.navigate(route) {

                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }

                launchSingleTop = true
                restoreState = true
            }
        }
    )
}

@Composable
private fun MyBottomBarPreviewWrapper(
    selectedScreen: Screens,
    modifier: Modifier = Modifier
) {
    MyBottomBarContent(
        currentDestination = NavDestination("preview").apply {
            route = selectedScreen.route
        },
        modifier = modifier,
        onNavigate = {}
    )
}

@Preview(showBackground = true, name = "BottomBar – Field selected")
@Composable
private fun PreviewBottomBarField() {
    FantasyTheme(dynamicColor = false) {
        MyBottomBarPreviewWrapper(selectedScreen = Screens.Field)
    }
}

@Preview(showBackground = true, name = "BottomBar – Results selected")
@Composable
private fun PreviewBottomBarResults() {
    FantasyTheme(dynamicColor = false) {
        MyBottomBarPreviewWrapper(selectedScreen = Screens.Results)
    }
}

@Preview(showBackground = true, name = "BottomBar – Profile selected")
@Composable
private fun PreviewBottomBarProfile() {
    FantasyTheme(dynamicColor = false) {
        MyBottomBarPreviewWrapper(selectedScreen = Screens.Profile)
    }
}

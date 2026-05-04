package com.example.fantasy.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fantasy.R
import com.example.fantasy.ui.screens.MyTeamRoute
import com.example.fantasy.ui.screens.ProfileRoute
import com.example.fantasy.ui.screens.ResultsRoute
import com.example.fantasy.ui.theme.AppThemeMode
import com.example.fantasy.ui.theme.FantasyThemeExtras

private enum class MainDestination(
    val route: String,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    MyTeam("my_team", R.string.bottom_nav_my_team, Icons.Default.SportsSoccer),
    Results("results", R.string.bottom_nav_results, Icons.Default.Star),
    Profile("profile", R.string.bottom_nav_profile, Icons.Default.Person)
}

@Composable
fun MainScreen(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val uiColors = FantasyThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(24.dp)),
                containerColor = uiColors.card,
                contentColor = uiColors.accent
            ) {
                MainDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = stringResource(destination.labelRes)
                            )
                        },
                        label = { Text(text = stringResource(destination.labelRes)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colorScheme.onPrimary,
                            selectedTextColor = uiColors.accent,
                            indicatorColor = uiColors.accent,
                            unselectedIconColor = colorScheme.onSurface.copy(alpha = 0.7f),
                            unselectedTextColor = colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainDestination.MyTeam.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainDestination.MyTeam.route) {
                MyTeamRoute()
            }
            composable(MainDestination.Results.route) {
                ResultsRoute()
            }
            composable(MainDestination.Profile.route) {
                ProfileRoute(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
            }
        }
    }
}

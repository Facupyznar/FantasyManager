package com.example.fantasy.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fantasy.ui.screens.MyTeamRoute
import com.example.fantasy.ui.screens.ProfileRoute
import com.example.fantasy.ui.screens.ResultsRoute
import com.example.fantasy.ui.screens.Screens
import com.example.fantasy.ui.theme.AppThemeMode

@Composable
fun AppNavigation(
    navController: NavHostController,
    themeMode: AppThemeMode = AppThemeMode.Dark,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screens.Field.route,
        modifier = modifier
    ) {
        composable(route = Screens.Field.route) {
            MyTeamRoute()
        }
        composable(route = Screens.Results.route) {
            ResultsRoute()
        }
        composable(route = Screens.Profile.route) {
            ProfileRoute(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange
            )
        }
    }
}

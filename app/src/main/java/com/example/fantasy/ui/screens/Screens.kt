package com.example.fantasy.ui.screens

sealed class Screens(val route: String) {
    data object Field : Screens("field")
    data object Results : Screens("results")
    data object Profile : Screens("profile")
}

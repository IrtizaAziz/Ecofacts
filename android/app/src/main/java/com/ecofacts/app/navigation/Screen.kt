package com.ecofacts.app.navigation

/**
 * Sealed class representing the screens in the app.
 * Each object represents a distinct route.
 * @author Irtiza Aziz
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Login : Screen("login_screen")
    object Home : Screen("home_screen")
    object Profile : Screen("profile_screen")
    object Scan : Screen("scan_screen")
}

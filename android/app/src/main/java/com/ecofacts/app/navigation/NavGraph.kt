package com.ecofacts.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ecofacts.app.ui.screens.HomeScreen
import com.ecofacts.app.ui.screens.LoginScreen
import com.ecofacts.app.ui.screens.ProfileScreen
import com.ecofacts.app.ui.screens.ScanScreen
import com.ecofacts.app.ui.screens.SplashScreen

/**
 * The main Navigation Graph for the application.
 * Defines the destinations and interactions between screens.
 * @author Irtiza Aziz
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: com.ecofacts.app.agents.OrchestratorAgent
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController, viewModel = viewModel)
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(navController = navController, viewModel = viewModel)
        }
        composable(route = Screen.Scan.route) {
            ScanScreen(navController = navController, viewModel = viewModel)
        }
    }
}

package com.ecofacts.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.ecofacts.app.navigation.NavGraph
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.isSystemInDarkTheme
import com.ecofacts.app.ui.theme.EcoTheme
import com.ecofacts.app.ui.theme.LocalThemeController
import com.ecofacts.app.ui.theme.ThemeController
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity hosting the Jetpack Compose content.
 * @author Irtiza Aziz
 */
// main entry point for the app
// TODO: maybe add splash animation here later if we have time

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // val testVar = "test123"
        // Log.d("MainActivity", testVar)
        
        Log.d("APP_START", "app is starting up")
        
        setContent {
            // getting the viewmodel here for theme and user stuff
            // took me like 2 hours to figure out hiltViewModel lol
            val vm: com.ecofacts.app.agents.OrchestratorAgent = androidx.hilt.navigation.compose.hiltViewModel()
            val darkMode by vm.isDarkMode.collectAsState()
            
            // check streak when app opens
            androidx.compose.runtime.LaunchedEffect(Unit) {
                vm.checkDailyStreak()
                // println("streak checked")
            }
            
            // TODO: add onboarding screen for first time users
            
            EcoTheme(darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val nav = rememberNavController()
                    NavGraph(navController = nav, viewModel = vm)
                }
            }
        }
    }
}

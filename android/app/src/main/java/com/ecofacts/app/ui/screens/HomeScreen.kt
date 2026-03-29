package com.ecofacts.app.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ecofacts.app.agents.AgentResult
import com.ecofacts.app.agents.OrchestratorAgent
import com.ecofacts.app.ui.components.BottomNavBar
import com.ecofacts.app.ui.components.DailyFactCard
import com.ecofacts.app.ui.components.HomeTopBar
import com.ecofacts.app.ui.components.MenuDrawer
import com.ecofacts.app.ui.components.MistakeGallery

/**
 * Main Home screen displaying daily facts and mistakes.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */

// main home screen
// shows daily fact, mistakes gallery, quiz button

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: OrchestratorAgent = hiltViewModel()
) {
    // collect all the states we need
    val user by viewModel.userState.collectAsState()
    val factResult by viewModel.dailyFact.collectAsState()
    val mistakesRes by viewModel.mistakes.collectAsState()
    val quizAvail by viewModel.isQuizAvailable.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    
    // println("home screen loaded")

    var drawerOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                HomeTopBar(
                    level = user?.level ?: 1,
                    xp = user?.xp ?: 450,
                    maxXp = 1000,
                    streak = user?.streak ?: 23,
                    onMenuClick = { drawerOpen = true }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // daily fact section
                val fact = factResult
                val factTxt = if (fact is AgentResult.Success) {
                    fact.data.fact
                } else {
                    "Did you know that recycling just one aluminum can saves enough energy to power a TV for 3 hours?"
                }
                val impactTxt = if (fact is AgentResult.Success) {
                    fact.data.impact
                } else {
                    "High impact! Aluminum recycling saves 95% energy compared to producing from raw materials."
                }

                DailyFactCard(
                    fact = factTxt,
                    impact = impactTxt,
                    isQuizAvailable = quizAvail,
                    onQuizClick = {
                        Log.d("HOME", "quiz button clicked")
                        viewModel.startQuiz()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // fallback mistakes if AI fails
                val fallbackMistakes = listOf(
                    com.ecofacts.app.data.model.RecyclingMistake(
                        icon = "🍕", 
                        title = "Greasy Pizza Boxes", 
                        description = "Grease contaminates paper recycling. Compost greasy parts instead!", 
                        severity = "High", 
                        level = 1
                    ),
                    com.ecofacts.app.data.model.RecyclingMistake(
                        icon = "☕", 
                        title = "Coffee Cups", 
                        description = "Most paper cups have plastic linings. Use a reusable cup or trash it.", 
                        severity = "Medium", 
                        level = 2
                    ),
                    com.ecofacts.app.data.model.RecyclingMistake(
                        icon = "🛍️", 
                        title = "Plastic Bags", 
                        description = "They jam sorting machines. Return them to grocery store drop-off points.", 
                        severity = "High", 
                        level = 3
                    )
                )

                val mistakes = if (mistakesRes is AgentResult.Success) {
                    (mistakesRes as AgentResult.Success).data
                } else {
                    fallbackMistakes
                }

                Spacer(modifier = Modifier.height(32.dp))

                MistakeGallery(mistakes = mistakes)

                Spacer(modifier = Modifier.height(120.dp)) // space for bottom bar
            }
        }
        
        // bottom nav bar
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            BottomNavBar(
                currentRoute = "home",
                onNavigate = { id -> 
                    if (id == "profile") navController.navigate(com.ecofacts.app.navigation.Screen.Profile.route)
                },
                onScanClick = {
                    navController.navigate(com.ecofacts.app.navigation.Screen.Scan.route)
                }
            )
        }
        
        // quiz popup
        if (quizState !is com.ecofacts.app.data.model.QuizState.Idle) {
            com.ecofacts.app.ui.components.QuizDialog(
                state = quizState,
                onOptionSelected = { idx -> viewModel.submitQuizAnswer(idx) },
                onDismiss = { viewModel.resetQuizState() }
            )
        }
        
        // side menu
        val darkMode by viewModel.isDarkMode.collectAsState()
        
        // TODO: add settings screen
        // TODO: add achievements section
        
        com.ecofacts.app.ui.components.MenuDrawer(
            isOpen = drawerOpen,
            onClose = { drawerOpen = false },
            isDarkMode = darkMode,
            onToggleTheme = { viewModel.toggleTheme() },
            onScanClick = {
                drawerOpen = false
                navController.navigate(com.ecofacts.app.navigation.Screen.Scan.route)
            },
            onLogout = {
                drawerOpen = false
                viewModel.logout()
                navController.navigate(com.ecofacts.app.navigation.Screen.Login.route) {
                    popUpTo(0)
                }
            }
        )
    }
}

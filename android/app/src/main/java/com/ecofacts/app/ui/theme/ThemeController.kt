package com.ecofacts.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Controller for managing app theme state (Light/Dark mode).
 * @author Irtiza Aziz
 */
data class ThemeController(
    val isDarkMode: Boolean,
    val toggleTheme: () -> Unit
)

val LocalThemeController = staticCompositionLocalOf<ThemeController> {
    error("No ThemeController provided")
}

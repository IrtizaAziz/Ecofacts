package com.ecofacts.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * App color palette with Material 3 tokens.
 * @author Irtiza Aziz
 */

// New Advanced UI Palette
val BgLight = Color(0xFFF3F6FA)
val BgDark = Color(0xFF111827)

val AppPink = Color(0xFFF67683)
val EcoGreen = Color(0xFF10B981)
val AppBlue = Color(0xFF2979FF)
val TrickyGold = Color(0xFFFFD740)

// Additional Accent Colors
val FireOrange = Color(0xFFFF9800)
val AppBlueDark = Color(0xFF1E40AF)
val AppPurple = Color(0xFF7C3AED)
val TrickyNavy = Color(0xFF1A237E)

// Legacy Colors
val LeafGreen = Color(0xFF34D399)
val White = Color(0xFFFFFFFF)
val Black = Color(0xFF000000)
val CardDark = Color(0xFF27272A)

// Text Colors
val TextPrimaryLight = Color(0xFF1F2937)
val TextSecondaryLight = Color(0xFF6B7280)
val TextPrimaryDark = Color(0xFFF9FAFB)
val TextSecondaryDark = Color(0xFF9CA3AF)

// Gradient Brushes
val FactCardGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFF9A8D4),
        Color(0xFFD8B4FE),
        Color(0xFF818CF8)
    )
)

val MistakeCard1Gradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF2563EB),
        Color(0xFF1E40AF)
    )
)

val MistakeCard2Gradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF7C3AED),
        Color(0xFF6D28D9)
    )
)

val ScanButtonGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF22D3EE), // Cyan
        Color(0xFF3B82F6)  // Blue
    )
)

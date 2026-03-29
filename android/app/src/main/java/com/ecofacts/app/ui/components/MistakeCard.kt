package com.ecofacts.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ecofacts.app.data.model.RecyclingMistake

/**
 * Animated mistake card with glassmorphism reveal effect.
 * @author Irtiza Aziz
 */
@Composable
fun MistakeCard(
    mistake: RecyclingMistake,
    displayIndex: Int,
    gradientColors: List<Color>,
    isActive: Boolean,
    isRevealed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxHeight()
            .width(280.dp) // Fixed width for consistent stacking
            .clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 12.dp else 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
        ) {
            // Decorative Shine
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.2f), Color.Transparent),
                            center = Offset(100f, 100f),
                            radius = 400f
                        )
                    )
            )

            // Content Column
            Column(
                modifier = Modifier.padding(24.dp).fillMaxSize()
            ) {
                // Badge Pille
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PriorityHigh, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                    text = "Tips",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Title (Moves up slightly when revealed)
                val titleOffset by animateDpAsState(if (isRevealed) (-10).dp else 0.dp)
                Text(
                    text = mistake.title,
                    style = MaterialTheme.typography.headlineMedium, // ~28sp
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.offset(y = titleOffset)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Action Hint (Fade out when revealed)
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isRevealed,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = if (isActive) "Tap to reveal truth" else "Tap to view card",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Reveal Overlay (Bottom Sheet inside Card)
            androidx.compose.animation.AnimatedVisibility(
                visible = isRevealed,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.60f) // Takes bottom 60%
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(Color.Black.copy(alpha = 0.3f)) // Glassmorphism dark
                        .border(
                             BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), 
                             RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lightbulb, null, tint = Color(0xFFFFD740), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "CORRECTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = mistake.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.95f),
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

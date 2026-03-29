package com.ecofacts.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ecofacts.app.data.model.RecyclingMistake

/**
 * 3D card stack gallery for recycling mistakes.
 * @author Irtiza Aziz
 */
@Composable
fun MistakeGallery(
    mistakes: List<RecyclingMistake>,
    modifier: Modifier = Modifier
) {
    if (mistakes.isEmpty()) return

    var activeIndex by remember { mutableIntStateOf(0) }
    var isRevealed by remember { mutableStateOf(false) }

    // Gradients
    val blueGrad = listOf(Color(0xFF2563EB), Color(0xFF1E40AF))
    val purpleGrad = listOf(Color(0xFF7C3AED), Color(0xFF6D28D9))
    val tealGrad = listOf(Color(0xFF14B8A6), Color(0xFF0F766E))
    val gradients = listOf(blueGrad, purpleGrad, tealGrad)

    Column(modifier = modifier) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text("Mistake Gallery", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Tap side cards to switch", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = CircleShape
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tips", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3D Card Stack
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp), // Tall enough for cards
            contentAlignment = Alignment.Center
        ) {
            val count = mistakes.size
            val density = LocalDensity.current.density
            
            // Render logic: We iterate all, but only visual logic applies to Prev, Active, Next
            
            mistakes.forEachIndexed { index, mistake ->
                // Calculate Relative Position
                // Logic to handle circular wrapping for Next/Prev
                val isNext = index == (activeIndex + 1) % count
                val isPrev = index == (activeIndex - 1 + count) % count
                val isActive = index == activeIndex

                // Animation Target Values
                val targetScale = if (isActive) 1f else 0.85f
                val targetRotation = if (isActive) 0f else if (isNext) 6f else -6f
                val targetTranslateX = if (isActive) 0f else if (isNext) 60f else -60f // Offset in DP
                val targetTranslateY = if (isActive) 0f else 20f
                val zIndex = if (isActive) 10f else 1f

                // Animate Properties
                val scale by animateFloatAsState(targetScale, animationSpec = tween(500))
                val rotation by animateFloatAsState(targetRotation, animationSpec = tween(500))
                val tx by animateFloatAsState(targetTranslateX, animationSpec = tween(500))
                val ty by animateFloatAsState(targetTranslateY, animationSpec = tween(500))
                val alpha by animateFloatAsState(if (isActive || isNext || isPrev) 1f else 0f)

                if (alpha > 0f) {
                    MistakeCard(
                        mistake = mistake,
                        displayIndex = index + 1,
                        gradientColors = gradients[index % gradients.size],
                        isActive = isActive,
                        isRevealed = (isActive && isRevealed),
                        onClick = {
                            when {
                                isActive -> isRevealed = !isRevealed
                                else -> {
                                    activeIndex = index
                                    isRevealed = false
                                }
                            }
                        },
                        modifier = Modifier
                            .zIndex(zIndex)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                rotationZ = rotation
                                translationX = tx * density // Convert DP to Px manually
                                translationY = ty * density
                                this.alpha = alpha
                                cameraDistance = 12f * density // Adds 3D perspective depth
                            }
                    )
                }
            }
        }
    }
}

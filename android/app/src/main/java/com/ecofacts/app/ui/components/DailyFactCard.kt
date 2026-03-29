package com.ecofacts.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ecofacts.app.ui.theme.FactCardGradient

/**
 * Daily fact card with gradient background and quiz button.
 * @author Irtiza Aziz
 */
@Composable
fun DailyFactCard(
    fact: String,
    impact: String,
    isQuizAvailable: Boolean = true,
    onQuizClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp) // Reduced outer padding (was 16.dp)
    ) {
        // Layer 1: Decorative Rotated Background
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = 3f }
                .background(
                    brush = FactCardGradient,
                    shape = RoundedCornerShape(20.dp) // Reduced corner radius
                )
                .alpha(0.6f)
        )

        // Layer 2: Main Glassmorphic Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)) // Reduced corner radius
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                .padding(12.dp) // Reduced inner padding (was 16.dp)
        ) {
            // Badge
            LabelBadge(
                text = "DAILY FACT",
                icon = Icons.Rounded.Eco,
                color = Color(0xFF10B981)
            )

            Spacer(modifier = Modifier.height(8.dp)) // Reduced spacing

            // Fact Text
            Text(
                text = "\"$fact\"",
                style = MaterialTheme.typography.titleMedium, // Smaller font (was titleLarge)
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp, // Reduced line height
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp)) // Reduced spacing

            // Impact Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEFF6FF))
                    .padding(8.dp), // Reduced padding
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.size(18.dp) // Slightly smaller
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "REAL WORLD IMPACT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF60A5FA),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    Text(
                        text = impact,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1E40AF),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp // Explicit small size
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp)) // Reduced spacing

            // Quiz Button (Compact)
            Button(
                onClick = onQuizClick,
                modifier = Modifier
                    .align(Alignment.End)
                    .height(32.dp), // Reduced height (was 36.dp)
                enabled = isQuizAvailable,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isQuizAvailable) Color(0xFF111827) else Color(0xFF9CA3AF),
                    disabledContainerColor = Color(0xFF9CA3AF)
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isQuizAvailable) "Test Knowledge" else "Played Today",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun LabelBadge(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 4.dp), // Thinner badge
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp) // Bigger icon (Requested: relatively bigger)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            fontSize = 10.sp
        )
    }
}

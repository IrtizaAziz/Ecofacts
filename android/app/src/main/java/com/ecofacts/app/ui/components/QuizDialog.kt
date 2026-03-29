package com.ecofacts.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ecofacts.app.data.model.QuizQuestion
import com.ecofacts.app.data.model.QuizState

/**
 * Quiz dialog with animated options and result display.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */

enum class OptionState {
    IDLE, SELECTED, CORRECT, INCORRECT
}

@Composable
fun QuizDialog(
    state: QuizState,
    onOptionSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    // Only show if active or completed
    if (state is QuizState.Idle) return

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(24.dp)
        ) {
            if (state is QuizState.Loading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(32.dp)
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Consulting the Oracle...", color = Color.Gray)
                }
            }

            // Error State
            (state as? QuizState.Error)?.let { error ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Oops!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error.message,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Close")
                    }
                }
            }
            
            // Content State
            (state as? QuizState.Active)?.let { active ->
                QuizContent(
                    question = active.question,
                    selectedOption = null,
                    isCompleted = false,
                    onSelect = onOptionSelected
                )
            }
            
            (state as? QuizState.Completed)?.let { completed ->
                QuizContent(
                    question = completed.question, // Ensure Completed state holds ref to question
                    selectedOption = completed.selectedOptionIndex,
                    isCompleted = true,
                    isSuccess = completed.success,
                    onSelect = {} // Disable clicks
                )
                
                // Floating Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 12.dp, y = (-12).dp)
                        .rotate(12f)
                        .background(Color(0xFFFFD740), CircleShape) // Gold
                        .border(2.dp, Color.White, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = Color(0xFF78350F), modifier = Modifier.size(16.dp))
                        Text(if(completed.success) "+500" else "+0", color = Color(0xFF78350F), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizContent(
    question: QuizQuestion,
    selectedOption: Int?,
    isCompleted: Boolean,
    isSuccess: Boolean = false,
    onSelect: (Int) -> Unit
) {
    Column {
        // Icon & Title
        Box(
            modifier = Modifier.align(Alignment.CenterHorizontally).size(72.dp).background(Color(0xFFEFF6FF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Quiz, null, tint = Color(0xFF2563EB), modifier = Modifier.size(36.dp))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "Daily Challenge",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        
        Divider(modifier = Modifier.padding(vertical = 16.dp).alpha(0.1f))
        
        Text(
            question.question,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Options
        question.options.forEachIndexed { index, optionText ->
            // Determine Visual State
            val state = if (!isCompleted) {
                 OptionState.IDLE
            } else {
                if (index == question.correctAnswerIndex) OptionState.CORRECT
                else if (index == selectedOption) OptionState.INCORRECT
                else OptionState.IDLE
            }

            QuizOptionButton(
                text = optionText,
                optionLabel = ('A' + index).toString(),
                state = state,
                onClick = { onSelect(index) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Explanation Footer
        AnimatedVisibility(visible = isCompleted) {
            val isDark = androidx.compose.foundation.isSystemInDarkTheme()
            
            // Define colors based on theme and success state
            val backgroundColor = if (isDark) {
                Color(0xFF1F2937) // Dark gray for dark mode
            } else {
                if (isSuccess) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
            }
            
            val titleColor = if (isDark) {
                if (isSuccess) Color(0xFF34D399) else Color(0xFFF87171) // Lighter green/red for dark mode
            } else {
                if (isSuccess) Color(0xFF047857) else Color(0xFFB91C1C)
            }
            
            val bodyColor = if (isDark) Color.White.copy(alpha = 0.9f) else Color.Black.copy(alpha = 0.7f)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .background(
                         backgroundColor, 
                         RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isSuccess) "Correct!" else "Incorrect",
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = bodyColor
                )
            }
        }
    }
}

@Composable
fun QuizOptionButton(
    text: String,
    optionLabel: String, // "A" or "B"
    state: OptionState, // Enum: IDLE, SELECTED, CORRECT, INCORRECT
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        when (state) {
            OptionState.CORRECT -> Color(0xFF10B981) // Green
            OptionState.INCORRECT -> Color(0xFFEF4444) // Red
            OptionState.SELECTED -> Color(0xFF3B82F6) // Blue
            else -> Color.LightGray
        },
        label = "borderColor"
    )
    val bgColor by animateColorAsState(
        when (state) {
            OptionState.CORRECT -> Color(0xFFECFDF5)
            OptionState.INCORRECT -> Color(0xFFFEF2F2)
            OptionState.SELECTED -> Color(0xFFEFF6FF)
            else -> Color.Transparent
        },
        label = "bgColor"
    )

    val textColor = if (state == OptionState.IDLE) {
        MaterialTheme.colorScheme.onSurface
    } else {
        // When selected/correct/incorrect, background is light, so use dark text
        Color(0xFF1F2937) // Dark Gray
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(enabled = state == OptionState.IDLE) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circle Label (A/B)
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(optionLabel, color = Color.White, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )

        // Result Icon
        if (state == OptionState.CORRECT || state == OptionState.INCORRECT) {
            Icon(
                imageVector = if (state == OptionState.CORRECT) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                tint = borderColor
            )
        }
    }
}

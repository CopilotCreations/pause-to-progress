package com.echoesbetween.game.presentation.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.echoesbetween.game.presentation.ui.components.GameButton
import com.echoesbetween.game.presentation.ui.components.ScoreDisplay
import com.echoesbetween.game.presentation.ui.theme.Background
import com.echoesbetween.game.presentation.ui.theme.CorrectGreen

/**
 * Level complete screen with score and options.
 */
@Composable
fun LevelCompleteScreen(
    level: Int,
    levelScore: Int,
    totalScore: Int,
    attempts: Int,
    changeDescriptions: List<String>,
    reduceMotion: Boolean,
    onNextLevel: () -> Unit,
    onReturnToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Success icon
            Text(
                text = "🎉",
                style = MaterialTheme.typography.displayLarge
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Level $level Complete!",
                style = MaterialTheme.typography.headlineLarge,
                color = CorrectGreen,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Score display
            Row(
                horizontalArrangement = Arrangement.spacedBy(48.dp)
            ) {
                ScoreDisplay(
                    score = levelScore,
                    label = "Level Score",
                    reduceMotion = reduceMotion
                )
                
                ScoreDisplay(
                    score = totalScore,
                    label = "Total Score",
                    reduceMotion = reduceMotion
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Attempts: $attempts",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            
            if (changeDescriptions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Changes Found:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    changeDescriptions.forEach { description ->
                        Text(
                            text = "• $description",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Action buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GameButton(
                    text = "Next Level",
                    onClick = onNextLevel,
                    modifier = Modifier.fillMaxWidth(0.6f)
                )
                
                GameButton(
                    text = "Main Menu",
                    onClick = onReturnToMenu,
                    primary = false,
                    modifier = Modifier.fillMaxWidth(0.6f)
                )
            }
        }
    }
}

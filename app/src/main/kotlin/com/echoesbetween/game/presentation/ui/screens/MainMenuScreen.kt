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
import com.echoesbetween.game.presentation.ui.theme.Background

/**
 * Main menu screen.
 */
@Composable
fun MainMenuScreen(
    hasSavedGame: Boolean,
    onStartNewGame: () -> Unit,
    onContinueGame: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(32.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Title
            Text(
                text = "Echoes Between",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Description
            Text(
                text = "A mindful puzzle game where the world changes only when you look away.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            
            // Buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (hasSavedGame) {
                    GameButton(
                        text = "Continue",
                        onClick = onContinueGame,
                        modifier = Modifier.fillMaxWidth(0.6f)
                    )
                }
                
                GameButton(
                    text = if (hasSavedGame) "New Game" else "Start Game",
                    onClick = onStartNewGame,
                    primary = !hasSavedGame,
                    modifier = Modifier.fillMaxWidth(0.6f)
                )
                
                GameButton(
                    text = "Settings",
                    onClick = onSettings,
                    primary = false,
                    modifier = Modifier.fillMaxWidth(0.6f)
                )
                
                GameButton(
                    text = "About",
                    onClick = onAbout,
                    primary = false,
                    modifier = Modifier.fillMaxWidth(0.6f)
                )
            }
        }
        
        // Version info
        Text(
            text = "v1.0.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

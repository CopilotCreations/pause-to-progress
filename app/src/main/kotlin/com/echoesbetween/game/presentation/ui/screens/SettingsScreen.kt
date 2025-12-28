package com.echoesbetween.game.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.echoesbetween.game.domain.model.GameSettings
import com.echoesbetween.game.presentation.ui.components.GameButton
import com.echoesbetween.game.presentation.ui.theme.Background

/**
 * Settings screen for accessibility and game options.
 */
@Composable
fun SettingsScreen(
    settings: GameSettings,
    onReduceMotionChanged: (Boolean) -> Unit,
    onHapticFeedbackChanged: (Boolean) -> Unit,
    onSoundEnabledChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Accessibility section
            Text(
                text = "Accessibility",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            SettingsToggle(
                title = "Reduce Motion",
                description = "Minimize animations throughout the game",
                checked = settings.reduceMotion,
                onCheckedChange = onReduceMotionChanged
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            SettingsToggle(
                title = "Haptic Feedback",
                description = "Enable vibration for confirmations",
                checked = settings.hapticFeedback,
                onCheckedChange = onHapticFeedbackChanged
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Audio section
            Text(
                text = "Audio",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            SettingsToggle(
                title = "Sound Effects",
                description = "Enable ambient sounds",
                checked = settings.soundEnabled,
                onCheckedChange = onSoundEnabledChanged
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            GameButton(
                text = "Back",
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
        )
    }
}

/**
 * About screen with game information.
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "About",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Echoes Between Notifications",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "A mindful puzzle game that changes only when you look away. " +
                        "Background the app, then return to discover what shifted in the room.\n\n" +
                        "This game uses Android's lifecycle events to create a unique gameplay " +
                        "experience. No timers run while the app is foregrounded - changes only " +
                        "occur when you switch away from the app.\n\n" +
                        "Perfect for moments of pause in your busy day.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Version 1.0.0",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GameButton(
                    text = "Privacy Policy",
                    onClick = onPrivacyPolicy,
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
                
                GameButton(
                    text = "Back",
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

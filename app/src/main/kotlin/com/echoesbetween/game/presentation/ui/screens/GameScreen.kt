package com.echoesbetween.game.presentation.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.echoesbetween.game.domain.model.GamePhase
import com.echoesbetween.game.domain.model.RoomObject
import com.echoesbetween.game.domain.model.RoomType
import com.echoesbetween.game.presentation.ui.components.*
import com.echoesbetween.game.presentation.viewmodel.GameUiState

/**
 * Main game screen showing the room and objects.
 */
@Composable
fun GameScreen(
    uiState: GameUiState,
    reduceMotion: Boolean,
    onObjectTapped: (String) -> Unit,
    onRevealChanges: () -> Unit,
    onNextLevel: () -> Unit,
    onReturnToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = Color(uiState.roomType.backgroundColor)
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            GameHeader(
                level = uiState.currentLevel,
                score = uiState.totalScore,
                roomName = uiState.roomType.displayName,
                reduceMotion = reduceMotion
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Game phase indicator
            GamePhaseIndicator(
                gamePhase = uiState.gamePhase,
                attempts = uiState.attempts,
                reduceMotion = reduceMotion,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Room objects grid
            RoomObjectsGrid(
                objects = uiState.roomObjects,
                foundChanges = uiState.foundChanges,
                showChanges = uiState.showChanges,
                gamePhase = uiState.gamePhase,
                reduceMotion = reduceMotion,
                onObjectTapped = onObjectTapped,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Feedback indicator
            FeedbackIndicator(
                isCorrect = uiState.lastGuessCorrect,
                reduceMotion = reduceMotion,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Change descriptions (accessibility)
            if (uiState.showChanges && uiState.changeDescriptions.isNotEmpty()) {
                ChangeDescriptionsList(
                    descriptions = uiState.changeDescriptions,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Action buttons
            ActionButtons(
                gamePhase = uiState.gamePhase,
                onRevealChanges = onRevealChanges,
                onNextLevel = onNextLevel,
                onReturnToMenu = onReturnToMenu,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GameHeader(
    level: Int,
    score: Int,
    roomName: String,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                text = "Level $level",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = roomName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }
        
        ScoreDisplay(
            score = score,
            label = "Score",
            reduceMotion = reduceMotion
        )
    }
}

@Composable
private fun GamePhaseIndicator(
    gamePhase: GamePhase,
    attempts: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val (message, showPulse) = when (gamePhase) {
        GamePhase.INITIAL -> "Observe the room carefully..." to false
        GamePhase.WAITING_FOR_PAUSE -> "Background the app to reveal changes" to true
        GamePhase.PAUSED -> "Changes are happening..." to true
        GamePhase.RESUMED, GamePhase.GUESSING -> "What changed? Tap to guess (Attempts: $attempts)" to false
        GamePhase.LEVEL_COMPLETE -> "Level Complete!" to false
        GamePhase.GAME_OVER -> "Game Over" to false
    }
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(12.dp)
    ) {
        if (showPulse) {
            PulsingIndicator(
                text = message,
                reduceMotion = reduceMotion
            )
        } else {
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoomObjectsGrid(
    objects: List<RoomObject>,
    foundChanges: List<String>,
    showChanges: Boolean,
    gamePhase: GamePhase,
    reduceMotion: Boolean,
    onObjectTapped: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(
            items = objects,
            key = { it.id }
        ) { obj ->
            val isFound = obj.id in foundChanges
            val isClickable = gamePhase == GamePhase.GUESSING && !isFound
            
            RoomObjectView(
                roomObject = obj,
                isFound = isFound,
                isHighlighted = showChanges && isFound,
                reduceMotion = reduceMotion,
                onClick = { if (isClickable) onObjectTapped(obj.id) }
            )
        }
    }
}

@Composable
private fun ChangeDescriptionsList(
    descriptions: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(12.dp)
            .semantics {
                contentDescription = "Changes found: ${descriptions.joinToString(". ")}"
            }
    ) {
        Text(
            text = "Changes Found:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        descriptions.forEach { description ->
            Text(
                text = "• $description",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ActionButtons(
    gamePhase: GamePhase,
    onRevealChanges: () -> Unit,
    onNextLevel: () -> Unit,
    onReturnToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        when (gamePhase) {
            GamePhase.GUESSING -> {
                GameButton(
                    text = "Reveal",
                    onClick = onRevealChanges,
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
                GameButton(
                    text = "Menu",
                    onClick = onReturnToMenu,
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
            }
            GamePhase.LEVEL_COMPLETE -> {
                GameButton(
                    text = "Next Level",
                    onClick = onNextLevel,
                    modifier = Modifier.weight(1f)
                )
                GameButton(
                    text = "Menu",
                    onClick = onReturnToMenu,
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
            }
            else -> {
                GameButton(
                    text = "Menu",
                    onClick = onReturnToMenu,
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

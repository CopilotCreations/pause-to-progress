package com.echoesbetween.game.presentation.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.echoesbetween.game.domain.model.ObjectColor
import com.echoesbetween.game.domain.model.RoomObject
import com.echoesbetween.game.presentation.ui.theme.CorrectGreen
import com.echoesbetween.game.presentation.ui.theme.HighlightYellow

/**
 * Displays a room object with animation support.
 */
@Composable
fun RoomObjectView(
    roomObject: RoomObject,
    isFound: Boolean,
    isHighlighted: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedScale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.2f else roomObject.scale,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    val animatedRotation by animateFloatAsState(
        targetValue = roomObject.rotation,
        animationSpec = if (reduceMotion) snap() else tween(500),
        label = "rotation"
    )
    
    val borderColor = when {
        isFound -> CorrectGreen
        isHighlighted -> HighlightYellow
        else -> Color.Transparent
    }
    
    val objectColor = Color(roomObject.color.hexValue)
    
    AnimatedVisibility(
        visible = roomObject.isVisible,
        enter = if (reduceMotion) EnterTransition.None else fadeIn() + scaleIn(),
        exit = if (reduceMotion) ExitTransition.None else fadeOut() + scaleOut(),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .scale(animatedScale)
                .rotate(animatedRotation)
                .clip(RoundedCornerShape(12.dp))
                .background(objectColor.copy(alpha = 0.3f))
                .border(
                    width = if (isFound || isHighlighted) 3.dp else 1.dp,
                    color = if (isFound || isHighlighted) borderColor else objectColor.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(onClick = onClick)
                .semantics {
                    contentDescription = roomObject.getAccessibilityDescription()
                }
        ) {
            Text(
                text = roomObject.type.icon,
                fontSize = 32.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Displays a pulsing indicator for waiting states.
 */
@Composable
fun PulsingIndicator(
    text: String,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(if (reduceMotion) 1f else scale)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(
                alpha = if (reduceMotion) 1f else alpha
            ),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Status indicator showing correct/incorrect feedback.
 */
@Composable
fun FeedbackIndicator(
    isCorrect: Boolean?,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isCorrect != null,
        enter = if (reduceMotion) EnterTransition.None else fadeIn() + scaleIn(),
        exit = if (reduceMotion) ExitTransition.None else fadeOut(),
        modifier = modifier
    ) {
        val backgroundColor = if (isCorrect == true) CorrectGreen else Color(0xFFF44336)
        val text = if (isCorrect == true) "✓" else "✗"
        
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(backgroundColor)
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 24.sp
            )
        }
    }
}

/**
 * Game button with optional animation.
 */
@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true
) {
    val backgroundColor = if (primary) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val textColor = if (primary) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) backgroundColor else backgroundColor.copy(alpha = 0.5f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) textColor else textColor.copy(alpha = 0.5f)
        )
    }
}

/**
 * Score display with animation.
 */
@Composable
fun ScoreDisplay(
    score: Int,
    label: String,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    var previousScore by remember { mutableIntStateOf(score) }
    val animatedScore by animateIntAsState(
        targetValue = score,
        animationSpec = if (reduceMotion) snap() else tween(500),
        label = "score"
    )
    
    LaunchedEffect(score) {
        previousScore = score
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = animatedScore.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

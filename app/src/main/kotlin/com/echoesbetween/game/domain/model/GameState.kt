package com.echoesbetween.game.domain.model

/**
 * Represents the current state of a game session.
 */
data class GameState(
    val currentLevel: Int = 1,
    val roomBeforePause: Room? = null,
    val roomAfterPause: Room? = null,
    val changes: List<RoomChange> = emptyList(),
    val playerGuesses: List<String> = emptyList(),
    val attempts: Int = 0,
    val isLevelComplete: Boolean = false,
    val hasPausedOnce: Boolean = false,
    val totalScore: Int = 0,
    val pauseDurationMs: Long = 0L,
    val gamePhase: GamePhase = GamePhase.INITIAL
)

enum class GamePhase {
    INITIAL,          // Player sees the room for the first time
    WAITING_FOR_PAUSE, // Player needs to background the app
    PAUSED,           // App is in background
    RESUMED,          // Player returned, needs to find changes
    GUESSING,         // Player is making guesses
    LEVEL_COMPLETE,   // Level finished successfully
    GAME_OVER         // Game session ended
}

/**
 * Player's progress data.
 */
data class PlayerProgress(
    val highestLevel: Int = 1,
    val totalScore: Int = 0,
    val totalAttempts: Int = 0,
    val levelsCompleted: Int = 0,
    val totalPlayTimeMs: Long = 0L
)

/**
 * Player's accessibility and game settings.
 */
data class GameSettings(
    val reduceMotion: Boolean = false,
    val hapticFeedback: Boolean = true,
    val soundEnabled: Boolean = true,
    val showChangeHints: Boolean = false
)

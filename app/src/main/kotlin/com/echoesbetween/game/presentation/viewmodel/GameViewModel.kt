package com.echoesbetween.game.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.echoesbetween.game.accessibility.AccessibilityManager
import com.echoesbetween.game.data.repository.GameRepository
import com.echoesbetween.game.domain.model.*
import com.echoesbetween.game.domain.usecase.RoomMutationUseCase
import com.echoesbetween.game.lifecycle.GameLifecycleObserver
import com.echoesbetween.game.lifecycle.PauseEvent
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Main ViewModel for the game, managing game state and lifecycle events.
 */
class GameViewModel(
    private val repository: GameRepository,
    private val roomMutationUseCase: RoomMutationUseCase,
    private val lifecycleObserver: GameLifecycleObserver,
    private val accessibilityManager: AccessibilityManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    
    private val _settings = MutableStateFlow(GameSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()
    
    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()
    
    private var currentRoom: Room? = null
    private var mutatedRoom: Room? = null
    private var currentChanges: List<RoomChange> = emptyList()
    private var foundChanges: MutableList<String> = mutableListOf()
    
    init {
        loadSettings()
        observeLifecycle()
        loadSavedGame()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            repository.observeGameSettings().collect { settings ->
                _settings.value = settings
            }
        }
    }
    
    private fun observeLifecycle() {
        viewModelScope.launch {
            lifecycleObserver.pauseEvent.filterNotNull().collect { event ->
                handlePauseEvent(event)
            }
        }
    }
    
    private fun loadSavedGame() {
        viewModelScope.launch {
            val savedState = repository.getGameState()
            val savedRoom = repository.getCurrentRoom()
            
            if (savedState != null && savedRoom != null) {
                currentRoom = savedRoom
                _uiState.update { 
                    it.copy(
                        currentLevel = savedState.currentLevel,
                        gamePhase = savedState.gamePhase,
                        totalScore = savedState.totalScore,
                        hasSavedGame = true
                    )
                }
            }
        }
    }
    
    /**
     * Starts a new game from level 1.
     */
    fun startNewGame() {
        viewModelScope.launch {
            repository.clearGameState()
            lifecycleObserver.resetSession()
            foundChanges.clear()
            
            val seed = System.currentTimeMillis()
            val room = roomMutationUseCase.generateRoom(1, seed)
            currentRoom = room
            currentChanges = emptyList()
            mutatedRoom = null
            
            val gameState = GameState(
                currentLevel = 1,
                roomBeforePause = room,
                gamePhase = GamePhase.WAITING_FOR_PAUSE
            )
            
            repository.saveGameState(gameState, room)
            repository.saveRoomObjects(room.objects, "before")
            
            _uiState.update {
                it.copy(
                    currentLevel = 1,
                    gamePhase = GamePhase.WAITING_FOR_PAUSE,
                    roomObjects = room.objects,
                    roomType = room.name,
                    attempts = 0,
                    isLevelComplete = false,
                    changes = emptyList(),
                    foundChanges = emptyList(),
                    showChanges = false,
                    totalScore = 0
                )
            }
            
            _navigationEvent.emit(NavigationEvent.NavigateToGame)
        }
    }
    
    /**
     * Continues from saved game.
     */
    fun continueGame() {
        viewModelScope.launch {
            val savedState = repository.getGameState()
            if (savedState != null) {
                _navigationEvent.emit(NavigationEvent.NavigateToGame)
            } else {
                startNewGame()
            }
        }
    }
    
    /**
     * Handles the pause event when app resumes from background.
     */
    private fun handlePauseEvent(event: PauseEvent) {
        viewModelScope.launch {
            val currentState = _uiState.value
            
            // Only mutate if we're waiting for pause and haven't paused yet
            if (currentState.gamePhase == GamePhase.WAITING_FOR_PAUSE && currentRoom != null) {
                val room = currentRoom!!
                val (mutated, changes) = roomMutationUseCase.mutateRoom(room, currentState.currentLevel)
                
                mutatedRoom = mutated
                currentChanges = changes
                
                // Save the mutated state
                repository.saveRoomObjects(mutated.objects, "after")
                repository.markAsPaused(event.pauseTimestamp)
                repository.updateGamePhase(GamePhase.GUESSING)
                
                _uiState.update {
                    it.copy(
                        gamePhase = GamePhase.GUESSING,
                        roomObjects = mutated.objects,
                        pauseDurationMs = event.pauseDurationMs,
                        changeHints = if (_settings.value.showChangeHints) {
                            changes.map { change -> accessibilityManager.getChangeHint(change) }
                        } else emptyList()
                    )
                }
                
                lifecycleObserver.consumePauseEvent()
            }
        }
    }
    
    /**
     * Player taps on an object to guess if it changed.
     */
    fun onObjectTapped(objectId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState.gamePhase != GamePhase.GUESSING) return@launch
            
            if (objectId in foundChanges) return@launch // Already found
            
            val isCorrect = roomMutationUseCase.validateObjectGuess(objectId, currentChanges)
            
            if (isCorrect) {
                foundChanges.add(objectId)
                
                if (_settings.value.hapticFeedback) {
                    accessibilityManager.correctGuessHaptic()
                }
                
                // Check if all changes found
                val allFound = currentChanges.all { it.objectId in foundChanges }
                
                if (allFound) {
                    completeLevel()
                } else {
                    _uiState.update {
                        it.copy(
                            foundChanges = foundChanges.toList(),
                            lastGuessCorrect = true
                        )
                    }
                }
            } else {
                if (_settings.value.hapticFeedback) {
                    accessibilityManager.incorrectGuessHaptic()
                }
                
                _uiState.update {
                    it.copy(
                        attempts = it.attempts + 1,
                        lastGuessCorrect = false
                    )
                }
            }
        }
    }
    
    /**
     * Player reveals all changes (gives up guessing).
     */
    fun revealChanges() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    showChanges = true,
                    changes = currentChanges,
                    changeDescriptions = accessibilityManager.getChangeDescriptions(currentChanges)
                )
            }
        }
    }
    
    /**
     * Completes the current level.
     */
    private fun completeLevel() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val score = roomMutationUseCase.calculateScore(
                currentState.currentLevel,
                currentState.attempts,
                currentState.pauseDurationMs
            )
            
            if (_settings.value.hapticFeedback) {
                accessibilityManager.levelCompleteHaptic()
            }
            
            repository.addScore(score)
            repository.incrementLevelsCompleted()
            repository.updateHighestLevel(currentState.currentLevel + 1)
            
            _uiState.update {
                it.copy(
                    gamePhase = GamePhase.LEVEL_COMPLETE,
                    isLevelComplete = true,
                    totalScore = it.totalScore + score,
                    levelScore = score,
                    showChanges = true,
                    changes = currentChanges,
                    changeDescriptions = accessibilityManager.getChangeDescriptions(currentChanges)
                )
            }
            
            _navigationEvent.emit(NavigationEvent.ShowLevelComplete(score))
        }
    }
    
    /**
     * Proceeds to the next level.
     */
    fun nextLevel() {
        viewModelScope.launch {
            val nextLevel = _uiState.value.currentLevel + 1
            lifecycleObserver.resetSession()
            foundChanges.clear()
            
            val seed = System.currentTimeMillis()
            val room = roomMutationUseCase.generateRoom(nextLevel, seed)
            currentRoom = room
            currentChanges = emptyList()
            mutatedRoom = null
            
            val gameState = GameState(
                currentLevel = nextLevel,
                roomBeforePause = room,
                gamePhase = GamePhase.WAITING_FOR_PAUSE,
                totalScore = _uiState.value.totalScore
            )
            
            repository.saveGameState(gameState, room)
            repository.saveRoomObjects(room.objects, "before")
            
            _uiState.update {
                it.copy(
                    currentLevel = nextLevel,
                    gamePhase = GamePhase.WAITING_FOR_PAUSE,
                    roomObjects = room.objects,
                    roomType = room.name,
                    attempts = 0,
                    isLevelComplete = false,
                    changes = emptyList(),
                    foundChanges = emptyList(),
                    showChanges = false,
                    lastGuessCorrect = null,
                    levelScore = 0,
                    changeDescriptions = emptyList(),
                    changeHints = emptyList()
                )
            }
        }
    }
    
    /**
     * Returns to main menu.
     */
    fun returnToMenu() {
        viewModelScope.launch {
            _navigationEvent.emit(NavigationEvent.NavigateToMenu)
        }
    }
    
    /**
     * Updates reduce motion setting.
     */
    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateReduceMotion(enabled)
        }
    }
    
    /**
     * Updates haptic feedback setting.
     */
    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateHapticFeedback(enabled)
        }
    }
    
    /**
     * Updates sound setting.
     */
    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSoundEnabled(enabled)
        }
    }
    
    /**
     * Provides haptic feedback for button press.
     */
    fun buttonHaptic() {
        if (_settings.value.hapticFeedback) {
            accessibilityManager.buttonPressHaptic()
        }
    }
    
    class Factory(
        private val repository: GameRepository,
        private val roomMutationUseCase: RoomMutationUseCase,
        private val lifecycleObserver: GameLifecycleObserver,
        private val accessibilityManager: AccessibilityManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(
                repository,
                roomMutationUseCase,
                lifecycleObserver,
                accessibilityManager
            ) as T
        }
    }
}

/**
 * UI state for the game screen.
 */
data class GameUiState(
    val currentLevel: Int = 1,
    val gamePhase: GamePhase = GamePhase.INITIAL,
    val roomObjects: List<RoomObject> = emptyList(),
    val roomType: RoomType = RoomType.LIVING_ROOM,
    val attempts: Int = 0,
    val isLevelComplete: Boolean = false,
    val changes: List<RoomChange> = emptyList(),
    val foundChanges: List<String> = emptyList(),
    val showChanges: Boolean = false,
    val totalScore: Int = 0,
    val levelScore: Int = 0,
    val pauseDurationMs: Long = 0L,
    val hasSavedGame: Boolean = false,
    val lastGuessCorrect: Boolean? = null,
    val changeDescriptions: List<String> = emptyList(),
    val changeHints: List<String> = emptyList()
)

/**
 * Navigation events.
 */
sealed class NavigationEvent {
    data object NavigateToGame : NavigationEvent()
    data object NavigateToMenu : NavigationEvent()
    data object NavigateToSettings : NavigationEvent()
    data class ShowLevelComplete(val score: Int) : NavigationEvent()
}

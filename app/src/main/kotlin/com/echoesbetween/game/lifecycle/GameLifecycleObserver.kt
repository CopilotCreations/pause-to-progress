package com.echoesbetween.game.lifecycle

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Observes application lifecycle events to trigger game state mutations.
 * This is the core mechanic of the game - changes happen only when the app is backgrounded.
 */
class GameLifecycleObserver : DefaultLifecycleObserver {
    
    private val _lifecycleState = MutableStateFlow(AppLifecycleState.FOREGROUND)
    val lifecycleState: StateFlow<AppLifecycleState> = _lifecycleState.asStateFlow()
    
    private val _pauseEvent = MutableStateFlow<PauseEvent?>(null)
    val pauseEvent: StateFlow<PauseEvent?> = _pauseEvent.asStateFlow()
    
    private var pauseTimestamp: Long = 0L
    private var hasPausedThisSession: Boolean = false
    
    /**
     * Registers this observer with the ProcessLifecycleOwner.
     */
    fun register() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }
    
    /**
     * Unregisters this observer.
     */
    fun unregister() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(this)
    }
    
    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        if (_lifecycleState.value == AppLifecycleState.BACKGROUND && hasPausedThisSession) {
            val resumeTimestamp = System.currentTimeMillis()
            val pauseDuration = resumeTimestamp - pauseTimestamp
            
            _pauseEvent.value = PauseEvent(
                pauseTimestamp = pauseTimestamp,
                resumeTimestamp = resumeTimestamp,
                pauseDurationMs = pauseDuration
            )
        }
        _lifecycleState.value = AppLifecycleState.FOREGROUND
    }
    
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        pauseTimestamp = System.currentTimeMillis()
        hasPausedThisSession = true
        _lifecycleState.value = AppLifecycleState.BACKGROUND
    }
    
    /**
     * Clears the pause event after it has been consumed.
     */
    fun consumePauseEvent() {
        _pauseEvent.value = null
    }
    
    /**
     * Resets the session state for a new level.
     */
    fun resetSession() {
        hasPausedThisSession = false
        _pauseEvent.value = null
    }
    
    /**
     * Returns whether the app has been paused at least once this session.
     */
    fun hasPausedOnce(): Boolean = hasPausedThisSession
}

/**
 * Represents the current lifecycle state of the application.
 */
enum class AppLifecycleState {
    FOREGROUND,
    BACKGROUND
}

/**
 * Represents a pause/resume event with timing information.
 */
data class PauseEvent(
    val pauseTimestamp: Long,
    val resumeTimestamp: Long,
    val pauseDurationMs: Long
)

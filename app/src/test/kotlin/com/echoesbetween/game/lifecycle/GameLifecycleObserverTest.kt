package com.echoesbetween.game.lifecycle

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

/**
 * Unit tests for GameLifecycleObserver.
 */
class GameLifecycleObserverTest {
    
    private lateinit var observer: GameLifecycleObserver
    
    @Before
    fun setup() {
        observer = GameLifecycleObserver()
    }
    
    @Test
    fun `initial state is foreground`() = runTest {
        val state = observer.lifecycleState.first()
        assertEquals(AppLifecycleState.FOREGROUND, state)
    }
    
    @Test
    fun `initial pause event is null`() = runTest {
        val event = observer.pauseEvent.first()
        assertNull(event)
    }
    
    @Test
    fun `hasPausedOnce returns false initially`() {
        assertFalse(observer.hasPausedOnce())
    }
    
    @Test
    fun `consumePauseEvent clears the event`() = runTest {
        observer.consumePauseEvent()
        val event = observer.pauseEvent.first()
        assertNull(event)
    }
    
    @Test
    fun `resetSession clears pause state`() {
        observer.resetSession()
        assertFalse(observer.hasPausedOnce())
    }
    
    @Test
    fun `PauseEvent has correct properties`() {
        val event = PauseEvent(
            pauseTimestamp = 1000L,
            resumeTimestamp = 5000L,
            pauseDurationMs = 4000L
        )
        
        assertEquals(1000L, event.pauseTimestamp)
        assertEquals(5000L, event.resumeTimestamp)
        assertEquals(4000L, event.pauseDurationMs)
    }
    
    @Test
    fun `AppLifecycleState contains expected states`() {
        val states = AppLifecycleState.entries.map { it.name }
        
        assertTrue(states.contains("FOREGROUND"))
        assertTrue(states.contains("BACKGROUND"))
    }
}

package com.echoesbetween.game.presentation.viewmodel

import com.echoesbetween.game.domain.model.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for ViewModel UI state and navigation events.
 */
class GameViewModelStateTest {
    
    // GameUiState Tests
    
    @Test
    fun `GameUiState has correct defaults`() {
        val state = GameUiState()
        
        assertEquals(1, state.currentLevel)
        assertEquals(GamePhase.INITIAL, state.gamePhase)
        assertTrue(state.roomObjects.isEmpty())
        assertEquals(RoomType.LIVING_ROOM, state.roomType)
        assertEquals(0, state.attempts)
        assertFalse(state.isLevelComplete)
        assertTrue(state.changes.isEmpty())
        assertTrue(state.foundChanges.isEmpty())
        assertFalse(state.showChanges)
        assertEquals(0, state.totalScore)
        assertEquals(0, state.levelScore)
        assertEquals(0L, state.pauseDurationMs)
        assertFalse(state.hasSavedGame)
        assertNull(state.lastGuessCorrect)
        assertTrue(state.changeDescriptions.isEmpty())
        assertTrue(state.changeHints.isEmpty())
    }
    
    @Test
    fun `GameUiState copy works correctly`() {
        val original = GameUiState(currentLevel = 3, totalScore = 300)
        val copied = original.copy(currentLevel = 4, attempts = 2)
        
        assertEquals(4, copied.currentLevel)
        assertEquals(2, copied.attempts)
        assertEquals(300, copied.totalScore)
    }
    
    @Test
    fun `GameUiState with room objects`() {
        val objects = listOf(
            RoomObject("1", ObjectType.LAMP, 0.1f, 0.1f, ObjectColor.RED),
            RoomObject("2", ObjectType.BOOK, 0.2f, 0.2f, ObjectColor.BLUE)
        )
        
        val state = GameUiState(roomObjects = objects)
        
        assertEquals(2, state.roomObjects.size)
    }
    
    @Test
    fun `GameUiState with changes`() {
        val changes = listOf(
            RoomChange.ObjectMoved("1", ObjectType.LAMP, 0.1f, 0.1f, 0.5f, 0.5f)
        )
        
        val state = GameUiState(changes = changes, showChanges = true)
        
        assertEquals(1, state.changes.size)
        assertTrue(state.showChanges)
    }
    
    @Test
    fun `GameUiState with found changes`() {
        val foundChanges = listOf("obj_1", "obj_2")
        val state = GameUiState(foundChanges = foundChanges)
        
        assertEquals(2, state.foundChanges.size)
        assertTrue(state.foundChanges.contains("obj_1"))
    }
    
    // NavigationEvent Tests
    
    @Test
    fun `NavigateToGame event exists`() {
        val event = NavigationEvent.NavigateToGame
        assertNotNull(event)
    }
    
    @Test
    fun `NavigateToMenu event exists`() {
        val event = NavigationEvent.NavigateToMenu
        assertNotNull(event)
    }
    
    @Test
    fun `NavigateToSettings event exists`() {
        val event = NavigationEvent.NavigateToSettings
        assertNotNull(event)
    }
    
    @Test
    fun `ShowLevelComplete event contains score`() {
        val event = NavigationEvent.ShowLevelComplete(150)
        assertEquals(150, event.score)
    }
    
    @Test
    fun `NavigationEvent types are distinct`() {
        val events = listOf(
            NavigationEvent.NavigateToGame,
            NavigationEvent.NavigateToMenu,
            NavigationEvent.NavigateToSettings,
            NavigationEvent.ShowLevelComplete(100)
        )
        
        assertEquals(4, events.distinct().size)
    }
}

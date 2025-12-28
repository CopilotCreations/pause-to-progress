package com.echoesbetween.game.domain.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for domain models.
 */
class DomainModelsTest {
    
    // RoomObject Tests
    
    @Test
    fun `RoomObject getAccessibilityDescription returns correct format`() {
        val obj = RoomObject(
            id = "test_1",
            type = ObjectType.LAMP,
            positionX = 0.5f,
            positionY = 0.5f,
            color = ObjectColor.RED
        )
        
        assertEquals("Red Lamp", obj.getAccessibilityDescription())
    }
    
    @Test
    fun `RoomObject default values are correct`() {
        val obj = RoomObject(
            id = "test",
            type = ObjectType.BOOK,
            positionX = 0.0f,
            positionY = 0.0f,
            color = ObjectColor.BLUE
        )
        
        assertTrue(obj.isVisible)
        assertEquals(0f, obj.rotation, 0.001f)
        assertEquals(1f, obj.scale, 0.001f)
    }
    
    @Test
    fun `RoomObject copy works correctly`() {
        val original = RoomObject(
            id = "test",
            type = ObjectType.CLOCK,
            positionX = 0.3f,
            positionY = 0.4f,
            color = ObjectColor.GREEN
        )
        
        val copied = original.copy(positionX = 0.7f)
        
        assertEquals(0.7f, copied.positionX, 0.001f)
        assertEquals(original.positionY, copied.positionY, 0.001f)
        assertEquals(original.color, copied.color)
    }
    
    // ObjectType Tests
    
    @Test
    fun `ObjectType has display names`() {
        ObjectType.entries.forEach { type ->
            assertTrue(type.displayName.isNotEmpty())
        }
    }
    
    @Test
    fun `ObjectType has icons`() {
        ObjectType.entries.forEach { type ->
            assertTrue(type.icon.isNotEmpty())
        }
    }
    
    @Test
    fun `ObjectType entries count is correct`() {
        assertEquals(10, ObjectType.entries.size)
    }
    
    // ObjectColor Tests
    
    @Test
    fun `ObjectColor has display names`() {
        ObjectColor.entries.forEach { color ->
            assertTrue(color.displayName.isNotEmpty())
        }
    }
    
    @Test
    fun `ObjectColor has valid hex values`() {
        ObjectColor.entries.forEach { color ->
            assertTrue(color.hexValue > 0)
        }
    }
    
    @Test
    fun `ObjectColor entries count is correct`() {
        assertEquals(8, ObjectColor.entries.size)
    }
    
    // Room Tests
    
    @Test
    fun `Room contains objects`() {
        val objects = listOf(
            RoomObject("1", ObjectType.LAMP, 0.1f, 0.1f, ObjectColor.RED),
            RoomObject("2", ObjectType.BOOK, 0.2f, 0.2f, ObjectColor.BLUE)
        )
        
        val room = Room(
            id = 1,
            name = RoomType.LIVING_ROOM,
            objects = objects
        )
        
        assertEquals(2, room.objects.size)
    }
    
    @Test
    fun `Room has seed`() {
        val room = Room(
            id = 1,
            name = RoomType.KITCHEN,
            objects = emptyList(),
            seed = 12345L
        )
        
        assertEquals(12345L, room.seed)
    }
    
    // RoomType Tests
    
    @Test
    fun `RoomType has display names`() {
        RoomType.entries.forEach { type ->
            assertTrue(type.displayName.isNotEmpty())
        }
    }
    
    @Test
    fun `RoomType has background colors`() {
        RoomType.entries.forEach { type ->
            assertTrue(type.backgroundColor > 0)
        }
    }
    
    @Test
    fun `RoomType entries count is correct`() {
        assertEquals(8, RoomType.entries.size)
    }
    
    // GameState Tests
    
    @Test
    fun `GameState default values are correct`() {
        val state = GameState()
        
        assertEquals(1, state.currentLevel)
        assertNull(state.roomBeforePause)
        assertNull(state.roomAfterPause)
        assertTrue(state.changes.isEmpty())
        assertTrue(state.playerGuesses.isEmpty())
        assertEquals(0, state.attempts)
        assertFalse(state.isLevelComplete)
        assertFalse(state.hasPausedOnce)
        assertEquals(0, state.totalScore)
        assertEquals(0L, state.pauseDurationMs)
        assertEquals(GamePhase.INITIAL, state.gamePhase)
    }
    
    @Test
    fun `GameState copy works correctly`() {
        val original = GameState(currentLevel = 5, totalScore = 500)
        val copied = original.copy(currentLevel = 6)
        
        assertEquals(6, copied.currentLevel)
        assertEquals(500, copied.totalScore)
    }
    
    // GamePhase Tests
    
    @Test
    fun `GamePhase entries exist`() {
        assertTrue(GamePhase.entries.isNotEmpty())
    }
    
    @Test
    fun `GamePhase contains expected phases`() {
        val phases = GamePhase.entries.map { it.name }
        
        assertTrue(phases.contains("INITIAL"))
        assertTrue(phases.contains("WAITING_FOR_PAUSE"))
        assertTrue(phases.contains("PAUSED"))
        assertTrue(phases.contains("RESUMED"))
        assertTrue(phases.contains("GUESSING"))
        assertTrue(phases.contains("LEVEL_COMPLETE"))
        assertTrue(phases.contains("GAME_OVER"))
    }
    
    // PlayerProgress Tests
    
    @Test
    fun `PlayerProgress default values are correct`() {
        val progress = PlayerProgress()
        
        assertEquals(1, progress.highestLevel)
        assertEquals(0, progress.totalScore)
        assertEquals(0, progress.totalAttempts)
        assertEquals(0, progress.levelsCompleted)
        assertEquals(0L, progress.totalPlayTimeMs)
    }
    
    // GameSettings Tests
    
    @Test
    fun `GameSettings default values are correct`() {
        val settings = GameSettings()
        
        assertFalse(settings.reduceMotion)
        assertTrue(settings.hapticFeedback)
        assertTrue(settings.soundEnabled)
        assertFalse(settings.showChangeHints)
    }
    
    @Test
    fun `GameSettings copy works correctly`() {
        val original = GameSettings(reduceMotion = false)
        val copied = original.copy(reduceMotion = true)
        
        assertTrue(copied.reduceMotion)
        assertEquals(original.hapticFeedback, copied.hapticFeedback)
    }
}

package com.echoesbetween.game.data.local

import com.echoesbetween.game.domain.model.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for database entities and converters.
 */
class EntitiesTest {
    
    private val converters = Converters()
    
    // Converter Tests
    
    @Test
    fun `GamePhase converter round trip`() {
        GamePhase.entries.forEach { phase ->
            val string = converters.fromGamePhase(phase)
            val converted = converters.toGamePhase(string)
            assertEquals(phase, converted)
        }
    }
    
    @Test
    fun `ObjectType converter round trip`() {
        ObjectType.entries.forEach { type ->
            val string = converters.fromObjectType(type)
            val converted = converters.toObjectType(string)
            assertEquals(type, converted)
        }
    }
    
    @Test
    fun `ObjectColor converter round trip`() {
        ObjectColor.entries.forEach { color ->
            val string = converters.fromObjectColor(color)
            val converted = converters.toObjectColor(string)
            assertEquals(color, converted)
        }
    }
    
    @Test
    fun `RoomType converter round trip`() {
        RoomType.entries.forEach { type ->
            val string = converters.fromRoomType(type)
            val converted = converters.toRoomType(string)
            assertEquals(type, converted)
        }
    }
    
    // Entity Tests
    
    @Test
    fun `GameStateEntity has correct default ID`() {
        val entity = GameStateEntity(
            currentLevel = 1,
            attempts = 0,
            isLevelComplete = false,
            hasPausedOnce = false,
            totalScore = 0,
            pauseDurationMs = 0L,
            gamePhase = "INITIAL"
        )
        
        assertEquals(1, entity.id)
    }
    
    @Test
    fun `RoomObjectEntity stores all properties`() {
        val entity = RoomObjectEntity(
            objectId = "obj_1",
            roomStateType = "before",
            gameStateId = 1,
            type = "LAMP",
            positionX = 0.5f,
            positionY = 0.3f,
            color = "RED",
            isVisible = true,
            rotation = 45f,
            scale = 1.2f
        )
        
        assertEquals("obj_1", entity.objectId)
        assertEquals("before", entity.roomStateType)
        assertEquals("LAMP", entity.type)
        assertEquals(0.5f, entity.positionX, 0.001f)
        assertEquals(0.3f, entity.positionY, 0.001f)
        assertEquals("RED", entity.color)
        assertTrue(entity.isVisible)
        assertEquals(45f, entity.rotation, 0.001f)
        assertEquals(1.2f, entity.scale, 0.001f)
    }
    
    @Test
    fun `CurrentRoomEntity has correct default ID`() {
        val entity = CurrentRoomEntity(
            roomId = 5,
            roomType = "KITCHEN",
            seed = 12345L
        )
        
        assertEquals(1, entity.id)
        assertEquals(5, entity.roomId)
        assertEquals("KITCHEN", entity.roomType)
        assertEquals(12345L, entity.seed)
    }
    
    @Test
    fun `PlayerProgressEntity has correct defaults`() {
        val entity = PlayerProgressEntity()
        
        assertEquals(1, entity.id)
        assertEquals(1, entity.highestLevel)
        assertEquals(0, entity.totalScore)
        assertEquals(0, entity.totalAttempts)
        assertEquals(0, entity.levelsCompleted)
        assertEquals(0L, entity.totalPlayTimeMs)
    }
    
    @Test
    fun `GameSettingsEntity has correct defaults`() {
        val entity = GameSettingsEntity()
        
        assertEquals(1, entity.id)
        assertFalse(entity.reduceMotion)
        assertTrue(entity.hapticFeedback)
        assertTrue(entity.soundEnabled)
        assertFalse(entity.showChangeHints)
    }
}

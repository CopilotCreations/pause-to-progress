package com.echoesbetween.game.domain.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for RoomChange sealed class.
 */
class RoomChangeTest {
    
    // ObjectAdded Tests
    
    @Test
    fun `ObjectAdded contains correct object ID`() {
        val change = RoomChange.ObjectAdded(
            objectId = "lamp_123",
            objectType = ObjectType.LAMP,
            color = ObjectColor.RED
        )
        assertEquals("lamp_123", change.objectId)
    }
    
    @Test
    fun `ObjectAdded getDescription mentions appeared`() {
        val change = RoomChange.ObjectAdded(
            objectId = "book_1",
            objectType = ObjectType.BOOK,
            color = ObjectColor.BLUE
        )
        assertTrue(change.getDescription().contains("appeared"))
    }
    
    @Test
    fun `ObjectAdded getDescription contains color and type`() {
        val change = RoomChange.ObjectAdded(
            objectId = "vase_1",
            objectType = ObjectType.VASE,
            color = ObjectColor.GREEN
        )
        val description = change.getDescription()
        assertTrue(description.contains("Green"))
        assertTrue(description.contains("Vase"))
    }
    
    // ObjectRemoved Tests
    
    @Test
    fun `ObjectRemoved contains correct object ID`() {
        val change = RoomChange.ObjectRemoved(
            objectId = "clock_456",
            objectType = ObjectType.CLOCK,
            color = ObjectColor.YELLOW
        )
        assertEquals("clock_456", change.objectId)
    }
    
    @Test
    fun `ObjectRemoved getDescription mentions disappeared`() {
        val change = RoomChange.ObjectRemoved(
            objectId = "plant_1",
            objectType = ObjectType.PLANT,
            color = ObjectColor.GREEN
        )
        assertTrue(change.getDescription().contains("disappeared"))
    }
    
    // ObjectMoved Tests
    
    @Test
    fun `ObjectMoved stores from and to coordinates`() {
        val change = RoomChange.ObjectMoved(
            objectId = "chair_1",
            objectType = ObjectType.CHAIR,
            fromX = 0.1f,
            fromY = 0.2f,
            toX = 0.8f,
            toY = 0.9f
        )
        assertEquals(0.1f, change.fromX, 0.001f)
        assertEquals(0.2f, change.fromY, 0.001f)
        assertEquals(0.8f, change.toX, 0.001f)
        assertEquals(0.9f, change.toY, 0.001f)
    }
    
    @Test
    fun `ObjectMoved getDescription mentions moved`() {
        val change = RoomChange.ObjectMoved(
            objectId = "table_1",
            objectType = ObjectType.TABLE,
            fromX = 0.0f,
            fromY = 0.0f,
            toX = 0.5f,
            toY = 0.5f
        )
        assertTrue(change.getDescription().contains("moved"))
    }
    
    // ColorChanged Tests
    
    @Test
    fun `ColorChanged stores from and to colors`() {
        val change = RoomChange.ColorChanged(
            objectId = "mirror_1",
            objectType = ObjectType.MIRROR,
            fromColor = ObjectColor.PURPLE,
            toColor = ObjectColor.ORANGE
        )
        assertEquals(ObjectColor.PURPLE, change.fromColor)
        assertEquals(ObjectColor.ORANGE, change.toColor)
    }
    
    @Test
    fun `ColorChanged getDescription contains both color names`() {
        val change = RoomChange.ColorChanged(
            objectId = "candle_1",
            objectType = ObjectType.CANDLE,
            fromColor = ObjectColor.RED,
            toColor = ObjectColor.BLUE
        )
        val description = change.getDescription()
        assertTrue(description.contains("Red"))
        assertTrue(description.contains("Blue"))
    }
    
    // RotationChanged Tests
    
    @Test
    fun `RotationChanged stores rotation values`() {
        val change = RoomChange.RotationChanged(
            objectId = "photo_1",
            objectType = ObjectType.PHOTO,
            fromRotation = 0f,
            toRotation = 90f
        )
        assertEquals(0f, change.fromRotation, 0.001f)
        assertEquals(90f, change.toRotation, 0.001f)
    }
    
    @Test
    fun `RotationChanged getDescription mentions rotated`() {
        val change = RoomChange.RotationChanged(
            objectId = "photo_1",
            objectType = ObjectType.PHOTO,
            fromRotation = 0f,
            toRotation = 45f
        )
        assertTrue(change.getDescription().contains("rotated"))
    }
    
    // VisibilityChanged Tests
    
    @Test
    fun `VisibilityChanged stores visibility state`() {
        val change = RoomChange.VisibilityChanged(
            objectId = "lamp_1",
            objectType = ObjectType.LAMP,
            isNowVisible = false
        )
        assertFalse(change.isNowVisible)
    }
    
    @Test
    fun `VisibilityChanged getDescription for appearing object`() {
        val change = RoomChange.VisibilityChanged(
            objectId = "book_1",
            objectType = ObjectType.BOOK,
            isNowVisible = true
        )
        assertTrue(change.getDescription().contains("appeared"))
    }
    
    @Test
    fun `VisibilityChanged getDescription for fading object`() {
        val change = RoomChange.VisibilityChanged(
            objectId = "clock_1",
            objectType = ObjectType.CLOCK,
            isNowVisible = false
        )
        assertTrue(change.getDescription().contains("faded"))
    }
    
    // ChangeType Enum Tests
    
    @Test
    fun `ChangeType contains all expected types`() {
        val types = ChangeType.entries.map { it.name }
        assertTrue(types.contains("ADD"))
        assertTrue(types.contains("REMOVE"))
        assertTrue(types.contains("MOVE"))
        assertTrue(types.contains("COLOR"))
        assertTrue(types.contains("ROTATE"))
        assertTrue(types.contains("VISIBILITY"))
    }
    
    @Test
    fun `ChangeType has correct count`() {
        assertEquals(6, ChangeType.entries.size)
    }
}

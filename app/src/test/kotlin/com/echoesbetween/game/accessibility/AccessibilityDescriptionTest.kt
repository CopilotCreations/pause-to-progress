package com.echoesbetween.game.accessibility

import com.echoesbetween.game.domain.model.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for AccessibilityManager helper methods.
 * Note: Tests that require Context are in androidTest.
 */
class AccessibilityDescriptionTest {
    
    // Test change descriptions using RoomChange directly
    
    @Test
    fun `ObjectAdded provides meaningful description`() {
        val change = RoomChange.ObjectAdded(
            objectId = "lamp_1",
            objectType = ObjectType.LAMP,
            color = ObjectColor.RED
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("appeared") || description.contains("Lamp"))
    }
    
    @Test
    fun `ObjectRemoved provides meaningful description`() {
        val change = RoomChange.ObjectRemoved(
            objectId = "book_1",
            objectType = ObjectType.BOOK,
            color = ObjectColor.BLUE
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("disappeared") || description.contains("Book"))
    }
    
    @Test
    fun `ObjectMoved provides meaningful description`() {
        val change = RoomChange.ObjectMoved(
            objectId = "clock_1",
            objectType = ObjectType.CLOCK,
            fromX = 0.1f,
            fromY = 0.1f,
            toX = 0.8f,
            toY = 0.8f
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("moved") || description.contains("position"))
    }
    
    @Test
    fun `ColorChanged provides meaningful description`() {
        val change = RoomChange.ColorChanged(
            objectId = "vase_1",
            objectType = ObjectType.VASE,
            fromColor = ObjectColor.GREEN,
            toColor = ObjectColor.YELLOW
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("Green") && description.contains("Yellow"))
    }
    
    @Test
    fun `RotationChanged provides meaningful description`() {
        val change = RoomChange.RotationChanged(
            objectId = "photo_1",
            objectType = ObjectType.PHOTO,
            fromRotation = 0f,
            toRotation = 90f
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("rotated") || description.contains("Photo"))
    }
    
    @Test
    fun `VisibilityChanged visible provides meaningful description`() {
        val change = RoomChange.VisibilityChanged(
            objectId = "candle_1",
            objectType = ObjectType.CANDLE,
            isNowVisible = true
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("appeared") || description.contains("visible"))
    }
    
    @Test
    fun `VisibilityChanged hidden provides meaningful description`() {
        val change = RoomChange.VisibilityChanged(
            objectId = "mirror_1",
            objectType = ObjectType.MIRROR,
            isNowVisible = false
        )
        val description = change.getDescription()
        assertTrue(description.isNotEmpty())
        assertTrue(description.contains("faded") || description.contains("away"))
    }
    
    // RoomObject accessibility tests
    
    @Test
    fun `RoomObject accessibility description format is correct`() {
        val obj = RoomObject(
            id = "test_1",
            type = ObjectType.PLANT,
            positionX = 0.5f,
            positionY = 0.5f,
            color = ObjectColor.GREEN
        )
        val description = obj.getAccessibilityDescription()
        assertEquals("Green Plant", description)
    }
    
    @Test
    fun `All object types have valid accessibility descriptions`() {
        ObjectType.entries.forEach { type ->
            ObjectColor.entries.forEach { color ->
                val obj = RoomObject(
                    id = "test",
                    type = type,
                    positionX = 0.5f,
                    positionY = 0.5f,
                    color = color
                )
                val description = obj.getAccessibilityDescription()
                assertTrue(description.contains(type.displayName))
                assertTrue(description.contains(color.displayName))
            }
        }
    }
    
    // Multiple changes description tests
    
    @Test
    fun `Multiple changes each have unique descriptions`() {
        val changes = listOf(
            RoomChange.ObjectAdded("1", ObjectType.LAMP, ObjectColor.RED),
            RoomChange.ObjectMoved("2", ObjectType.BOOK, 0.0f, 0.0f, 0.5f, 0.5f),
            RoomChange.ColorChanged("3", ObjectType.VASE, ObjectColor.BLUE, ObjectColor.GREEN)
        )
        
        val descriptions = changes.map { it.getDescription() }
        assertEquals(3, descriptions.size)
        assertEquals(3, descriptions.distinct().size) // All unique
    }
}

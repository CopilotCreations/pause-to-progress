package com.echoesbetween.game.domain.usecase

import com.echoesbetween.game.domain.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for RoomMutationUseCase.
 */
class RoomMutationUseCaseTest {
    
    private lateinit var useCase: RoomMutationUseCase
    
    @Before
    fun setup() {
        useCase = RoomMutationUseCase()
    }
    
    // Room Generation Tests
    
    @Test
    fun `generateRoom creates room with correct level`() {
        val room = useCase.generateRoom(1, 12345L)
        assertEquals(1, room.id)
    }
    
    @Test
    fun `generateRoom creates room with objects`() {
        val room = useCase.generateRoom(1, 12345L)
        assertTrue(room.objects.isNotEmpty())
    }
    
    @Test
    fun `generateRoom increases object count with level`() {
        val room1 = useCase.generateRoom(1, 12345L)
        val room5 = useCase.generateRoom(5, 12345L)
        
        assertTrue(room5.objects.size >= room1.objects.size)
    }
    
    @Test
    fun `generateRoom respects maximum object count`() {
        val room = useCase.generateRoom(100, 12345L)
        assertTrue(room.objects.size <= 8)
    }
    
    @Test
    fun `generateRoom uses deterministic seed`() {
        val room1 = useCase.generateRoom(1, 12345L)
        val room2 = useCase.generateRoom(1, 12345L)
        
        assertEquals(room1.objects.size, room2.objects.size)
        assertEquals(room1.name, room2.name)
    }
    
    @Test
    fun `generateRoom different seeds produce different rooms`() {
        val room1 = useCase.generateRoom(1, 12345L)
        val room2 = useCase.generateRoom(1, 67890L)
        
        // At least one property should differ
        val sameObjects = room1.objects.map { it.type } == room2.objects.map { it.type }
        val sameColors = room1.objects.map { it.color } == room2.objects.map { it.color }
        assertFalse(sameObjects && sameColors)
    }
    
    @Test
    fun `generateRoom assigns unique object IDs`() {
        val room = useCase.generateRoom(1, 12345L)
        val ids = room.objects.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }
    
    @Test
    fun `generateRoom objects have valid positions`() {
        val room = useCase.generateRoom(1, 12345L)
        room.objects.forEach { obj ->
            assertTrue(obj.positionX >= 0f && obj.positionX <= 1f)
            assertTrue(obj.positionY >= 0f && obj.positionY <= 1f)
        }
    }
    
    @Test
    fun `generateRoom cycles through room types`() {
        val roomTypes = (0 until RoomType.entries.size).map { level ->
            useCase.generateRoom(level, 12345L).name
        }
        assertEquals(RoomType.entries.size, roomTypes.distinct().size)
    }
    
    // Room Mutation Tests
    
    @Test
    fun `mutateRoom returns mutated room`() {
        val originalRoom = useCase.generateRoom(1, 12345L)
        val (mutatedRoom, _) = useCase.mutateRoom(originalRoom, 1)
        
        assertNotNull(mutatedRoom)
    }
    
    @Test
    fun `mutateRoom returns list of changes`() {
        val room = useCase.generateRoom(1, 12345L)
        val (_, changes) = useCase.mutateRoom(room, 1)
        
        assertTrue(changes.isNotEmpty())
    }
    
    @Test
    fun `mutateRoom is deterministic with same seed`() {
        val room1 = useCase.generateRoom(1, 12345L)
        val room2 = useCase.generateRoom(1, 12345L)
        
        val (mutated1, changes1) = useCase.mutateRoom(room1, 1)
        val (mutated2, changes2) = useCase.mutateRoom(room2, 1)
        
        assertEquals(changes1.size, changes2.size)
    }
    
    @Test
    fun `mutateRoom preserves room ID`() {
        val originalRoom = useCase.generateRoom(5, 12345L)
        val (mutatedRoom, _) = useCase.mutateRoom(originalRoom, 5)
        
        assertEquals(originalRoom.id, mutatedRoom.id)
    }
    
    @Test
    fun `mutateRoom preserves room type`() {
        val originalRoom = useCase.generateRoom(1, 12345L)
        val (mutatedRoom, _) = useCase.mutateRoom(originalRoom, 1)
        
        assertEquals(originalRoom.name, mutatedRoom.name)
    }
    
    @Test
    fun `mutateRoom increases changes with level`() {
        val room = useCase.generateRoom(10, 12345L)
        val (_, changesLevel1) = useCase.mutateRoom(room, 1)
        val (_, changesLevel10) = useCase.mutateRoom(room, 10)
        
        assertTrue(changesLevel10.size >= changesLevel1.size)
    }
    
    // Change Types Tests
    
    @Test
    fun `ObjectMoved change has valid coordinates`() {
        val change = RoomChange.ObjectMoved(
            objectId = "test",
            objectType = ObjectType.LAMP,
            fromX = 0.2f,
            fromY = 0.3f,
            toX = 0.5f,
            toY = 0.6f
        )
        
        assertTrue(change.toX != change.fromX || change.toY != change.fromY)
    }
    
    @Test
    fun `ColorChanged change has different colors`() {
        val change = RoomChange.ColorChanged(
            objectId = "test",
            objectType = ObjectType.VASE,
            fromColor = ObjectColor.RED,
            toColor = ObjectColor.BLUE
        )
        
        assertNotEquals(change.fromColor, change.toColor)
    }
    
    @Test
    fun `RoomChange getDescription returns non-empty string`() {
        val changes = listOf(
            RoomChange.ObjectAdded("1", ObjectType.LAMP, ObjectColor.RED),
            RoomChange.ObjectRemoved("2", ObjectType.BOOK, ObjectColor.BLUE),
            RoomChange.ObjectMoved("3", ObjectType.CLOCK, 0.1f, 0.1f, 0.5f, 0.5f),
            RoomChange.ColorChanged("4", ObjectType.VASE, ObjectColor.GREEN, ObjectColor.YELLOW),
            RoomChange.RotationChanged("5", ObjectType.PHOTO, 0f, 90f),
            RoomChange.VisibilityChanged("6", ObjectType.CANDLE, false)
        )
        
        changes.forEach { change ->
            assertTrue(change.getDescription().isNotEmpty())
        }
    }
    
    // Guess Validation Tests
    
    @Test
    fun `validateGuess returns true for matching object`() {
        val changes = listOf(
            RoomChange.ObjectMoved("lamp_1", ObjectType.LAMP, 0.1f, 0.1f, 0.5f, 0.5f)
        )
        
        assertTrue(useCase.validateGuess("lamp moved", changes))
    }
    
    @Test
    fun `validateGuess returns true for partial match`() {
        val changes = listOf(
            RoomChange.ColorChanged("vase_1", ObjectType.VASE, ObjectColor.RED, ObjectColor.BLUE)
        )
        
        assertTrue(useCase.validateGuess("vase", changes))
    }
    
    @Test
    fun `validateGuess is case insensitive`() {
        val changes = listOf(
            RoomChange.ObjectAdded("book_1", ObjectType.BOOK, ObjectColor.GREEN)
        )
        
        assertTrue(useCase.validateGuess("BOOK", changes))
    }
    
    @Test
    fun `validateGuess returns false for non-matching guess`() {
        val changes = listOf(
            RoomChange.ObjectMoved("lamp_1", ObjectType.LAMP, 0.1f, 0.1f, 0.5f, 0.5f)
        )
        
        assertFalse(useCase.validateGuess("chair disappeared", changes))
    }
    
    @Test
    fun `validateObjectGuess returns true for correct object ID`() {
        val changes = listOf(
            RoomChange.ObjectMoved("obj_1", ObjectType.LAMP, 0.1f, 0.1f, 0.5f, 0.5f)
        )
        
        assertTrue(useCase.validateObjectGuess("obj_1", changes))
    }
    
    @Test
    fun `validateObjectGuess returns false for wrong object ID`() {
        val changes = listOf(
            RoomChange.ObjectMoved("obj_1", ObjectType.LAMP, 0.1f, 0.1f, 0.5f, 0.5f)
        )
        
        assertFalse(useCase.validateObjectGuess("obj_2", changes))
    }
    
    // Score Calculation Tests
    
    @Test
    fun `calculateScore returns positive score`() {
        val score = useCase.calculateScore(1, 1, 10000L)
        assertTrue(score > 0)
    }
    
    @Test
    fun `calculateScore increases with level`() {
        val score1 = useCase.calculateScore(1, 1, 10000L)
        val score5 = useCase.calculateScore(5, 1, 10000L)
        
        assertTrue(score5 > score1)
    }
    
    @Test
    fun `calculateScore decreases with attempts`() {
        val score1Attempt = useCase.calculateScore(1, 1, 10000L)
        val score5Attempts = useCase.calculateScore(1, 5, 10000L)
        
        assertTrue(score1Attempt > score5Attempts)
    }
    
    @Test
    fun `calculateScore gives speed bonus for quick completion`() {
        val quickScore = useCase.calculateScore(1, 1, 3000L)
        val slowScore = useCase.calculateScore(1, 1, 60000L)
        
        assertTrue(quickScore > slowScore)
    }
    
    @Test
    fun `calculateScore has minimum score`() {
        val score = useCase.calculateScore(1, 100, 100000L)
        assertTrue(score >= 10)
    }
}

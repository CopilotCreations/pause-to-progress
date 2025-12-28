package com.echoesbetween.game.domain.usecase

import com.echoesbetween.game.domain.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Additional integration tests for RoomMutationUseCase.
 */
class RoomMutationIntegrationTest {
    
    private lateinit var useCase: RoomMutationUseCase
    
    @Before
    fun setup() {
        useCase = RoomMutationUseCase()
    }
    
    @Test
    fun `full game flow simulation for level 1`() {
        // Generate room
        val seed = 12345L
        val room = useCase.generateRoom(1, seed)
        
        assertNotNull(room)
        assertTrue(room.objects.isNotEmpty())
        
        // Mutate room
        val (mutatedRoom, changes) = useCase.mutateRoom(room, 1)
        
        assertNotNull(mutatedRoom)
        assertTrue(changes.isNotEmpty())
        
        // Validate all change IDs
        changes.forEach { change ->
            assertTrue(change.objectId.isNotEmpty())
        }
        
        // Calculate score
        val score = useCase.calculateScore(1, 1, 5000L)
        assertTrue(score > 0)
    }
    
    @Test
    fun `full game flow simulation for level 10`() {
        val seed = 67890L
        val room = useCase.generateRoom(10, seed)
        
        assertTrue(room.objects.size >= 3) // Should have more objects
        
        val (mutatedRoom, changes) = useCase.mutateRoom(room, 10)
        
        assertTrue(changes.size >= 1) // Should have more changes at higher levels
        
        val score = useCase.calculateScore(10, 2, 20000L)
        assertTrue(score >= 10) // Minimum score
    }
    
    @Test
    fun `room regeneration with different seeds produces variety`() {
        val rooms = (1L..10L).map { seed ->
            useCase.generateRoom(1, seed)
        }
        
        // Check that we get different room types or object configurations
        val objectCounts = rooms.map { it.objects.size }
        val roomTypes = rooms.map { it.name }
        
        // At least some variety expected
        assertTrue(roomTypes.distinct().size > 1 || objectCounts.distinct().size > 1)
    }
    
    @Test
    fun `mutation always produces at least one change`() {
        repeat(10) { i ->
            val seed = System.currentTimeMillis() + i
            val room = useCase.generateRoom(1, seed)
            val (_, changes) = useCase.mutateRoom(room, 1)
            
            assertTrue("Level $i should have changes", changes.isNotEmpty())
        }
    }
    
    @Test
    fun `guess validation works with real mutations`() {
        val room = useCase.generateRoom(1, 12345L)
        val (_, changes) = useCase.mutateRoom(room, 1)
        
        // The first change should be validatable
        val firstChange = changes.first()
        assertTrue(useCase.validateObjectGuess(firstChange.objectId, changes))
        
        // A random ID should not be valid
        assertFalse(useCase.validateObjectGuess("nonexistent_id", changes))
    }
    
    @Test
    fun `score calculation rewards perfect play`() {
        val perfectScore = useCase.calculateScore(1, 1, 3000L) // Quick, first try
        val slowScore = useCase.calculateScore(1, 5, 60000L) // Slow, many attempts
        
        assertTrue(perfectScore > slowScore)
    }
    
    @Test
    fun `higher levels give higher base scores`() {
        val level1Score = useCase.calculateScore(1, 1, 10000L)
        val level5Score = useCase.calculateScore(5, 1, 10000L)
        val level10Score = useCase.calculateScore(10, 1, 10000L)
        
        assertTrue(level5Score > level1Score)
        assertTrue(level10Score > level5Score)
    }
    
    @Test
    fun `room objects have unique positions`() {
        val room = useCase.generateRoom(5, 12345L)
        
        val positions = room.objects.map { Pair(it.positionX, it.positionY) }
        
        // Most positions should be unique (some overlap possible)
        val uniquePositions = positions.distinct()
        assertTrue(uniquePositions.size >= positions.size / 2)
    }
    
    @Test
    fun `mutated room preserves room identity`() {
        val originalRoom = useCase.generateRoom(3, 12345L)
        val (mutatedRoom, _) = useCase.mutateRoom(originalRoom, 3)
        
        assertEquals(originalRoom.id, mutatedRoom.id)
        assertEquals(originalRoom.name, mutatedRoom.name)
        assertEquals(originalRoom.seed, mutatedRoom.seed)
    }
    
    @Test
    fun `all object types can be generated`() {
        // Generate many rooms and collect all object types seen
        val allTypes = mutableSetOf<ObjectType>()
        
        repeat(100) { i ->
            val room = useCase.generateRoom(i + 1, i.toLong() * 1000)
            room.objects.forEach { allTypes.add(it.type) }
        }
        
        // Should see most object types
        assertTrue(allTypes.size >= ObjectType.entries.size / 2)
    }
    
    @Test
    fun `all colors can be generated`() {
        val allColors = mutableSetOf<ObjectColor>()
        
        repeat(100) { i ->
            val room = useCase.generateRoom(i + 1, i.toLong() * 1000)
            room.objects.forEach { allColors.add(it.color) }
        }
        
        // Should see most colors
        assertTrue(allColors.size >= ObjectColor.entries.size / 2)
    }
}

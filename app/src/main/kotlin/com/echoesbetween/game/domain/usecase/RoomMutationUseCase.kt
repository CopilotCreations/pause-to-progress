package com.echoesbetween.game.domain.usecase

import com.echoesbetween.game.domain.model.*
import kotlin.random.Random

/**
 * Use case for generating room layouts and applying mutations.
 */
class RoomMutationUseCase {
    
    /**
     * Generates a room with objects based on level and seed.
     */
    fun generateRoom(level: Int, seed: Long): Room {
        val random = Random(seed)
        val roomType = RoomType.entries[level % RoomType.entries.size]
        val objectCount = minOf(3 + (level / 2), 8) // Start with 3, add 1 every 2 levels, max 8
        
        val objects = mutableListOf<RoomObject>()
        val usedPositions = mutableSetOf<Pair<Int, Int>>()
        
        repeat(objectCount) { index ->
            val position = generateUniquePosition(random, usedPositions)
            usedPositions.add(position)
            
            objects.add(
                RoomObject(
                    id = "obj_${level}_$index",
                    type = ObjectType.entries[random.nextInt(ObjectType.entries.size)],
                    positionX = position.first * 0.2f + 0.1f,
                    positionY = position.second * 0.2f + 0.1f,
                    color = ObjectColor.entries[random.nextInt(ObjectColor.entries.size)],
                    isVisible = true,
                    rotation = 0f,
                    scale = 1f
                )
            )
        }
        
        return Room(
            id = level,
            name = roomType,
            objects = objects,
            seed = seed
        )
    }
    
    /**
     * Applies a deterministic mutation to the room based on level and seed.
     * Returns the mutated room and the list of changes.
     */
    fun mutateRoom(room: Room, level: Int): Pair<Room, List<RoomChange>> {
        val random = Random(room.seed + level * 1000)
        val changes = mutableListOf<RoomChange>()
        val mutableObjects = room.objects.toMutableList()
        
        // Number of changes increases with level
        val numChanges = minOf(1 + (level / 3), 3)
        val changeTypes = selectChangeTypes(random, numChanges, mutableObjects.size)
        
        for (changeType in changeTypes) {
            when (changeType) {
                ChangeType.MOVE -> {
                    val obj = mutableObjects.randomOrNull(random) ?: continue
                    val newX = random.nextFloat() * 0.8f + 0.1f
                    val newY = random.nextFloat() * 0.8f + 0.1f
                    val change = RoomChange.ObjectMoved(
                        objectId = obj.id,
                        objectType = obj.type,
                        fromX = obj.positionX,
                        fromY = obj.positionY,
                        toX = newX,
                        toY = newY
                    )
                    changes.add(change)
                    val index = mutableObjects.indexOf(obj)
                    mutableObjects[index] = obj.copy(positionX = newX, positionY = newY)
                }
                
                ChangeType.COLOR -> {
                    val obj = mutableObjects.randomOrNull(random) ?: continue
                    val newColor = ObjectColor.entries.filter { it != obj.color }.random(random)
                    val change = RoomChange.ColorChanged(
                        objectId = obj.id,
                        objectType = obj.type,
                        fromColor = obj.color,
                        toColor = newColor
                    )
                    changes.add(change)
                    val index = mutableObjects.indexOf(obj)
                    mutableObjects[index] = obj.copy(color = newColor)
                }
                
                ChangeType.ROTATE -> {
                    val obj = mutableObjects.randomOrNull(random) ?: continue
                    val newRotation = listOf(45f, 90f, 135f, 180f, -45f, -90f).random(random)
                    val change = RoomChange.RotationChanged(
                        objectId = obj.id,
                        objectType = obj.type,
                        fromRotation = obj.rotation,
                        toRotation = newRotation
                    )
                    changes.add(change)
                    val index = mutableObjects.indexOf(obj)
                    mutableObjects[index] = obj.copy(rotation = newRotation)
                }
                
                ChangeType.VISIBILITY -> {
                    val obj = mutableObjects.filter { it.isVisible }.randomOrNull(random) ?: continue
                    val change = RoomChange.VisibilityChanged(
                        objectId = obj.id,
                        objectType = obj.type,
                        isNowVisible = false
                    )
                    changes.add(change)
                    val index = mutableObjects.indexOf(obj)
                    mutableObjects[index] = obj.copy(isVisible = false)
                }
                
                ChangeType.ADD -> {
                    val newId = "obj_added_${room.seed}_${mutableObjects.size}"
                    val newObj = RoomObject(
                        id = newId,
                        type = ObjectType.entries.random(random),
                        positionX = random.nextFloat() * 0.8f + 0.1f,
                        positionY = random.nextFloat() * 0.8f + 0.1f,
                        color = ObjectColor.entries.random(random)
                    )
                    val change = RoomChange.ObjectAdded(
                        objectId = newId,
                        objectType = newObj.type,
                        color = newObj.color
                    )
                    changes.add(change)
                    mutableObjects.add(newObj)
                }
                
                ChangeType.REMOVE -> {
                    if (mutableObjects.isNotEmpty()) {
                        val obj = mutableObjects.random(random)
                        val change = RoomChange.ObjectRemoved(
                            objectId = obj.id,
                            objectType = obj.type,
                            color = obj.color
                        )
                        changes.add(change)
                        mutableObjects.remove(obj)
                    }
                }
            }
        }
        
        val mutatedRoom = room.copy(objects = mutableObjects)
        return Pair(mutatedRoom, changes)
    }
    
    /**
     * Compares player's guess with actual changes.
     */
    fun validateGuess(guess: String, changes: List<RoomChange>): Boolean {
        val normalizedGuess = guess.lowercase().trim()
        return changes.any { change ->
            val description = change.getDescription().lowercase()
            normalizedGuess in description || 
            change.objectId.lowercase() in normalizedGuess ||
            getChangeKeywords(change).any { it in normalizedGuess }
        }
    }
    
    /**
     * Checks if the player correctly identified the changed object.
     */
    fun validateObjectGuess(objectId: String, changes: List<RoomChange>): Boolean {
        return changes.any { it.objectId == objectId }
    }
    
    /**
     * Calculates score based on level, attempts, and pause duration.
     */
    fun calculateScore(level: Int, attempts: Int, pauseDurationMs: Long): Int {
        val baseScore = 100 * level
        val attemptPenalty = maxOf(0, (attempts - 1) * 10)
        val speedBonus = when {
            pauseDurationMs < 5000 -> 50
            pauseDurationMs < 15000 -> 25
            pauseDurationMs < 30000 -> 10
            else -> 0
        }
        return maxOf(10, baseScore - attemptPenalty + speedBonus)
    }
    
    private fun generateUniquePosition(
        random: Random, 
        usedPositions: Set<Pair<Int, Int>>
    ): Pair<Int, Int> {
        var attempts = 0
        while (attempts < 100) {
            val x = random.nextInt(4)
            val y = random.nextInt(4)
            if (Pair(x, y) !in usedPositions) {
                return Pair(x, y)
            }
            attempts++
        }
        // Fallback
        return Pair(random.nextInt(4), random.nextInt(4))
    }
    
    private fun selectChangeTypes(
        random: Random, 
        count: Int, 
        objectCount: Int
    ): List<ChangeType> {
        val availableTypes = if (objectCount > 0) {
            ChangeType.entries.toList()
        } else {
            listOf(ChangeType.ADD)
        }
        return (1..count).map { availableTypes.random(random) }
    }
    
    private fun getChangeKeywords(change: RoomChange): List<String> {
        return when (change) {
            is RoomChange.ObjectAdded -> listOf("added", "appeared", "new", change.objectType.displayName.lowercase())
            is RoomChange.ObjectRemoved -> listOf("removed", "gone", "disappeared", change.objectType.displayName.lowercase())
            is RoomChange.ObjectMoved -> listOf("moved", "position", change.objectType.displayName.lowercase())
            is RoomChange.ColorChanged -> listOf("color", change.fromColor.displayName.lowercase(), change.toColor.displayName.lowercase())
            is RoomChange.RotationChanged -> listOf("rotated", "turned", change.objectType.displayName.lowercase())
            is RoomChange.VisibilityChanged -> listOf("visible", "hidden", "faded", change.objectType.displayName.lowercase())
        }
    }
    
    private fun <T> List<T>.randomOrNull(random: Random): T? {
        return if (isEmpty()) null else this[random.nextInt(size)]
    }
}

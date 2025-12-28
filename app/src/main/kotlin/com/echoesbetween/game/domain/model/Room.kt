package com.echoesbetween.game.domain.model

/**
 * Represents a room (level) in the game.
 */
data class Room(
    val id: Int,
    val name: RoomType,
    val objects: List<RoomObject>,
    val seed: Long = System.currentTimeMillis()
)

enum class RoomType(val displayName: String, val backgroundColor: Long) {
    LIVING_ROOM("Living Room", 0xFF1A1A2E),
    KITCHEN("Kitchen", 0xFF1E2A3A),
    BEDROOM("Bedroom", 0xFF2A1A2E),
    STUDY("Study", 0xFF1A2A1E),
    GARDEN("Garden", 0xFF1A2E1A),
    ATTIC("Attic", 0xFF2E2A1A),
    BASEMENT("Basement", 0xFF1A1A1A),
    LIBRARY("Library", 0xFF2A1E2A)
}

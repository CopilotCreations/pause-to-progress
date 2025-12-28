package com.echoesbetween.game.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.echoesbetween.game.domain.model.GamePhase
import com.echoesbetween.game.domain.model.ObjectColor
import com.echoesbetween.game.domain.model.ObjectType
import com.echoesbetween.game.domain.model.RoomType

/**
 * Database entity representing a saved game state.
 */
@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey
    val id: Int = 1, // Single save slot
    val currentLevel: Int,
    val attempts: Int,
    val isLevelComplete: Boolean,
    val hasPausedOnce: Boolean,
    val totalScore: Int,
    val pauseDurationMs: Long,
    val gamePhase: String,
    val pauseTimestamp: Long = 0L
)

/**
 * Database entity representing a room object.
 */
@Entity(tableName = "room_objects", primaryKeys = ["objectId", "roomStateType"])
data class RoomObjectEntity(
    val objectId: String,
    val roomStateType: String, // "before" or "after"
    val gameStateId: Int = 1,
    val type: String,
    val positionX: Float,
    val positionY: Float,
    val color: String,
    val isVisible: Boolean,
    val rotation: Float,
    val scale: Float
)

/**
 * Database entity representing the current room.
 */
@Entity(tableName = "current_room")
data class CurrentRoomEntity(
    @PrimaryKey
    val id: Int = 1,
    val roomId: Int,
    val roomType: String,
    val seed: Long
)

/**
 * Database entity for player progress.
 */
@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey
    val id: Int = 1,
    val highestLevel: Int = 1,
    val totalScore: Int = 0,
    val totalAttempts: Int = 0,
    val levelsCompleted: Int = 0,
    val totalPlayTimeMs: Long = 0L
)

/**
 * Database entity for game settings.
 */
@Entity(tableName = "game_settings")
data class GameSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val reduceMotion: Boolean = false,
    val hapticFeedback: Boolean = true,
    val soundEnabled: Boolean = true,
    val showChangeHints: Boolean = false
)

/**
 * Type converters for Room database.
 */
class Converters {
    @TypeConverter
    fun fromGamePhase(phase: GamePhase): String = phase.name
    
    @TypeConverter
    fun toGamePhase(value: String): GamePhase = GamePhase.valueOf(value)
    
    @TypeConverter
    fun fromObjectType(type: ObjectType): String = type.name
    
    @TypeConverter
    fun toObjectType(value: String): ObjectType = ObjectType.valueOf(value)
    
    @TypeConverter
    fun fromObjectColor(color: ObjectColor): String = color.name
    
    @TypeConverter
    fun toObjectColor(value: String): ObjectColor = ObjectColor.valueOf(value)
    
    @TypeConverter
    fun fromRoomType(type: RoomType): String = type.name
    
    @TypeConverter
    fun toRoomType(value: String): RoomType = RoomType.valueOf(value)
}

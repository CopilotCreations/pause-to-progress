package com.echoesbetween.game.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO for game state operations.
 */
@Dao
interface GameStateDao {
    @Query("SELECT * FROM game_state WHERE id = 1")
    suspend fun getGameState(): GameStateEntity?
    
    @Query("SELECT * FROM game_state WHERE id = 1")
    fun observeGameState(): Flow<GameStateEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGameState(state: GameStateEntity)
    
    @Query("DELETE FROM game_state")
    suspend fun clearGameState()
    
    @Query("UPDATE game_state SET gamePhase = :phase WHERE id = 1")
    suspend fun updateGamePhase(phase: String)
    
    @Query("UPDATE game_state SET pauseTimestamp = :timestamp WHERE id = 1")
    suspend fun updatePauseTimestamp(timestamp: Long)
    
    @Query("UPDATE game_state SET hasPausedOnce = 1 WHERE id = 1")
    suspend fun markAsPaused()
}

/**
 * DAO for room object operations.
 */
@Dao
interface RoomObjectDao {
    @Query("SELECT * FROM room_objects WHERE roomStateType = :stateType AND gameStateId = 1")
    suspend fun getObjectsByStateType(stateType: String): List<RoomObjectEntity>
    
    @Query("SELECT * FROM room_objects WHERE roomStateType = 'before' AND gameStateId = 1")
    fun observeBeforeObjects(): Flow<List<RoomObjectEntity>>
    
    @Query("SELECT * FROM room_objects WHERE roomStateType = 'after' AND gameStateId = 1")
    fun observeAfterObjects(): Flow<List<RoomObjectEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObjects(objects: List<RoomObjectEntity>)
    
    @Query("DELETE FROM room_objects WHERE roomStateType = :stateType AND gameStateId = 1")
    suspend fun clearObjectsByStateType(stateType: String)
    
    @Query("DELETE FROM room_objects WHERE gameStateId = 1")
    suspend fun clearAllObjects()
    
    @Transaction
    suspend fun replaceObjects(stateType: String, objects: List<RoomObjectEntity>) {
        clearObjectsByStateType(stateType)
        insertObjects(objects)
    }
}

/**
 * DAO for current room operations.
 */
@Dao
interface CurrentRoomDao {
    @Query("SELECT * FROM current_room WHERE id = 1")
    suspend fun getCurrentRoom(): CurrentRoomEntity?
    
    @Query("SELECT * FROM current_room WHERE id = 1")
    fun observeCurrentRoom(): Flow<CurrentRoomEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCurrentRoom(room: CurrentRoomEntity)
    
    @Query("DELETE FROM current_room")
    suspend fun clearCurrentRoom()
}

/**
 * DAO for player progress operations.
 */
@Dao
interface PlayerProgressDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgress(): PlayerProgressEntity?
    
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: PlayerProgressEntity)
    
    @Query("UPDATE player_progress SET highestLevel = :level WHERE id = 1 AND highestLevel < :level")
    suspend fun updateHighestLevel(level: Int)
    
    @Query("UPDATE player_progress SET totalScore = totalScore + :score WHERE id = 1")
    suspend fun addScore(score: Int)
    
    @Query("UPDATE player_progress SET levelsCompleted = levelsCompleted + 1 WHERE id = 1")
    suspend fun incrementLevelsCompleted()
}

/**
 * DAO for game settings operations.
 */
@Dao
interface GameSettingsDao {
    @Query("SELECT * FROM game_settings WHERE id = 1")
    suspend fun getSettings(): GameSettingsEntity?
    
    @Query("SELECT * FROM game_settings WHERE id = 1")
    fun observeSettings(): Flow<GameSettingsEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: GameSettingsEntity)
    
    @Query("UPDATE game_settings SET reduceMotion = :value WHERE id = 1")
    suspend fun updateReduceMotion(value: Boolean)
    
    @Query("UPDATE game_settings SET hapticFeedback = :value WHERE id = 1")
    suspend fun updateHapticFeedback(value: Boolean)
    
    @Query("UPDATE game_settings SET soundEnabled = :value WHERE id = 1")
    suspend fun updateSoundEnabled(value: Boolean)
}

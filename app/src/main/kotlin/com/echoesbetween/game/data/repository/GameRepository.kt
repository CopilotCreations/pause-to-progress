package com.echoesbetween.game.data.repository

import com.echoesbetween.game.data.local.*
import com.echoesbetween.game.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository for managing game data persistence.
 */
class GameRepository(
    private val gameStateDao: GameStateDao,
    private val roomObjectDao: RoomObjectDao,
    private val currentRoomDao: CurrentRoomDao,
    private val playerProgressDao: PlayerProgressDao,
    private val gameSettingsDao: GameSettingsDao
) {
    
    // Game State Operations
    suspend fun saveGameState(state: GameState, room: Room?) {
        val entity = GameStateEntity(
            id = 1,
            currentLevel = state.currentLevel,
            attempts = state.attempts,
            isLevelComplete = state.isLevelComplete,
            hasPausedOnce = state.hasPausedOnce,
            totalScore = state.totalScore,
            pauseDurationMs = state.pauseDurationMs,
            gamePhase = state.gamePhase.name
        )
        gameStateDao.saveGameState(entity)
        
        room?.let {
            currentRoomDao.saveCurrentRoom(
                CurrentRoomEntity(
                    roomId = it.id,
                    roomType = it.name.name,
                    seed = it.seed
                )
            )
        }
    }
    
    suspend fun getGameState(): GameState? {
        val entity = gameStateDao.getGameState() ?: return null
        return GameState(
            currentLevel = entity.currentLevel,
            attempts = entity.attempts,
            isLevelComplete = entity.isLevelComplete,
            hasPausedOnce = entity.hasPausedOnce,
            totalScore = entity.totalScore,
            pauseDurationMs = entity.pauseDurationMs,
            gamePhase = GamePhase.valueOf(entity.gamePhase)
        )
    }
    
    fun observeGameState(): Flow<GameState?> {
        return gameStateDao.observeGameState().map { entity ->
            entity?.let {
                GameState(
                    currentLevel = it.currentLevel,
                    attempts = it.attempts,
                    isLevelComplete = it.isLevelComplete,
                    hasPausedOnce = it.hasPausedOnce,
                    totalScore = it.totalScore,
                    pauseDurationMs = it.pauseDurationMs,
                    gamePhase = GamePhase.valueOf(it.gamePhase)
                )
            }
        }
    }
    
    suspend fun updateGamePhase(phase: GamePhase) {
        gameStateDao.updateGamePhase(phase.name)
    }
    
    suspend fun markAsPaused(timestamp: Long) {
        gameStateDao.markAsPaused()
        gameStateDao.updatePauseTimestamp(timestamp)
    }
    
    suspend fun getPauseTimestamp(): Long {
        return gameStateDao.getGameState()?.pauseTimestamp ?: 0L
    }
    
    suspend fun clearGameState() {
        gameStateDao.clearGameState()
        roomObjectDao.clearAllObjects()
        currentRoomDao.clearCurrentRoom()
    }
    
    // Room Object Operations
    suspend fun saveRoomObjects(objects: List<RoomObject>, stateType: String) {
        val entities = objects.map { obj ->
            RoomObjectEntity(
                objectId = obj.id,
                roomStateType = stateType,
                type = obj.type.name,
                positionX = obj.positionX,
                positionY = obj.positionY,
                color = obj.color.name,
                isVisible = obj.isVisible,
                rotation = obj.rotation,
                scale = obj.scale
            )
        }
        roomObjectDao.replaceObjects(stateType, entities)
    }
    
    suspend fun getRoomObjects(stateType: String): List<RoomObject> {
        return roomObjectDao.getObjectsByStateType(stateType).map { entity ->
            RoomObject(
                id = entity.objectId,
                type = ObjectType.valueOf(entity.type),
                positionX = entity.positionX,
                positionY = entity.positionY,
                color = ObjectColor.valueOf(entity.color),
                isVisible = entity.isVisible,
                rotation = entity.rotation,
                scale = entity.scale
            )
        }
    }
    
    fun observeBeforeObjects(): Flow<List<RoomObject>> {
        return roomObjectDao.observeBeforeObjects().map { entities ->
            entities.map { entity ->
                RoomObject(
                    id = entity.objectId,
                    type = ObjectType.valueOf(entity.type),
                    positionX = entity.positionX,
                    positionY = entity.positionY,
                    color = ObjectColor.valueOf(entity.color),
                    isVisible = entity.isVisible,
                    rotation = entity.rotation,
                    scale = entity.scale
                )
            }
        }
    }
    
    // Current Room Operations
    suspend fun getCurrentRoom(): Room? {
        val entity = currentRoomDao.getCurrentRoom() ?: return null
        val objects = getRoomObjects("before")
        return Room(
            id = entity.roomId,
            name = RoomType.valueOf(entity.roomType),
            objects = objects,
            seed = entity.seed
        )
    }
    
    // Player Progress Operations
    suspend fun getPlayerProgress(): PlayerProgress {
        val entity = playerProgressDao.getProgress()
        return entity?.let {
            PlayerProgress(
                highestLevel = it.highestLevel,
                totalScore = it.totalScore,
                totalAttempts = it.totalAttempts,
                levelsCompleted = it.levelsCompleted,
                totalPlayTimeMs = it.totalPlayTimeMs
            )
        } ?: PlayerProgress()
    }
    
    suspend fun savePlayerProgress(progress: PlayerProgress) {
        playerProgressDao.saveProgress(
            PlayerProgressEntity(
                highestLevel = progress.highestLevel,
                totalScore = progress.totalScore,
                totalAttempts = progress.totalAttempts,
                levelsCompleted = progress.levelsCompleted,
                totalPlayTimeMs = progress.totalPlayTimeMs
            )
        )
    }
    
    fun observePlayerProgress(): Flow<PlayerProgress> {
        return playerProgressDao.observeProgress().map { entity ->
            entity?.let {
                PlayerProgress(
                    highestLevel = it.highestLevel,
                    totalScore = it.totalScore,
                    totalAttempts = it.totalAttempts,
                    levelsCompleted = it.levelsCompleted,
                    totalPlayTimeMs = it.totalPlayTimeMs
                )
            } ?: PlayerProgress()
        }
    }
    
    suspend fun updateHighestLevel(level: Int) {
        playerProgressDao.updateHighestLevel(level)
    }
    
    suspend fun addScore(score: Int) {
        playerProgressDao.addScore(score)
    }
    
    suspend fun incrementLevelsCompleted() {
        playerProgressDao.incrementLevelsCompleted()
    }
    
    // Game Settings Operations
    suspend fun getGameSettings(): GameSettings {
        val entity = gameSettingsDao.getSettings()
        return entity?.let {
            GameSettings(
                reduceMotion = it.reduceMotion,
                hapticFeedback = it.hapticFeedback,
                soundEnabled = it.soundEnabled,
                showChangeHints = it.showChangeHints
            )
        } ?: GameSettings()
    }
    
    suspend fun saveGameSettings(settings: GameSettings) {
        gameSettingsDao.saveSettings(
            GameSettingsEntity(
                reduceMotion = settings.reduceMotion,
                hapticFeedback = settings.hapticFeedback,
                soundEnabled = settings.soundEnabled,
                showChangeHints = settings.showChangeHints
            )
        )
    }
    
    fun observeGameSettings(): Flow<GameSettings> {
        return gameSettingsDao.observeSettings().map { entity ->
            entity?.let {
                GameSettings(
                    reduceMotion = it.reduceMotion,
                    hapticFeedback = it.hapticFeedback,
                    soundEnabled = it.soundEnabled,
                    showChangeHints = it.showChangeHints
                )
            } ?: GameSettings()
        }
    }
    
    suspend fun updateReduceMotion(value: Boolean) {
        gameSettingsDao.updateReduceMotion(value)
    }
    
    suspend fun updateHapticFeedback(value: Boolean) {
        gameSettingsDao.updateHapticFeedback(value)
    }
    
    suspend fun updateSoundEnabled(value: Boolean) {
        gameSettingsDao.updateSoundEnabled(value)
    }
}

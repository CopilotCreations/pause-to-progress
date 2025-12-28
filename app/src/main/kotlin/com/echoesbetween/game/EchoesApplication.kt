package com.echoesbetween.game

import android.app.Application
import com.echoesbetween.game.accessibility.AccessibilityManager
import com.echoesbetween.game.ads.AdManager
import com.echoesbetween.game.data.local.GameDatabase
import com.echoesbetween.game.data.repository.GameRepository
import com.echoesbetween.game.domain.usecase.RoomMutationUseCase
import com.echoesbetween.game.lifecycle.GameLifecycleObserver

/**
 * Application class for Echoes Between Notifications.
 * Initializes core dependencies and registers lifecycle observers.
 */
class EchoesApplication : Application() {
    
    lateinit var database: GameDatabase
        private set
    
    lateinit var repository: GameRepository
        private set
    
    lateinit var roomMutationUseCase: RoomMutationUseCase
        private set
    
    lateinit var lifecycleObserver: GameLifecycleObserver
        private set
    
    lateinit var adManager: AdManager
        private set
    
    lateinit var accessibilityManager: AccessibilityManager
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize database
        database = GameDatabase.getInstance(this)
        
        // Initialize repository
        repository = GameRepository(
            gameStateDao = database.gameStateDao(),
            roomObjectDao = database.roomObjectDao(),
            currentRoomDao = database.currentRoomDao(),
            playerProgressDao = database.playerProgressDao(),
            gameSettingsDao = database.gameSettingsDao()
        )
        
        // Initialize use cases
        roomMutationUseCase = RoomMutationUseCase()
        
        // Initialize lifecycle observer
        lifecycleObserver = GameLifecycleObserver()
        lifecycleObserver.register()
        
        // Initialize ad manager
        adManager = AdManager(this)
        adManager.initialize()
        
        // Initialize accessibility manager
        accessibilityManager = AccessibilityManager(this)
    }
    
    override fun onTerminate() {
        super.onTerminate()
        lifecycleObserver.unregister()
    }
}

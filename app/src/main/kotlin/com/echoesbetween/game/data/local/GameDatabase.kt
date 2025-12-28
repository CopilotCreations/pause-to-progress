package com.echoesbetween.game.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room database for the Echoes Between Notifications game.
 */
@Database(
    entities = [
        GameStateEntity::class,
        RoomObjectEntity::class,
        CurrentRoomEntity::class,
        PlayerProgressEntity::class,
        GameSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {
    
    abstract fun gameStateDao(): GameStateDao
    abstract fun roomObjectDao(): RoomObjectDao
    abstract fun currentRoomDao(): CurrentRoomDao
    abstract fun playerProgressDao(): PlayerProgressDao
    abstract fun gameSettingsDao(): GameSettingsDao
    
    companion object {
        private const val DATABASE_NAME = "echoes_game_db"
        
        @Volatile
        private var INSTANCE: GameDatabase? = null
        
        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }
        
        private fun buildDatabase(context: Context): GameDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                GameDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
        }
        
        /**
         * For testing purposes only.
         */
        fun createInMemoryDatabase(context: Context): GameDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                GameDatabase::class.java
            )
                .allowMainThreadQueries()
                .build()
        }
    }
}

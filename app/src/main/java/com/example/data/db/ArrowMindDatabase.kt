package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LevelRecordEntity::class,
        OwnedItemEntity::class,
        AchievementRecordEntity::class,
        DailyRecordEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ArrowMindDatabase : RoomDatabase() {
    abstract fun levelRecordDao(): LevelRecordDao
    abstract fun ownedItemDao(): OwnedItemDao
    abstract fun achievementRecordDao(): AchievementRecordDao
    abstract fun dailyRecordDao(): DailyRecordDao

    companion object {
        @Volatile
        private var instance: ArrowMindDatabase? = null

        fun getInstance(context: Context): ArrowMindDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArrowMindDatabase::class.java,
                    "arrowmind_puzzle.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}

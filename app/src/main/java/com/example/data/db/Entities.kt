package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_records")
data class LevelRecordEntity(
    @PrimaryKey val levelId: Int,
    val worldId: Int,
    val completed: Boolean = false,
    val bestStars: Int = 0,
    val bestMistakes: Int = Int.MAX_VALUE,
    val timesCleared: Int = 0,
    val completedAtMs: Long = 0L,
)

@Entity(tableName = "owned_items")
data class OwnedItemEntity(
    @PrimaryKey val itemId: String,
    val category: String,
    val unlockedAtMs: Long,
)

@Entity(tableName = "achievement_records")
data class AchievementRecordEntity(
    @PrimaryKey val achievementId: String,
    val progress: Int = 0,
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val unlockedAtMs: Long = 0L,
)

@Entity(tableName = "daily_records")
data class DailyRecordEntity(
    @PrimaryKey val dateKey: String,
    val completed: Boolean = false,
    val stars: Int = 0,
    val mistakes: Int = 0,
    val completedAtMs: Long = 0L,
)

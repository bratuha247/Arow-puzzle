package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelRecordDao {
    @Query("SELECT * FROM level_records ORDER BY levelId ASC")
    fun observeAll(): Flow<List<LevelRecordEntity>>

    @Query("SELECT * FROM level_records WHERE levelId = :levelId LIMIT 1")
    suspend fun getById(levelId: Int): LevelRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: LevelRecordEntity)

    @Query("DELETE FROM level_records")
    suspend fun clearAll()
}

@Dao
interface OwnedItemDao {
    @Query("SELECT * FROM owned_items")
    fun observeAll(): Flow<List<OwnedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: OwnedItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<OwnedItemEntity>)

    @Query("DELETE FROM owned_items")
    suspend fun clearAll()
}

@Dao
interface AchievementRecordDao {
    @Query("SELECT * FROM achievement_records")
    fun observeAll(): Flow<List<AchievementRecordEntity>>

    @Query("SELECT * FROM achievement_records WHERE achievementId = :id LIMIT 1")
    suspend fun getById(id: String): AchievementRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: AchievementRecordEntity)

    @Query("DELETE FROM achievement_records")
    suspend fun clearAll()
}

@Dao
interface DailyRecordDao {
    @Query("SELECT * FROM daily_records ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DailyRecordEntity>>

    @Query("SELECT * FROM daily_records WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDate(dateKey: String): DailyRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: DailyRecordEntity)

    @Query("DELETE FROM daily_records")
    suspend fun clearAll()
}

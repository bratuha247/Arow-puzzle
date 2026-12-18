package com.example.data.repository

import com.example.data.db.AchievementRecordEntity
import com.example.data.db.ArrowMindDatabase
import com.example.data.db.DailyRecordEntity
import com.example.data.db.LevelRecordEntity
import com.example.data.db.OwnedItemEntity
import com.example.data.prefs.GamePreferences
import com.example.data.prefs.PlayerPrefsData
import com.example.domain.AchievementCatalog
import com.example.domain.AchievementDef
import com.example.domain.CosmeticCategory
import com.example.domain.LevelData
import com.example.domain.LivesManager
import com.example.domain.PlayerStatsSnapshot
import com.example.domain.ShopCatalog
import com.example.domain.ShopItem
import com.example.engine.LevelRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class GameRepository(
    private val db: ArrowMindDatabase,
    val prefs: GamePreferences,
    val levelRepository: LevelRepository,
) {
    val prefsFlow: Flow<PlayerPrefsData> = prefs.prefsFlow
    val levelRecordsFlow: Flow<List<LevelRecordEntity>> = db.levelRecordDao().observeAll()
    val ownedItemsFlow: Flow<List<OwnedItemEntity>> = db.ownedItemDao().observeAll()
    val achievementRecordsFlow: Flow<List<AchievementRecordEntity>> = db.achievementRecordDao().observeAll()
    val dailyRecordsFlow: Flow<List<DailyRecordEntity>> = db.dailyRecordDao().observeAll()

    suspend fun ensureDefaultCosmeticsOwned() {
        val now = System.currentTimeMillis()
        val defaults = ShopCatalog.defaultIds.mapNotNull { id ->
            ShopCatalog.byId(id)?.let { item ->
                OwnedItemEntity(itemId = item.id, category = item.category.name, unlockedAtMs = now)
            }
        }
        db.ownedItemDao().insertAll(defaults)
    }

    suspend fun getAllLevels(): List<LevelData> = levelRepository.getAllLevels()
    suspend fun getLevel(levelId: Int): LevelData = levelRepository.getLevel(levelId)
    fun getDailyLevel(dateKey: String): LevelData = levelRepository.getDailyLevel(dateKey)

    suspend fun saveLevelComplete(
        level: LevelData,
        stars: Int,
        mistakes: Int,
        rewardCoins: Int,
    ) {
        val dao = db.levelRecordDao()
        val existing = dao.getById(level.id)
        val bestStars = maxOf(existing?.bestStars ?: 0, stars)
        val bestMistakes = minOf(existing?.bestMistakes ?: Int.MAX_VALUE, mistakes)
        dao.upsert(
            LevelRecordEntity(
                levelId = level.id,
                worldId = level.worldId,
                completed = true,
                bestStars = bestStars,
                bestMistakes = bestMistakes,
                timesCleared = (existing?.timesCleared ?: 0) + 1,
                completedAtMs = System.currentTimeMillis(),
            ),
        )
        prefs.addCoins(rewardCoins)
        prefs.recordLevelCleared(level.id)
    }

    suspend fun saveDailyComplete(
        dateKey: String,
        stars: Int,
        mistakes: Int,
        rewardCoins: Int,
        previousLastDailyDate: String,
        previousStreak: Int,
    ) {
        val existing = db.dailyRecordDao().getByDate(dateKey)
        if (existing?.completed == true) {
            // Replaying today's challenge gives small bonus only, does not increment streak twice
            prefs.addCoins(25)
            return
        }
        db.dailyRecordDao().upsert(
            DailyRecordEntity(
                dateKey = dateKey,
                completed = true,
                stars = maxOf(existing?.stars ?: 0, stars),
                mistakes = mistakes,
                completedAtMs = System.currentTimeMillis(),
            ),
        )
        val newStreak = if (previousLastDailyDate == yesterdayKey(dateKey)) {
            previousStreak + 1
        } else {
            1
        }
        prefs.recordDailyCompleted(dateKey, newStreak)
        prefs.addCoins(rewardCoins)
    }

    suspend fun purchaseAndEquipItem(item: ShopItem): Boolean {
        val spent = prefs.spendCoins(item.price)
        if (!spent) return false
        db.ownedItemDao().insert(
            OwnedItemEntity(
                itemId = item.id,
                category = item.category.name,
                unlockedAtMs = System.currentTimeMillis(),
            ),
        )
        prefs.equipItem(item.category, item.id)
        return true
    }

    suspend fun equipItem(category: CosmeticCategory, itemId: String) {
        prefs.equipItem(category, itemId)
    }

    suspend fun syncAchievements(
        stats: PlayerStatsSnapshot,
        existingMap: Map<String, AchievementRecordEntity>,
    ): List<AchievementDef> {
        val newlyUnlocked = ArrayList<AchievementDef>()
        val dao = db.achievementRecordDao()
        val now = System.currentTimeMillis()
        for (def in AchievementCatalog.all) {
            val progress = AchievementCatalog.progressFor(def, stats)
            val prev = existingMap[def.id]
            val unlocked = (prev?.unlocked == true) || progress >= def.target
            val justUnlocked = (prev?.unlocked != true) && unlocked
            if (prev == null || prev.progress != progress || prev.unlocked != unlocked) {
                dao.upsert(
                    AchievementRecordEntity(
                        achievementId = def.id,
                        progress = progress,
                        unlocked = unlocked,
                        claimed = prev?.claimed ?: false,
                        unlockedAtMs = if (justUnlocked) now else (prev?.unlockedAtMs ?: 0L),
                    ),
                )
            }
            if (justUnlocked) newlyUnlocked.add(def)
        }
        return newlyUnlocked
    }

    suspend fun claimAchievement(def: AchievementDef): Boolean {
        val dao = db.achievementRecordDao()
        val rec = dao.getById(def.id) ?: return false
        if (!rec.unlocked || rec.claimed) return false
        dao.upsert(rec.copy(claimed = true))
        prefs.addCoins(def.coinReward)
        return true
    }

    suspend fun updateLivesSnapshot(snapshot: LivesManager.RegenSnapshot) {
        prefs.updateLivesSnapshot(snapshot)
    }

    suspend fun resetAllProgress() {
        db.levelRecordDao().clearAll()
        db.ownedItemDao().clearAll()
        db.achievementRecordDao().clearAll()
        db.dailyRecordDao().clearAll()
        prefs.resetAll()
        ensureDefaultCosmeticsOwned()
    }

    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)

    companion object {
        fun todayDateKey(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Calendar.getInstance().time)
        }

        fun yesterdayKey(todayKey: String): String {
            return try {
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date = fmt.parse(todayKey) ?: return ""
                val cal = Calendar.getInstance().apply {
                    time = date
                    add(Calendar.DAY_OF_YEAR, -1)
                }
                fmt.format(cal.time)
            } catch (_: Throwable) {
                ""
            }
        }
    }
}

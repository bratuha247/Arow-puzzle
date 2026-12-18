package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CosmeticCategory
import com.example.domain.LivesManager
import com.example.domain.ShopCatalog
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "arrowmind_prefs")

data class PlayerPrefsData(
    val playerName: String = "Pathfinder",
    val avatarIndex: Int = 0,
    val currentLevel: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val coins: Int = 150,
    val coinsEarnedTotal: Int = 150,
    val hintsOwned: Int = 3,
    val hintsUsedTotal: Int = 0,
    val totalArrowsCleared: Int = 0,
    val maxCombo: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyDate: String = "",
    val lastLoginRewardDate: String = "",
    val loginStreak: Int = 0,
    val completedForInterstitial: Int = 0,
    val lives: Int = LivesManager.MAX_LIVES,
    val lastRegenWallMs: Long = 0L,
    val lastRegenElapsedMs: Long = 0L,
    val lastMaxWallMs: Long = 0L,
    val equippedArrowSkin: String = ShopCatalog.DEFAULT_ARROW_SKIN,
    val equippedBoardTheme: String = ShopCatalog.DEFAULT_BOARD_THEME,
    val equippedBackground: String = ShopCatalog.DEFAULT_BACKGROUND,
    val equippedParticle: String = ShopCatalog.DEFAULT_PARTICLE,
    val equippedFx: String = ShopCatalog.DEFAULT_FX,
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.45f,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageCode: String = "en",
) {
    fun equippedId(category: CosmeticCategory): String = when (category) {
        CosmeticCategory.ARROW_SKIN -> equippedArrowSkin
        CosmeticCategory.BOARD_THEME -> equippedBoardTheme
        CosmeticCategory.BACKGROUND -> equippedBackground
        CosmeticCategory.PARTICLE_EFFECT -> equippedParticle
        CosmeticCategory.SPECIAL_FX -> equippedFx
    }
}

class GamePreferences(private val context: Context) {
    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val AVATAR_INDEX = intPreferencesKey("avatar_index")
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked")
        val COINS = intPreferencesKey("coins")
        val COINS_EARNED_TOTAL = intPreferencesKey("coins_earned_total")
        val HINTS_OWNED = intPreferencesKey("hints_owned")
        val HINTS_USED_TOTAL = intPreferencesKey("hints_used_total")
        val TOTAL_ARROWS_CLEARED = intPreferencesKey("total_arrows_cleared")
        val MAX_COMBO = intPreferencesKey("max_combo")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val LAST_LOGIN_REWARD_DATE = stringPreferencesKey("last_login_reward_date")
        val LOGIN_STREAK = intPreferencesKey("login_streak")
        val COMPLETED_FOR_INTERSTITIAL = intPreferencesKey("completed_for_interstitial")
        val LIVES = intPreferencesKey("lives")
        val LAST_REGEN_WALL_MS = longPreferencesKey("last_regen_wall_ms")
        val LAST_REGEN_ELAPSED_MS = longPreferencesKey("last_regen_elapsed_ms")
        val LAST_MAX_WALL_MS = longPreferencesKey("last_max_wall_ms")
        val EQUIPPED_ARROW = stringPreferencesKey("equipped_arrow")
        val EQUIPPED_BOARD = stringPreferencesKey("equipped_board")
        val EQUIPPED_BG = stringPreferencesKey("equipped_bg")
        val EQUIPPED_PARTICLE = stringPreferencesKey("equipped_particle")
        val EQUIPPED_FX = stringPreferencesKey("equipped_fx")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
    }

    val prefsFlow: Flow<PlayerPrefsData> = context.gameDataStore.data.map { p ->
        val themeStr = p[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.SYSTEM
        PlayerPrefsData(
            playerName = p[Keys.PLAYER_NAME] ?: "Pathfinder",
            avatarIndex = p[Keys.AVATAR_INDEX] ?: 0,
            currentLevel = (p[Keys.CURRENT_LEVEL] ?: 1).coerceIn(1, 1000),
            highestUnlockedLevel = (p[Keys.HIGHEST_UNLOCKED] ?: 1).coerceIn(1, 1000),
            coins = p[Keys.COINS] ?: 150,
            coinsEarnedTotal = p[Keys.COINS_EARNED_TOTAL] ?: 150,
            hintsOwned = p[Keys.HINTS_OWNED] ?: 3,
            hintsUsedTotal = p[Keys.HINTS_USED_TOTAL] ?: 0,
            totalArrowsCleared = p[Keys.TOTAL_ARROWS_CLEARED] ?: 0,
            maxCombo = p[Keys.MAX_COMBO] ?: 0,
            dailyStreak = p[Keys.DAILY_STREAK] ?: 0,
            lastDailyDate = p[Keys.LAST_DAILY_DATE] ?: "",
            lastLoginRewardDate = p[Keys.LAST_LOGIN_REWARD_DATE] ?: "",
            loginStreak = p[Keys.LOGIN_STREAK] ?: 0,
            completedForInterstitial = p[Keys.COMPLETED_FOR_INTERSTITIAL] ?: 0,
            lives = (p[Keys.LIVES] ?: LivesManager.MAX_LIVES).coerceIn(0, LivesManager.MAX_LIVES),
            lastRegenWallMs = p[Keys.LAST_REGEN_WALL_MS] ?: 0L,
            lastRegenElapsedMs = p[Keys.LAST_REGEN_ELAPSED_MS] ?: 0L,
            lastMaxWallMs = p[Keys.LAST_MAX_WALL_MS] ?: 0L,
            equippedArrowSkin = p[Keys.EQUIPPED_ARROW] ?: ShopCatalog.DEFAULT_ARROW_SKIN,
            equippedBoardTheme = p[Keys.EQUIPPED_BOARD] ?: ShopCatalog.DEFAULT_BOARD_THEME,
            equippedBackground = p[Keys.EQUIPPED_BG] ?: ShopCatalog.DEFAULT_BACKGROUND,
            equippedParticle = p[Keys.EQUIPPED_PARTICLE] ?: ShopCatalog.DEFAULT_PARTICLE,
            equippedFx = p[Keys.EQUIPPED_FX] ?: ShopCatalog.DEFAULT_FX,
            sfxEnabled = p[Keys.SFX_ENABLED] ?: true,
            musicEnabled = p[Keys.MUSIC_ENABLED] ?: true,
            vibrationEnabled = p[Keys.VIBRATION_ENABLED] ?: true,
            sfxVolume = p[Keys.SFX_VOLUME] ?: 0.85f,
            musicVolume = p[Keys.MUSIC_VOLUME] ?: 0.45f,
            themeMode = theme,
            languageCode = p[Keys.LANGUAGE_CODE] ?: "en",
        )
    }

    suspend fun updateProfile(name: String, avatarIndex: Int) {
        context.gameDataStore.edit {
            it[Keys.PLAYER_NAME] = name.trim().ifEmpty { "Pathfinder" }.take(18)
            it[Keys.AVATAR_INDEX] = avatarIndex.coerceIn(0, 5)
        }
    }

    suspend fun updateLivesSnapshot(snapshot: LivesManager.RegenSnapshot) {
        context.gameDataStore.edit {
            it[Keys.LIVES] = snapshot.lives.coerceIn(0, LivesManager.MAX_LIVES)
            it[Keys.LAST_REGEN_WALL_MS] = snapshot.lastRegenWallMs
            it[Keys.LAST_REGEN_ELAPSED_MS] = snapshot.lastRegenElapsedMs
            it[Keys.LAST_MAX_WALL_MS] = snapshot.lastMaxWallMs
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.gameDataStore.edit {
            val cur = it[Keys.COINS] ?: 150
            val earned = it[Keys.COINS_EARNED_TOTAL] ?: 150
            it[Keys.COINS] = cur + amount
            it[Keys.COINS_EARNED_TOTAL] = earned + amount
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        if (amount <= 0) return true
        var succeeded = false
        context.gameDataStore.edit {
            val cur = it[Keys.COINS] ?: 150
            if (cur >= amount) {
                it[Keys.COINS] = cur - amount
                succeeded = true
            }
        }
        return succeeded
    }

    suspend fun addHints(amount: Int) {
        context.gameDataStore.edit {
            it[Keys.HINTS_OWNED] = ((it[Keys.HINTS_OWNED] ?: 3) + amount).coerceAtLeast(0)
        }
    }

    suspend fun consumeHint(): Boolean {
        var used = false
        context.gameDataStore.edit {
            val cur = it[Keys.HINTS_OWNED] ?: 0
            if (cur > 0) {
                it[Keys.HINTS_OWNED] = cur - 1
                it[Keys.HINTS_USED_TOTAL] = (it[Keys.HINTS_USED_TOTAL] ?: 0) + 1
                used = true
            }
        }
        return used
    }

    suspend fun recordHintUsedViaCoins() {
        context.gameDataStore.edit {
            it[Keys.HINTS_USED_TOTAL] = (it[Keys.HINTS_USED_TOTAL] ?: 0) + 1
        }
    }

    suspend fun incrementArrowsCleared(combo: Int) {
        context.gameDataStore.edit {
            it[Keys.TOTAL_ARROWS_CLEARED] = (it[Keys.TOTAL_ARROWS_CLEARED] ?: 0) + 1
            val prevMax = it[Keys.MAX_COMBO] ?: 0
            if (combo > prevMax) it[Keys.MAX_COMBO] = combo
        }
    }

    suspend fun setCurrentLevel(levelId: Int) {
        context.gameDataStore.edit {
            val safe = levelId.coerceIn(1, 1000)
            it[Keys.CURRENT_LEVEL] = safe
            val highest = it[Keys.HIGHEST_UNLOCKED] ?: 1
            if (safe > highest) it[Keys.HIGHEST_UNLOCKED] = safe
        }
    }

    suspend fun recordLevelCleared(levelId: Int) {
        context.gameDataStore.edit {
            val next = (levelId + 1).coerceIn(1, 1000)
            val highest = it[Keys.HIGHEST_UNLOCKED] ?: 1
            if (next > highest) it[Keys.HIGHEST_UNLOCKED] = next
            it[Keys.CURRENT_LEVEL] = next
            it[Keys.COMPLETED_FOR_INTERSTITIAL] = (it[Keys.COMPLETED_FOR_INTERSTITIAL] ?: 0) + 1
        }
    }

    suspend fun recordDailyCompleted(dateKey: String, streak: Int) {
        context.gameDataStore.edit {
            it[Keys.LAST_DAILY_DATE] = dateKey
            it[Keys.DAILY_STREAK] = streak
        }
    }

    suspend fun claimDailyLoginReward(dateKey: String, streak: Int, rewardCoins: Int) {
        context.gameDataStore.edit {
            it[Keys.LAST_LOGIN_REWARD_DATE] = dateKey
            it[Keys.LOGIN_STREAK] = streak
            it[Keys.COINS] = (it[Keys.COINS] ?: 150) + rewardCoins
            it[Keys.COINS_EARNED_TOTAL] = (it[Keys.COINS_EARNED_TOTAL] ?: 150) + rewardCoins
        }
    }

    suspend fun equipItem(category: CosmeticCategory, itemId: String) {
        context.gameDataStore.edit {
            when (category) {
                CosmeticCategory.ARROW_SKIN -> it[Keys.EQUIPPED_ARROW] = itemId
                CosmeticCategory.BOARD_THEME -> it[Keys.EQUIPPED_BOARD] = itemId
                CosmeticCategory.BACKGROUND -> it[Keys.EQUIPPED_BG] = itemId
                CosmeticCategory.PARTICLE_EFFECT -> it[Keys.EQUIPPED_PARTICLE] = itemId
                CosmeticCategory.SPECIAL_FX -> it[Keys.EQUIPPED_FX] = itemId
            }
        }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.gameDataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.gameDataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.gameDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguageCode(code: String) {
        context.gameDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun resetAll() {
        context.gameDataStore.edit { it.clear() }
    }
}

package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdManager
import com.example.audio.SoundEngine
import com.example.data.db.AchievementRecordEntity
import com.example.data.db.ArrowMindDatabase
import com.example.data.db.DailyRecordEntity
import com.example.data.db.LevelRecordEntity
import com.example.data.prefs.GamePreferences
import com.example.data.prefs.PlayerPrefsData
import com.example.data.repository.GameRepository
import com.example.domain.AchievementCatalog
import com.example.domain.AchievementDef
import com.example.domain.ArrowCell
import com.example.domain.CosmeticCategory
import com.example.domain.LevelData
import com.example.domain.LivesManager
import com.example.domain.LivesState
import com.example.domain.PlayerStatsSnapshot
import com.example.domain.ShopCatalog
import com.example.domain.ShopItem
import com.example.domain.WorldCatalog
import com.example.engine.LevelRepository
import com.example.engine.PuzzleEngine
import com.example.engine.RaycastResult
import com.example.ui.render.BlockedShakeAnim
import com.example.ui.render.FlyingArrowAnim
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object MainMenu : AppScreen
    data class WorldSelect(val initialWorldId: Int = 1) : AppScreen
    data class Game(val levelId: Int, val isDaily: Boolean = false) : AppScreen
    data object DailyChallenge : AppScreen
    data object Shop : AppScreen
    data object Achievements : AppScreen
    data object Settings : AppScreen
}

data class ActiveGameState(
    val level: LevelData? = null,
    val remainingArrows: List<ArrowCell> = emptyList(),
    val flyingArrows: List<FlyingArrowAnim> = emptyList(),
    val blockedAnim: BlockedShakeAnim? = null,
    val hintArrowId: Int? = null,
    val mistakes: Int = 0,
    val combo: Int = 0,
    val maxLevelCombo: Int = 0,
    val isVictory: Boolean = false,
    val starsEarned: Int = 0,
    val coinsEarned: Int = 0,
    val doubledCoinsClaimed: Boolean = false,
    val isPaused: Boolean = false,
    val newlyUnlockedWorldId: Int? = null,
    val strictLivesActive: Boolean = false,
    val statusBanner: String? = null,
)

data class AppUiState(
    val prefs: PlayerPrefsData = PlayerPrefsData(),
    val livesState: LivesState = LivesState(LivesManager.MAX_LIVES),
    val levelRecords: Map<Int, LevelRecordEntity> = emptyMap(),
    val ownedItemIds: Set<String> = ShopCatalog.defaultIds,
    val achievementRecords: Map<String, AchievementRecordEntity> = emptyMap(),
    val dailyRecords: Map<String, DailyRecordEntity> = emptyMap(),
    val stats: PlayerStatsSnapshot = PlayerStatsSnapshot(),
    val dailyLevelPreview: LevelData? = null,
    val todayKey: String = "",
    val dailyLoginAvailable: Boolean = false,
    val levelsLoaded: Boolean = false,
    val allLevelsMeta: List<LevelData> = emptyList(),
)

class ArrowMindViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ArrowMindDatabase.getInstance(application)
    private val prefs = GamePreferences(application)
    private val levelRepo = LevelRepository(application)
    val repository = GameRepository(db, prefs, levelRepo)
    val soundEngine = SoundEngine(application)
    val adManager = AdManager(application)

    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.MainMenu))
    val currentScreen: StateFlow<AppScreen> = MutableStateFlow<AppScreen>(AppScreen.MainMenu).also { flow ->
        viewModelScope.launch {
            _screenStack.collect { stack -> flow.value = stack.lastOrNull() ?: AppScreen.MainMenu }
        }
    }

    private val _gameState = MutableStateFlow(ActiveGameState())
    val gameState: StateFlow<ActiveGameState> = _gameState.asStateFlow()

    private val _livesState = MutableStateFlow(LivesState(LivesManager.MAX_LIVES))
    private val _allLevels = MutableStateFlow<List<LevelData>>(emptyList())
    private val _toastAchievement = MutableStateFlow<AchievementDef?>(null)
    val toastAchievement: StateFlow<AchievementDef?> = _toastAchievement.asStateFlow()

    private val _infoMessage = MutableStateFlow<String?>(null)
    val infoMessage: StateFlow<String?> = _infoMessage.asStateFlow()

    private val _showOutOfLivesDialog = MutableStateFlow(false)
    val showOutOfLivesDialog: StateFlow<Boolean> = _showOutOfLivesDialog.asStateFlow()

    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    private val _showDailyLoginDialog = MutableStateFlow(false)
    val showDailyLoginDialog: StateFlow<Boolean> = _showDailyLoginDialog.asStateFlow()

    private var latestPrefs: PlayerPrefsData = PlayerPrefsData()
    private var latestAchMap: Map<String, AchievementRecordEntity> = emptyMap()
    private var dailyLoginChecked = false
    private var pendingWorldUnlockId: Int? = null
    private val toastQueue = ArrayDeque<AchievementDef>()

    val uiState: StateFlow<AppUiState> = combine(
        combine(
            repository.prefsFlow,
            repository.levelRecordsFlow,
            repository.ownedItemsFlow,
            repository.achievementRecordsFlow,
        ) { p, levels, owned, achs -> Quad(p, levels, owned, achs) },
        combine(
            repository.dailyRecordsFlow,
            _livesState,
            _allLevels,
        ) { dailies, lives, allLevels -> Triple(dailies, lives, allLevels) },
    ) { q, t ->
        val p = q.first
        val levelMap = q.second.associateBy { it.levelId }
        val ownedIds = q.third.map { it.itemId }.toSet().ifEmpty { ShopCatalog.defaultIds }
        val achMap = q.fourth.associateBy { it.achievementId }
        val dailyMap = t.first.associateBy { it.dateKey }
        val lives = t.second
        val levels = t.third

        latestPrefs = p
        latestAchMap = achMap

        soundEngine.configure(
            sfxEnabled = p.sfxEnabled,
            musicEnabled = p.musicEnabled,
            vibrationEnabled = p.vibrationEnabled,
            sfxVolume = p.sfxVolume,
            musicVolume = p.musicVolume,
        )

        val worldCounts = HashMap<Int, Int>()
        var totalCompleted = 0
        var totalStars = 0
        var perfectCount = 0
        val completedIds = HashSet<Int>()
        for (rec in levelMap.values) {
            if (rec.completed) {
                totalCompleted++
                completedIds.add(rec.levelId)
                worldCounts[rec.worldId] = (worldCounts[rec.worldId] ?: 0) + 1
                totalStars += rec.bestStars
                if (rec.bestMistakes == 0) perfectCount++
            }
        }
        val worldsCompleted = worldCounts.values.count { it >= 100 }
        val today = GameRepository.todayDateKey()
        val loginAvail = p.lastLoginRewardDate != today

        val stats = PlayerStatsSnapshot(
            totalLevelsCompleted = totalCompleted,
            totalArrowsCleared = p.totalArrowsCleared,
            totalStars = totalStars,
            perfectLevels = perfectCount,
            highestLevelUnlocked = p.highestUnlockedLevel,
            worldsCompleted = worldsCompleted,
            maxCombo = p.maxCombo,
            dailyChallengesCompleted = dailyMap.values.count { it.completed },
            dailyStreak = p.dailyStreak,
            ownedCosmeticsCount = ownedIds.size,
            coinsEarnedTotal = p.coinsEarnedTotal,
            hintsUsedTotal = p.hintsUsedTotal,
            levelCompletedIds = completedIds,
            worldCompletedCounts = worldCounts,
        )

        AppUiState(
            prefs = p,
            livesState = lives,
            levelRecords = levelMap,
            ownedItemIds = ownedIds,
            achievementRecords = achMap,
            dailyRecords = dailyMap,
            stats = stats,
            dailyLevelPreview = repository.getDailyLevel(today),
            todayKey = today,
            dailyLoginAvailable = loginAvail,
            levelsLoaded = levels.isNotEmpty(),
            allLevelsMeta = levels,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCosmeticsOwned()
            val all = repository.getAllLevels()
            _allLevels.value = all
        }
        viewModelScope.launch {
            uiState.collect { state ->
                if (!dailyLoginChecked && state.todayKey.isNotEmpty() && state.levelsLoaded) {
                    dailyLoginChecked = true
                    if (state.dailyLoginAvailable) {
                        _showDailyLoginDialog.value = true
                    }
                }
            }
        }
        // Live 1-second tick keeping life regeneration countdown accurate & tamper-guarded
        viewModelScope.launch {
            while (true) {
                refreshLivesRegen()
                delay(1_000L)
            }
        }
        // Toast drain loop for newly unlocked achievements
        viewModelScope.launch {
            while (true) {
                if (_toastAchievement.value == null && toastQueue.isNotEmpty()) {
                    val next = toastQueue.removeFirst()
                    _toastAchievement.value = next
                    soundEngine.playAchievement()
                    delay(3_200L)
                    _toastAchievement.value = null
                    delay(250L)
                } else {
                    delay(250L)
                }
            }
        }
    }

    private suspend fun refreshLivesRegen() {
        val p = latestPrefs
        val snapshot = LivesManager.RegenSnapshot(
            lives = p.lives,
            lastRegenWallMs = p.lastRegenWallMs,
            lastRegenElapsedMs = p.lastRegenElapsedMs,
            lastMaxWallMs = p.lastMaxWallMs,
        )
        val result = LivesManager.evaluate(
            current = snapshot,
            nowWallMs = System.currentTimeMillis(),
            nowElapsedMs = SystemClock.elapsedRealtime(),
        )
        _livesState.value = result.state
        if (result.changed) {
            repository.updateLivesSnapshot(result.snapshot)
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        soundEngine.onForegroundChanged(foreground)
        if (foreground) {
            viewModelScope.launch { refreshLivesRegen() }
        }
    }

    fun showInfo(message: String) {
        _infoMessage.value = message
    }

    fun dismissInfo() {
        _infoMessage.value = null
    }

    fun openProfileDialog() {
        soundEngine.playButtonClick()
        _showProfileDialog.value = true
    }

    fun closeProfileDialog() {
        _showProfileDialog.value = false
    }

    fun saveProfile(name: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.prefs.updateProfile(name, avatarIndex)
            soundEngine.playCoin()
            _showProfileDialog.value = false
            showInfo("Profile saved")
        }
    }

    fun openOutOfLivesDialog() {
        _showOutOfLivesDialog.value = true
    }

    fun closeOutOfLivesDialog() {
        _showOutOfLivesDialog.value = false
    }

    fun dismissDailyLoginDialog() {
        _showDailyLoginDialog.value = false
    }

    fun claimDailyLoginReward() {
        viewModelScope.launch {
            val today = GameRepository.todayDateKey()
            if (latestPrefs.lastLoginRewardDate == today) {
                _showDailyLoginDialog.value = false
                return@launch
            }
            val newStreak = if (latestPrefs.lastLoginRewardDate == GameRepository.yesterdayKey(today)) {
                (latestPrefs.loginStreak % 7) + 1
            } else {
                1
            }
            val reward = LivesManager.DAILY_LOGIN_BASE_REWARD + (newStreak - 1) * 15
            repository.prefs.claimDailyLoginReward(today, newStreak, reward)
            soundEngine.playCoin()
            _showDailyLoginDialog.value = false
            showInfo("Claimed +$reward coins! (Day $newStreak)")
            syncAchievementsNow()
        }
    }

    // Navigation helpers
    fun navigateTo(screen: AppScreen) {
        soundEngine.playButtonClick()
        _screenStack.update { it + screen }
    }

    fun navigateBack() {
        soundEngine.playButtonClick()
        _gameState.update { it.copy(isPaused = false) }
        _screenStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else listOf(AppScreen.MainMenu)
        }
    }

    fun goHome() {
        soundEngine.playButtonClick()
        _screenStack.value = listOf(AppScreen.MainMenu)
    }

    fun startLevel(levelId: Int, isDaily: Boolean = false) {
        soundEngine.playButtonClick()
        viewModelScope.launch {
            refreshLivesRegen()
            val world = WorldCatalog.forLevel(levelId)
            val strict = LivesManager.doesBlockedTapCostLife(world.id, isDaily)
            if (strict && _livesState.value.lives <= 0) {
                _showOutOfLivesDialog.value = true
                return@launch
            }
            if (!isDaily && levelId > latestPrefs.highestUnlockedLevel) {
                showInfo("Complete Level ${latestPrefs.highestUnlockedLevel} to unlock")
                return@launch
            }

            val level = if (isDaily) {
                repository.getDailyLevel(GameRepository.todayDateKey())
            } else {
                repository.getLevel(levelId)
            }
            _gameState.value = ActiveGameState(
                level = level,
                remainingArrows = level.arrows,
                strictLivesActive = strict,
                statusBanner = if (strict) "Quest Mode: Blocked taps cost 1 life" else "Safe Mode: Blocked taps are free",
            )
            _screenStack.update { stack ->
                val trimmed = if (stack.lastOrNull() is AppScreen.Game) stack.dropLast(1) else stack
                trimmed + AppScreen.Game(levelId, isDaily)
            }
        }
    }

    fun restartLevel() {
        val current = _gameState.value.level ?: return
        soundEngine.playButtonClick()
        val strict = LivesManager.doesBlockedTapCostLife(current.worldId, current.isDaily)
        if (strict && _livesState.value.lives <= 0) {
            _showOutOfLivesDialog.value = true
            return
        }
        _gameState.value = ActiveGameState(
            level = current,
            remainingArrows = current.arrows,
            strictLivesActive = strict,
            statusBanner = null,
        )
    }

    fun togglePause(paused: Boolean) {
        soundEngine.playButtonClick()
        _gameState.update { it.copy(isPaused = paused) }
    }

    fun onArrowTapped(arrow: ArrowCell) {
        val state = _gameState.value
        val level = state.level ?: return
        if (state.isVictory || state.isPaused) return
        if (state.flyingArrows.any { it.arrow.id == arrow.id }) return
        if (state.strictLivesActive && _livesState.value.lives <= 0) {
            _showOutOfLivesDialog.value = true
            return
        }

        val rayResult = PuzzleEngine.checkPath(arrow, state.remainingArrows, level.rows, level.cols)
        val now = System.currentTimeMillis()

        when (rayResult) {
            is RaycastResult.Clear -> {
                val newCombo = state.combo + 1
                val newMaxCombo = maxOf(state.maxLevelCombo, newCombo)
                val nextRemaining = state.remainingArrows.filter { it.id != arrow.id }
                val flying = FlyingArrowAnim(arrow = arrow, startTimeMs = now)
                soundEngine.playArrowLaunch(newCombo)

                _gameState.update {
                    it.copy(
                        remainingArrows = nextRemaining,
                        flyingArrows = it.flyingArrows + flying,
                        hintArrowId = if (it.hintArrowId == arrow.id) null else it.hintArrowId,
                        combo = newCombo,
                        maxLevelCombo = newMaxCombo,
                        blockedAnim = null,
                        statusBanner = if (newCombo >= 4) "${newCombo}x Flow Combo!" else null,
                    )
                }

                viewModelScope.launch {
                    repository.prefs.incrementArrowsCleared(newMaxCombo)
                    delay(410L)
                    _gameState.update { cur ->
                        cur.copy(flyingArrows = cur.flyingArrows.filter { it.arrow.id != arrow.id })
                    }
                }

                if (nextRemaining.isEmpty()) {
                    handleLevelVictory(level, state.mistakes)
                }
            }

            is RaycastResult.Blocked -> {
                soundEngine.playBlocked()
                val newMistakes = state.mistakes + 1
                _gameState.update {
                    it.copy(
                        mistakes = newMistakes,
                        combo = 0,
                        blockedAnim = BlockedShakeAnim(
                            arrowId = arrow.id,
                            blockerId = rayResult.blockingArrow.id,
                            startTimeMs = now,
                        ),
                        statusBanner = if (state.strictLivesActive) {
                            "Blocked! -1 Life"
                        } else {
                            "Path blocked — clear the glowing arrow first"
                        },
                    )
                }

                if (state.strictLivesActive) {
                    viewModelScope.launch {
                        val snap = LivesManager.RegenSnapshot(
                            lives = latestPrefs.lives,
                            lastRegenWallMs = latestPrefs.lastRegenWallMs,
                            lastRegenElapsedMs = latestPrefs.lastRegenElapsedMs,
                            lastMaxWallMs = latestPrefs.lastMaxWallMs,
                        )
                        val updated = LivesManager.consumeLife(
                            snap,
                            System.currentTimeMillis(),
                            SystemClock.elapsedRealtime(),
                        )
                        repository.updateLivesSnapshot(updated)
                        refreshLivesRegen()
                        if (updated.lives <= 0) {
                            delay(250L)
                            _showOutOfLivesDialog.value = true
                        }
                    }
                }
            }
        }
    }

    private fun handleLevelVictory(level: LevelData, mistakes: Int) {
        val stars = PuzzleEngine.calculateStars(mistakes)
        val starBonus = when (stars) {
            3 -> 20
            2 -> 10
            else -> 0
        }
        val totalCoins = level.coinReward + starBonus
        val prevHighest = latestPrefs.highestUnlockedLevel
        val newWorldUnlocked = if (!level.isDaily && level.id % 100 == 0 && level.id < 1000 && (level.id + 1) > prevHighest) {
            level.worldId + 1
        } else {
            null
        }
        pendingWorldUnlockId = newWorldUnlocked

        viewModelScope.launch {
            delay(360L) // Let final arrow fly off cleanly before victory reveal
            soundEngine.playLevelComplete()
            if (level.isDaily) {
                repository.saveDailyComplete(
                    dateKey = level.dailyDateKey ?: GameRepository.todayDateKey(),
                    stars = stars,
                    mistakes = mistakes,
                    rewardCoins = totalCoins,
                    previousLastDailyDate = latestPrefs.lastDailyDate,
                    previousStreak = latestPrefs.dailyStreak,
                )
            } else {
                repository.saveLevelComplete(
                    level = level,
                    stars = stars,
                    mistakes = mistakes,
                    rewardCoins = totalCoins,
                )
            }
            _gameState.update {
                it.copy(
                    isVictory = true,
                    starsEarned = stars,
                    coinsEarned = totalCoins,
                    newlyUnlockedWorldId = newWorldUnlocked,
                    statusBanner = null,
                )
            }
            delay(250L)
            syncAchievementsNow()
        }
    }

    fun onContinueAfterVictory(activity: Activity?) {
        val state = _gameState.value
        val level = state.level ?: return
        val completedCount = latestPrefs.completedForInterstitial
        // Interstitial displays STRICTLY after exiting the victory screen every 3 levels
        adManager.maybeShowInterstitialAfterCompletion(
            activity = activity,
            completedLevelsCount = completedCount,
        ) {
            if (level.isDaily || level.id >= 1000) {
                navigateBack()
            } else {
                startLevel(level.id + 1, isDaily = false)
            }
        }
    }

    fun doubleVictoryCoinsWithAd(activity: Activity?) {
        val state = _gameState.value
        if (!state.isVictory || state.doubledCoinsClaimed || state.coinsEarned <= 0) return
        adManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.prefs.addCoins(state.coinsEarned)
                    soundEngine.playCoin()
                    _gameState.update { it.copy(doubledCoinsClaimed = true) }
                    showInfo("+${state.coinsEarned} bonus coins awarded!")
                }
            },
            onUnavailable = {
                showInfo("Rewarded ad unavailable right now. Try again when online.")
            },
        )
    }

    fun requestHint() {
        val state = _gameState.value
        val level = state.level ?: return
        if (state.isVictory || state.remainingArrows.isEmpty()) return

        val best = PuzzleEngine.findBestHint(state.remainingArrows, level.rows, level.cols) ?: return
        viewModelScope.launch {
            val usedStored = repository.prefs.consumeHint()
            if (usedStored) {
                soundEngine.playHint()
                _gameState.update { it.copy(hintArrowId = best.id, statusBanner = "Tap the glowing golden arrow!") }
                syncAchievementsNow()
                return@launch
            }
            val paid = repository.prefs.spendCoins(LivesManager.HINT_COST)
            if (paid) {
                repository.prefs.recordHintUsedViaCoins()
                soundEngine.playHint()
                _gameState.update { it.copy(hintArrowId = best.id, statusBanner = "Tap the glowing golden arrow!") }
                syncAchievementsNow()
            } else {
                showInfo("Need ${LivesManager.HINT_COST} coins for a hint — or watch an ad!")
            }
        }
    }

    fun watchAdForFreeHint(activity: Activity?) {
        val state = _gameState.value
        val level = state.level ?: return
        adManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    val best = PuzzleEngine.findBestHint(state.remainingArrows, level.rows, level.cols)
                    if (best != null) {
                        soundEngine.playHint()
                        _gameState.update { it.copy(hintArrowId = best.id, statusBanner = "Free hint ready!") }
                    } else {
                        repository.prefs.addHints(1)
                    }
                    showInfo("Free hint unlocked!")
                }
            },
            onUnavailable = {
                showInfo("Rewarded ad unavailable offline.")
            },
        )
    }

    fun refillLifeWithCoins() {
        viewModelScope.launch {
            if (_livesState.value.isFull) {
                _showOutOfLivesDialog.value = false
                return@launch
            }
            val paid = repository.prefs.spendCoins(LivesManager.REFILL_ONE_LIFE_COST)
            if (paid) {
                val snap = LivesManager.RegenSnapshot(
                    lives = latestPrefs.lives,
                    lastRegenWallMs = latestPrefs.lastRegenWallMs,
                    lastRegenElapsedMs = latestPrefs.lastRegenElapsedMs,
                    lastMaxWallMs = latestPrefs.lastMaxWallMs,
                )
                val updated = LivesManager.grantLives(snap, 1, System.currentTimeMillis(), SystemClock.elapsedRealtime())
                repository.updateLivesSnapshot(updated)
                refreshLivesRegen()
                soundEngine.playCoin()
                _showOutOfLivesDialog.value = false
                showInfo("+1 Life restored!")
            } else {
                showInfo("Need ${LivesManager.REFILL_ONE_LIFE_COST} coins to refill a life.")
            }
        }
    }

    fun watchAdForLife(activity: Activity?) {
        adManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    val snap = LivesManager.RegenSnapshot(
                        lives = latestPrefs.lives,
                        lastRegenWallMs = latestPrefs.lastRegenWallMs,
                        lastRegenElapsedMs = latestPrefs.lastRegenElapsedMs,
                        lastMaxWallMs = latestPrefs.lastMaxWallMs,
                    )
                    val updated = LivesManager.grantLives(snap, 1, System.currentTimeMillis(), SystemClock.elapsedRealtime())
                    repository.updateLivesSnapshot(updated)
                    refreshLivesRegen()
                    soundEngine.playCoin()
                    _showOutOfLivesDialog.value = false
                    showInfo("+1 Life restored!")
                }
            },
            onUnavailable = {
                showInfo("Rewarded ad unavailable right now. Lives refill automatically every 30 min.")
            },
        )
    }

    fun watchAdForBonusCoins(activity: Activity?) {
        adManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    val bonus = 100
                    repository.prefs.addCoins(bonus)
                    soundEngine.playCoin()
                    showInfo("+$bonus bonus coins received!")
                    syncAchievementsNow()
                }
            },
            onUnavailable = {
                showInfo("Bonus ad unavailable right now. Connect online to watch.")
            },
        )
    }

    fun buyOrEquipItem(item: ShopItem) {
        viewModelScope.launch {
            val owned = uiState.value.ownedItemIds.contains(item.id)
            if (owned) {
                repository.equipItem(item.category, item.id)
                soundEngine.playButtonClick()
                showInfo("${item.name} equipped!")
                return@launch
            }
            val bought = repository.purchaseAndEquipItem(item)
            if (bought) {
                soundEngine.playAchievement()
                showInfo("Unlocked & equipped ${item.name}!")
                syncAchievementsNow()
            } else {
                soundEngine.playBlocked()
                showInfo("Need ${item.price - latestPrefs.coins} more coins")
            }
        }
    }

    fun claimAchievement(def: AchievementDef) {
        viewModelScope.launch {
            if (repository.claimAchievement(def)) {
                soundEngine.playCoin()
                showInfo("Claimed +${def.coinReward} coins!")
            }
        }
    }

    private suspend fun syncAchievementsNow() {
        val currentStats = uiState.value.stats
        val unlocked = repository.syncAchievements(currentStats, latestAchMap)
        for (def in unlocked) {
            if (toastQueue.none { it.id == def.id }) {
                toastQueue.addLast(def)
            }
        }
    }

    // Settings mutations
    fun setSfxEnabled(v: Boolean) = viewModelScope.launch { repository.prefs.setSfxEnabled(v) }
    fun setMusicEnabled(v: Boolean) = viewModelScope.launch { repository.prefs.setMusicEnabled(v) }
    fun setVibrationEnabled(v: Boolean) = viewModelScope.launch { repository.prefs.setVibrationEnabled(v) }
    fun setSfxVolume(v: Float) = viewModelScope.launch { repository.prefs.setSfxVolume(v) }
    fun setMusicVolume(v: Float) = viewModelScope.launch { repository.prefs.setMusicVolume(v) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setLanguage(code: String) = viewModelScope.launch { repository.prefs.setLanguageCode(code) }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _gameState.value = ActiveGameState()
            _screenStack.value = listOf(AppScreen.MainMenu)
            showInfo("Progress reset to Level 1")
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

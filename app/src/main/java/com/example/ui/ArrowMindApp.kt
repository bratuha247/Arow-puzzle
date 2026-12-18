package com.example.ui

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.LivesManager
import com.example.domain.ShopCatalog
import com.example.domain.WorldCatalog
import com.example.ui.components.AchievementToastBanner
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.components.WorldAtmosphericBackground
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WorldSelectScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ArrowMindTheme
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ArrowMindViewModel

@Composable
fun ArrowMindApp(viewModel: ArrowMindViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val canRequestAds by viewModel.adManager.canRequestAds.collectAsStateWithLifecycle()
    val toastAchievement by viewModel.toastAchievement.collectAsStateWithLifecycle()
    val infoMessage by viewModel.infoMessage.collectAsStateWithLifecycle()
    val showOutOfLives by viewModel.showOutOfLivesDialog.collectAsStateWithLifecycle()
    val showProfile by viewModel.showProfileDialog.collectAsStateWithLifecycle()
    val showDailyLogin by viewModel.showDailyLoginDialog.collectAsStateWithLifecycle()

    val activity = LocalContext.current as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(infoMessage) {
        val msg = infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissInfo()
        }
    }

    val activeWorld = when (val s = screen) {
        is AppScreen.Game -> WorldCatalog.byId(gameState.level?.worldId ?: WorldCatalog.forLevel(s.levelId).id)
        is AppScreen.WorldSelect -> WorldCatalog.byId(s.initialWorldId)
        else -> WorldCatalog.forLevel(uiState.prefs.currentLevel)
    }
    val bgSkin = ShopCatalog.backgroundOrDefault(uiState.prefs.equippedBackground)
    val isDark = uiState.prefs.themeMode == ThemeMode.DARK ||
        (uiState.prefs.themeMode == ThemeMode.SYSTEM && androidx.compose.foundation.isSystemInDarkTheme())

    ArrowMindTheme(themeMode = uiState.prefs.themeMode) {
        WorldAtmosphericBackground(
            world = activeWorld,
            backgroundSkin = bgSkin,
            isDarkTheme = isDark,
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "screen_router",
            ) { target ->
                when (target) {
                    is AppScreen.MainMenu -> MainMenuScreen(
                        uiState = uiState,
                        canRequestAds = canRequestAds,
                        onContinueClick = { viewModel.startLevel(uiState.prefs.currentLevel) },
                        onPlayClick = { viewModel.startLevel(uiState.prefs.highestUnlockedLevel) },
                        onLevelsClick = {
                            val world = WorldCatalog.forLevel(uiState.prefs.currentLevel)
                            viewModel.navigateTo(AppScreen.WorldSelect(world.id))
                        },
                        onDailyClick = { viewModel.navigateTo(AppScreen.DailyChallenge) },
                        onShopClick = { viewModel.navigateTo(AppScreen.Shop) },
                        onAchievementsClick = { viewModel.navigateTo(AppScreen.Achievements) },
                        onSettingsClick = { viewModel.navigateTo(AppScreen.Settings) },
                        onProfileClick = { viewModel.openProfileDialog() },
                        onLivesClick = { viewModel.openOutOfLivesDialog() },
                    )

                    is AppScreen.WorldSelect -> WorldSelectScreen(
                        uiState = uiState,
                        initialWorldId = target.initialWorldId,
                        onSelectLevel = { levelId -> viewModel.startLevel(levelId) },
                        onBack = { viewModel.navigateBack() },
                        onLivesClick = { viewModel.openOutOfLivesDialog() },
                    )

                    is AppScreen.Game -> GameScreen(
                        uiState = uiState,
                        gameState = gameState,
                        onArrowTap = { arrow -> viewModel.onArrowTapped(arrow) },
                        onHintClick = { viewModel.requestHint() },
                        onFreeHintAdClick = { act -> viewModel.watchAdForFreeHint(act) },
                        onRestartClick = { viewModel.restartLevel() },
                        onPauseToggle = { paused -> viewModel.togglePause(paused) },
                        onNextAfterVictory = { act -> viewModel.onContinueAfterVictory(act) },
                        onDoubleCoinsClick = { act -> viewModel.doubleVictoryCoinsWithAd(act) },
                        onBack = { viewModel.navigateBack() },
                        onLivesClick = { viewModel.openOutOfLivesDialog() },
                    )

                    is AppScreen.DailyChallenge -> DailyChallengeScreen(
                        uiState = uiState,
                        onPlayDaily = { viewModel.startLevel(1, isDaily = true) },
                        onBack = { viewModel.navigateBack() },
                    )

                    is AppScreen.Shop -> ShopScreen(
                        uiState = uiState,
                        canRequestAds = canRequestAds,
                        onItemAction = { item -> viewModel.buyOrEquipItem(item) },
                        onBonusCoinsAd = { act -> viewModel.watchAdForBonusCoins(act) },
                        onBack = { viewModel.navigateBack() },
                    )

                    is AppScreen.Achievements -> AchievementsScreen(
                        uiState = uiState,
                        onClaim = { def -> viewModel.claimAchievement(def) },
                        onBack = { viewModel.navigateBack() },
                    )

                    is AppScreen.Settings -> SettingsScreen(
                        uiState = uiState,
                        onSfxToggle = { viewModel.setSfxEnabled(it) },
                        onMusicToggle = { viewModel.setMusicEnabled(it) },
                        onVibrationToggle = { viewModel.setVibrationEnabled(it) },
                        onSfxVolumeChange = { viewModel.setSfxVolume(it) },
                        onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                        onThemeModeChange = { viewModel.setThemeMode(it) },
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onPrivacyOptionsClick = { act ->
                            if (act != null) {
                                viewModel.adManager.showPrivacyOptionsForm(act) { msg ->
                                    if (msg != null) viewModel.showInfo(msg)
                                    else viewModel.showInfo("Privacy preferences updated")
                                }
                            }
                        },
                        onResetProgressConfirmed = { viewModel.resetAllProgress() },
                        onBack = { viewModel.navigateBack() },
                    )
                }
            }

            // Achievement Toast Banner overlay
            AchievementToastBanner(
                achievement = toastAchievement,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 14.dp),
            )

            // Snackbar overlay
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 18.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF141B2D),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                )
            }

            // Out of Lives / Lives Info Modal
            if (showOutOfLives) {
                Dialog(onDismissRequest = { viewModel.closeOutOfLivesDialog() }) {
                    TactileCard(cornerRadius = 26.dp, bevelDepth = 5.dp) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(CoralRose.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = CoralRose,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (uiState.livesState.isFull) "Lives Full!" else "Lives: ${uiState.livesState.lives}/${uiState.livesState.maxLives}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (uiState.livesState.isFull) {
                                    "You have all 5 lives ready! Worlds 1–2 are always free on blocked taps."
                                } else {
                                    "Next life in ${uiState.livesState.formattedCountdown()} (1 every 30 min)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(18.dp))
                            if (!uiState.livesState.isFull) {
                                TactileButton(
                                    text = "Watch Ad  •  +1 Life",
                                    icon = Icons.Rounded.VideoLibrary,
                                    containerColor = EmeraldMint,
                                    onClick = { viewModel.watchAdForLife(activity) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "watch_ad_life_button",
                                )
                                Spacer(Modifier.height(10.dp))
                                TactileButton(
                                    text = "Refill +1 Life (${LivesManager.REFILL_ONE_LIFE_COST} Coins)",
                                    icon = Icons.Rounded.MonetizationOn,
                                    containerColor = AmberGold,
                                    contentColor = Color(0xFF2B1B00),
                                    onClick = { viewModel.refillLifeWithCoins() },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "refill_coins_life_button",
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            TactileButton(
                                text = if (uiState.livesState.isFull) "Awesome" else "Wait",
                                containerColor = Color(0xFF475569),
                                onClick = { viewModel.closeOutOfLivesDialog() },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Player Profile Dialog
            if (showProfile) {
                var nameInput by remember(uiState.prefs.playerName) { mutableStateOf(uiState.prefs.playerName) }
                Dialog(onDismissRequest = { viewModel.closeProfileDialog() }) {
                    TactileCard(cornerRadius = 26.dp, bevelDepth = 5.dp) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_profile_emblem),
                                contentDescription = "Player crest emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, AmberGold, CircleShape),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text("Player Profile", style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it.take(18) },
                                label = { Text("Display Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ProfileStatChip("Cleared", "${uiState.stats.totalLevelsCompleted}")
                                ProfileStatChip("Stars", "${uiState.stats.totalStars}")
                                ProfileStatChip("Perfect", "${uiState.stats.perfectLevels}")
                            }
                            Spacer(Modifier.height(18.dp))
                            TactileButton(
                                text = "Save Profile",
                                containerColor = CobaltPrimary,
                                onClick = { viewModel.saveProfile(nameInput, 0) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Daily Login Reward Modal
            if (showDailyLogin) {
                val nextDay = (uiState.prefs.loginStreak % 7) + 1
                val reward = LivesManager.DAILY_LOGIN_BASE_REWARD + (nextDay - 1) * 15
                Dialog(onDismissRequest = { viewModel.dismissDailyLoginDialog() }) {
                    TactileCard(cornerRadius = 26.dp, bevelDepth = 5.dp) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(AmberGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Daily Login Reward!", style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Day $nextDay Streak Bonus",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = AmberGold)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "+$reward Coins",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AmberGold,
                                )
                            }
                            Spacer(Modifier.height(18.dp))
                            TactileButton(
                                text = "Claim Reward",
                                containerColor = EmeraldMint,
                                onClick = { viewModel.claimDailyLoginReward() },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "claim_daily_login_button",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

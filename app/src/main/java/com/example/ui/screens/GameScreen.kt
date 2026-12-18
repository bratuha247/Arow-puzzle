package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.LivesManager
import com.example.domain.ShopCatalog
import com.example.domain.WorldCatalog
import com.example.ui.components.CoinsBadge
import com.example.ui.components.LivesBadge
import com.example.ui.components.StarRow
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.render.PuzzleBoardCanvas
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.viewmodel.ActiveGameState
import com.example.ui.viewmodel.AppUiState

/**
 * Active puzzle gameplay screen.
 * STRICT POLICY: Zero banner ads are placed anywhere on this screen.
 */
@Composable
fun GameScreen(
    uiState: AppUiState,
    gameState: ActiveGameState,
    onArrowTap: (com.example.domain.ArrowCell) -> Unit,
    onHintClick: () -> Unit,
    onFreeHintAdClick: (Activity?) -> Unit,
    onRestartClick: () -> Unit,
    onPauseToggle: (Boolean) -> Unit,
    onNextAfterVictory: (Activity?) -> Unit,
    onDoubleCoinsClick: (Activity?) -> Unit,
    onBack: () -> Unit,
    onLivesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity
    val level = gameState.level ?: return
    val world = WorldCatalog.byId(level.worldId)
    val arrowSkin = ShopCatalog.arrowSkinOrDefault(uiState.prefs.equippedArrowSkin)
    val boardTheme = ShopCatalog.boardThemeOrDefault(uiState.prefs.equippedBoardTheme)
    val particleEffect = ShopCatalog.particleOrDefault(uiState.prefs.equippedParticle)
    val specialFx = ShopCatalog.fxOrDefault(uiState.prefs.equippedFx)

    BackHandler {
        if (gameState.isPaused) {
            onPauseToggle(false)
        } else {
            onBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top gameplay HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("game_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (level.isDaily) "Daily Puzzle" else "Level ${level.id}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${world.name} • ${gameState.remainingArrows.size}/${level.arrows.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LivesBadge(livesState = uiState.livesState, onClick = onLivesClick)
                    IconButton(
                        onClick = { onPauseToggle(true) },
                        modifier = Modifier.testTag("pause_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = "Pause",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            // Secondary mode / status pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (gameState.strictLivesActive) CoralRose.copy(alpha = 0.16f) else EmeraldMint.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = if (gameState.strictLivesActive) "Quest Mode • -1 life/miss" else "Safe Mode • Free misses",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (gameState.strictLivesActive) CoralRose else EmeraldMint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                CoinsBadge(coins = uiState.prefs.coins, onClick = {})
            }

            // Subtle feedback banner
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = gameState.statusBanner != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    gameState.statusBanner?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (msg.contains("Blocked")) CoralRose else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Center Stage: High-FPS 2.5D Canvas Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .testTag("puzzle_board_canvas"),
                contentAlignment = Alignment.Center,
            ) {
                PuzzleBoardCanvas(
                    level = level,
                    remainingArrows = gameState.remainingArrows,
                    flyingArrows = gameState.flyingArrows,
                    blockedAnim = gameState.blockedAnim,
                    hintArrowId = gameState.hintArrowId,
                    world = world,
                    arrowSkin = arrowSkin,
                    boardTheme = boardTheme,
                    particleEffect = particleEffect,
                    specialFx = specialFx,
                    onArrowTap = onArrowTap,
                )
            }

            // Bottom Gameplay Controls (No banners!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TactileButton(
                    text = "Restart",
                    icon = Icons.Rounded.Refresh,
                    containerColor = Color(0xFF475569),
                    height = 52.dp,
                    onClick = onRestartClick,
                    modifier = Modifier.weight(1f),
                    testTag = "restart_button",
                )
                val hintLabel = if (uiState.prefs.hintsOwned > 0) {
                    "Hint (${uiState.prefs.hintsOwned})"
                } else {
                    "Hint (${LivesManager.HINT_COST})"
                }
                TactileButton(
                    text = hintLabel,
                    icon = Icons.Rounded.Lightbulb,
                    containerColor = AmberGold,
                    contentColor = Color(0xFF2B1B00),
                    height = 52.dp,
                    onClick = onHintClick,
                    modifier = Modifier.weight(1.25f),
                    testTag = "hint_button",
                )
                Surface(
                    onClick = { onFreeHintAdClick(activity) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(52.dp)
                        .border(1.5.dp, CobaltPrimary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .testTag("free_hint_ad_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = "Watch ad for free hint",
                            tint = CobaltPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // Pause Overlay Dialog
        if (gameState.isPaused && !gameState.isVictory) {
            Dialog(onDismissRequest = { onPauseToggle(false) }) {
                TactileCard(cornerRadius = 26.dp, bevelDepth = 5.dp) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Paused",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Mistakes: ${gameState.mistakes} • ${gameState.remainingArrows.size} arrows left",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(20.dp))
                        TactileButton(
                            text = "Resume",
                            icon = Icons.Rounded.PlayArrow,
                            containerColor = EmeraldMint,
                            onClick = { onPauseToggle(false) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "resume_button",
                        )
                        Spacer(Modifier.height(10.dp))
                        TactileButton(
                            text = "Restart",
                            icon = Icons.Rounded.Refresh,
                            containerColor = CobaltPrimary,
                            onClick = {
                                onPauseToggle(false)
                                onRestartClick()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        TactileButton(
                            text = "Exit Level",
                            containerColor = Color(0xFF475569),
                            onClick = {
                                onPauseToggle(false)
                                onBack()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // Victory Celebration Dialog
        androidx.compose.animation.AnimatedVisibility(
            visible = gameState.isVictory,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut(),
        ) {
            Dialog(onDismissRequest = {}) {
                TactileCard(cornerRadius = 28.dp, bevelDepth = 6.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(AmberGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (level.isDaily) "Daily Clear!" else "Level Clear!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        StarRow(stars = gameState.starsEarned, starSize = 36.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (gameState.mistakes == 0) "Flawless! Zero mistakes" else "Mistakes: ${gameState.mistakes}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (gameState.mistakes == 0) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = AmberGold.copy(alpha = 0.16f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (gameState.doubledCoinsClaimed) {
                                        "+${gameState.coinsEarned * 2} Coins (2x!)"
                                    } else {
                                        "+${gameState.coinsEarned} Coins"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        if (gameState.newlyUnlockedWorldId != null) {
                            val unlockedWorld = WorldCatalog.byId(gameState.newlyUnlockedWorldId)
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = unlockedWorld.primary.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = "World Unlocked: ${unlockedWorld.name}!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = unlockedWorld.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        if (!gameState.doubledCoinsClaimed) {
                            TactileButton(
                                text = "Watch Ad • 2x Coins",
                                icon = Icons.Rounded.VideoLibrary,
                                containerColor = AmberGold,
                                contentColor = Color(0xFF2B1B00),
                                height = 50.dp,
                                onClick = { onDoubleCoinsClick(activity) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "double_coins_ad_button",
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        TactileButton(
                            text = if (level.isDaily || level.id >= 1000) "Continue" else "Next Level",
                            icon = Icons.Rounded.PlayArrow,
                            containerColor = EmeraldMint,
                            height = 56.dp,
                            onClick = { onNextAfterVictory(activity) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "next_level_button",
                        )
                    }
                }
            }
        }
    }
}

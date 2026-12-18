package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.AdaptiveBannerAd
import com.example.domain.WorldCatalog
import com.example.ui.components.ArrowMindLogo
import com.example.ui.components.CoinsBadge
import com.example.ui.components.LivesBadge
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.viewmodel.AppUiState

@Composable
fun MainMenuScreen(
    uiState: AppUiState,
    canRequestAds: Boolean,
    onContinueClick: () -> Unit,
    onPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onDailyClick: () -> Unit,
    onShopClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLivesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentLevel = uiState.prefs.currentLevel.coerceIn(1, 1000)
    val currentWorld = WorldCatalog.forLevel(currentLevel)
    val floatTransition = rememberInfiniteTransition(label = "logo_float")
    val floatY by floatTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo_y",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top HUD bar: Profile, Lives, Coins
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                onClick = onProfileClick,
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("profile_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 6.dp, end = 12.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_emblem),
                        contentDescription = "Player profile avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, AmberGold, CircleShape),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = uiState.prefs.playerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LivesBadge(livesState = uiState.livesState, onClick = onLivesClick)
                CoinsBadge(coins = uiState.prefs.coins, onClick = onShopClick)
            }
        }

        // Scrollable centerpiece
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))

            // Animated ArrowMind Logo
            ArrowMindLogo(
                modifier = Modifier
                    .offset(y = floatY.dp)
                    .padding(vertical = 8.dp),
            )

            Spacer(Modifier.height(10.dp))

            // Hero Artwork Card with live progression pill
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                bevelDepth = 5.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_menu_hero),
                        contentDescription = "ArrowMind floating ceramic arrow tiles banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xFF0E1424).copy(alpha = 0.72f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "WORLD ${currentWorld.id} • ${currentWorld.name.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold,
                        )
                        Text(
                            text = "Level $currentLevel of 1,000",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0E1424).copy(alpha = 0.75f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${uiState.stats.totalStars}",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Primary Continue Button
            TactileButton(
                text = "Continue  •  Level $currentLevel",
                icon = Icons.Rounded.PlayArrow,
                containerColor = CobaltPrimary,
                height = 60.dp,
                onClick = onContinueClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "continue_button",
            )

            Spacer(Modifier.height(12.dp))

            // Play / Worlds Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TactileButton(
                    text = "Play",
                    icon = Icons.Rounded.PlayArrow,
                    containerColor = EmeraldMint,
                    height = 52.dp,
                    onClick = onPlayClick,
                    modifier = Modifier.weight(1f),
                    testTag = "play_button",
                )
                TactileButton(
                    text = "Worlds",
                    icon = Icons.Rounded.GridView,
                    containerColor = currentWorld.primary,
                    height = 52.dp,
                    onClick = onLevelsClick,
                    modifier = Modifier.weight(1f),
                    testTag = "levels_button",
                )
            }

            Spacer(Modifier.height(16.dp))

            // 2x2 Tactile Feature Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuFeatureTile(
                    title = "Daily",
                    subtitle = if (uiState.prefs.dailyStreak > 0) "${uiState.prefs.dailyStreak}d streak" else "Fresh puzzle",
                    icon = Icons.Rounded.CalendarMonth,
                    accent = CoralRose,
                    badge = if (uiState.dailyRecords[uiState.todayKey]?.completed != true) "NEW" else null,
                    onClick = onDailyClick,
                    modifier = Modifier.weight(1f),
                    testTag = "daily_button",
                )
                MenuFeatureTile(
                    title = "Shop",
                    subtitle = "60 cosmetics",
                    icon = Icons.Rounded.Storefront,
                    accent = AmberGold,
                    onClick = onShopClick,
                    modifier = Modifier.weight(1f),
                    testTag = "shop_button",
                )
            }

            Spacer(Modifier.height(12.dp))

            val claimableCount = uiState.achievementRecords.values.count { it.unlocked && !it.claimed }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuFeatureTile(
                    title = "Badges",
                    subtitle = "${uiState.achievementRecords.values.count { it.unlocked }}/42 unlocked",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = Color(0xFF7C3AED),
                    badge = if (claimableCount > 0) "$claimableCount" else null,
                    onClick = onAchievementsClick,
                    modifier = Modifier.weight(1f),
                    testTag = "achievements_button",
                )
                MenuFeatureTile(
                    title = "Settings",
                    subtitle = "Audio & theme",
                    icon = Icons.Rounded.Settings,
                    accent = Color(0xFF475569),
                    onClick = onSettingsClick,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_button",
                )
            }

            Spacer(Modifier.height(16.dp))
        }

        // Non-gameplay Adaptive Banner safely above system navigation bar
        AdaptiveBannerAd(
            canRequestAds = canRequestAds,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun MenuFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    testTag: String? = null,
) {
    TactileCard(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        bevelDepth = 4.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CoralRose,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

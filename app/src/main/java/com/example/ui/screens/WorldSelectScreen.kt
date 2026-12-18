package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DifficultyBand
import com.example.domain.WorldCatalog
import com.example.domain.WorldInfo
import com.example.ui.components.LivesBadge
import com.example.ui.components.StarRow
import com.example.ui.components.TactileCard
import com.example.ui.components.darkenColor
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.viewmodel.AppUiState

@Composable
fun WorldSelectScreen(
    uiState: AppUiState,
    initialWorldId: Int,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    onLivesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedWorld by remember(initialWorldId) { mutableStateOf<WorldInfo?>(null) }

    BackHandler {
        if (selectedWorld != null) {
            selectedWorld = null
        } else {
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (selectedWorld != null) selectedWorld = null else onBack()
                },
                modifier = Modifier.testTag("world_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedWorld?.name ?: "10 Worlds • 1,000 Levels",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (selectedWorld != null) {
                        "Levels ${selectedWorld!!.startLevel}–${selectedWorld!!.endLevel}"
                    } else {
                        "${uiState.stats.totalLevelsCompleted}/1,000 cleared • ${uiState.stats.totalStars} stars"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LivesBadge(livesState = uiState.livesState, onClick = onLivesClick)
        }

        AnimatedContent(
            targetState = selectedWorld,
            label = "world_or_grid",
            modifier = Modifier.weight(1f),
        ) { world ->
            if (world == null) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item {
                        TactileCard(cornerRadius = 22.dp, bevelDepth = 4.dp) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_worlds_banner),
                                    contentDescription = "Panoramic themed puzzle worlds",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF0E1424).copy(alpha = 0.72f), Color.Transparent),
                                            ),
                                        ),
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(16.dp),
                                ) {
                                    Text(
                                        text = "JOURNEY PROGRESS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberGold,
                                    )
                                    Text(
                                        text = "${(uiState.stats.totalLevelsCompleted / 10)}% Complete",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Worlds 1–2 Safe Mode • World 3+ Quest Lives",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }
                    }

                    items(WorldCatalog.worlds, key = { it.id }) { item ->
                        val unlocked = uiState.prefs.highestUnlockedLevel >= item.startLevel
                        val clearedCount = uiState.stats.worldCompletedCounts[item.id] ?: 0
                        val worldStars = uiState.levelRecords.values
                            .filter { it.worldId == item.id }
                            .sumOf { it.bestStars }
                        WorldCardItem(
                            world = item,
                            unlocked = unlocked,
                            clearedCount = clearedCount,
                            worldStars = worldStars,
                            onClick = { if (unlocked) selectedWorld = item },
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            } else {
                val levelIds = remember(world.id) { (world.startLevel..world.endLevel).toList() }
                Column(modifier = Modifier.fillMaxSize()) {
                    // World mode info strip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (world.strictLives) CoralRose.copy(alpha = 0.14f) else EmeraldMint.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (world.strictLives) CoralRose else EmeraldMint,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (world.strictLives) {
                                    "Quest Mode: Blocked taps cost 1 life • ${DifficultyBand.forLevel(world.startLevel).label}+"
                                } else {
                                    "Safe Mode: Blocked taps never cost lives"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(levelIds, key = { it }) { levelId ->
                            val rec = uiState.levelRecords[levelId]
                            val unlocked = levelId <= uiState.prefs.highestUnlockedLevel
                            val isCurrent = levelId == uiState.prefs.currentLevel
                            LevelTileCell(
                                levelId = levelId,
                                unlocked = unlocked,
                                completed = rec?.completed == true,
                                stars = rec?.bestStars ?: 0,
                                isCurrent = isCurrent,
                                accentColor = world.primary,
                                onClick = { if (unlocked) onSelectLevel(levelId) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldCardItem(
    world: WorldInfo,
    unlocked: Boolean,
    clearedCount: Int,
    worldStars: Int,
    onClick: () -> Unit,
) {
    val progress = clearedCount / 100f
    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_card_${world.id}")
            .clickable(enabled = unlocked, onClick = onClick),
        cornerRadius = 22.dp,
        bevelDepth = 4.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (unlocked) {
                        Brush.horizontalGradient(
                            listOf(world.primary, darkenColor(world.secondary, 0.9f)),
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(Color(0xFF475569), Color(0xFF334155)),
                        )
                    },
                )
                .padding(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "WORLD ${world.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                            if (clearedCount >= 100) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = AmberGold,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = world.name,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                            color = Color.White,
                        )
                        Text(
                            text = if (unlocked) world.tagline else "Reach Level ${world.startLevel} to unlock",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }

                    if (unlocked) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.25f),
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
                                    text = "$worldStars/300",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = Color.White,
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = AmberGold,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Text(
                        text = "$clearedCount/100",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelTileCell(
    levelId: Int,
    unlocked: Boolean,
    completed: Boolean,
    stars: Int,
    isCurrent: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val bg = when {
        completed -> accentColor
        isCurrent -> AmberGold
        unlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val fg = when {
        completed || isCurrent -> Color.White
        unlocked -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    val shape = RoundedCornerShape(15.dp)

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .testTag("level_tile_$levelId")
            .clip(shape)
            .background(bg)
            .border(
                width = if (isCurrent) 2.5.dp else 1.dp,
                color = if (isCurrent) Color.White else Color.Black.copy(alpha = 0.08f),
                shape = shape,
            )
            .clickable(enabled = unlocked, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (!unlocked) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Level $levelId locked",
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "$levelId",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (levelId >= 1000) 12.sp else 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = fg,
                )
                if (completed) {
                    StarRow(stars = stars, starSize = 11.dp)
                }
            }
        }
    }
}

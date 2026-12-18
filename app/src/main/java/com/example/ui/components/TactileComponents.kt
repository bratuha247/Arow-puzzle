package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AchievementDef
import com.example.domain.LivesState
import com.example.domain.ShopItem
import com.example.domain.WorldInfo
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import kotlin.math.cos
import kotlin.math.sin

fun darkenColor(color: Color, factor: Float = 0.72f): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha,
)

fun lightenColor(color: Color, factor: Float = 0.25f): Color = Color(
    red = (color.red + (1f - color.red) * factor).coerceIn(0f, 1f),
    green = (color.green + (1f - color.green) * factor).coerceIn(0f, 1f),
    blue = (color.blue + (1f - color.blue) * factor).coerceIn(0f, 1f),
    alpha = color.alpha,
)

/**
 * Full-screen atmospheric backdrop matching the active WorldInfo or equipped Background skin.
 */
@Composable
fun WorldAtmosphericBackground(
    world: WorldInfo,
    backgroundSkin: ShopItem,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val (topColor, bottomColor, accentColor) = if (backgroundSkin.styleCode == 0) {
        if (isDarkTheme && world.bgTop.luminance() > 0.45f) {
            Triple(
                darkenColor(world.primary, 0.24f),
                darkenColor(world.secondary, 0.14f),
                world.primary,
            )
        } else {
            Triple(world.bgTop, world.bgBottom, world.primary)
        }
    } else {
        Triple(backgroundSkin.primaryColor, backgroundSkin.secondaryColor, backgroundSkin.accentColor)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topColor, bottomColor))),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Soft layered ambient halos
            drawCircle(
                color = accentColor.copy(alpha = 0.14f),
                radius = w * 0.55f,
                center = Offset(w * 0.12f, h * 0.12f),
            )
            drawCircle(
                color = Color.White.copy(alpha = if (topColor.luminance() > 0.4f) 0.26f else 0.06f),
                radius = w * 0.45f,
                center = Offset(w * 0.88f, h * 0.78f),
            )
            // Subtle floating geometric diamond & arrow motifs
            val motifColor = Color.White.copy(alpha = if (topColor.luminance() > 0.4f) 0.22f else 0.07f)
            val spots = listOf(
                Triple(0.14f, 0.28f, 22f),
                Triple(0.84f, 0.22f, 28f),
                Triple(0.20f, 0.72f, 34f),
                Triple(0.82f, 0.56f, 20f),
                Triple(0.50f, 0.10f, 18f),
                Triple(0.66f, 0.88f, 26f),
            )
            spots.forEachIndexed { idx, (fx, fy, r) ->
                val cx = w * fx
                val cy = h * fy
                rotate(degrees = (idx * 35f + 15f), pivot = Offset(cx, cy)) {
                    val path = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(path, color = motifColor, style = Fill)
                }
            }
            if (topColor.luminance() < 0.25f) {
                for (i in 0..18) {
                    val sx = ((i * 73) % 100) / 100f * w
                    val sy = ((i * 41 + 17) % 100) / 100f * h
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f + (i % 3) * 0.1f),
                        radius = (2f + (i % 3)),
                        center = Offset(sx, sy),
                    )
                }
            }
        }
        content()
    }
}

/**
 * Tactile 2.5D pill button with thick bottom bevel and spring press-down animation.
 */
@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    bevelDepth: Dp = 5.dp,
    cornerRadius: Dp = 20.dp,
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) bevelDepth - 1.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btn_offset",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btn_scale",
    )

    val topFace = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)
    val lipColor = if (enabled) darkenColor(containerColor, 0.72f) else darkenColor(containerColor, 0.5f).copy(alpha = 0.45f)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .height(height + bevelDepth)
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.3f)),
                onClick = onClick,
            ),
    ) {
        // Bottom 2.5D bevel base
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(lipColor),
        )
        // Top tactile face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(lightenColor(topFace, 0.14f), topFace),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = if (enabled) 0.34f else 0.1f),
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Elevated sculpted ceramic card container.
 */
@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    shadowColor: Color = MaterialTheme.colorScheme.outlineVariant,
    cornerRadius: Dp = 22.dp,
    bevelDepth: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.padding(bottom = bevelDepth)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = bevelDepth)
                .clip(shape)
                .background(shadowColor.copy(alpha = 0.65f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(backgroundColor)
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = if (backgroundColor.luminance() > 0.5f) 0.85f else 0.12f),
                    shape = shape,
                ),
            content = content,
        )
    }
}

@Composable
fun LivesBadge(
    livesState: LivesState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 4.dp,
        modifier = modifier
            .height(48.dp)
            .testTag("lives_badge")
            .semantics { contentDescription = "Lives: ${livesState.lives} of ${livesState.maxLives}" },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = CoralRose,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(5.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = "${livesState.lives}/${livesState.maxLives}",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (!livesState.isFull) {
                    Text(
                        text = livesState.formattedCountdown(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CoralRose,
                    )
                }
            }
        }
    }
}

@Composable
fun CoinsBadge(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 4.dp,
        modifier = modifier
            .height(48.dp)
            .testTag("coins_badge")
            .semantics { contentDescription = "Coins: $coins" },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = formatCompactNumber(coins),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun StarRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (i <= stars) AmberGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                modifier = Modifier.size(starSize),
            )
        }
    }
}

/**
 * Animated sculpted ArrowMind logo with floating ceramic arrow and glowing gem core.
 */
@Composable
fun ArrowMindLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 46.dp else 64.dp)
                .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF192A58), Color(0xFF2B438F)),
                    ),
                )
                .border(2.dp, AmberGold.copy(alpha = 0.8f), RoundedCornerShape(if (compact) 14.dp else 20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(if (compact) 8.dp else 11.dp)) {
                val w = size.width
                val h = size.height
                rotate(degrees = 45f, pivot = Offset(w / 2f, h / 2f)) {
                    val arrow = Path().apply {
                        moveTo(w * 0.5f, h * 0.04f)
                        lineTo(w * 0.90f, h * 0.48f)
                        lineTo(w * 0.68f, h * 0.48f)
                        lineTo(w * 0.68f, h * 0.92f)
                        lineTo(w * 0.32f, h * 0.92f)
                        lineTo(w * 0.32f, h * 0.48f)
                        lineTo(w * 0.10f, h * 0.48f)
                        close()
                    }
                    drawPath(arrow, Color.White)
                    // Inner glowing puzzle gem
                    val gem = Path().apply {
                        moveTo(w * 0.5f, h * 0.36f)
                        lineTo(w * 0.62f, h * 0.58f)
                        lineTo(w * 0.5f, h * 0.78f)
                        lineTo(w * 0.38f, h * 0.58f)
                        close()
                    }
                    drawPath(gem, Brush.verticalGradient(listOf(Color(0xFF38BDF8), AmberGold)))
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "ArrowMind",
                style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "PUZZLE QUEST",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun AchievementToastBanner(
    achievement: AchievementDef?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = achievement != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier,
    ) {
        if (achievement != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF141B2D),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, AmberGold.copy(alpha = 0.85f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AmberGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACHIEVEMENT UNLOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold,
                        )
                        Text(
                            text = achievement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "+${achievement.coinReward}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold,
                    )
                }
            }
        }
    }
}

fun formatCompactNumber(value: Int): String = when {
    value >= 1_000_000 -> "%.1fM".format(value / 1_000_000f)
    value >= 10_000 -> "%.1fK".format(value / 1_000f)
    else -> value.toString()
}

fun drawStarPolygon(
    path: Path,
    cx: Float,
    cy: Float,
    outerRadius: Float,
    innerRadius: Float,
    points: Int = 5,
) {
    path.reset()
    val angleStep = Math.PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * angleStep - Math.PI / 2.0
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}

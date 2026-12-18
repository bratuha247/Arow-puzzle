package com.example.ui.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.domain.ArrowCell
import com.example.domain.Direction
import com.example.domain.LevelData
import com.example.domain.ShopItem
import com.example.domain.WorldInfo
import com.example.ui.components.darkenColor
import com.example.ui.components.drawStarPolygon
import com.example.ui.components.lightenColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Immutable
data class FlyingArrowAnim(
    val arrow: ArrowCell,
    val startTimeMs: Long,
    val durationMs: Long = 380L,
)

@Immutable
data class BlockedShakeAnim(
    val arrowId: Int,
    val blockerId: Int,
    val startTimeMs: Long,
    val durationMs: Long = 460L,
)

@Immutable
private data class ParticleDot(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val rotation: Float,
    val vRot: Float,
    val birthMs: Long,
    val lifeMs: Long,
    val styleCode: Int,
)

@Immutable
private data class RippleWave(
    val cx: Float,
    val cy: Float,
    val birthMs: Long,
    val lifeMs: Long,
    val color: Color,
    val doubleRing: Boolean,
)

/**
 * High-FPS tactile 2.5D Canvas puzzle board renderer.
 * Supports:
 * - Accurate responsive hit-testing across any portrait screen size
 * - Shaped board masks (Rectangle, Diamond, Cross, Ring, Frame, Octagon, Hourglass, etc.)
 * - All 20 Arrow Skins, 10 Board Themes, 10 Particle Effects, 10 Special FX
 * - Smooth exit flights with speed trails & ripples
 * - Blocked shake + blocker warning pulse
 * - Animated golden Hint sightline to the board exit
 */
@Composable
fun PuzzleBoardCanvas(
    level: LevelData,
    remainingArrows: List<ArrowCell>,
    flyingArrows: List<FlyingArrowAnim>,
    blockedAnim: BlockedShakeAnim?,
    hintArrowId: Int?,
    world: WorldInfo,
    arrowSkin: ShopItem,
    boardTheme: ShopItem,
    particleEffect: ShopItem,
    specialFx: ShopItem,
    onArrowTap: (ArrowCell) -> Unit,
    modifier: Modifier = Modifier,
) {
    var frameMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var particles by remember(level.id) { mutableStateOf(emptyList<ParticleDot>()) }
    var ripples by remember(level.id) { mutableStateOf(emptyList<RippleWave>()) }
    var spawnedFlyIds by remember(level.id) { mutableStateOf(emptySet<Int>()) }
    var lastBoardMetrics by remember { mutableStateOf(BoardMetrics.Empty) }

    // Continuous lightweight frame clock for particles, hint pulse, exit flights, and blocked shakes
    LaunchedEffect(level.id) {
        while (true) {
            withFrameNanos { nanos ->
                val now = nanos / 1_000_000L
                frameMs = now
                if (particles.isNotEmpty()) {
                    particles = particles.filter { (now - it.birthMs) < it.lifeMs }
                }
                if (ripples.isNotEmpty()) {
                    ripples = ripples.filter { (now - it.birthMs) < it.lifeMs }
                }
            }
        }
    }

    // Spawn particles & FX ripples whenever a new arrow begins flying out
    LaunchedEffect(flyingArrows) {
        val metrics = lastBoardMetrics
        if (metrics.cellSize <= 0f) return@LaunchedEffect
        val newParticles = ArrayList<ParticleDot>()
        val newRipples = ArrayList<RippleWave>()
        val updatedIds = spawnedFlyIds.toMutableSet()
        val now = frameMs

        for (fly in flyingArrows) {
            if (fly.arrow.id in updatedIds) continue
            updatedIds.add(fly.arrow.id)
            val cx = metrics.originX + fly.arrow.col * metrics.step + metrics.cellSize / 2f
            val cy = metrics.originY + fly.arrow.row * metrics.step + metrics.cellSize / 2f
            val rng = Random(fly.arrow.id * 97 + now)
            val palette = listOf(
                particleEffect.primaryColor,
                particleEffect.secondaryColor,
                particleEffect.accentColor,
                colorForArrow(fly.arrow, arrowSkin),
            )
            repeat(18) {
                val angle = rng.nextDouble(0.0, PI * 2.0)
                val speed = rng.nextFloat() * 0.34f + 0.12f
                val dirBoostX = fly.arrow.direction.dx * 0.18f
                val dirBoostY = fly.arrow.direction.dy * 0.18f
                newParticles.add(
                    ParticleDot(
                        x = cx,
                        y = cy,
                        vx = cos(angle).toFloat() * speed + dirBoostX,
                        vy = sin(angle).toFloat() * speed + dirBoostY,
                        size = metrics.cellSize * (0.08f + rng.nextFloat() * 0.08f),
                        color = palette[rng.nextInt(palette.size)],
                        rotation = rng.nextFloat() * 360f,
                        vRot = (rng.nextFloat() - 0.5f) * 0.8f,
                        birthMs = now,
                        lifeMs = 480L + rng.nextLong(260L),
                        styleCode = particleEffect.styleCode,
                    ),
                )
            }
            if (specialFx.styleCode in listOf(1, 3, 4, 6, 8, 9)) {
                newRipples.add(
                    RippleWave(
                        cx = cx,
                        cy = cy,
                        birthMs = now,
                        lifeMs = 560L,
                        color = specialFx.primaryColor,
                        doubleRing = specialFx.styleCode in listOf(6, 9),
                    ),
                )
            }
        }
        if (newParticles.isNotEmpty()) particles = particles + newParticles
        if (newRipples.isNotEmpty()) ripples = ripples + newRipples
        spawnedFlyIds = updatedIds
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = "ArrowMind puzzle board with ${remainingArrows.size} arrows remaining" }
            .pointerInput(level.id, remainingArrows, flyingArrows) {
                detectTapGestures { offset ->
                    val m = computeMetrics(size.width.toFloat(), size.height.toFloat(), level.rows, level.cols)
                    lastBoardMetrics = m
                    val col = ((offset.x - m.originX) / m.step).toInt()
                    val row = ((offset.y - m.originY) / m.step).toInt()
                    if (row in 0 until level.rows && col in 0 until level.cols) {
                        val hit = remainingArrows.firstOrNull { it.row == row && it.col == col }
                        if (hit != null && flyingArrows.none { it.arrow.id == hit.id }) {
                            onArrowTap(hit)
                        }
                    }
                }
            },
    ) {
        val m = computeMetrics(size.width, size.height, level.rows, level.cols)
        lastBoardMetrics = m
        val now = frameMs

        // Resolve board plate colors from BoardTheme or active World
        val boardTop = if (boardTheme.styleCode == 0) world.boardSurface else boardTheme.primaryColor
        val boardBottom = if (boardTheme.styleCode == 0) darkenColor(world.boardSurface, 0.90f) else boardTheme.secondaryColor
        val boardAccent = if (boardTheme.styleCode == 0) world.primary else boardTheme.accentColor
        val isDarkBoard = boardTop.luminance() < 0.35f

        val boardPad = m.cellSize * 0.28f
        val plateLeft = m.originX - boardPad
        val plateTop = m.originY - boardPad
        val plateW = m.gridWidth + boardPad * 2f
        val plateH = m.gridHeight + boardPad * 2f
        val plateRadius = CornerRadius(m.cellSize * 0.36f, m.cellSize * 0.36f)

        // Contact shadow beneath the 2.5D board plate
        drawRoundRect(
            color = Color.Black.copy(alpha = if (isDarkBoard) 0.42f else 0.16f),
            topLeft = Offset(plateLeft + 4f, plateTop + m.cellSize * 0.20f),
            size = Size(plateW, plateH),
            cornerRadius = plateRadius,
        )
        // Lower extruded board thickness
        drawRoundRect(
            color = darkenColor(boardBottom, 0.78f),
            topLeft = Offset(plateLeft, plateTop + m.cellSize * 0.11f),
            size = Size(plateW, plateH),
            cornerRadius = plateRadius,
        )
        // Board top ceramic surface
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(boardTop, boardBottom),
                startY = plateTop,
                endY = plateTop + plateH,
            ),
            topLeft = Offset(plateLeft, plateTop),
            size = Size(plateW, plateH),
            cornerRadius = plateRadius,
        )
        // Subtle inner rim highlight
        drawRoundRect(
            color = if (boardTheme.styleCode in listOf(6, 8, 9)) boardAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = if (isDarkBoard) 0.16f else 0.85f),
            topLeft = Offset(plateLeft + 2f, plateTop + 2f),
            size = Size(plateW - 4f, plateH - 4f),
            cornerRadius = plateRadius,
            style = Stroke(width = if (boardTheme.styleCode in listOf(6, 8, 9)) 3f else 2f),
        )

        // Recessed empty wells strictly for active shape-mask positions
        val wellColor = if (isDarkBoard) Color.White.copy(alpha = 0.06f) else boardAccent.copy(alpha = 0.10f)
        val wellBorder = if (isDarkBoard) Color.White.copy(alpha = 0.10f) else boardAccent.copy(alpha = 0.16f)
        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                if (!level.isCellActive(r, c)) continue
                val wx = m.originX + c * m.step
                val wy = m.originY + r * m.step
                drawRoundRect(
                    color = wellColor,
                    topLeft = Offset(wx + 2f, wy + 2f),
                    size = Size(m.cellSize - 4f, m.cellSize - 4f),
                    cornerRadius = CornerRadius(m.cellSize * 0.22f, m.cellSize * 0.22f),
                )
                drawRoundRect(
                    color = wellBorder,
                    topLeft = Offset(wx + 2f, wy + 2f),
                    size = Size(m.cellSize - 4f, m.cellSize - 4f),
                    cornerRadius = CornerRadius(m.cellSize * 0.22f, m.cellSize * 0.22f),
                    style = Stroke(width = 1.5f),
                )
            }
        }

        // Expanding ripples behind tiles
        for (rip in ripples) {
            val p = ((now - rip.birthMs).toFloat() / rip.lifeMs).coerceIn(0f, 1f)
            val radius = m.cellSize * (0.4f + p * 1.45f)
            drawCircle(
                color = rip.color.copy(alpha = (1f - p) * 0.45f),
                radius = radius,
                center = Offset(rip.cx, rip.cy),
                style = Stroke(width = (1f - p) * 8f + 1f),
            )
            if (rip.doubleRing && p > 0.18f) {
                val p2 = ((p - 0.18f) / 0.82f).coerceIn(0f, 1f)
                drawCircle(
                    color = Color.White.copy(alpha = (1f - p2) * 0.35f),
                    radius = m.cellSize * (0.3f + p2 * 1.05f),
                    center = Offset(rip.cx, rip.cy),
                    style = Stroke(width = (1f - p2) * 5f + 1f),
                )
            }
        }

        // Hint sightline lane behind the hinted arrow
        val hintArrow = if (hintArrowId != null) remainingArrows.firstOrNull { it.id == hintArrowId } else null
        if (hintArrow != null) {
            val pulse = 0.5f + 0.5f * sin(now / 150.0).toFloat()
            val startX = m.originX + hintArrow.col * m.step + m.cellSize / 2f
            val startY = m.originY + hintArrow.row * m.step + m.cellSize / 2f
            val endX = when (hintArrow.direction) {
                Direction.RIGHT -> plateLeft + plateW + m.cellSize * 0.35f
                Direction.LEFT -> plateLeft - m.cellSize * 0.35f
                else -> startX
            }
            val endY = when (hintArrow.direction) {
                Direction.DOWN -> plateTop + plateH + m.cellSize * 0.35f
                Direction.UP -> plateTop - m.cellSize * 0.35f
                else -> startY
            }
            drawLine(
                color = Color(0xFFF5A623).copy(alpha = 0.45f + pulse * 0.4f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = m.cellSize * 0.14f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), -(now / 6f) % 32f),
            )
        }

        // Active stationary / shaking arrows
        val shakeElapsed = blockedAnim?.let { now - it.startTimeMs } ?: Long.MAX_VALUE
        val shakeActive = blockedAnim != null && shakeElapsed in 0..blockedAnim.durationMs

        for (arrow in remainingArrows) {
            val baseX = m.originX + arrow.col * m.step
            val baseY = m.originY + arrow.row * m.step
            var dx = 0f
            var dy = 0f
            var warningFlash = 0f
            var isBlockerPulse = false

            if (shakeActive && blockedAnim != null) {
                val p = shakeElapsed.toFloat() / blockedAnim.durationMs
                if (arrow.id == blockedAnim.arrowId) {
                    val wobble = sin(p * PI * 6.0).toFloat() * (1f - p) * m.cellSize * 0.11f
                    val nudge = sin(p * PI).toFloat() * m.cellSize * 0.08f
                    dx = arrow.direction.dx * nudge + (if (arrow.direction.dx == 0) wobble else 0f)
                    dy = arrow.direction.dy * nudge + (if (arrow.direction.dy == 0) wobble else 0f)
                    warningFlash = (1f - p) * 0.55f
                } else if (arrow.id == blockedAnim.blockerId) {
                    isBlockerPulse = true
                    warningFlash = (1f - p) * 0.38f
                }
            }

            val isHinted = hintArrowId == arrow.id
            val pulse = if (isHinted) 0.5f + 0.5f * sin(now / 150.0).toFloat() else 0f

            drawArrowTile(
                topLeft = Offset(baseX + dx, baseY + dy),
                tileSize = m.cellSize,
                arrow = arrow,
                skin = arrowSkin,
                alpha = 1f,
                warningFlash = warningFlash,
                isHinted = isHinted,
                hintPulse = pulse,
                isBlockerOutline = isBlockerPulse,
                scaleFactor = if (isHinted) 1f + pulse * 0.045f else 1f,
            )
        }

        // Flying exiting arrows + Special FX trails
        for (fly in flyingArrows) {
            val elapsed = (now - fly.startTimeMs).coerceAtLeast(0L)
            val p = (elapsed.toFloat() / fly.durationMs).coerceIn(0f, 1f)
            val eased = p * p * (1.8f - 0.8f * p) // crisp acceleration outward
            val travel = maxOf(size.width, size.height) * 0.85f * eased
            val baseX = m.originX + fly.arrow.col * m.step
            val baseY = m.originY + fly.arrow.row * m.step
            val curX = baseX + fly.arrow.direction.dx * travel
            val curY = baseY + fly.arrow.direction.dy * travel
            val cx = curX + m.cellSize / 2f
            val cy = curY + m.cellSize / 2f
            val startCx = baseX + m.cellSize / 2f
            val startCy = baseY + m.cellSize / 2f

            // FX trail streak behind flying arrow
            val trailAlpha = (1f - p) * 0.72f
            val trailColor = when (specialFx.styleCode) {
                7 -> Color(0xFFEC4899)
                3 -> Color(0xFFF5A623)
                4 -> Color(0xFF22D3EE)
                8 -> Color(0xFFF97316)
                9 -> Color(0xFF818CF8)
                else -> colorForArrow(fly.arrow, arrowSkin)
            }
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, trailColor.copy(alpha = trailAlpha)),
                    start = Offset(startCx, startCy),
                    end = Offset(cx, cy),
                ),
                start = Offset(startCx, startCy),
                end = Offset(cx, cy),
                strokeWidth = m.cellSize * (if (specialFx.styleCode in listOf(2, 4, 7, 9)) 0.42f else 0.24f) * (1f - p * 0.4f),
                cap = StrokeCap.Round,
            )

            drawArrowTile(
                topLeft = Offset(curX, curY),
                tileSize = m.cellSize,
                arrow = fly.arrow,
                skin = arrowSkin,
                alpha = (1f - p * 0.5f).coerceIn(0f, 1f),
                warningFlash = 0f,
                isHinted = false,
                hintPulse = 0f,
                isBlockerOutline = false,
                scaleFactor = 1.06f - p * 0.14f,
            )
        }

        // Burst particles across all 10 particle styles
        drawParticles(particles, now)
    }
}

internal fun colorForArrow(arrow: ArrowCell, skin: ShopItem): Color = when (skin.styleCode) {
    0 -> when (arrow.direction) {
        Direction.UP -> Color(0xFF3B5BFF)
        Direction.RIGHT -> Color(0xFF14B881)
        Direction.DOWN -> Color(0xFFF5A623)
        Direction.LEFT -> Color(0xFFEF476F)
    }
    16 -> when (arrow.accentIndex % 3) {
        0 -> skin.primaryColor
        1 -> skin.secondaryColor
        else -> skin.accentColor
    }
    else -> when (arrow.accentIndex % 2) {
        0 -> skin.primaryColor
        else -> Color(
            red = (skin.primaryColor.red * 0.78f + skin.secondaryColor.red * 0.22f).coerceIn(0f, 1f),
            green = (skin.primaryColor.green * 0.78f + skin.secondaryColor.green * 0.22f).coerceIn(0f, 1f),
            blue = (skin.primaryColor.blue * 0.78f + skin.secondaryColor.blue * 0.22f).coerceIn(0f, 1f),
        )
    }
}

internal fun DrawScope.drawArrowTile(
    topLeft: Offset,
    tileSize: Float,
    arrow: ArrowCell,
    skin: ShopItem,
    alpha: Float,
    warningFlash: Float,
    isHinted: Boolean,
    hintPulse: Float,
    isBlockerOutline: Boolean,
    scaleFactor: Float,
) {
    val drawSize = tileSize * scaleFactor
    val pad = (tileSize - drawSize) / 2f
    val left = topLeft.x + pad
    val top = topLeft.y + pad
    val bevel = drawSize * 0.11f
    val bodyH = drawSize - bevel
    val corner = CornerRadius(drawSize * 0.24f, drawSize * 0.24f)

    val baseColor = colorForArrow(arrow, skin)
    val isDarkTile = baseColor.luminance() < 0.35f
    val glyphColor = when (skin.styleCode) {
        7, 8, 9, 11, 18, 19 -> skin.accentColor
        17 -> Color(0xFF334155)
        else -> Color.White
    }

    // Contact shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.18f * alpha),
        topLeft = Offset(left + 1.5f, top + bevel + 2.5f),
        size = Size(drawSize, bodyH),
        cornerRadius = corner,
    )

    // Lower 2.5D bevel extrusion
    drawRoundRect(
        color = darkenColor(baseColor, 0.64f).copy(alpha = alpha),
        topLeft = Offset(left, top + bevel),
        size = Size(drawSize, bodyH),
        cornerRadius = corner,
    )

    // Sculpted ceramic top surface
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                lightenColor(baseColor, 0.20f).copy(alpha = alpha),
                baseColor.copy(alpha = alpha),
            ),
            startY = top,
            endY = top + bodyH,
        ),
        topLeft = Offset(left, top),
        size = Size(drawSize, bodyH),
        cornerRadius = corner,
    )

    // Optional neon/gold rim for premium skins
    val rimColor = when {
        warningFlash > 0.05f -> Color(0xFFFF4D6D).copy(alpha = warningFlash)
        isHinted -> Color(0xFFF5A623).copy(alpha = 0.7f + hintPulse * 0.3f)
        isBlockerOutline -> Color(0xFFFF4D6D)
        skin.styleCode in listOf(7, 8, 9, 10, 11, 18, 19) -> skin.accentColor.copy(alpha = 0.85f * alpha)
        else -> Color.White.copy(alpha = (if (isDarkTile) 0.22f else 0.48f) * alpha)
    }
    drawRoundRect(
        color = rimColor,
        topLeft = Offset(left + 1.5f, top + 1.5f),
        size = Size(drawSize - 3f, bodyH - 3f),
        cornerRadius = corner,
        style = Stroke(
            width = if (isHinted || isBlockerOutline || skin.styleCode in listOf(7, 8, 9, 19)) {
                drawSize * 0.065f
            } else {
                drawSize * 0.03f
            },
        ),
    )

    // Subtle warning coral overlay on blocked tap
    if (warningFlash > 0.01f) {
        drawRoundRect(
            color = Color(0xFFFF4D6D).copy(alpha = warningFlash * 0.42f),
            topLeft = Offset(left, top),
            size = Size(drawSize, bodyH),
            cornerRadius = corner,
        )
    }

    // Specular glossy pill sheen along top edge
    drawRoundRect(
        color = Color.White.copy(alpha = 0.26f * alpha),
        topLeft = Offset(left + drawSize * 0.14f, top + drawSize * 0.07f),
        size = Size(drawSize * 0.72f, bodyH * 0.18f),
        cornerRadius = CornerRadius(drawSize * 0.12f, drawSize * 0.12f),
    )

    // Directional arrow glyph (Up = 0°, Right = 90°, Down = 180°, Left = 270°)
    val cx = left + drawSize / 2f
    val cy = top + bodyH / 2f
    val r = drawSize * 0.28f

    rotate(degrees = arrow.direction.degrees, pivot = Offset(cx, cy)) {
        val glyphPath = when (skin.styleCode) {
            10, 15, 19 -> Path().apply {
                // Sleek faceted chevron/bolt arrow silhouette
                moveTo(cx, cy - r * 1.05f)
                lineTo(cx + r * 0.92f, cy + r * 0.25f)
                lineTo(cx + r * 0.38f, cy + r * 0.25f)
                lineTo(cx + r * 0.38f, cy + r * 0.92f)
                lineTo(cx, cy + r * 0.65f)
                lineTo(cx - r * 0.38f, cy + r * 0.92f)
                lineTo(cx - r * 0.38f, cy + r * 0.25f)
                lineTo(cx - r * 0.92f, cy + r * 0.25f)
                close()
            }
            else -> Path().apply {
                // Bold tactile classic arrow silhouette
                moveTo(cx, cy - r * 1.0f)
                lineTo(cx + r * 0.88f, cy - r * 0.02f)
                lineTo(cx + r * 0.34f, cy - r * 0.02f)
                lineTo(cx + r * 0.34f, cy + r * 0.88f)
                lineTo(cx - r * 0.34f, cy + r * 0.88f)
                lineTo(cx - r * 0.34f, cy - r * 0.02f)
                lineTo(cx - r * 0.88f, cy - r * 0.02f)
                close()
            }
        }
        // Subtle inner drop shadow under glyph for crispness
        drawPath(
            path = glyphPath,
            color = Color.Black.copy(alpha = 0.22f * alpha),
            style = Stroke(width = drawSize * 0.055f, join = StrokeJoin.Round),
        )
        drawPath(
            path = glyphPath,
            color = glyphColor.copy(alpha = alpha),
        )
    }

    // Golden pulsing corner indicator when hinted
    if (isHinted) {
        drawCircle(
            color = Color(0xFFF5A623).copy(alpha = 0.5f + hintPulse * 0.5f),
            radius = drawSize * (0.09f + hintPulse * 0.04f),
            center = Offset(left + drawSize * 0.84f, top + drawSize * 0.16f),
        )
    }
}

private fun DrawScope.drawParticles(particles: List<ParticleDot>, nowMs: Long) {
    val starPath = Path()
    for (p in particles) {
        val elapsed = (nowMs - p.birthMs).coerceAtLeast(0L).toFloat()
        val t = (elapsed / p.lifeMs).coerceIn(0f, 1f)
        val alpha = (1f - t) * (1f - t * 0.2f)
        val px = p.x + p.vx * elapsed
        val py = p.y + p.vy * elapsed + 0.00028f * elapsed * elapsed * (if (p.styleCode in listOf(3, 5)) -0.4f else 1f)
        val sz = p.size * (1f - t * 0.35f)
        val rot = p.rotation + p.vRot * elapsed
        val c = p.color.copy(alpha = alpha)

        rotate(degrees = rot, pivot = Offset(px, py)) {
            when (p.styleCode) {
                1 -> drawRect(c, topLeft = Offset(px - sz, py - sz * 0.7f), size = Size(sz * 2f, sz * 1.4f))
                2, 9 -> {
                    drawStarPolygon(starPath, px, py, sz * 1.35f, sz * 0.55f)
                    drawPath(starPath, c)
                }
                3 -> drawCircle(c, radius = sz, center = Offset(px, py), style = Stroke(width = 2.5f))
                4, 7 -> {
                    starPath.reset()
                    starPath.moveTo(px, py - sz * 1.3f)
                    starPath.lineTo(px + sz * 0.9f, py)
                    starPath.lineTo(px, py + sz * 1.3f)
                    starPath.lineTo(px - sz * 0.9f, py)
                    starPath.close()
                    drawPath(starPath, c)
                }
                6, 8 -> {
                    drawLine(c, Offset(px - sz * 1.2f, py), Offset(px + sz * 1.2f, py), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(c, Offset(px, py - sz * 1.2f), Offset(px, py + sz * 1.2f), strokeWidth = 3f, cap = StrokeCap.Round)
                }
                else -> drawCircle(c, radius = sz, center = Offset(px, py))
            }
        }
    }
}

private data class BoardMetrics(
    val originX: Float,
    val originY: Float,
    val cellSize: Float,
    val gap: Float,
    val step: Float,
    val gridWidth: Float,
    val gridHeight: Float,
) {
    companion object {
        val Empty = BoardMetrics(0f, 0f, 0f, 0f, 0f, 0f, 0f)
    }
}

private fun computeMetrics(
    width: Float,
    height: Float,
    rows: Int,
    cols: Int,
): BoardMetrics {
    if (width <= 0f || height <= 0f || rows <= 0 || cols <= 0) return BoardMetrics.Empty
    val horizontalMargin = width * 0.08f
    val verticalMargin = height * 0.06f
    val availW = (width - horizontalMargin * 2f).coerceAtLeast(10f)
    val availH = (height - verticalMargin * 2f).coerceAtLeast(10f)

    // Leave subtle proportional gap between tiles
    val gapFraction = 0.14f
    val cellFromW = availW / (cols + (cols - 1) * gapFraction)
    val cellFromH = availH / (rows + (rows - 1) * gapFraction)
    val cellSize = min(cellFromW, cellFromH).coerceAtLeast(16f)
    val gap = cellSize * gapFraction
    val step = cellSize + gap
    val gridW = cols * cellSize + (cols - 1) * gap
    val gridH = rows * cellSize + (rows - 1) * gap
    return BoardMetrics(
        originX = (width - gridW) / 2f,
        originY = (height - gridH) / 2f,
        cellSize = cellSize,
        gap = gap,
        step = step,
        gridWidth = gridW,
        gridHeight = gridH,
    )
}

package com.example.ui.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.ArrowCell
import com.example.domain.CosmeticCategory
import com.example.domain.Direction
import com.example.domain.ShopItem
import com.example.ui.components.drawStarPolygon
import kotlin.math.min

/**
 * Live procedural Canvas miniature preview for every single item across all 5 shop categories.
 */
@Composable
fun ShopItemPreviewCanvas(
    item: ShopItem,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = min(w, h)
        when (item.category) {
            CosmeticCategory.ARROW_SKIN -> {
                val tileSize = s * 0.68f
                val arrow = ArrowCell(1, 0, 0, Direction.RIGHT, 0)
                drawArrowTile(
                    topLeft = Offset((w - tileSize) / 2f, (h - tileSize) / 2f),
                    tileSize = tileSize,
                    arrow = arrow,
                    skin = item,
                    alpha = 1f,
                    warningFlash = 0f,
                    isHinted = false,
                    hintPulse = 0f,
                    isBlockerOutline = false,
                    scaleFactor = 1f,
                )
            }

            CosmeticCategory.BOARD_THEME -> {
                val pw = w * 0.80f
                val ph = h * 0.72f
                val left = (w - pw) / 2f
                val top = (h - ph) / 2f
                val cr = CornerRadius(s * 0.16f, s * 0.16f)
                drawRoundRect(Color.Black.copy(alpha = 0.22f), Offset(left, top + 5f), Size(pw, ph), cr)
                drawRoundRect(
                    Brush.verticalGradient(listOf(item.primaryColor, item.secondaryColor)),
                    Offset(left, top),
                    Size(pw, ph),
                    cr,
                )
                drawRoundRect(item.accentColor.copy(alpha = 0.75f), Offset(left + 2f, top + 2f), Size(pw - 4f, ph - 4f), cr, style = Stroke(2.5f))
                val cell = ph * 0.28f
                val gap = cell * 0.22f
                for (r in 0..1) {
                    for (c in 0..1) {
                        drawRoundRect(
                            item.accentColor.copy(alpha = 0.22f),
                            Offset(w / 2f - cell - gap / 2f + c * (cell + gap), h / 2f - cell - gap / 2f + r * (cell + gap)),
                            Size(cell, cell),
                            CornerRadius(cell * 0.22f, cell * 0.22f),
                        )
                    }
                }
            }

            CosmeticCategory.BACKGROUND -> {
                drawRoundRect(
                    Brush.verticalGradient(listOf(item.primaryColor, item.secondaryColor)),
                    Offset.Zero,
                    size,
                    CornerRadius(s * 0.18f, s * 0.18f),
                )
                drawCircle(item.accentColor.copy(alpha = 0.32f), radius = s * 0.28f, center = Offset(w * 0.28f, h * 0.30f))
                drawCircle(Color.White.copy(alpha = 0.22f), radius = s * 0.20f, center = Offset(w * 0.74f, h * 0.68f))
            }

            CosmeticCategory.PARTICLE_EFFECT -> {
                drawRoundRect(
                    Color(0xFF141B2D),
                    Offset.Zero,
                    size,
                    CornerRadius(s * 0.18f, s * 0.18f),
                )
                val star = Path()
                val colors = listOf(item.primaryColor, item.secondaryColor, item.accentColor)
                val pts = listOf(
                    Offset(w * 0.32f, h * 0.38f) to s * 0.11f,
                    Offset(w * 0.66f, h * 0.30f) to s * 0.09f,
                    Offset(w * 0.52f, h * 0.62f) to s * 0.13f,
                    Offset(w * 0.24f, h * 0.68f) to s * 0.08f,
                    Offset(w * 0.76f, h * 0.66f) to s * 0.08f,
                )
                pts.forEachIndexed { idx, (pos, r) ->
                    val c = colors[idx % colors.size]
                    when (item.styleCode) {
                        1 -> drawRect(c, Offset(pos.x - r, pos.y - r * 0.6f), Size(r * 2f, r * 1.2f))
                        2, 9 -> {
                            drawStarPolygon(star, pos.x, pos.y, r * 1.25f, r * 0.5f)
                            drawPath(star, c)
                        }
                        3 -> drawCircle(c, r, pos, style = Stroke(3f))
                        else -> drawCircle(c, r, pos)
                    }
                }
            }

            CosmeticCategory.SPECIAL_FX -> {
                drawRoundRect(
                    Color(0xFF141B2D),
                    Offset.Zero,
                    size,
                    CornerRadius(s * 0.18f, s * 0.18f),
                )
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, item.primaryColor, item.secondaryColor),
                        Offset(w * 0.12f, h * 0.5f),
                        Offset(w * 0.74f, h * 0.5f),
                    ),
                    start = Offset(w * 0.12f, h * 0.5f),
                    end = Offset(w * 0.74f, h * 0.5f),
                    strokeWidth = s * 0.22f,
                    cap = StrokeCap.Round,
                )
                drawCircle(item.accentColor.copy(alpha = 0.85f), s * 0.16f, Offset(w * 0.74f, h * 0.5f))
                drawCircle(item.primaryColor.copy(alpha = 0.4f), s * 0.30f, Offset(w * 0.74f, h * 0.5f), style = Stroke(3f))
            }
        }
    }
}

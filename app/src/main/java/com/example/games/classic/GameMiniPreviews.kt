package com.example.games.classic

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

/**
 * Custom hand-crafted mini live board previews for every offline game in the
 * Royal Arcade Grid — replacing plain text emojis with tactile tabletop art!
 */
@Composable
fun MiniGamePreviewCanvas(
    game: OfflineBonusGame,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)

        when (game) {
            OfflineBonusGame.ROYAL_CHESS -> {
                // Miniature luxury walnut & cream 4x4 chessboard corner with sculpted gold king
                val cell = s / 4f
                for (r in 0..3) {
                    for (c in 0..3) {
                        val isLight = (r + c) % 2 == 0
                        drawRect(
                            color = if (isLight) Color(0xFFF3DEC0) else Color(0xFF7B4A27),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
                // Highlighted move square
                drawRect(
                    color = Color(0xFFFACC15).copy(alpha = 0.42f),
                    topLeft = Offset(cell, cell),
                    size = Size(cell, cell),
                )
                // Gold King crown silhouette in center
                val cx = w * 0.52f
                val cy = h * 0.56f
                drawCircle(Color.Black.copy(alpha = 0.35f), radius = s * 0.25f, center = Offset(cx, cy + 2f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))),
                    radius = s * 0.24f,
                    center = Offset(cx, cy),
                )
                val crown = Path().apply {
                    moveTo(cx - s * 0.13f, cy + s * 0.08f)
                    lineTo(cx - s * 0.15f, cy - s * 0.06f)
                    lineTo(cx - s * 0.06f, cy)
                    lineTo(cx, cy - s * 0.12f)
                    lineTo(cx + s * 0.06f, cy)
                    lineTo(cx + s * 0.15f, cy - s * 0.06f)
                    lineTo(cx + s * 0.13f, cy + s * 0.08f)
                    close()
                }
                drawPath(crown, color = Color(0xFF3E1F08))
            }

            OfflineBonusGame.LUDO_ROYAL -> {
                // Authentic miniature 4-color cross Ludo board with center triangles
                drawRect(Color(0xFFFFFBF2), size = size)
                val yard = s * 0.38f
                drawRect(Color(0xFFEF4444), topLeft = Offset(0f, 0f), size = Size(yard, yard))
                drawRect(Color(0xFF22C55E), topLeft = Offset(w - yard, 0f), size = Size(yard, yard))
                drawRect(Color(0xFF3B82F6), topLeft = Offset(0f, h - yard), size = Size(yard, yard))
                drawRect(Color(0xFFEAB308), topLeft = Offset(w - yard, h - yard), size = Size(yard, yard))
                // Inner white yards + token dots
                val inset = s * 0.08f
                val inner = yard - inset * 2
                listOf(
                    Triple(inset, inset, Color(0xFFEF4444)),
                    Triple(w - yard + inset, inset, Color(0xFF22C55E)),
                    Triple(inset, h - yard + inset, Color(0xFF3B82F6)),
                    Triple(w - yard + inset, h - yard + inset, Color(0xFFEAB308)),
                ).forEach { (x, y, col) ->
                    drawRoundRect(Color.White, Offset(x, y), Size(inner, inner), CornerRadius(3f, 3f))
                    drawCircle(col, radius = inner * 0.2f, center = Offset(x + inner * 0.32f, y + inner * 0.32f))
                    drawCircle(col, radius = inner * 0.2f, center = Offset(x + inner * 0.68f, y + inner * 0.68f))
                }
                // Center 4-color home triangles
                val mid = Offset(w / 2f, h / 2f)
                val l = yard
                val r = w - yard
                val t = yard
                val b = h - yard
                drawPath(Path().apply { moveTo(l, t); lineTo(l, b); lineTo(mid.x, mid.y); close() }, Color(0xFFEF4444))
                drawPath(Path().apply { moveTo(l, t); lineTo(r, t); lineTo(mid.x, mid.y); close() }, Color(0xFF22C55E))
                drawPath(Path().apply { moveTo(r, t); lineTo(r, b); lineTo(mid.x, mid.y); close() }, Color(0xFFEAB308))
                drawPath(Path().apply { moveTo(l, b); lineTo(r, b); lineTo(mid.x, mid.y); close() }, Color(0xFF3B82F6))
            }

            OfflineBonusGame.SHOLO_GUTI -> {
                // Miniature traditional 16 Beads crisscross board with ruby & sapphire beads
                drawRect(Color(0xFFF3DEC0), size = size)
                val pad = s * 0.16f
                val step = (s - pad * 2) / 2f
                val lineCol = Color(0xFF5C3420)
                // Grid + X diagonals
                for (i in 0..2) {
                    val p = pad + i * step
                    drawLine(lineCol, Offset(pad, p), Offset(w - pad, p), strokeWidth = 2f)
                    drawLine(lineCol, Offset(p, pad), Offset(p, h - pad), strokeWidth = 2f)
                }
                drawLine(lineCol, Offset(pad, pad), Offset(w - pad, h - pad), strokeWidth = 2f)
                drawLine(lineCol, Offset(w - pad, pad), Offset(pad, h - pad), strokeWidth = 2f)
                // Top ruby beads
                listOf(Offset(pad, pad), Offset(w / 2f, pad), Offset(w - pad, pad)).forEach { pt ->
                    drawCircle(Color(0xFFDC2626), radius = s * 0.1f, center = pt)
                    drawCircle(Color.White.copy(alpha = 0.5f), radius = s * 0.03f, center = pt - Offset(2f, 2f))
                }
                // Bottom sapphire beads
                listOf(Offset(pad, h - pad), Offset(w / 2f, h - pad), Offset(w - pad, h - pad)).forEach { pt ->
                    drawCircle(Color(0xFF0284C7), radius = s * 0.1f, center = pt)
                    drawCircle(Color.White.copy(alpha = 0.5f), radius = s * 0.03f, center = pt - Offset(2f, 2f))
                }
            }

            OfflineBonusGame.SNAKES_LADDERS -> {
                // Miniature 3x3 warm gold board with a wooden ladder & curled emerald snake
                val cell = s / 3f
                for (r in 0..2) {
                    for (c in 0..2) {
                        drawRect(
                            color = if ((r + c) % 2 == 0) Color(0xFFFFF8E7) else Color(0xFFEBD4A8),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
                // Mini Wooden Ladder
                val lx1 = w * 0.22f
                val ly1 = h * 0.82f
                val lx2 = w * 0.42f
                val ly2 = h * 0.18f
                drawLine(Color(0xFF92400E), Offset(lx1, ly1), Offset(lx2, ly2), strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawLine(Color(0xFF92400E), Offset(lx1 + s * 0.13f, ly1), Offset(lx2 + s * 0.13f, ly2), strokeWidth = 2.6f, cap = StrokeCap.Round)
                for (i in 1..3) {
                    val t = i / 4f
                    val rx = lx1 + (lx2 - lx1) * t
                    val ry = ly1 + (ly2 - ly1) * t
                    drawLine(Color(0xFFD97706), Offset(rx, ry), Offset(rx + s * 0.13f, ry), strokeWidth = 2f)
                }
                // Curled Emerald Snake
                val snakePath = Path().apply {
                    moveTo(w * 0.78f, h * 0.22f)
                    cubicTo(w * 0.94f, h * 0.44f, w * 0.56f, h * 0.58f, w * 0.78f, h * 0.84f)
                }
                drawPath(snakePath, color = Color(0xFF059669), style = Stroke(width = s * 0.11f, cap = StrokeCap.Round))
                drawCircle(Color(0xFF047857), radius = s * 0.09f, center = Offset(w * 0.78f, h * 0.22f))
                drawCircle(Color(0xFFFEF08A), radius = s * 0.028f, center = Offset(w * 0.75f, h * 0.20f))
            }

            OfflineBonusGame.CHECKERS_PRO -> {
                // Mahogany & cream draughts squares with 3D engraved gold & ruby discs
                val cell = s / 3f
                for (r in 0..2) {
                    for (c in 0..2) {
                        drawRect(
                            color = if ((r + c) % 2 == 0) Color(0xFFF3DEC0) else Color(0xFF4A2511),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
                // Ruby disc top-right
                val p1 = Offset(cell * 1.5f, cell * 0.5f)
                drawCircle(Color(0xFFE11D48), radius = cell * 0.36f, center = p1)
                drawCircle(Color.White.copy(alpha = 0.55f), radius = cell * 0.24f, center = p1, style = Stroke(width = 1.6f))
                // Gold King disc bottom-left
                val p2 = Offset(cell * 1.5f, cell * 2.5f)
                drawCircle(Color(0xFFF59E0B), radius = cell * 0.38f, center = p2)
                drawCircle(Color(0xFFFEF08A), radius = cell * 0.24f, center = p2, style = Stroke(width = 2f))
                // Capture jump arrow
                drawLine(Color(0xFF34D399), p2, Offset(cell * 0.5f, cell * 1.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            }

            OfflineBonusGame.CONNECT_FOUR -> {
                // Royal cobalt rack with glowing 4-in-a-row gold & ruby discs
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF0F2557))),
                    cornerRadius = CornerRadius(8f, 8f),
                    size = size,
                )
                val cols = 4
                val rows = 3
                val cw = w / cols
                val ch = h / rows
                val rad = minOf(cw, ch) * 0.34f
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val center = Offset((c + 0.5f) * cw, (r + 0.5f) * ch)
                        val fill = when {
                            r == 2 && c in 0..2 -> Color(0xFFFACC15)
                            r == 1 && c == 2 -> Color(0xFFFB7185)
                            r == 2 && c == 3 -> Color(0xFFFB7185)
                            r == 1 && c == 1 -> Color(0xFFFACC15)
                            else -> Color(0xFF050B18)
                        }
                        drawCircle(fill, radius = rad, center = center)
                        if (r == 2 && c in 0..2) {
                            drawCircle(Color.White.copy(alpha = 0.7f), radius = rad, center = center, style = Stroke(width = 1.5f))
                        }
                    }
                }
            }
        }
    }
}

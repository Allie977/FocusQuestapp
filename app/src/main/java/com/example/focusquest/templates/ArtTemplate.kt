package com.example.focusquest.game.templates

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.*

// ─── Spider-Verse Art Colors ──────────────────────────────────────────────────

private val InkBlack       = Color(0xFF0A0A0A)
private val InkOutline     = Color(0xFF111111)
private val NewsprintCream = Color(0xFFF2EDD8)
private val NewsprintTan   = Color(0xFFE8DFC4)
private val SpeedLineGray  = Color(0xFFCCC5A8)
private val ComicWhite     = Color(0xFFFFFDF5)
private val InkShadow      = Color(0xFF1A1008)

// Paint slot colors — vivid comic-ink palette
private val PaintSlots = listOf(
    Color(0xFFE8001A),  // comic red
    Color(0xFFFF8C00),  // orange
    Color(0xFFFFE600),  // yellow
    Color(0xFF00B94A),  // green
    Color(0xFF005FCC),  // blue
    Color(0xFF8B00CC),  // purple
    Color(0xFFFF2D8C),  // pink
    Color(0xFF00C8C8),  // cyan
)

// ─── Template ─────────────────────────────────────────────────────────────────

class ArtTemplate : GameTemplate {
    override val name = "Art"

    @Composable
    override fun RenderBackground() {
        val pulse = rememberInfiniteTransition(label = "bgPulse")

        val fillProgress by pulse.animateFloat(
            initialValue  = 0.0f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(
                tween(2200, easing = EaseInOutCubic),
                RepeatMode.Reverse
            ),
            label = "fill"
        )
        val dotPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(3500, easing = LinearEasing), RepeatMode.Restart),
            label         = "dots"
        )
        val inkPulse by pulse.animateFloat(
            initialValue  = 3f,
            targetValue   = 5.5f,
            animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "ink"
        )
        val dripBob by pulse.animateFloat(
            initialValue  = -6f,
            targetValue   = 6f,
            animationSpec = infiniteRepeatable(tween(1100, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "drip"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSpiderVerseStudio(fillProgress, dotPhase, inkPulse, dripBob)
        }
    }

    @Composable
    override fun RenderCorrectAnimation(ballPosition: Offset) {
        val burst = remember { Animatable(0f) }
        val ring2 = remember { Animatable(0f) }
        val splat = remember { Animatable(0f) }

        LaunchedEffect(ballPosition) {
            burst.snapTo(0f); ring2.snapTo(0f); splat.snapTo(0f)
            burst.animateTo(1f, tween(300, easing = EaseOutCubic))
            ring2.animateTo(1f, tween(480, easing = EaseOutCubic))
            splat.animateTo(1f, tween(600, easing = EaseOutBack))
        }

        val pulse = rememberInfiniteTransition(label = "cPulse")
        val fillProgress by pulse.animateFloat(0f, 1f,
            infiniteRepeatable(tween(2200, easing = EaseInOutCubic), RepeatMode.Reverse), "fill")
        val dotPhase by pulse.animateFloat(0f, (2 * PI).toFloat(),
            infiniteRepeatable(tween(3500, easing = LinearEasing), RepeatMode.Restart), "dots")
        val inkPulse by pulse.animateFloat(3f, 5.5f,
            infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse), "ink")
        val dripBob by pulse.animateFloat(-6f, 6f,
            infiniteRepeatable(tween(1100, easing = EaseInOutSine), RepeatMode.Reverse), "drip")

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSpiderVerseStudio(fillProgress, dotPhase, inkPulse, dripBob)

            // Thick comic ink rings expanding outward
            val r1 = burst.value * 92f
            val r2 = ring2.value * 138f
            if (r1 > 0f) {
                drawCircle(
                    color  = PaintSlots[1].copy(alpha = (1f - burst.value) * 0.95f),
                    radius = r1, center = ballPosition,
                    style  = Stroke(width = inkPulse + 2f)
                )
            }
            if (r2 > 0f) {
                drawCircle(
                    color  = PaintSlots[4].copy(alpha = (1f - ring2.value) * 0.6f),
                    radius = r2, center = ballPosition,
                    style  = Stroke(width = 3f)
                )
            }

            // Bold ink spike rays
            val rayCount = 10
            for (i in 0 until rayCount) {
                val angle = (i * 36f) * (PI / 180f)
                val inner = burst.value * 28f
                val outer = burst.value * 72f
                drawLine(
                    color       = InkBlack.copy(alpha = (1f - burst.value) * 0.9f),
                    start       = Offset(
                        ballPosition.x + (inner * cos(angle)).toFloat(),
                        ballPosition.y + (inner * sin(angle)).toFloat()
                    ),
                    end         = Offset(
                        ballPosition.x + (outer * cos(angle)).toFloat(),
                        ballPosition.y + (outer * sin(angle)).toFloat()
                    ),
                    strokeWidth = 4f, cap = StrokeCap.Round
                )
            }

            // Paint blob splats flying outward
            val splatColors = listOf(PaintSlots[0], PaintSlots[2], PaintSlots[4], PaintSlots[6])
            for (i in 0..3) {
                val angle = (i * 90f + splat.value * 120f) * (PI / 180f)
                val dist  = splat.value * 62f
                val blobX = ballPosition.x + (dist * cos(angle)).toFloat()
                val blobY = ballPosition.y + (dist * sin(angle)).toFloat()
                val blobA = (1f - splat.value) * 0.95f
                if (blobA > 0f) {
                    drawCircle(InkBlack.copy(alpha = blobA), radius = 12f + i * 2f,
                        center = Offset(blobX, blobY))
                    drawCircle(splatColors[i].copy(alpha = blobA), radius = 10f + i * 2f,
                        center = Offset(blobX, blobY))
                    drawCircle(ComicWhite.copy(alpha = blobA * 0.6f), radius = 4f,
                        center = Offset(blobX - 3f, blobY - 3f))
                }
            }

            // Core fill glow
            drawCircle(
                color  = PaintSlots[2].copy(alpha = 0.25f * (1f - burst.value)),
                radius = 58f * burst.value, center = ballPosition
            )
            drawPaintOrb(center = ballPosition, radius = 22f, color = PaintSlots[2])
        }
    }

    @Composable
    override fun RenderWrongAnimation(ballPosition: Offset) {
        val shake = rememberInfiniteTransition(label = "shake")
        val shakeX by shake.animateFloat(
            initialValue  = -5f, targetValue = 5f,
            animationSpec = infiniteRepeatable(tween(75), RepeatMode.Reverse),
            label         = "sx"
        )

        val fade = remember { Animatable(1f) }
        LaunchedEffect(ballPosition) {
            fade.snapTo(1f)
            fade.animateTo(0.2f, tween(420, easing = EaseOutCubic))
        }

        val pulse = rememberInfiniteTransition(label = "wPulse")
        val fillProgress by pulse.animateFloat(0f, 1f,
            infiniteRepeatable(tween(2200, easing = EaseInOutCubic), RepeatMode.Reverse), "fill")
        val dotPhase by pulse.animateFloat(0f, (2 * PI).toFloat(),
            infiniteRepeatable(tween(3500, easing = LinearEasing), RepeatMode.Restart), "dots")
        val inkPulse by pulse.animateFloat(3f, 5.5f,
            infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse), "ink")
        val dripBob by pulse.animateFloat(-6f, 6f,
            infiniteRepeatable(tween(1100, easing = EaseInOutSine), RepeatMode.Reverse), "drip")

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSpiderVerseStudio(fillProgress, dotPhase, inkPulse, dripBob)

            val c = Offset(ballPosition.x + shakeX, ballPosition.y)

            // Ink splat burst
            drawCircle(
                color  = InkBlack.copy(alpha = fade.value * 0.55f),
                radius = 62f, center = c
            )
            drawCircle(
                color  = PaintSlots[0].copy(alpha = fade.value * 0.85f),
                radius = 46f, center = c,
                style  = Stroke(width = inkPulse)
            )

            // Bold comic X — ink shadow + color pass
            val xr = 20f
            listOf(
                Offset(c.x - xr, c.y - xr) to Offset(c.x + xr, c.y + xr),
                Offset(c.x + xr, c.y - xr) to Offset(c.x - xr, c.y + xr)
            ).forEach { (s, e) ->
                drawLine(InkBlack.copy(alpha = fade.value),
                    start = Offset(s.x + 2.5f, s.y + 2.5f),
                    end   = Offset(e.x + 2.5f, e.y + 2.5f),
                    strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(PaintSlots[0].copy(alpha = fade.value),
                    start = s, end = e,
                    strokeWidth = 6f, cap = StrokeCap.Round)
            }

            // Speed lines for wrong feedback
            for (i in 0..4) {
                val lineY = c.y - 16f + i * 8f
                drawLine(
                    color       = InkBlack.copy(alpha = fade.value * 0.3f),
                    start       = Offset(c.x - 44f + shakeX * 2.5f, lineY),
                    end         = Offset(c.x + 44f + shakeX * 2.5f, lineY),
                    strokeWidth = 1.5f
                )
            }

            drawPaintOrb(center = c, radius = 22f, color = PaintSlots[0])
        }
    }
}

// ─── Spider-Verse Studio ──────────────────────────────────────────────────────

private fun DrawScope.drawSpiderVerseStudio(
    fillProgress: Float,
    dotPhase:     Float,
    inkPulse:     Float,
    dripBob:      Float
) {
    val w = size.width
    val h = size.height

    // ── Newsprint base ────────────────────────────────────────────────────
    drawRect(color = NewsprintCream, size = Size(w, h))

    // ── CMYK halftone dot layers ───────────────────────────────────────────
    val dotSpacing = 22f
    val dotRadius  = 3.2f
    val shimmer    = 0.6f + 0.15f * sin(dotPhase)

    // Cyan offset grid
    var dx = -dotSpacing / 2f
    while (dx < w + dotSpacing) {
        var dy = -dotSpacing / 2f
        while (dy < h + dotSpacing) {
            val dist = sqrt((dx - w / 2f).pow(2) + (dy - h / 2f).pow(2))
            val fade = (1f - (dist / (w * 0.75f)).coerceIn(0f, 1f)) * shimmer
            drawCircle(Color(0xFF00AACC).copy(alpha = fade * 0.18f),
                radius = dotRadius, center = Offset(dx, dy))
            dy += dotSpacing
        }
        dx += dotSpacing
    }
    // Magenta grid
    dx = 0f
    while (dx < w + dotSpacing) {
        var dy = dotSpacing / 4f
        while (dy < h + dotSpacing) {
            val dist = sqrt((dx - w * 0.3f).pow(2) + (dy - h * 0.7f).pow(2))
            val fade = (1f - (dist / (w * 0.65f)).coerceIn(0f, 1f)) * shimmer
            drawCircle(Color(0xFFCC0066).copy(alpha = fade * 0.14f),
                radius = dotRadius * 0.85f, center = Offset(dx, dy))
            dy += dotSpacing
        }
        dx += dotSpacing
    }
    // Yellow grid
    dx = dotSpacing / 3f
    while (dx < w + dotSpacing) {
        var dy = dotSpacing * 0.7f
        while (dy < h + dotSpacing) {
            val dist = sqrt((dx - w * 0.7f).pow(2) + (dy - h * 0.3f).pow(2))
            val fade = (1f - (dist / (w * 0.6f)).coerceIn(0f, 1f)) * shimmer
            drawCircle(Color(0xFFDDAA00).copy(alpha = fade * 0.12f),
                radius = dotRadius * 0.7f, center = Offset(dx, dy))
            dy += dotSpacing
        }
        dx += dotSpacing
    }

    // ── Speed lines radiating from palette center ─────────────────────────
    val palCx     = w * 0.50f
    val palCy     = h * 0.52f
    val lineCount = 24
    for (i in 0 until lineCount) {
        val angle  = (i * 360f / lineCount) * (PI / 180f)
        val innerR = w * 0.32f
        val outerR = w * 0.75f
        drawLine(
            color       = SpeedLineGray.copy(alpha = if (i % 3 == 0) 0.18f else 0.08f),
            start       = Offset(
                (palCx + innerR * cos(angle)).toFloat(),
                (palCy + innerR * sin(angle)).toFloat()
            ),
            end         = Offset(
                (palCx + outerR * cos(angle)).toFloat(),
                (palCy + outerR * sin(angle)).toFloat()
            ),
            strokeWidth = if (i % 3 == 0) 2.5f else 1f
        )
    }

    // ── Comic panel border lines ───────────────────────────────────────────
    drawLine(InkOutline.copy(alpha = 0.25f), Offset(0f, h * 0.08f), Offset(w, h * 0.08f), 3f)
    drawLine(InkOutline.copy(alpha = 0.20f), Offset(0f, h * 0.92f), Offset(w, h * 0.92f), 3f)

    // ── Paint Palette ─────────────────────────────────────────────────────
    val palW = w * 0.72f
    val palH = h * 0.38f
    val palL = (w - palW) / 2f
    val palT = palCy - palH / 2f

    // Drop shadow
    drawPath(buildPalettePath(palL + 6f, palT + 7f, palW, palH),
        color = InkShadow.copy(alpha = 0.55f))
    // Body
    drawPath(buildPalettePath(palL, palT, palW, palH), color = ComicWhite)
    // Ink outline
    drawPath(buildPalettePath(palL, palT, palW, palH), color = InkBlack,
        style = Stroke(width = inkPulse))

    // ── Paint wells ───────────────────────────────────────────────────────
    val slotCount  = PaintSlots.size
    val slotRadius = palW * 0.062f
    val slotMargin = palW * 0.035f
    val totalW     = slotCount * slotRadius * 2f + (slotCount - 1) * slotMargin
    val slotStartX = palL + (palW - totalW) / 2f + slotRadius
    val slotY      = palT + palH * 0.38f
    val missingIdx = 3

    for (i in 0 until slotCount) {
        val sx = slotStartX + i * (slotRadius * 2f + slotMargin)

        if (i == missingIdx) {
            // ── Empty well + drip fill animation ──────────────────────────

            // Ink shadow ring
            drawCircle(InkShadow.copy(alpha = 0.4f), radius = slotRadius + 3f,
                center = Offset(sx + 2f, slotY + 2f))
            // Concave empty well
            drawCircle(
                brush  = Brush.radialGradient(
                    colors = listOf(Color(0xFFBBB5A0), Color(0xFFD8D0B8), NewsprintTan),
                    center = Offset(sx - slotRadius * 0.2f, slotY - slotRadius * 0.2f),
                    radius = slotRadius * 1.5f
                ),
                radius = slotRadius, center = Offset(sx, slotY)
            )
            // Dashed ink outline
            drawCircle(InkBlack, radius = slotRadius, center = Offset(sx, slotY),
                style = Stroke(width = inkPulse * 0.9f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f), 0f)))

            // Animated fill rising from bottom
            if (fillProgress > 0f) {
                val fillColor = PaintSlots[i]
                val fillH     = slotRadius * 2f * fillProgress
                val fillTop   = slotY + slotRadius - fillH
                drawCircle(
                    brush  = Brush.verticalGradient(
                        colors = listOf(fillColor.copy(alpha = fillProgress * 0.9f), fillColor),
                        startY = fillTop,
                        endY   = slotY + slotRadius
                    ),
                    radius = slotRadius * fillProgress.pow(0.4f),
                    center = Offset(sx, slotY + slotRadius - fillH * 0.5f)
                )
                if (fillProgress > 0.3f) {
                    drawCircle(ComicWhite.copy(alpha = fillProgress * 0.55f),
                        radius = slotRadius * 0.28f,
                        center = Offset(sx - slotRadius * 0.3f,
                            slotY - slotRadius * 0.25f * fillProgress))
                }
                // Re-draw dashed outline over fill
                drawCircle(InkBlack, radius = slotRadius, center = Offset(sx, slotY),
                    style = Stroke(width = inkPulse * 0.9f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f), 0f)))
            }

            // Paint drip descending into the slot
            val dripColor = PaintSlots[missingIdx]
            val dripTipY  = slotY - slotRadius - 18f + dripBob
            val dripLen   = 28f + abs(dripBob) * 1.5f

            // Stem ink shadow
            drawLine(InkBlack, Offset(sx + 2f, dripTipY - dripLen - 2f),
                Offset(sx + 2f, dripTipY + 2f), strokeWidth = 11f, cap = StrokeCap.Round)
            // Stem
            drawLine(dripColor, Offset(sx, dripTipY - dripLen),
                Offset(sx, dripTipY), strokeWidth = 9f, cap = StrokeCap.Round)
            // Bulb shadow
            drawCircle(InkBlack, radius = 8f, center = Offset(sx + 1.5f, dripTipY + 1.5f))
            // Bulb
            drawCircle(dripColor, radius = 7f, center = Offset(sx, dripTipY))
            // Specular
            drawCircle(ComicWhite.copy(alpha = 0.7f), radius = 2.5f,
                center = Offset(sx - 2.5f, dripTipY - 2.5f))

        } else {
            // ── Filled paint slot ──────────────────────────────────────────
            val paintColor = PaintSlots[i]

            drawCircle(InkShadow.copy(alpha = 0.45f), radius = slotRadius + 2.5f,
                center = Offset(sx + 2f, slotY + 2f))
            drawCircle(
                brush  = Brush.radialGradient(
                    colors = listOf(
                        paintColor.copy(alpha = 0.85f),
                        paintColor,
                        paintColor.copy(
                            red   = (paintColor.red   * 0.6f).coerceIn(0f, 1f),
                            green = (paintColor.green * 0.6f).coerceIn(0f, 1f),
                            blue  = (paintColor.blue  * 0.6f).coerceIn(0f, 1f)
                        )
                    ),
                    center = Offset(sx - slotRadius * 0.3f, slotY - slotRadius * 0.3f),
                    radius = slotRadius * 1.8f
                ),
                radius = slotRadius, center = Offset(sx, slotY)
            )
            // Gloss specular
            drawCircle(ComicWhite.copy(alpha = 0.55f), radius = slotRadius * 0.30f,
                center = Offset(sx - slotRadius * 0.32f, slotY - slotRadius * 0.30f))
            // Ink outline
            drawCircle(InkBlack, radius = slotRadius, center = Offset(sx, slotY),
                style = Stroke(width = inkPulse))
        }
    }

    // ── Palette thumb hole ────────────────────────────────────────────────
    val thumbX = palL + palW * 0.80f
    val thumbY = palT + palH * 0.72f
    drawCircle(InkShadow.copy(alpha = 0.3f), radius = palW * 0.072f,
        center = Offset(thumbX + 3f, thumbY + 3f))
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NewsprintTan, Color(0xFFBFB89E)),
            center = Offset(thumbX, thumbY), radius = palW * 0.065f
        ),
        radius = palW * 0.065f, center = Offset(thumbX, thumbY)
    )
    drawCircle(InkBlack, radius = palW * 0.065f, center = Offset(thumbX, thumbY),
        style = Stroke(width = inkPulse))

    // ── Ruled lines on lower palette area ─────────────────────────────────
    val labelY = palT + palH * 0.72f
    for (i in 0..2) {
        drawLine(InkOutline.copy(alpha = 0.12f),
            Offset(palL + palW * 0.08f, labelY + i * 11f),
            Offset(palL + palW * 0.62f, labelY + i * 11f),
            strokeWidth = 2f)
    }

    // ── Paint splatter drops scattered around palette ─────────────────────
    val splatData = listOf(
        Triple(palL - 22f,         palT + palH * 0.30f, PaintSlots[0]),
        Triple(palL - 14f,         palT + palH * 0.55f, PaintSlots[2]),
        Triple(palL + palW + 18f,  palT + palH * 0.25f, PaintSlots[4]),
        Triple(palL + palW + 12f,  palT + palH * 0.60f, PaintSlots[6]),
        Triple(palL + palW * 0.25f, palT - 18f,         PaintSlots[1]),
        Triple(palL + palW * 0.65f, palT + palH + 16f,  PaintSlots[5]),
    )
    splatData.forEach { (sx, sy, col) ->
        drawCircle(InkBlack.copy(alpha = 0.55f),  radius = 8f,  center = Offset(sx + 1.5f, sy + 1.5f))
        drawCircle(col,                            radius = 7f,  center = Offset(sx, sy))
        drawCircle(col.copy(alpha = 0.35f),        radius = 12f, center = Offset(sx, sy))
        drawCircle(ComicWhite.copy(alpha = 0.55f), radius = 2.5f,
            center = Offset(sx - 2.5f, sy - 2.5f))
        drawCircle(InkBlack, radius = 7f, center = Offset(sx, sy), style = Stroke(width = 2f))
    }
}

// ─── Palette Shape ────────────────────────────────────────────────────────────

private fun buildPalettePath(l: Float, t: Float, w: Float, h: Float): Path {
    val r = h * 0.18f
    return Path().apply {
        moveTo(l + r, t)
        lineTo(l + w - r * 2.2f, t)
        cubicTo(l + w - r, t, l + w, t + r, l + w, t + r * 1.2f)
        lineTo(l + w, t + h - r)
        cubicTo(l + w, t + h, l + w - r, t + h, l + w - r, t + h)
        lineTo(l + r, t + h)
        cubicTo(l, t + h, l, t + h - r, l, t + h - r)
        lineTo(l, t + r)
        cubicTo(l, t, l + r, t, l + r, t)
        close()
    }
}

// ─── Paint Orb ────────────────────────────────────────────────────────────────

private fun DrawScope.drawPaintOrb(center: Offset, radius: Float, color: Color) {
    // Ink drop shadow
    drawCircle(InkShadow.copy(alpha = 0.6f), radius = radius + 3f,
        center = Offset(center.x + 3f, center.y + 3f))
    // Body
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.92f), color, color.copy(alpha = 0.45f)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.6f
        ),
        radius = radius, center = center
    )
    // Drip icon — ink stem
    drawLine(InkBlack.copy(alpha = 0.85f),
        Offset(center.x, center.y + radius * 0.15f),
        Offset(center.x, center.y - radius * 0.65f),
        strokeWidth = radius * 0.20f, cap = StrokeCap.Round)
    // Left arm
    drawLine(InkBlack.copy(alpha = 0.85f),
        Offset(center.x, center.y - radius * 0.22f),
        Offset(center.x - radius * 0.50f, center.y - radius * 0.44f),
        strokeWidth = radius * 0.20f, cap = StrokeCap.Round)
    // Right arm
    drawLine(InkBlack.copy(alpha = 0.85f),
        Offset(center.x, center.y - radius * 0.38f),
        Offset(center.x + radius * 0.50f, center.y - radius * 0.58f),
        strokeWidth = radius * 0.20f, cap = StrokeCap.Round)
    // Specular
    drawCircle(Color.White.copy(alpha = 0.6f), radius = radius * 0.24f,
        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f))
    // Thick comic outline
    drawCircle(InkBlack, radius = radius, center = center, style = Stroke(width = 3.5f))
}
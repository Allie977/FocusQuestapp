package com.example.focusquest.game.templates

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.*

// ─── Shared Colors ────────────────────────────────────────────────────────────

private val SkyTop      = Color(0xFF0A1628)
private val SkyMid      = Color(0xFF0D2A4A)
private val SkyHorizon  = Color(0xFF1A3A5C)
private val TrackRed    = Color(0xFFB83232)
private val TrackDark   = Color(0xFF8B1E1E)
private val LaneWhite   = Color(0xCCFFFFFF)
private val NeonGold    = Color(0xFFFFD700)
private val NeonOrange  = Color(0xFFFF6B00)
private val NeonBlue    = Color(0xFF00AAFF)
private val NeonGreen   = Color(0xFF00FF88)
private val StormPurple = Color(0xFF6A0DAD)
private val FortPurple  = Color(0xFF8A2BE2)

// ─── Template ─────────────────────────────────────────────────────────────────

class AthleticsTemplate : GameTemplate {
    override val name = "Athletics"

    @Composable
    override fun RenderBackground() {
        val pulse = rememberInfiniteTransition(label = "bgPulse")

        val floodAlpha by pulse.animateFloat(
            initialValue  = 0.15f, targetValue = 0.30f, label = "flood",
            animationSpec = infiniteRepeatable(tween(1200, easing = EaseInOutSine), RepeatMode.Reverse)
        )
        val crowdWave by pulse.animateFloat(
            initialValue  = 0f, targetValue = (2 * PI).toFloat(), label = "crowd",
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart)
        )
        // Fortnite storm pulse
        val stormPulse by pulse.animateFloat(
            initialValue  = 0.95f, targetValue = 1.05f, label = "storm",
            animationSpec = infiniteRepeatable(tween(2000, easing = EaseInOutSine), RepeatMode.Reverse)
        )
        // Loot box glow
        val lootGlow by pulse.animateFloat(
            initialValue  = 0.3f, targetValue = 0.7f, label = "loot",
            animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawStadiumTrack(floodAlpha = floodAlpha, crowdWave = crowdWave, shakeOffset = 0f)

            // ── Fortnite storm ring overlay ────────────────────────────────
            drawCircle(
                color  = StormPurple.copy(alpha = 0.05f * stormPulse),
                radius = w * 0.6f * stormPulse,
                center = Offset(w * 0.5f, h * 0.5f)
            )
            drawCircle(
                color  = StormPurple.copy(alpha = 0.10f),
                radius = w * 0.6f * stormPulse,
                center = Offset(w * 0.5f, h * 0.5f),
                style  = Stroke(width = 2.5f)
            )

            // ── Loot box easter egg ────────────────────────────────────────
            val horizonY = h * 0.42f
            val boxX = w * 0.88f
            val boxY = horizonY + (h - horizonY) * 0.15f
            drawRect(
                color   = NeonBlue.copy(alpha = 0.85f),
                topLeft = Offset(boxX, boxY),
                size    = Size(22f, 22f)
            )
            drawRect(
                color   = Color(0xFF90CAF9).copy(alpha = 0.8f),
                topLeft = Offset(boxX, boxY),
                size    = Size(22f, 22f),
                style   = Stroke(width = 2f)
            )
            drawLine(Color(0xFF90CAF9), Offset(boxX, boxY + 11f), Offset(boxX + 22f, boxY + 11f), 1.5f)
            drawCircle(
                color  = NeonBlue.copy(alpha = lootGlow * 0.4f),
                radius = 20f,
                center = Offset(boxX + 11f, boxY + 11f)
            )
        }
    }

    @Composable
    override fun RenderCorrectAnimation(ballPosition: Offset) {
        val burst = remember { Animatable(0f) }
        val ring2 = remember { Animatable(0f) }
        val ring3 = remember { Animatable(0f) }

        LaunchedEffect(ballPosition) {
            burst.snapTo(0f); ring2.snapTo(0f); ring3.snapTo(0f)
            burst.animateTo(1f, tween(350, easing = EaseOutCubic))
            ring2.animateTo(1f, tween(500, easing = EaseOutCubic))
            ring3.animateTo(1f, tween(650, easing = EaseOutCubic))
        }

        val pulse = rememberInfiniteTransition(label = "correctPulse")
        val floodAlpha by pulse.animateFloat(
            initialValue  = 0.20f, targetValue = 0.35f, label = "flood",
            animationSpec = infiniteRepeatable(tween(1200, easing = EaseInOutSine), RepeatMode.Reverse)
        )
        val crowdWave by pulse.animateFloat(
            initialValue  = 0f, targetValue = (2 * PI).toFloat(), label = "crowd",
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart)
        )
        val glowPulse by pulse.animateFloat(
            initialValue  = 0.5f, targetValue = 1f, label = "glow",
            animationSpec = infiniteRepeatable(tween(300, easing = EaseInOutSine), RepeatMode.Reverse)
        )
        val sparkSpin by pulse.animateFloat(
            initialValue  = 0f, targetValue = 360f, label = "spin",
            animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawStadiumTrack(floodAlpha = floodAlpha, crowdWave = crowdWave, shakeOffset = 0f)

            // Fortnite-style expanding gold rings
            if (burst.value > 0f) {
                drawCircle(
                    color  = NeonGold.copy(alpha = (1f - burst.value) * 0.95f),
                    radius = burst.value * 85f,
                    center = ballPosition,
                    style  = Stroke(width = 5f)
                )
            }
            if (ring2.value > 0f) {
                drawCircle(
                    color  = NeonOrange.copy(alpha = (1f - ring2.value) * 0.6f),
                    radius = ring2.value * 125f,
                    center = ballPosition,
                    style  = Stroke(width = 3f)
                )
            }
            // Extra purple ring (Fortnite signature)
            if (ring3.value > 0f) {
                drawCircle(
                    color  = FortPurple.copy(alpha = (1f - ring3.value) * 0.4f),
                    radius = ring3.value * 165f,
                    center = ballPosition,
                    style  = Stroke(width = 2f)
                )
            }

            // Speed lines radiating outward
            val lineCount = 12
            for (i in 0 until lineCount) {
                val angle = (i * 30f + sparkSpin) * (PI / 180f)
                val inner = burst.value * 28f
                val outer = burst.value * 70f
                drawLine(
                    color       = NeonGold.copy(alpha = (1f - burst.value) * 0.9f),
                    start       = Offset(
                        ballPosition.x + (inner * cos(angle)).toFloat(),
                        ballPosition.y + (inner * sin(angle)).toFloat()
                    ),
                    end         = Offset(
                        ballPosition.x + (outer * cos(angle)).toFloat(),
                        ballPosition.y + (outer * sin(angle)).toFloat()
                    ),
                    strokeWidth = 3f,
                    cap         = StrokeCap.Round
                )
            }

            // Orbiting sparkles
            for (i in 0..7) {
                val angle = Math.toRadians((i * 45 + sparkSpin).toDouble())
                val dist  = 48f
                drawCircle(
                    color  = if (i % 2 == 0) NeonGold else NeonGreen,
                    radius = 5f,
                    center = Offset(
                        ballPosition.x + dist * cos(angle).toFloat(),
                        ballPosition.y + dist * sin(angle).toFloat()
                    )
                )
            }

            // Core glow
            drawCircle(
                color  = NeonGold.copy(alpha = glowPulse * 0.35f),
                radius = 40f,
                center = ballPosition
            )

            // GOAL flash bg
            drawRoundRect(
                color        = NeonGold.copy(alpha = glowPulse * 0.2f),
                topLeft      = Offset(ballPosition.x - 60f, ballPosition.y - 85f),
                size         = Size(120f, 34f),
                cornerRadius = CornerRadius(8f)
            )
            drawRoundRect(
                color        = NeonGold.copy(alpha = 0.6f),
                topLeft      = Offset(ballPosition.x - 60f, ballPosition.y - 85f),
                size         = Size(120f, 34f),
                cornerRadius = CornerRadius(8f),
                style        = Stroke(width = 2f)
            )

            drawRunnerOrb(center = ballPosition, radius = 22f, color = NeonGold)
        }
    }

    @Composable
    override fun RenderWrongAnimation(ballPosition: Offset) {
        val wobble = rememberInfiniteTransition(label = "wobble")
        val wobbleX by wobble.animateFloat(
            initialValue  = -5f, targetValue = 5f, label = "wx",
            animationSpec = infiniteRepeatable(tween(90), RepeatMode.Reverse)
        )

        val fade = remember { Animatable(1f) }
        LaunchedEffect(ballPosition) {
            fade.snapTo(1f)
            fade.animateTo(0.25f, tween(450, easing = EaseOutCubic))
        }

        // Expanding red shockwave
        val shockScale = remember { Animatable(0.3f) }
        val shockAlpha = remember { Animatable(1f) }
        LaunchedEffect(ballPosition) {
            shockScale.snapTo(0.3f); shockAlpha.snapTo(1f)
            shockScale.animateTo(2.2f, tween(500, easing = EaseOutCubic))
        }
        LaunchedEffect(ballPosition) {
            shockAlpha.animateTo(0f, tween(500))
        }

        val pulse = rememberInfiniteTransition(label = "wrongPulse")
        val floodAlpha by pulse.animateFloat(
            initialValue  = 0.15f, targetValue = 0.28f, label = "flood",
            animationSpec = infiniteRepeatable(tween(1200, easing = EaseInOutSine), RepeatMode.Reverse)
        )
        val crowdWave by pulse.animateFloat(
            initialValue  = 0f, targetValue = (2 * PI).toFloat(), label = "crowd",
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart)
        )
        val redPulse by pulse.animateFloat(
            initialValue  = 0.4f, targetValue = 0.85f, label = "red",
            animationSpec = infiniteRepeatable(tween(250, easing = EaseInOutSine), RepeatMode.Reverse)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawStadiumTrack(floodAlpha = floodAlpha, crowdWave = crowdWave, shakeOffset = 0f)

            val c = Offset(ballPosition.x + wobbleX, ballPosition.y)

            // Fortnite-style red shockwave ring
            drawCircle(
                color  = Color(0xFFFF4444).copy(alpha = shockAlpha.value * 0.55f),
                radius = 50f * shockScale.value,
                center = c,
                style  = Stroke(width = 4f)
            )
            // Secondary purple ring
            drawCircle(
                color  = FortPurple.copy(alpha = shockAlpha.value * 0.3f),
                radius = 70f * shockScale.value,
                center = c,
                style  = Stroke(width = 2.5f)
            )

            // Red glow
            drawCircle(
                color  = Color(0xFFFF2222).copy(alpha = redPulse * 0.35f),
                radius = 55f,
                center = c
            )
            drawCircle(
                color  = Color(0xFFFF2222).copy(alpha = fade.value * 0.75f),
                radius = 44f,
                center = c,
                style  = Stroke(width = 4f)
            )

            // Fortnite elimination X mark with shadow
            val xr = 18f
            // Shadow
            listOf(
                Offset(c.x - xr + 2f, c.y - xr + 2f) to Offset(c.x + xr + 2f, c.y + xr + 2f),
                Offset(c.x + xr + 2f, c.y - xr + 2f) to Offset(c.x - xr + 2f, c.y + xr + 2f)
            ).forEach { (s, e) ->
                drawLine(Color(0x88000000), s, e, 7f, cap = StrokeCap.Round)
            }
            // Main X
            listOf(
                Offset(c.x - xr, c.y - xr) to Offset(c.x + xr, c.y + xr),
                Offset(c.x + xr, c.y - xr) to Offset(c.x - xr, c.y + xr)
            ).forEach { (s, e) ->
                drawLine(
                    color       = Color(0xFFFF3333).copy(alpha = fade.value),
                    start       = s, end = e,
                    strokeWidth = 5f,
                    cap         = StrokeCap.Round
                )
            }

            // Stumble sparks radiating out
            for (i in 0..5) {
                val angle = Math.toRadians((i * 60).toDouble())
                val dist  = 30f + redPulse * 12f
                drawLine(
                    color       = Color(0xFFFF6600).copy(alpha = redPulse * fade.value),
                    start       = c,
                    end         = Offset(
                        c.x + dist * cos(angle).toFloat(),
                        c.y + dist * sin(angle).toFloat()
                    ),
                    strokeWidth = 2f,
                    cap         = StrokeCap.Round
                )
            }

            // Dust puffs
            for (i in 0..2) {
                val dx = (i - 1) * 22f + wobbleX
                drawCircle(
                    color  = Color(0xFFFF6600).copy(alpha = fade.value * 0.3f),
                    radius = 10f + i * 4f,
                    center = Offset(c.x + dx, c.y + 28f)
                )
            }

            drawRunnerOrb(center = c, radius = 22f, color = Color(0xFFFF4444))
        }
    }
}

// ─── Stadium Track Drawing ────────────────────────────────────────────────────

private fun DrawScope.drawStadiumTrack(
    floodAlpha:  Float,
    crowdWave:   Float,
    shakeOffset: Float
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.42f

    // Sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(SkyTop, SkyMid, SkyHorizon),
            startY = 0f, endY = horizonY
        ),
        size = Size(w, horizonY)
    )

    // Stadium stands
    val standH = horizonY * 0.55f
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A2A3A), Color(0xFF0D1828)),
            startY = horizonY - standH, endY = horizonY
        ),
        topLeft = Offset(0f, horizonY - standH),
        size    = Size(w, standH)
    )

    // Crowd dots
    val rowCount   = 5
    val dotsPerRow = 28
    for (row in 0 until rowCount) {
        val rowY = horizonY - standH + row * (standH / rowCount) + 10f
        for (col in 0 until dotsPerRow) {
            val dotX     = w * col / dotsPerRow + w / (dotsPerRow * 2f)
            val wave     = sin(crowdWave + col * 0.4f + row * 0.6f).toFloat()
            val dotAlpha = 0.3f + 0.25f * (wave + 1f) / 2f
            val dotColors = listOf(
                Color(0xFFFF4444), Color(0xFF4444FF), Color(0xFF44FF44),
                Color(0xFFFFFF44), Color(0xFFFF44FF), Color(0xFF44FFFF)
            )
            drawCircle(
                color  = dotColors[(col + row) % dotColors.size].copy(alpha = dotAlpha),
                radius = 3.5f,
                center = Offset(dotX, rowY + wave * 2f)
            )
        }
    }

    // Floodlights
    listOf(w * 0.1f, w * 0.9f).forEach { fx ->
        drawLine(Color(0xFF888888), Offset(fx, horizonY - standH * 0.3f),
            Offset(fx, horizonY - standH * 0.85f), 4f)
        drawRoundRect(
            color        = Color(0xFFCCCCCC),
            topLeft      = Offset(fx - 18f, horizonY - standH * 0.88f),
            size         = Size(36f, 12f),
            cornerRadius = CornerRadius(3f)
        )
        val beamPath = Path().apply {
            moveTo(fx - 18f, horizonY - standH * 0.85f)
            lineTo(fx + 18f, horizonY - standH * 0.85f)
            lineTo(fx + w * 0.3f, horizonY)
            lineTo(fx - w * 0.3f, horizonY)
            close()
        }
        drawPath(
            path  = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFCC).copy(alpha = floodAlpha), Color.Transparent),
                startY = horizonY - standH, endY = horizonY
            )
        )
        drawCircle(
            color  = Color(0xFFFFFFAA).copy(alpha = floodAlpha * 1.5f),
            radius = 14f,
            center = Offset(fx, horizonY - standH * 0.86f)
        )
    }

    // Track surface
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(TrackRed, TrackDark),
            startY = horizonY, endY = h
        ),
        topLeft = Offset(0f, horizonY),
        size    = Size(w, h - horizonY)
    )
    drawLine(NeonOrange.copy(alpha = 0.6f), Offset(0f, horizonY), Offset(w, horizonY), 3f)

    // Lane lines
    val laneCount = 8
    for (i in 0..laneCount) {
        val laneY = horizonY + (h - horizonY) * i / laneCount
        val alpha = 0.5f - 0.3f * (i.toFloat() / laneCount)
        drawLine(
            color       = LaneWhite.copy(alpha = alpha),
            start       = Offset(0f, laneY),
            end         = Offset(w, laneY),
            strokeWidth = if (i == 0 || i == laneCount) 3f else 1.5f
        )
    }

    // Finish line checkered
    val finishX   = w * 0.78f
    val checkSize = 18f
    val checksH   = (h - horizonY)
    val cols = 2
    val rows = (checksH / checkSize).toInt()
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            drawRect(
                color   = if ((row + col) % 2 == 0) Color.Black else Color.White,
                topLeft = Offset(finishX + col * checkSize, horizonY + row * checkSize),
                size    = Size(checkSize, checkSize)
            )
        }
    }
    drawLine(
        brush       = Brush.verticalGradient(
            colors = listOf(NeonGold.copy(alpha = 0.7f), Color.Transparent),
            startY = horizonY, endY = h
        ),
        start       = Offset(finishX + checkSize * cols + 2f, horizonY),
        end         = Offset(finishX + checkSize * cols + 2f, h),
        strokeWidth = 3f
    )

    // Hurdles
    listOf(0.2f, 0.38f, 0.56f).forEach { pct ->
        val hx     = w * pct
        val baseY  = horizonY + (h - horizonY) * 0.35f
        val hW     = 50f
        val hH     = 22f
        drawLine(Color.White, Offset(hx, baseY), Offset(hx + hW, baseY), 5f, cap = StrokeCap.Round)
        drawLine(Color(0xFFCCCCCC), Offset(hx + 6f, baseY), Offset(hx + 6f, baseY + hH), 4f, cap = StrokeCap.Round)
        drawLine(Color(0xFFCCCCCC), Offset(hx + hW - 6f, baseY), Offset(hx + hW - 6f, baseY + hH), 4f, cap = StrokeCap.Round)
        drawLine(NeonOrange.copy(alpha = 0.7f), Offset(hx + 4f, baseY), Offset(hx + hW - 4f, baseY), 2f)
    }

    // Ambient blobs
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NeonBlue.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(w * 0.15f, horizonY * 0.5f), radius = w * 0.35f
        ),
        radius = w * 0.35f,
        center = Offset(w * 0.15f, horizonY * 0.5f)
    )
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NeonOrange.copy(alpha = 0.07f), Color.Transparent),
            center = Offset(w * 0.85f, horizonY * 0.5f), radius = w * 0.35f
        ),
        radius = w * 0.35f,
        center = Offset(w * 0.85f, horizonY * 0.5f)
    )
}

// ─── Runner Orb ───────────────────────────────────────────────────────────────

private fun DrawScope.drawRunnerOrb(center: Offset, radius: Float, color: Color) {
    drawOval(
        color   = Color(0x55000000),
        topLeft = Offset(center.x - radius * 1.2f, center.y + radius * 0.75f),
        size    = Size(radius * 2.4f, radius * 0.55f)
    )
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.95f), color, color.copy(alpha = 0.4f)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.5f
        ),
        radius = radius,
        center = center
    )

    val s    = radius * 0.28f
    val headY = center.y - radius * 0.52f
    drawCircle(SkyTop.copy(alpha = 0.85f), s * 0.7f, Offset(center.x, headY))
    drawLine(SkyTop.copy(alpha = 0.85f), Offset(center.x, headY + s * 0.7f),
        Offset(center.x, headY + s * 2.2f), radius * 0.13f, cap = StrokeCap.Round)
    drawLine(SkyTop.copy(alpha = 0.85f), Offset(center.x, headY + s * 1.2f),
        Offset(center.x - s * 0.9f, headY + s * 0.4f), radius * 0.10f, cap = StrokeCap.Round)
    drawLine(SkyTop.copy(alpha = 0.85f), Offset(center.x, headY + s * 1.2f),
        Offset(center.x + s * 0.9f, headY + s * 2.0f), radius * 0.10f, cap = StrokeCap.Round)
    drawLine(SkyTop.copy(alpha = 0.85f), Offset(center.x, headY + s * 2.2f),
        Offset(center.x - s * 0.8f, headY + s * 3.5f), radius * 0.10f, cap = StrokeCap.Round)
    drawLine(SkyTop.copy(alpha = 0.85f), Offset(center.x, headY + s * 2.2f),
        Offset(center.x + s * 0.6f, headY + s * 3.5f), radius * 0.10f, cap = StrokeCap.Round)

    drawCircle(Color.White.copy(alpha = 0.55f), radius * 0.22f,
        Offset(center.x - radius * 0.28f, center.y - radius * 0.28f))
    drawCircle(color.copy(alpha = 0.8f), radius, center, style = Stroke(width = 2f))
}